/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/duolingo/DuolingoPatches.kt

package app.zaxor.patches.duolingo

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.duolingo.shared.DuolingoConstants.CATEGORY_DECLUTTER
import app.zaxor.patches.duolingo.shared.DuolingoConstants.CATEGORY_PRIVACY
import app.zaxor.patches.duolingo.shared.DuolingoConstants.CATEGORY_SETTINGS
import app.zaxor.patches.duolingo.shared.DuolingoConstants.CATEGORY_SETUP
import app.zaxor.patches.duolingo.shared.DuolingoConstants.CATEGORY_UX
import app.zaxor.patches.duolingo.shared.DuolingoConstants.CLONE_PACKAGE_NAME
import app.zaxor.patches.duolingo.shared.DuolingoConstants.COMPATIBILITY
import app.zaxor.patches.duolingo.shared.DuolingoConstants.EXTENSION_FILE
import app.zaxor.patches.duolingo.shared.DuolingoConstants.PACKAGE_NAME
import app.zaxor.patches.duolingo.shared.DuolingoConstants.SETTINGS_ACTIVITY_CLASS
import app.zaxor.patches.duolingo.shared.DuolingoFeatureId
import app.zaxor.patches.duolingo.shared.ensureDuolingoAppCreateHook
import app.zaxor.patches.duolingo.shared.markDuolingoFeatureApplied
import app.zaxor.patches.duolingo.shared.ensureDuolingoAdActivityHook
import org.w3c.dom.Element

private val dlSettingsManifestPatch = resourcePatch {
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
            act.setAttribute("android:label", "Duolingo X0R")
            act.setAttribute("android:theme", "@android:style/Theme.DeviceDefault.NoActionBar")
            val filter = doc.createElement("intent-filter")
            val action = doc.createElement("action")
            action.setAttribute("android:name", "android.intent.action.VIEW")
            filter.appendChild(action)
            val catDef = doc.createElement("category")
            catDef.setAttribute("android:name", "android.intent.category.DEFAULT")
            filter.appendChild(catDef)
            val data = doc.createElement("data")
            data.setAttribute("android:scheme", "zaxor-duolingo")
            data.setAttribute("android:host", "settings")
            filter.appendChild(data)
            act.appendChild(filter)
            appNode.appendChild(act)
        }
    }
}

@Suppress("unused")
val dlSettingsHubPatch = bytecodePatch(
    name = "Duolingo Aurora Control Hub",
    description = "Installs the exclusive Aurora v6.0 Control Hub inside Duolingo Settings, dynamic launcher shortcut, and opt-in floating pill (default OFF) with strict isApplied gating.",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETTINGS)
    dependsOn(dlSettingsManifestPatch)
    extendWith(EXTENSION_FILE)
    execute {
        ensureDuolingoAppCreateHook()
        markDuolingoFeatureApplied(DuolingoFeatureId.SETTINGS_HUB)
    }
}

@Suppress("unused")
val dlPangleAdBlockerPatch = bytecodePatch(
    name = "Duolingo Pangle Video Ad Blocker",
    description = "Hooks Pangle TTAdActivity and TTFullScreenVideoActivity to skip post-lesson video ad interruptions. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(dlSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markDuolingoFeatureApplied(DuolingoFeatureId.PANGLE_AD_BLOCKER)
        ensureDuolingoAdActivityHook()
    }
}

@Suppress("unused")
val dlLinkSanitizerPatch = bytecodePatch(
    name = "Duolingo Tracking Link Sanitizer",
    description = "Strips utm_*, fbclid, gclid, and attribution tracking parameters from outbound links in Duolingo. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(dlSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markDuolingoFeatureApplied(DuolingoFeatureId.LINK_SANITIZER)
    }
}

@Suppress("unused")
val dlAntiphishingGuardPatch = bytecodePatch(
    name = "Duolingo Anti-Phishing & Punycode Guard",
    description = "Inspects outbound URLs offline and flags Punycode (xn--) and raw-IP phishing links in Duolingo. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(dlSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markDuolingoFeatureApplied(DuolingoFeatureId.ANTIPHISHING_GUARD)
    }
}

@Suppress("unused")
val dlTelemetryShieldPatch = bytecodePatch(
    name = "Duolingo Telemetry & Analytics Shield",
    description = "Suppresses background advertising-ID and analytics telemetry signals in Duolingo. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(dlSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markDuolingoFeatureApplied(DuolingoFeatureId.TELEMETRY_SHIELD)
    }
}

@Suppress("unused")
val dlBiometricAppLockPatch = bytecodePatch(
    name = "Duolingo Biometric Vault App Lock",
    description = "Protects Duolingo behind an API 29+ BiometricPrompt & device PIN curtain with fail-closed FLAG_SECURE protection. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(dlSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markDuolingoFeatureApplied(DuolingoFeatureId.BIOMETRIC_APP_LOCK)
    }
}

