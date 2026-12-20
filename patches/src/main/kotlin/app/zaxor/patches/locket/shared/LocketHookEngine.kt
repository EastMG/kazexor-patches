/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/shared/LocketHookEngine.kt
// Kotlin / Morphe Patcher 2.7 / Native 2.6.x DEX hook engine for Locket

package app.zaxor.patches.locket.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.locket.shared.LocketConstants.APP_CLASS_TYPE
import app.zaxor.patches.locket.shared.LocketConstants.HOOKS_CLASS
import app.zaxor.patches.shared.isParamIntact
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val MEDIA_SOUND_TYPE = "Landroid/media/MediaActionSound;"
private const val BITMAP_TYPE = "Landroid/graphics/Bitmap;"
private const val VIEW_TYPE = "Landroid/view/View;"
private const val NOTIF_MANAGER_TYPE = "Landroid/app/NotificationManager;"
private const val MAIN_ACTIVITY_TYPE = "Lcom/locket/app/MainActivity;"

private val nimbusInitFingerprint = Fingerprint(
    returnType = "V",
    strings = listOf("Nimbus not initialized"),
)

internal fun BytecodePatchContext.resolveLocketAppOnCreate(): MutableMethod? {
    val cls = mutableClassDefByOrNull(APP_CLASS_TYPE) ?: return null
    return cls.methods.firstOrNull { it.name == "onCreate" && it.parameterTypes.isEmpty() }
}

private fun MutableMethod.indexAfterSuperOnCreate(): Int {
    val insns = implementation?.instructions ?: return 0
    for (i in insns.indices) {
        val ins = insns[i]
        if (ins.opcode == Opcode.INVOKE_SUPER || ins.opcode == Opcode.INVOKE_SUPER_RANGE) {
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
            if (ref?.name == "onCreate") return i + 1
        }
    }
    return 0
}

internal fun BytecodePatchContext.ensureLocketBootHook() {
    val onCreate = checkNotNull(resolveLocketAppOnCreate()) { "LocketApplication.onCreate() not found" }
    val already = onCreate.instructions.any { ins ->
        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == HOOKS_CLASS && ref.name == "onApplicationCreate"
    }
    if (already) return
    onCreate.addInstructions(
        onCreate.indexAfterSuperOnCreate(),
        "invoke-static {p0}, $HOOKS_CLASS->onApplicationCreate(Landroid/content/Context;)V",
    )
}

internal fun BytecodePatchContext.markLocketFeatureApplied(featureId: String) {
    ensureLocketBootHook()
    val onCreate = checkNotNull(resolveLocketAppOnCreate()) { "LocketApplication.onCreate() not found" }
    val impl = checkNotNull(onCreate.implementation) { "Missing Locket startup code" }
    val localCount = impl.registerCount - onCreate.parameterTypes.size - 1
    check(localCount >= 1) { "No local register for Locket feature registration" }
    val already = onCreate.instructions.any { ins ->
        ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string == featureId
    }
    if (already) return
    onCreate.addInstructions(
        onCreate.indexAfterSuperOnCreate(),
        """
            const-string v0, "$featureId"
            invoke-static {v0}, $HOOKS_CLASS->markApplied(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

internal fun MutableMethod.injectVoidGuard(booleanHookMethod: String) {
    val impl = implementation ?: return
    val localCount = impl.registerCount - parameterTypes.size - if (accessFlags and 0x8 != 0) 0 else 1
    if (localCount < 1) return
    val firstInsn = instructions.firstOrNull() ?: return
    val already = instructions.take(4).any { ins ->
        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == HOOKS_CLASS && ref.name == booleanHookMethod
    }
    if (already) return
    addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $HOOKS_CLASS->$booleanHookMethod()Z
            move-result v0
            if-eqz v0, :kx_continue
            return-void
        """.trimIndent(),
        ExternalLabel("kx_continue", firstInsn),
    )
}

internal fun BytecodePatchContext.installNimbusAdShieldHook() {
    val found = nimbusInitFingerprint.methodOrNull ?: return
    val cls = mutableClassDefByOrNull(found.definingClass) ?: return
    cls.methods
        .firstOrNull { it.name == found.name && it.parameterTypes == found.parameterTypes }
        ?.injectVoidGuard("shouldBlockAds")
}

