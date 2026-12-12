/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.messenger;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.ColorDrawable;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.PersistableBundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.MediaController;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Native Aurora X0R fullscreen Studio dialog for browsing, searching, previewing, playing,
 * saving, and exporting recalled Messenger messages (text, photos, videos, voice notes, stickers,
 * files, and links). 100% Non-Root, Android API 26 compile-clean.
 */
final class MessengerRecalledVaultStudio {
    private static final int CRIMSON_BADGE = 0xFFE11D48;

    private MessengerRecalledVaultStudio() {}

    static void show(final Activity activity, final MessengerSettingsUi ui, final Runnable onFeatureToggled) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;

        final Dialog dialog = new Dialog(
                activity,
                ui.light ? android.R.style.Theme_Material_Light_NoActionBar : android.R.style.Theme_Material_NoActionBar);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        final MediaPlayer[] activePlayer = new MediaPlayer[1];
        final String[] playingKey = new String[]{""};
        final String[] queryHolder = new String[]{""};
        final String[] categoryHolder = new String[]{MessengerRecalledVaultStore.CAT_ALL};

        final Runnable stopPlayer = () -> {
            if (activePlayer[0] != null) {
                try {
                    if (activePlayer[0].isPlaying()) activePlayer[0].stop();
                } catch (Throwable ignored) {}
                try { activePlayer[0].release(); } catch (Throwable ignored) {}
                activePlayer[0] = null;
            }
            playingKey[0] = "";
        };

        dialog.setOnDismissListener(d -> stopPlayer.run());

        LinearLayout root = ui.column();
        root.setBackgroundColor(ui.background);
        root.setPadding(ui.dp(16), ui.dp(14), ui.dp(16), ui.dp(16));

        // 1. Header bar
        LinearLayout header = ui.row();
        header.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout titleCol = ui.column();
        ui.add(titleCol, ui.text(
                MessengerI18n.t("Kho tin nhắn thu hồi", "Recalled Message Vault"), 21f, ui.text, true), 0);
        final TextView subtitleTv = ui.text("", 12.5f, ui.muted, false);
        ui.add(titleCol, subtitleTv, 2);
        header.addView(titleCol, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        FrameLayout closeBtn = ui.circleIconButton(
                MessengerVectorIcons.CLOSE, ui.muted,
                MessengerI18n.t("Đóng", "Close"),
                v -> {
                    stopPlayer.run();
                    try { dialog.dismiss(); } catch (Throwable ignored) {}
                });
        header.addView(closeBtn, new LinearLayout.LayoutParams(ui.dp(38), ui.dp(38)));
        ui.add(root, header, 0);

        // 2. Enable banner if master feature toggle is currently OFF
        final LinearLayout statusBannerSlot = ui.column();
        ui.add(root, statusBannerSlot, 10);

        // 3. Search input
        EditText searchBox = new EditText(activity);
        searchBox.setHint(MessengerI18n.t("Tìm người gửi, nội dung, loại tin...", "Search sender, text, or type..."));
        searchBox.setTextColor(ui.text);
        searchBox.setHintTextColor(ui.hint);
        searchBox.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        searchBox.setSingleLine(true);
        searchBox.setPadding(ui.dp(14), ui.dp(11), ui.dp(14), ui.dp(11));
        searchBox.setBackground(ui.shape(ui.surfaceElevated, ui.rimBorder, 14));
        ui.add(root, searchBox, 10);

        // 4. Category filter chips
        final MessengerSettingsUi.WrapFlowLayout chipFlow =
                new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(6), ui.dp(6));
        ui.add(root, chipFlow, 10);

