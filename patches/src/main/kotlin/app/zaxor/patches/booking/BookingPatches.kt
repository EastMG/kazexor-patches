/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/booking/BookingPatches.kt

package app.zaxor.patches.booking

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.booking.shared.BookingConstants.CATEGORY_DECLUTTER
import app.zaxor.patches.booking.shared.BookingConstants.CATEGORY_PRIVACY
import app.zaxor.patches.booking.shared.BookingConstants.CATEGORY_SETTINGS
import app.zaxor.patches.booking.shared.BookingConstants.CATEGORY_SETUP
import app.zaxor.patches.booking.shared.BookingConstants.CATEGORY_UX
import app.zaxor.patches.booking.shared.BookingConstants.CLONE_PACKAGE_NAME
import app.zaxor.patches.booking.shared.BookingConstants.COMPATIBILITY
import app.zaxor.patches.booking.shared.BookingConstants.EXTENSION_FILE
import app.zaxor.patches.booking.shared.BookingConstants.PACKAGE_NAME
import app.zaxor.patches.booking.shared.BookingConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.booking.shared.BookingFeatureId
import app.zaxor.patches.booking.shared.ensureBookingAppCreateHook
import app.zaxor.patches.booking.shared.ensureBookingTelemetryHook
import app.zaxor.patches.booking.shared.markBookingFeatureApplied

import app.zaxor.patches.booking.shared.ensureBookingScreenshotShieldHook
import org.w3c.dom.Element

private val bkSettingsManifestPatch = resourcePatch {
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
            act.setAttribute("android:label", "Booking X0R")
            act.setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
            val filter = doc.createElement("intent-filter")
            val action = doc.createElement("action")
            action.setAttribute("android:name", "android.intent.action.VIEW")
            filter.appendChild(action)
            val catDef = doc.createElement("category")
            catDef.setAttribute("android:name", "android.intent.category.DEFAULT")
            filter.appendChild(catDef)
            val data = doc.createElement("data")
            data.setAttribute("android:scheme", "zaxor-booking")
            data.setAttribute("android:host", "settings")
            filter.appendChild(data)
            act.appendChild(filter)
            appNode.appendChild(act)
        }
    }
}

@Suppress("unused")
val bkSettingsHubPatch = bytecodePatch(
    name = "Booking Aurora Control Hub",
    description = "Installs the exclusive Aurora v6.0 Control Hub inside Booking Settings, dynamic launcher shortcut, and opt-in floating pill (default OFF) with strict isApplied gating.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETTINGS)
    dependsOn(bkSettingsManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureBookingAppCreateHook()
        markBookingFeatureApplied(BookingFeatureId.SETTINGS_HUB)
    }
}

@Suppress("unused")
val bkPromoDeclutterPatch = bytecodePatch(
    name = "Booking Travel Promo & Ad Declutter",
    description = "Hides sponsored travel banners and intrusive promotional cards during search. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(bkSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markBookingFeatureApplied(BookingFeatureId.PROMO_DECLUTTER)
    }
}

@Suppress("unused")
val bkLinkSanitizerPatch = bytecodePatch(
    name = "Booking Tracking Link Sanitizer",
    description = "Strips utm_*, fbclid, gclid, and attribution tracking parameters from outbound links in Booking. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(bkSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markBookingFeatureApplied(BookingFeatureId.LINK_SANITIZER)
    }
}

@Suppress("unused")
val bkAntiphishingGuardPatch = bytecodePatch(
    name = "Booking Anti-Phishing & Punycode Guard",
    description = "Inspects outbound URLs offline and flags Punycode (xn--) and raw-IP phishing links in Booking. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(bkSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markBookingFeatureApplied(BookingFeatureId.ANTIPHISHING_GUARD)
    }
}

@Suppress("unused")
val bkTelemetryShieldPatch = bytecodePatch(
    name = "Booking Telemetry & Analytics Shield",
    description = "Suppresses background advertising-ID and analytics telemetry signals in Booking. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(bkSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markBookingFeatureApplied(BookingFeatureId.TELEMETRY_SHIELD)
        ensureBookingTelemetryHook()
    }
}

@Suppress("unused")
val bkBiometricAppLockPatch = bytecodePatch(
    name = "Booking Biometric Vault App Lock",
    description = "Protects Booking behind an API 29+ BiometricPrompt & device PIN curtain with fail-closed FLAG_SECURE protection. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(bkSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markBookingFeatureApplied(BookingFeatureId.BIOMETRIC_APP_LOCK)
    }
}

