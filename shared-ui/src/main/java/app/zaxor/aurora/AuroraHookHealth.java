/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.aurora;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Live Hook Health &amp; CrashGuard Telemetry registry shared across all KazeXor patched apps.
 *
 * <p>Records lock-free runtime hook invocations and shielded CrashGuard recoveries in memory,
 * computes an honest health score (0–100), and renders a Spatial Glass telemetry dashboard with
 * 1-tap PII-redacted export via {@link AuroraRedactor}.</p>
 */
public final class AuroraHookHealth {
    private AuroraHookHealth() { }

    private static final int MAX_RECENT_EVENTS = 16;
    private static final long PROCESS_START_MS = System.currentTimeMillis();

    private static final ConcurrentHashMap<String, AtomicLong> CATEGORY_HITS = new ConcurrentHashMap<>();
    private static final AtomicInteger TOTAL_HOOK_HITS = new AtomicInteger(0);
    private static final AtomicInteger CRASHES_GUARDED = new AtomicInteger(0);
    private static final List<String> RECENT_GUARDED_EVENTS = Collections.synchronizedList(new ArrayList<>());

    /** Records a successful hook execution inside a feature category (lock-free hot path). */
    public static void recordHookHit(String category) {
        if (category == null || category.trim().isEmpty()) return;
        TOTAL_HOOK_HITS.incrementAndGet();
        String key = category.trim();
        AtomicLong counter = CATEGORY_HITS.get(key);
        if (counter == null) {
            AtomicLong created = new AtomicLong(0L);
            AtomicLong prev = CATEGORY_HITS.putIfAbsent(key, created);
            counter = prev != null ? prev : created;
        }
        counter.incrementAndGet();
    }

    /** Records a guarded exception intercepted safely without crashing the host application. */
    public static void recordCrashGuarded(String source, Throwable err) {
        CRASHES_GUARDED.incrementAndGet();
        String src = source != null && !source.trim().isEmpty() ? source.trim() : "unknown";
        String type = err != null ? err.getClass().getSimpleName() : "Error";
        String msg = err != null && err.getMessage() != null ? AuroraRedactor.redact(err.getMessage()) : "";
        if (msg.length() > 90) msg = msg.substring(0, 90) + "...";
        String line = src + " (" + type + (msg.isEmpty() ? "" : (": " + msg)) + ")";
        synchronized (RECENT_GUARDED_EVENTS) {
            if (RECENT_GUARDED_EVENTS.size() >= MAX_RECENT_EVENTS) {
                RECENT_GUARDED_EVENTS.remove(0);
            }
            RECENT_GUARDED_EVENTS.add(line);
        }
    }

    public static int totalHookHits() {
        return TOTAL_HOOK_HITS.get();
    }

    public static int guardedCrashCount() {
        return CRASHES_GUARDED.get();
    }

    /** Computes an honest 0..100 runtime health score based on Safe Mode &amp; guarded crash events. */
    public static int computeHealthScore(boolean safeMode) {
        int guarded = CRASHES_GUARDED.get();
        int score = 100 - Math.min(60, guarded * 10);
        if (safeMode) score = Math.min(score, 90);
        return Math.max(20, score);
    }

    public static List<String> recentGuardedEvents() {
        synchronized (RECENT_GUARDED_EVENTS) {
            return new ArrayList<>(RECENT_GUARDED_EVENTS);
        }
    }

    /** Builds a structured, PII-redacted diagnostic report ready for Glass display or GitHub export. */
    public static String buildRedactedReport(String appName, int activeCount, int appliedCount,
            boolean safeMode, boolean vi) {
        return buildRedactedReport(appName, activeCount, appliedCount, safeMode, vi ? "vi" : "en");
    }

