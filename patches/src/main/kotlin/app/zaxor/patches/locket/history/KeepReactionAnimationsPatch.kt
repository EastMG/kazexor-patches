/*
 * Portions derived from https://github.com/toidicakhia/morphe-app-patches @34a226fd (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/history/KeepReactionAnimationsPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / KazeXor reaction emoji animation policy

package app.zaxor.patches.locket.history

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_FEED_PRIVACY
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.ensureNative223AnimatorsEnabledHookInstalled
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.LocketPolicyKernel

internal val keepReactionAnimationsPatch = patch {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        ensureNative223AnimatorsEnabledHookInstalled()
        LocketPolicyKernel.bindHermesPolicy(
            featureId = PatchFeatureId.KEEP_REACTION_ANIMATIONS,
            label = "Preserve smooth reaction particle motion",
            HermesMutation.KeepReactionAnimations,
        )
    }
}
