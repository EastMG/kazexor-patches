/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/hypic/HypicPatches.kt
// Kotlin / Morphe Patcher / 6 Consolidated Full-Featured Clean-Room Patches for Hypic

package app.zaxor.patches.hypic

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.hypic.shared.HypicConstants.CATEGORY_DECLUTTER
import app.zaxor.patches.hypic.shared.HypicConstants.CATEGORY_PRIVACY
import app.zaxor.patches.hypic.shared.HypicConstants.CATEGORY_SETTINGS
import app.zaxor.patches.hypic.shared.HypicConstants.CATEGORY_SETUP
import app.zaxor.patches.hypic.shared.HypicConstants.CATEGORY_UX
import app.zaxor.patches.hypic.shared.HypicConstants.CLONE_PACKAGE_NAME
import app.zaxor.patches.hypic.shared.HypicConstants.COMPATIBILITY
import app.zaxor.patches.hypic.shared.HypicConstants.EXTENSION_FILE
import app.zaxor.patches.hypic.shared.HypicConstants.PACKAGE_NAME
import app.zaxor.patches.hypic.shared.HypicConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.hypic.shared.HypicConstants.STOCK_SIGNING_SHA1
import app.zaxor.patches.hypic.shared.HypicFeatureId
import app.zaxor.patches.hypic.shared.ensureHypicAppCreateHook
import app.zaxor.patches.hypic.shared.ensureHypicBannerAdSwitchHook
import app.zaxor.patches.hypic.shared.ensureHypicCloneFacebookProviderGuard
import app.zaxor.patches.hypic.shared.ensureHypicGmsCoreBytecodeHook
import app.zaxor.patches.hypic.shared.ensureHypicReinstallPromptRemoverHook
import app.zaxor.patches.hypic.shared.ensureHypicSdkTelemetryAndAdShieldHook
import app.zaxor.patches.hypic.shared.ensureHypicUnlockPremiumHook
import app.zaxor.patches.hypic.shared.ensureHypicUpgradePromoSuppressorHook
import app.zaxor.patches.hypic.shared.ensureHypicWatermarkHook
import app.zaxor.patches.hypic.shared.markHypicFeatureApplied
import app.zaxor.patches.photos.shared.PhotosPatchKernel.MicroGRouteTable
import org.w3c.dom.Element

private val hpSettingsManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            val appNode = doc.getElementsByTagName("application").item(0) as? Element ?: return@use
            val activities = appNode.getElementsByTagName("activity")
            for (i in 0 until activities.length) {
                val el = activities.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") == SETTINGS_ACTIVITY_CLASS) return@use
            }
            val act = doc.createElement("activity")
            act.setAttribute("android:name", SETTINGS_ACTIVITY_CLASS)
            act.setAttribute("android:exported", "true")
            act.setAttribute("android:label", "Hypic X0R")
            act.setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
            val filter = doc.createElement("intent-filter")
            val action = doc.createElement("action")
            action.setAttribute("android:name", "android.intent.action.VIEW")
            filter.appendChild(action)
            val catDef = doc.createElement("category")
            catDef.setAttribute("android:name", "android.intent.category.DEFAULT")
            filter.appendChild(catDef)
            val data = doc.createElement("data")
            data.setAttribute("android:scheme", "zaxor-hypic")
            data.setAttribute("android:host", "settings")
            filter.appendChild(data)
            act.appendChild(filter)
            appNode.appendChild(act)
        }
    }
}

// ── 1 / 6 · Command Hub & Declutter Suite ────────────────────────────────────