internal fun BytecodePatchContext.installTelemetryShieldHooks() {
    val targets = listOf(
        "Lcom/appsflyer/AppsFlyerLib;" to "start",
        "Lio/sentry/android/core/SentryAndroid;" to "init",
        "Lcom/locket/platform/analytics/a;" to "a",
    )
    for ((clsType, methodName) in targets) {
        val cls = mutableClassDefByOrNull(clsType) ?: continue
        for (m in cls.methods) {
            if (m.name == methodName && m.returnType == "V") {
                m.injectVoidGuard("shouldBlockTelemetry")
            }
        }
    }
}

internal fun BytecodePatchContext.installOkHttpPinningBypassHook() {
    val cls = mutableClassDefByOrNull("Lokhttp3/CertificatePinner;") ?: return
    for (m in cls.methods) {
        if (m.name == "check" && m.returnType == "V") {
            m.injectVoidGuard("shouldBypassSslPinning")
        }
    }
}

internal fun BytecodePatchContext.installSilentShutterMediaSoundHook() {
    val targets = mutableListOf<Triple<String, String, List<CharSequence>>>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/zaxor/")) return@classDefForEach
        for (m in classDef.methods) {
            val insns = m.implementation?.instructions ?: continue
            val usesSound = insns.any { ins ->
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == MEDIA_SOUND_TYPE && ref.name == "play" && ref.parameterTypes == listOf("I")
            }
            if (usesSound) {
                targets += Triple(classDef.type, m.name, m.parameterTypes)
            }
        }
    }
    for ((clsType, mName, params) in targets) {
        val cls = mutableClassDefByOrNull(clsType) ?: continue
        val method = cls.methods.firstOrNull { it.name == mName && it.parameterTypes == params } ?: continue
        val insns = method.implementation?.instructions?.toList() ?: continue
        for (i in insns.indices.reversed()) {
            val ins = insns[i]
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
            if (ref.definingClass != MEDIA_SOUND_TYPE || ref.name != "play" || ref.parameterTypes != listOf("I")) continue
            when (ins.opcode) {
                Opcode.INVOKE_VIRTUAL -> {
                    val five = ins as FiveRegisterInstruction
                    method.replaceInstruction(
                        i,
                        "invoke-static {v${five.registerC}, v${five.registerD}}, $HOOKS_CLASS->playMediaSoundIfAllowed(Landroid/media/MediaActionSound;I)V",
                    )
                }
                Opcode.INVOKE_VIRTUAL_RANGE -> {
                    val range = ins as RegisterRangeInstruction
                    val endReg = range.startRegister + range.registerCount - 1
                    method.replaceInstruction(
                        i,
                        "invoke-static/range {v${range.startRegister} .. v$endReg}, $HOOKS_CLASS->playMediaSoundIfAllowed(Landroid/media/MediaActionSound;I)V",
                    )
                }
                else -> Unit
            }
        }
    }
}

