/*
 * Portions derived from https://github.com/RyuuseiAkira/locket-patches (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/VideoPassthroughPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Locket Widget Lossless square video passthrough patch

package app.zaxor.patches.locket.camera

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.installVideoTransformerAndEncoderHooks
import app.zaxor.patches.locket.shared.LocketPolicyKernel

/**
 * Attachment: `VideoTransformer.cropVideo` via shared idempotent `installVideoTransformerAndEncoderHooks()`.
 * Mechanism: Inspects video dimensions (respecting 90/270-degree display rotation) and file size
 * (`<= 5.8 MB`); when the source already matches target square dimensions, stream-copies directly
 * to the output cache file and resolves React Native's `Promise` without Media3 re-encoding.
 * Constraint: Toggleable live via `Locket Patches` Settings (`ToggleMode.LIVE`); falls back cleanly
 * to stock Media3 transcoding on any mismatch or I/O failure.
 */
internal val videoPassthroughPatch = patch {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        LocketPolicyKernel.bindFeaturePolicy(PatchFeatureId.VIDEO_PASSTHROUGH)
        installVideoTransformerAndEncoderHooks()
    }
}
