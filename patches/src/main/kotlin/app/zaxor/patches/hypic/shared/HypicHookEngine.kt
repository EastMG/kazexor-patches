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
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.zaxor.patches.hypic.shared.HypicConstants.APP_CLASS
import app.zaxor.patches.hypic.shared.HypicConstants.EXTENSION_PREFIX
import app.zaxor.patches.hypic.shared.HypicConstants.HOOKS_CLASS
import app.zaxor.patches.photos.shared.PhotosPatchKernel
import app.zaxor.patches.shared.isParamIntact
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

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

internal fun markHypicFeatureApplied(featureId: String) {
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

    val wmCfgCls = mutableClassDefByOrNull("Lcom/xt/retouch/config/api/model/RemoveWaterMarkSettingConfig;")
    if (wmCfgCls != null) {
        for (m in wmCfgCls.methods) {
            if (m.returnType != "Z" || m.parameterTypes.isNotEmpty() || m.implementation == null) continue
            if (m.hypicLocalRegisterCount() < 1) continue
            if (m.implementation!!.instructions.any { it.toString().contains("HypicHooks;->shouldBlockExportWatermark") }) continue
            val lbl = "zaxor_hp_allow_wm_cfg_${m.name.hashCode().and(0xFFFF)}"
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->shouldBlockExportWatermark()Z
                    move-result v0
                    if-eqz v0, :$lbl
                    const/4 v0, 0x0
                    return v0
                    :$lbl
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

private fun Instruction.hypicStringRef(): String? =
    ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

private fun Method.hypicHasString(target: String): Boolean =
    implementation?.instructions?.any { it.hypicStringRef() == target } == true

private fun ClassDef.hypicHasString(target: String): Boolean =
    methods.any { it.hypicHasString(target) }

private fun MutableMethod.hypicLocalRegisterCount(): Int {
    val impl = implementation ?: return 0
    val thisReg = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    val paramRegs = parameterTypes.sumOf { t ->
        val d = t.toString()
        if (d == "J" || d == "D") 2 else 1
    }
    return impl.registerCount - (thisReg + paramRegs)
}

internal fun BytecodePatchContext.ensureHypicUnlockPremiumHook() {
    val userDetailCls = mutableClassDefByOrNull("Lcom/lemon/lv/clipmonetize/data/UserDetailInfo;")
    if (userDetailCls != null) {
        val trueGetters = setOf("isVipUser", "getFlag", "isDidVipUser")
        val longEndGetters = setOf("getVipRealEnd", "getBenefitEndAt", "getSvipEndTime")
        for (m in userDetailCls.methods) {
            if (m.parameterTypes.isNotEmpty() || m.implementation == null) continue
            if (m.name in trueGetters && m.returnType == "Z" && m.hypicLocalRegisterCount() >= 1) {
                if (m.implementation!!.instructions.any { it.toString().contains("HypicHooks;->shouldUnlockPremium") }) continue
                val lbl = "zaxor_hp_vip_${m.name}"
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $HOOKS_CLASS->shouldUnlockPremium()Z
                        move-result v0
                        if-eqz v0, :$lbl
                        const/4 v0, 0x1
                        return v0
                        :$lbl
                        nop
                    """.trimIndent(),
                )
            } else if (m.name == "getCurVipLevel" && m.returnType == "Ljava/lang/String;" && m.hypicLocalRegisterCount() >= 1) {
                if (m.implementation!!.instructions.any { it.toString().contains("HypicHooks;->shouldUnlockPremium") }) continue
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $HOOKS_CLASS->shouldUnlockPremium()Z
                        move-result v0
                        if-eqz v0, :zaxor_hp_vip_lvl
                        const-string v0, "vip_level_2"
                        return-object v0
                        :zaxor_hp_vip_lvl
                        nop
                    """.trimIndent(),
                )
            } else if (m.name in longEndGetters && m.returnType == "J" && m.hypicLocalRegisterCount() >= 2) {
                if (m.implementation!!.instructions.any { it.toString().contains("HypicHooks;->shouldUnlockPremium") }) continue
                val lbl = "zaxor_hp_vip_end_${m.name}"
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $HOOKS_CLASS->shouldUnlockPremium()Z
                        move-result v0
                        if-eqz v0, :$lbl
                        const-wide v0, 0xf4865700L
                        return-wide v0
                        :$lbl
                        nop
                    """.trimIndent(),
                )
            }
        }
    }

    val vipStateCls = mutableClassDefByOrNull("Lcom/lemon/lv/clipmonetize/data/VipState;")
    if (vipStateCls != null) {
        val m = vipStateCls.methods.firstOrNull {
            it.name == "isAnyVIP" && it.returnType == "Z" && it.parameterTypes.isEmpty() && it.implementation != null
        }
        if (m != null && m.hypicLocalRegisterCount() >= 1 &&
            m.implementation!!.instructions.none { it.toString().contains("HypicHooks;->shouldUnlockPremium") }
        ) {
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->shouldUnlockPremium()Z
                    move-result v0
                    if-eqz v0, :zaxor_hp_any_vip
                    const/4 v0, 0x1
                    return v0
                    :zaxor_hp_any_vip
                    nop
                """.trimIndent(),
            )
        }
    }

    val vipManagerImplTypes = mutableListOf<String>()
    classDefForEach { cls ->
        if (!cls.type.startsWith(EXTENSION_PREFIX) && cls.superclass == "Lcom/xt/retouch/gen/VipManager;") {
            vipManagerImplTypes += cls.type
        }
    }
    for (clsType in vipManagerImplTypes) {
        val mutCls = mutableClassDefBy(clsType)
        for (m in mutCls.methods) {
            if (m.returnType != "Z" || m.implementation == null || m.hypicLocalRegisterCount() < 1) continue
            if (m.name != "isVip" && m.name != "isFree") continue
            if (m.implementation!!.instructions.any { it.toString().contains("HypicHooks;->shouldUnlockPremium") }) continue
            val lbl = "zaxor_hp_vm_${m.name}"
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->shouldUnlockPremium()Z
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

    val benefitInfoCls = mutableClassDefByOrNull("Lcom/xt/retouch/subscribe/api/data/VipBenefitInfo;")
    if (benefitInfoCls != null) {
        for (m in benefitInfoCls.methods) {
            if (m.name != "getPayList" && m.name != "getSelectedPayResource") continue
            if (m.returnType != "Ljava/util/List;" || m.parameterTypes.isNotEmpty() || m.implementation == null) continue
            if (m.hypicLocalRegisterCount() < 1) continue
            if (m.implementation!!.instructions.any { it.toString().contains("HypicHooks;->shouldUnlockPremium") }) continue
            val lbl = "zaxor_hp_pay_${m.name}"
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->shouldUnlockPremium()Z
                    move-result v0
                    if-eqz v0, :$lbl
                    invoke-static {}, $HOOKS_CLASS->emptyPayList()Ljava/util/List;
                    move-result-object v0
                    return-object v0
                    :$lbl
                    nop
                """.trimIndent(),
            )
        }
    }

    // Structurally locate ClipMonetize central entitlement manager ("strategyViewModel", "userViewModel", "benefitResourceManager")
    val monetizeMgrTypes = mutableListOf<String>()
    classDefForEach { cls ->
        if (!cls.type.startsWith(EXTENSION_PREFIX) &&
            cls.hypicHasString("strategyViewModel") &&
            cls.hypicHasString("userViewModel") &&
            cls.hypicHasString("benefitResourceManager")
        ) {
            monetizeMgrTypes += cls.type
        }
    }
    for (clsType in monetizeMgrTypes) {
        val mutCls = mutableClassDefBy(clsType)
        for (m in mutCls.methods) {
            if (m.implementation == null || m.hypicLocalRegisterCount() < 1) continue
            if (m.implementation!!.instructions.any { it.toString().contains("HypicHooks;->shouldUnlockPremium") }) continue
            if (m.returnType == "Lcom/lemon/lv/clipmonetize/data/VipState;" && m.parameterTypes.isEmpty()) {
                val lbl = "zaxor_hp_cm_state_${m.name.hashCode().and(0xFFFF)}"
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $HOOKS_CLASS->shouldUnlockPremium()Z
                        move-result v0
                        if-eqz v0, :$lbl
                        sget-object v0, Lcom/lemon/lv/clipmonetize/data/VipState;->SVIP:Lcom/lemon/lv/clipmonetize/data/VipState;
                        return-object v0
                        :$lbl
                        nop
                    """.trimIndent(),
                )
            } else if (m.returnType == "Z" &&
                (m.parameterTypes.isEmpty() || m.parameterTypes.map(CharSequence::toString) == listOf("Z"))
            ) {
                val lbl = "zaxor_hp_cm_vip_${m.name.hashCode().and(0xFFFF)}"
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $HOOKS_CLASS->shouldUnlockPremium()Z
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
    }
}

internal fun BytecodePatchContext.ensureHypicUpgradePromoSuppressorHook() {
    val userDetailCls = mutableClassDefByOrNull("Lcom/lemon/lv/clipmonetize/data/UserDetailInfo;")
    if (userDetailCls != null) {
        val trialGetters = setOf("getCanFreeTrial", "isFreeTrial", "getFreeTrial")
        for (m in userDetailCls.methods) {
            if (m.name !in trialGetters || m.returnType != "Z" || m.parameterTypes.isNotEmpty()) continue
            if (m.implementation == null || m.hypicLocalRegisterCount() < 1) continue
            if (m.implementation!!.instructions.any { it.toString().contains("HypicHooks;->shouldHideUpgradePromotions") }) continue
            val lbl = "zaxor_hp_ft_${m.name}"
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->shouldHideUpgradePromotions()Z
                    move-result v0
                    if-eqz v0, :$lbl
                    const/4 v0, 0x0
                    return v0
                    :$lbl
                    nop
                """.trimIndent(),
            )
        }
    }

    val subTipCls = mutableClassDefByOrNull("Lcom/xt/retouch/edit/base/view/SubscribeTip;")
    if (subTipCls != null) {
        for (m in subTipCls.methods) {
            if (m.name != "<init>" || m.returnType != "V" || m.implementation == null) continue
            if (!m.isParamIntact(0)) continue
            val insns = m.implementation!!.instructions
            if (insns.any { it.toString().contains("HypicHooks;->hideSubscribeTipIfEnabled") }) continue
            val retIdx = insns.indexOfLast { it.opcode == Opcode.RETURN_VOID }.takeIf { it >= 0 } ?: continue
            m.addInstructions(
                retIdx,
                """
                    invoke-static/range {p0 .. p0}, $HOOKS_CLASS->hideSubscribeTipIfEnabled(Landroid/view/View;)V
                """.trimIndent(),
            )
        }
    }

    val composeSubCls = mutableClassDefByOrNull("Lcom/xt/retouch/applauncher/module/commerce/HypicComposeSubscribeActivity;")
    if (composeSubCls != null) {
        val onCreate = composeSubCls.methods.firstOrNull {
            it.name == "onCreate" && it.returnType == "V" && it.implementation != null
        }
        if (onCreate != null && onCreate.isParamIntact(0)) {
            val insns = onCreate.implementation!!.instructions
            if (insns.none { it.toString().contains("HypicHooks;->shouldAutoCloseSubscribeActivity") }) {
                val retIdx = insns.indexOfLast { it.opcode == Opcode.RETURN_VOID }.takeIf { it >= 0 }
                if (retIdx != null) {
                    onCreate.addInstructions(
                        retIdx,
                        """
                            invoke-static/range {p0 .. p0}, $HOOKS_CLASS->shouldAutoCloseSubscribeActivity(Landroid/app/Activity;)Z
                        """.trimIndent(),
                    )
                }
            }
        }
    }

    val unitFieldName = classDefByOrNull("Lkotlin/Unit;")
        ?.staticFields
        ?.firstOrNull { it.type == "Lkotlin/Unit;" }
        ?.name
    if (unitFieldName != null) {
        val ftLogicTypes = mutableListOf<String>()
        classDefForEach { cls ->
            if (!cls.type.startsWith(EXTENSION_PREFIX) &&
                cls.hypicHasString("FreeTrialLogic") &&
                cls.hypicHasString("hypic_free_trial_popup")
            ) {
                ftLogicTypes += cls.type
            }
        }
        for (clsType in ftLogicTypes) {
            val mutCls = mutableClassDefBy(clsType)
            for (m in mutCls.methods) {
                if (m.returnType != "Ljava/lang/Object;" || m.implementation == null || m.hypicLocalRegisterCount() < 1) continue
                val isPopupEntry = m.hypicHasString("tryShowSubscribeFreeTrialDialog") ||
                    m.hypicHasString("hypic_free_trial_popup") ||
                    m.hypicHasString("show KMP FT page")
                if (!isPopupEntry) continue
                if (m.implementation!!.instructions.any { it.toString().contains("HypicHooks;->shouldHideUpgradePromotions") }) continue
                val lbl = "zaxor_hp_ftpop_${m.name.hashCode().and(0xFFFF)}"
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $HOOKS_CLASS->shouldHideUpgradePromotions()Z
                        move-result v0
                        if-eqz v0, :$lbl
                        sget-object v0, Lkotlin/Unit;->$unitFieldName:Lkotlin/Unit;
                        return-object v0
                        :$lbl
                        nop
                    """.trimIndent(),
                )
            }
        }
    }
}

internal fun BytecodePatchContext.ensureHypicReinstallPromptRemoverHook() {
    // 1. Short-circuit CrackingInterceptor.intercept() to pure chain.proceed(chain.request()) passthrough
    val crackingTypes = mutableListOf<String>()
    classDefForEach { cls ->
        if (!cls.type.startsWith(EXTENSION_PREFIX) &&
            cls.hypicHasString("CrackingInterceptor") &&
            cls.hypicHasString("riskModalVisible")
        ) {
            crackingTypes += cls.type
        }
    }
    for (clsType in crackingTypes) {
        val mutCls = mutableClassDefBy(clsType)
        for (m in mutCls.methods) {
            if (m.implementation == null) continue
            if (m.name == "intercept" &&
                m.returnType == "Lcom/bytedance/retrofit2/SsResponse;" &&
                m.parameterTypes.map(CharSequence::toString) == listOf("Lcom/bytedance/retrofit2/intercept/Interceptor\$Chain;") &&
                m.hypicLocalRegisterCount() >= 2
            ) {
                if (m.implementation!!.instructions.any { it.toString().contains("HypicHooks;->shouldBlockReinstallPrompt") }) continue
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $HOOKS_CLASS->shouldBlockReinstallPrompt()Z
                        move-result v0
                        if-eqz v0, :zaxor_hp_crack_intercept
                        move-object/from16 v1, p1
                        invoke-interface {v1}, Lcom/bytedance/retrofit2/intercept/Interceptor${'$'}Chain;->request()Lcom/bytedance/retrofit2/client/Request;
                        move-result-object v0
                        invoke-interface {v1, v0}, Lcom/bytedance/retrofit2/intercept/Interceptor${'$'}Chain;->proceed(Lcom/bytedance/retrofit2/client/Request;)Lcom/bytedance/retrofit2/SsResponse;
                        move-result-object v0
                        return-object v0
                        :zaxor_hp_crack_intercept
                        nop
                    """.trimIndent(),
                )
            } else if (m.returnType == "Z" &&
                m.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") &&
                m.hypicHasString("-5") &&
                m.hypicHasString("34010421") &&
                m.hypicLocalRegisterCount() >= 1
            ) {
                if (m.implementation!!.instructions.any { it.toString().contains("HypicHooks;->shouldBlockReinstallPrompt") }) continue
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $HOOKS_CLASS->shouldBlockReinstallPrompt()Z
                        move-result v0
                        if-eqz v0, :zaxor_hp_crack_code
                        const/4 v0, 0x0
                        return v0
                        :zaxor_hp_crack_code
                        nop
                    """.trimIndent(),
                )
            } else if (m.returnType == "V" &&
                m.parameterTypes.map(CharSequence::toString) == listOf("I") &&
                m.hypicLocalRegisterCount() >= 1
            ) {
                if (m.implementation!!.instructions.any { it.toString().contains("HypicHooks;->shouldBlockReinstallPrompt") }) continue
                m.addInstructionsWithLabels(
                    0,
                    """
                        invoke-static {}, $HOOKS_CLASS->shouldBlockReinstallPrompt()Z
                        move-result v0
                        if-eqz v0, :zaxor_hp_crack_modal
                        return-void
                        :zaxor_hp_crack_modal
                        nop
                    """.trimIndent(),
                )
            }
        }
    }

    // 2. Force CrackingInterceptConfig.open = 0 so the cracking interceptor stays disabled at config level
    val crackConfigTypes = mutableListOf<String>()
    classDefForEach { cls ->
        if (!cls.type.startsWith(EXTENSION_PREFIX) && cls.hypicHasString("CrackingInterceptConfig(open=")) {
            crackConfigTypes += cls.type
        }
    }
    for (clsType in crackConfigTypes) {
        val mutCls = mutableClassDefBy(clsType)
        for (m in mutCls.methods) {
            if (m.returnType != "I" || m.parameterTypes.isNotEmpty() || m.name == "hashCode") continue
            if (m.implementation == null || m.hypicLocalRegisterCount() < 1) continue
            if (m.implementation!!.instructions.any { it.toString().contains("HypicHooks;->shouldBlockReinstallPrompt") }) continue
            val lbl = "zaxor_hp_crack_cfg_${m.name.hashCode().and(0xFFFF)}"
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->shouldBlockReinstallPrompt()Z
                    move-result v0
                    if-eqz v0, :$lbl
                    const/4 v0, 0x0
                    return v0
                    :$lbl
                    nop
                """.trimIndent(),
            )
        }
    }

    // 3. Guard clearDataCache / clearTemplateCache callback so saved projects & app data are never wiped
    val clearCacheTypes = mutableListOf<String>()
    classDefForEach { cls ->
        if (!cls.type.startsWith(EXTENSION_PREFIX) &&
            cls.hypicHasString("ComponentCoreModule") &&
            cls.hypicHasString("clearDataCache")
        ) {
            clearCacheTypes += cls.type
        }
    }
    for (clsType in clearCacheTypes) {
        val mutCls = mutableClassDefBy(clsType)
        for (m in mutCls.methods) {
            if (m.returnType != "V" || m.parameterTypes.isNotEmpty() || m.implementation == null) continue
            if (!m.hypicHasString("clearDataCache") && !m.hypicHasString("clearTemplateCache")) continue
            if (m.hypicLocalRegisterCount() < 1) continue
            if (m.implementation!!.instructions.any { it.toString().contains("HypicHooks;->shouldBlockReinstallPrompt") }) continue
            val lbl = "zaxor_hp_keep_data_${m.name.hashCode().and(0xFFFF)}"
            m.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $HOOKS_CLASS->shouldBlockReinstallPrompt()Z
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

internal fun ensureHypicGmsCoreBytecodeHook(routeTable: PhotosPatchKernel.MicroGRouteTable?) {
    if (routeTable != null) {
        val candidateTypes = mutableListOf<String>()
        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            val hasHit = cls.methods.any { m ->
                m.implementation?.instructions?.any { insn ->
                    (insn.opcode == Opcode.CONST_STRING || insn.opcode == Opcode.CONST_STRING_JUMBO) &&
                        insn.hypicStringRef()?.let(routeTable::mapDexString) != null
                } == true
            }
            if (hasHit) candidateTypes += cls.type
        }
        for (clsType in candidateTypes) {
            val mutCls = mutableClassDefBy(clsType)
            for (mutMethod in mutCls.methods) {
                val insns = mutMethod.implementation?.instructions?.toList() ?: continue
                for (i in insns.indices) {
                    val insn = insns[i]
                    if (insn.opcode != Opcode.CONST_STRING && insn.opcode != Opcode.CONST_STRING_JUMBO) continue
                    val orig = insn.hypicStringRef() ?: continue
                    val mapped = routeTable.mapDexString(orig) ?: continue
                    val reg = (insn as OneRegisterInstruction).registerA
                    val op = if (insn.opcode == Opcode.CONST_STRING) "const-string" else "const-string/jumbo"
                    mutMethod.replaceInstruction(i, "$op v$reg, \"${PhotosPatchKernel.escapeSmaliLiteral(mapped)}\"")
                }
            }
        }
    }

    val sigVerifierTypes = mutableListOf<String>()
    classDefForEach { cls ->
        if (!cls.type.startsWith(EXTENSION_PREFIX) &&
            cls.hypicHasString("GoogleSignatureVerifier") &&
            cls.hypicHasString("Package has more than one signature.")
        ) {
            sigVerifierTypes += cls.type
        }
    }
    for (clsType in sigVerifierTypes) {
        val mutCls = mutableClassDefBy(clsType)
        for (m in mutCls.methods) {
            if (m.returnType == "Z" &&
                m.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/pm/PackageInfo;", "Z") &&
                m.implementation != null &&
                m.hypicLocalRegisterCount() >= 1
            ) {
                m.addInstructionsWithLabels(
                    0,
                    """
                        const/4 v0, 0x1
                        return v0
                    """.trimIndent(),
                )
            }
        }
    }

    val gmsAvailTargets = mutableListOf<Pair<String, String>>()
    classDefForEach { cls ->
        if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
        for (m in cls.methods) {
            if (m.returnType == "I" &&
                m.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;", "I") &&
                m.hypicHasString("com.google.android.gms.version")
            ) {
                gmsAvailTargets += cls.type to m.name
            }
        }
    }
    for ((clsType, methodName) in gmsAvailTargets) {
        val mutCls = mutableClassDefBy(clsType)
        val m = mutCls.methods.firstOrNull {
            it.name == methodName &&
                it.returnType == "I" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;", "I") &&
                it.implementation != null
        } ?: continue
        if (m.hypicLocalRegisterCount() >= 1) {
            m.addInstructionsWithLabels(
                0,
                """
                    const/4 v0, 0x0
                    return v0
                """.trimIndent(),
            )
        }
    }
}

internal fun BytecodePatchContext.ensureHypicCloneFacebookProviderGuard() {
    val fbInitCls = mutableClassDefByOrNull("Lcom/bytedance/vega/ug_share_facebook/impl/FacebookShareModuleInitializer;")
    if (fbInitCls != null) {
        for (m in fbInitCls.methods) {
            if (m.name == "validateFacebookContentProvider" && m.returnType == "V" && m.implementation != null) {
                if (m.implementation!!.instructions.firstOrNull()?.opcode != Opcode.RETURN_VOID) {
                    m.addInstructions(0, "return-void")
                }
            }
        }
    }
}
