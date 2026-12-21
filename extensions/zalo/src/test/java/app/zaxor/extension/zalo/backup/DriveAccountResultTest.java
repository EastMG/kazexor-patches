/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.zalo.backup;

import android.accounts.AccountManager;
import android.app.Activity;
import android.content.Intent;
import android.os.Looper;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
public class DriveAccountResultTest {
    private static final int DRIVE = ZaloMicroGSupport.REQUEST_CODE_DRIVE_AUTH;
    private static final String KEY = AccountManager.KEY_ACCOUNT_NAME;
    private static final String FIRST = "first@example.invalid";
    private static final String SECOND = "second@example.invalid";

    public static final class Screen {
        final List<String> calls = new ArrayList<>();
        public void S6(String account) { calls.add(account); }
    }

    @After public void clear() {
        ZaloMicroGSupport.clearPendingAuthAccount();
    }

    @Test public void selectingAnotherAccountSupersedesQueuedRefresh() {
        Screen screen = new Screen();
        ZaloMicroGSupport.scheduleAccountRefresh(screen, FIRST);
        ZaloMicroGSupport.scheduleAccountRefresh(screen, SECOND);
        shadowOf(Looper.getMainLooper()).idleFor(300, TimeUnit.MILLISECONDS);
        assertEquals(Arrays.asList(SECOND), screen.calls);
    }

    @Test public void cancellationStopsPendingRefresh() {
        Screen screen = new Screen();
        ZaloMicroGSupport.scheduleAccountRefresh(screen, FIRST);
        ZaloMicroGSupport.normalizeSyncActivityResult(DRIVE, Activity.RESULT_CANCELED, null);
        shadowOf(Looper.getMainLooper()).idleFor(300, TimeUnit.MILLISECONDS);
        assertTrue(screen.calls.isEmpty());
    }

    @Test public void missingDataStillGoesThroughHostValidation() {
        Intent empty = ZaloMicroGSupport.normalizeSyncActivityResult(DRIVE, Activity.RESULT_OK, null);
        assertNotNull(empty);
        assertNull(empty.getStringExtra(KEY));
        ZaloMicroGSupport.rememberPendingAuthAccount(FIRST);
        Intent raw = new Intent().putExtra("sentinel", 42);
        Intent normalized = ZaloMicroGSupport.normalizeSyncActivityResult(DRIVE, Activity.RESULT_OK, raw);
        assertEquals(FIRST, normalized.getStringExtra(KEY));
        assertEquals(42, normalized.getIntExtra("sentinel", 0));
        assertFalse(raw.hasExtra(KEY));
        assertNull(ZaloMicroGSupport.normalizeSyncActivityResult(DRIVE, Activity.RESULT_OK, null)
                .getStringExtra(KEY));
    }

    @Test public void unrelatedResultDoesNotConsumeSelectionAndCancellationClearsIt() {
        ZaloMicroGSupport.rememberPendingAuthAccount(FIRST);
        assertNull(ZaloMicroGSupport.normalizeSyncActivityResult(99, Activity.RESULT_OK, null));
        assertEquals(FIRST, ZaloMicroGSupport.normalizeSyncActivityResult(DRIVE, Activity.RESULT_OK, null)
                .getStringExtra(KEY));
        ZaloMicroGSupport.rememberPendingAuthAccount(FIRST);
        assertNull(ZaloMicroGSupport.normalizeSyncActivityResult(DRIVE, Activity.RESULT_CANCELED, null));
        assertNull(ZaloMicroGSupport.normalizeSyncActivityResult(DRIVE, Activity.RESULT_OK, null)
                .getStringExtra(KEY));
    }

    @Test public void explicitAccountWinsAndStaleSelectionIsNotReplayed() {
        ZaloMicroGSupport.rememberPendingAuthAccount(FIRST);
        Intent selected = new Intent().putExtra(KEY, SECOND);
        assertSame(selected, ZaloMicroGSupport.normalizeSyncActivityResult(DRIVE, Activity.RESULT_OK, selected));
        assertNull(ZaloMicroGSupport.normalizeSyncActivityResult(DRIVE, Activity.RESULT_OK, null)
                .getStringExtra(KEY));
    }

