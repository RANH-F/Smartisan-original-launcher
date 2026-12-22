package com.smartisanos.launcher.theme;

import android.app.Activity;
import android.app.Dialog;
import android.app.DownloadManager;
import android.content.res.Resources;
import android.graphics.Typeface;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import static com.smartisanos.launcher.theme.MaintainedLauncherSettingsHost.*;

/**
 * Nut Pro 3 standalone Check Update / Changelog / Download Status page and shared
 * APK download progress presenter.
 *
 * <p>Network policy, release verification, SHA-256 checks, DownloadManager monitoring,
 * and installer handoff remain owned by {@link MaintainedLauncherSettingsHost}.</p>
 */
final class UpdateSettingsPage {
    private UpdateSettingsPage() {}

    static final class UpdateDownloadProgress {
        Dialog dialog;
        TextView message;
        ProgressBar progress;
        Runnable onFinished;
    }

    static final class CheckOutcome {
        final String statusTitle;
        final String statusDetail;
        final String changelog;
        final boolean updateAvailable;
        final String apkUrl;
        final String apkName;
        final String tag;
        final String sha256;
        final CachedUpdateDownload cached;

        CheckOutcome(String statusTitle, String statusDetail, String changelog,
                     boolean updateAvailable, String apkUrl, String apkName,
                     String tag, String sha256, CachedUpdateDownload cached) {
            this.statusTitle = statusTitle;
            this.statusDetail = statusDetail;
            this.changelog = changelog;
            this.updateAvailable = updateAvailable;
            this.apkUrl = apkUrl;
            this.apkName = apkName;
            this.tag = tag;
            this.sha256 = sha256;
            this.cached = cached;
        }
    }

    interface CheckCallback {
        void onOutcome(CheckOutcome outcome);
    }

