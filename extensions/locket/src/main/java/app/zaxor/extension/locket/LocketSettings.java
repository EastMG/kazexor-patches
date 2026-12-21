/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// extensions/locket/src/main/java/app/zaxor/extension/locket/LocketSettings.java
// Java / Android API 26+ / live-toggleable preference store for Locket 2.6.0 with strict isApplied gating

package app.zaxor.extension.locket;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;
import org.json.JSONTokener;

import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import app.zaxor.aurora.AuroraFlagLabStore;
import app.zaxor.aurora.AuroraI18n;

public final class LocketSettings {

    private static final String PREFS_NAME = "kazexor_locket_native_prefs";
    private static final String KEY_MASTER_PAUSE = "lk_kx_master_pause";
    private static final String KEY_FLOATING_PILL = "lk_kx_floating_pill";
    private static final String KEY_JPEG_QUALITY = "lk_kx_jpeg_quality_pct";
    private static final String KEY_ACCENT_HEX = "lk_kx_accent_hex";
    private static final String KEY_FONT_SCALE_PCT = "lk_kx_font_scale_pct";
    private static final String KEY_REFRESH_HZ = "lk_kx_refresh_hz";
    private static final String KEY_WIDGET_INTERVAL_MIN = "lk_kx_widget_interval_min";
    private static final String KEY_DND_START_HOUR = "lk_kx_dnd_start_hour";
    private static final String KEY_DND_END_HOUR = "lk_kx_dnd_end_hour";
    private static final String KEY_LOCK_PIN = "lk_kx_lock_pin";
    private static final String KEY_QUICK_REACTIONS = "lk_kx_quick_reactions";
    private static final String KEY_ZOOM_STOPS = "lk_kx_zoom_stops";
    private static final String KEY_FILM_PRESET = "lk_kx_film_preset";
    private static final String KEY_FLAG_OVERRIDES_JSON = "lk_kx_flag_overrides_json";

    private static final Set<String> APPLIED_IDS = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private static final ConcurrentHashMap<String, Boolean> MEM_BOOLS = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Integer> MEM_INTS = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, String> MEM_STRINGS = new ConcurrentHashMap<>();

    private static volatile Context appContext;
    private static volatile SharedPreferences prefs;

    private LocketSettings() {}

    public static synchronized void init(Context ctx) {
        if (ctx == null) return;
        Context app = ctx.getApplicationContext();
        appContext = app != null ? app : ctx;
        AuroraFlagLabStore.registerContext(appContext);
        try {
            SharedPreferences store = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
            if (store == null) return;
            if (!MEM_BOOLS.isEmpty() || !MEM_INTS.isEmpty() || !MEM_STRINGS.isEmpty()) {
                // Only explicit edits can be pending. Never migrate defaults from early reads.
                SharedPreferences.Editor edits = store.edit();
                MEM_BOOLS.forEach(edits::putBoolean);
                MEM_INTS.forEach(edits::putInt);
                MEM_STRINGS.forEach(edits::putString);
                edits.apply();
                MEM_BOOLS.clear();
                MEM_INTS.clear();
                MEM_STRINGS.clear();
            }
            prefs = store;
        } catch (RuntimeException ignored) {
        }
    }

    public static Context getAppContext() {
        return appContext;
    }

    public static SharedPreferences getPrefs() {
        return prefs;
    }

    public static void markApplied(String featureId) {
        if (featureId != null && LocketPatchFeature.fromId(featureId) != null) {
            APPLIED_IDS.add(featureId);
        }
    }

    public static boolean isApplied(LocketPatchFeature feature) {
        return feature != null && APPLIED_IDS.contains(feature.id);
    }

    public static boolean isAppliedId(String featureId) {
        return featureId != null && APPLIED_IDS.contains(featureId);
    }

    static boolean hasProTuning() {
        return isApplied(LocketPatchFeature.HQ_MEDIA)
                || isApplied(LocketPatchFeature.CUSTOM_FONT)
                || isApplied(LocketPatchFeature.REFRESH_AWAKE)
                || isApplied(LocketPatchFeature.FRIEND_DND);
    }

