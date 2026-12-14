/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/photos/feed/PhotosWave26SignatureApexPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room Wave 26 Signature Exclusive Photos Patches

package app.zaxor.patches.photos.feed

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.photos.settings.photosSettingsMenuPatch
import app.zaxor.patches.photos.shared.PhotosConstants.CATEGORY_MEDIA_DCIM
import app.zaxor.patches.photos.shared.PhotosConstants.CATEGORY_PRIVACY
import app.zaxor.patches.photos.shared.PhotosConstants.CATEGORY_SETTINGS
import app.zaxor.patches.photos.shared.PhotosConstants.CATEGORY_SYSTEM
import app.zaxor.patches.photos.shared.PhotosConstants.COMPATIBILITY_PHOTOS
import app.zaxor.patches.photos.shared.PhotosConstants.EXTENSION_FILE
import app.zaxor.patches.photos.shared.PhotosFeatureId
import app.zaxor.patches.photos.shared.ensurePhotosBackupQueueHooked
import app.zaxor.patches.photos.shared.ensurePhotosShareSanitizerHooked
import app.zaxor.patches.photos.shared.markPhotosFeatureApplied

@Suppress("unused")
val photosSmartBackupGraceWindowPatch = bytecodePatch(
    name = "Smart backup grace window",
    description = "Holds newly captured photos and videos in the local BackupQueue for a configurable grace window (15m / 1h / 6h / 24h) so you can cull burst or blurry shots before they upload to Google Cloud. [Off by default, toggle live in Aurora X0R]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_MEDIA_DCIM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.SMART_BACKUP_GRACE_WINDOW)
        ensurePhotosBackupQueueHooked()
    }
}

@Suppress("unused")
val photosQuickShareProfilesPatch = bytecodePatch(
    name = "Quick share privacy & watermark profiles",
    description = "Adds 1-tap outgoing Share Profiles (Original, Privacy EXIF/GPS Scrub, Compact <2MB Messenger/Zalo, and Copyright Author EXIF Stamp) wired directly into the share intent sanitizer pipeline. [Off by default, toggle live in Aurora X0R]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_PRIVACY)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.QUICK_SHARE_PROFILES)
        ensurePhotosShareSanitizerHooked()
    }
}

@Suppress("unused")
val photosFilenameExifDateGpsRestorerPatch = bytecodePatch(
    name = "Filename-to-EXIF date & GPS restorer",
    description = "Restores original EXIF capture timestamps from Zalo, Messenger, Facebook, Pixel, and Screenshot filenames and applies optional GPS location presets so downloaded photos sort accurately on your timeline. [Off by default, toggle live in Aurora X0R]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_MEDIA_DCIM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.FILENAME_EXIF_DATE_GPS_RESTORER)
    }
}

@Suppress("unused")
val photosImmichWebdavNasBridgePatch = bytecodePatch(
    name = "Immich & WebDAV local NAS backup bridge",
    description = "Adds a zero-telemetry LAN/HTTPS backup mirror bridge allowing 1-tap redundant uploads of recent camera media to your self-hosted Immich server or local WebDAV/NAS without leaving Google Photos. [Off by default, toggle live in Aurora X0R]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_SYSTEM)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.IMMICH_WEBDAV_NAS_BRIDGE)
    }
}

@Suppress("unused")
val photosSmartScreenshotAutoExpiryPatch = bytecodePatch(
    name = "Smart screenshot & receipt auto-expiry",
    description = "Scans Screenshots, Receipts, and temporary download folders older than your chosen retention period (7 / 14 / 30 / 90 days) without touching Camera photos, and moves expired clutter safely to Android System Trash. [Off by default, toggle live in Aurora X0R]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PHOTOS)
    category(CATEGORY_SETTINGS)
    dependsOn(photosSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markPhotosFeatureApplied(PhotosFeatureId.SMART_SCREENSHOT_AUTO_EXPIRY)
    }
}