@Suppress("unused")
val dlRecentsPrivacyVeilPatch = bytecodePatch(
    name = "Duolingo Recents & Screenshot Privacy Veil",
    description = "Applies FLAG_SECURE to blank Duolingo previews in Android Recents and prevent unauthorized screen capture. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(dlSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markDuolingoFeatureApplied(DuolingoFeatureId.RECENTS_PRIVACY_VEIL)
    }
}

@Suppress("unused")
val dlFlipToHidePanicPatch = bytecodePatch(
    name = "Duolingo Flip-to-Hide Panic Shield",
    description = "Placing your phone face-down instantly covers Duolingo with an opaque black privacy veil. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(dlSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markDuolingoFeatureApplied(DuolingoFeatureId.FLIP_TO_HIDE_PANIC)
    }
}

@Suppress("unused")
val dlOledBlackPatch = bytecodePatch(
    name = "Duolingo OLED Pure Black Canvas",
    description = "Applies a true #000000 pure black canvas and system bars in dark mode on Duolingo. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(dlSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markDuolingoFeatureApplied(DuolingoFeatureId.OLED_BLACK)
    }
}

@Suppress("unused")
val dlBedtimeDimmerPatch = bytecodePatch(
    name = "Duolingo Bedtime Warm Dimmer",
    description = "Applies an adjustable warm night screen overlay inside Duolingo to reduce eye strain. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(dlSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markDuolingoFeatureApplied(DuolingoFeatureId.BEDTIME_DIMMER)
    }
}

@Suppress("unused")
val dlRefresh120hzPatch = bytecodePatch(
    name = "Duolingo High Refresh Rate Unlocker",
    description = "Requests the highest supported display refresh rate (90/120/144Hz) for smoother scrolling in Duolingo. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(dlSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markDuolingoFeatureApplied(DuolingoFeatureId.REFRESH_120HZ)
    }
}

@Suppress("unused")
val dlKeepScreenAwakePatch = bytecodePatch(
    name = "Duolingo Keep Screen Awake Guard",
    description = "Prevents the display from sleeping while actively using Duolingo. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(dlSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markDuolingoFeatureApplied(DuolingoFeatureId.KEEP_SCREEN_AWAKE)
    }
}

@Suppress("unused")
val dlDoubleBackExitPatch = bytecodePatch(
    name = "Duolingo Double-Back Exit Confirmation",
    description = "Requires pressing Back twice within 2 seconds to prevent accidental exits in Duolingo. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(dlSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markDuolingoFeatureApplied(DuolingoFeatureId.DOUBLE_BACK_EXIT)
    }
}

private val dlCloneManifestPatch = resourcePatch {
    val clonePkgOpt = stringOption(
        key = "clonePackageName",
        default = CLONE_PACKAGE_NAME,
        title = "Clone package name",
        description = "Package name for side-by-side Duolingo X0R installation.",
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
                    el.setAttribute("android:label", "Duolingo X0R")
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
val dlClonePackagePatch = bytecodePatch(
    name = "Duolingo Side-by-Side Clone Package",
    description = "Renames package & authorities to com.duolingo.x0r ('Duolingo X0R') so you can install alongside stock Duolingo.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(dlSettingsHubPatch, dlCloneManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markDuolingoFeatureApplied(DuolingoFeatureId.CLONE_PACKAGE) }
}

private val dlCustomNameManifestPatch = resourcePatch {
    val labelOpt = stringOption(
        key = "appName",
        default = "Duolingo X0R",
        title = "Custom app name",
        description = "Launcher display name for Duolingo.",
    )
    execute {
        val label = labelOpt.value?.trim().takeUnless { it.isNullOrEmpty() } ?: "Duolingo X0R"
        document("AndroidManifest.xml").use { doc ->
            val app = doc.getElementsByTagName("application").item(0) as? Element ?: return@use
            app.setAttribute("android:label", label)
        }
    }
}

@Suppress("unused")
val dlCustomAppNamePatch = bytecodePatch(
    name = "Duolingo Custom Launcher Label",
    description = "Changes Duolingo's launcher display name to a custom label.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(dlSettingsHubPatch, dlCustomNameManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markDuolingoFeatureApplied(DuolingoFeatureId.CUSTOM_APP_NAME) }
}

private val dlPlayStoreShieldManifestPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { doc ->
            doc.documentElement.setAttribute("android:versionCode", "2147483647")
        }
    }
}