    static void show(final Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        try {
            SettingsResourceContext peek = createSettingsContext(activity);
            final Resources res = peek.getResources();
            final String titleText = getString(res, "check_update_title", "检查更新");
            final SettingsSubpageBuilder.Shell shell = SettingsSubpageBuilder.createShell(
                    activity, titleText, "UPDATE_CHECK", backToMainAction(activity));

            // Top summary card
            LinearLayout statusCard = new LinearLayout(shell.context);
            statusCard.setOrientation(LinearLayout.VERTICAL);
            setBackground(statusCard, shell.resources, "selector_setting_sub_item_bg_single");
            statusCard.setPadding(dp(shell.context, 30), dp(shell.context, 18),
                    dp(shell.context, 30), dp(shell.context, 18));

            TextView versionRow = new TextView(shell.context);
            versionRow.setText(getFormattedString(shell.resources, "update_current_version_format",
                    "当前版本：%1$s", appVersion(activity)));
            versionRow.setTextSize(13.5f);
            versionRow.setTextColor(0x80000000);
            statusCard.addView(versionRow, new LinearLayout.LayoutParams(-1, -2));

            final TextView statusTitle = new TextView(shell.context);
            statusTitle.setTextSize(17f);
            statusTitle.setTypeface(Typeface.DEFAULT_BOLD);
            statusTitle.setTextColor(0xcc000000);
            LinearLayout.LayoutParams stLp = new LinearLayout.LayoutParams(-1, -2);
            stLp.topMargin = dp(shell.context, 8);
            statusCard.addView(statusTitle, stLp);

            final TextView statusDetail = new TextView(shell.context);
            statusDetail.setTextSize(13.5f);
            statusDetail.setTextColor(0x80000000);
            statusDetail.setLineSpacing(dp(shell.context, 3), 1.05f);
            LinearLayout.LayoutParams sdLp = new LinearLayout.LayoutParams(-1, -2);
            sdLp.topMargin = dp(shell.context, 6);
            statusCard.addView(statusDetail, sdLp);

            final ProgressBar inlineProgress = new ProgressBar(
                    shell.context, null, android.R.attr.progressBarStyleHorizontal);
            inlineProgress.setIndeterminate(true);
            inlineProgress.setMax(100);
            inlineProgress.setVisibility(View.GONE);
            LinearLayout.LayoutParams pgLp = new LinearLayout.LayoutParams(-1, dp(shell.context, 8));
            pgLp.topMargin = dp(shell.context, 14);
            statusCard.addView(inlineProgress, pgLp);

            shell.content.addView(statusCard, new LinearLayout.LayoutParams(-1, -2));

            // Dynamic changelog box (shown only when release has changelog)
            final LinearLayout changelogBox = new LinearLayout(shell.context);
            changelogBox.setOrientation(LinearLayout.VERTICAL);
            changelogBox.setClipChildren(false);
            changelogBox.setClipToPadding(false);
            changelogBox.setVisibility(View.GONE);
            LinearLayout.LayoutParams clBoxLp = new LinearLayout.LayoutParams(-1, -2);
            clBoxLp.topMargin = dp(shell.context, 14);
            shell.content.addView(changelogBox, clBoxLp);

            TextView clHeader = new TextView(shell.context);
            clHeader.setText("更新内容");
            clHeader.setTextSize(13.5f);
            clHeader.setTypeface(Typeface.DEFAULT_BOLD);
            clHeader.setTextColor(0x80000000);
            LinearLayout.LayoutParams clhLp = new LinearLayout.LayoutParams(-1, -2);
            clhLp.leftMargin = dp(shell.context, 30);
            clhLp.bottomMargin = dp(shell.context, 6);
            changelogBox.addView(clHeader, clhLp);

            LinearLayout clCard = new LinearLayout(shell.context);
            clCard.setOrientation(LinearLayout.VERTICAL);
            setBackground(clCard, shell.resources, "selector_setting_sub_item_bg_single");
            clCard.setPadding(dp(shell.context, 30), dp(shell.context, 16),
                    dp(shell.context, 30), dp(shell.context, 16));
            final TextView clText = new TextView(shell.context);
            clText.setTextSize(14f);
            clText.setTextColor(0xb3000000);
            clText.setLineSpacing(dp(shell.context, 4), 1.08f);
            clCard.addView(clText, new LinearLayout.LayoutParams(-1, -2));
            changelogBox.addView(clCard, new LinearLayout.LayoutParams(-1, -2));

            // Action row card
            final RelativeLayout actionRow = new RelativeLayout(shell.context);
            setBackground(actionRow, shell.resources, "selector_setting_sub_item_bg_single");
            actionRow.setMinimumHeight(dp(shell.context, 60));
            actionRow.setClickable(true);
            actionRow.setFocusable(true);
            final TextView actionLabel = new TextView(shell.context);
            actionLabel.setTextSize(17f);
            actionLabel.setTextColor(0xff5f8fe9);
            actionLabel.setGravity(Gravity.CENTER);
            RelativeLayout.LayoutParams alLp = new RelativeLayout.LayoutParams(-1, -2);
            alLp.addRule(RelativeLayout.CENTER_IN_PARENT);
            actionRow.addView(actionLabel, alLp);
            LinearLayout.LayoutParams actLp = new LinearLayout.LayoutParams(-1, -2);
            actLp.topMargin = dp(shell.context, 14);
            shell.content.addView(actionRow, actLp);

            final int[] pageGen = {0};
            final boolean[] downloading = {false};
            final Runnable[] startCheckRef = {null};

            startCheckRef[0] = new Runnable() {
                public void run() {
                    if (activity.isFinishing() || activity.isDestroyed()) return;
                    downloading[0] = false;
                    inlineProgress.setVisibility(View.GONE);
                    changelogBox.setVisibility(View.GONE);
                    if (!LauncherNetworkPolicy.isEnabled()) {
                        statusTitle.setText("桌面联网已关闭");
                        statusDetail.setText(getString(shell.resources, "launcher_network_required",
                                "请在「强迫症选项」中开启桌面联网后再检查更新。"));
                        actionLabel.setText("重新检查");
                        actionRow.setEnabled(true);
                        actionRow.setAlpha(1f);
                        actionRow.setOnClickListener(new View.OnClickListener() {
                            public void onClick(View v) {
                                if (!requireLauncherNetwork(activity)) return;
                                startCheckRef[0].run();
                            }
                        });
                        return;
                    }
                    final int token = ++pageGen[0];
                    statusTitle.setText(getString(shell.resources, "update_checking", "正在检查更新…"));
                    statusDetail.setText("正在连接更新服务器…");
                    actionLabel.setText("正在检查…");
                    actionRow.setEnabled(false);
                    actionRow.setAlpha(0.55f);
                    actionRow.setOnClickListener(null);

                    requestInteractiveUpdateCheck(activity, shell.resources, new CheckCallback() {
                        @Override
                        public void onOutcome(final CheckOutcome outcome) {
                            if (activity.isFinishing() || activity.isDestroyed()
                                    || !shell.root.isAttachedToWindow() || pageGen[0] != token) {
                                return;
                            }
                            statusTitle.setText(outcome.statusTitle);
                            statusDetail.setText(outcome.statusDetail);
                            if (!TextUtils.isEmpty(outcome.changelog)) {
                                clText.setText(outcome.changelog);
                                changelogBox.setVisibility(View.VISIBLE);
                            } else {
                                changelogBox.setVisibility(View.GONE);
                            }
                            actionRow.setEnabled(true);
                            actionRow.setAlpha(1f);

                            if (!outcome.updateAvailable) {
                                actionLabel.setText("重新检查");
                                actionRow.setOnClickListener(new View.OnClickListener() {
                                    public void onClick(View v) { startCheckRef[0].run(); }
                                });
                                return;
                            }

                            final CachedUpdateDownload cached = outcome.cached;
                            if (cached != null && cached.status == DownloadManager.STATUS_SUCCESSFUL) {
                                actionLabel.setText(getString(shell.resources,
                                        "launcher_update_install_action", "立即安装"));
                                actionRow.setOnClickListener(new View.OnClickListener() {
                                    public void onClick(View v) {
                                        installVerifiedUpdateApk(activity, cached.downloadId);
                                    }
                                });
                            } else if (cached != null && (cached.status == DownloadManager.STATUS_RUNNING
                                    || cached.status == DownloadManager.STATUS_PENDING)) {
                                actionLabel.setText(getString(shell.resources,
                                        "update_downloading", "后台下载中"));
                                actionRow.setOnClickListener(new View.OnClickListener() {
                                    public void onClick(View v) {
                                        SmartisanToast.show(activity, getString(shell.resources,
                                                "update_download_in_background",
                                                "更新包正在后台下载，请稍后安装"),
                                                Toast.LENGTH_SHORT);
                                    }
                                });
                            } else {
                                actionLabel.setText(getString(shell.resources,
                                        "launcher_update_download_action", "下载更新"));
                                actionRow.setOnClickListener(new View.OnClickListener() {
                                    public void onClick(View v) {
                                        if (downloading[0]) return;
                                        downloading[0] = true;
                                        inlineProgress.setIndeterminate(true);
                                        inlineProgress.setVisibility(View.VISIBLE);
                                        statusDetail.setText("正在下载更新包...");
                                        actionLabel.setText("后台下载");
                                        actionRow.setOnClickListener(new View.OnClickListener() {
                                            public void onClick(View btn) {
                                                backToMainAction(activity).run();
                                            }
                                        });
                                        UpdateDownloadProgress ui = new UpdateDownloadProgress();
                                        ui.message = statusDetail;
                                        ui.progress = inlineProgress;
                                        ui.onFinished = new Runnable() {
                                            public void run() {
                                                downloading[0] = false;
                                                inlineProgress.setVisibility(View.GONE);
                                                if (!activity.isFinishing()
                                                        && shell.root.isAttachedToWindow()) {
                                                    actionLabel.setText("重新检查");
                                                    actionRow.setOnClickListener(new View.OnClickListener() {
                                                        public void onClick(View btn) {
                                                            startCheckRef[0].run();
                                                        }
                                                    });
                                                }
                                            }
                                        };
                                        downloadUpdateApk(activity, outcome.apkUrl, outcome.apkName,
                                                outcome.tag, outcome.sha256, ui);
                                    }
                                });
                            }
                        }
                    });
                }
            };

            setSettingsContentView(activity, shell.context, shell.resources, shell.root, true);
            shell.root.post(startCheckRef[0]);
        } catch (Throwable t) {
            showFailure(activity, t);
        }
    }

