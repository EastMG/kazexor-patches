/*
 * Portions derived from https://github.com/RyuuseiAkira/locket-patches (GPL-3.0)
 * Modified by https://github.com/k4z3x0r/kazexor-patches
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/share/RemoveShareWatermarksPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / structural LocketPolicyKernel share watermark guard

package app.zaxor.patches.locket.share

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.LocketPolicyKernel.resolveSingleArrayGetterByAnchor
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.guardEmptyArrayReturnEarly
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication

internal val removeShareWatermarksPatch = patch {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.REMOVE_WATERMARKS)

        runCatching {
            resolveSingleArrayGetterByAnchor(
                packagePrefix = "Lcom/jimmydaddy/imagemarker/",
                composerReturnType = "Landroid/graphics/Bitmap;",
                anchorString = "Watermark bitmap at index ",
                description = "Locket share watermark overlay getter",
            )
        }.getOrNull()?.let { targetMethod ->
            targetMethod.guardEmptyArrayReturnEarly(PatchFeatureId.REMOVE_WATERMARKS, targetMethod.returnType)
        }
    }
}