    // A marker only records patch selection. Expose switches with a connected consumer.
    static boolean hasLiveControl(LocketPatchFeature feature) {
        if (!isApplied(feature)) return false;
        switch (feature) {
            case WIDGET_BATTERY:
            case WIDGET_PRIVACY:
            case GALLERY_IMPORT:
            case REAR_UNMIRROR:
            case EXPOSURE_FOCUS:
            case FILM_FILTERS:
            case LUT_GRADING:
            case DUAL_PHOTOBOOTH:
            case DATE_STAMP:
            case DOODLE_STICKER:
            case DRAFTS_VAULT:
            case VIDEO_FX:
            case FAST_SHUTTER:
            case LANDSCAPE_POCKET:
            case CATCHUP_REWIND:
            case CAPTIONS_OVERLAYS:
            case QUICK_REACTIONS:
            case CLEAN_SAVE:
            case ZOOM_BAR:
            case FLAG_LAB:
            case VOLUME_TIMER:
            case SILENT_SHUTTER:
            case GRID_HORIZON:
            case SELFIE_FLASH:
            case HQ_MEDIA:
            case AD_SHIELD:
            case CAPTION_PACKS:
            case TIMESTAMPS_COPY:
            case TELEMETRY_SHIELD:
            case APP_LOCK:
            case RECENTS_PUSH:
            case EXIF_SCRUBBER:
            case FRIEND_DND:
            case AMOLED_THEME:
            case CUSTOM_FONT:
            case REFRESH_AWAKE:
                return true;
            default:
                return false;
        }
    }

    static int liveControlCount() {
        int count = 0;
        for (LocketPatchFeature feature : LocketPatchFeature.values()) {
            if (hasLiveControl(feature)) count++;
        }
        return count;
    }

    public static int appliedCount() {
        return APPLIED_IDS.size();
    }

    public static int activeCount() {
        int count = 0;
        for (LocketPatchFeature f : LocketPatchFeature.values()) {
            if (isActive(f)) count++;
        }
        return count;
    }

    public static boolean isMasterPaused() {
        return getBool(KEY_MASTER_PAUSE, false);
    }

    public static void setMasterPaused(boolean paused) {
        setBool(KEY_MASTER_PAUSE, paused);
        if (paused) LocketMusicAccess.clearChoice();
        if (paused) LocketHooks.resetWidgetThrottle();
        else LocketHooks.hideExistingWidgets();
    }

    /** Floating X0R pill strictly defaults to OFF (false) on fresh installs per KazeXor constitution. */
    public static boolean isFloatingPillEnabled() {
        return getBool(KEY_FLOATING_PILL, false);
    }

    public static void setFloatingPillEnabled(boolean enabled) {
        setBool(KEY_FLOATING_PILL, enabled);
    }

    public static boolean isEnabled(LocketPatchFeature feature) {
        if (feature == null) return false;
        return getBool("feat_" + feature.id, feature.defaultEnabled);
    }

    public static void setEnabled(LocketPatchFeature feature, boolean enabled) {
        if (feature == null) return;
        setBool("feat_" + feature.id, enabled);
        if (!enabled && feature == LocketPatchFeature.CAPTIONS_OVERLAYS) LocketMusicAccess.disable(appContext);
        if (!enabled && feature == LocketPatchFeature.WIDGET_BATTERY) LocketHooks.resetWidgetThrottle();
        if (enabled && feature == LocketPatchFeature.WIDGET_PRIVACY) LocketHooks.hideExistingWidgets();
    }

    public static boolean isActive(LocketPatchFeature feature) {
        // Saved settings from older builds must not activate invisible controls.
        if (!hasLiveControl(feature) || isMasterPaused()) return false;
        UiFlag flag = displayFlagFor(feature);
        String override = flag == null ? null : activeDisplayOverride(flag.key);
        return override == null ? isEnabled(feature) : "true".equals(override);
    }

    public static boolean isActiveById(String featureId) {
        return isActive(LocketPatchFeature.fromId(featureId));
    }

    public static boolean isVietnamese() {
        String lang = AuroraI18n.getActiveLanguageMode();
        if (lang != null && !lang.isEmpty() && !"auto".equalsIgnoreCase(lang)) {
            return lang.toLowerCase(Locale.ROOT).startsWith("vi");
        }
        return "vi".equalsIgnoreCase(Locale.getDefault().getLanguage());
    }

    public static int getJpegQualityPct() {
        int v = getInt(KEY_JPEG_QUALITY, 92);
        return Math.max(75, Math.min(100, v));
    }

    public static void setJpegQualityPct(int pct) {
        setInt(KEY_JPEG_QUALITY, Math.max(75, Math.min(100, pct)));
    }

