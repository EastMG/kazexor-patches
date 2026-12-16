/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/capcut/shared/CapCutHookEngine.kt
// Kotlin / Morphe Patcher / Clean-Room CapCut 20.6.0 VerifyError-safe & Section-22-compliant bytecode hooks

package app.zaxor.patches.capcut.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.zaxor.patches.capcut.shared.CapCutConstants.AIEFFECT_APP_UPGRADE_DIALOG_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.AI_CLIPPER_GUIDE_POPUP_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.AI_VOICE_GUIDE_POPUP_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.APPLOVIN_FULLSCREEN_ACTIVITY
import app.zaxor.patches.capcut.shared.CapCutConstants.APPLOVIN_IMMERSIVE_ACTIVITY
import app.zaxor.patches.capcut.shared.CapCutConstants.APP_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.AUTO_BACKUP_BANNER_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.AUTO_BACKUP_BANNER_V2_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.BUSINESS_AD_LOADER_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.CUTSAME_APP_UPGRADE_DIALOG_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.DELETE_EPILOGUE_DIALOG_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.EXPORT_ACTIVITY_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.EXTENSION_PREFIX
import app.zaxor.patches.capcut.shared.CapCutConstants.FIRST_LOGIN_ACTIVITY_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.GET_LOGIN_GUIDE_JOB_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.HELIOS_VALID_DOMAIN_MANAGER_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.HOME_BOT_BANNER_FRAGMENT_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.HOOKS_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.HUB_INTERSTITIAL_AD_LOADER_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.HUB_MIX_NATIVE_AD_LOADER_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.HUB_NATIVE_AD_LOADER_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.IMAGE_EXPORT_ACTIVITY_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.INTENT_SHARE_COMPONENT_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.ITEM_TRACK_LAYOUT_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.LYNX_VIDEO_DOCKER_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.LYNX_VIDEO_GUI_DOCKER_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.MAIN_APP_UPGRADE_DIALOG_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.MAIN_LYNX_ACTIVITY_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.MULTI_TRACK_LAYOUT_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.NATIVE_SIMPLE_VIDEO_PLAYER_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.REFERRAL_LOGIN_GUIDE_DIALOG_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.RESEARCH_WEB_ACTIVITY_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.SPLASH_AD_ACTIVITY
import app.zaxor.patches.capcut.shared.CapCutConstants.TRANS_LYNX_ACTIVITY_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.TRANS_WEB_ACTIVITY_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.VERSION_UPDATE_SERVICE_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.VERSION_UPDATE_TASK_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.VIBRATE_UTIL_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.VIDEO_HOST_PROXY_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.VIP_LOGIN_GUIDE_DIALOG_CLASS
import app.zaxor.patches.capcut.shared.CapCutConstants.WEB_ACTIVITY_CLASS
import app.zaxor.patches.shared.availableLocalScratchRegisters
import app.zaxor.patches.shared.injectSafeBooleanOverrideAtEntry
import app.zaxor.patches.shared.injectSafeFeatureMarker
import app.zaxor.patches.shared.injectSafePostSuperOnCreateInterceptor
import app.zaxor.patches.shared.injectSafeVoidGuardAtEntry
import app.zaxor.patches.shared.isParamIntactBefore
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

internal fun BytecodePatchContext.ensureCapCutAppCreateHook() {
    val appCls = mutableClassDefByOrNull(APP_CLASS) ?: return
    val onCreate = appCls.methods.firstOrNull {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
    } ?: appCls.methods.firstOrNull {
        it.name == "attachBaseContext" && it.returnType == "V" && it.implementation != null
    } ?: return
    val alreadyHooked = onCreate.implementation!!.instructions.any {
        it.toString().contains("CapCutHooks;->onApplicationCreate")
    }
    if (alreadyHooked) return
    onCreate.addInstructions(
        0,
        """
            invoke-static/range {p0 .. p0}, $HOOKS_CLASS->onApplicationCreate(Landroid/app/Application;)V
        """.trimIndent(),
    )
}

internal fun BytecodePatchContext.markCapCutFeatureApplied(featureId: String) {
    injectSafeFeatureMarker(APP_CLASS, HOOKS_CLASS, "markFeatureApplied", featureId)
}