        // 5. Action toolbar (Export TXT / Export JSON / Clear all)
        MessengerSettingsUi.WrapFlowLayout toolFlow =
                new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(6), ui.dp(6));
        Button exportTxtBtn = ui.pillChip(MessengerI18n.t("Xuất TXT", "Export TXT"), false);
        Button exportJsonBtn = ui.pillChip(MessengerI18n.t("Xuất JSON", "Export JSON"), false);
        Button clearAllBtn = ui.pillChip(MessengerI18n.t("Xóa tất cả", "Clear all"), false);
        toolFlow.addView(exportTxtBtn);
        toolFlow.addView(exportJsonBtn);
        toolFlow.addView(clearAllBtn);
        ui.add(root, toolFlow, 8);

        // 6. Scrollable entries container
        ScrollView scroll = new ScrollView(activity);
        scroll.setFillViewport(true);
        final LinearLayout listContainer = ui.column();
        listContainer.setPadding(0, ui.dp(4), 0, ui.dp(24));
        scroll.addView(listContainer, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams scLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        scLp.topMargin = ui.dp(10);
        root.addView(scroll, scLp);

        final Runnable[] renderRef = new Runnable[1];
        renderRef[0] = () -> {
            if (activity.isFinishing() || activity.isDestroyed()) return;

            int total = MessengerRecalledVaultStore.getCount();
            long mediaBytes = MessengerRecalledVaultStore.getMediaTotalBytes();
            subtitleTv.setText(MessengerI18n.t(
                    total + " tin đã lưu · Bộ nhớ media " + formatBytes(mediaBytes) + " (chỉ lưu cục bộ)",
                    total + " saved · Media cache " + formatBytes(mediaBytes) + " (on-device only)"));

            // Status banner when feature is OFF
            statusBannerSlot.removeAllViews();
            if (!MessengerSettings.isActive(MessengerPatchFeature.RECALLED_MESSAGE_VAULT)) {
                LinearLayout banner = ui.card();
                banner.setPadding(ui.dp(14), ui.dp(12), ui.dp(14), ui.dp(12));
                ui.add(banner, ui.text(MessengerI18n.t(
                        "Tính năng Chống thu hồi tin nhắn đang tắt. Bật lên để tự giữ tin nhắn, ảnh, thoại và nhãn dán bị thu hồi.",
                        "Recalled Message Vault is currently OFF. Enable it to keep recalled messages, photos, voice notes, and stickers."),
                        12.5f, ui.warning, false), 0);
                Button enableNow = ui.tonalButton(MessengerI18n.t("Bật Chống thu hồi ngay", "Enable Recalled Vault now"));
                enableNow.setOnClickListener(v -> {
                    MessengerSettings.setFeatureEnabled(MessengerPatchFeature.RECALLED_MESSAGE_VAULT, true);
                    if (onFeatureToggled != null) onFeatureToggled.run();
                    renderRef[0].run();
                });
                ui.add(banner, enableNow, 8);
                statusBannerSlot.addView(banner);
            }

            // Category chips
            chipFlow.removeAllViews();
            String[][] cats = {
                    {MessengerRecalledVaultStore.CAT_ALL, MessengerI18n.t("Tất cả", "All")},
                    {MessengerRecalledVaultStore.CAT_TEXT, MessengerI18n.t("Văn bản", "Text")},
                    {MessengerRecalledVaultStore.CAT_PHOTO_VIDEO, MessengerI18n.t("Ảnh & Video", "Photo & Video")},
                    {MessengerRecalledVaultStore.CAT_VOICE, MessengerI18n.t("Ghi âm", "Voice")},
                    {MessengerRecalledVaultStore.CAT_STICKER_FILE, MessengerI18n.t("Sticker & Tệp", "Sticker & File")}
            };
            for (final String[] c : cats) {
                Button chip = ui.pillChip(c[1], c[0].equals(categoryHolder[0]));
                chip.setOnClickListener(v -> {
                    categoryHolder[0] = c[0];
                    renderRef[0].run();
                });
                chipFlow.addView(chip);
            }

            // Entries
            listContainer.removeAllViews();
            List<MessengerRecalledVaultStore.VaultEntry> entries =
                    MessengerRecalledVaultStore.listEntries(queryHolder[0], categoryHolder[0]);
            if (entries.isEmpty()) {
                LinearLayout emptyCard = ui.card();
                emptyCard.setPadding(ui.dp(18), ui.dp(24), ui.dp(18), ui.dp(24));
                emptyCard.setGravity(Gravity.CENTER_HORIZONTAL);
                TextView emptyTitle = ui.text(
                        queryHolder[0].isEmpty()
                                ? MessengerI18n.t("Chưa có tin nhắn thu hồi nào trong Kho", "No recalled messages captured yet")
                                : MessengerI18n.t("Không tìm thấy tin nhắn phù hợp", "No matching recalled messages"),
                        15f, ui.text, true);
                emptyTitle.setGravity(Gravity.CENTER);
                TextView emptySub = ui.text(
                        MessengerI18n.t(
                                "Khi ai đó thu hồi tin nhắn văn bản, ảnh, video, ghi âm hoặc nhãn dán, nội dung sẽ giữ lại ngay trong chat và xuất hiện tại đây.",
                                "Whenever someone unsends a text, photo, video, voice note, or sticker, it stays visible in-chat and appears here."),
                        12.5f, ui.muted, false);
                emptySub.setGravity(Gravity.CENTER);
                ui.add(emptyCard, emptyTitle, 0);
                ui.add(emptyCard, emptySub, 6);
                ui.add(listContainer, emptyCard, 4);
                return;
            }

            SimpleDateFormat fmt = new SimpleDateFormat("HH:mm · dd/MM/yyyy", Locale.getDefault());
            for (final MessengerRecalledVaultStore.VaultEntry entry : entries) {
                LinearLayout card = buildEntryCard(activity, ui, entry, fmt, activePlayer, playingKey, stopPlayer, renderRef[0]);
                ui.add(listContainer, card, 10);
            }
        };

        searchBox.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                queryHolder[0] = s != null ? s.toString() : "";
                renderRef[0].run();
            }
        });

        exportTxtBtn.setOnClickListener(v -> {
            String saved = MessengerRecalledVaultStore.exportVaultToDownloads(activity, false);
            Toast.makeText(activity, saved != null
                    ? MessengerI18n.t("Đã xuất TXT: " + saved, "Exported TXT: " + saved)
                    : MessengerI18n.t("Kho đang trống hoặc không thể xuất TXT.", "Vault is empty or TXT export failed."),
                    Toast.LENGTH_LONG).show();
        });

        exportJsonBtn.setOnClickListener(v -> {
            String saved = MessengerRecalledVaultStore.exportVaultToDownloads(activity, true);
            Toast.makeText(activity, saved != null
                    ? MessengerI18n.t("Đã xuất JSON: " + saved, "Exported JSON: " + saved)
                    : MessengerI18n.t("Kho đang trống hoặc không thể xuất JSON.", "Vault is empty or JSON export failed."),
                    Toast.LENGTH_LONG).show();
        });

        clearAllBtn.setOnClickListener(v -> {
            if (MessengerRecalledVaultStore.getCount() == 0) {
                Toast.makeText(activity, MessengerI18n.t("Kho đang trống.", "Vault is already empty."), Toast.LENGTH_SHORT).show();
                return;
            }
            new AlertDialog.Builder(activity,
                    ui.light ? android.R.style.Theme_Material_Light_Dialog_Alert : android.R.style.Theme_Material_Dialog_Alert)
                    .setTitle(MessengerI18n.t("Xóa toàn bộ Kho tin nhắn thu hồi?", "Clear entire Recalled Vault?"))
                    .setMessage(MessengerI18n.t(
                            "Thao tác này sẽ xóa toàn bộ lịch sử tin nhắn và media thu hồi đã lưu trên máy.",
                            "This permanently removes all saved recalled messages and archived media on this device."))
                    .setPositiveButton(MessengerI18n.t("Xóa sạch", "Clear all"), (d, w) -> {
                        stopPlayer.run();
                        MessengerRecalledVaultStore.clearAll();
                        renderRef[0].run();
                    })
                    .setNegativeButton(MessengerI18n.t("Hủy", "Cancel"), null)
                    .show();
        });

        renderRef[0].run();

        dialog.setContentView(root);
        Window w = dialog.getWindow();
        if (w != null) {
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            w.setBackgroundDrawable(new ColorDrawable(ui.background));
            w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            MessengerSettingsDialog.applySystemBars(w, ui);
        }
        dialog.show();
    }

    private static LinearLayout buildEntryCard(
            final Activity activity,
            final MessengerSettingsUi ui,
            final MessengerRecalledVaultStore.VaultEntry entry,
            final SimpleDateFormat fmt,
            final MediaPlayer[] activePlayer,
            final String[] playingKey,
            final Runnable stopPlayer,
            final Runnable onRefresh) {

        LinearLayout card = ui.card();
        card.setPadding(ui.dp(14), ui.dp(12), ui.dp(14), ui.dp(12));

        // Top meta row: sender + type badge + timestamp
        LinearLayout metaRow = ui.row();
        metaRow.setGravity(Gravity.CENTER_VERTICAL);
        String who = entry.isSelf
                ? MessengerI18n.t("Bạn (Tự thu hồi)", "You (Self-recalled)")
                : (entry.senderName.isEmpty() ? MessengerI18n.t("Người gửi", "Sender") : entry.senderName);
        TextView whoTv = ui.text(who, 14.5f, ui.text, true);
        metaRow.addView(whoTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView typePill = ui.text(localizedTypeLabel(entry.contentType), 11f, CRIMSON_BADGE, true);
        typePill.setPadding(ui.dp(8), ui.dp(3), ui.dp(8), ui.dp(3));
        typePill.setBackground(ui.shape(MessengerSettingsUi.withAlpha(CRIMSON_BADGE, ui.light ? 0x18 : 0x28), 0, 10));
        metaRow.addView(typePill);
        ui.add(card, metaRow, 0);

        long ts = entry.recalledTimestampMs > 0L ? entry.recalledTimestampMs : entry.sentTimestampMs;
        if (ts > 0L) {
            ui.add(card, ui.text(
                    MessengerI18n.t("Đã thu hồi lúc ", "Recalled at ") + fmt.format(new Date(ts)),
                    11.5f, ui.muted, false), 3);
        }

        // Body text / caption
        String bodyText = entry.displayPreview();
        TextView bodyTv = ui.text(bodyText, 14f, ui.text, false);
        bodyTv.setPadding(0, ui.dp(6), 0, ui.dp(4));
        ui.add(card, bodyTv, 2);

        // Archived media preview or audio playback
        final File archivedFile = !entry.archivedPath.isEmpty() ? new File(entry.archivedPath) : null;
        final boolean hasFile = archivedFile != null && archivedFile.isFile() && archivedFile.length() > 0L;

        if (hasFile && (MessengerRecalledVaultStore.TYPE_PHOTO.equals(entry.contentType)
                || MessengerRecalledVaultStore.TYPE_STICKER.equals(entry.contentType))) {
            Bitmap thumb = decodeSampledBitmap(archivedFile, ui.dp(240), ui.dp(180));
            if (thumb != null) {
                ImageView iv = new ImageView(activity);
                iv.setImageBitmap(thumb);
                iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                iv.setAdjustViewBounds(true);
                iv.setMaxHeight(ui.dp(180));
                iv.setOnClickListener(v -> showImageZoomDialog(activity, ui, archivedFile));
                LinearLayout.LayoutParams ivLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                ivLp.topMargin = ui.dp(6);
                card.addView(iv, ivLp);
            }
        }

        if (hasFile && MessengerRecalledVaultStore.TYPE_VIDEO.equals(entry.contentType)) {
            File thumbFile = MessengerRecalledMessageKeeper.ensureVideoThumbnailFile(archivedFile);
            Bitmap vThumb = thumbFile != null ? decodeSampledBitmap(thumbFile, ui.dp(260), ui.dp(190)) : null;
            if (vThumb != null) {
                FrameLayout previewBox = new FrameLayout(activity);
                ImageView iv = new ImageView(activity);
                iv.setImageBitmap(vThumb);
                iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                iv.setAdjustViewBounds(true);
                iv.setMaxHeight(ui.dp(190));
                previewBox.addView(iv, new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

                TextView playOverlay = ui.text("▶", 24f, 0xFFFFFFFF, true);
                playOverlay.setGravity(Gravity.CENTER);
                playOverlay.setBackground(ui.shape(0xAA000000, 0x66FFFFFF, 28));
                FrameLayout.LayoutParams pLp = new FrameLayout.LayoutParams(ui.dp(56), ui.dp(56), Gravity.CENTER);
                previewBox.addView(playOverlay, pLp);

                previewBox.setOnClickListener(v -> {
                    stopPlayer.run();
                    showVideoPlayerDialog(activity, ui, archivedFile);
                });
                LinearLayout.LayoutParams boxLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                boxLp.topMargin = ui.dp(6);
                card.addView(previewBox, boxLp);
            }
            String dur = MessengerRecalledVaultStore.formatDuration(entry.durationMs);
            String watchLabel = dur.isEmpty()
                    ? MessengerI18n.t("▶ Xem video đã thu hồi", "▶ Watch recalled video")
                    : MessengerI18n.t("▶ Xem video (" + dur + ")", "▶ Watch video (" + dur + ")");
            Button watchBtn = ui.tonalButton(watchLabel);
            watchBtn.setOnClickListener(v -> {
                stopPlayer.run();
                showVideoPlayerDialog(activity, ui, archivedFile);
            });
            ui.add(card, watchBtn, 6);
        }

        if (hasFile && MessengerRecalledVaultStore.TYPE_AUDIO.equals(entry.contentType)) {
            final String pk = entry.primaryKey();
            final boolean isPlayingThis = pk.equals(playingKey[0]);
            String dur = MessengerRecalledVaultStore.formatDuration(entry.durationMs);
            String label = isPlayingThis
                    ? MessengerI18n.t("⏹ Dừng phát thoại", "⏹ Stop voice playback")
                    : MessengerI18n.t("▶ Nghe tin nhắn thoại" + (dur.isEmpty() ? "" : " (" + dur + ")"),
                            "▶ Play voice message" + (dur.isEmpty() ? "" : " (" + dur + ")"));
            Button playBtn = ui.tonalButton(label);
            playBtn.setOnClickListener(v -> {
                if (pk.equals(playingKey[0])) {
                    stopPlayer.run();
                    onRefresh.run();
                    return;
                }
                stopPlayer.run();
                try {
                    MediaPlayer mp = new MediaPlayer();
                    mp.setDataSource(archivedFile.getAbsolutePath());
                    mp.setOnCompletionListener(m -> {
                        stopPlayer.run();
                        onRefresh.run();
                    });
                    mp.prepare();
                    mp.start();
                    activePlayer[0] = mp;
                    playingKey[0] = pk;
                    onRefresh.run();
                } catch (Throwable t) {
                    stopPlayer.run();
                    Toast.makeText(activity, MessengerI18n.t(
                            "Không thể phát tệp âm thanh này.", "Could not play archived audio."), Toast.LENGTH_SHORT).show();
                }
            });
            ui.add(card, playBtn, 6);
        }

        // Action pills row: Copy / Save Media / Delete
        MessengerSettingsUi.WrapFlowLayout actions =
                new MessengerSettingsUi.WrapFlowLayout(activity, ui.dp(6), ui.dp(6));

        Button copyBtn = ui.pillChip(MessengerI18n.t("Sao chép", "Copy"), false);
        copyBtn.setOnClickListener(v -> {
            copySensitive(activity, bodyText);
            Toast.makeText(activity, MessengerI18n.t("Đã sao chép nội dung!", "Copied text!"), Toast.LENGTH_SHORT).show();
        });
        actions.addView(copyBtn);

        if (hasFile) {
            Button saveBtn = ui.pillChip(MessengerI18n.t("Lưu về máy", "Save to Downloads"), false);
            saveBtn.setOnClickListener(v -> {
                String saved = MessengerRecalledVaultStore.saveArchivedMediaToDownloads(activity, entry);
                Toast.makeText(activity, saved != null
                        ? MessengerI18n.t("Đã lưu: " + saved, "Saved: " + saved)
                        : MessengerI18n.t("Không thể lưu tệp media.", "Failed to save media."), Toast.LENGTH_LONG).show();
            });
            actions.addView(saveBtn);
        }

        Button delBtn = ui.pillChip(MessengerI18n.t("Xóa", "Delete"), false);
        delBtn.setOnClickListener(v -> {
            if (entry.primaryKey().equals(playingKey[0])) stopPlayer.run();
            MessengerRecalledVaultStore.deleteEntry(entry.primaryKey());
            onRefresh.run();
        });
        actions.addView(delBtn);

        ui.add(card, actions, 8);
        return card;
    }

    private static void showVideoPlayerDialog(final Activity activity, final MessengerSettingsUi ui, final File videoFile) {
        if (activity == null || videoFile == null || !videoFile.isFile()) return;
        try {
            final Dialog d = new Dialog(activity, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
            FrameLayout box = new FrameLayout(activity);
            box.setBackgroundColor(0xFF000000);

            final VideoView vv = new VideoView(activity);
            FrameLayout.LayoutParams vLp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT, Gravity.CENTER);
            box.addView(vv, vLp);

            MediaController mc = new MediaController(activity);
            mc.setAnchorView(vv);
            vv.setMediaController(mc);
            vv.setVideoPath(videoFile.getAbsolutePath());
            vv.setOnPreparedListener(mp -> {
                try {
                    mp.setLooping(true);
                    vv.start();
                } catch (Throwable ignored) {}
            });
            vv.setOnErrorListener((mp, what, extra) -> {
                Toast.makeText(activity, MessengerI18n.t(
                        "Không thể phát video này.", "Could not play archived video."), Toast.LENGTH_SHORT).show();
                return true;
            });

            FrameLayout closeBtn = ui.circleIconButton(
                    MessengerVectorIcons.CLOSE, 0xFFFFFFFF,
                    MessengerI18n.t("Đóng", "Close"),
                    v -> {
                        try { vv.stopPlayback(); } catch (Throwable ignored) {}
                        try { d.dismiss(); } catch (Throwable ignored) {}
                    });
            FrameLayout.LayoutParams cLp = new FrameLayout.LayoutParams(ui.dp(40), ui.dp(40), Gravity.TOP | Gravity.END);
            cLp.topMargin = ui.dp(20);
            cLp.rightMargin = ui.dp(16);
            box.addView(closeBtn, cLp);

            d.setOnDismissListener(dialog -> {
                try { vv.stopPlayback(); } catch (Throwable ignored) {}
            });
            d.setContentView(box);
            d.show();
        } catch (Throwable t) {
            Toast.makeText(activity, MessengerI18n.t(
                    "Không thể mở trình phát video.", "Could not open video player."), Toast.LENGTH_SHORT).show();
        }
    }

    private static void showImageZoomDialog(Activity activity, MessengerSettingsUi ui, File imgFile) {
        try {
            Bitmap full = decodeSampledBitmap(imgFile, 1440, 1440);
            if (full == null) return;
            Dialog d = new Dialog(activity, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
            FrameLayout box = new FrameLayout(activity);
            box.setBackgroundColor(0xF0000000);
            ImageView iv = new ImageView(activity);
            iv.setImageBitmap(full);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            iv.setOnClickListener(v -> d.dismiss());
            box.addView(iv, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            d.setContentView(box);
            d.show();
        } catch (Throwable ignored) {}
    }

    private static Bitmap decodeSampledBitmap(File file, int reqW, int reqH) {
        try {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(file.getAbsolutePath(), opts);
            int w = opts.outWidth;
            int h = opts.outHeight;
            if (w <= 0 || h <= 0) return null;
            int sample = 1;
            while ((w / sample) > reqW * 2 || (h / sample) > reqH * 2) {
                sample *= 2;
            }
            BitmapFactory.Options dec = new BitmapFactory.Options();
            dec.inSampleSize = sample;
            return BitmapFactory.decodeFile(file.getAbsolutePath(), dec);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void copySensitive(Context ctx, String text) {
        try {
            ClipboardManager cm = (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null) return;
            ClipData clip = ClipData.newPlainText("Messenger Aurora", text);
            if (Build.VERSION.SDK_INT >= 33) {
                PersistableBundle extras = new PersistableBundle();
                extras.putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true);
                clip.getDescription().setExtras(extras);
            }
            cm.setPrimaryClip(clip);
        } catch (Throwable ignored) {}
    }

    private static String localizedTypeLabel(String type) {
        if (MessengerRecalledVaultStore.TYPE_TEXT.equals(type)) return MessengerI18n.t("Văn bản", "Text");
        if (MessengerRecalledVaultStore.TYPE_PHOTO.equals(type)) return MessengerI18n.t("Hình ảnh", "Photo");
        if (MessengerRecalledVaultStore.TYPE_VIDEO.equals(type)) return MessengerI18n.t("Video", "Video");
        if (MessengerRecalledVaultStore.TYPE_AUDIO.equals(type)) return MessengerI18n.t("Ghi âm", "Voice");
        if (MessengerRecalledVaultStore.TYPE_STICKER.equals(type)) return MessengerI18n.t("Nhãn dán", "Sticker");
        if (MessengerRecalledVaultStore.TYPE_FILE.equals(type)) return MessengerI18n.t("Tệp", "File");
        if (MessengerRecalledVaultStore.TYPE_LINK.equals(type)) return MessengerI18n.t("Liên kết", "Link");
        return MessengerI18n.t("Tin nhắn", "Message");
    }

    private static String formatBytes(long bytes) {
        if (bytes < 1024L) return bytes + " B";
        if (bytes < 1024L * 1024L) return String.format(Locale.US, "%.1f KB", bytes / 1024.0);
        return String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0));
    }
}
