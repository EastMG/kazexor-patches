/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/declutter/MessengerWaveJPatches.kt
// Kotlin / Morphe Patcher 2.7 / Clean-Room Wave J: Deep Declutter & KillSwitch Surgeon (19 patches)

package app.zaxor.patches.messenger.declutter

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_DECLUTTER
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_PRIVACY
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.ensureCallButtonsHooked
import app.zaxor.patches.messenger.shared.ensureChatLongPressMenuHooked
import app.zaxor.patches.messenger.shared.ensureSearchSectionsHooked
import app.zaxor.patches.messenger.shared.ensureTitleBarButtonsHooked
import app.zaxor.patches.messenger.shared.hookPluginGates
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

private val AVATAR_STICKER_GATES = setOf(
    "com.facebook.messaging.avatar.avatartab.plugins.AvatarAvatartabKillSwitch",
    "com.facebook.stickers.keyboardls.avatartab.plugins.core.KeyboardlsAvatartabCoreKillSwitch",
    "com.facebook.messaging.composer.avatar.plugins.stickersuggestions.StickerSuggestionsKillSwitch",
    "com.facebook.messaging.avatar.socialstickers.plugins.disclaimer.AvatarSocialstickersDisclaimerKillSwitch",
)

private val BUSINESS_REPLY_GATES = setOf(
    "com.facebook.messaging.business.plugins.suggestedreply.SuggestedReplyKillSwitch",
    "com.facebook.messaging.composer.quickreply.plugins.quickreplydataloader.ComposerQuickreplyQuickreplydataloaderKillSwitch",
    "com.facebook.messaging.composer.quickreply.plugins.quickreplyvisibility.ComposerQuickreplyQuickreplyvisibilityKillSwitch",
    "com.facebook.messaging.business.plugins.icebreaker.BusinessIcebreakerKillSwitch",
)

private val BUSINESS_TYPING_GATES = setOf(
    "com.facebook.messaging.business.agent.plugins.biim.BusinessAgentBiimKillSwitch",
    "com.facebook.messaging.business.bmop.plugins.BusinessBmopKillSwitch",
    "com.facebook.messaging.business.plugins.icebreaker.reengagement.BusinessIcebreakerReengagementKillSwitch",
)

private val CHAT_MOMENTS_GATES = setOf(
    "com.facebook.messaging.inbox.jewel.plugins.savedmoment.InboxJewelSavedmomentKillSwitch",
    "com.facebook.messaging.inbox.jewel.plugins.suggestedmoment.InboxJewelSuggestedmomentKillSwitch",
    "com.facebook.messaging.navigation.plugins.momentsfolder.NavigationMomentsfolderKillSwitch",
    "com.facebook.messaging.photobucket.plugins.momentadded.PhotobucketMomentaddedKillSwitch",
)

private val CUSTOMIZE_SHORTCUT_GATES = setOf(
    "com.facebook.messaging.msys.thread.threadcustomization.plugins.MsysThreadThreadcustomizationKillSwitch",
    "com.facebook.messaging.accounttheme.plugins.settings.AccountthemeSettingsKillSwitch",
)

private val EVENT_PROMPT_GATES = setOf(
    "com.facebook.messaging.events.plugins.qp.EventsQpKillSwitch",
    "com.facebook.messaging.events.plugins.reminder.EventsReminderKillSwitch",
    "com.facebook.messaging.events.plugins.threadview.EventsThreadviewKillSwitch",
    "com.facebook.messaging.events.plugins.xma.EventsXmaKillSwitch",
)

private val GAMES_IN_CALLS_GATES = setOf(
    "com.facebook.messaging.games.plugins.composerentrypoint.GamesComposerentrypointKillSwitch",
    "com.facebook.messaging.games.plugins.dailygamechallenge.GamesDailygamechallengeKillSwitch",
    "com.facebook.messaging.games.plugins.horizongamingchallenge.GamesHorizongamingchallengeKillSwitch",
    "com.facebook.messaging.games.plugins.launcher.mobile.GamesLauncherMobileKillSwitch",
    "com.facebook.messaging.games.plugins.threadlist.GamesThreadlistKillSwitch",
)

private val JOINED_COMMUNITIES_GATES = setOf(
    "com.facebook.messaging.communitymessaging.plugins.communitieschatsdrawerfoldersection.CommunitymessagingCommunitieschatsdrawerfoldersectionKillSwitch",
    "com.facebook.messaging.communitymessaging.plugins.folderslist.CommunitymessagingFolderslistKillSwitch",
    "com.facebook.messaging.communitymessaging.plugins.communitynavigation.CommunitymessagingCommunitynavigationKillSwitch",
)