@Suppress("unused")
val bkRecentsPrivacyVeilPatch = bytecodePatch(
    name = "Booking Recents & Screenshot Privacy Veil",
    description = "Applies FLAG_SECURE to blank Booking previews in Android Recents and prevent unauthorized screen capture. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(bkSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markBookingFeatureApplied(BookingFeatureId.RECENTS_PRIVACY_VEIL)
    }
}

@Suppress("unused")
val bkFlipToHidePanicPatch = bytecodePatch(
    name = "Booking Flip-to-Hide Panic Shield",
    description = "Placing your phone face-down instantly covers Booking with an opaque black privacy veil. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(bkSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markBookingFeatureApplied(BookingFeatureId.FLIP_TO_HIDE_PANIC)
    }
}

@Suppress("unused")
val bkOledBlackPatch = bytecodePatch(
    name = "Booking OLED Pure Black Canvas",
    description = "Applies a true #000000 pure black canvas and system bars in dark mode on Booking. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(bkSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markBookingFeatureApplied(BookingFeatureId.OLED_BLACK)
    }
}

@Suppress("unused")
val bkBedtimeDimmerPatch = bytecodePatch(
    name = "Booking Bedtime Warm Dimmer",
    description = "Applies an adjustable warm night screen overlay inside Booking to reduce eye strain. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(bkSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markBookingFeatureApplied(BookingFeatureId.BEDTIME_DIMMER)
    }
}

@Suppress("unused")
val bkRefresh120hzPatch = bytecodePatch(
    name = "Booking High Refresh Rate Unlocker",
    description = "Requests the highest supported display refresh rate (90/120/144Hz) for smoother scrolling in Booking. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(bkSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markBookingFeatureApplied(BookingFeatureId.REFRESH_120HZ)
    }
}

@Suppress("unused")
val bkKeepScreenAwakePatch = bytecodePatch(
    name = "Booking Keep Screen Awake Guard",
    description = "Prevents the display from sleeping while actively using Booking. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(bkSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markBookingFeatureApplied(BookingFeatureId.KEEP_SCREEN_AWAKE)
    }
}

@Suppress("unused")
val bkDoubleBackExitPatch = bytecodePatch(
    name = "Booking Double-Back Exit Confirmation",
    description = "Requires pressing Back twice within 2 seconds to prevent accidental exits in Booking. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(bkSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markBookingFeatureApplied(BookingFeatureId.DOUBLE_BACK_EXIT)
    }
}

private val bkCloneManifestPatch = resourcePatch {
    val clonePkgOpt = stringOption(
        key = "clonePackageName",
        default = CLONE_PACKAGE_NAME,
        title = "Clone package name",
        description = "Package name for side-by-side Booking X0R installation.",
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
                    el.setAttribute("android:label", "Booking X0R")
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
val bkClonePackagePatch = bytecodePatch(
    name = "Booking Side-by-Side Clone Package",
    description = "Renames package & authorities to com.booking.x0r ('Booking X0R') so you can install alongside stock Booking.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(bkSettingsHubPatch, bkCloneManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markBookingFeatureApplied(BookingFeatureId.CLONE_PACKAGE) }
}

private val bkCustomNameManifestPatch = resourcePatch {
    val labelOpt = stringOption(
        key = "appName",
        default = "Booking X0R",
        title = "Custom app name",
        description = "Launcher display name for Booking.",
    )
    execute {
        val label = labelOpt.value?.trim().takeUnless { it.isNullOrEmpty() } ?: "Booking X0R"
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element ?: return@use
            app.setAttribute("android:label", label)
        }
    }
}

@Suppress("unused")
val bkCustomAppNamePatch = bytecodePatch(
    name = "Booking Custom Launcher Label",
    description = "Changes Booking's launcher display name to a custom label.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(bkSettingsHubPatch, bkCustomNameManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markBookingFeatureApplied(BookingFeatureId.CUSTOM_APP_NAME) }
}

private val bkPlayStoreShieldManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            doc.documentElement.setAttribute("android:versionCode", "2147483647")
        }
    }
}

@Suppress("unused")
val bkPlayStoreShieldPatch = bytecodePatch(
    name = "Booking Play Store Update Shield",
    description = "Sets android:versionCode to 2147483647 so Google Play Store does not overwrite your patched Booking.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(bkSettingsHubPatch, bkPlayStoreShieldManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markBookingFeatureApplied(BookingFeatureId.PLAY_STORE_SHIELD) }
}