    /** Language-aware report; zh-CN gets curated labels while untranslated modes keep English. */
    public static String buildRedactedReport(String appName, int activeCount, int appliedCount,
            boolean safeMode, String lang) {
        boolean vi = "vi".equals(AuroraI18n.resolveEffective(lang));
        long upSec = Math.max(0L, (System.currentTimeMillis() - PROCESS_START_MS) / 1000L);
        String upText = upSec >= 3600
            ? String.format(Locale.US, "%dh %dm", upSec / 3600, (upSec % 3600) / 60)
            : (upSec >= 60 ? String.format(Locale.US, "%dm %ds", upSec / 60, upSec % 60) : (upSec + "s"));
        int score = computeHealthScore(safeMode);
        int hits = TOTAL_HOOK_HITS.get();
        int guarded = CRASHES_GUARDED.get();

        StringBuilder sb = new StringBuilder();
        sb.append(score).append("/100\n");
        sb.append("\u2022 ").append(vi ? "Ứng dụng: "
                : AuroraI18n.zhCnOr(lang, "应用：", "Application: "))
            .append(appName != null ? appName : "KazeXor X0R").append('\n');
        sb.append("\u2022 ").append(vi ? "Trạng thái vận hành: "
                : AuroraI18n.zhCnOr(lang, "运行状态：", "Runtime State: "))
            .append(safeMode
                ? (vi ? "Chế Độ An Toàn (Safe Mode)"
                    : AuroraI18n.zhCnOr(lang, "安全模式已启用", "Safe Mode Active"))
                : (guarded == 0
                    ? (vi ? "Xanh mượt • Ổn định 100%"
                        : AuroraI18n.zhCnOr(lang, "状态良好 • 零故障", "Optimal • Zero Faults"))
                    : (vi ? "Đang được CrashGuard bảo vệ"
                        : AuroraI18n.zhCnOr(lang, "已由 CrashGuard 保护", "Protected by CrashGuard")))).append('\n');
        sb.append("\u2022 ").append(vi ? "Tính năng đang bật: "
                : AuroraI18n.zhCnOr(lang, "已启用功能/控制项：", "Active Suites/Controls: "))
            .append(activeCount).append(" / ").append(Math.max(appliedCount, activeCount)).append('\n');
        sb.append("\u2022 ").append(vi ? "Thời gian chạy phiên: "
                : AuroraI18n.zhCnOr(lang, "本次运行时长：", "Session Uptime: ")).append(upText).append('\n');
        sb.append("\u2022 ").append(vi ? "Lượt hook đã thực thi: "
                : AuroraI18n.zhCnOr(lang, "已验证 Hook 命中：", "Verified Hook Hits: ")).append(hits).append('\n');
        sb.append("\u2022 ").append(vi ? "Sự cố CrashGuard đã đỡ: "
                : AuroraI18n.zhCnOr(lang, "CrashGuard 已防护事件：", "CrashGuard Shielded Events: "))
            .append(guarded).append('\n');

        if (!CATEGORY_HITS.isEmpty()) {
            StringBuilder cats = new StringBuilder();
            int shown = 0;
            for (Map.Entry<String, AtomicLong> e : CATEGORY_HITS.entrySet()) {
                if (shown >= 6) break;
                if (cats.length() > 0) cats.append(", ");
                cats.append(e.getKey()).append('=').append(e.getValue().get());
                shown++;
            }
            sb.append("\u2022 ").append(vi ? "Nhóm đang sống: "
                    : AuroraI18n.zhCnOr(lang, "活跃分类：", "Live Categories: ")).append(cats).append('\n');
        }
        List<String> events = recentGuardedEvents();
        if (!events.isEmpty()) {
            sb.append("\u2022 ").append(vi ? "Nhật ký đỡ đạn gần nhất: "
                    : AuroraI18n.zhCnOr(lang, "最近受防护事件：", "Latest Shielded Event: "))
                .append(events.get(events.size() - 1)).append('\n');
        }
        String flightAppendix = AuroraCrashFlightRecorder.buildFlightRecorderAppendix(lang);
        if (!flightAppendix.isEmpty()) {
            sb.append(flightAppendix);
        }
        return AuroraRedactor.redact(sb.toString().trim());
    }

    /** Opens the Aurora v5.0 Live Hook Health &amp; CrashGuard Telemetry Sheet. */
    public static Dialog showHealthDashboardSheet(Activity activity, AuroraTokens.BrandSpec brand,
            int activeCount, int appliedCount) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return null;
        String lang = AuroraI18n.resolveForAurora(activity, false);
        boolean vi = "vi".equals(lang);
        boolean safeMode = AuroraSafeMode.isEnabled(activity);
        String appName = brand != null && brand.appName != null ? brand.appName : "KazeXor X0R";
        String report = buildRedactedReport(appName, activeCount, appliedCount, safeMode, lang);

        return AuroraComponents.showGlassMessageModal(activity, brand,
            vi ? "Khám Bệnh Hook & CrashGuard"
                : AuroraI18n.zhCnOr(lang, "实时 Hook 运行状况与 CrashGuard", "Live Hook Health & CrashGuard"),
            vi ? "Đo trực tiếp tại bộ nhớ • Tự động ẩn PII 100%"
                : AuroraI18n.zhCnOr(lang,
                    "实时内存遥测 • 100% PII 脱敏",
                    "Live in-memory telemetry • 100% PII-redacted"),
            report, false,
            vi ? "Chép Báo Cáo Sạch"
                : AuroraI18n.zhCnOr(lang, "复制脱敏报告", "Copy Clean Report"), () -> {
                try {
                    ClipboardManager cm = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) {
                        cm.setPrimaryClip(ClipData.newPlainText("X0R Hook Health", report));
                        Toast.makeText(activity,
                            vi ? "Đã chép báo cáo sức khỏe Hook sạch PII"
                                : AuroraI18n.zhCnOr(lang,
                                    "已复制已脱敏的 Hook 运行报告",
                                    "Copied PII-redacted health report"),
                            Toast.LENGTH_SHORT).show();
                    }
                } catch (Throwable ignored) { }
            },
            vi ? "Trung Tâm Hỗ Trợ"
                : AuroraI18n.zhCnOr(lang, "支持中心", "Support Center"),
            () -> AuroraSupportCenterDialog.show(activity, brand, activeCount, appliedCount, lang),
            vi ? "Đóng" : AuroraI18n.zhCnOr(lang, "关闭", "Close"), null);
    }

    /** Resets telemetry counters for deterministic unit tests. */
    public static void resetForTests() {
        CATEGORY_HITS.clear();
        TOTAL_HOOK_HITS.set(0);
        CRASHES_GUARDED.set(0);
        RECENT_GUARDED_EVENTS.clear();
    }
}