private val YOUR_STORY_SHARE_GATES = setOf(
    "com.facebook.messaging.msys.thread.xma.plugins.storyshare.MsysThreadXmaStoryshareKillSwitch",
    "com.facebook.messaging.publicchats.plugins.sharetostory.PublicchatsSharetostoryKillSwitch",
)

private val QUICKSNAP_SURFACE_GATES = setOf(
    "com.facebook.messaging.quicksnap.plugins.QuicksnapKillSwitch",
    "com.facebook.messaging.inbox.tab.plugins.core.tabtoolbarbutton.quicksnapbutton.InboxTabCoreTabtoolbarbuttonQuicksnapbuttonKillSwitch",
    "com.facebook.messaging.closefriendsfeed.plugins.tab.ClosefriendsfeedTabKillSwitch",
    "com.facebook.messaging.inbox.jewel.plugins.quicksnapreaction.InboxJewelQuicksnapreactionKillSwitch",
    "com.facebook.messaging.inbox.jewel.plugins.quicksnapsent.InboxJewelQuicksnapsentKillSwitch",
)

@Suppress("unused")
val x0rComposerToolsInPlusPatch = bytecodePatch(
    name = "Collapse composer tools into + drawer",
    description = "Tucks secondary camera, gallery, and voice buttons into the + drawer so your message input bar stays wide and uncluttered. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_COMPOSER_TOOLS_IN_PLUS)
    }
}

@Suppress("unused")
val x0rHideAvatarStickersPatch = bytecodePatch(
    name = "Strip Avatar 3D sticker tray",
    description = "Removes Meta's 3D Avatar sticker tab and Avatar sticker suggestion rows from Messenger's sticker picker. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_AVATAR_STICKERS)
        hookPluginGates(MessengerFeatureId.X0R_HIDE_AVATAR_STICKERS, AVATAR_STICKER_GATES, required = false)
    }
}

@Suppress("unused")
val x0rHideBusinessReplySuggestionsPatch = bytecodePatch(
    name = "Suppress business quick-reply chips",
    description = "Hides automated quick-reply chips and icebreaker prompts inside business page conversations. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_BUSINESS_REPLY_SUGGESTIONS)
        hookPluginGates(MessengerFeatureId.X0R_HIDE_BUSINESS_REPLY_SUGGESTIONS, BUSINESS_REPLY_GATES, required = false)
    }
}

@Suppress("unused")
val x0rHideBusinessTypingSuggestionsPatch = bytecodePatch(
    name = "Suppress business typing suggestions",
    description = "Disables automated business typing completions and re-engagement prompts in business chats. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_BUSINESS_TYPING_SUGGESTIONS)
        hookPluginGates(MessengerFeatureId.X0R_HIDE_BUSINESS_TYPING_SUGGESTIONS, BUSINESS_TYPING_GATES, required = false)
    }
}

@Suppress("unused")
val x0rHideCallButtonsPatch = bytecodePatch(
    name = "Hide header audio & video call buttons",
    description = "Removes the audio and video call icons from the top conversation header bar to prevent accidental calls. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_CALL_BUTTONS)
        if (!ensureCallButtonsHooked()) {
            throw PatchException("Messenger x0rHideCallButtons: Could not locate call button builders")
        }
    }
}

@Suppress("unused")
val x0rHideChatMenuItemsPatch = bytecodePatch(
    name = "Clean thread info menu rows",
    description = "Hides cluttered secondary rows (Word Effects, Meta AI, Shared Albums) inside the conversation info screen. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_CHAT_MENU_ITEMS)
    }
}

@Suppress("unused")
val x0rHideChatMomentsPatch = bytecodePatch(
    name = "Hide Chat Moments cards",
    description = "Suppresses Chat Moments jewel suggestions and Moments folder entries across Messenger. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_CHAT_MOMENTS)
        hookPluginGates(MessengerFeatureId.X0R_HIDE_CHAT_MOMENTS, CHAT_MOMENTS_GATES, required = false)
    }
}