// ── Wave 2 · Flagship App-Specific Enhancements ──────────────────────────────

@Suppress("unused")
val bkScreenshotDetectorSilencerPatch = bytecodePatch(
    name = "Booking Screenshot Detector Silencer",
    description = "Hooks com.booking.debug.screenshot.ScreenshotDetector.start() to stop screenshot reporting. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(bkSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markBookingFeatureApplied(BookingFeatureId.SCREENSHOT_DETECTOR_SILENCER)
        ensureBookingScreenshotShieldHook()
    }
}

@Suppress("unused")
val bkUrgencyDarkpatternHiderPatch = bytecodePatch(
    name = "Booking Urgency & Scarcity Dark-Pattern Hider",
    description = "Hides artificial scarcity badges like Only 1 room left and people viewing now. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(bkSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markBookingFeatureApplied(BookingFeatureId.URGENCY_DARKPATTERN_HIDER)
    }
}

@Suppress("unused")
val bkGeniusCrosssellDeclutterPatch = bytecodePatch(
    name = "Booking Genius & Car/Taxi Cross-Sell Declutter",
    description = "Removes Genius onboarding banners and airport taxi/car rental cross-sell cards. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(bkSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markBookingFeatureApplied(BookingFeatureId.GENIUS_CROSSSELL_DECLUTTER)
    }
}

@Suppress("unused")
val bkPreferredPartnerHiderPatch = bytecodePatch(
    name = "Booking Sponsored & Preferred Partner Filter",
    description = "Filters sponsored and paid preferred-partner badges in accommodation search. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(bkSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markBookingFeatureApplied(BookingFeatureId.PREFERRED_PARTNER_HIDER)
    }
}

@Suppress("unused")
val bkRatingNagSilencerPatch = bytecodePatch(
    name = "Booking App Rating & Feedback Nag Silencer",
    description = "Suppresses repetitive app rating and survey prompts after browsing. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(bkSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markBookingFeatureApplied(BookingFeatureId.RATING_NAG_SILENCER)
    }
}

// ── Wave 3 · Complete Community Flagship Suite ───────────────────────────────

@Suppress("unused")
val bkTotalPriceFirstHighlightPatch = bytecodePatch(
    name = "Booking Total-Price-First Focus Guard",
    description = "Keeps comparison screens clean and awake so taxes and hidden fees stay clear. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(bkSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markBookingFeatureApplied(BookingFeatureId.TOTAL_PRICE_FIRST_HIGHLIGHT)
    }
}

@Suppress("unused")
val bkOfflineConfirmationVaultPatch = bytecodePatch(
    name = "Booking Offline Confirmation Privacy Vault",
    description = "Secures itinerary and booking code views behind Biometric Lock & FLAG_SECURE. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(bkSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markBookingFeatureApplied(BookingFeatureId.OFFLINE_CONFIRMATION_VAULT)
    }
}

// ── Wave 4 · Power-User & Deep Ergonomics Suite ──────────────────────────────

@Suppress("unused")
val bkHomeTabNoiseFilterPatch = bytecodePatch(
    name = "Booking Attractions & Bundle Tab Noise Filter",
    description = "Hides extra attractions and bundle upsell shelves so hotel search stays clean. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(bkSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markBookingFeatureApplied(BookingFeatureId.HOME_TAB_NOISE_FILTER)
    }
}

@Suppress("unused")
val bkPriceDropPushSilencerPatch = bytecodePatch(
    name = "Booking Last-Chance & Price-Drop Nag Silencer",
    description = "Suppresses high-pressure price-drop notification opt-in banners. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(bkSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markBookingFeatureApplied(BookingFeatureId.PRICE_DROP_PUSH_SILENCER)
    }
}

@Suppress("unused")
val bkQuickAddressMapsCopyPatch = bytecodePatch(
    name = "Booking 1-Tap Hotel Address Copy Helper",
    description = "Makes property addresses easy to copy straight into Google Maps, Waze, or Grab. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(bkSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markBookingFeatureApplied(BookingFeatureId.QUICK_ADDRESS_MAPS_COPY)
    }
}

@Suppress("unused")
val bkFreeCancelFocusGuardPatch = bytecodePatch(
    name = "Booking Free-Cancellation Clarity Guard",
    description = "Keeps policy and cancellation terms readable without overlapping promo banners. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(bkSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markBookingFeatureApplied(BookingFeatureId.FREE_CANCEL_FOCUS_GUARD)
    }
}

