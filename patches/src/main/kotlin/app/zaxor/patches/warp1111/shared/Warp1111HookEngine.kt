/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/warp1111/shared/Warp1111HookEngine.kt

package app.zaxor.patches.warp1111.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.zaxor.patches.warp1111.shared.Warp1111Constants.APP_CLASS
import app.zaxor.patches.warp1111.shared.Warp1111Constants.HOOKS_CLASS
import com.android.tools.smali.dexlib2.Opcode

internal fun BytecodePatchContext.ensureWarp1111AppCreateHook() {
    val appCls = mutableClassDefByOrNull(APP_CLASS) ?: return
    val onCreate = appCls.methods.firstOrNull {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
    } ?: appCls.methods.firstOrNull {
        it.name == "attachBaseContext" && it.returnType == "V" && it.implementation != null
    } ?: return
    if (onCreate.implementation!!.instructions.any { it.toString().contains("Warp1111Hooks;->onApplicationCreate") }) return
    onCreate.addInstructions(
        0,
        """
            invoke-static/range {p0 .. p0}, $HOOKS_CLASS->onApplicationCreate(Landroid/app/Application;)V
        """.trimIndent(),
    )
}

internal fun BytecodePatchContext.markWarp1111FeatureApplied(featureId: String) {
    val appCls = mutableClassDefByOrNull(APP_CLASS) ?: return
    val onCreate = appCls.methods.firstOrNull {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
    } ?: appCls.methods.firstOrNull {
        it.name == "attachBaseContext" && it.returnType == "V" && it.implementation != null
    } ?: return
    val insns = onCreate.implementation!!.instructions
    val returnIdx = insns.indexOfLast { it.opcode == Opcode.RETURN_VOID }.takeIf { it >= 0 } ?: 0
    onCreate.addInstructions(
        returnIdx,
        """
            const-string v0, "$featureId"
            invoke-static {v0}, $HOOKS_CLASS->markFeatureApplied(Ljava/lang/String;)V
        """.trimIndent(),
    )
}

internal fun BytecodePatchContext.ensureWarp1111SplashHook() {
    val cls = mutableClassDefByOrNull("Lcom/cloudflare/app/presentation/main/SplashActivity;") ?: return
    val onCreate = cls.methods.firstOrNull {
        it.name == "onCreate" && it.returnType == "V" &&
            it.parameterTypes.size == 1 && it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
            it.implementation != null
    } ?: return
    if (onCreate.implementation!!.instructions.any { it.toString().contains("Warp1111Hooks;->onSplashCreate") }) return
    onCreate.addInstructions(
        0,
        """
            invoke-static/range {p0 .. p0}, $HOOKS_CLASS->onSplashCreate(Landroid/app/Activity;)V
        """.trimIndent(),
    )
}


