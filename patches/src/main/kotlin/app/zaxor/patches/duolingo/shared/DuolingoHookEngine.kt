/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/duolingo/shared/DuolingoHookEngine.kt

package app.zaxor.patches.duolingo.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.zaxor.patches.duolingo.shared.DuolingoConstants.APP_CLASS
import app.zaxor.patches.duolingo.shared.DuolingoConstants.EXTENSION_PREFIX
import app.zaxor.patches.duolingo.shared.DuolingoConstants.HOOKS_CLASS
import app.zaxor.patches.shared.injectSafeBooleanOverrideAtEntry
import app.zaxor.patches.shared.injectSafeFeatureMarker
import app.zaxor.patches.shared.injectSafePostSuperOnCreateInterceptor
import app.zaxor.patches.shared.injectSafeVoidGuardAtEntry
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal fun BytecodePatchContext.ensureDuolingoAppCreateHook() {
    val appCls = mutableClassDefByOrNull(APP_CLASS) ?: return
    val onCreate = appCls.methods.firstOrNull {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
    } ?: appCls.methods.firstOrNull {
        it.name == "attachBaseContext" && it.returnType == "V" && it.implementation != null
    } ?: return
    if (onCreate.implementation!!.instructions.any { it.toString().contains("DuolingoHooks;->onApplicationCreate") }) return
    onCreate.addInstructions(
        0,
        """
            invoke-static/range {p0 .. p0}, $HOOKS_CLASS->onApplicationCreate(Landroid/app/Application;)V
        """.trimIndent(),
    )
}

internal fun BytecodePatchContext.markDuolingoFeatureApplied(featureId: String) {
    injectSafeFeatureMarker(APP_CLASS, HOOKS_CLASS, "markFeatureApplied", featureId)
}

internal fun BytecodePatchContext.ensureDuolingoAdActivityHook() {
    val commercialAdActivities = listOf(
        "Lcom/bytedance/sdk/openadsdk/activity/single/TTAdActivity;",
        "Lcom/bytedance/sdk/openadsdk/activity/single/TTFullScreenVideoActivity;",
        "Lcom/bytedance/sdk/openadsdk/activity/single/TTFullScreenExpressVideoActivity;",
        "Lcom/bytedance/sdk/openadsdk/activity/single/TTRewardVideoActivity;",
        "Lcom/bytedance/sdk/openadsdk/activity/single/TTAppOpenAdActivity;",
        "Lcom/google/android/gms/ads/AdActivity;",
        "Lcom/ironsource/sdk/controller/ControllerActivity;",
        "Lcom/ironsource/sdk/controller/InterstitialActivity;",
        "Lcom/moloco/sdk/xenoss/sdkdevkit/android/adrenderer/internal/vast/VastActivity;",
        "Lcom/moloco/sdk/xenoss/sdkdevkit/android/adrenderer/internal/mraid/MraidActivity;",
        "Lcom/moloco/sdk/xenoss/sdkdevkit/android/adrenderer/internal/staticrenderer/StaticAdActivity;",
        "Lcom/moloco/sdk/xenoss/sdkdevkit/android/adrenderer/internal/templates/renderer/fullscreen/FullscreenWebviewActivity;",
        "Lcom/facebook/ads/AudienceNetworkActivity;",
        "Lcom/duolingo/feature/ads/CustomNativeAdActivity;",
        "Lcom/duolingo/feature/ads/FullscreenNetworkNativeAdActivity;",
        "Lcom/duolingo/feature/ads/sponsored/SponsoredInStreamAdActivity;",
    )
    for ((idx, clsName) in commercialAdActivities.withIndex()) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        val onCreate = cls.methods.firstOrNull {
            it.name == "onCreate" && it.returnType == "V" &&
                it.parameterTypes.size == 1 && it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
                it.implementation != null
        } ?: continue
        onCreate.injectSafePostSuperOnCreateInterceptor(
            HOOKS_CLASS,
            "interceptAdActivity",
            "zaxor_dl_allow_ad_$idx",
            "onAdActivityCreated",
        )
    }

    val promoUpsellActivities = listOf(
        "Lcom/duolingo/sessionend/ads/PlusPromoVideoActivity;",
        "Lcom/duolingo/feature/ads/promovideo/PlusPromoVideoComposeActivity;",
        "Lcom/duolingo/sessionend/immersive/ImmersivePlusIntroActivity;",
        "Lcom/duolingo/sessionend/immersive/ImmersiveReassuranceActivity;",
        "Lcom/duolingo/sessionend/immersive/ExtendedImmersiveForTopLearnersActivity;",
    )
    for ((idx, clsName) in promoUpsellActivities.withIndex()) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        val onCreate = cls.methods.firstOrNull {
            it.name == "onCreate" && it.returnType == "V" &&
                it.parameterTypes.size == 1 && it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
                it.implementation != null
        } ?: continue
        onCreate.injectSafePostSuperOnCreateInterceptor(
            HOOKS_CLASS,
            "interceptPromoUpsellActivity",
            "zaxor_dl_allow_promo_$idx",
            "onPromoUpsellActivityCreated",
        )
    }
}