@Suppress("unused")
val hyCommandHubSuitePatch = bytecodePatch(
    name = "Hypic Command Hub & Declutter Suite",
    description = "Adds the flush native 'k4z3x0r Setting' entry inside Hypic Settings (floating pill default OFF), launcher shortcut, and live declutter controls to hide promoted cards, upsells, and algorithmic clutter.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETTINGS)
    dependsOn(hpSettingsManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureHypicAppCreateHook()
        markHypicFeatureApplied(HypicFeatureId.SETTINGS_HUB)
        markHypicFeatureApplied(HypicFeatureId.BANNER_AD_SWITCH_BLOCKER)
        markHypicFeatureApplied(HypicFeatureId.EXPORT_WATERMARK_GUARD)
        markHypicFeatureApplied(HypicFeatureId.VIP_POPUP_DECLUTTER)
        markHypicFeatureApplied(HypicFeatureId.HIDE_DISCOVER_COMMUNITY)
        markHypicFeatureApplied(HypicFeatureId.HIDE_AI_AVATAR_PROMOS)
        markHypicFeatureApplied(HypicFeatureId.DISABLE_GESTURE_TOOLTIPS)
        markHypicFeatureApplied(HypicFeatureId.HIDE_TIKTOK_CAPCUT_CROSSPROMO)
        markHypicFeatureApplied(HypicFeatureId.HIDE_TRENDING_LAUNCH_CAROUSEL)
    }
}

// ── 2 / 6 · Privacy, Telemetry & Ad Shield ───────────────────────────────────

@Suppress("unused")
val hyPrivacyTelemetrySuitePatch = bytecodePatch(
    name = "Hypic Privacy, Telemetry & Ad Shield",
    description = "Hooks native telemetry/ad SDKs and privacy guards, plus live switches in k4z3x0r Setting for link sanitization, anti-phishing, biometric app lock, Recents FLAG_SECURE veil, and flip-to-hide panic shield.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(hyCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureHypicBannerAdSwitchHook()
        ensureHypicSdkTelemetryAndAdShieldHook()
        markHypicFeatureApplied(HypicFeatureId.LINK_SANITIZER)
        markHypicFeatureApplied(HypicFeatureId.ANTIPHISHING_GUARD)
        markHypicFeatureApplied(HypicFeatureId.TELEMETRY_SHIELD)
        markHypicFeatureApplied(HypicFeatureId.BIOMETRIC_APP_LOCK)
        markHypicFeatureApplied(HypicFeatureId.RECENTS_PRIVACY_VEIL)
        markHypicFeatureApplied(HypicFeatureId.FLIP_TO_HIDE_PANIC)
        markHypicFeatureApplied(HypicFeatureId.EXIF_GPS_PRIVACY_SCRUBBER)
        markHypicFeatureApplied(HypicFeatureId.DISABLE_CLOUD_STICKER_PRELOAD)
    }
}

// ── 3 / 6 · Media, Browser & Power Tools ─────────────────────────────────────

@Suppress("unused")
val hyMediaPowerToolsSuitePatch = bytecodePatch(
    name = "Hypic Media, Browser & Power Tools",
    description = "Hooks in-app browser/media helpers and unlocks live power-user workflows inside k4z3x0r Setting.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(hyCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureHypicWatermarkHook()
        markHypicFeatureApplied(HypicFeatureId.EXPORT_CACHE_CLEANER)
        markHypicFeatureApplied(HypicFeatureId.STUDIO_VOLUME_GUARD)
        markHypicFeatureApplied(HypicFeatureId.LOSSLESS_EXPORT_QUALITY_LOCK)
        markHypicFeatureApplied(HypicFeatureId.SPLIT_BEFORE_AFTER_COMPARATOR)
        markHypicFeatureApplied(HypicFeatureId.PRESERVE_ORIGINAL_TIMESTAMP)
        markHypicFeatureApplied(HypicFeatureId.GOLDEN_RATIO_CROP_GRID)
        markHypicFeatureApplied(HypicFeatureId.DUPLICATE_SAVE_GUARD)
        markHypicFeatureApplied(HypicFeatureId.CLEAN_EXPORT_FOLDER_GUARD)
        markHypicFeatureApplied(HypicFeatureId.LONG_EDIT_EYEBREAK_GUARD)
        markHypicFeatureApplied(HypicFeatureId.PORTRAIT_SHARPNESS_FOCUS)
        markHypicFeatureApplied(HypicFeatureId.ASPECT_RATIO_EXPORT_GUARD)
        markHypicFeatureApplied(HypicFeatureId.UNDO_STACK_RAM_HYGIENE)
    }
}