/**
 * Clean-room free-tier Epilogue ("Default Ending") hooks replacing removed Section 22 subscriptionapi hooks.
 * Hooks verified CapCut 20.6.0 targets:
 * - `Lcom/vega/edit/video/view/MultiTrackLayout;->setNeedEpilogue(Z)V`
 * - `Lcom/vega/edit/video/view/MultiTrackLayout;->setEpilogueEnable(Z)V`
 * - `Lcom/vega/edit/video/view/ItemTrackLayout;->setEpilogueEnable(Z)V`
 * - `Lcom/vega/nativesettings/DeleteEpilogueTipDialog;->show()V`
 */
internal fun BytecodePatchContext.ensureDefaultEpilogueGuardHook() {
    val epilogueTargets = listOf(
        MULTI_TRACK_LAYOUT_CLASS to setOf("setNeedEpilogue", "setEpilogueEnable"),
        ITEM_TRACK_LAYOUT_CLASS to setOf("setEpilogueEnable"),
    )
    for ((clsName, methodNames) in epilogueTargets) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        for (m in cls.methods) {
            if (AccessFlags.STATIC.isSet(m.accessFlags)) continue
            if (m.name !in methodNames || m.returnType != "V") continue
            if (m.parameterTypes.size != 1 || m.parameterTypes[0].toString() != "Z") continue
            val impl = m.implementation ?: continue
            if (impl.instructions.any { it.toString().contains("CapCutHooks;->filterEpilogueEnabled") }) continue
            // Rewrites boolean parameter p1 in-place (0 local scratch registers required).
            m.addInstructions(
                0,
                """
                    invoke-static/range {p1 .. p1}, $HOOKS_CLASS->filterEpilogueEnabled(Z)Z
                    move-result p1
                """.trimIndent(),
            )
        }
    }

    val dialogCls = mutableClassDefByOrNull(DELETE_EPILOGUE_DIALOG_CLASS)
    if (dialogCls != null) {
        for (m in dialogCls.methods) {
            if (m.name == "show" && m.returnType == "V" && m.parameterTypes.isEmpty()) {
                m.injectSafeVoidGuardAtEntry(
                    HOOKS_CLASS,
                    "shouldSuppressDeleteEpilogueDialog",
                    "zaxor_cc_allow_epilogue_dlg",
                )
            }
        }
    }
}

internal fun BytecodePatchContext.ensureSplashAndAdActivityHook() {
    for (clsName in listOf(SPLASH_AD_ACTIVITY, APPLOVIN_FULLSCREEN_ACTIVITY, APPLOVIN_IMMERSIVE_ACTIVITY)) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        val onCreate = cls.methods.firstOrNull {
            it.name == "onCreate" &&
                it.returnType == "V" &&
                it.parameterTypes.size == 1 &&
                it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
                it.implementation != null
        } ?: continue
        val lbl = "zaxor_cc_allow_ad_" + clsName.hashCode().and(0xFFFF)
        onCreate.injectSafePostSuperOnCreateInterceptor(
            HOOKS_CLASS,
            "interceptSplashOrFullscreenAd",
            lbl,
            "interceptSplashOrFullscreenAdFallback",
        )
    }
}