    public static String getAccentHex() {
        return getString(KEY_ACCENT_HEX, "#FFB800");
    }

    public static void setAccentHex(String hex) {
        if (hex != null && hex.matches("^#?[0-9A-Fa-f]{6}$")) {
            String clean = hex.startsWith("#") ? hex.toUpperCase(Locale.ROOT) : ("#" + hex.toUpperCase(Locale.ROOT));
            setString(KEY_ACCENT_HEX, clean);
        }
    }

    public static int getFontScalePct() {
        int v = getInt(KEY_FONT_SCALE_PCT, 100);
        return Math.max(80, Math.min(140, v));
    }

    public static void setFontScalePct(int pct) {
        setInt(KEY_FONT_SCALE_PCT, Math.max(80, Math.min(140, pct)));
    }

    public static int getPreferredRefreshHz() {
        int v = getInt(KEY_REFRESH_HZ, 120);
        return (v == 60 || v == 90 || v == 120) ? v : 120;
    }

    public static void setPreferredRefreshHz(int hz) {
        setInt(KEY_REFRESH_HZ, Math.max(60, Math.min(144, hz)));
    }

    public static int getWidgetIntervalMinutes() {
        int v = getInt(KEY_WIDGET_INTERVAL_MIN, 30);
        return Math.max(15, Math.min(240, v));
    }

    public static void setWidgetIntervalMinutes(int minutes) {
        setInt(KEY_WIDGET_INTERVAL_MIN, Math.max(15, Math.min(240, minutes)));
    }

    public static int getDndStartHour() {
        return Math.max(0, Math.min(23, getInt(KEY_DND_START_HOUR, 23)));
    }

    public static int getDndEndHour() {
        return Math.max(0, Math.min(23, getInt(KEY_DND_END_HOUR, 7)));
    }

    public static void setDndWindow(int startHour, int endHour) {
        setInt(KEY_DND_START_HOUR, Math.max(0, Math.min(23, startHour)));
        setInt(KEY_DND_END_HOUR, Math.max(0, Math.min(23, endHour)));
    }

    public static String getLockPin() {
        return getString(KEY_LOCK_PIN, "");
    }

    public static void setLockPin(String pin) {
        setString(KEY_LOCK_PIN, pin == null ? "" : pin.trim());
    }

    public static String getQuickReactions() {
        return getString(KEY_QUICK_REACTIONS, "❤️,🔥,😂,😍,😮,👏");
    }

    static boolean validReactions(String csv) {
        if (csv == null || csv.length() > 520) return false;
        String[] items = csv.split(",", -1);
        if (items.length > 8) return false;
        Set<String> unique = new java.util.HashSet<>();
        for (String item : items) {
            String value = item.trim();
            if (value.isEmpty() || value.length() > 64 || !unique.add(value)
                    || value.codePoints().noneMatch(c -> c >= 0x1f000 && c <= 0x1faff
                        || c >= 0x2300 && c <= 0x2bff || c == 0x20e3 || c == 0xfe0f)) return false;
        }
        return true;
    }

    public static void setQuickReactions(String csv) {
        if (validReactions(csv)) {
            setString(KEY_QUICK_REACTIONS, csv.trim());
        }
    }

    public static String getZoomStops() {
        return getString(KEY_ZOOM_STOPS, "0.5,1.0,2.0,3.0,5.0");
    }

    public static void setZoomStops(String csv) {
        if (csv != null && !csv.trim().isEmpty()) {
            setString(KEY_ZOOM_STOPS, csv.trim());
        }
    }

    public static String getFilmPreset() {
        return getString(KEY_FILM_PRESET, "classic");
    }

    public static void setFilmPreset(String preset) {
        if (preset != null && !preset.trim().isEmpty()) {
            setString(KEY_FILM_PRESET, preset.trim().toLowerCase(Locale.ROOT));
        }
    }

    enum UiFlag {
        QUALITY("android_camera_quality_setting_enabled", "Camera quality setting", "Tùy chọn chất lượng ảnh"),
        SELFIE("android_camera_selfie_setting_enabled", "Selfie camera setting", "Tùy chọn camera trước"),
        ROTATE("android_orientation_rotation_enabled", "Camera rotation", "Xoay camera", LocketPatchFeature.LANDSCAPE_POCKET),
        HAPTICS("android_haptics_enabled", "Haptic feedback", "Phản hồi rung"),
        CATCH_UP("android_catch_up_enabled", "Catch Up", "Xem nhanh", LocketPatchFeature.CATCHUP_REWIND),
        FRIEND_CARD("android_history_friend_card_enabled", "Friend cards in history", "Thẻ bạn bè trong lịch sử"),
        QR("android_qr_code_discovery_tooltips_enabled", "QR tips", "Gợi ý mã QR"),
        FRAME("android_widget_frame_event_enabled", "Seasonal widget frame", "Khung tiện ích theo mùa"),
        HORSE("android_year_of_the_horse_icon_enabled", "Year of the Horse icon", "Biểu tượng năm Ngọ");