// ── 4 / 6 · OLED Display & Hardware Studio ───────────────────────────────────

@Suppress("unused")
val hyOledHardwareStudioPatch = bytecodePatch(
    name = "Hypic OLED Display & Hardware Studio",
    description = "Enables live OLED Pure Black Canvas, Bedtime Warm Dimmer, 120Hz High Refresh Rate, Keep Screen Awake, and ergonomics controls inside k4z3x0r Setting.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(hyCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        markHypicFeatureApplied(HypicFeatureId.OLED_BLACK)
        markHypicFeatureApplied(HypicFeatureId.BEDTIME_DIMMER)
        markHypicFeatureApplied(HypicFeatureId.REFRESH_120HZ)
        markHypicFeatureApplied(HypicFeatureId.KEEP_SCREEN_AWAKE)
        markHypicFeatureApplied(HypicFeatureId.DOUBLE_BACK_EXIT)
        markHypicFeatureApplied(HypicFeatureId.SRGB_COLOR_DIMMER_BYPASS)
    }
}

// ── 5 / 6 · Side-by-Side Clone Package (default = false) ─────────────────────

private val hpCloneManifestPatch = resourcePatch {
    val clonePkgOpt = stringOption(
        key = "clonePackageName",
        default = CLONE_PACKAGE_NAME,
        title = "Clone package name",
        description = "Package name for side-by-side Hypic X0R installation.",
    )
    execute {
        val targetPkg = clonePkgOpt.value?.trim().takeUnless { it.isNullOrEmpty() } ?: CLONE_PACKAGE_NAME
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            manifest.setAttribute("package", targetPkg)
            manifest.removeAttribute("android:isSplitRequired")
            manifest.removeAttribute("android:requiredSplitTypes")
            manifest.removeAttribute("android:splitTypes")
            val allNodes = doc.getElementsByTagName("*")
            val toRemove = mutableListOf<Element>()
            for (i in 0 until allNodes.length) {
                val el = allNodes.item(i) as? Element ?: continue
                if (el.tagName == "application") {
                    el.setAttribute("android:label", "Hypic X0R")
                    el.removeAttribute("android:isSplitRequired")
                }
                if (el.tagName == "meta-data") {
                    val mName = el.getAttribute("android:name")
                    if (mName == "com.android.vending.splits.required" || mName == "com.android.vending.splits") {
                        toRemove += el
                    }
                }
                val auth = el.getAttribute("android:authorities")
                if (auth.isNotEmpty()) {
                    val rewritten = auth.split(";").joinToString(";") { seg ->
                        val s = seg.trim()
                        when {
                            s.contains(PACKAGE_NAME) -> s.replace(PACKAGE_NAME, targetPkg)
                            s.isNotEmpty() -> "$targetPkg.auth.$s"
                            else -> s
                        }
                    }
                    el.setAttribute("android:authorities", rewritten)
                }
                if (el.tagName == "permission" || el.tagName == "uses-permission") {
                    val perm = el.getAttribute("android:name")
                    if (perm.startsWith("$PACKAGE_NAME.")) {
                        el.setAttribute("android:name", perm.replaceFirst(PACKAGE_NAME, targetPkg))
                    }
                }
            }
            for (el in toRemove) el.parentNode?.removeChild(el)
        }
    }
}

@Suppress("unused")
val hyClonePackageSuitePatch = bytecodePatch(
    name = "Hypic Side-by-Side Clone Package",
    description = "Renames the package and authorities so you can install a second independent Hypic instance beside the stock app.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(hyCommandHubSuitePatch, hpCloneManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureHypicCloneFacebookProviderGuard()
        markHypicFeatureApplied(HypicFeatureId.CLONE_PACKAGE)
    }
}

// ── 6 / 6 · Custom App Label & Update Lock (default = false) ─────────────────