@Suppress("unused")
val x0rHideCustomizeShortcutsPatch = bytecodePatch(
    name = "Hide Customize theme shortcuts",
    description = "Hides repetitive Customize theme and chat-style upsell prompts inside thread settings. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_CUSTOMIZE_SHORTCUTS)
        hookPluginGates(MessengerFeatureId.X0R_HIDE_CUSTOMIZE_SHORTCUTS, CUSTOMIZE_SHORTCUT_GATES, required = false)
    }
}

@Suppress("unused")
val x0rHideEventPromptsPatch = bytecodePatch(
    name = "Suppress chat event prompts",
    description = "Blocks inline event creation banners and reminder cards inside Messenger conversations. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_EVENT_PROMPTS)
        hookPluginGates(MessengerFeatureId.X0R_HIDE_EVENT_PROMPTS, EVENT_PROMPT_GATES, required = false)
    }
}

@Suppress("unused")
val x0rHideGamesInCallsPatch = bytecodePatch(
    name = "Disable games & challenges in calls",
    description = "Removes mini-games, daily game challenges, and game launcher shortcuts from calls and chats. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_GAMES_IN_CALLS)
        hookPluginGates(MessengerFeatureId.X0R_HIDE_GAMES_IN_CALLS, GAMES_IN_CALLS_GATES, required = false)
    }
}

@Suppress("unused")
val x0rHideJoinedCommunitiesPatch = bytecodePatch(
    name = "Hide joined community folders",
    description = "Hides joined Community chat folders from the Messenger navigation drawer and inbox sidebar. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_JOINED_COMMUNITIES)
        hookPluginGates(MessengerFeatureId.X0R_HIDE_JOINED_COMMUNITIES, JOINED_COMMUNITIES_GATES, required = false)
    }
}

@Suppress("unused")
val x0rHideMarkAsReadActionPatch = bytecodePatch(
    name = "Hide Mark as read in chat menu",
    description = "Removes the Mark as read row from the chat list long-press menu to prevent accidentally clearing unread chats. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_MARK_AS_READ_ACTION)
        ensureChatLongPressMenuHooked()
    }
}

@Suppress("unused")
val x0rHideBlockedListAvatarsPatch = bytecodePatch(
    name = "Mask avatars on Blocked list",
    description = "Hides contact profile pictures when viewing Messenger's Blocked Users list. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_PRIVACY)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_BLOCKED_LIST_AVATARS)
    }
}

@Suppress("unused")
val x0rHideProfileMenuItemsPatch = bytecodePatch(
    name = "Clean Profile & Drawer menu rows",
    description = "Hides promotional and unused rows (Orders, Marketplace, Meta Verified) inside Messenger's profile drawer. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_PROFILE_MENU_ITEMS)
    }
}

@Suppress("unused")
val x0rHideRecentReelsSearchPatch = bytecodePatch(
    name = "Hide recent Reels in Search",
    description = "Filters recent Reels and Watch video rows out of Messenger Search results. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_RECENT_REELS_SEARCH)
        ensureSearchSectionsHooked()
    }
}

@Suppress("unused")
val x0rHideNewMessageButtonPatch = bytecodePatch(
    name = "Hide compose new-message button",
    description = "Removes the compose new-message pencil button from the top inbox title bar. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_NEW_MESSAGE_BUTTON)
        ensureTitleBarButtonsHooked()
    }
}

@Suppress("unused")
val x0rHideRecentPhotoCardPatch = bytecodePatch(
    name = "Hide recent photo tray card",
    description = "Hides the recent-photo suggestion card that pops up inside conversations after taking a screenshot or photo. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_RECENT_PHOTO_CARD)
    }
}

@Suppress("unused")
val x0rHideYourStorySharePatch = bytecodePatch(
    name = "Hide Your Story in share sheet",
    description = "Removes the Your Story target from share and forward sheets to prevent accidental public Story posts. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_HIDE_YOUR_STORY_SHARE)
        hookPluginGates(MessengerFeatureId.X0R_HIDE_YOUR_STORY_SHARE, YOUR_STORY_SHARE_GATES, required = false)
    }
}

@Suppress("unused")
val x0rDisableQuicksnapSurfacesPatch = bytecodePatch(
    name = "Disable Quicksnap & Instants surfaces",
    description = "Disables Quicksnap toolbar buttons, Close Friends Feed tabs, and reaction prompts across Messenger. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_DECLUTTER)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_DISABLE_QUICKSNAP_SURFACES)
        hookPluginGates(MessengerFeatureId.X0R_DISABLE_QUICKSNAP_SURFACES, QUICKSNAP_SURFACE_GATES, required = false)
    }
}
