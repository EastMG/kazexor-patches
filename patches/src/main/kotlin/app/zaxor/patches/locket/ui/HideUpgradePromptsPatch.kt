/*
 * Portions derived from https://github.com/RyuuseiAkira/locket-patches (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/ui/HideUpgradePromptsPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Hide upgrade and invite prompts patch

package app.zaxor.patches.locket.ui

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_FEED_PRIVACY
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.LocketPolicyKernel

internal val hideUpgradePromptsPatch = patch {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        LocketPolicyKernel.bindHermesPolicy(
            featureId = PatchFeatureId.HIDE_UPSELLS,
            label = "Hide upsell & referral banners",
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidSubscribeGoldButtonEnabled",
                configKey = "android_subscribe_gold_button_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "getFeatureDiscoveryPopupConfig",
                configKey = "android_subscribe_gold_button_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_NULL,
                requiredStrings = listOf("feature_discovery_popup_config"),
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "settingsUpsellFeatures",
                configKey = "android_subscribe_gold_button_enabled",
                stubReturnOpcode = HbcOpcodes.OP_NEW_OBJECT,
                requiredStrings = listOf("android_upsell_features"),
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "rewardedReferralsConfig",
                configKey = "android_subscribe_gold_button_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_NULL,
                requiredStrings = listOf("rewarded_referrals_popup_config"),
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "linkReferralsEnabled",
                configKey = "android_subscribe_gold_button_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
                requiredStrings = listOf("rewardedReferralsConfig", "gold"),
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "isEligibleForRewardedReferralsPopup",
                configKey = "android_subscribe_gold_button_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
                requiredStrings = listOf("linkReferralsEnabled", "isPaidGoldSubscriber"),
            ),
        )
    }
}