internal fun BytecodePatchContext.installJpegCompressionAndExifHook() {
    val compressParams = listOf("Landroid/graphics/Bitmap\$CompressFormat;", "I", "Ljava/io/OutputStream;")
    val targets = mutableListOf<Triple<String, String, List<CharSequence>>>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/zaxor/")) return@classDefForEach
        for (m in classDef.methods) {
            val insns = m.implementation?.instructions ?: continue
            val hits = insns.any { ins ->
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == BITMAP_TYPE && ref.name == "compress" && ref.parameterTypes == compressParams
            }
            if (hits) targets += Triple(classDef.type, m.name, m.parameterTypes)
        }
    }
    for ((clsType, mName, params) in targets) {
        val cls = mutableClassDefByOrNull(clsType) ?: continue
        val method = cls.methods.firstOrNull { it.name == mName && it.parameterTypes == params } ?: continue
        val insns = method.implementation?.instructions?.toList() ?: continue
        fun literal(index: Int) =
            ((insns[index] as? ReferenceInstruction)?.reference as? StringReference)?.string
        val prefix = insns.indices.singleOrNull { literal(it) == "v2:" }
        val upload = prefix != null && insns.indices.any { literal(it) == ".pending" } &&
            insns.any {
                val call = (it as? ReferenceInstruction)?.reference as? MethodReference
                call?.definingClass == "Ljava/io/FileDescriptor;" && call.name == "sync"
            }
        val hook = if (upload) "compressUploadBitmapWithPolicy" else "compressBitmapWithPolicy"
        for (i in insns.indices.reversed()) {
            val ins = insns[i]
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
            if (ref.definingClass != BITMAP_TYPE || ref.name != "compress" || ref.parameterTypes != compressParams) continue
            when (ins.opcode) {
                Opcode.INVOKE_VIRTUAL -> {
                    val f = ins as FiveRegisterInstruction
                    method.replaceInstruction(
                        i,
                        "invoke-static {v${f.registerC}, v${f.registerD}, v${f.registerE}, v${f.registerF}}, " +
                            "$HOOKS_CLASS->$hook(Landroid/graphics/Bitmap;Landroid/graphics/Bitmap\$CompressFormat;ILjava/io/OutputStream;)Z",
                    )
                }
                Opcode.INVOKE_VIRTUAL_RANGE -> {
                    val r = ins as RegisterRangeInstruction
                    val endReg = r.startRegister + r.registerCount - 1
                    method.replaceInstruction(
                        i,
                        "invoke-static/range {v${r.startRegister} .. v$endReg}, " +
                            "$HOOKS_CLASS->$hook(Landroid/graphics/Bitmap;Landroid/graphics/Bitmap\$CompressFormat;ILjava/io/OutputStream;)Z",
                    )
                }
                else -> Unit
            }
        }
        if (upload && prefix != null) {
            // The first append after StringBuilder(prefix) carries the host format enum.
            val reg = (insns[prefix] as OneRegisterInstruction).registerA
            val init = insns.getOrNull(prefix + 1)
            val append = insns.getOrNull(prefix + 2)
            val builder = "Ljava/lang/StringBuilder;"
            check(init is FiveRegisterInstruction && append is FiveRegisterInstruction &&
                init.opcode == Opcode.INVOKE_DIRECT && append.opcode == Opcode.INVOKE_VIRTUAL &&
                (init as ReferenceInstruction).reference.toString() == "$builder-><init>(Ljava/lang/String;)V" &&
                (append as ReferenceInstruction).reference.toString() == "$builder->append(Ljava/lang/Object;)$builder" &&
                init.registerD == reg && append.registerC == init.registerC
            ) { "Unexpected Locket upload cache key layout" }
            // Only replace the encoded-file lookup immediately after File(parent, cacheName).
            val lookup = insns.indices.singleOrNull { i ->
                i > prefix && insns[i].opcode == Opcode.INVOKE_VIRTUAL &&
                    (insns[i] as? ReferenceInstruction)?.reference.toString() == "Ljava/io/File;->exists()Z"
            } ?: error("Unexpected Locket upload cache lookup")
            val exists = insns[lookup] as FiveRegisterInstruction
            val fileInit = insns[lookup - 1]
            check(fileInit is FiveRegisterInstruction && fileInit.opcode == Opcode.INVOKE_DIRECT &&
                (fileInit as ReferenceInstruction).reference.toString() ==
                    "Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V" &&
                fileInit.registerC == exists.registerC && insns.getOrNull(lookup + 1)?.opcode == Opcode.MOVE_RESULT
            ) { "Unexpected Locket upload cache file" }
            method.replaceInstruction(
                lookup,
                "invoke-static {v${exists.registerC}}, $HOOKS_CLASS->hasUploadCache(Ljava/io/File;)Z",
            )
            val format = append.registerD
            check(format != reg && format != append.registerC)
            method.addInstructions(
                prefix + 1,
                """
                    invoke-static {v$format}, $HOOKS_CLASS->uploadCachePrefix(Ljava/lang/Object;)Ljava/lang/String;
                    move-result-object v$reg
                """.trimIndent(),
            )
        }
    }
}