        final String key, en, vi;

        final LocketPatchFeature separateSwitch;

        UiFlag(String key, String en, String vi) {
            this(key, en, vi, null);
        }

        UiFlag(String key, String en, String vi, LocketPatchFeature separateSwitch) {
            this.separateSwitch = separateSwitch;
            this.key = key;
            this.en = en;
            this.vi = vi;
        }
    }

    private static final Set<String> UI_KEYS = new java.util.HashSet<>();
    static {
        for (UiFlag flag : UiFlag.values()) UI_KEYS.add(flag.key);
    }

    static UiFlag displayFlagFor(LocketPatchFeature feature) {
        if (feature == UiFlag.ROTATE.separateSwitch) return UiFlag.ROTATE;
        if (feature == UiFlag.CATCH_UP.separateSwitch) return UiFlag.CATCH_UP;
        return null;
    }

    static String activeDisplayOverride(String key) {
        if (!supportsUiFlag(key) || !isActive(LocketPatchFeature.FLAG_LAB)) return null;
        String value = getRemoteFlagOverrides().get(key);
        return "true".equals(value) || "false".equals(value) ? value : null;
    }

    static boolean supportsUiFlag(String key) {
        return UI_KEYS.contains(key);
    }

    public static Map<String, String> getRemoteFlagOverrides() {
        Map<String, String> out = new HashMap<>();
        String raw = getString(KEY_FLAG_OVERRIDES_JSON, "{}");
        try {
            JSONObject obj = new JSONObject(raw);
            Iterator<String> keys = obj.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                out.put(k, obj.optString(k, ""));
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    public static void setRemoteFlagOverride(String key, String value) {
        if (key == null || key.trim().isEmpty()) return;
        Map<String, String> map = getRemoteFlagOverrides();
        if (value == null) {
            map.remove(key.trim());
        } else {
            map.put(key.trim(), value);
        }
        try {
            JSONObject obj = new JSONObject();
            for (Map.Entry<String, String> e : map.entrySet()) {
                obj.put(e.getKey(), e.getValue());
            }
            setString(KEY_FLAG_OVERRIDES_JSON, obj.toString());
        } catch (Throwable ignored) {
        }
    }

    public static String exportProfileJson() {
        try {
            JSONObject root = new JSONObject();
            root.put("app", "com.locket.Locket");
            root.put("schema", "kazexor.locket.native.v1");
            root.put("floating_pill", isFloatingPillEnabled());
            root.put("jpeg_quality_pct", getJpegQualityPct());
            root.put("accent_hex", getAccentHex());
            root.put("font_scale_pct", getFontScalePct());
            root.put("refresh_hz", getPreferredRefreshHz());
            root.put("widget_interval_min", getWidgetIntervalMinutes());
            root.put("zoom_stops", getZoomStops());
            root.put("film_preset", getFilmPreset());
            if (isApplied(LocketPatchFeature.FRIEND_DND)) {
                root.put("dnd_start_hour", getDndStartHour());
                root.put("dnd_end_hour", getDndEndHour());
            }
            if (isApplied(LocketPatchFeature.FLAG_LAB)) {
                JSONObject flags = new JSONObject();
                for (Map.Entry<String, String> entry : getRemoteFlagOverrides().entrySet()) {
                    String value = entry.getValue();
                    if (supportsUiFlag(entry.getKey()) && ("true".equals(value) || "false".equals(value))) {
                        flags.put(entry.getKey(), Boolean.parseBoolean(value));
                    }
                }
                root.put("ui_flags", flags);
            }
            if (isApplied(LocketPatchFeature.QUICK_REACTIONS)) root.put("quick_reactions", getQuickReactions());
            JSONObject feats = new JSONObject();
            for (LocketPatchFeature f : LocketPatchFeature.values()) {
                if (hasLiveControl(f) && f != LocketPatchFeature.APP_LOCK) {
                    feats.put(f.id, isEnabled(f));
                }
            }
            root.put("features", feats);
            removeUnavailableOptions(root);
            return root.toString(2);
        } catch (Throwable t) {
            return "{}";
        }
    }

    private static boolean inRange(JSONObject obj, String key, int min, int max) {
        if (!obj.has(key)) return true;
        Object value = obj.opt(key);
        return value instanceof Integer && (Integer) value >= min && (Integer) value <= max;
    }

    private static boolean validProfile(JSONObject root) {
        if (root.has("app") && !"com.locket.Locket".equals(root.opt("app"))) return false;
        if (root.has("schema") && !"kazexor.locket.native.v1".equals(root.opt("schema"))) return false;
        if (root.has("floating_pill") && !(root.opt("floating_pill") instanceof Boolean)) return false;
        if (root.has("quick_reactions") && (!(root.opt("quick_reactions") instanceof String)
                || !validReactions(root.optString("quick_reactions")))) return false;
        if (root.has("dnd_start_hour") != root.has("dnd_end_hour")
                || !inRange(root, "dnd_start_hour", 0, 23) || !inRange(root, "dnd_end_hour", 0, 23)
                || !inRange(root, "jpeg_quality_pct", 75, 100) || !inRange(root, "font_scale_pct", 80, 140)
                || !inRange(root, "widget_interval_min", 15, 240)) return false;
        if (root.has("refresh_hz")) {
            Object hz = root.opt("refresh_hz");
            if (!Integer.valueOf(60).equals(hz) && !Integer.valueOf(90).equals(hz)
                    && !Integer.valueOf(120).equals(hz)) return false;
        }
        if (root.has("accent_hex") && !root.optString("accent_hex").matches("#?[0-9A-Fa-f]{6}")) return false;
        for (String key : new String[]{"accent_hex", "zoom_stops", "film_preset"}) {
            if (root.has(key) && (!(root.opt(key) instanceof String) || root.optString(key).trim().isEmpty())) return false;
        }
        for (String group : new String[]{"features", "ui_flags"}) {
            if (!root.has(group)) continue;
            JSONObject values = root.optJSONObject(group);
            if (values == null) return false;
            Iterator<String> keys = values.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                if (!(values.opt(key) instanceof Boolean)) return false;
                if ("ui_flags".equals(group) && !supportsUiFlag(key)) return false;
            }
        }
        return true;
    }

    // Hồ sơ có thể đến từ một APK đã chọn các bản vá khác.
    private static void removeUnavailableOptions(JSONObject root) {
        if (!isApplied(LocketPatchFeature.HQ_MEDIA)) root.remove("jpeg_quality_pct");
        if (!isApplied(LocketPatchFeature.CUSTOM_FONT)) root.remove("font_scale_pct");
        if (!isApplied(LocketPatchFeature.REFRESH_AWAKE)) root.remove("refresh_hz");
        if (!isApplied(LocketPatchFeature.WIDGET_BATTERY)) root.remove("widget_interval_min");
        if (!isApplied(LocketPatchFeature.ZOOM_BAR)) root.remove("zoom_stops");
        if (!isApplied(LocketPatchFeature.FILM_FILTERS)) root.remove("film_preset");
    }

    private static boolean hasApplicableSettings(JSONObject root) {
        // Các trường cũ về màu, mức thu phóng và bộ lọc chỉ lưu để tương thích.
        if (root.has("floating_pill") || root.has("jpeg_quality_pct") || root.has("font_scale_pct")
                || root.has("refresh_hz") || root.has("widget_interval_min")) return true;
        if (root.has("quick_reactions") && isApplied(LocketPatchFeature.QUICK_REACTIONS)) return true;
        if (root.has("dnd_start_hour") && isApplied(LocketPatchFeature.FRIEND_DND)) return true;
        if (root.has("ui_flags") && isApplied(LocketPatchFeature.FLAG_LAB)) return true;
        JSONObject features = root.optJSONObject("features");
        if (features == null) return false;
        for (LocketPatchFeature feature : LocketPatchFeature.values()) {
            if (feature != LocketPatchFeature.APP_LOCK && hasLiveControl(feature)
                    && features.has(feature.id)) return true;
        }
        return false;
    }

    public static boolean importProfileJson(String raw) {
        if (raw == null || raw.trim().isEmpty()) return false;
        try {
            JSONTokener tokens = new JSONTokener(raw);
            Object parsed = tokens.nextValue();
            if (!(parsed instanceof JSONObject) || tokens.nextClean() != 0 || raw.indexOf(0) >= 0) return false;
            JSONObject root = (JSONObject) parsed;
            if (!validProfile(root)) return false;
            removeUnavailableOptions(root);
            if (!hasApplicableSettings(root)) return false;
            if (root.has("quick_reactions") && isApplied(LocketPatchFeature.QUICK_REACTIONS)) {
                setQuickReactions(root.getString("quick_reactions"));
            }
            if (root.has("dnd_start_hour") && isApplied(LocketPatchFeature.FRIEND_DND)) {
                setDndWindow(root.getInt("dnd_start_hour"), root.getInt("dnd_end_hour"));
            }
            if (root.has("ui_flags") && isApplied(LocketPatchFeature.FLAG_LAB)) {
                setString(KEY_FLAG_OVERRIDES_JSON, root.getJSONObject("ui_flags").toString());
            }
            if (root.has("floating_pill")) setFloatingPillEnabled(root.optBoolean("floating_pill", false));
            if (root.has("jpeg_quality_pct")) setJpegQualityPct(root.optInt("jpeg_quality_pct", 92));
            if (root.has("accent_hex")) setAccentHex(root.optString("accent_hex", "#FFB800"));
            if (root.has("font_scale_pct")) setFontScalePct(root.optInt("font_scale_pct", 100));
            if (root.has("refresh_hz")) setPreferredRefreshHz(root.optInt("refresh_hz", 120));
            if (root.has("widget_interval_min")) setWidgetIntervalMinutes(root.optInt("widget_interval_min", 30));
            if (root.has("zoom_stops")) setZoomStops(root.optString("zoom_stops", "0.5,1.0,2.0,3.0,5.0"));
            if (root.has("film_preset")) setFilmPreset(root.optString("film_preset", "classic"));
            JSONObject feats = root.optJSONObject("features");
            if (feats != null) {
                Iterator<String> it = feats.keys();
                while (it.hasNext()) {
                    String k = it.next();
                    LocketPatchFeature f = LocketPatchFeature.fromId(k);
                    if (hasLiveControl(f) && f != LocketPatchFeature.APP_LOCK) {
                        setEnabled(f, feats.optBoolean(k, f.defaultEnabled));
                    }
                }
            }
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    public static void resetAllForTests() {
        LocketMusicAccess.clearChoice();
        APPLIED_IDS.clear();
        MEM_BOOLS.clear();
        MEM_INTS.clear();
        MEM_STRINGS.clear();
        if (prefs != null) {
            try {
                prefs.edit().clear().apply();
            } catch (RuntimeException ignored) {
            }
        }
        prefs = null;
        appContext = null;
    }

    // Android already keeps SharedPreferences in memory. A second read-through cache can
    // publish stale values after a concurrent edit. Use the maps only before initialization.
    static boolean getBool(String key, boolean defVal) {
        SharedPreferences p = prefs;
        if (p == null) return MEM_BOOLS.getOrDefault(key, defVal);
        try {
            return p.getBoolean(key, defVal);
        } catch (ClassCastException invalidType) {
            return defVal;
        }
    }

    static synchronized void setBool(String key, boolean val) {
        SharedPreferences p = prefs;
        if (p == null) MEM_BOOLS.put(key, val);
        else p.edit().putBoolean(key, val).apply();
    }

    static int getInt(String key, int defVal) {
        SharedPreferences p = prefs;
        if (p == null) return MEM_INTS.getOrDefault(key, defVal);
        try {
            return p.getInt(key, defVal);
        } catch (ClassCastException invalidType) {
            return defVal;
        }
    }

    static synchronized void setInt(String key, int val) {
        SharedPreferences p = prefs;
        if (p == null) MEM_INTS.put(key, val);
        else p.edit().putInt(key, val).apply();
    }

    static String getString(String key, String defVal) {
        SharedPreferences p = prefs;
        if (p == null) return MEM_STRINGS.getOrDefault(key, defVal);
        try {
            String value = p.getString(key, defVal);
            return value == null ? defVal : value;
        } catch (ClassCastException invalidType) {
            return defVal;
        }
    }

    static synchronized void setString(String key, String val) {
        SharedPreferences p = prefs;
        if (p != null) p.edit().putString(key, val).apply();
        else if (val == null) MEM_STRINGS.remove(key);
        else MEM_STRINGS.put(key, val);
    }
}
