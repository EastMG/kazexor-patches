/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/waze/shared/WazeHookEngine.kt

package app.zaxor.patches.waze.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.zaxor.patches.shared.injectSafeBooleanOverrideAtEntry
import app.zaxor.patches.shared.injectSafeFeatureMarker
import app.zaxor.patches.shared.injectSafePostSuperOnCreateInterceptor
import app.zaxor.patches.shared.injectSafeVoidGuardAtEntry
import app.zaxor.patches.waze.shared.WazeConstants.APP_CLASS
import app.zaxor.patches.waze.shared.WazeConstants.EXTENSION_PREFIX
import app.zaxor.patches.waze.shared.WazeConstants.HOOKS_CLASS
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal fun BytecodePatchContext.ensureWazeAppCreateHook() {
    val appCls = mutableClassDefByOrNull(APP_CLASS) ?: return
    val onCreate = appCls.methods.firstOrNull {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
    } ?: appCls.methods.firstOrNull {
        it.name == "attachBaseContext" && it.returnType == "V" && it.implementation != null
    } ?: return
    if (onCreate.implementation!!.instructions.any { it.toString().contains("WazeHooks;->onApplicationCreate") }) return
    onCreate.addInstructions(
        0,
        """
            invoke-static/range {p0 .. p0}, $HOOKS_CLASS->onApplicationCreate(Landroid/app/Application;)V
        """.trimIndent(),
    )
}

internal fun BytecodePatchContext.markWazeFeatureApplied(featureId: String) {
    injectSafeFeatureMarker(APP_CLASS, HOOKS_CLASS, "markFeatureApplied", featureId)
}

internal fun BytecodePatchContext.ensureWazeBrowserHook() {
    val browserClasses = listOf(
        "Lcom/waze/web/SimpleWebActivity;",
        "Lcom/waze/InternalWebBrowser;",
    )
    for ((idx, clsName) in browserClasses.withIndex()) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        val onCreate = cls.methods.firstOrNull {
            it.name == "onCreate" && it.returnType == "V" &&
                it.parameterTypes.size == 1 && it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
                it.implementation != null
        } ?: continue
        onCreate.injectSafePostSuperOnCreateInterceptor(
            HOOKS_CLASS,
            "interceptInAppBrowser",
            "zaxor_wz_allow_iab_$idx",
            "onInAppBrowserCreated",
        )
    }
}

internal fun BytecodePatchContext.ensureWazeNativeAdShieldHook() {
    val baseCls = mutableClassDefByOrNull("Lcom/waze/ads/AdsNativeManagerBase;")
    baseCls?.methods?.firstOrNull {
        it.name == "showAdvertisementTakeoverJNI" &&
            it.returnType == "V" &&
            it.parameterTypes.size == 1 &&
            it.parameterTypes[0].toString() == "[B" &&
            it.implementation != null
    }?.injectSafeVoidGuardAtEntry(
        HOOKS_CLASS,
        "shouldSuppressTakeoverAds",
        "zaxor_wz_allow_takeover_jni",
    )

    val mgrCls = mutableClassDefByOrNull("Lcom/waze/ads/AdsNativeManager;")
    var protoIdx = 0
    mgrCls?.methods?.forEach { m ->
        if (m.returnType == "V" &&
            m.parameterTypes.size == 1 &&
            m.parameterTypes[0].toString() == "Lcom/waze/jni/protos/Advertisement;" &&
            m.implementation != null
        ) {
            protoIdx++
            m.injectSafeVoidGuardAtEntry(
                HOOKS_CLASS,
                "shouldSuppressTakeoverAds",
                "zaxor_wz_allow_ad_proto_$protoIdx",
            )
        }
    }
}

internal fun BytecodePatchContext.ensureWazeTelemetryHook() {
    val adIdCls = mutableClassDefByOrNull("Lcom/google/android/gms/ads/identifier/AdvertisingIdTelemetryLogger;")
    adIdCls?.methods?.firstOrNull {
        it.name == "shouldSendLog" && it.returnType == "Z" && it.implementation != null
    }?.injectSafeBooleanOverrideAtEntry(
        HOOKS_CLASS,
        "shouldSuppressTelemetry",
        false,
        "zaxor_wz_allow_adid_tel",
    )

    val crashCls = mutableClassDefByOrNull("Lcom/google/firebase/crashlytics/FirebaseCrashlytics;")
    var cIdx = 0
    crashCls?.methods?.forEach { m ->
        if (m.name in setOf("setCrashlyticsCollectionEnabled", "recordException", "log") &&
            m.returnType == "V" &&
            m.implementation != null
        ) {
            cIdx++
            m.injectSafeVoidGuardAtEntry(
                HOOKS_CLASS,
                "shouldSuppressTelemetry",
                "zaxor_wz_allow_crash_$cIdx",
            )
        }
    }
}

internal fun BytecodePatchContext.ensureWazeAudioDuckingHook() {
    val callers = mutableListOf<String>()
    classDefForEach { cls ->
        if (!cls.type.startsWith("Lcom/waze/") || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        val hit = cls.methods.any { m ->
            m.implementation?.instructions?.any { insn ->
                insn.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                        ref.definingClass == "Landroid/media/AudioManager;" &&
                            ref.name == "requestAudioFocus" &&
                            ref.parameterTypes.size == 3 &&
                            ref.parameterTypes[0].toString() == "Landroid/media/AudioManager\$OnAudioFocusChangeListener;" &&
                            ref.parameterTypes[1].toString() == "I" &&
                            ref.parameterTypes[2].toString() == "I" &&
                            ref.returnType == "I"
                    } == true
            } == true
        }
        if (hit) callers += cls.type
    }

    for (owner in callers) {
        val mutCls = mutableClassDefByOrNull(owner) ?: continue
        for (m in mutCls.methods) {
            val insns = m.implementation?.instructions?.toList() ?: continue
            for (i in insns.indices) {
                val insn = insns[i]
                if (insn.opcode != Opcode.INVOKE_VIRTUAL || insn !is FiveRegisterInstruction || insn.registerCount != 4) continue
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (ref.definingClass != "Landroid/media/AudioManager;" ||
                    ref.name != "requestAudioFocus" ||
                    ref.parameterTypes.size != 3 ||
                    ref.returnType != "I"
                ) {
                    continue
                }
                val rC = insn.registerC
                val rD = insn.registerD
                val rE = insn.registerE
                val rF = insn.registerF
                if (rC in 0..15 && rD in 0..15 && rE in 0..15 && rF in 0..15) {
                    m.replaceInstruction(
                        i,
                        "invoke-static {v$rC, v$rD, v$rE, v$rF}, $HOOKS_CLASS->interceptRequestAudioFocus(Landroid/media/AudioManager;Landroid/media/AudioManager\$OnAudioFocusChangeListener;II)I",
                    )
                }
            }
        }
    }
}