private val hyLabelAndShieldManifestPatch = resourcePatch {
    val labelOpt = stringOption(
        key = "appName",
        default = "Hypic X0R",
        title = "Custom app name",
        description = "Home screen display name for Hypic.",
    )
    execute {
        val appLabel = labelOpt.value?.trim().takeUnless { it.isNullOrEmpty() } ?: "Hypic X0R"
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element
            app?.setAttribute("android:label", appLabel)
            doc.documentElement.setAttribute("android:versionCode", "2147483647")
        }
    }
}

@Suppress("unused")
val hyCustomLabelUpdateLockPatch = bytecodePatch(
    name = "Hypic Custom App Label & Update Lock",
    description = "Customizes the home screen display name and locks android:versionCode to 2147483647 so Google Play Store does not overwrite your patched build.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(hyCommandHubSuitePatch, hyLabelAndShieldManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markHypicFeatureApplied(HypicFeatureId.CUSTOM_APP_NAME)
        markHypicFeatureApplied(HypicFeatureId.PLAY_STORE_SHIELD)
    }
}

// ── 7 / 10 · Pro Studio & Entitlement Unlocker (default = true) ──────────────

@Suppress("unused")
val hyProStudioUnlockerPatch = bytecodePatch(
    name = "Hypic Pro Studio & Entitlement Unlocker",
    description = "Unlocks local Pro filters, effects, templates, and editing tools via clean-room ClipMonetize and VipManager hooks. AI features requiring server credits remain server-gated.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(hyCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureHypicUnlockPremiumHook()
        markHypicFeatureApplied(HypicFeatureId.UNLOCK_PRO_STUDIO)
    }
}

// ── 8 / 10 · Upgrade Banner & Paywall Suppressor (default = true) ────────────

@Suppress("unused")
val hyUpgradePromoSuppressorPatch = bytecodePatch(
    name = "Hypic Upgrade Banner & Paywall Suppressor",
    description = "Hides the Home Pro button, Me tab Pro banners and promotions, editor/export free trial tips, Plans & billing in Settings, and closes subscription pages before they show.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(hyCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureHypicUpgradePromoSuppressorHook()
        markHypicFeatureApplied(HypicFeatureId.HIDE_UPGRADE_PROMOTIONS)
    }
}

// ── 9 / 10 · Reinstall & Integrity Prompt Remover (default = true) ───────────

@Suppress("unused")
val hyReinstallPromptRemoverPatch = bytecodePatch(
    name = "Hypic Reinstall & Integrity Prompt Remover",
    description = "Removes the anti-crack prompt to download the official Play Store build while preserving all saved projects and app data.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(hyCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureHypicReinstallPromptRemoverHook()
        markHypicFeatureApplied(HypicFeatureId.REMOVE_REINSTALL_PROMPT)
    }
}

// ── 10 / 10 · GmsCore Sign-In Bridge (default = false, Expert mode) ──────────

private val hyMicrogVariantOption = stringOption(
    key = "microgVariant",
    default = "microg_re",
    values = mapOf(
        "MicroG-RE / ReVanced GmsCore (Non-Root — Recommended)" to "microg_re",
        "Morphe GmsCore (app.morphe.android.gms)" to "morphe_gms",
        "Original MicroG ROM (Signature-Spoofing ROMs)" to "original_microg",
    ),
    title = "GmsCore / MicroG runtime variant",
    description = "Choose MicroG-RE (app.revanced.android.gms), Morphe GmsCore (app.morphe.android.gms), or Original MicroG on signature-spoofing custom ROMs.",
    required = true,
) { it in setOf("microg_re", "morphe_gms", "original_microg") }

private fun resolveHypicMicrogRouteTable(variant: String): MicroGRouteTable? = when (variant) {
    "original_microg" -> null
    "morphe_gms" -> MicroGRouteTable(MicroGRouteTable.MORPHE_VENDOR_NAMESPACE)
    else -> MicroGRouteTable(MicroGRouteTable.VENDOR_NAMESPACE)
}