    public static final class Result {
        final int state;
        Result(int state) { this.state = state; }
    }

    public static final class DelayedRefresh {
        int calls;
        final Result initial = new Result(1);
        public Object refresh(Object request) {
            calls++;
            if (calls == 1) {
                ZaloMicroGSupport.normalizeSyncActivityResult(DRIVE, Activity.RESULT_CANCELED, null);
                return initial;
            }
            return new Result(0);
        }
    }

    @Test public void cancelledNetworkRequestDoesNotRetryOnWorker() throws Exception {
        DelayedRefresh useCase = new DelayedRefresh();
        java.util.concurrent.FutureTask<Object> worker = new java.util.concurrent.FutureTask<>(() -> {
            try {
                return DriveTokenRecovery.refresh(useCase, new Object());
            } catch (Throwable failure) {
                throw new AssertionError(failure);
            }
        });
        new Thread(worker).start();
        assertSame(useCase.initial, worker.get(6, TimeUnit.SECONDS));
        assertEquals(1, useCase.calls);
    }

    public static final class Request {
        final String token;
        final int state;
        final String account;
        final boolean force;

        public Request(String token, int state, String account, boolean force) {
            this.token = token;
            this.state = state;
            this.account = account;
            this.force = force;
        }
    }

    public static final class NetworkRetry {
        final List<Request> requests = new ArrayList<>();
        public Object refresh(Object value) {
            requests.add((Request) value);
            return new Result(requests.size() == 1 ? 1 : 0);
        }
    }

    public static final class UnknownRetryResult {
        int calls;
        final Object unknown = new Object();
        public Object refresh(Object request) {
            calls++;
            if (calls == 1) return new Result(1);
            if (calls == 2) return unknown;
            return new Result(0);
        }
    }

    @Test public void unreadableRetryResultDoesNotTriggerForcedRefresh() throws Exception {
        UnknownRetryResult useCase = new UnknownRetryResult();
        Request original = new Request("fixture", 4, SECOND, true);
        java.util.concurrent.FutureTask<Object> worker = new java.util.concurrent.FutureTask<>(() -> {
            try {
                return DriveTokenRecovery.refresh(useCase, original);
            } catch (Throwable failure) {
                throw new AssertionError(failure);
            }
        });
        new Thread(worker).start();
        assertSame(useCase.unknown, worker.get(15, TimeUnit.SECONDS));
        assertEquals(2, useCase.calls);
    }

    @Test public void networkRetryDoesNotReplayForcedInvalidation() throws Exception {
        NetworkRetry useCase = new NetworkRetry();
        Request original = new Request("opaque@fixture", 4, SECOND, true);
        java.util.concurrent.FutureTask<Object> worker = new java.util.concurrent.FutureTask<>(() -> {
            try {
                return DriveTokenRecovery.refresh(useCase, original);
            } catch (Throwable failure) {
                throw new AssertionError(failure);
            }
        });
        new Thread(worker).start();
        assertEquals(0, ((Result) worker.get(12, TimeUnit.SECONDS)).state);
        assertEquals(2, useCase.requests.size());
        assertSame(original, useCase.requests.get(0));
        assertTrue(original.force);
        assertEquals("opaque@fixture", original.token);
        Request retry = useCase.requests.get(1);
        assertFalse(retry.force);
        assertEquals("", retry.token);
        assertEquals(SECOND, retry.account);
    }

