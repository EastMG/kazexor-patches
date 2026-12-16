/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/threads/shared/ThreadsHookEngine.kt
// Kotlin / Morphe Patcher / Safe zero-clobber bytecode hook helpers for Threads 459.0.0.50.69

package app.zaxor.patches.threads.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.zaxor.patches.shared.availableLocalScratchRegisters
import app.zaxor.patches.shared.injectSafeBooleanOverrideAtEntry
import app.zaxor.patches.shared.injectSafeFeatureMarker
import app.zaxor.patches.shared.injectSafePostSuperOnCreateInterceptor
import app.zaxor.patches.shared.injectSafeVoidGuardAtEntry
import app.zaxor.patches.threads.shared.ThreadsConstants.APP_CLASS
import app.zaxor.patches.threads.shared.ThreadsConstants.HOOKS_CLASS
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private val THREADS_BROWSER_ACTIVITIES = listOf(
    "Lcom/instagram/barcelona/inappbrowser/fragments/ThreadsBrowserLiteActivity;",
    "Lcom/instagram/inappbrowser/fragments/BrowserLiteInMainProcessIGActivity;",
    "Lcom/instagram/business/instantexperiences/ui/InstantExperiencesBrowserActivity;",
    "Lcom/instagram/fxcal/browser/FxChromeCustomTabsActivity;",
    "Lcom/instagram/inappbrowser/actions/BrowserActionActivity;",
    "Lcom/fbpay/customtabs/CustomTabsActivity;",
    "Lcom/facebook/browser/lite/BrowserLiteActivity;",
    "Lcom/facebook/browser/lite/BrowserLiteInMainProcessActivity;",
    "Lcom/instagram/inappbrowser/activities/IgInAppBrowserActivity;",
)

private val THREADS_ANALYTICS2_CLASSES = listOf(
    "Lcom/facebook/analytics2/logger/legacy/uploader/AlarmBasedUploadService;",
    "Lcom/facebook/analytics2/logger/legacy/uploader/LollipopUploadService;",
    "Lcom/facebook/analytics2/logger/service/LollipopUploadSafeService;",
    "Lcom/facebook/analytics2/logger/GooglePlayUploadService;",
    "Lcom/facebook/analytics2/fabric/onefabric/FFAlarmUploadJobService;",
)

private val THREADS_XANALYTICS_CLASSES = listOf(
    "Lcom/facebook/xanalytics/XAnalyticsAdapterHolder;",
    "Lcom/facebook/xanalytics/XAnalyticsHolder;",
    "Lcom/facebook/cameracore/mediapipeline/services/analyticslogger/implementation/AnalyticsLoggerImpl;",
)

private const val LOCATION_PLUGIN_CLASS = "Lcom/instagram/location/impl/LocationPluginImpl;"
private const val TIGON_REQUEST_BUILDER = "Lcom/facebook/tigon/iface/TigonRequestBuilder;"
private const val XAV_PROMO_ACTIVITY =
    "Lcom/facebook/oxygen/preloads/integration/install/ig4a/xavfullscreen/XavFbInstallVariantActivity;"

internal fun BytecodePatchContext.ensureThreadsAppCreateHook() {
    val appCls = mutableClassDefByOrNull(APP_CLASS) ?: return
    val onCreate = appCls.methods.firstOrNull {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
    } ?: appCls.methods.firstOrNull {
        it.name == "attachBaseContext" && it.returnType == "V" && it.implementation != null
    } ?: return
    val insns = onCreate.implementation!!.instructions.toList()
    if (insns.any { it.toString().contains("ThreadsHooks;->onApplicationCreate") }) return
    val superIdx = insns.indexOfFirst { ins ->
        (ins.opcode == Opcode.INVOKE_SUPER || ins.opcode == Opcode.INVOKE_SUPER_RANGE) &&
            ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.name == onCreate.name
    }
    val insertAt = if (superIdx >= 0) superIdx + 1 else 0
    onCreate.addInstructions(
        insertAt,
        "invoke-static/range {p0 .. p0}, $HOOKS_CLASS->onApplicationCreate(Landroid/app/Application;)V",
    )
}

internal fun BytecodePatchContext.markThreadsFeatureApplied(featureId: String) {
    injectSafeFeatureMarker(APP_CLASS, HOOKS_CLASS, "markFeatureApplied", featureId)
}