internal fun BytecodePatchContext.installHapticsMuteHook() {
    val targets = mutableListOf<Triple<String, String, List<CharSequence>>>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/zaxor/")) return@classDefForEach
        for (m in classDef.methods) {
            val insns = m.implementation?.instructions ?: continue
            val hits = insns.any { ins ->
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == VIEW_TYPE && ref.name == "performHapticFeedback" &&
                    (ref.parameterTypes == listOf("I") || ref.parameterTypes == listOf("I", "I"))
            }
            if (hits) targets += Triple(classDef.type, m.name, m.parameterTypes)
        }
    }
    for ((clsType, mName, params) in targets) {
        val cls = mutableClassDefByOrNull(clsType) ?: continue
        val method = cls.methods.firstOrNull { it.name == mName && it.parameterTypes == params } ?: continue
        val insns = method.implementation?.instructions?.toList() ?: continue
        for (i in insns.indices.reversed()) {
            val ins = insns[i]
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
            if (ref.definingClass != VIEW_TYPE || ref.name != "performHapticFeedback") continue
            val oneArg = ref.parameterTypes == listOf("I")
            val twoArg = ref.parameterTypes == listOf("I", "I")
            if (!oneArg && !twoArg) continue
            val sig = if (oneArg) "(Landroid/view/View;I)Z" else "(Landroid/view/View;II)Z"
            when (ins.opcode) {
                Opcode.INVOKE_VIRTUAL -> {
                    val f = ins as FiveRegisterInstruction
                    val regs = if (oneArg) "v${f.registerC}, v${f.registerD}" else "v${f.registerC}, v${f.registerD}, v${f.registerE}"
                    method.replaceInstruction(i, "invoke-static {$regs}, $HOOKS_CLASS->performHapticIfAllowed$sig")
                }
                Opcode.INVOKE_VIRTUAL_RANGE -> {
                    val r = ins as RegisterRangeInstruction
                    val endReg = r.startRegister + r.registerCount - 1
                    method.replaceInstruction(i, "invoke-static/range {v${r.startRegister} .. v$endReg}, $HOOKS_CLASS->performHapticIfAllowed$sig")
                }
                else -> Unit
            }
        }
    }
}

internal fun BytecodePatchContext.installNotificationPrivacyHook() {
    val twoArg = listOf("I", "Landroid/app/Notification;")
    val threeArg = listOf("Ljava/lang/String;", "I", "Landroid/app/Notification;")
    val targets = mutableListOf<Triple<String, String, List<CharSequence>>>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/zaxor/")) return@classDefForEach
        for (m in classDef.methods) {
            val insns = m.implementation?.instructions ?: continue
            val hits = insns.any { ins ->
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass == NOTIF_MANAGER_TYPE && ref.name == "notify" &&
                    (ref.parameterTypes == twoArg || ref.parameterTypes == threeArg)
            }
            if (hits) targets += Triple(classDef.type, m.name, m.parameterTypes)
        }
    }
    for ((clsType, mName, params) in targets) {
        val cls = mutableClassDefByOrNull(clsType) ?: continue
        val method = cls.methods.firstOrNull { it.name == mName && it.parameterTypes == params } ?: continue
        val insns = method.implementation?.instructions?.toList() ?: continue
        for (i in insns.indices.reversed()) {
            val ins = insns[i]
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
            if (ref.definingClass != NOTIF_MANAGER_TYPE || ref.name != "notify") continue
            val isTwo = ref.parameterTypes == twoArg
            val isThree = ref.parameterTypes == threeArg
            if (!isTwo && !isThree) continue
            val sig = if (isTwo) {
                "(Landroid/app/NotificationManager;ILandroid/app/Notification;)V"
            } else {
                "(Landroid/app/NotificationManager;Ljava/lang/String;ILandroid/app/Notification;)V"
            }
            when (ins.opcode) {
                Opcode.INVOKE_VIRTUAL -> {
                    val f = ins as FiveRegisterInstruction
                    val regs = if (isTwo) {
                        "v${f.registerC}, v${f.registerD}, v${f.registerE}"
                    } else {
                        "v${f.registerC}, v${f.registerD}, v${f.registerE}, v${f.registerF}"
                    }
                    method.replaceInstruction(i, "invoke-static {$regs}, $HOOKS_CLASS->notifyFiltered$sig")
                }
                Opcode.INVOKE_VIRTUAL_RANGE -> {
                    val r = ins as RegisterRangeInstruction
                    val endReg = r.startRegister + r.registerCount - 1
                    method.replaceInstruction(i, "invoke-static/range {v${r.startRegister} .. v$endReg}, $HOOKS_CLASS->notifyFiltered$sig")
                }
                else -> Unit
            }
        }
    }
}