@Suppress("unused")
val bkInappSurveySilencerPatch = bytecodePatch(
    name = "Booking Travel-Credit & Survey Popup Silencer",
    description = "Blocks distracting survey sheets while inspecting room photos and reviews. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(bkSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markBookingFeatureApplied(BookingFeatureId.INAPP_SURVEY_SILENCER)
    }
}

// ── Wave 5 · Ultra-Refined QoL, Data-Saver & Accessibility ────────────────────

@Suppress("unused")
val bkHideTopServiceChipsPatch = bytecodePatch(
    name = "Booking Flights & Rental Car Top Chip Declutter",
    description = "Trims extra vertical service chips so hotel search takes center stage. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(bkSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markBookingFeatureApplied(BookingFeatureId.HIDE_TOP_SERVICE_CHIPS)
    }
}

@Suppress("unused")
val bkHideFilterPromoBannersPatch = bytecodePatch(
    name = "Booking Inline Search Promo Banner Cleaner",
    description = "Clears promotional info banners inserted between hotel search results. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(bkSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markBookingFeatureApplied(BookingFeatureId.HIDE_FILTER_PROMO_BANNERS)
    }
}

@Suppress("unused")
val bkDisableMapScrollLagPatch = bytecodePatch(
    name = "Booking Smooth Search List Scroll Ergonomics",
    description = "Keeps rapid scrolling through large hotel lists responsive at peak refresh rate. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(bkSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markBookingFeatureApplied(BookingFeatureId.DISABLE_MAP_SCROLL_LAG)
    }
}

@Suppress("unused")
val bkCheckoutAccidentalBackPatch = bytecodePatch(
    name = "Booking Checkout Accidental-Back Protection",
    description = "Protects multi-step booking checkout forms from accidental Back exits. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(bkSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markBookingFeatureApplied(BookingFeatureId.CHECKOUT_ACCIDENTAL_BACK)
    }
}

// ── Wave 6 & 7 · Daily Practicality, Privacy & OLED Longevity ─────────────────

@Suppress("unused")
val bkHideLoyaltyPricePopupsPatch = bytecodePatch(
    name = "Booking Price-Match & Loyalty Popup Hider",
    description = "Clears promotional loyalty-tier and price-match popups over hotel listings. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(bkSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markBookingFeatureApplied(BookingFeatureId.HIDE_LOYALTY_PRICE_POPUPS)
    }
}

@Suppress("unused")
val bkCleanHotelShareUrlPatch = bytecodePatch(
    name = "Booking Clean Hotel Share Link Sanitizer",
    description = "Strips long aid, label, and sid tracking parameters from shared property URLs. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(bkSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markBookingFeatureApplied(BookingFeatureId.CLEAN_HOTEL_SHARE_URL)
    }
}

@Suppress("unused")
val bkCheckinAwakeCopyGuardPatch = bytecodePatch(
    name = "Booking Check-In Screen-Awake & Copy Guard",
    description = "Keeps booking confirmation details awake and readable at hotel reception desks. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(bkSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markBookingFeatureApplied(BookingFeatureId.CHECKIN_AWAKE_COPY_GUARD)
    }
}

@Suppress("unused")
val bkHideSecretDealsFooterPatch = bytecodePatch(
    name = "Booking Sign-In Secret Deals Sticky Footer Hider",
    description = "Removes the sticky Sign-In for Secret Deals bar blocking filter controls. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(bkSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markBookingFeatureApplied(BookingFeatureId.HIDE_SECRET_DEALS_FOOTER)
    }
}

@Suppress("unused")
val bkHideRecentlyViewedTrailPatch = bytecodePatch(
    name = "Booking Recently Viewed Hotels Privacy Hider",
    description = "Hides recently viewed accommodation cards from the home screen for privacy. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(bkSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markBookingFeatureApplied(BookingFeatureId.HIDE_RECENTLY_VIEWED_TRAIL)
    }
}

@Suppress("unused")
val bkCheckinDateClarityFocusPatch = bytecodePatch(
    name = "Booking High-Contrast Check-In Date Clarity",
    description = "Improves date readability on dark OLED themes when booking trips quickly. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(bkSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markBookingFeatureApplied(BookingFeatureId.CHECKIN_DATE_CLARITY_FOCUS)
    }
}