@Suppress("unused")
val hyGmsCoreSignInBridgePatch = patch(
    name = "Hypic GmsCore Sign-In Bridge",
    description = "Signs in through GmsCore / MicroG-RE instead of Google Play Services by routing GMS calls, permissions, and signature checks. Requires GmsCore to be installed.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(hyCommandHubSuitePatch)
    extendWith(EXTENSION_FILE)
    hyMicrogVariantOption()
    execute {
        val variant = hyMicrogVariantOption.value ?: "microg_re"
        val routeTable = resolveHypicMicrogRouteTable(variant)
        val originalRomMode = routeTable == null
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val app = manifest.getElementsByTagName("application").item(0) as? Element ?: return@use

            if (routeTable != null) {
                val allNodes = manifest.getElementsByTagName("*")
                for (i in 0 until allNodes.length) {
                    val el = allNodes.item(i) as? Element ?: continue
                    val attrs = when (el.tagName) {
                        "permission", "uses-permission", "uses-permission-sdk-23" -> listOf("android:name")
                        else -> listOf("android:permission", "android:readPermission", "android:writePermission")
                    }
                    for (attr in attrs) {
                        val cur = el.getAttribute(attr)
                        val routed = routeTable.permissionMap[cur] ?: continue
                        el.setAttribute(attr, routed)
                    }
                }
                val actions = manifest.getElementsByTagName("action")
                for (i in 0 until actions.length) {
                    val act = actions.item(i) as? Element ?: continue
                    val routed = routeTable.actionMap[act.getAttribute("android:name")] ?: continue
                    act.setAttribute("android:name", routed)
                }
            }

            var queries: Element? = null
            val qList = manifest.getElementsByTagName("queries")
            for (i in 0 until qList.length) {
                val q = qList.item(i) as? Element ?: continue
                if (q.parentNode == root) {
                    queries = q
                    break
                }
            }
            if (queries == null) {
                queries = manifest.createElement("queries")
                root.insertBefore(queries, root.firstChild)
            }
            val existingPkgs = mutableSetOf<String>()
            val qChildren = queries.childNodes
            for (i in 0 until qChildren.length) {
                val child = qChildren.item(i) as? Element ?: continue
                if (child.tagName == "package") existingPkgs += child.getAttribute("android:name")
            }
            val targets = if (originalRomMode) {
                listOf("com.google.android.gms")
            } else {
                listOf(MicroGRouteTable.GMS_PACKAGE, MicroGRouteTable.MORPHE_GMS_PACKAGE)
            }
            for (pkg in targets) {
                if (existingPkgs.add(pkg)) {
                    val pkgEl = manifest.createElement("package")
                    pkgEl.setAttribute("android:name", pkg)
                    queries.appendChild(pkgEl)
                }
            }

            fun upsertMeta(key: String, value: String) {
                val metas = manifest.getElementsByTagName("meta-data")
                for (i in 0 until metas.length) {
                    val m = metas.item(i) as? Element ?: continue
                    if (m.getAttribute("android:name") == key) {
                        m.setAttribute("android:value", value)
                        return
                    }
                }
                val m = manifest.createElement("meta-data")
                m.setAttribute("android:name", key)
                m.setAttribute("android:value", value)
                app.appendChild(m)
            }

            if (routeTable != null) {
                upsertMeta("${routeTable.gmsPackage}.SPOOFED_PACKAGE_NAME", PACKAGE_NAME)
                upsertMeta("${routeTable.gmsPackage}.SPOOFED_PACKAGE_SIGNATURE", STOCK_SIGNING_SHA1)
                upsertMeta("${routeTable.vendorNamespace}.MICROG_PACKAGE_NAME", routeTable.gmsPackage)
                upsertMeta("${routeTable.gmsPackage}.MICROG_PACKAGE_NAME", routeTable.gmsPackage)
            } else {
                upsertMeta("org.microg.gms.SPOOF_SIGNATURE", "true")
            }
        }
        ensureHypicGmsCoreBytecodeHook(routeTable)
        markHypicFeatureApplied(HypicFeatureId.GMSCORE_SIGNIN_BRIDGE)
    }
}
