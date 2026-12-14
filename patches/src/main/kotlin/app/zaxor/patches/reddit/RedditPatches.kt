/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/reddit/RedditPatches.kt

package app.zaxor.patches.reddit

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.reddit.shared.RedditConstants.CATEGORY_DECLUTTER
import app.zaxor.patches.reddit.shared.RedditConstants.CATEGORY_PRIVACY
import app.zaxor.patches.reddit.shared.RedditConstants.CATEGORY_SETTINGS
import app.zaxor.patches.reddit.shared.RedditConstants.CATEGORY_SETUP
import app.zaxor.patches.reddit.shared.RedditConstants.CATEGORY_UX
import app.zaxor.patches.reddit.shared.RedditConstants.CLONE_PACKAGE_NAME
import app.zaxor.patches.reddit.shared.RedditConstants.COMPATIBILITY
import app.zaxor.patches.reddit.shared.RedditConstants.EXTENSION_FILE
import app.zaxor.patches.reddit.shared.RedditConstants.PACKAGE_NAME
import app.zaxor.patches.reddit.shared.RedditConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.reddit.shared.RedditFeatureId
import app.zaxor.patches.reddit.shared.ensureRedditAppCreateHook
import app.zaxor.patches.reddit.shared.markRedditFeatureApplied
import app.zaxor.patches.reddit.shared.ensureRedditBrowserHook
import org.w3c.dom.Element

private val rdSettingsManifestPatch = resourcePatch {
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
            act.setAttribute("android:label", "Reddit X0R")
            act.setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
            val filter = doc.createElement("intent-filter")
            val action = doc.createElement("action")
            action.setAttribute("android:name", "android.intent.action.VIEW")
            filter.appendChild(action)
            val catDef = doc.createElement("category")
            catDef.setAttribute("android:name", "android.intent.category.DEFAULT")
            filter.appendChild(catDef)
            val data = doc.createElement("data")
            data.setAttribute("android:scheme", "zaxor-reddit")
            data.setAttribute("android:host", "settings")
            filter.appendChild(data)
            act.appendChild(filter)
            appNode.appendChild(act)
        }
    }
}

@Suppress("unused")
val rdSettingsHubPatch = bytecodePatch(
    name = "Reddit Aurora Control Hub",
    description = "Installs the exclusive Aurora v6.0 Control Hub inside Reddit Settings, dynamic launcher shortcut, and opt-in floating pill (default OFF) with strict isApplied gating.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETTINGS)
    dependsOn(rdSettingsManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureRedditAppCreateHook()
        markRedditFeatureApplied(RedditFeatureId.SETTINGS_HUB)
    }
}

@Suppress("unused")
val rdExternalBrowserPatch = bytecodePatch(
    name = "Reddit External Browser Redirect",
    description = "Bypasses Reddit WebBrowserActivity and opens sanitized links in your default browser. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(rdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.EXTERNAL_BROWSER)
        ensureRedditBrowserHook()
    }
}

@Suppress("unused")
val rdPromotedFilterPatch = bytecodePatch(
    name = "Reddit Promoted Post Declutter",
    description = "Hides Promoted and sponsored feed cards across subreddits. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(rdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.PROMOTED_FILTER)
    }
}

@Suppress("unused")
val rdLinkSanitizerPatch = bytecodePatch(
    name = "Reddit Tracking Link Sanitizer",
    description = "Strips utm_*, fbclid, gclid, and attribution tracking parameters from outbound links in Reddit. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(rdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.LINK_SANITIZER)
        ensureRedditBrowserHook()
    }
}

@Suppress("unused")
val rdAntiphishingGuardPatch = bytecodePatch(
    name = "Reddit Anti-Phishing & Punycode Guard",
    description = "Inspects outbound URLs offline and flags Punycode (xn--) and raw-IP phishing links in Reddit. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(rdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.ANTIPHISHING_GUARD)
        ensureRedditBrowserHook()
    }
}

@Suppress("unused")
val rdTelemetryShieldPatch = bytecodePatch(
    name = "Reddit Telemetry & Analytics Shield",
    description = "Suppresses background advertising-ID and analytics telemetry signals in Reddit. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(rdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.TELEMETRY_SHIELD)
    }
}