internal fun BytecodePatchContext.ensureDuolingoSdkTelemetryAndAdShieldHook() {
    val sdkTargets = listOf(
        "Lio/sentry/android/core/SentryAndroid;" to setOf("init"),
        "Lcom/google/firebase/analytics/FirebaseAnalytics;" to setOf("logEvent", "setCurrentScreen"),
        "Lcom/appsflyer/AppsFlyerLib;" to setOf("logEvent", "start"),
        "Lcom/adjust/sdk/Adjust;" to setOf("trackEvent", "onCreate"),
        "Lcom/google/android/gms/ads/AdLoader;" to setOf("loadAd", "loadAds"),
        "Lcom/facebook/appevents/AppEventsLogger;" to setOf("logEvent"),
    )
    var idx = 0
    for ((clsName, methodNames) in sdkTargets) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        for (m in cls.methods) {
            if (m.name !in methodNames || m.returnType != "V" || m.implementation == null) continue
            idx++
            m.injectSafeVoidGuardAtEntry(
                HOOKS_CLASS,
                "shouldSuppressTelemetry",
                "zaxor_dl_allow_sdk_$idx",
            )
        }
    }

    val configCls = mutableClassDefByOrNull("Lcom/duolingo/core/config/Config;")
    configCls?.methods?.forEachIndexed { mIdx, m ->
        if ((m.name == "getAppUpdateWall" || m.name == "isUpdateRequired") &&
            m.parameterTypes.isEmpty() &&
            m.returnType == "Z" &&
            m.implementation != null
        ) {
            m.injectSafeBooleanOverrideAtEntry(
                HOOKS_CLASS,
                "shouldSuppressUpdateWall",
                false,
                "zaxor_dl_allow_uwall_$mIdx",
            )
        }
    }
}

internal fun BytecodePatchContext.ensureDuolingoLearnerErgonomicsHook() {
    val animTargets = listOf(
        "Lapp/rive/runtime/kotlin/RiveAnimationView;" to setOf("play"),
        "Lcom/duolingo/core/animation/view/lottie/LottieAnimationView;" to setOf("playAnimation", "play"),
        "Lcom/duolingo/core/animation/view/rlottie/RLottieAnimationView;" to setOf("playAnimation", "play"),
    )
    var animIdx = 0
    for ((clsName, methodNames) in animTargets) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        for (m in cls.methods) {
            if (m.name in methodNames && m.returnType == "V" && m.implementation != null) {
                animIdx++
                m.injectSafeVoidGuardAtEntry(
                    HOOKS_CLASS,
                    "shouldReduceMascotAnimations",
                    "zaxor_dl_allow_anim_$animIdx",
                )
            }
        }
    }

    val cdsCls = mutableClassDefByOrNull("Lcom/duolingo/core/challenges/ChallengeDisplaySettings;")
    val cdsInit = cdsCls?.methods?.firstOrNull {
        it.name == "<init>" &&
            it.returnType == "V" &&
            it.parameterTypes.size == 3 &&
            it.parameterTypes[0].toString() == "I" &&
            it.parameterTypes[1].toString() == "Z" &&
            it.parameterTypes[2].toString() == "Z" &&
            it.implementation != null
    }
    if (cdsInit != null) {
        val impl = cdsInit.implementation!!
        if (impl.registerCount <= 16 &&
            impl.instructions.none { it.toString().contains("DuolingoHooks;->resolveInputModeToggle") }
        ) {
            cdsInit.addInstructions(
                0,
                """
                    invoke-static {p2, p3}, $HOOKS_CLASS->resolveInputModeToggle(ZZ)Z
                    move-result p3
                """.trimIndent(),
            )
        }
    }

    val targetCallerClasses = mutableListOf<String>()
    classDefForEach { cls ->
        if (!cls.type.startsWith("Lcom/duolingo/") || cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        val hits = cls.methods.any { m ->
            m.implementation?.instructions?.any { insn ->
                (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                    ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                        ref.definingClass == "Landroid/media/MediaPlayer;" &&
                            ref.name == "start" &&
                            ref.parameterTypes.isEmpty() &&
                            ref.returnType == "V"
                    } == true
            } == true
        }
        if (hits) targetCallerClasses += cls.type
    }

    for (owner in targetCallerClasses) {
        val mutCls = mutableClassDefByOrNull(owner) ?: continue
        for (m in mutCls.methods) {
            val insns = m.implementation?.instructions?.toList() ?: continue
            for (i in insns.indices) {
                val insn = insns[i]
                if (insn.opcode != Opcode.INVOKE_VIRTUAL && insn.opcode != Opcode.INVOKE_VIRTUAL_RANGE) continue
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (ref.definingClass != "Landroid/media/MediaPlayer;" ||
                    ref.name != "start" ||
                    ref.parameterTypes.isNotEmpty() ||
                    ref.returnType != "V"
                ) {
                    continue
                }
                if (insn.opcode == Opcode.INVOKE_VIRTUAL && insn is FiveRegisterInstruction && insn.registerCount == 1) {
                    val r = insn.registerC
                    if (r in 0..15) {
                        m.replaceInstruction(
                            i,
                            "invoke-static {v$r}, $HOOKS_CLASS->interceptMediaPlayerStart(Landroid/media/MediaPlayer;)V",
                        )
                    }
                } else if (insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE && insn is RegisterRangeInstruction && insn.registerCount == 1) {
                    val r = insn.startRegister
                    m.replaceInstruction(
                        i,
                        "invoke-static/range {v$r .. v$r}, $HOOKS_CLASS->interceptMediaPlayerStart(Landroid/media/MediaPlayer;)V",
                    )
                }
            }
        }
    }
}