// 680 trả về mô hình cài đặt cụ thể, 684 và 688 trả về Object.
// Xác minh hai lời gọi cùng trỏ tới một bộ đọc String bên dưới.
private val cameraSettingsFingerprint = Fingerprint(
    custom = { method, cls -> method.returnType.startsWith("L") && !cls.type.startsWith("Lapp/zaxor/") },
    strings = listOf("android_camera_selfie_setting_enabled", "android_camera_quality_setting_enabled"),
)

internal fun BytecodePatchContext.installLocketUiFlags() {
    // Chỉ nhận hàm đọc chuỗi được cả hai cài đặt camera gọi, không phụ thuộc tên lớp R8.
    val calls = cameraSettingsFingerprint.method.instructions.toList()
    val readers = calls.zipWithNext().mapNotNull { (literal, call) ->
        val key = ((literal as? ReferenceInstruction)?.reference as? StringReference)?.string
        if (key != "android_camera_selfie_setting_enabled" && key != "android_camera_quality_setting_enabled") {
            return@mapNotNull null
        }
        val ref = (call as? ReferenceInstruction)?.reference as? MethodReference ?: return@mapNotNull null
        if (call.opcode != Opcode.INVOKE_VIRTUAL || ref.parameterTypes != listOf("Ljava/lang/String;") ||
            ref.returnType != "Ljava/lang/String;" ||
            (call as FiveRegisterInstruction).registerD != (literal as OneRegisterInstruction).registerA
        ) return@mapNotNull null
        key to ref
    }
    check(readers.map { it.first }.distinct().size == 2) { "Locket camera configuration readers not found" }
    val reader = readers.map { it.second }.distinct().single()
    val method = mutableClassDefBy(reader.definingClass).methods.single {
        it.name == reader.name && it.parameterTypes == reader.parameterTypes && it.returnType == reader.returnType
    }
    val body = method.instructions.toList()
    check(body.any {
        val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
        ref?.definingClass == "Ljava/util/Map;" && ref.name == "get"
    })
    val end = body.indices.single { body[it].opcode == Opcode.RETURN_OBJECT }
    val result = (body[end] as OneRegisterInstruction).registerA
    val key = checkNotNull(method.implementation).registerCount - 1
    check(method.isParamIntact(1)) { "Locket display setting key clobbered before return" }
    check(result != key && key <= 15 && result <= 15)
    method.addInstructions(
        end,
        """
            invoke-static {v$key, v$result}, $HOOKS_CLASS->resolveUiFlag(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
            move-result-object v$result
        """.trimIndent(),
    )
}

internal fun BytecodePatchContext.installMainActivityInputHook() {
    val cls = mutableClassDefBy(MAIN_ACTIVITY_TYPE)
    val event = "Landroid/view/KeyEvent;"
    val hook = "invoke-static/range {p0 .. p1}, $HOOKS_CLASS->onDispatchKeyEvent(Landroid/app/Activity;$event)Z"
    val method = cls.methods.firstOrNull {
        it.name == "dispatchKeyEvent" && it.parameterTypes == listOf(event) && it.returnType == "Z"
    }
    if (method == null) {
        // Bản 688 kế thừa hàm này. Chỉ ghi đè ở MainActivity và giữ đường đi mặc định.
        val parent = checkNotNull(cls.superclass)
        val override = ImmutableMethod(
            cls.type, "dispatchKeyEvent", listOf(ImmutableMethodParameter(event, null, null)),
            "Z", AccessFlags.PUBLIC.value, null, null, MutableMethodImplementation(3),
        ).toMutable()
        override.addInstructions(
            0,
            """
                $hook
                move-result v0
                if-nez v0, :kx_key_done
                invoke-super {p0, p1}, $parent->dispatchKeyEvent($event)Z
                move-result v0
                :kx_key_done
                return v0
            """.trimIndent(),
        )
        cls.methods.add(override)
        return
    }
    if (method.instructions.any {
            val ref = (it as? ReferenceInstruction)?.reference as? MethodReference
            ref?.definingClass == HOOKS_CLASS && ref.name == "onDispatchKeyEvent"
        }
    ) return
    check(checkNotNull(method.implementation).registerCount >= 3) { "No local for dispatchKeyEvent" }
    method.addInstructionsWithLabels(
        0,
        """
            $hook
            move-result v0
            if-eqz v0, :kx_key_pass
            return v0
        """.trimIndent(),
        ExternalLabel("kx_key_pass", method.instructions.first()),
    )
}