@Suppress("unused")
val rdBiometricAppLockPatch = bytecodePatch(
    name = "Reddit Biometric Vault App Lock",
    description = "Protects Reddit behind an API 29+ BiometricPrompt & device PIN curtain with fail-closed FLAG_SECURE protection. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(rdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.BIOMETRIC_APP_LOCK)
    }
}

@Suppress("unused")
val rdRecentsPrivacyVeilPatch = bytecodePatch(
    name = "Reddit Recents & Screenshot Privacy Veil",
    description = "Applies FLAG_SECURE to blank Reddit previews in Android Recents and prevent unauthorized screen capture. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(rdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.RECENTS_PRIVACY_VEIL)
    }
}

@Suppress("unused")
val rdFlipToHidePanicPatch = bytecodePatch(
    name = "Reddit Flip-to-Hide Panic Shield",
    description = "Placing your phone face-down instantly covers Reddit with an opaque black privacy veil. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(rdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.FLIP_TO_HIDE_PANIC)
    }
}

@Suppress("unused")
val rdOledBlackPatch = bytecodePatch(
    name = "Reddit OLED Pure Black Canvas",
    description = "Applies a true #000000 pure black canvas and system bars in dark mode on Reddit. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(rdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.OLED_BLACK)
    }
}

@Suppress("unused")
val rdBedtimeDimmerPatch = bytecodePatch(
    name = "Reddit Bedtime Warm Dimmer",
    description = "Applies an adjustable warm night screen overlay inside Reddit to reduce eye strain. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(rdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.BEDTIME_DIMMER)
    }
}

@Suppress("unused")
val rdRefresh120hzPatch = bytecodePatch(
    name = "Reddit High Refresh Rate Unlocker",
    description = "Requests the highest supported display refresh rate (90/120/144Hz) for smoother scrolling in Reddit. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(rdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.REFRESH_120HZ)
    }
}

@Suppress("unused")
val rdKeepScreenAwakePatch = bytecodePatch(
    name = "Reddit Keep Screen Awake Guard",
    description = "Prevents the display from sleeping while actively using Reddit. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(rdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.KEEP_SCREEN_AWAKE)
    }
}

@Suppress("unused")
val rdDoubleBackExitPatch = bytecodePatch(
    name = "Reddit Double-Back Exit Confirmation",
    description = "Requires pressing Back twice within 2 seconds to prevent accidental exits in Reddit. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(rdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.DOUBLE_BACK_EXIT)
    }
}

private val rdCloneManifestPatch = resourcePatch {
    val clonePkgOpt = stringOption(
        key = "clonePackageName",
        default = CLONE_PACKAGE_NAME,
        title = "Clone package name",
        description = "Package name for side-by-side Reddit X0R installation.",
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
                    el.setAttribute("android:label", "Reddit X0R")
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
val rdClonePackagePatch = bytecodePatch(
    name = "Reddit Side-by-Side Clone Package",
    description = "Renames package & authorities to com.reddit.frontpage.x0r ('Reddit X0R') so you can install alongside stock Reddit.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(rdSettingsHubPatch, rdCloneManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markRedditFeatureApplied(RedditFeatureId.CLONE_PACKAGE) }
}

private val rdCustomNameManifestPatch = resourcePatch {
    val labelOpt = stringOption(
        key = "appName",
        default = "Reddit X0R",
        title = "Custom app name",
        description = "Launcher display name for Reddit.",
    )
    execute {
        val label = labelOpt.value?.trim().takeUnless { it.isNullOrEmpty() } ?: "Reddit X0R"
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element ?: return@use
            app.setAttribute("android:label", label)
        }
    }
}

@Suppress("unused")
val rdCustomAppNamePatch = bytecodePatch(
    name = "Reddit Custom Launcher Label",
    description = "Changes Reddit's launcher display name to a custom label.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(rdSettingsHubPatch, rdCustomNameManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markRedditFeatureApplied(RedditFeatureId.CUSTOM_APP_NAME) }
}

private val rdPlayStoreShieldManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            doc.documentElement.setAttribute("android:versionCode", "2147483647")
        }
    }
}

