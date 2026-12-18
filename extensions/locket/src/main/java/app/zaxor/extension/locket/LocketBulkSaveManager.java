/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketBulkSaveManager.java
// Java / Android API 26+ / Bounded batch Moment downloader with MediaStore API 29+ & DCIM fallback and dedup ledger

package app.zaxor.extension.locket;

import android.Manifest;
import android.app.Activity;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;

import app.zaxor.aurora.AuroraReflectCache;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Coordinates JS-to-Native Moment index streaming ({@code locket:moments:<json>}) and executes
 * bounded 2-thread full-quality photo/video downloads into {@code DCIM/Locket} with original
 * capture timestamps, clean cancellation reverse path, and persistent UID deduplication in
 * {@code files/locket_patches_saved_moments.txt}.
 */
@SuppressWarnings("unused")
public final class LocketBulkSaveManager {

    // --- World / runtime constants ---
    static final String LEDGER_FILE_NAME = "locket_patches_saved_moments.txt";
    private static final String DCIM_SUBFOLDER = "Locket";
    private static final String MEDIASTORE_COL_RELATIVE_PATH = "relative_path";
    private static final String MEDIASTORE_COL_IS_PENDING = "is_pending";
    private static final String MEDIASTORE_COL_DATE_TAKEN = "datetaken";
    private static final long INDEX_TIMEOUT_MS = 2500L;
    private static final int CONNECT_TIMEOUT_MS = 15_000;
    private static final int READ_TIMEOUT_MS = 30_000;
    private static final int MAX_REDIRECTS = 5;
    private static final int WORKER_THREADS = 8;
    private static final int IO_BUFFER_BYTES = 16 * 1024;
    private static final long MAX_MEDIA_BYTES = 150L * 1024L * 1024L;
    private static final int MAX_INDEXED_MOMENTS = 250_000;
    private static final long PROGRESS_THROTTLE_MS = 100L;
    private static final int PERMISSION_REQUEST_WRITE_STORAGE = 0x4C53;
    private static final double EPOCH_MS_THRESHOLD = 100_000_000_000.0d;
    private static final String USER_AGENT = "Locket/1.247.3 Android";

    private static final DateTimeFormatter FILE_TS_FMT =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss", Locale.US)
                    .withZone(ZoneId.systemDefault());

    public enum Scope {
        ALL,
        MINE_ONLY,
        FRIENDS_ONLY,
        SPECIFIC_FRIEND
    }

    public interface IndexListener {
        void onIndexReady(int totalMoments, int myCount, int friendsCount, List<String> authorUids);
    }

    public interface ProgressListener {
        void onProgress(int processed, int total, int downloaded, int skipped, int failed);

        void onFinished(int downloaded, int skipped, int failed, boolean cancelled);
    }

    /** Normalized immutable Moment descriptor parsed from Hermes HistoryProvider state. */
    public static final class MomentItem {
        public final String uid;
        public final String authorUid;
        public final String videoUrl;
        public final String thumbnailUrl;
        public final long timestampMs;
        public final String caption;

        public MomentItem(
                String uid,
                String authorUid,
                String videoUrl,
                String thumbnailUrl,
                long timestampMs,
                String caption
        ) {
            this.uid = uid != null ? uid : "";
            this.authorUid = authorUid != null ? authorUid : "";
            this.videoUrl = videoUrl != null ? videoUrl : "";
            this.thumbnailUrl = thumbnailUrl != null ? thumbnailUrl : "";
            this.timestampMs = Math.max(0L, timestampMs);
            this.caption = caption != null ? caption : "";
        }

        public boolean isVideo() {
            return !videoUrl.isEmpty();
        }

        public String downloadUrl() {
            return isVideo() ? videoUrl : thumbnailUrl;
        }
    }

    private static final Object INDEX_LOCK = new Object();
    private static final Object LEDGER_LOCK = new Object();
    private static final Object JOB_LOCK = new Object();

    // Index state
    private static final Map<String, MomentItem> STAGING_MOMENTS = new LinkedHashMap<>();
    private static final Map<String, MomentItem> SNAPSHOT_MOMENTS = new LinkedHashMap<>();
    private static String currentAuthUid = "";
    private static int indexRequestGen;
    private static boolean indexDelivered = true;
    private static IndexListener pendingIndexListener;

    // Persistent dedup ledger state
    private static File ledgerFilesDir;
    private static boolean ledgerLoaded;
    private static final Set<String> SAVED_UIDS = new LinkedHashSet<>();

    // Active download job state + reverse tracking
    private static volatile boolean jobRunning;
    private static volatile boolean jobCancelled;
    private static ExecutorService activePool;
    private static Thread coordinatorThread;
    private static final List<Future<?>> ACTIVE_FUTURES = new ArrayList<>();
    private static final List<HttpURLConnection> ACTIVE_CONNECTIONS = new ArrayList<>();
    private static volatile ProgressListener activeProgressListener;

    private LocketBulkSaveManager() {
    }

    /**
     * Resets the JS chunk staging buffer, emits {@code moments} over {@link LocketJsChannel},
     * and invokes {@code listener} once all chunks arrive or after a 2500 ms UI timeout.
     */
    public static void requestMomentIndexFromJs(final IndexListener listener) {
        final int gen;
        synchronized (INDEX_LOCK) {
            indexRequestGen++;
            gen = indexRequestGen;
            STAGING_MOMENTS.clear();
            pendingIndexListener = listener;
            indexDelivered = false;
        }

        boolean emitted = LocketJsChannel.emit("moments", "", 0.0d);
        if (!emitted) {
            Context appCtx = LocketPatchesSettings.getAppContext();
            if (appCtx != null) {
                loadMomentsFromNativeDatabasesAsync(gen, appCtx, listener);
                return;
            }
            if (resolveMainHandler() == null && listener != null) {
                IndexSummary fallback;
                synchronized (INDEX_LOCK) {
                    indexDelivered = true;
                    pendingIndexListener = null;
                    fallback = buildIndexSummaryLocked();
                }
                listener.onIndexReady(
                        fallback.totalMoments,
                        fallback.myCount,
                        fallback.friendsCount,
                        fallback.authorUids
                );
            }
            return;
        }

        Handler mainHandler = resolveMainHandler();
        if (mainHandler != null) {
            mainHandler.postDelayed(() -> {
                IndexSummary summary = null;
                IndexListener target = null;
                synchronized (INDEX_LOCK) {
                    if (gen == indexRequestGen && !indexDelivered) {
                        indexDelivered = true;
                        target = pendingIndexListener;
                        pendingIndexListener = null;
                        if (!STAGING_MOMENTS.isEmpty()) {
                            SNAPSHOT_MOMENTS.clear();
                            SNAPSHOT_MOMENTS.putAll(STAGING_MOMENTS);
                        }
                        summary = buildIndexSummaryLocked();
                    }
                }
                if (target != null && summary != null) {
                    target.onIndexReady(
                            summary.totalMoments,
                            summary.myCount,
                            summary.friendsCount,
                            summary.authorUids
                    );
                }
            }, INDEX_TIMEOUT_MS);
        }
    }

    private static void loadMomentsFromNativeDatabasesAsync(
            final int gen,
            final Context appCtx,
            final IndexListener listener
    ) {
        Thread t = new Thread(() -> {
            String idToken = resolveFirebaseIdToken(appCtx);
            String authUid = extractUidFromJwt(idToken);
            if (authUid.isEmpty()) {
                authUid = resolveNativeAuthUid(appCtx);
            }
            Map<String, MomentItem> loaded = readMomentsFromNativeDatabases(appCtx);
            int myAdded = fetchMyMomentsViaRunQuery(authUid, idToken, loaded);
            if (myAdded == 0) {
                fetchMomentsFromFirestoreHistory(authUid, idToken, loaded, 400);
            } else {
                fetchMomentsFromFirestoreHistory(authUid, idToken, loaded, 3);
            }
            if (loaded.isEmpty()) {
                fetchMomentsFromApiV2(appCtx, loaded);
            }
            IndexSummary summary = null;
            IndexListener target = null;
            synchronized (INDEX_LOCK) {
                if (gen == indexRequestGen && !indexDelivered) {
                    indexDelivered = true;
                    target = pendingIndexListener != null ? pendingIndexListener : listener;
                    pendingIndexListener = null;
                    if (!authUid.isEmpty()) {
                        currentAuthUid = authUid;
                    }
                    if (!loaded.isEmpty()) {
                        SNAPSHOT_MOMENTS.clear();
                        SNAPSHOT_MOMENTS.putAll(loaded);
                    }
                    summary = buildIndexSummaryLocked();
                }
            }
            if (target != null && summary != null) {
                final IndexListener finalTarget = target;
                final IndexSummary finalSummary = summary;
                postToMainOrRun(() -> finalTarget.onIndexReady(
                        finalSummary.totalMoments,
                        finalSummary.myCount,
                        finalSummary.friendsCount,
                        finalSummary.authorUids
                ));
            }
        }, "zaxor-native-moments-index");
        t.setDaemon(true);
        t.start();
    }

    private static java.lang.reflect.Method resolveGetAccessTokenMethod(Class<?> authCls, Class<?> taskCls) {
        if (authCls == null || taskCls == null) {
            return null;
        }
        for (java.lang.reflect.Method m : authCls.getMethods()) {
            if (java.lang.reflect.Modifier.isStatic(m.getModifiers())) {
                continue;
            }
            Class<?>[] params = m.getParameterTypes();
            if (params.length == 2
                    && params[1] == boolean.class
                    && !params[0].isPrimitive()
                    && params[0] != Object.class
                    && taskCls.isAssignableFrom(m.getReturnType())) {
                return m;
            }
        }
        return null;
    }