    static UpdateDownloadProgress showApkDownloadProgress(Activity activity, String title,
                                                          String initialMessage) {
        final UpdateDownloadProgress ui = new UpdateDownloadProgress();
        try {
            final Dialog dialog = new Dialog(activity);
            LinearLayout root = new LinearLayout(activity);
            prepareSmartisanDialogRoot(activity, root);

            TextView titleView = smartisanDialogTitle(activity, title);
            root.addView(titleView, new LinearLayout.LayoutParams(-1, dp(activity, 53)));
            root.addView(smartisanDivider(activity), new LinearLayout.LayoutParams(-1, 1));

            int padding = dp(activity, 26);
            LinearLayout content = new LinearLayout(activity);
            content.setOrientation(LinearLayout.VERTICAL);
            content.setPadding(padding, dp(activity, 20), padding, dp(activity, 20));

            TextView message = new TextView(activity);
            message.setText(initialMessage);
            message.setTextSize(14);
            message.setTextColor(0xff666666);
            message.setGravity(Gravity.LEFT | Gravity.CENTER_VERTICAL);
            content.addView(message, new LinearLayout.LayoutParams(-1, -2));

            ProgressBar progress = new ProgressBar(activity, null,
                    android.R.attr.progressBarStyleHorizontal);
            progress.setIndeterminate(true);
            progress.setMax(100);
            LinearLayout.LayoutParams progressLp = new LinearLayout.LayoutParams(-1, dp(activity, 8));
            progressLp.topMargin = dp(activity, 18);
            content.addView(progress, progressLp);
            root.addView(content, new LinearLayout.LayoutParams(-1, -2));
            root.addView(smartisanDivider(activity), new LinearLayout.LayoutParams(-1, 1));

            TextView backgroundButton = smartisanDialogActionButton(activity, "后台下载", false, 0);
            backgroundButton.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    dialog.dismiss();
                }
            });
            root.addView(backgroundButton, new LinearLayout.LayoutParams(-1, dp(activity, 47)));
            setSmartisanDialogContent(dialog, root);
            Window window = dialog.getWindow();
            if (window != null) window.setBackgroundDrawableResource(android.R.color.transparent);
            showDialogWithNavigation(dialog);
            Window shown = dialog.getWindow();
            if (shown != null) {
                int screenWidth = activity.getResources().getDisplayMetrics().widthPixels;
                shown.setLayout(Math.min(dp(activity, 380), screenWidth - dp(activity, 32)), -2);
            }
            ui.dialog = dialog;
            ui.message = message;
            ui.progress = progress;
        } catch (Throwable ignored) {
        }
        return ui;
    }

    static void updateProgressUi(UpdateDownloadProgress ui, String message, int percent) {
        if (ui == null || ui.message == null || ui.progress == null) return;
        try {
            ui.message.setText(message);
            if (percent >= 0) {
                ui.progress.setIndeterminate(false);
                ui.progress.setProgress(percent);
            } else {
                ui.progress.setIndeterminate(true);
            }
        } catch (Throwable ignored) {
        }
    }

    static void updateDownloadManagerProgressUi(UpdateDownloadProgress ui, int status,
                                                int downloaded, int total) {
        if (ui == null || ui.message == null || ui.progress == null) return;
        try {
            if (total > 0 && downloaded >= 0) {
                int percent = (int) Math.min(100, Math.max(0, (downloaded * 100L) / total));
                ui.progress.setIndeterminate(false);
                ui.progress.setProgress(percent);
                ui.message.setText("正在下载更新包... " + percent + "%");
            } else {
                ui.progress.setIndeterminate(status == DownloadManager.STATUS_RUNNING
                        || status == DownloadManager.STATUS_PENDING);
                ui.message.setText(status == DownloadManager.STATUS_PENDING
                        ? "等待开始下载..."
                        : "正在下载更新包...");
            }
        } catch (Throwable ignored) {
        }
    }

    static void dismissProgress(UpdateDownloadProgress ui) {
        if (ui == null) return;
        try {
            if (ui.dialog != null && ui.dialog.isShowing()) {
                ui.dialog.dismiss();
            }
        } catch (Throwable ignored) {
        }
        if (ui.onFinished != null) {
            try {
                ui.onFinished.run();
            } catch (Throwable ignored) {
            }
        }
    }
}