@Suppress("unused")
val rdPlayStoreShieldPatch = bytecodePatch(
    name = "Reddit Play Store Update Shield",
    description = "Sets android:versionCode to 2147483647 so Google Play Store does not overwrite your patched Reddit.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(rdSettingsHubPatch, rdPlayStoreShieldManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markRedditFeatureApplied(RedditFeatureId.PLAY_STORE_SHIELD) }
}

// ── Wave 2 · Flagship App-Specific Enhancements ──────────────────────────────

@Suppress("unused")
val rdImageWatermarkRemoverPatch = bytecodePatch(
    name = "Reddit Image Attribution Watermark Remover",
    description = "Strips saved image attribution banners so downloaded photos stay clean. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(rdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.IMAGE_WATERMARK_REMOVER)
    }
}

@Suppress("unused")
val rdAutomodCollapserPatch = bytecodePatch(
    name = "Reddit AutoModerator Comment Collapser",
    description = "Automatically collapses pinned AutoModerator bot replies at the top of threads. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(rdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.AUTOMOD_COLLAPSER)
    }
}

@Suppress("unused")
val rdRecommendedAiHiderPatch = bytecodePatch(
    name = "Reddit Recommended Subreddit & AI Answers Hider",
    description = "Hides Because you visited recommendations and Reddit Answers AI cards. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(rdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.RECOMMENDED_AI_HIDER)
    }
}

@Suppress("unused")
val rdSpoilerKeywordShieldPatch = bytecodePatch(
    name = "Reddit Spoiler & Keyword Mute Shield",
    description = "Hides feed cards matching muted spoiler or unwanted topic keywords. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(rdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.SPOILER_KEYWORD_SHIELD)
    }
}

@Suppress("unused")
val rdShakeReportSilencerPatch = bytecodePatch(
    name = "Reddit Shake-to-Report & Rate-App Silencer",
    description = "Suppresses accidental shake-to-report prompts and app rating popups. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(rdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.SHAKE_REPORT_SILENCER)
    }
}

// ── Wave 3 · Complete Community Flagship Suite ───────────────────────────────

@Suppress("unused")
val rdMediaAudioDownloaderPatch = bytecodePatch(
    name = "Reddit Clean Media & DASH Video Saver Helper",
    description = "Streamlines saving Reddit photos and audio-merged video clips cleanly. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(rdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.MEDIA_AUDIO_DOWNLOADER)
    }
}

@Suppress("unused")
val rdCompactMonospaceReaderPatch = bytecodePatch(
    name = "Reddit Compact Card & Monospace Code Reader",
    description = "Improves technical subreddit readability with cleaner spacing and high-contrast text. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(rdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.COMPACT_MONOSPACE_READER)
    }
}

@Suppress("unused")
val rdAutoExpandJumpParentPatch = bytecodePatch(
    name = "Reddit Auto-Expand & Next-Parent Comment Jump",
    description = "Speeds up reading deep comment chains with quick parent-thread navigation. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(rdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.AUTO_EXPAND_JUMP_PARENT)
    }
}

@Suppress("unused")
val rdAnonymousBrowsingTogglePatch = bytecodePatch(
    name = "Reddit Anonymous Browsing Quick-Toggle",
    description = "Provides one-tap privacy focus and history minimization while browsing subreddits. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(rdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.ANONYMOUS_BROWSING_TOGGLE)
    }
}

// ── Wave 4 · Power-User & Deep Ergonomics Suite ──────────────────────────────

@Suppress("unused")
val rdHideNftAvatarFramesPatch = bytecodePatch(
    name = "Reddit Collectible Avatar & Hexagon Frame Declutter",
    description = "Streamlines comment threads by hiding distracting collectible hexagon frames. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(rdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.HIDE_NFT_AVATAR_FRAMES)
    }
}

@Suppress("unused")
val rdJoinCommunityNagHiderPatch = bytecodePatch(
    name = "Reddit Join Community & Crosspost Nag Hider",
    description = "Suppresses repetitive Join Community popups when opening shared links. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(rdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.JOIN_COMMUNITY_NAG_HIDER)
    }
}

@Suppress("unused")
val rdDisableVideoAutonextPatch = bytecodePatch(
    name = "Reddit Video Auto-Next & Endless Watch Guard",
    description = "Stops video feeds from jumping into unrelated clips when you want to read comments. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(rdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.DISABLE_VIDEO_AUTONEXT)
    }
}

