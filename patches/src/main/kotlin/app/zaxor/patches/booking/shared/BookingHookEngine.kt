/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/booking/shared/BookingHookEngine.kt

package app.zaxor.patches.booking.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.zaxor.patches.booking.shared.BookingConstants.APP_CLASS
import app.zaxor.patches.booking.shared.BookingConstants.HOOKS_CLASS
import app.zaxor.patches.shared.injectSafeFeatureMarker
import app.zaxor.patches.shared.injectSafePostSuperOnCreateInterceptor
import app.zaxor.patches.shared.injectSafeVoidGuardAtEntry

internal fun BytecodePatchContext.ensureBookingAppCreateHook() {
    val appCls = mutableClassDefByOrNull(APP_CLASS) ?: return
    val onCreate = appCls.methods.firstOrNull {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
    } ?: appCls.methods.firstOrNull {
        it.name == "attachBaseContext" && it.returnType == "V" && it.implementation != null
    } ?: return
    if (onCreate.implementation!!.instructions.any { it.toString().contains("BookingHooks;->onApplicationCreate") }) return
    onCreate.addInstructions(
        0,
        """
            invoke-static/range {p0 .. p0}, $HOOKS_CLASS->onApplicationCreate(Landroid/app/Application;)V
        """.trimIndent(),
    )
}

internal fun BytecodePatchContext.markBookingFeatureApplied(featureId: String) {
    injectSafeFeatureMarker(APP_CLASS, HOOKS_CLASS, "markFeatureApplied", featureId)
}

internal fun BytecodePatchContext.ensureBookingTelemetryHook() {
    val consentTargets = listOf(
        "Lcom/booking/appsflyerservices/consent/AppsFlyerMarketingConsentTracker;" to setOf("setConsent"),
        "Lcom/booking/appsflyerservices/consent/AppsFlyerConsentHelper;" to setOf("setDMAConsentOnAppsFlyer"),
    )
    var idx = 0
    for ((clsName, methodNames) in consentTargets) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        for (m in cls.methods) {
            if (m.name in methodNames && m.returnType == "V" && m.implementation != null) {
                idx++
                m.injectSafeVoidGuardAtEntry(
                    HOOKS_CLASS,
                    "shouldSuppressTelemetry",
                    "zaxor_bk_allow_af_consent_$idx",
                )
            }
        }
    }
}

internal fun BytecodePatchContext.ensureBookingScreenshotShieldHook() {
    val cls = mutableClassDefByOrNull("Lcom/booking/debug/screenshot/ScreenshotDetector;") ?: return
    val start = cls.methods.firstOrNull {
        it.name == "start" && it.returnType == "V" && it.parameterTypes.isEmpty() && it.implementation != null
    } ?: return
    start.injectSafeVoidGuardAtEntry(
        HOOKS_CLASS,
        "shouldBlockScreenshotDetector",
        "zaxor_bk_allow_ss",
    )
}

internal fun BytecodePatchContext.ensureBookingSdkTelemetryAndAdShieldHook() {
    val sdkTargets = listOf(
        "Lio/embrace/android/embracesdk/Embrace;" to setOf(
            "addBreadcrumb",
            "logMessage",
            "logInfo",
            "logWarning",
            "logError",
            "start",
        ),
        "Lcom/google/firebase/analytics/FirebaseAnalytics;" to setOf("logEvent", "setCurrentScreen"),
        "Lcom/appsflyer/AppsFlyerLib;" to setOf("logEvent", "start"),
        "Lcom/facebook/appevents/AppEventsLogger;" to setOf("logEvent"),
        "Lcom/google/android/gms/ads/AdLoader;" to setOf("loadAd", "loadAds"),
    )
    var idx = 0
    for ((clsName, methodNames) in sdkTargets) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        for (m in cls.methods) {
            if (m.name !in methodNames || m.returnType != "V" || m.implementation == null) continue
            idx++
            m.injectSafeVoidGuardAtEntry(
                HOOKS_CLASS,
                "shouldSuppressTelemetry",
                "zaxor_bk_allow_sdk_$idx",
            )
        }
    }
}

internal fun BytecodePatchContext.ensureBookingSurveyAndShareHook() {
    val surveyActivities = listOf(
        "Lcom/booking/survey/gizmo/GizmoWebViewActivity;",
        "Lcom/booking/survey/cancellation/SurveyActivity;",
    )
    for ((idx, clsName) in surveyActivities.withIndex()) {
        val cls = mutableClassDefByOrNull(clsName) ?: continue
        val onCreate = cls.methods.firstOrNull {
            it.name == "onCreate" && it.returnType == "V" &&
                it.parameterTypes.size == 1 && it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
                it.implementation != null
        } ?: continue
        onCreate.injectSafePostSuperOnCreateInterceptor(
            HOOKS_CLASS,
            "interceptSurveyActivity",
            "zaxor_bk_allow_survey_$idx",
            "onSurveyActivityCreated",
        )
    }

    val shareCls = mutableClassDefByOrNull("Lcom/booking/sharing/MinimalistShareActivity;")
    val shareOnCreate = shareCls?.methods?.firstOrNull {
        it.name == "onCreate" && it.returnType == "V" &&
            it.parameterTypes.size == 1 && it.parameterTypes[0].toString() == "Landroid/os/Bundle;" &&
            it.implementation != null
    }
    shareOnCreate?.injectSafePostSuperOnCreateInterceptor(
        HOOKS_CLASS,
        "interceptMinimalistShareActivity",
        "zaxor_bk_allow_min_share",
        "onMinimalistShareCreated",
    )
}