    @Test public void retryPreservesAccountAndSeparatesAuthFailureFromNetworkFailure() throws Exception {
        Request original = new Request("opaque@fixture", 0, FIRST, true);
        Request network = (Request) DriveTokenRecovery.retryRequest(original, null, 4, true);
        assertEquals(FIRST, network.account);
        assertEquals(4, network.state);
        assertFalse(network.force);
        assertEquals("", network.token);
        Request auth = (Request) DriveTokenRecovery.retryRequest(original, null, 3, false);
        assertEquals(FIRST, auth.account);
        assertEquals("opaque@fixture", auth.token);
        assertTrue(auth.force);
        assertNull(DriveTokenRecovery.retryRequest(new Request("opaque@fixture", 4, "", true), null, 4, true));
        assertNull(DriveTokenRecovery.retryRequest(new Object(), null, 1, true));
    }

    @Test public void socketResetDoesNotForceDriveSignOut() {
        Throwable error = new java.io.IOException(new java.net.SocketException("Connection reset"));
        assertTrue(DriveTokenRecovery.isNetworkFailure(error));
        assertTrue(DriveTokenRecovery.retryWithoutReset(4, DriveTokenRecovery.isNetworkFailure(error)));
        assertEquals("IOException: NetworkError", DriveTokenRecovery.describe(error));
    }

    @Test public void missingRouteIsNetworkFailureAndDoesNotLeakAddress() {
        Throwable error = new java.net.NoRouteToHostException("private.example.invalid");
        assertTrue(DriveTokenRecovery.isNetworkFailure(error));
        assertEquals("NoRouteToHostException: NetworkError", DriveTokenRecovery.describe(error));
    }

    @Config(sdk = 34)
    @Test public void foregroundConsentKeepsResultOnRequestingActivity() {
        android.app.Application application = org.robolectric.RuntimeEnvironment.getApplication();
        app.zaxor.extension.zalo.shared.ZaloEnv.ensureActivityTracking(application);
        org.robolectric.android.controller.ActivityController<Activity> controller =
                org.robolectric.Robolectric.buildActivity(Activity.class).setup();
        try {
            Activity host = controller.get();
            int disruptive = Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_MULTIPLE_TASK
                    | Intent.FLAG_ACTIVITY_NEW_DOCUMENT | Intent.FLAG_ACTIVITY_FORWARD_RESULT
                    | Intent.FLAG_ACTIVITY_CLEAR_TASK;
            Intent original = new Intent("test.consent").setPackage(ZaloMicroGSupport.PACKAGE)
                    .addFlags(disruptive | Intent.FLAG_ACTIVITY_NO_ANIMATION)
                    .putExtra("sentinel", 42);
            assertTrue(ZaloMicroGSupport.tryLaunchConsentActivity(host, original));
            shadowOf(Looper.getMainLooper()).idle();
            org.robolectric.shadows.ShadowActivity.IntentForResult launch =
                    shadowOf(host).getNextStartedActivityForResult();
            assertNotNull(launch);
            assertEquals(DRIVE, launch.requestCode);
            assertEquals(Intent.FLAG_ACTIVITY_NO_ANIMATION, launch.intent.getFlags());
            assertEquals(42, launch.intent.getIntExtra("sentinel", 0));
            assertEquals(disruptive | Intent.FLAG_ACTIVITY_NO_ANIMATION, original.getFlags());
        } finally {
            controller.pause().stop().destroy();
        }
    }

    @Test public void cancelledConsentDoesNotSuppressTheNextSelection() {
        android.app.Application application = org.robolectric.RuntimeEnvironment.getApplication();
        app.zaxor.extension.zalo.shared.ZaloEnv.ensureActivityTracking(application);
        org.robolectric.android.controller.ActivityController<Activity> controller =
                org.robolectric.Robolectric.buildActivity(Activity.class).setup();
        try {
            Activity host = controller.get();
            Intent first = new Intent("test.first").setPackage(ZaloMicroGSupport.PACKAGE);
            Intent second = new Intent("test.second").setPackage(ZaloMicroGSupport.PACKAGE);
            assertTrue(ZaloMicroGSupport.tryLaunchConsentActivity(host, first));
            ZaloMicroGSupport.normalizeSyncActivityResult(DRIVE, Activity.RESULT_CANCELED, null);
            assertTrue(ZaloMicroGSupport.tryLaunchConsentActivity(host, second));
            assertTrue(ZaloMicroGSupport.tryLaunchConsentActivity(host, second));
            shadowOf(Looper.getMainLooper()).idle();
            Intent launched = shadowOf(host).getNextStartedActivity();
            assertNotNull(launched);
            assertEquals("test.second", launched.getAction());
            assertNull(shadowOf(host).getNextStartedActivity());
        } finally {
            controller.pause().stop().destroy();
        }
    }