@Suppress("unused")
val dlPlayStoreShieldPatch = bytecodePatch(
    name = "Duolingo Play Store Update Shield",
    description = "Sets android:versionCode to 2147483647 so Google Play Store does not overwrite your patched Duolingo.",
    default = false,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_SETUP)
    dependsOn(dlSettingsHubPatch, dlPlayStoreShieldManifestPatch)
    extendWith(EXTENSION_FILE)
    execute { markDuolingoFeatureApplied(DuolingoFeatureId.PLAY_STORE_SHIELD) }
}

// ── Wave 2 · Flagship App-Specific Enhancements ──────────────────────────────

@Suppress("unused")
val dlAdjustTelemetryBlockerPatch = bytecodePatch(
    name = "Duolingo Adjust Attribution Telemetry Blocker",
    description = "Suppresses Adjust attribution tracking activity overhead during study sessions. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_PRIVACY)
    dependsOn(dlSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markDuolingoFeatureApplied(DuolingoFeatureId.ADJUST_TELEMETRY_BLOCKER)
    }
}

@Suppress("unused")
val dlFocusZenStudyModePatch = bytecodePatch(
    name = "Duolingo Focus Study Zen Mode",
    description = "Hides distracting League leaderboards, Friend Quests, and Shop upsell banners. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(dlSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markDuolingoFeatureApplied(DuolingoFeatureId.FOCUS_ZEN_STUDY_MODE)
    }
}

@Suppress("unused")
val dlPostLessonNagHiderPatch = bytecodePatch(
    name = "Duolingo Post-Lesson Super & Max Nag Hider",
    description = "Hides Super Duolingo and Max promotional cards after finishing lessons. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(dlSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markDuolingoFeatureApplied(DuolingoFeatureId.POST_LESSON_NAG_HIDER)
    }
}

@Suppress("unused")
val dlListeningVolumeCeilingPatch = bytecodePatch(
    name = "Duolingo Listening Volume Ceiling Guard",
    description = "Caps sudden audio volume spikes during listening exercises on headphones. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(dlSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markDuolingoFeatureApplied(DuolingoFeatureId.LISTENING_VOLUME_CEILING)
    }
}

// ── Wave 3 · Complete Community Flagship Suite ───────────────────────────────

@Suppress("unused")
val dlAutoFocusKeyboardStudyPatch = bytecodePatch(
    name = "Duolingo Active Typing & Keyboard Study Guard",
    description = "Supports distraction-free keyboard typing drills with steady screen focus. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(dlSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markDuolingoFeatureApplied(DuolingoFeatureId.AUTO_FOCUS_KEYBOARD_STUDY)
    }
}

@Suppress("unused")
val dlSlowAudioReplayErgonomicsPatch = bytecodePatch(
    name = "Duolingo Listening Replay & Clarity Guard",
    description = "Keeps listening exercises clear with balanced headphone volume protection. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(dlSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markDuolingoFeatureApplied(DuolingoFeatureId.SLOW_AUDIO_REPLAY_ERGONOMICS)
    }
}

@Suppress("unused")
val dlStudyPomodoroTimerPatch = bytecodePatch(
    name = "Duolingo Study Session Pomodoro Timer",
    description = "Shows a gentle break reminder after 20 minutes of continuous language study. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(dlSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markDuolingoFeatureApplied(DuolingoFeatureId.STUDY_POMODORO_TIMER)
    }
}

// ── Wave 4 · Power-User & Deep Ergonomics Suite ──────────────────────────────

@Suppress("unused")
val dlHideStreakGemsShopPatch = bytecodePatch(
    name = "Duolingo Gems Shop & Streak Society Declutter",
    description = "Cleans up gamified shop promos and streak-society upsells for pure learning. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(dlSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markDuolingoFeatureApplied(DuolingoFeatureId.HIDE_STREAK_GEMS_SHOP)
    }
}

@Suppress("unused")
val dlReduceCelebrationLagPatch = bytecodePatch(
    name = "Duolingo Smooth Lesson Transition & Battery Saver",
    description = "Keeps lesson transitions snappy and lightweight on mid-range devices. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(dlSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markDuolingoFeatureApplied(DuolingoFeatureId.REDUCE_CELEBRATION_LAG)
    }
}

@Suppress("unused")
val dlSkipMistakesUpsellPatch = bytecodePatch(
    name = "Duolingo Review-Mistakes Upsell Gate Hider",
    description = "Suppresses repetitive Super upsell cards on post-lesson mistake review prompts. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(dlSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markDuolingoFeatureApplied(DuolingoFeatureId.SKIP_MISTAKES_UPSELL)
    }
}

@Suppress("unused")
val dlHighContrastScriptReaderPatch = bytecodePatch(
    name = "Duolingo High-Contrast Foreign Script Readability",
    description = "Improves character legibility for Japanese, Korean, Chinese, and Arabic lessons. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(dlSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markDuolingoFeatureApplied(DuolingoFeatureId.HIGH_CONTRAST_SCRIPT_READER)
    }
}

