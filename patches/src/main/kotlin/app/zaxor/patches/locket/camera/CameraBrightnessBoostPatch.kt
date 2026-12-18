/*
 * Portions derived from https://github.com/RyuuseiAkira/locket-patches (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/CameraBrightnessBoostPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / KazeXor LocketPolicyKernel brightness boost

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LocketPolicyKernel.bindViewfinderSurfacePolicy
import app.zaxor.patches.locket.shared.PatchFeatureId

internal val cameraBrightnessBoostPatch = patch {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        bindViewfinderSurfacePolicy(
            featureId = PatchFeatureId.CAMERA_BRIGHTNESS_BOOST,
            hookPreviewGrid = true,
            hookMainActivityTouch = true,
        )
    }
}