    @Test public void restartingSetupRemovesOnlyDriveRecoveryNotifications() {
        android.app.Application application = org.robolectric.RuntimeEnvironment.getApplication();
        android.app.NotificationManager manager = application.getSystemService(android.app.NotificationManager.class);
        String channel = "drive-test";
        manager.createNotificationChannel(new android.app.NotificationChannel(channel, channel,
                android.app.NotificationManager.IMPORTANCE_DEFAULT));
        android.app.Notification sample = new android.app.Notification.Builder(application, channel)
                .setSmallIcon(android.R.drawable.ic_dialog_info).build();
        int consent = 0x4e5a_4401;
        manager.notify(consent, sample);
        manager.notify(consent + 1, sample);
        manager.notify(99, sample);
        try {
            DriveTokenRecovery.resetConsentNotifyThrottle(application);
            assertNull(shadowOf(manager).getNotification(consent));
            assertNull(shadowOf(manager).getNotification(consent + 1));
            assertNotNull(shadowOf(manager).getNotification(99));
        } finally {
            manager.cancelAll();
            manager.deleteNotificationChannel(channel);
        }
    }

    @Test public void staleWorkerCannotReplaceOrClearNewSelection() {
        long stale = ZaloMicroGSupport.refreshGeneration();
        Screen screen = new Screen();
        ZaloMicroGSupport.scheduleAccountRefresh(screen, SECOND);
        ZaloMicroGSupport.rememberPendingAuthAccount(FIRST, stale);
        assertFalse(ZaloMicroGSupport.finishRefresh(stale));
        assertEquals(SECOND, ZaloMicroGSupport.normalizeSyncActivityResult(DRIVE, Activity.RESULT_OK, null)
                .getStringExtra(KEY));
        assertTrue(ZaloMicroGSupport.finishRefresh(ZaloMicroGSupport.refreshGeneration()));
    }

    @Test public void malformedExplicitAccountCannotSelectRememberedAccount() {
        ZaloMicroGSupport.rememberPendingAuthAccount(FIRST);
        Intent malformed = new Intent().putExtra(KEY, 42);
        Intent normalized = ZaloMicroGSupport.normalizeSyncActivityResult(DRIVE, Activity.RESULT_OK, malformed);
        assertFalse(normalized.hasExtra(KEY));
        assertEquals(42, malformed.getIntExtra(KEY, 0));
        assertNull(ZaloMicroGSupport.normalizeSyncActivityResult(DRIVE, Activity.RESULT_OK, null)
                .getStringExtra(KEY));
    }

    @Test public void consentRequiresAnIdentifiableProviderAndDropsUriGrants() {
        android.content.Context context = org.robolectric.RuntimeEnvironment.getApplication();
        assertNull(ZaloMicroGSupport.sanitizeConsentIntent(context, new Intent("test.no.provider")));
        assertNull(ZaloMicroGSupport.sanitizeConsentIntent(context, new Intent().setPackage(context.getPackageName())));
        Intent trusted = new Intent().setPackage(ZaloMicroGSupport.PACKAGE)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        Intent clean = ZaloMicroGSupport.sanitizeConsentIntent(context, trusted);
        assertNotNull(clean);
        assertEquals(ZaloMicroGSupport.PACKAGE, clean.getPackage());
        assertEquals(0, clean.getFlags());
        assertTrue(trusted.getFlags() != 0);
    }
}