internal fun BytecodePatchContext.ensureThreadsBrowserHook() {
    for (clsName in THREADS_BROWSER_ACTIVITIES) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        val onCreate = cls.methods.firstOrNull {
            it.name == "onCreate" &&
                it.returnType == "V" &&
                it.parameterTypes.size == 1 &&
                it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
                it.implementation != null
        } ?: continue
        onCreate.injectSafePostSuperOnCreateInterceptor(
            HOOKS_CLASS,
            "interceptInAppBrowser",
            "zaxor_th_allow_iab",
            "interceptInAppBrowserVoid",
        )
    }
}

internal fun BytecodePatchContext.ensureThreadsCrossAppPromoHook() {
    val cls = mutableClassDefByOrNull(XAV_PROMO_ACTIVITY) ?: return
    val onCreate = cls.methods.firstOrNull {
        it.name == "onCreate" &&
            it.returnType == "V" &&
            it.parameterTypes.size == 1 &&
            it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
            it.implementation != null
    } ?: return
    onCreate.injectSafePostSuperOnCreateInterceptor(
        HOOKS_CLASS,
        "interceptCrossAppPromo",
        "zaxor_th_allow_xav",
        "interceptCrossAppPromoVoid",
    )
}

internal fun BytecodePatchContext.ensureThreadsTelemetryHook() {
    for (xType in THREADS_XANALYTICS_CLASSES) {
        val cls = mutableClassDefByOrNull(xType) ?: continue
        for (m in cls.methods) {
            if ((m.name == "flush" || m.name == "logEvent" || m.name == "logRealtimeEvent" ||
                    m.name == "logCounter" || m.name == "logRawEvent" || m.name == "logSessionEvent") &&
                m.returnType == "V"
            ) {
                m.injectSafeVoidGuardAtEntry(HOOKS_CLASS, "shouldSuppressTelemetry", "zaxor_th_allow_xana")
            }
        }
    }

    for (svcType in THREADS_ANALYTICS2_CLASSES) {
        val cls = mutableClassDefByOrNull(svcType) ?: continue
        for (m in cls.methods) {
            if ((m.name == "onCreate" || m.name == "onReceive") && m.returnType == "V") {
                m.injectSafeVoidGuardAtEntry(HOOKS_CLASS, "shouldSuppressTelemetry", "zaxor_th_allow_ana2")
            } else if (m.name == "onStartJob" && m.returnType == "Z") {
                m.injectSafeBooleanOverrideAtEntry(HOOKS_CLASS, "shouldSuppressTelemetry", false, "zaxor_th_allow_ana2_job")
            }
        }
    }
}

internal fun BytecodePatchContext.ensureThreadsLocationPrivacyHook() {
    val cls = mutableClassDefByOrNull(LOCATION_PLUGIN_CLASS) ?: return
    for (m in cls.methods) {
        if (m.name != "getLastLocation" || m.returnType != "Landroid/location/Location;") continue
        val impl = m.implementation ?: continue
        if (m.availableLocalScratchRegisters() < 1) continue
        if (impl.instructions.any { it.toString().contains("ThreadsHooks;->shouldSuppressPreciseLocation") }) continue
        m.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $HOOKS_CLASS->shouldSuppressPreciseLocation()Z
                move-result v0
                if-eqz v0, :zaxor_th_allow_loc
                const/4 v0, 0x0
                return-object v0
                :zaxor_th_allow_loc
                nop
            """.trimIndent(),
        )
    }
}

internal fun BytecodePatchContext.ensureThreadsTigonFilterHook() {
    val cls = mutableClassDefByOrNull(TIGON_REQUEST_BUILDER) ?: return
    val ctor = cls.methods.firstOrNull {
        it.name == "<init>" &&
            it.returnType == "V" &&
            it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/lang/String;", "Ljava/lang/String;") &&
            it.implementation != null
    } ?: return
    val impl = ctor.implementation!!
    if (impl.registerCount !in 3..255) return
    if (impl.instructions.any { it.toString().contains("ThreadsHooks;->filterTigonUrl") }) return
    ctor.addInstructions(
        0,
        """
            invoke-static/range {p2 .. p2}, $HOOKS_CLASS->filterTigonUrl(Ljava/lang/String;)Ljava/lang/String;
            move-result-object p2
        """.trimIndent(),
    )
}