internal fun BytecodePatchContext.ensureCapCutSdkTelemetryAndAdShieldHook() {
    val sdkTargets = listOf(
        "Lcom/google/firebase/analytics/FirebaseAnalytics;" to setOf("logEvent", "setCurrentScreen"),
        "Lcom/appsflyer/AppsFlyerLib;" to setOf("logEvent", "start"),
        "Lcom/google/android/gms/ads/AdLoader;" to setOf("loadAd", "loadAds"),
        "Lcom/facebook/appevents/AppEventsLogger;" to setOf("logEvent"),
    )
    for ((clsName, methodNames) in sdkTargets) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        for (m in cls.methods) {
            if (m.name !in methodNames || m.returnType != "V" || m.implementation == null) continue
            val lbl = "zaxor_cc_allow_" + (clsName.hashCode() xor m.name.hashCode()).and(0xFFFF)
            m.injectSafeVoidGuardAtEntry(HOOKS_CLASS, "shouldSuppressTelemetry", lbl)
        }
    }

    // Verified ByteDance internal HubAd & BusinessAd loaders in CapCut 20.6.0
    val internalAdLoaders = listOf(
        HUB_NATIVE_AD_LOADER_CLASS,
        HUB_INTERSTITIAL_AD_LOADER_CLASS,
        HUB_MIX_NATIVE_AD_LOADER_CLASS,
        BUSINESS_AD_LOADER_CLASS,
    )
    for (clsName in internalAdLoaders) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        for (m in cls.methods) {
            if (m.name == "<init>" || m.name == "<clinit>" || m.returnType != "V" || m.implementation == null) continue
            if (AccessFlags.ABSTRACT.isSet(m.accessFlags) || AccessFlags.SYNTHETIC.isSet(m.accessFlags)) continue
            val lbl = "zaxor_cc_hubad_" + (clsName.hashCode() xor m.name.hashCode()).and(0xFFFF)
            m.injectSafeVoidGuardAtEntry(HOOKS_CLASS, "shouldBlockInternalAds", lbl)
        }
    }

    // HomeBotBannerFragment promo banner suppression
    val bannerFrag = mutableClassDefByOrNull(HOME_BOT_BANNER_FRAGMENT_CLASS)
    val onViewCreated = bannerFrag?.methods?.firstOrNull {
        it.name == "onViewCreated" &&
            it.returnType == "V" &&
            it.parameterTypes.size == 2 &&
            it.parameterTypes[0].toString() == "Landroid/view/View;" &&
            it.implementation != null
    }
    if (onViewCreated != null &&
        onViewCreated.implementation!!.instructions.none { it.toString().contains("CapCutHooks;->onHomeBannerViewCreated") }
    ) {
        onViewCreated.addInstructions(
            0,
            """
                invoke-static/range {p1 .. p1}, $HOOKS_CLASS->onHomeBannerViewCreated(Landroid/view/View;)V
            """.trimIndent(),
        )
    }
}

internal fun BytecodePatchContext.ensureShareAndWebLinkSanitizerHook() {
    // 1. IntentShareComponent->c(Landroid/content/Intent;)Landroid/content/Intent;
    val shareCls = mutableClassDefByOrNull(INTENT_SHARE_COMPONENT_CLASS)
    if (shareCls != null) {
        for (m in shareCls.methods) {
            if (AccessFlags.STATIC.isSet(m.accessFlags)) continue
            if (m.returnType == "Landroid/content/Intent;" &&
                m.parameterTypes.size == 1 &&
                m.parameterTypes[0].toString() == "Landroid/content/Intent;" &&
                m.implementation != null
            ) {
                if (m.implementation!!.instructions.any { it.toString().contains("CapCutHooks;->sanitizeShareIntent") }) continue
                m.addInstructions(
                    0,
                    """
                        invoke-static/range {p1 .. p1}, $HOOKS_CLASS->sanitizeShareIntent(Landroid/content/Intent;)V
                    """.trimIndent(),
                )
            }
        }
    }

    // 2. WebActivity / TransWebActivity / ResearchActivity post-super onCreate URL sanitizer & phishing guard
    for (webClsName in listOf(WEB_ACTIVITY_CLASS, TRANS_WEB_ACTIVITY_CLASS, RESEARCH_WEB_ACTIVITY_CLASS)) {
        val cls = mutableClassDefByOrNull(webClsName) ?: continue
        val onCreate = cls.methods.firstOrNull {
            it.name == "onCreate" &&
                it.returnType == "V" &&
                it.parameterTypes.size == 1 &&
                it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
                it.implementation != null
        } ?: continue
        val lbl = "zaxor_cc_web_" + webClsName.hashCode().and(0xFFFF)
        onCreate.injectSafePostSuperOnCreateInterceptor(
            HOOKS_CLASS,
            "interceptWebActivityOnCreate",
            lbl,
            "sanitizeWebActivityIntent",
        )
    }
}