    private static Object resolveUserFromAuthInstance(Object authInstance, Class<?> authCls, Class<?> taskCls) {
        if (authInstance == null) {
            return null;
        }
        Object direct = AuroraReflectCache.invoke(authInstance, "getCurrentUser");
        if (direct != null) {
            return direct;
        }
        java.lang.reflect.Method tokenM = resolveGetAccessTokenMethod(authCls, taskCls);
        Class<?> userBase = tokenM != null ? tokenM.getParameterTypes()[0] : null;
        if (userBase == null) {
            return null;
        }
        for (java.lang.reflect.Field f : authCls.getFields()) {
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                continue;
            }
            if (!userBase.isAssignableFrom(f.getType())) {
                continue;
            }
            try {
                Object val = f.get(authInstance);
                if (val != null) {
                    return val;
                }
            } catch (Throwable ignored) {
            }
        }
        return null;
    }

    private static Object awaitFirebaseCurrentUser(Context appCtx) {
        ClassLoader cl = appCtx != null ? appCtx.getClassLoader() : LocketBulkSaveManager.class.getClassLoader();
        Class<?> authCls = AuroraReflectCache.findClass(cl, "com.google.firebase.auth.FirebaseAuth");
        if (authCls == null) {
            return null;
        }
        Class<?> taskCls = AuroraReflectCache.findClass(cl, "com.google.android.gms.tasks.Task");
        for (int attempt = 0; attempt < 16; attempt++) {
            Object instance = AuroraReflectCache.invokeStatic(authCls, "getInstance", new Class<?>[0], new Object[0]);
            Object user = resolveUserFromAuthInstance(instance, authCls, taskCls);
            if (user != null) {
                return user;
            }
            try {
                Thread.sleep(250L);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                return null;
            }
        }
        return null;
    }

    private static String extractJwtTokenFromResult(Object tokenRes) {
        if (tokenRes == null) {
            return "";
        }
        Object direct = AuroraReflectCache.invoke(tokenRes, "getToken");
        if (direct instanceof String && !((String) direct).trim().isEmpty()) {
            return ((String) direct).trim();
        }
        Class<?> resCls = tokenRes.getClass();
        for (java.lang.reflect.Method m : resCls.getMethods()) {
            if (java.lang.reflect.Modifier.isStatic(m.getModifiers())
                    || m.getParameterTypes().length != 0
                    || m.getReturnType() != String.class) {
                continue;
            }
            try {
                Object val = m.invoke(tokenRes);
                if (val instanceof String && ((String) val).startsWith("eyJ")) {
                    return ((String) val).trim();
                }
            } catch (Throwable ignored) {
            }
        }
        for (java.lang.reflect.Field f : resCls.getFields()) {
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers()) || f.getType() != String.class) {
                continue;
            }
            try {
                Object val = f.get(tokenRes);
                if (val instanceof String && ((String) val).startsWith("eyJ")) {
                    return ((String) val).trim();
                }
            } catch (Throwable ignored) {
            }
        }
        return "";
    }

    private static String extractUidFromJwt(String jwt) {
        if (jwt == null || jwt.isEmpty()) {
            return "";
        }
        try {
            String[] parts = jwt.split("\\.");
            if (parts.length < 2) {
                return "";
            }
            byte[] decoded = android.util.Base64.decode(parts[1], android.util.Base64.URL_SAFE | android.util.Base64.NO_WRAP);
            org.json.JSONObject payload = new org.json.JSONObject(new String(decoded, java.nio.charset.StandardCharsets.UTF_8));
            String uid = payload.optString("user_id", "");
            if (uid.isEmpty()) {
                uid = payload.optString("sub", "");
            }
            return uid.trim();
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static String resolveNativeAuthUid(Context appCtx) {
        try {
            Object user = awaitFirebaseCurrentUser(appCtx);
            Object uid = user != null ? AuroraReflectCache.invoke(user, "getUid") : null;
            if (uid instanceof String && !((String) uid).trim().isEmpty()) {
                return ((String) uid).trim();
            }
            if (user != null) {
                String token = resolveFirebaseIdToken(appCtx);
                String jwtUid = extractUidFromJwt(token);
                if (!jwtUid.isEmpty()) {
                    return jwtUid;
                }
            }
        } catch (Throwable ignored) {
        }
        return "";
    }

    private static String resolveFirebaseIdToken(Context appCtx) {
        try {
            ClassLoader cl = appCtx != null ? appCtx.getClassLoader() : LocketBulkSaveManager.class.getClassLoader();
            Class<?> authCls = AuroraReflectCache.findClass(cl, "com.google.firebase.auth.FirebaseAuth");
            Class<?> taskCls = AuroraReflectCache.findClass(cl, "com.google.android.gms.tasks.Task");
            Object user = awaitFirebaseCurrentUser(appCtx);
            if (user == null) {
                LocketPatchesLogger.warn("BulkSave", "resolveFirebaseIdToken: FirebaseAuth current user is null after wait");
                return "";
            }
            Class<?> userCls = AuroraReflectCache.findClass(cl, "com.google.firebase.auth.FirebaseUser");
            java.lang.reflect.Method getIdTokenM = userCls != null
                    ? AuroraReflectCache.findPublicMethod(userCls, "getIdToken", boolean.class)
                    : AuroraReflectCache.findPublicMethod(user.getClass(), "getIdToken", boolean.class);
            Object task = getIdTokenM != null ? getIdTokenM.invoke(user, Boolean.FALSE) : null;
            if (task == null && authCls != null && taskCls != null) {
                Object authInstance = AuroraReflectCache.invokeStatic(authCls, "getInstance", new Class<?>[0], new Object[0]);
                java.lang.reflect.Method accessTokenM = resolveGetAccessTokenMethod(authCls, taskCls);
                if (authInstance != null && accessTokenM != null) {
                    task = accessTokenM.invoke(authInstance, user, Boolean.FALSE);
                }
            }
            if (task == null) {
                LocketPatchesLogger.warn("BulkSave", "resolveFirebaseIdToken: getIdToken(false) returned null (m="
                        + (getIdTokenM != null) + ")");
                return "";
            }
            Class<?> tasksCls = AuroraReflectCache.findClass(cl, "com.google.android.gms.tasks.Tasks");
            java.lang.reflect.Method awaitM = (tasksCls != null && taskCls != null)
                    ? AuroraReflectCache.findPublicMethod(tasksCls, "await", taskCls, long.class, java.util.concurrent.TimeUnit.class)
                    : null;
            Object tokenRes = awaitM != null
                    ? awaitM.invoke(null, task, Long.valueOf(8L), java.util.concurrent.TimeUnit.SECONDS)
                    : null;
            String token = extractJwtTokenFromResult(tokenRes);
            if (!token.isEmpty()) {
                return token;
            }
            LocketPatchesLogger.warn("BulkSave", "Firebase ID token empty (tokenRes=" + (tokenRes != null) + ")");
        } catch (Throwable t) {
            LocketPatchesLogger.warn("BulkSave", "resolveFirebaseIdToken failed: " + t.getMessage());
        }
        return "";
    }

    private static String extractFirestoreStringField(JSONObject fields, String... keys) {
        if (fields == null || keys == null) {
            return "";
        }
        for (String key : keys) {
            JSONObject valObj = fields.optJSONObject(key);
            if (valObj == null) {
                continue;
            }
            String s = valObj.optString("stringValue", "").trim();
            if (!s.isEmpty()) {
                return s;
            }
        }
        return "";
    }

    private static long extractFirestoreDateMs(JSONObject fields) {
        if (fields == null) {
            return 0L;
        }
        String[] keys = new String[] { "date", "created_at", "createdAt" };
        for (String key : keys) {
            JSONObject valObj = fields.optJSONObject(key);
            if (valObj == null) {
                continue;
            }
            if (valObj.has("timestampValue")) {
                long ms = parseMomentDateMs(valObj.optString("timestampValue", ""));
                if (ms > 0L) {
                    return ms;
                }
            }
            if (valObj.has("integerValue")) {
                long ms = parseMomentDateMs(valObj.optString("integerValue", ""));
                if (ms > 0L) {
                    return ms;
                }
            }
            if (valObj.has("doubleValue")) {
                long ms = parseMomentDateMs(valObj.optDouble("doubleValue", 0.0d));
                if (ms > 0L) {
                    return ms;
                }
            }
        }
        return 0L;
    }

    private static String extractAuthorFromStorageUrl(String url) {
        if (url == null || url.isEmpty()) {
            return "";
        }
        String decoded = url.replace("%2F", "/").replace("%2f", "/");
        int idx = decoded.indexOf("/users/");
        if (idx < 0) {
            return "";
        }
        int start = idx + 7;
        int end = decoded.indexOf('/', start);
        return end > start ? decoded.substring(start, end).trim() : "";
    }

    private static MomentItem parseFirestoreMomentDoc(JSONObject doc) {
        if (doc == null) {
            return null;
        }
        JSONObject fields = doc.optJSONObject("fields");
        if (fields == null) {
            return null;
        }
        String docName = doc.optString("name", "");
        String docId = "";
        int slash = docName.lastIndexOf('/');
        if (slash >= 0 && slash + 1 < docName.length()) {
            docId = docName.substring(slash + 1).trim();
        }
        String uid = firstNonEmpty(
                extractFirestoreStringField(fields, "canonical_uid", "uid", "moment_uid", "id"),
                docId
        );
        if (uid.isEmpty()) {
            return null;
        }
        String videoUrl = sanitizeHttpUrl(extractFirestoreStringField(fields, "video_url", "videoUrl"));
        String thumbUrl = sanitizeHttpUrl(extractFirestoreStringField(fields, "thumbnail_url", "thumbnailUrl", "image_url"));
        if (videoUrl.isEmpty() && thumbUrl.isEmpty()) {
            return null;
        }
        String author = extractFirestoreStringField(fields, "user", "author_uid", "owner_uid", "sender");
        if (author.isEmpty()) {
            author = extractAuthorFromStorageUrl(firstNonEmpty(thumbUrl, videoUrl));
        }
        long tsMs = extractFirestoreDateMs(fields);
        String caption = extractFirestoreStringField(fields, "caption", "text");
        return new MomentItem(uid, author, videoUrl, thumbUrl, tsMs, caption);
    }

    private static int fetchMyMomentsViaRunQuery(
            String authUid,
            String idToken,
            Map<String, MomentItem> out) {
        if (authUid == null || authUid.isEmpty() || idToken == null || idToken.isEmpty() || out == null) {
            return 0;
        }
        int totalAdded = 0;
        String lastDocName = null;
        String lastDateTs = null;
        String runQueryUrl = "https://firestore.googleapis.com/v1/projects/locket-4252a/databases/locket/documents/history/"
                + android.net.Uri.encode(authUid) + ":runQuery";
        for (int page = 0; page < 250 && out.size() < MAX_INDEXED_MOMENTS; page++) {
            HttpURLConnection conn = null;
            try {
                JSONObject structuredQuery = new JSONObject();
                structuredQuery.put("from", new JSONArray().put(new JSONObject().put("collectionId", "entries")));
                JSONObject fieldFilter = new JSONObject()
                        .put("field", new JSONObject().put("fieldPath", "user"))
                        .put("op", "EQUAL")
                        .put("value", new JSONObject().put("stringValue", authUid));
                structuredQuery.put("where", new JSONObject().put("fieldFilter", fieldFilter));
                structuredQuery.put("orderBy", new JSONArray()
                        .put(new JSONObject()
                                .put("field", new JSONObject().put("fieldPath", "date"))
                                .put("direction", "DESCENDING"))
                        .put(new JSONObject()
                                .put("field", new JSONObject().put("fieldPath", "__name__"))
                                .put("direction", "DESCENDING")));
                structuredQuery.put("limit", 1000);
                if (lastDocName != null && lastDateTs != null) {
                    structuredQuery.put("startAt", new JSONObject()
                            .put("values", new JSONArray()
                                    .put(new JSONObject().put("timestampValue", lastDateTs))
                                    .put(new JSONObject().put("referenceValue", lastDocName)))
                            .put("before", false));
                }
                byte[] payload = new JSONObject().put("structuredQuery", structuredQuery)
                        .toString().getBytes(StandardCharsets.UTF_8);

                conn = (HttpURLConnection) new URL(runQueryUrl).openConnection();
                conn.setRequestMethod("POST");
                conn.setConnectTimeout(15_000);
                conn.setReadTimeout(30_000);
                conn.setDoOutput(true);
                conn.setRequestProperty("Authorization", "Bearer " + idToken);
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(payload);
                }
                int code = conn.getResponseCode();
                if (code < 200 || code >= 300) {
                    String errBody = "";
                    try (InputStream es = conn.getErrorStream()) {
                        if (es != null) {
                            byte[] eb = new byte[Math.min(1024, Math.max(256, es.available()))];
                            int n = es.read(eb);
                            if (n > 0) errBody = new String(eb, 0, n, StandardCharsets.UTF_8);
                        }
                    } catch (Throwable ignored) {}
                    LocketPatchesLogger.warn("BulkSave", "Firestore runQuery HTTP " + code + " on page " + page + ": " + errBody);
                    break;
                }
                StringBuilder sb = new StringBuilder(65536);
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        sb.append(line);
                    }
                }
                JSONArray rows = new JSONArray(sb.toString());
                int docsInPage = 0;
                int addedThisPage = 0;
                String newestDocName = null;
                String newestDateTs = null;
                for (int i = 0; i < rows.length() && out.size() < MAX_INDEXED_MOMENTS; i++) {
                    JSONObject row = rows.optJSONObject(i);
                    JSONObject doc = row != null ? row.optJSONObject("document") : null;
                    if (doc == null) {
                        continue;
                    }
                    docsInPage++;
                    String name = doc.optString("name", "").trim();
                    if (!name.isEmpty()) {
                        newestDocName = name;
                    }
                    JSONObject docFields = doc.optJSONObject("fields");
                    JSONObject dateField = docFields != null ? docFields.optJSONObject("date") : null;
                    String tsVal = dateField != null ? dateField.optString("timestampValue", "").trim() : "";
                    if (!tsVal.isEmpty()) {
                        newestDateTs = tsVal;
                    }
                    MomentItem item = parseFirestoreMomentDoc(doc);
                    if (item != null && !out.containsKey(item.uid)) {
                        out.put(item.uid, item);
                        addedThisPage++;
                        totalAdded++;
                    }
                }
                LocketPatchesLogger.info("BulkSave", "Firestore runQuery(mine) page " + page
                        + ": docs=" + docsInPage + ", added=" + addedThisPage + ", totalMine=" + totalAdded);
                if (docsInPage < 1000 || newestDocName == null || newestDocName.equals(lastDocName)) {
                    break;
                }
                lastDocName = newestDocName;
                lastDateTs = newestDateTs;
            } catch (Throwable t) {
                LocketPatchesLogger.warn("BulkSave", "Firestore runQuery error on page " + page + ": " + t.getMessage());
                break;
            } finally {
                if (conn != null) {
                    try {
                        conn.disconnect();
                    } catch (Throwable ignored) {
                    }
                }
            }
        }
        return totalAdded;
    }

    private static void fetchMomentsFromFirestoreHistory(
            String authUid,
            String idToken,
            Map<String, MomentItem> out,
            int maxPages) {
        if (authUid == null || authUid.isEmpty() || idToken == null || idToken.isEmpty() || out == null) {
            return;
        }
        String pageToken = null;
        Set<String> seenTokens = new LinkedHashSet<>();
        String baseUrl = "https://firestore.googleapis.com/v1/projects/locket-4252a/databases/locket/documents/history/"
                + android.net.Uri.encode(authUid) + "/entries?pageSize=300";
        for (int page = 0; page < maxPages && out.size() < MAX_INDEXED_MOMENTS; page++) {
            HttpURLConnection conn = null;
            try {
                String url = pageToken == null
                        ? baseUrl
                        : baseUrl + "&pageToken=" + android.net.Uri.encode(pageToken);
                conn = (HttpURLConnection) new URL(url).openConnection();
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(15_000);
                conn.setReadTimeout(30_000);
                conn.setRequestProperty("Authorization", "Bearer " + idToken);
                conn.setRequestProperty("Accept", "application/json");
                int code = conn.getResponseCode();
                if (code < 200 || code >= 300) {
                    String errBody = "";
                    try (InputStream es = conn.getErrorStream()) {
                        if (es != null) {
                            byte[] eb = new byte[Math.min(1024, Math.max(256, es.available()))];
                            int n = es.read(eb);
                            if (n > 0) errBody = new String(eb, 0, n, StandardCharsets.UTF_8);
                        }
                    } catch (Throwable ignored) {}
                    LocketPatchesLogger.warn("BulkSave", "Firestore history HTTP " + code + " on page " + page + ": " + errBody);
                    break;
                }
                StringBuilder sb = new StringBuilder(65536);
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        sb.append(line);
                    }
                }
                JSONObject resp = new JSONObject(sb.toString());
                JSONArray docs = resp.optJSONArray("documents");
                if (docs == null || docs.length() == 0) {
                    break;
                }
                int addedThisPage = 0;
                for (int i = 0; i < docs.length() && out.size() < MAX_INDEXED_MOMENTS; i++) {
                    MomentItem item = parseFirestoreMomentDoc(docs.optJSONObject(i));
                    if (item != null && !out.containsKey(item.uid)) {
                        out.put(item.uid, item);
                        addedThisPage++;
                    }
                }
                String nextToken = resp.optString("nextPageToken", "").trim();
                if (page == 0 || page % 5 == 0 || nextToken.isEmpty()) {
                    LocketPatchesLogger.info("BulkSave", "Firestore history page " + page
                            + ": docs=" + docs.length() + ", added=" + addedThisPage + ", total=" + out.size());
                }
                if (nextToken.isEmpty() || !seenTokens.add(nextToken)) {
                    break;
                }
                pageToken = nextToken;
            } catch (Throwable t) {
                LocketPatchesLogger.warn("BulkSave", "Firestore history error on page " + page + ": " + t.getMessage());
                break;
            } finally {
                if (conn != null) {
                    try {
                        conn.disconnect();
                    } catch (Throwable ignored) {
                    }
                }
            }
        }
    }

    private static void fetchMomentsFromApiV2(Context appCtx, Map<String, MomentItem> out) {
        String idToken = resolveFirebaseIdToken(appCtx);
        if (idToken.isEmpty() || out == null) {
            return;
        }
        String syncToken = null;
        Set<String> seenTokens = new LinkedHashSet<>();
        for (int page = 0; page < 200 && out.size() < MAX_INDEXED_MOMENTS; page++) {
            HttpURLConnection conn = null;
            try {
                JSONObject inner = new JSONObject();
                if (syncToken == null) {
                    inner.put("last_fetch", 1L);
                } else {
                    inner.put("sync_token", syncToken);
                }
                inner.put("include_group_moments", true);
                inner.put("should_count_missed_moments", false);
                inner.put("fetch_streak", false);
                JSONObject body = new JSONObject();
                body.put("data", inner);
                byte[] payload = body.toString().getBytes(StandardCharsets.UTF_8);

                conn = (HttpURLConnection) new URL("https://api.locketcamera.com/getLatestMomentV2").openConnection();
                conn.setRequestMethod("POST");
                conn.setConnectTimeout(15_000);
                conn.setReadTimeout(60_000);
                conn.setDoOutput(true);
                conn.setRequestProperty("Authorization", "Bearer " + idToken);
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(payload);
                }
                int code = conn.getResponseCode();
                if (code < 200 || code >= 300) {
                    String errBody = "";
                    try (InputStream es = conn.getErrorStream()) {
                        if (es != null) {
                            byte[] eb = new byte[Math.min(1024, Math.max(256, es.available()))];
                            int n = es.read(eb);
                            if (n > 0) errBody = new String(eb, 0, n, StandardCharsets.UTF_8);
                        }
                    } catch (Throwable ignored) {}
                    LocketPatchesLogger.warn("BulkSave", "getLatestMomentV2 HTTP " + code + " on page " + page + ": " + errBody);
                    break;
                }
                StringBuilder sb = new StringBuilder();
                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        sb.append(line);
                    }
                }
                JSONObject resp = new JSONObject(sb.toString());
                JSONObject result = resp.optJSONObject("result");
                if (result == null) {
                    result = resp;
                }
                JSONArray arr = result.optJSONArray("data");
                if (arr == null || arr.length() == 0) {
                    break;
                }
                int addedThisPage = 0;
                for (int i = 0; i < arr.length() && out.size() < MAX_INDEXED_MOMENTS; i++) {
                    JSONObject obj = arr.optJSONObject(i);
                    MomentItem item = parseMomentItem(obj);
                    if (item != null && !out.containsKey(item.uid)) {
                        out.put(item.uid, item);
                        addedThisPage++;
                    }
                }
                String nextToken = result.optString("sync_token", "").trim();
                LocketPatchesLogger.info("BulkSave", "getLatestMomentV2 page " + page
                        + ": added=" + addedThisPage + ", total=" + out.size());
                if (nextToken.isEmpty() || "null".equalsIgnoreCase(nextToken)
                        || addedThisPage == 0 || !seenTokens.add(nextToken)) {
                    break;
                }
                syncToken = nextToken;
            } catch (Throwable t) {
                LocketPatchesLogger.warn("BulkSave", "getLatestMomentV2 error on page " + page + ": " + t.getMessage());
                break;
            } finally {
                if (conn != null) {
                    try {
                        conn.disconnect();
                    } catch (Throwable ignored) {
                    }
                }
            }
        }
    }

    private static Map<String, MomentItem> readMomentsFromNativeDatabases(Context appCtx) {
        Map<String, MomentItem> out = new LinkedHashMap<>();
        if (appCtx == null) {
            return out;
        }
        String[] dbNames = appCtx.databaseList();
        if (dbNames == null) {
            return out;
        }
        for (String name : dbNames) {
            if (name == null || name.endsWith("-wal") || name.endsWith("-shm") || name.endsWith("-journal")) {
                continue;
            }
            String lower = name.toLowerCase(Locale.US);
            if (lower.startsWith("androidx.") || lower.startsWith("google_") || lower.startsWith("firebase")
                    || lower.contains("workdb") || lower.contains("exoplayer")) {
                continue;
            }
            File dbFile = appCtx.getDatabasePath(name);
            if (dbFile == null || !dbFile.isFile()) {
                continue;
            }
            SQLiteDatabase db = null;
            try {
                db = SQLiteDatabase.openDatabase(
                        dbFile.getAbsolutePath(),
                        null,
                        SQLiteDatabase.OPEN_READONLY | SQLiteDatabase.NO_LOCALIZED_COLLATORS
                );
                extractMomentsFromSqlite(db, out);
            } catch (Throwable t) {
                LocketPatchesLogger.warn("BulkSave", "Native DB scan skipped (" + name + "): " + t.getMessage());
            } finally {
                if (db != null) {
                    try {
                        db.close();
                    } catch (Throwable ignored) {
                    }
                }
            }
        }
        return out;
    }

    static void extractMomentsFromSqlite(SQLiteDatabase db, Map<String, MomentItem> out) {
        if (db == null || out == null) {
            return;
        }
        List<String> tables = new ArrayList<>();
        Cursor tc = null;
        try {
            tc = db.rawQuery("SELECT name FROM sqlite_master WHERE type='table'", null);
            while (tc.moveToNext()) {
                String tbl = tc.getString(0);
                if (tbl != null && !"android_metadata".equals(tbl) && !"room_master_table".equals(tbl)
                        && !"sqlite_sequence".equals(tbl)) {
                    tables.add(tbl);
                }
            }
        } finally {
            if (tc != null) tc.close();
        }
        for (String table : tables) {
            Set<String> cols = new LinkedHashSet<>();
            Cursor cc = null;
            try {
                cc = db.rawQuery("PRAGMA table_info(`" + table.replace("`", "") + "`)", null);
                while (cc.moveToNext()) {
                    String col = cc.getString(1);
                    if (col != null) {
                        cols.add(col.toLowerCase(Locale.US));
                    }
                }
            } finally {
                if (cc != null) cc.close();
            }
            String thumbCol = pickFirstColumn(cols, "thumbnail_url", "image_url", "photo_url", "media_url");
            String videoCol = pickFirstColumn(cols, "video_url");
            String idCol = pickFirstColumn(cols, "canonical_uid", "uid", "moment_uid", "moment_id", "id");
            String dateCol = pickFirstColumn(cols, "date", "creation_date", "created_at", "timestamp");
            if ((thumbCol == null && videoCol == null) || (idCol == null && dateCol == null)) {
                continue;
            }
            String authorCol = pickFirstColumn(cols, "user_uid", "author_uid", "sender_uid", "user", "author", "sender");
            String captionCol = pickFirstColumn(cols, "caption", "text");
            String orderClause = dateCol != null ? " ORDER BY `" + dateCol + "` DESC" : "";
            String sql = "SELECT * FROM `" + table.replace("`", "") + "`" + orderClause + " LIMIT " + MAX_INDEXED_MOMENTS;
            Cursor rc = null;
            try {
                rc = db.rawQuery(sql, null);
                int idIdx = idCol != null ? rc.getColumnIndex(idCol) : -1;
                int authorIdx = authorCol != null ? rc.getColumnIndex(authorCol) : -1;
                int thumbIdx = thumbCol != null ? rc.getColumnIndex(thumbCol) : -1;
                int videoIdx = videoCol != null ? rc.getColumnIndex(videoCol) : -1;
                int dateIdx = dateCol != null ? rc.getColumnIndex(dateCol) : -1;
                int capIdx = captionCol != null ? rc.getColumnIndex(captionCol) : -1;
                while (rc.moveToNext() && out.size() < MAX_INDEXED_MOMENTS) {
                    String uid = idIdx >= 0 ? safeCursorString(rc, idIdx) : "";
                    String thumb = thumbIdx >= 0 ? safeCursorString(rc, thumbIdx) : "";
                    String video = videoIdx >= 0 ? safeCursorString(rc, videoIdx) : "";
                    if (thumb.isEmpty() && video.isEmpty()) {
                        continue;
                    }
                    if (uid.isEmpty()) {
                        uid = !video.isEmpty() ? video : thumb;
                    }
                    String author = authorIdx >= 0 ? safeCursorString(rc, authorIdx) : "";
                    String caption = capIdx >= 0 ? safeCursorString(rc, capIdx) : "";
                    long tsMs = dateIdx >= 0 ? parseMomentDateMs(safeCursorDouble(rc, dateIdx)) : 0L;
                    out.put(uid, new MomentItem(uid, author, video, thumb, tsMs, caption));
                }
            } finally {
                if (rc != null) rc.close();
            }
        }
    }

    private static String pickFirstColumn(Set<String> cols, String... candidates) {
        for (String c : candidates) {
            if (cols.contains(c)) {
                return c;
            }
        }
        return null;
    }

    private static String safeCursorString(Cursor c, int idx) {
        try {
            if (idx < 0 || c.isNull(idx)) {
                return "";
            }
            String v = c.getString(idx);
            return v != null ? v.trim() : "";
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static double safeCursorDouble(Cursor c, int idx) {
        try {
            if (idx < 0 || c.isNull(idx)) {
                return 0.0d;
            }
            return c.getDouble(idx);
        } catch (Throwable ignored) {
            return 0.0d;
        }
    }

    /**
     * Consumes a chunk payload from {@code locket:moments:<json>} of shape
     * {@code { index, total, uid, items: [...] }}.
     */
    public static void onMomentsChunkFromJs(String chunkJson) {
        if (chunkJson == null || chunkJson.isEmpty()) {
            return;
        }
        JSONObject root;
        try {
            root = new JSONObject(chunkJson);
        } catch (JSONException ex) {
            LocketPatchesLogger.warn("BulkSave", "Malformed moments chunk JSON: " + ex.getMessage());
            return;
        }

        int index = root.optInt("index", 0);
        int total = root.optInt("total", 0);
        String uid = root.optString("uid", "").trim();
        JSONArray items = root.optJSONArray("items");
        int itemsLen = items != null ? items.length() : 0;

        List<MomentItem> parsedBatch = new ArrayList<>(Math.max(0, itemsLen));
        if (items != null) {
            int limit = Math.min(itemsLen, MAX_INDEXED_MOMENTS);
            for (int i = 0; i < limit; i++) {
                JSONObject raw = items.optJSONObject(i);
                MomentItem parsed = parseMomentItem(raw);
                if (parsed != null) {
                    parsedBatch.add(parsed);
                }
            }
        }

        IndexListener toDeliver = null;
        IndexSummary summary = null;
        boolean complete = false;
        synchronized (INDEX_LOCK) {
            if (!uid.isEmpty()) {
                currentAuthUid = uid;
            }
            if (index == 0 && STAGING_MOMENTS.isEmpty() && total == 0) {
                SNAPSHOT_MOMENTS.clear();
            }
            for (MomentItem item : parsedBatch) {
                if (STAGING_MOMENTS.size() < MAX_INDEXED_MOMENTS) {
                    STAGING_MOMENTS.put(item.uid, item);
                }
                if (SNAPSHOT_MOMENTS.size() < MAX_INDEXED_MOMENTS) {
                    SNAPSHOT_MOMENTS.put(item.uid, item);
                }
            }
            complete = total <= 0 || (index >= 0 && (index + itemsLen) >= total);
            if (complete) {
                if (total > 0 && !STAGING_MOMENTS.isEmpty()) {
                    SNAPSHOT_MOMENTS.clear();
                    SNAPSHOT_MOMENTS.putAll(STAGING_MOMENTS);
                }
                if (!indexDelivered) {
                    indexDelivered = true;
                    toDeliver = pendingIndexListener;
                    pendingIndexListener = null;
                    summary = buildIndexSummaryLocked();
                }
            }
        }

        if (!parsedBatch.isEmpty()) {
            LocketVipStore.onMomentsIndexed(parsedBatch);
        }
        if (complete && !currentAuthUid.isEmpty()) {
            LocketStreakGuard.syncFromOwnMoments(
                    LocketPatchesSettings.getAppContext(),
                    getIndexedMomentsSnapshot(),
                    currentAuthUid
            );
        }

        if (toDeliver != null && summary != null) {
            final IndexListener cb = toDeliver;
            final IndexSummary snap = summary;
            postToMainOrRun(() -> cb.onIndexReady(
                    snap.totalMoments,
                    snap.myCount,
                    snap.friendsCount,
                    snap.authorUids
            ));
        }
    }

    /** Parses a single raw Locket Moment JSON object into a normalized {@link MomentItem}. */
    static MomentItem parseMomentItem(JSONObject obj) {
        if (obj == null) {
            return null;
        }
        String uid = firstNonEmpty(
                obj.optString("canonical_uid", ""),
                obj.optString("uid", ""),
                obj.optString("id", ""),
                obj.optString("md5", "")
        );
        if (uid.isEmpty()) {
            return null;
        }
        String author = firstNonEmpty(
                obj.optString("user", ""),
                obj.optString("author_uid", ""),
                obj.optString("owner_uid", ""),
                obj.optString("sender", "")
        );
        String videoUrl = sanitizeHttpUrl(firstNonEmpty(
                obj.optString("video_url", ""),
                obj.optString("videoUrl", "")
        ));
        String thumbUrl = sanitizeHttpUrl(firstNonEmpty(
                obj.optString("thumbnail_url", ""),
                obj.optString("thumbnailUrl", ""),
                obj.optString("image_url", "")
        ));
        if (videoUrl.isEmpty() && thumbUrl.isEmpty()) {
            return null;
        }
        Object dateRaw = obj.has("date") ? obj.opt("date")
                : (obj.has("created_at") ? obj.opt("created_at") : obj.opt("createdAt"));
        long tsMs = parseMomentDateMs(dateRaw);
        String caption = extractCaptionText(obj);
        return new MomentItem(uid, author, videoUrl, thumbUrl, tsMs, caption);
    }

    /**
     * Converts Locket Moment {@code date} values (epoch seconds, epoch milliseconds,
     * {@code { _seconds, _nanoseconds }}, {@code { seconds, nanoseconds }}, or ISO string)
     * into epoch milliseconds.
     */
    static long parseMomentDateMs(Object rawDate) {
        if (rawDate == null || rawDate == JSONObject.NULL) {
            return 0L;
        }
        if (rawDate instanceof Number) {
            double num = ((Number) rawDate).doubleValue();
            if (Double.isNaN(num) || Double.isInfinite(num) || num <= 0.0d) {
                return 0L;
            }
            if (num < EPOCH_MS_THRESHOLD) {
                return Math.round(num * 1000.0d);
            }
            return (long) num;
        }
        if (rawDate instanceof JSONObject) {
            JSONObject tsObj = (JSONObject) rawDate;
            Object secObj = tsObj.has("_seconds") ? tsObj.opt("_seconds") : tsObj.opt("seconds");
            Object nanoObj = tsObj.has("_nanoseconds") ? tsObj.opt("_nanoseconds") : tsObj.opt("nanoseconds");
            if (secObj instanceof Number) {
                double sec = ((Number) secObj).doubleValue();
                if (sec <= 0.0d) {
                    return 0L;
                }
                long baseMs = sec >= EPOCH_MS_THRESHOLD ? (long) sec : Math.round(sec * 1000.0d);
                long extraMs = 0L;
                if (sec < EPOCH_MS_THRESHOLD && nanoObj instanceof Number) {
                    long nanos = ((Number) nanoObj).longValue();
                    if (nanos > 0L) {
                        extraMs = nanos / 1_000_000L;
                    }
                }
                return baseMs + extraMs;
            }
            if (secObj instanceof String) {
                return parseMomentDateMs(secObj);
            }
            return 0L;
        }
        if (rawDate instanceof String) {
            String s = ((String) rawDate).trim();
            if (s.isEmpty()) {
                return 0L;
            }
            try {
                double parsed = Double.parseDouble(s);
                return parseMomentDateMs(Double.valueOf(parsed));
            } catch (NumberFormatException ignored) {
                try {
                    return Instant.parse(s).toEpochMilli();
                } catch (RuntimeException ignoredIso) {
                    return 0L;
                }
            }
        }
        return 0L;
    }

    /** Filters and chronologically orders Moment descriptors according to {@link Scope}. */
    static List<MomentItem> filterMomentsByScope(
            Collection<MomentItem> source,
            String myUid,
            Scope scope,
            String specificFriendUid
    ) {
        if (source == null || source.isEmpty()) {
            return Collections.emptyList();
        }
        Scope effectiveScope = scope != null ? scope : Scope.ALL;
        String normMe = myUid != null ? myUid.trim() : "";
        String normTarget = specificFriendUid != null ? specificFriendUid.trim() : "";

        List<MomentItem> matched = new ArrayList<>(source.size());
        for (MomentItem item : source) {
            if (item == null || item.uid.isEmpty()) {
                continue;
            }
            switch (effectiveScope) {
                case MINE_ONLY:
                    if (!normMe.isEmpty() && normMe.equals(item.authorUid)) {
                        matched.add(item);
                    }
                    break;
                case FRIENDS_ONLY:
                    if (!item.authorUid.isEmpty() && (normMe.isEmpty() || !normMe.equals(item.authorUid))) {
                        matched.add(item);
                    }
                    break;
                case SPECIFIC_FRIEND:
                    if (!normTarget.isEmpty() && normTarget.equals(item.authorUid)) {
                        matched.add(item);
                    }
                    break;
                case ALL:
                default:
                    matched.add(item);
                    break;
            }
        }
        Collections.sort(matched, new Comparator<MomentItem>() {
            @Override
            public int compare(MomentItem a, MomentItem b) {
                int c = Long.compare(a.timestampMs, b.timestampMs);
                if (c != 0) {
                    return c;
                }
                return a.uid.compareTo(b.uid);
            }
        });
        return matched;
    }

    /** Returns a snapshot summary of currently indexed Moments without triggering a new JS emit. */
    public static void getCurrentIndexSummary(IndexListener listener) {
        if (listener == null) {
            return;
        }
        IndexSummary snap;
        synchronized (INDEX_LOCK) {
            snap = buildIndexSummaryLocked();
        }
        listener.onIndexReady(snap.totalMoments, snap.myCount, snap.friendsCount, snap.authorUids);
    }

    /** Counts how many currently indexed Moments match {@code scope}. */
    public static int countMatchingMoments(Scope scope, String specificFriendUid, boolean skipAlreadySaved, Context context) {
        if (context != null) {
            ensureLedgerLoaded(context.getFilesDir());
        }
        List<MomentItem> filtered;
        synchronized (INDEX_LOCK) {
            filtered = filterMomentsByScope(SNAPSHOT_MOMENTS.values(), currentAuthUid, scope, specificFriendUid);
        }
        if (!skipAlreadySaved) {
            return filtered.size();
        }
        int count = 0;
        synchronized (LEDGER_LOCK) {
            for (MomentItem item : filtered) {
                if (!SAVED_UIDS.contains(item.uid)) {
                    count++;
                }
            }
        }
        return count;
    }

    /** Returns per-friend Moment counts across currently loaded non-self Moments. */
    public static Map<String, Integer> getFriendMomentCounts() {
        synchronized (INDEX_LOCK) {
            Map<String, Integer> counts = new LinkedHashMap<>();
            for (MomentItem item : SNAPSHOT_MOMENTS.values()) {
                if (item.authorUid.isEmpty()) {
                    continue;
                }
                if (!currentAuthUid.isEmpty() && currentAuthUid.equals(item.authorUid)) {
                    continue;
                }
                Integer cur = counts.get(item.authorUid);
                counts.put(item.authorUid, Integer.valueOf(cur == null ? 1 : cur.intValue() + 1));
            }
            return counts;
        }
    }

    /** Starts a bounded 2-thread background download job into {@code DCIM/Locket}. */
    public static void startDownloadJob(
            final Context context,
            final Scope scope,
            final String specificFriendUid,
            final boolean skipAlreadySaved,
            final ProgressListener listener
    ) {
        if (context == null) {
            if (listener != null) {
                postToMainOrRun(() -> listener.onFinished(0, 0, 0, true));
            }
            return;
        }

        if (Build.VERSION.SDK_INT < 29) {
            int perm = context.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE);
            if (perm != PackageManager.PERMISSION_GRANTED) {
                LocketPatchesLogger.warn("BulkSave", "WRITE_EXTERNAL_STORAGE not granted on API " + Build.VERSION.SDK_INT);
                if (context instanceof Activity) {
                    try {
                        ((Activity) context).requestPermissions(
                                new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                                PERMISSION_REQUEST_WRITE_STORAGE
                        );
                    } catch (RuntimeException ignored) {
                        // Best-effort permission prompt.
                    }
                }
                if (listener != null) {
                    postToMainOrRun(() -> listener.onFinished(0, 0, 0, true));
                }
                return;
            }
        }

        final Context appCtx = context.getApplicationContext() != null
                ? context.getApplicationContext()
                : context;
        ensureLedgerLoaded(appCtx.getFilesDir());

        final List<MomentItem> targets;
        synchronized (INDEX_LOCK) {
            targets = filterMomentsByScope(SNAPSHOT_MOMENTS.values(), currentAuthUid, scope, specificFriendUid);
        }

        synchronized (JOB_LOCK) {
            if (jobRunning) {
                LocketPatchesLogger.warn("BulkSave", "Download job already running; ignoring duplicate start");
                return;
            }
            if (targets.isEmpty()) {
                if (listener != null) {
                    postToMainOrRun(() -> listener.onFinished(0, 0, 0, false));
                }
                return;
            }
            jobRunning = true;
            jobCancelled = false;
            activeProgressListener = listener;
            ACTIVE_FUTURES.clear();
            ACTIVE_CONNECTIONS.clear();
            final AtomicInteger threadSeq = new AtomicInteger(1);
            activePool = Executors.newFixedThreadPool(WORKER_THREADS, r -> {
                Thread t = new Thread(r, "LocketBulkSave-" + threadSeq.getAndIncrement());
                t.setDaemon(true);
                return t;
            });
        }

        final ExecutorService poolRef = activePool;
        Thread coord = new Thread(() -> runJobCoordinator(appCtx, poolRef, targets, skipAlreadySaved),
                "LocketBulkSave-Coord");
        coord.setDaemon(true);
        synchronized (JOB_LOCK) {
            coordinatorThread = coord;
        }
        coord.start();
    }

    /** Attaches or detaches a UI {@link ProgressListener} to an in-flight download job. */
    static void setActiveProgressListener(ProgressListener listener) {
        activeProgressListener = listener;
    }

    /** Cancels any active batch download, disconnecting open HTTP streams and deleting partial files. */
    public static void cancelCurrentJob() {
        List<HttpURLConnection> connsToClose;
        List<Future<?>> futuresToCancel;
        ExecutorService pool;
        Thread coord;
        synchronized (JOB_LOCK) {
            jobCancelled = true;
            connsToClose = new ArrayList<>(ACTIVE_CONNECTIONS);
            ACTIVE_CONNECTIONS.clear();
            futuresToCancel = new ArrayList<>(ACTIVE_FUTURES);
            ACTIVE_FUTURES.clear();
            pool = activePool;
            coord = coordinatorThread;
        }
        for (Future<?> f : futuresToCancel) {
            f.cancel(true);
        }
        if (coord != null) {
            coord.interrupt();
        }
        if (pool != null) {
            pool.shutdownNow();
        }
        if (!connsToClose.isEmpty()) {
            Thread closer = new Thread(() -> {
                for (HttpURLConnection conn : connsToClose) {
                    try {
                        conn.disconnect();
                    } catch (RuntimeException ignored) {
                        // Best-effort socket abort.
                    }
                }
            }, "LocketBulkSave-Abort");
            closer.setDaemon(true);
            closer.start();
        }
    }

    public static boolean isJobRunning() {
        return jobRunning;
    }

    public static int getSavedCount(Context context) {
        if (context != null) {
            ensureLedgerLoaded(context.getFilesDir());
        }
        synchronized (LEDGER_LOCK) {
            return SAVED_UIDS.size();
        }
    }

    /** Clears the saved-moments dedup ledger on disk and in memory. */
    public static void clearSavedLedger(Context context) {
        if (context != null) {
            initLedgerDir(context.getFilesDir());
        }
        synchronized (LEDGER_LOCK) {
            SAVED_UIDS.clear();
            ledgerLoaded = true;
            if (ledgerFilesDir != null) {
                File f = new File(ledgerFilesDir, LEDGER_FILE_NAME);
                File tmp = new File(ledgerFilesDir, LEDGER_FILE_NAME + ".tmp");
                if (tmp.exists() && !tmp.delete()) {
                    LocketPatchesLogger.warn("BulkSave", "Failed deleting temporary ledger file");
                }
                if (f.exists() && !f.delete()) {
                    LocketPatchesLogger.warn("BulkSave", "Failed deleting saved moments ledger");
                }
            }
        }
    }

    /** Public snapshot of all indexed moments for offline analytics (Locket Wrapped). */
    public static List<MomentItem> getIndexedMomentsSnapshot() {
        synchronized (INDEX_LOCK) {
            return new ArrayList<>(SNAPSHOT_MOMENTS.values());
        }
    }

    /** Public accessor for the authenticated user's UID from the moment index stream. */
    public static String getCurrentAuthUid() {
        synchronized (INDEX_LOCK) {
            return currentAuthUid;
        }
    }

    // --- Package-private ledger & state hooks for deterministic JVM unit tests ---

    static void resetIndexForTesting() {
        synchronized (INDEX_LOCK) {
            STAGING_MOMENTS.clear();
            SNAPSHOT_MOMENTS.clear();
            currentAuthUid = "";
            indexDelivered = true;
            pendingIndexListener = null;
        }
    }

    static List<MomentItem> getSnapshotMomentsForTesting() {
        synchronized (INDEX_LOCK) {
            return new ArrayList<>(SNAPSHOT_MOMENTS.values());
        }
    }

    static String getAuthUidForTesting() {
        synchronized (INDEX_LOCK) {
            return currentAuthUid;
        }
    }

    static void initLedgerDir(File filesDir) {
        synchronized (LEDGER_LOCK) {
            if (filesDir != null && !filesDir.equals(ledgerFilesDir)) {
                ledgerFilesDir = filesDir;
                ledgerLoaded = false;
                SAVED_UIDS.clear();
            }
            ensureLedgerLoadedLocked();
        }
    }

    static boolean isMomentSaved(File filesDir, String momentUid) {
        if (momentUid == null || momentUid.trim().isEmpty()) {
            return false;
        }
        initLedgerDir(filesDir);
        synchronized (LEDGER_LOCK) {
            return SAVED_UIDS.contains(momentUid.trim());
        }
    }

    static void recordSavedMoment(File filesDir, String momentUid) {
        if (momentUid == null || momentUid.trim().isEmpty()) {
            return;
        }
        initLedgerDir(filesDir);
        recordSavedMomentInternal(momentUid.trim());
    }

    static Set<String> getSavedUidsSnapshot(File filesDir) {
        initLedgerDir(filesDir);
        synchronized (LEDGER_LOCK) {
            return new LinkedHashSet<>(SAVED_UIDS);
        }
    }

    // --- Internal download & persistence mechanics ---

    private static void runJobCoordinator(
            final Context appCtx,
            final ExecutorService pool,
            final List<MomentItem> targets,
            final boolean skipAlreadySaved
    ) {
        final int total = targets.size();
        final AtomicInteger processed = new AtomicInteger(0);
        final AtomicInteger downloaded = new AtomicInteger(0);
        final AtomicInteger skipped = new AtomicInteger(0);
        final AtomicInteger failed = new AtomicInteger(0);
        final java.util.concurrent.atomic.AtomicLong lastProgressEmitMs = new java.util.concurrent.atomic.AtomicLong(0L);
        final Set<String> existingDiskUidTokens = skipAlreadySaved
                ? scanExistingDcimUidTokens(appCtx)
                : Collections.emptySet();

        LocketPatchesLogger.info("BulkSave", "Starting bulk download job (" + total
                + " candidate moments, existingDiskTokens=" + existingDiskUidTokens.size() + ")");
        try {
            List<Future<?>> submitted = new ArrayList<>(total);
            for (final MomentItem item : targets) {
                if (jobCancelled) {
                    break;
                }
                Callable<Void> task = () -> {
                    if (jobCancelled || Thread.currentThread().isInterrupted()) {
                        return null;
                    }
                    if (skipAlreadySaved && (isMomentSavedInternal(item.uid)
                            || isPresentInExistingTokens(existingDiskUidTokens, item.uid))) {
                        recordSavedMomentInternal(item.uid);
                        int s = skipped.incrementAndGet();
                        int p = processed.incrementAndGet();
                        emitProgressThrottled(p, total, downloaded.get(), s, failed.get(), lastProgressEmitMs);
                        return null;
                    }
                    boolean ok = downloadSingleMoment(appCtx, item);
                    if (jobCancelled) {
                        return null;
                    }
                    if (ok) {
                        recordSavedMomentInternal(item.uid);
                        int d = downloaded.incrementAndGet();
                        int p = processed.incrementAndGet();
                        emitProgressThrottled(p, total, d, skipped.get(), failed.get(), lastProgressEmitMs);
                    } else {
                        int f = failed.incrementAndGet();
                        int p = processed.incrementAndGet();
                        emitProgressThrottled(p, total, downloaded.get(), skipped.get(), f, lastProgressEmitMs);
                    }
                    return null;
                };
                synchronized (JOB_LOCK) {
                    if (jobCancelled) {
                        break;
                    }
                    Future<?> f = pool.submit(task);
                    ACTIVE_FUTURES.add(f);
                    submitted.add(f);
                }
            }

            for (Future<?> f : submitted) {
                if (jobCancelled) {
                    break;
                }
                try {
                    f.get();
                } catch (Exception ignored) {
                    // Cancelled or handled inside worker Callable.
                }
            }
        } finally {
            pool.shutdownNow();
            final boolean wasCancelled = jobCancelled;
            final int d = downloaded.get();
            final int s = skipped.get();
            final int f = failed.get();
            final ProgressListener doneListener;
            synchronized (JOB_LOCK) {
                ACTIVE_FUTURES.clear();
                ACTIVE_CONNECTIONS.clear();
                activePool = null;
                coordinatorThread = null;
                jobRunning = false;
                doneListener = activeProgressListener;
            }
            LocketPatchesLogger.info("BulkSave", "Bulk download finished: downloaded=" + d
                    + ", skipped=" + s + ", failed=" + f + ", cancelled=" + wasCancelled);
            if (doneListener != null) {
                postToMainOrRun(() -> doneListener.onFinished(d, s, f, wasCancelled));
            }
        }
    }

    private static void emitProgressThrottled(
            final int processed,
            final int total,
            final int downloaded,
            final int skipped,
            final int failed,
            final java.util.concurrent.atomic.AtomicLong lastEmitMs
    ) {
        long now = System.currentTimeMillis();
        long prev = lastEmitMs.get();
        if (processed < total && (now - prev) < PROGRESS_THROTTLE_MS) {
            return;
        }
        if (processed < total && !lastEmitMs.compareAndSet(prev, now)) {
            return;
        }
        emitProgress(processed, total, downloaded, skipped, failed);
    }

    private static Set<String> scanExistingDcimUidTokens(Context appCtx) {
        Set<String> tokens = new LinkedHashSet<>();
        if (appCtx == null) {
            return tokens;
        }
        if (Build.VERSION.SDK_INT >= 29) {
            ContentResolver cr = appCtx.getContentResolver();
            Uri[] uris = new Uri[]{
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI
            };
            String[] proj = new String[]{MediaStore.MediaColumns.DISPLAY_NAME};
            String sel = MEDIASTORE_COL_RELATIVE_PATH + " LIKE ?";
            String[] args = new String[]{"%" + Environment.DIRECTORY_DCIM + "/" + DCIM_SUBFOLDER + "%"};
            for (Uri uri : uris) {
                Cursor c = null;
                try {
                    c = cr.query(uri, proj, sel, args, null);
                    if (c != null) {
                        while (c.moveToNext()) {
                            extractUidTokenFromFileName(c.getString(0), tokens);
                        }
                    }
                } catch (Throwable ignored) {
                } finally {
                    if (c != null) {
                        c.close();
                    }
                }
            }
        }
        try {
            File dcimDir = new File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM),
                    DCIM_SUBFOLDER
            );
            File[] files = dcimDir.listFiles();
            if (files != null) {
                for (File f : files) {
                    if (f != null && f.isFile()) {
                        extractUidTokenFromFileName(f.getName(), tokens);
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return tokens;
    }

    static void extractUidTokenFromFileName(String fileName, Set<String> outTokens) {
        if (fileName == null || !fileName.startsWith("locket_")) {
            return;
        }
        int dot = fileName.lastIndexOf('.');
        String stem = dot > 0 ? fileName.substring(0, dot) : fileName;
        int lastUnderscore = stem.lastIndexOf('_');
        if (lastUnderscore > 7 && lastUnderscore + 1 < stem.length()) {
            String token = stem.substring(lastUnderscore + 1);
            if (!"moment".equals(token)) {
                outTokens.add(token);
            }
        }
    }

    static boolean isPresentInExistingTokens(Set<String> tokens, String uid) {
        if (tokens == null || tokens.isEmpty() || uid == null || uid.isEmpty()) {
            return false;
        }
        String safeUid = sanitizeUidToken(uid);
        return !safeUid.isEmpty() && !"moment".equals(safeUid) && tokens.contains(safeUid);
    }

    private static String sanitizeUidToken(String uid) {
        StringBuilder safeUid = new StringBuilder(16);
        for (int i = 0; i < uid.length() && safeUid.length() < 16; i++) {
            char c = uid.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '-' || c == '_') {
                safeUid.append(c);
            }
        }
        return safeUid.toString();
    }

    private static void emitProgress(
            final int processed,
            final int total,
            final int downloaded,
            final int skipped,
            final int failed
    ) {
        final ProgressListener listener = activeProgressListener;
        if (listener != null) {
            postToMainOrRun(() -> listener.onProgress(processed, total, downloaded, skipped, failed));
        }
    }

    private static boolean downloadSingleMoment(Context appCtx, MomentItem item) {
        String targetUrl = item.downloadUrl();
        if (targetUrl.isEmpty()) {
            return false;
        }
        HttpURLConnection conn = null;
        try {
            conn = openFollowingRedirects(targetUrl);
            if (conn == null || jobCancelled) {
                return false;
            }
            int status = conn.getResponseCode();
            if (status < 200 || status >= 300) {
                LocketPatchesLogger.warn("BulkSave", "HTTP " + status + " for moment " + item.uid);
                return false;
            }
            String contentType = conn.getContentType();
            String[] extAndMime = resolveExtensionAndMime(item.isVideo(), targetUrl, contentType);
            long tsMs = item.timestampMs > 0L ? item.timestampMs : System.currentTimeMillis();
            String fileName = buildMediaFileName(tsMs, item.uid, extAndMime[0]);

            try (InputStream in = conn.getInputStream()) {
                if (Build.VERSION.SDK_INT >= 29) {
                    return saveViaMediaStoreApi29(appCtx, in, fileName, extAndMime[1], item.isVideo(), tsMs);
                } else {
                    return saveViaLegacyDcimDir(appCtx, in, fileName, extAndMime[1], tsMs);
                }
            }
        } catch (IOException | RuntimeException ex) {
            if (!jobCancelled) {
                LocketPatchesLogger.warn("BulkSave", "Download failed for " + item.uid + ": " + ex.getMessage());
            }
            return false;
        } finally {
            unregisterAndDisconnect(conn);
        }
    }

    private static HttpURLConnection openFollowingRedirects(String initialUrl) throws IOException {
        String currentUrl = initialUrl;
        for (int hop = 0; hop <= MAX_REDIRECTS; hop++) {
            if (jobCancelled || Thread.currentThread().isInterrupted()) {
                return null;
            }
            if (!LocketVipStore.isSafeHttpsUrl(currentUrl)) {
                throw new IOException("Refused unsafe media URL");
            }
            URL url = new URL(currentUrl);
            if (!LocketVipStore.isResolvedHostPublic(url.getHost())) {
                throw new IOException("Refused non-public media host");
            }
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(CONNECT_TIMEOUT_MS);
            conn.setReadTimeout(READ_TIMEOUT_MS);
            conn.setRequestProperty("User-Agent", USER_AGENT);
            registerConnection(conn);
            boolean keepOpen = false;
            try {
                int code = conn.getResponseCode();
                if (code == HttpURLConnection.HTTP_MOVED_PERM
                        || code == HttpURLConnection.HTTP_MOVED_TEMP
                        || code == HttpURLConnection.HTTP_SEE_OTHER
                        || code == 307
                        || code == 308) {
                    String loc = conn.getHeaderField("Location");
                    if (loc == null || loc.trim().isEmpty()) {
                        return conn;
                    }
                    URL next = new URL(url, loc.trim());
                    currentUrl = next.toString();
                    continue;
                }
                keepOpen = true;
                return conn;
            } finally {
                if (!keepOpen) {
                    unregisterAndDisconnect(conn);
                }
            }
        }
        throw new IOException("Too many HTTP redirects");
    }

    private static boolean saveViaMediaStoreApi29(
            Context context,
            InputStream in,
            String fileName,
            String mimeType,
            boolean isVideo,
            long timestampMs
    ) throws IOException {
        ContentResolver resolver = context.getContentResolver();
        Uri collection = isVideo
                ? MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                : MediaStore.Images.Media.EXTERNAL_CONTENT_URI;
        long epochSec = Math.max(1L, timestampMs / 1000L);

        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
        values.put(MediaStore.MediaColumns.MIME_TYPE, mimeType);
        values.put(MEDIASTORE_COL_RELATIVE_PATH, Environment.DIRECTORY_DCIM + "/" + DCIM_SUBFOLDER);
        values.put(MEDIASTORE_COL_IS_PENDING, Integer.valueOf(1));
        values.put(MEDIASTORE_COL_DATE_TAKEN, Long.valueOf(timestampMs));
        values.put(MediaStore.MediaColumns.DATE_ADDED, Long.valueOf(epochSec));
        values.put(MediaStore.MediaColumns.DATE_MODIFIED, Long.valueOf(epochSec));

        Uri itemUri = resolver.insert(collection, values);
        if (itemUri == null) {
            return false;
        }
        boolean committed = false;
        try {
            try (OutputStream out = resolver.openOutputStream(itemUri)) {
                if (out == null) {
                    return false;
                }
                if (!copyStreamBounded(in, out)) {
                    return false;
                }
                out.flush();
            }
            try {
                File dcimDir = new File(
                        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM),
                        DCIM_SUBFOLDER);
                File written = new File(dcimDir, fileName);
                if (written.exists()) {
                    written.setLastModified(timestampMs);
                }
            } catch (Throwable ignored) {
            }
            ContentValues finalizeValues = new ContentValues();
            finalizeValues.put(MEDIASTORE_COL_IS_PENDING, Integer.valueOf(0));
            finalizeValues.put(MEDIASTORE_COL_DATE_TAKEN, Long.valueOf(timestampMs));
            finalizeValues.put(MediaStore.MediaColumns.DATE_MODIFIED, Long.valueOf(epochSec));
            resolver.update(itemUri, finalizeValues, null, null);
            committed = true;
            return true;
        } finally {
            if (!committed) {
                try {
                    resolver.delete(itemUri, null, null);
                } catch (RuntimeException ignored) {
                    // Best-effort pending MediaStore cleanup on cancel or I/O error.
                }
            }
        }
    }

    @SuppressWarnings("deprecation")
    private static boolean saveViaLegacyDcimDir(
            Context context,
            InputStream in,
            String fileName,
            String mimeType,
            long timestampMs
    ) throws IOException {
        File dcimRoot = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM);
        File targetDir = new File(dcimRoot, DCIM_SUBFOLDER);
        if (!targetDir.exists() && !targetDir.mkdirs() && !targetDir.isDirectory()) {
            return false;
        }
        File finalFile = resolveUniqueLegacyFile(targetDir, fileName);
        File partFile = new File(targetDir, finalFile.getName() + ".part");
        boolean committed = false;
        try (FileOutputStream fos = new FileOutputStream(partFile, false)) {
            if (!copyStreamBounded(in, fos)) {
                return false;
            }
            fos.flush();
            fos.getFD().sync();
        } finally {
            if (jobCancelled && partFile.exists()) {
                //noinspection ResultOfMethodCallIgnored
                partFile.delete();
            }
        }
        if (jobCancelled) {
            return false;
        }
        try {
            if (!partFile.renameTo(finalFile)) {
                if (finalFile.exists() && !finalFile.delete()) {
                    return false;
                }
                if (!partFile.renameTo(finalFile)) {
                    return false;
                }
            }
            committed = true;
            //noinspection ResultOfMethodCallIgnored
            finalFile.setLastModified(timestampMs);
            MediaScannerConnection.scanFile(
                    context,
                    new String[]{finalFile.getAbsolutePath()},
                    new String[]{mimeType},
                    null
            );
            return true;
        } finally {
            if (!committed && partFile.exists()) {
                //noinspection ResultOfMethodCallIgnored
                partFile.delete();
            }
        }
    }

    private static File resolveUniqueLegacyFile(File dir, String desiredName) {
        File candidate = new File(dir, desiredName);
        if (!candidate.exists()) {
            return candidate;
        }
        int dot = desiredName.lastIndexOf('.');
        String stem = dot > 0 ? desiredName.substring(0, dot) : desiredName;
        String ext = dot > 0 ? desiredName.substring(dot) : "";
        for (int n = 1; n <= 999; n++) {
            File alt = new File(dir, stem + "_" + n + ext);
            if (!alt.exists()) {
                return alt;
            }
        }
        return candidate;
    }

    private static boolean copyStreamBounded(InputStream in, OutputStream out) throws IOException {
        byte[] buf = new byte[IO_BUFFER_BYTES];
        long total = 0L;
        int n;
        while ((n = in.read(buf)) >= 0) {
            if (jobCancelled || Thread.currentThread().isInterrupted()) {
                return false;
            }
            total += n;
            if (total > MAX_MEDIA_BYTES) {
                throw new IOException("Media stream exceeded safety ceiling");
            }
            out.write(buf, 0, n);
        }
        return total > 0L && !jobCancelled;
    }

    static String[] resolveExtensionAndMime(boolean isVideo, String url, String contentType) {
        if (isVideo) {
            return new String[]{".mp4", "video/mp4"};
        }
        String ct = contentType != null ? contentType.toLowerCase(Locale.US) : "";
        String pathLower = stripQueryAndFragment(url).toLowerCase(Locale.US);
        if (ct.contains("image/webp") || pathLower.endsWith(".webp")) {
            return new String[]{".webp", "image/webp"};
        }
        if (ct.contains("image/png") || pathLower.endsWith(".png")) {
            return new String[]{".png", "image/png"};
        }
        return new String[]{".jpg", "image/jpeg"};
    }

    private static String stripQueryAndFragment(String url) {
        if (url == null) {
            return "";
        }
        int q = url.indexOf('?');
        int h = url.indexOf('#');
        int cut = url.length();
        if (q >= 0 && q < cut) {
            cut = q;
        }
        if (h >= 0 && h < cut) {
            cut = h;
        }
        return url.substring(0, cut);
    }

    private static String buildMediaFileName(long timestampMs, String uid, String ext) {
        String tsPart = FILE_TS_FMT.format(Instant.ofEpochMilli(timestampMs));
        StringBuilder safeUid = new StringBuilder(16);
        for (int i = 0; i < uid.length() && safeUid.length() < 16; i++) {
            char c = uid.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '-' || c == '_') {
                safeUid.append(c);
            }
        }
        if (safeUid.length() == 0) {
            safeUid.append("moment");
        }
        return "locket_" + tsPart + "_" + safeUid + ext;
    }

    private static void registerConnection(HttpURLConnection conn) {
        synchronized (JOB_LOCK) {
            ACTIVE_CONNECTIONS.add(conn);
        }
    }

    private static void unregisterAndDisconnect(HttpURLConnection conn) {
        if (conn == null) {
            return;
        }
        synchronized (JOB_LOCK) {
            ACTIVE_CONNECTIONS.remove(conn);
        }
        try {
            conn.disconnect();
        } catch (RuntimeException ignored) {
            // Ignore disconnect errors.
        }
    }

    private static void ensureLedgerLoaded(File filesDir) {
        synchronized (LEDGER_LOCK) {
            if (filesDir != null && ledgerFilesDir == null) {
                ledgerFilesDir = filesDir;
            }
            ensureLedgerLoadedLocked();
        }
    }

    private static void ensureLedgerLoadedLocked() {
        if (ledgerLoaded) {
            return;
        }
        ledgerLoaded = true;
        SAVED_UIDS.clear();
        if (ledgerFilesDir == null) {
            return;
        }
        File file = new File(ledgerFilesDir, LEDGER_FILE_NAME);
        if (!file.isFile()) {
            return;
        }
        try (FileInputStream fis = new FileInputStream(file);
             BufferedReader reader = new BufferedReader(new InputStreamReader(fis, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null && SAVED_UIDS.size() < MAX_INDEXED_MOMENTS * 4) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty()) {
                    SAVED_UIDS.add(trimmed);
                }
            }
        } catch (IOException ex) {
            LocketPatchesLogger.warn("BulkSave", "Failed reading saved-moments ledger: " + ex.getMessage());
        }
    }

    private static boolean isMomentSavedInternal(String uid) {
        synchronized (LEDGER_LOCK) {
            ensureLedgerLoadedLocked();
            return SAVED_UIDS.contains(uid);
        }
    }

    private static void recordSavedMomentInternal(String uid) {
        if (uid == null || uid.isEmpty()) {
            return;
        }
        synchronized (LEDGER_LOCK) {
            ensureLedgerLoadedLocked();
            if (!SAVED_UIDS.add(uid)) {
                return;
            }
            if (ledgerFilesDir == null) {
                return;
            }
            if (!ledgerFilesDir.exists() && !ledgerFilesDir.mkdirs() && !ledgerFilesDir.isDirectory()) {
                return;
            }
            File file = new File(ledgerFilesDir, LEDGER_FILE_NAME);
            try (FileOutputStream fos = new FileOutputStream(file, true)) {
                fos.write((uid + "\n").getBytes(StandardCharsets.UTF_8));
                fos.flush();
            } catch (IOException ex) {
                LocketPatchesLogger.warn("BulkSave", "Failed appending saved moment UID: " + ex.getMessage());
            }
        }
    }

    private static final class IndexSummary {
        final int totalMoments;
        final int myCount;
        final int friendsCount;
        final List<String> authorUids;

        IndexSummary(int totalMoments, int myCount, int friendsCount, List<String> authorUids) {
            this.totalMoments = totalMoments;
            this.myCount = myCount;
            this.friendsCount = friendsCount;
            this.authorUids = authorUids;
        }
    }

    private static IndexSummary buildIndexSummaryLocked() {
        int total = SNAPSHOT_MOMENTS.size();
        int mine = 0;
        int friends = 0;
        Set<String> friendAuthors = new LinkedHashSet<>();
        for (MomentItem item : SNAPSHOT_MOMENTS.values()) {
            if (!currentAuthUid.isEmpty() && currentAuthUid.equals(item.authorUid)) {
                mine++;
            } else {
                friends++;
                if (!item.authorUid.isEmpty()) {
                    friendAuthors.add(item.authorUid);
                }
            }
        }
        return new IndexSummary(
                total,
                mine,
                friends,
                Collections.unmodifiableList(new ArrayList<>(friendAuthors))
        );
    }

    private static String extractCaptionText(JSONObject obj) {
        Object cap = obj.opt("caption");
        if (cap instanceof String) {
            return ((String) cap).trim();
        }
        if (cap instanceof JSONObject) {
            JSONObject capObj = (JSONObject) cap;
            return firstNonEmpty(
                    capObj.optString("text", ""),
                    capObj.optString("title", "")
            );
        }
        return "";
    }

    private static String sanitizeHttpUrl(String raw) {
        if (raw == null) {
            return "";
        }
        String trimmed = raw.trim();
        if (trimmed.startsWith("https://") || trimmed.startsWith("http://")) {
            return trimmed;
        }
        return "";
    }

    private static String firstNonEmpty(String... candidates) {
        if (candidates == null) {
            return "";
        }
        for (String c : candidates) {
            if (c != null) {
                String t = c.trim();
                if (!t.isEmpty() && !"null".equalsIgnoreCase(t)) {
                    return t;
                }
            }
        }
        return "";
    }

    private static Handler resolveMainHandler() {
        try {
            Looper main = Looper.getMainLooper();
            if (main != null) {
                return new Handler(main);
            }
        } catch (RuntimeException ignored) {
            // Pure JVM unit test environment without Android Looper.
        }
        return null;
    }

    private static void postToMainOrRun(Runnable action) {
        Handler main = resolveMainHandler();
        if (main != null) {
            main.post(action);
        } else {
            action.run();
        }
    }
}