private val profileContent = Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf("profile-avatar", "username-banner"),
)

internal fun BytecodePatchContext.installProfileEntry() {
    profileContent.method.addInstructions(0, "invoke-static {}, $HOOKS_CLASS->onProfileContent()V")
}

private const val WIDGET_MANAGER = "Landroid/appwidget/AppWidgetManager;"
private const val REMOTE_VIEWS = "Landroid/widget/RemoteViews;"

private fun MethodReference.isWidgetUpdate() = definingClass == WIDGET_MANAGER &&
    name == "updateAppWidget" && parameterTypes == listOf("I", REMOTE_VIEWS) && returnType == "V"

internal fun BytecodePatchContext.installWidgetUpdates() {
    val targets = mutableListOf<Triple<String, String, List<CharSequence>>>()
    classDefForEach { cls ->
        if (!cls.type.startsWith("Lapp/zaxor/")) {
            for (method in cls.methods) {
                if (method.implementation?.instructions?.any {
                        ((it as? ReferenceInstruction)?.reference as? MethodReference)?.isWidgetUpdate() == true
                    } == true
                ) targets += Triple(cls.type, method.name, method.parameterTypes)
            }
        }
    }
    var count = 0
    for ((owner, name, params) in targets.distinct()) {
        val methods = mutableClassDefBy(owner).methods.filter { it.name == name && it.parameterTypes == params }
        for (method in methods) {
            val instructions = method.implementation?.instructions?.toList() ?: continue
            for ((i, ins) in instructions.withIndex()) {
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (!ref.isWidgetUpdate()) continue
                val call = when (ins.opcode) {
                    Opcode.INVOKE_VIRTUAL -> with(ins as FiveRegisterInstruction) {
                        "invoke-static {v$registerC, v$registerD, v$registerE}"
                    }
                    Opcode.INVOKE_VIRTUAL_RANGE -> with(ins as RegisterRangeInstruction) {
                        "invoke-static/range {v$startRegister .. v${startRegister + 2}}"
                    }
                    else -> continue
                }
                method.replaceInstruction(i, "$call, $HOOKS_CLASS->updateWidget(${WIDGET_MANAGER}I$REMOTE_VIEWS)V")
                count++
            }
        }
    }
    check(count > 0) { "No Locket widget updates found" }
}

private val musicState = Fingerprint(strings = listOf("MusicCaptionState(<redacted>)"))
private val musicSong = Fingerprint(strings = listOf("MusicCaptionSong(<redacted>)"))
private val musicDraft = Fingerprint(strings = listOf("MusicCaptionDraft(<redacted>)"))