internal fun BytecodePatchContext.ensureScrubHapticAndTemplateMuteHook() {
    // 1. VibrateUtil timeline scrubbing haptic spam silencer
    val vibCls = mutableClassDefByOrNull(VIBRATE_UTIL_CLASS)
    if (vibCls != null) {
        for (m in vibCls.methods) {
            if (m.name == "<init>" || m.name == "<clinit>" || m.implementation == null) continue
            val lbl = "zaxor_cc_vib_" + (m.name.hashCode() xor m.parameterTypes.size).and(0xFFFF)
            if (m.returnType == "V") {
                m.injectSafeVoidGuardAtEntry(HOOKS_CLASS, "shouldSuppressScrubHaptics", lbl)
            } else if (m.returnType == "Z") {
                m.injectSafeBooleanOverrideAtEntry(HOOKS_CLASS, "shouldSuppressScrubHaptics", false, lbl)
            }
        }
    }

    // 2. Template feed & Lynx video preview auto-mute
    val muteTargets = listOf(
        NATIVE_SIMPLE_VIDEO_PLAYER_CLASS,
        LYNX_VIDEO_GUI_DOCKER_CLASS,
        LYNX_VIDEO_DOCKER_CLASS,
        VIDEO_HOST_PROXY_CLASS,
    )
    for (clsName in muteTargets) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        for (m in cls.methods) {
            if (AccessFlags.STATIC.isSet(m.accessFlags) || AccessFlags.ABSTRACT.isSet(m.accessFlags)) continue
            if (m.name != "setMuted" || m.returnType != "V") continue
            if (m.parameterTypes.size != 1 || m.parameterTypes[0].toString() != "Z") continue
            val impl = m.implementation ?: continue
            if (impl.instructions.any { it.toString().contains("CapCutHooks;->filterTemplateMuted") }) continue
            m.addInstructions(
                0,
                """
                    invoke-static/range {p1 .. p1}, $HOOKS_CLASS->filterTemplateMuted(Z)Z
                    move-result p1
                """.trimIndent(),
            )
        }
    }
}

internal fun BytecodePatchContext.ensureExportLifecycleAndDeclutterHook() {
    // 1. ExportActivity->l2(ExportState)V & ImageExportActivity->g2(ExportState)V completion/state hooks
    for (exportClsName in listOf(EXPORT_ACTIVITY_CLASS, IMAGE_EXPORT_ACTIVITY_CLASS)) {
        val cls = mutableClassDefByOrNull(exportClsName) ?: continue
        for (m in cls.methods) {
            if (AccessFlags.STATIC.isSet(m.accessFlags) || m.returnType != "V" || m.implementation == null) continue
            if (m.parameterTypes.size != 1 || m.parameterTypes[0].toString() != "Lcom/lemon/editexport/ExportState;") continue
            if (m.implementation!!.instructions.any { it.toString().contains("CapCutHooks;->onExportStateChanged") }) continue
            m.addInstructions(
                0,
                """
                    invoke-static/range {p0 .. p1}, $HOOKS_CLASS->onExportStateChanged(Landroid/app/Activity;Ljava/lang/Object;)V
                """.trimIndent(),
            )
        }
    }

    // 2. AutoBackupBannerView & AutoBackupBannerViewV2 post-constructor visibility collapse
    for (bannerClsName in listOf(AUTO_BACKUP_BANNER_CLASS, AUTO_BACKUP_BANNER_V2_CLASS)) {
        val cls = mutableClassDefByOrNull(bannerClsName) ?: continue
        for (m in cls.methods) {
            if (m.name != "<init>" || m.returnType != "V" || m.implementation == null) continue
            val insns = m.implementation!!.instructions.toList()
            if (insns.any { it.toString().contains("CapCutHooks;->onCloudBackupBannerCreated") }) continue
            for (idx in insns.indices.reversed()) {
                if (insns[idx].opcode == Opcode.RETURN_VOID && m.isParamIntactBefore(0, idx)) {
                    m.addInstructions(
                        idx,
                        """
                            invoke-static/range {p0 .. p0}, $HOOKS_CLASS->onCloudBackupBannerCreated(Landroid/view/View;)V
                        """.trimIndent(),
                    )
                }
            }
        }
    }

    // 3. AiClipperGuidePopup & AiVoiceGuidePopup onboarding tooltip silencers
    for (popupClsName in listOf(AI_CLIPPER_GUIDE_POPUP_CLASS, AI_VOICE_GUIDE_POPUP_CLASS)) {
        val cls = mutableClassDefByOrNull(popupClsName) ?: continue
        for (m in cls.methods) {
            if (m.name == "<init>" || m.name == "<clinit>" || m.returnType != "V" || m.implementation == null) continue
            val lbl = "zaxor_cc_popup_" + (popupClsName.hashCode() xor m.name.hashCode()).and(0xFFFF)
            m.injectSafeVoidGuardAtEntry(HOOKS_CLASS, "shouldSuppressTutorialTooltips", lbl)
        }
    }
}