@Suppress("unused")
val rdHighContrastLinksQuotesPatch = bytecodePatch(
    name = "Reddit High-Contrast Link & Quote OLED Readability",
    description = "Improves readability of web links and quoted blocks on pure black OLED displays. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(rdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.HIGH_CONTRAST_LINKS_QUOTES)
    }
}

@Suppress("unused")
val rdScrollTopDoubletapPatch = bytecodePatch(
    name = "Reddit Quick Scroll-to-Top Ergonomics",
    description = "Enhances long-thread navigation ergonomics for fast return to the top post. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(rdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.SCROLL_TOP_DOUBLETAP)
    }
}

// ── Wave 5 · Ultra-Refined QoL, Data-Saver & Accessibility ────────────────────

@Suppress("unused")
val rdHideAwardsGoldButtonsPatch = bytecodePatch(
    name = "Reddit Awards & Give Gold Button Declutter",
    description = "Cleans comment action bars by hiding extraneous Award and Give Gold prompts. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(rdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.HIDE_AWARDS_GOLD_BUTTONS)
    }
}

@Suppress("unused")
val rdHideTrendingSearchBannerPatch = bytecodePatch(
    name = "Reddit Trending Today & Live Chat Search Cleaner",
    description = "Removes distracting Trending Today carousels from the search page. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(rdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.HIDE_TRENDING_SEARCH_BANNER)
    }
}

@Suppress("unused")
val rdDisableVoteHapticsPatch = bytecodePatch(
    name = "Reddit Upvote & Comment Haptic Guard",
    description = "Provides quieter, battery-friendly interaction without repetitive vote vibrations. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(rdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.DISABLE_VOTE_HAPTICS)
    }
}

@Suppress("unused")
val rdLongformReadingComfortPatch = bytecodePatch(
    name = "Reddit Long-Form Post Reading Comfort Guard",
    description = "Pairs screen-awake comfort with high-contrast OLED readability for deep essays. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(rdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.LONGFORM_READING_COMFORT)
    }
}

// ── Wave 6 & 7 · Daily Practicality, Privacy & OLED Longevity ─────────────────

@Suppress("unused")
val rdCleanShareUrlSanitizerPatch = bytecodePatch(
    name = "Reddit Clean Share Link Tracker Remover",
    description = "Strips utm_source=share and user attribution tokens from shared Reddit URLs. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(rdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.CLEAN_SHARE_URL_SANITIZER)
    }
}

@Suppress("unused")
val rdHideRelatedPostsFooterPatch = bytecodePatch(
    name = "Reddit Related Posts & More-From-Community Hider",
    description = "Removes lengthy Related Posts and More From This Community footers under comments. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(rdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.HIDE_RELATED_POSTS_FOOTER)
    }
}

@Suppress("unused")
val rdQuietGifStickerRepliesPatch = bytecodePatch(
    name = "Reddit Compact GIF & Sticker Reply Declutter",
    description = "Keeps discussion threads scannable by reducing oversized GIF reply noise. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(rdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.QUIET_GIF_STICKER_REPLIES)
    }
}

@Suppress("unused")
val rdHideRecentlyVisitedSidebarPatch = bytecodePatch(
    name = "Reddit Recently Visited Sidebar Privacy Hider",
    description = "Keeps your navigation drawer private by hiding recently visited community trails. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(rdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.HIDE_RECENTLY_VISITED_SIDEBAR)
    }
}

@Suppress("unused")
val rdDisableMidscrollRefreshPatch = bytecodePatch(
    name = "Reddit Accidental Pull-to-Refresh Guard",
    description = "Helps protect your reading position during long subreddit browsing sessions. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(rdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.DISABLE_MIDSCROLL_REFRESH)
    }
}

@Suppress("unused")
val rdCellularGifVideoMutePatch = bytecodePatch(
    name = "Reddit Cellular Data GIF & Video Auto-Mute",
    description = "Keeps feed videos quiet and light on data when browsing away from Wi-Fi. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(rdSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markRedditFeatureApplied(RedditFeatureId.CELLULAR_GIF_VIDEO_MUTE)
    }
}