internal fun BytecodePatchContext.installMusicDraft() {
    val state = musicState.method.definingClass
    val song = musicSong.method.definingClass
    val draft = musicDraft.method.definingClass
    val owner = mutableClassDefBy(state)
    val access = "Lapp/zaxor/extension/locket/LocketMusicAccess;"
    val strings = List(6) { "Ljava/lang/String;" }
    val songArgs = strings + "Ljava/util/List;"
    check(mutableClassDefBy(song).methods.any { it.name == "<init>" && it.parameterTypes == songArgs })
    val ctor = owner.methods.single { it.name == "<init>" && it.parameterTypes.getOrNull(1) == song }
    val args = ctor.parameterTypes.map { it.toString() }
    check(args.size == 7 && args[0].startsWith("L") && args[4].startsWith("L") &&
        args.slice(listOf(2, 3, 5, 6)) == listOf("Z", "Z", "Z", "I"))
    val fields = ctor.instructions.filter { it.opcode in setOf(Opcode.IPUT, Opcode.IPUT_BOOLEAN, Opcode.IPUT_OBJECT) }.map {
        val registers = it as TwoRegisterInstruction
        val field = (it as ReferenceInstruction).reference as FieldReference
        check(registers.registerB == 0 && field.definingClass == state)
        registers.registerA to field
    }.toList()
    check(fields.map { it.first } == (1..7).toList() && fields.map { it.second.type } == args)
    val track = fields[1].second
    val classify = owner.methods.single { m ->
        m.parameterTypes.isEmpty() && m.returnType.startsWith("L") &&
            (m.implementation?.instructions?.firstOrNull() as? ReferenceInstruction)?.reference == track
    }
    val candidates = mutableListOf<MethodReference>()
    classDefForEach { cls ->
        if (cls.type != state && !cls.type.startsWith("Lapp/zaxor/")) {
            for (method in cls.methods) {
                if (method.implementation?.instructions?.any {
                        it.opcode == Opcode.IGET_OBJECT && (it as ReferenceInstruction).reference == track
                    } == true
                ) candidates += method
            }
        }
    }
    val readers = candidates.map { ref ->
        mutableClassDefBy(ref.definingClass).methods.single {
            it.name == ref.name && it.parameterTypes == ref.parameterTypes && it.returnType == ref.returnType
        }
    }
    val render = readers.single { method ->
        method.parameterTypes == List(3) { "Ljava/lang/Object;" } &&
            method.instructions.any { (it as? ReferenceInstruction)?.reference == classify }
    }
    val save = readers.single { method ->
        method.instructions.any {
            val call = (it as? ReferenceInstruction)?.reference as? MethodReference
            call?.definingClass == draft && call.name == "<init>" &&
                call.parameterTypes == listOf(song, "Ljava/lang/String;")
        }
    }
    fun helper(name: String, result: String, registers: Int, code: String) {
        val method = ImmutableMethod(
            state, name, listOf(ImmutableMethodParameter(state, null, null)), result,
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null, MutableMethodImplementation(registers),
        ).toMutable()
        method.addInstructions(0, code.trimIndent())
        owner.methods.add(method)
    }
    // Only the composable receives the copy. The provider and its connection state stay untouched.
    helper("kxMusicPreview", state, 10, """
        iget-object v0, p0, $track
        invoke-static {p0, v0}, $access->selection(Ljava/lang/Object;Ljava/lang/Object;)[Ljava/lang/String;
        move-result-object v8
        if-eqz v8, :stock
        new-instance v0, $song
        const/4 v3, 0x0
        aget-object v1, v8, v3
        const/4 v3, 0x1
        aget-object v2, v8, v3
        const-string v3, ""
        move-object v4, v3
        const/4 v5, 0x0
        move-object v6, v3
        invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
        move-result-object v7
        invoke-direct/range {v0 .. v7}, $song-><init>(${songArgs.joinToString("")})V
        move-object v2, v0
        invoke-static {p0, v8, v2}, $access->bindPreview(Ljava/lang/Object;[Ljava/lang/String;Ljava/lang/Object;)Z
        move-result v1
        if-eqz v1, :stock
        new-instance v0, $state
        iget-object v1, p0, ${fields[0].second}
        iget-boolean v3, p0, ${fields[2].second}
        iget-boolean v4, p0, ${fields[3].second}
        iget-object v5, p0, ${fields[4].second}
        iget-boolean v6, p0, ${fields[5].second}
        iget v7, p0, ${fields[6].second}
        invoke-direct/range {v0 .. v7}, $state-><init>(${args.joinToString("")})V
        return-object v0
        :stock
        return-object p0
    """)
    helper("kxMusicDraft", song, 2, """
        iget-object v0, p0, $track
        invoke-static {p0, v0}, $access->draftSong(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
        move-result-object v0
        check-cast v0, $song
        return-object v0
    """)
    val ui = render.instructions.toList()
    val at = ui.indices.single { (ui[it] as? ReferenceInstruction)?.reference == classify }
    val receiver = (ui[at] as FiveRegisterInstruction).registerC
    val read = ui.indices.single { (ui[it] as? ReferenceInstruction)?.reference == track }
    check(read > at && (ui[read] as TwoRegisterInstruction).registerB == receiver)
    render.addInstructions(at, """
        invoke-static {v$receiver}, $state->kxMusicPreview($state)$state
        move-result-object v$receiver
    """.trimIndent())
    val body = save.instructions.toList()
    val index = body.indices.single { (body[it] as? ReferenceInstruction)?.reference == track }
    val load = body[index] as TwoRegisterInstruction
    save.replaceInstruction(index, "invoke-static {v${load.registerB}}, $state->kxMusicDraft($state)$song")
    save.addInstructions(index + 1, "move-result-object v${load.registerA}")
}
