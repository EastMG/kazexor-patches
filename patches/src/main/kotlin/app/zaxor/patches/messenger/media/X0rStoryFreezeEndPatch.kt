/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/media/X0rStoryFreezeEndPatch.kt
// Kotlin / Morphe Patcher 2.7 / Clean-room Story auto-advance hold while keeping manual navigation

package app.zaxor.patches.messenger.media

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_MEDIA
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.WAVE7_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val MONTAGE_VIEWER_FRAGMENT =
    "Lcom/facebook/messaging/montage/viewer/MontageViewerFragment;"
private const val MONTAGE_PROGRESS_VIEW =
    "Lcom/facebook/messaging/montage/viewer/progressindicator/MontageProgressIndicatorView;"
private const val ANIMATOR_LISTENER_ADAPTER =
    "Landroid/animation/AnimatorListenerAdapter;"

@Suppress("unused")
val x0rStoryFreezeEndPatch = bytecodePatch(
    name = "Story freeze at end",
    description = "Holds the current Story on screen when its timer completes instead of auto-advancing to the next person, while preserving manual taps and swipes. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_MEDIA)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.X0R_STORY_FREEZE_END)

        val viewerCls = mutableClassDefByOrNull(MONTAGE_VIEWER_FRAGMENT)
            ?: throw PatchException("X0R Story freeze: missing $MONTAGE_VIEWER_FRAGMENT")

        val autoAdvanceHandlers = viewerCls.methods.filter { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.returnType == "V" &&
                m.parameterTypes.size == 2 &&
                m.parameterTypes[0] == MONTAGE_VIEWER_FRAGMENT &&
                m.parameterTypes[1] == "Ljava/lang/String;" &&
                m.implementation?.instructions?.any { ins ->
                    ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string == "AUTO_PLAY"
                } == true
        }
        if (autoAdvanceHandlers.isEmpty()) {
            throw PatchException("X0R Story freeze: missing static (MontageViewerFragment, String)V AUTO_PLAY handler")
        }

        for (autoAdvanceHandler in autoAdvanceHandlers) {
            autoAdvanceHandler.addInstructionsWithLabels(
                0,
                """
                    invoke-static {p1}, $WAVE7_CLASS->shouldFreezeStoryAdvance(Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :zaxor_allow_story_adv
                    return-void
                    :zaxor_allow_story_adv
                    nop
                """.trimIndent(),
            )
        }

        // Issue #169: Also freeze MontageProgressIndicatorView's AnimatorListenerAdapter.onAnimationEnd(Animator)
        // structurally (zero hardcoded obfuscated class names) so Stories hold at 100% instead of advancing
        // to the next card or next user when the progress bar timer completes.
        val progressAdapterTypes = ArrayList<String>()
        classDefForEach { cls ->
            if (cls.superclass != ANIMATOR_LISTENER_ADAPTER) return@classDefForEach
            val holdsProgressView = cls.fields.any { it.type == MONTAGE_PROGRESS_VIEW }
            if (holdsProgressView) {
                progressAdapterTypes.add(cls.type)
            }
        }
        for (adapterType in progressAdapterTypes) {
            val mutAdapter = mutableClassDefBy(adapterType)
            for (m in mutAdapter.methods) {
                if (m.name == "onAnimationEnd" &&
                    m.returnType == "V" &&
                    m.parameterTypes.size == 1 &&
                    m.parameterTypes[0] == "Landroid/animation/Animator;"
                ) {
                    m.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, $WAVE7_CLASS->isStoryFreezeEnabled()Z
                            move-result v0
                            if-eqz v0, :zaxor_allow_progress_end
                            return-void
                            :zaxor_allow_progress_end
                            nop
                        """.trimIndent(),
                    )
                }
            }
        }
    }
}
