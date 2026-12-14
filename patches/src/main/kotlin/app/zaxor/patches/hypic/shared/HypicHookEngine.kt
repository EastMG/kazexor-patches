/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/hypic/shared/HypicHookEngine.kt

package app.zaxor.patches.hypic.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.zaxor.patches.hypic.shared.HypicConstants.APP_CLASS
import app.zaxor.patches.hypic.shared.HypicConstants.HOOKS_CLASS
import com.android.tools.smali.dexlib2.Opcode

internal fun BytecodePatchContext.ensureHypicAppCreateHook() {
    val appCls = mutableClassDefByOrNull(APP_CLASS) ?: return
    val onCreate = appCls.methods.firstOrNull {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
    } ?: appCls.methods.firstOrNull {
        it.name == "attachBaseContext" && it.returnType == "V" && it.implementation != null
    } ?: return
    if (onCreate.implementation!!.instructions.any { it.toString().contains("HypicHooks;->onApplicationCreate") }) return
    onCreate.addInstructions(
        0,
        """
            invoke-static/range {p0 .. p0}, $HOOKS_CLASS->onApplicationCreate(Landroid/app/Application;)V
        """.trimIndent(),
    )
}

internal fun BytecodePatchContext.markHypicFeatureApplied(featureId: String) {
    val appCls = mutableClassDefByOrNull(APP_CLASS) ?: return
    val onCreate = appCls.methods.firstOrNull {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
    } ?: appCls.methods.firstOrNull {
        it.name == "attachBaseContext" && it.returnType == "V" && it.implementation != null
    } ?: return
    val insns = onCreate.implementation!!.instructions
    val returnIdx = insns.indexOfLast { it.opcode == Opcode.RETURN_VOID }.takeIf { it >= 0 } ?: 0
    onCreate.addInstructions(
        returnIdx,
        """
            const-string v0, "$featureId"
            invoke-static {v0}, $HOOKS_CLASS->markFeatureApplied(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

internal fun BytecodePatchContext.ensureHypicBannerAdSwitchHook() {
    for ((clsName, methodName) in listOf("Lcom/light/beauty/settings/ttsettings/module/AlbumBannerAdSwitch;" to "getAlbum_banner_ad_enable", "Lcom/light/beauty/settings/ttsettings/module/GalleryBannerAdSwitch;" to "getGallery_banner_ad_enable")) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        val m = cls.methods.firstOrNull {
            it.name == methodName && it.returnType == "I" && it.parameterTypes.isEmpty() && it.implementation != null
        } ?: continue
        if (m.implementation!!.instructions.any { it.toString().contains("HypicHooks;->shouldBlockBannerAdSwitch") }) continue
        m.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $HOOKS_CLASS->shouldBlockBannerAdSwitch()Z
                move-result v0
                if-eqz v0, :zaxor_hp_allow_sw
                const/4 v0, 0x0
                return v0
                :zaxor_hp_allow_sw
                nop
            """.trimIndent(),
        )
    }
}

internal fun BytecodePatchContext.ensureHypicWatermarkHook() {
    val cls = mutableClassDefByOrNull("Lcom/ss/android/xt/vesdk/VEWatermarkParam;") ?: return
    for (m in cls.methods) {
        if (m.name == "setEntities" && m.returnType == "V" && m.implementation != null) {
            if (m.implementation!!.instructions.any { it.toString().contains("HypicHooks;->shouldBlockExportWatermark") }) continue
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->shouldBlockExportWatermark()Z
                    move-result v0
                    if-eqz v0, :zaxor_hp_allow_wm_set
                    return-void
                    :zaxor_hp_allow_wm_set
                    nop
                """.trimIndent(),
            )
        } else if (m.name == "getEntities" && m.returnType.startsWith("[") && m.implementation != null) {
            if (m.implementation!!.instructions.any { it.toString().contains("HypicHooks;->shouldBlockExportWatermark") }) continue
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->shouldBlockExportWatermark()Z
                    move-result v0
                    if-eqz v0, :zaxor_hp_allow_wm_get
                    const/4 v0, 0x0
                    return-object v0
                    :zaxor_hp_allow_wm_get
                    nop
                """.trimIndent(),
            )
        }
    }
}

internal fun BytecodePatchContext.ensureHypicSdkTelemetryAndAdShieldHook() {
    val sdkTargets = listOf(
        "Lcom/google/firebase/analytics/FirebaseAnalytics;" to setOf("logEvent", "setCurrentScreen"),
        "Lcom/appsflyer/AppsFlyerLib;" to setOf("logEvent", "start"),
    )
    for ((clsName, methodNames) in sdkTargets) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        for (m in cls.methods) {
            if (m.name !in methodNames || m.returnType != "V" || m.implementation == null) continue
            if (m.implementation!!.instructions.any { it.toString().contains("HypicHooks;->shouldSuppressTelemetry") }) continue
            val lbl = "zaxor_hy_allow_" + m.name.hashCode().and(0xFFFF)
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->shouldSuppressTelemetry()Z
                    move-result v0
                    if-eqz v0, :$lbl
                    return-void
                    :$lbl
                    nop
                """.trimIndent(),
            )
        }
    }
}