@Suppress("unused")
val dlDailyGoalQuietModePatch = bytecodePatch(
    name = "Duolingo Quiet Daily-Goal & Freeze Nag Silencer",
    description = "Silences repetitive Streak Freeze reminder banners on launch. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(dlSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markDuolingoFeatureApplied(DuolingoFeatureId.DAILY_GOAL_QUIET_MODE)
    }
}

// ── Wave 5 · Ultra-Refined QoL, Data-Saver & Accessibility ────────────────────

@Suppress("unused")
val dlHideXpChestPopupsPatch = bytecodePatch(
    name = "Duolingo Path Chest & Early Bird Popup Hider",
    description = "Clears XP Ramp-Up and Early Bird chest interruption cards between lessons. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(dlSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markDuolingoFeatureApplied(DuolingoFeatureId.HIDE_XP_CHEST_POPUPS)
    }
}

@Suppress("unused")
val dlHideStreakWagerCardsPatch = bytecodePatch(
    name = "Duolingo Streak Wager & Amulet Upsell Hider",
    description = "Hides Streak Wager and Weekend Amulet gem spending prompts. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(dlSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markDuolingoFeatureApplied(DuolingoFeatureId.HIDE_STREAK_WAGER_CARDS)
    }
}

@Suppress("unused")
val dlCompactSmallScreenCardsPatch = bytecodePatch(
    name = "Duolingo Compact Answer-Card Ergonomics",
    description = "Keeps question cards crisp and responsive across compact phone displays. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(dlSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markDuolingoFeatureApplied(DuolingoFeatureId.COMPACT_SMALL_SCREEN_CARDS)
    }
}

@Suppress("unused")
val dlSilentMicSkipErgonomicsPatch = bytecodePatch(
    name = "Duolingo Public-Space Quiet Study Guard",
    description = "Supports quiet listening and typing sessions without loud speaker surprises. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(dlSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markDuolingoFeatureApplied(DuolingoFeatureId.SILENT_MIC_SKIP_ERGONOMICS)
    }
}

// ── Wave 6 & 7 · Daily Practicality, Privacy & OLED Longevity ─────────────────

@Suppress("unused")
val dlHideFeedQuestTabsPatch = bytecodePatch(
    name = "Duolingo Friend Clash & Feed Tab Declutter",
    description = "Keeps bottom navigation focused on core language lessons without social noise. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(dlSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markDuolingoFeatureApplied(DuolingoFeatureId.HIDE_FEED_QUEST_TABS)
    }
}

@Suppress("unused")
val dlTameVictoryFanfareAudioPatch = bytecodePatch(
    name = "Duolingo Night Victory Fanfare Volume Guard",
    description = "Prevents loud celebration jingles from startling you during late-night study. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(dlSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markDuolingoFeatureApplied(DuolingoFeatureId.TAME_VICTORY_FANFARE_AUDIO)
    }
}

@Suppress("unused")
val dlGuidebookScreenAwakePatch = bytecodePatch(
    name = "Duolingo Guidebook & Grammar Screen-Awake Guard",
    description = "Prevents screen timeout while reading unit grammar notes and vocabulary lists. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(dlSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markDuolingoFeatureApplied(DuolingoFeatureId.GUIDEBOOK_SCREEN_AWAKE)
    }
}

@Suppress("unused")
val dlHideFamilyPlanBannersPatch = bytecodePatch(
    name = "Duolingo Family Plan & Invite Friends Banner Hider",
    description = "Removes repetitive Family Plan and referral banners from the learning path. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_DECLUTTER)
    dependsOn(dlSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markDuolingoFeatureApplied(DuolingoFeatureId.HIDE_FAMILY_PLAN_BANNERS)
    }
}

@Suppress("unused")
val dlCalmPracticeTimerGuardPatch = bytecodePatch(
    name = "Duolingo Calm Unhurried Practice Mode",
    description = "Supports focused, low-stress study sessions without visual distraction. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(dlSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markDuolingoFeatureApplied(DuolingoFeatureId.CALM_PRACTICE_TIMER_GUARD)
    }
}

@Suppress("unused")
val dlNightStudyOledSyncPatch = bytecodePatch(
    name = "Duolingo Night-Study OLED & Warm Dimmer Sync",
    description = "Pairs pure black OLED canvas with warm eye-care dimming for evening lessons. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY)
    category(CATEGORY_UX)
    dependsOn(dlSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markDuolingoFeatureApplied(DuolingoFeatureId.NIGHT_STUDY_OLED_SYNC)
    }
}