internal fun BytecodePatchContext.ensureInAppUpdateBlockerHook() {
    val updateTargets = listOf(
        MAIN_APP_UPGRADE_DIALOG_CLASS,
        CUTSAME_APP_UPGRADE_DIALOG_CLASS,
        AIEFFECT_APP_UPGRADE_DIALOG_CLASS,
        VERSION_UPDATE_TASK_CLASS,
        VERSION_UPDATE_SERVICE_CLASS,
    )
    for (clsName in updateTargets) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        for (m in cls.methods) {
            if (m.name == "<init>" || m.name == "<clinit>" || m.returnType != "V" || m.implementation == null) continue
            if (AccessFlags.ABSTRACT.isSet(m.accessFlags) || AccessFlags.SYNTHETIC.isSet(m.accessFlags)) continue
            val lbl = "zaxor_cc_upd_" + (clsName.hashCode() xor m.name.hashCode()).and(0xFFFF)
            m.injectSafeVoidGuardAtEntry(HOOKS_CLASS, "shouldBlockInAppUpdate", lbl)
        }
    }
}

internal fun BytecodePatchContext.ensureLoginPromptBlockerHook() {
    val firstLoginCls = mutableClassDefByOrNull(FIRST_LOGIN_ACTIVITY_CLASS)
    val onCreate = firstLoginCls?.methods?.firstOrNull {
        it.name == "onCreate" &&
            it.returnType == "V" &&
            it.parameterTypes.size == 1 &&
            it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
            it.implementation != null
    }
    onCreate?.injectSafePostSuperOnCreateInterceptor(
        HOOKS_CLASS,
        "interceptFirstLoginActivity",
        "zaxor_cc_first_login",
        "interceptFirstLoginActivityFallback",
    )

    val loginDialogTargets = listOf(
        REFERRAL_LOGIN_GUIDE_DIALOG_CLASS,
        VIP_LOGIN_GUIDE_DIALOG_CLASS,
        GET_LOGIN_GUIDE_JOB_CLASS,
    )
    for (clsName in loginDialogTargets) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        for (m in cls.methods) {
            if (m.name == "<init>" || m.name == "<clinit>" || m.returnType != "V" || m.implementation == null) continue
            if (AccessFlags.ABSTRACT.isSet(m.accessFlags) || AccessFlags.SYNTHETIC.isSet(m.accessFlags)) continue
            val lbl = "zaxor_cc_login_" + (clsName.hashCode() xor m.name.hashCode()).and(0xFFFF)
            m.injectSafeVoidGuardAtEntry(HOOKS_CLASS, "shouldBlockLoginPrompts", lbl)
        }
    }
}

internal fun BytecodePatchContext.ensureUnsafePackageModalBlockerHook() {
    for (lynxClsName in listOf(TRANS_LYNX_ACTIVITY_CLASS, MAIN_LYNX_ACTIVITY_CLASS)) {
        val cls = mutableClassDefByOrNull(lynxClsName) ?: continue
        val onCreate = cls.methods.firstOrNull {
            it.name == "onCreate" &&
                it.returnType == "V" &&
                it.parameterTypes.size == 1 &&
                it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
                it.implementation != null
        } ?: continue
        val lbl = "zaxor_cc_lynx_" + lynxClsName.hashCode().and(0xFFFF)
        onCreate.injectSafePostSuperOnCreateInterceptor(
            HOOKS_CLASS,
            "interceptLynxActivityOnCreate",
            lbl,
            "interceptLynxActivityOnCreateFallback",
        )
    }
}

