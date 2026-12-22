package com.smartisanos.launcher.theme;

import android.app.Activity;
import android.content.res.Resources;
import android.view.View;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import static com.smartisanos.launcher.theme.MaintainedLauncherSettingsHost.*;

final class ThemeSettingsPage {
    private ThemeSettingsPage() {}

    static void showThemePage(final Activity activity, final int restoreScrollY, boolean forward) {
        logOperation(activity, "PAGE", "show_theme, restoreScrollY=" + restoreScrollY);
        try {
            tuneWindow(activity);
            final SettingsResourceContext context = createSettingsContext(activity);
            final Resources resources = context.getResources();
            final View root = inflate(activity, context, "theme_preview_gridview");
            bindBackTitle(activity, resources, root, "view_title", getString(resources, "launcher_theme_text", "桌面主题"),
                    "THEME_LIST", new Runnable() { public void run() { stopThemePagePolling(); show(activity, settingsPageScroll("MAIN"), true); } });
            final GridView installed = asGrid(find(resources, root, "installed_list"));
            if (installed != null) {
                installed.setSelector(android.R.color.transparent);
                installed.setNumColumns(2);
                installed.setVerticalSpacing(0);
            }
            final GridView notInstalled = asGrid(find(resources, root, "not_installed_list"));
            if (notInstalled != null) {
                notInstalled.setSelector(android.R.color.transparent);
                notInstalled.setNumColumns(2);
                notInstalled.setVerticalSpacing(0);
            }
            stopThemePagePolling();
            tuneScrollBars(root);
            // Follow the maintained ThemeChooserActivity ordering: attach the adapters and
            // begin preview work immediately.  setSettingsContentView() waits for this root's
            // first layout while it is off-screen, then starts the slide.
            bindThemeGridContent(activity, context, resources, root, installed, notInstalled,
                    restoreScrollY);
            setSettingsContentView(activity, context, resources, root, forward);
        } catch (Throwable t) {
            showFailure(activity, t);
        }
    }

    static void showThemeItemPage(final Activity activity, final ThemeEntry initialEntry) {
        try {
            tuneWindow(activity);
            final SettingsResourceContext context = createSettingsContext(activity);
            final Resources resources = context.getResources();
            View root = inflate(activity, context, "activity_theme_item");
            markSettingsPage(root, "THEME_DETAIL");

            final ThemeEntry[] entries = allThemeEntries();
            final int[] selected = new int[]{Math.max(0, indexOf(entries, initialEntry))};
            final ImageView previewImg = (ImageView) find(resources, root, "theme_preview_img_large");
            final TextView btnOk = (TextView) find(resources, root, "btn_ok");
            final View btnDownload = find(resources, root, "btn_download");
            final View statusIcon = find(resources, root, "status_icon_view");
            final LinearLayout dots = (LinearLayout) find(resources, root, "horizontal_linear_layout");

            registerSettingsBackActionPublic(activity, "THEME_DETAIL", new Runnable() {
                public void run() { showThemePage(activity, currentThemePageScrollY(), false); }
            });
            TextView btnBack = (TextView) find(resources, root, "btn_back");
            if (btnBack != null) btnBack.setOnClickListener(settingsTitleBackClick(activity, "THEME_DETAIL"));
            if (statusIcon != null) {
                statusIcon.setVisibility(View.GONE);
            }
            if (dots != null) {
                bindThemeDots(activity, context, resources, dots, entries, selected, previewImg, btnOk, btnDownload, statusIcon);
            }
            updateThemeDetail(activity, resources, entries[selected[0]], previewImg, btnOk, btnDownload, statusIcon);

            tuneScrollBars(root);
            setSettingsContentView(activity, context, resources, root, true);
            fitThemeDetailPreview(activity, resources, root);
            centerThemeDetailPreview(resources, root);
        } catch (Throwable t) {
            showFailure(activity, t);
        }
    }
}
