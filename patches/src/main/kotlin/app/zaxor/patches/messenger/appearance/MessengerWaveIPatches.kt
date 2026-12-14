/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/appearance/MessengerWaveIPatches.kt
// Kotlin / Morphe Patcher 2.7 / Clean-Room Wave I: Tab Navigation & Layout Studio (14 patches)

package app.zaxor.patches.messenger.appearance

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensureStoryRingHooked
import app.zaxor.patches.messenger.shared.ensureTabConfigHooked
import app.zaxor.patches.messenger.shared.hookPluginGates
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

private val CLASSIC_EMOJI_GATES = setOf(
    "com.facebook.messaging.emoji.plugins.expression.EmojiExpressionKillSwitch",
    "com.facebook.messaging.suggestedkeyboard.plugins.core.SuggestedkeyboardCoreKillSwitch",
)

@Suppress("unused")
val x0rHideNotificationsTabPatch = bytecodePatch(
    name = "Hide Notifications bottom tab",
    description = "Removes the Notifications / Highlights tab from Messenger's bottom navigation bar. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_NOTIFICATIONS_TAB)
        if (!ensureTabConfigHooked()) {
            throw PatchException("Messenger x0rHideNotificationsTab: Could not locate MessengerTabConfigurationCreator")
        }
    }
}

@Suppress("unused")
val x0rHidePeopleTabPatch = bytecodePatch(
    name = "Hide People bottom tab",
    description = "Removes the People / Contacts tab from Messenger's bottom navigation bar. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_PEOPLE_TAB)
        if (!ensureTabConfigHooked()) {
            throw PatchException("Messenger x0rHidePeopleTab: Could not locate MessengerTabConfigurationCreator")
        }
    }
}

@Suppress("unused")
val x0rShowInstantsTabPatch = bytecodePatch(
    name = "Reveal Instants bottom tab",
    description = "Reveals the Instants / Quicksnap tab directly on Messenger's bottom navigation bar. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_SHOW_INSTANTS_TAB)
        if (!ensureTabConfigHooked()) {
            throw PatchException("Messenger x0rShowInstantsTab: Could not locate MessengerTabConfigurationCreator")
        }
    }
}

@Suppress("unused")
val x0rShowMenuTabPatch = bytecodePatch(
    name = "Reveal Menu bottom tab",
    description = "Reveals the Menu tab directly on Messenger's bottom navigation bar. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_SHOW_MENU_TAB)
        if (!ensureTabConfigHooked()) {
            throw PatchException("Messenger x0rShowMenuTab: Could not locate MessengerTabConfigurationCreator")
        }
    }
}

@Suppress("unused")
val x0rShowPeopleTabPatch = bytecodePatch(
    name = "Reveal People bottom tab",
    description = "Restores the People / Contacts tab onto Messenger's bottom navigation bar. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_SHOW_PEOPLE_TAB)
        if (!ensureTabConfigHooked()) {
            throw PatchException("Messenger x0rShowPeopleTab: Could not locate MessengerTabConfigurationCreator")
        }
    }
}

@Suppress("unused")
val x0rShowSettingsTabPatch = bytecodePatch(
    name = "Reveal Settings bottom tab",
    description = "Adds a direct Settings / Me tab onto Messenger's bottom navigation bar. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_SHOW_SETTINGS_TAB)
        if (!ensureTabConfigHooked()) {
            throw PatchException("Messenger x0rShowSettingsTab: Could not locate MessengerTabConfigurationCreator")
        }
    }
}

@Suppress("unused")
val x0rThinStoryRingsPatch = bytecodePatch(
    name = "Slim Story ring stroke",
    description = "Reduces the stroke width of active Story rings around profile avatars using live percentage scaling. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_THIN_STORY_RINGS)
        if (!ensureStoryRingHooked()) {
            throw PatchException("Messenger x0rThinStoryRings: Could not locate Story ring mount spec")
        }
    }
}

@Suppress("unused")
val x0rSmallerStoriesRowPatch = bytecodePatch(
    name = "Compact Stories & Notes row",
    description = "Scales down the height of the top Stories & Notes tray instead of hiding it completely. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_SMALLER_STORIES_ROW)
    }
}

@Suppress("unused")
val x0rSquareProfileAvatarsPatch = bytecodePatch(
    name = "Squircle & square contact avatars",
    description = "Shapes circular contact profile avatars into sleek rounded squares across inbox and chat headers. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_SQUARE_PROFILE_AVATARS)
    }
}

@Suppress("unused")
val x0rInvisibleButtonsPatch = bytecodePatch(
    name = "Translucent ghost action buttons",
    description = "Lowers the visual opacity of secondary chat and toolbar action buttons while preserving full tap targets. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_INVISIBLE_BUTTONS)
    }
}

@Suppress("unused")
val x0rCustomTabIconsPatch = bytecodePatch(
    name = "Custom bottom tab icon studio",
    description = "Applies your active Liquid Glass accent palette and styling to Messenger's bottom navigation tab icons. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_CUSTOM_TAB_ICONS)
    }
}

@Suppress("unused")
val x0rCaptionAbovePhotoPatch = bytecodePatch(
    name = "Photo caption above media",
    description = "Reorders media message containers so photo text captions appear cleanly above the image instead of below. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_CAPTION_ABOVE_PHOTO)
    }
}

@Suppress("unused")
val x0rClassicEmojiDrawerPatch = bytecodePatch(
    name = "Classic emoji drawer layout",
    description = "Suppresses cluttered expression suggestion rows to keep Messenger's emoji drawer clean and classic. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_CLASSIC_EMOJI_DRAWER)
        hookPluginGates(MessengerFeatureId.X0R_CLASSIC_EMOJI_DRAWER, CLASSIC_EMOJI_GATES, required = false)
    }
}

@Suppress("unused")
val x0rKeepEmojiSearchTabPatch = bytecodePatch(
    name = "Pin emoji search to emoji tab",
    description = "Keeps expression search anchored on the Emoji tab instead of automatically jumping into Stickers or GIFs. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_KEEP_EMOJI_SEARCH_TAB)
    }
}