internal fun BytecodePatchContext.ensureFunctionalNetworkHostsHook() {
    val cls = mutableClassDefByOrNull(HELIOS_VALID_DOMAIN_MANAGER_CLASS) ?: return
    for (m in cls.methods) {
        if (!AccessFlags.STATIC.isSet(m.accessFlags) || m.returnType != "Z" || m.implementation == null) continue
        if (m.parameterTypes.isEmpty() || m.parameterTypes[0].toString() != "Ljava/lang/String;") continue
        if (m.name != "a" && m.name != "d") continue
        if (m.availableLocalScratchRegisters() <= 0) continue
        val insns = m.implementation!!.instructions
        if (insns.any { it.toString().contains("CapCutHooks;->shouldAllowFunctionalHost") }) continue
        val lbl = "zaxor_cc_host_normal_" + m.name
        m.addInstructionsWithLabels(
            0,
            """
                invoke-static/range {p0 .. p0}, $HOOKS_CLASS->shouldAllowFunctionalHost(Ljava/lang/String;)Z
                move-result v0
                if-eqz v0, :$lbl
                const/4 v0, 0x1
                return v0
                :$lbl
                nop
            """.trimIndent(),
        )
    }
}

private val HAS_TRANSPORT_STATIC_TARGET = ImmutableMethodReference(
    HOOKS_CLASS,
    "filterNetworkTransport",
    listOf("Landroid/net/NetworkCapabilities;", "I"),
    "Z",
)

private val PROXY_PROP_STATIC_TARGET = ImmutableMethodReference(
    HOOKS_CLASS,
    "filterProxySystemProperty",
    listOf("Ljava/lang/String;"),
    "Ljava/lang/String;",
)

private fun MutableMethod.replaceInvokeWithStatic(
    index: Int,
    instruction: Instruction,
    staticTarget: ImmutableMethodReference,
): Boolean {
    val replacement = when (instruction.opcode) {
        Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_STATIC -> {
            val ins = instruction as FiveRegisterInstruction
            BuilderInstruction35c(
                Opcode.INVOKE_STATIC,
                ins.registerCount,
                ins.registerC,
                ins.registerD,
                ins.registerE,
                ins.registerF,
                ins.registerG,
                staticTarget,
            )
        }
        Opcode.INVOKE_VIRTUAL_RANGE, Opcode.INVOKE_STATIC_RANGE -> {
            val ins = instruction as RegisterRangeInstruction
            BuilderInstruction3rc(
                Opcode.INVOKE_STATIC_RANGE,
                ins.startRegister,
                ins.registerCount,
                staticTarget,
            )
        }
        else -> return false
    }
    replaceInstruction(index, replacement)
    return true
}

internal fun BytecodePatchContext.ensureVpnAndProxyCompatibilityHook() {
    classDefForEach { classDef ->
        val type = classDef.type
        if (type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        if (!type.startsWith("Lcom/vega/") &&
            !type.startsWith("Lcom/lemon/") &&
            !type.startsWith("Lcn/capcut/") &&
            !type.startsWith("Lcom/bytedance/")
        ) {
            return@classDefForEach
        }
        val needsHook = classDef.methods.any { m ->
            val impl = m.implementation ?: return@any false
            impl.instructions.any { ins ->
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return@any false
                (ref.definingClass == "Landroid/net/NetworkCapabilities;" && ref.name == "hasTransport") ||
                    (ref.definingClass == "Ljava/lang/System;" && ref.name == "getProperty")
            }
        }
        if (!needsHook) return@classDefForEach
        val mutCls = mutableClassDefBy(classDef)
        for (m in mutCls.methods) {
            val impl = m.implementation ?: continue
            val insns = impl.instructions.toList()
            for (i in insns.indices.reversed()) {
                val ins = insns[i]
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                when {
                    ref.definingClass == "Landroid/net/NetworkCapabilities;" &&
                        ref.name == "hasTransport" &&
                        ref.parameterTypes.size == 1 &&
                        ref.returnType == "Z" -> {
                        m.replaceInvokeWithStatic(i, ins, HAS_TRANSPORT_STATIC_TARGET)
                    }
                    ref.definingClass == "Ljava/lang/System;" &&
                        ref.name == "getProperty" &&
                        ref.parameterTypes.size == 1 &&
                        ref.parameterTypes[0].toString() == "Ljava/lang/String;" &&
                        ref.returnType == "Ljava/lang/String;" -> {
                        m.replaceInvokeWithStatic(i, ins, PROXY_PROP_STATIC_TARGET)
                    }
                }
            }
        }
    }
}
