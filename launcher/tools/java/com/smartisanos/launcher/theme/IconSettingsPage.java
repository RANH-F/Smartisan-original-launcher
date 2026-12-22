package com.smartisanos.launcher.theme;

import android.app.Activity;
import android.content.Context;
import android.content.res.Resources;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.smartisanos.home.settings.SettingItemSwitch;
import com.smartisanos.home.settings.icons.AppIconSearchIndex;
import com.smartisanos.home.settings.icons.IconPackManager;
import com.smartisanos.home.settings.icons.IconSourceManager;
import com.smartisanos.launcher.quicksearch.ui.OriginalQuickSearchResources;
import com.smartisanos.launcher.quicksearch.ui.OriginalSearchBarCompat;
import com.smartisanos.launcher.reload.LauncherColdReloadCoordinator;

import java.util.ArrayList;
import java.util.List;

import static com.smartisanos.launcher.theme.MaintainedLauncherSettingsHost.*;

/**
 * Display presentation for the App Icons secondary page, its level-3 option pages
 * (filter, global icon style, default icon shape, desktop icon size, desktop text size),
 * and the Profile Apps secondary page.
 */
final class IconSettingsPage {
    private IconSettingsPage() {}

    static void bindIconList(Activity activity, boolean forward) throws Exception {
        tuneWindow(activity);
        SettingsResourceContext context = createSettingsContext(activity);
        Resources resources = context.getResources();
        View root = inflate(activity, context, "app_icon_settings_layout");
        bindBackTitle(activity, resources, root, "view_title",
                getString(resources, "icon_setting_text", "应用图标"),
                "ICON_LIST", backToMainAction(activity));
        root.setFocusableInTouchMode(true);
        root.requestFocus();
        ListView list = asList(find(resources, root, "icons_list_view"));
        if (list != null) {
            bindIconListContent(activity, context, resources, list);
        }
        tuneScrollBars(root);
        setSettingsContentView(activity, context, resources, root, forward);
        hideInputMethod(activity, root);
    }

    static void bindIconListContent(final Activity activity, final SettingsResourceContext context,
                                    final Resources resources, final ListView list) {
        final int generation = nextIconPageLoadGeneration();
        list.setDivider(null);
        list.setItemsCanFocus(true);
        list.setDividerHeight(0);
        list.setVerticalScrollBarEnabled(false);
        list.setOverScrollMode(View.OVER_SCROLL_ALWAYS);

        final LinearLayout header = (LinearLayout) buildIconPageHeader(activity, context, resources);
        final OriginalSearchBarCompat search = new OriginalSearchBarCompat(
                OriginalQuickSearchResources.create(activity));
        search.setSettingsPresentation(resources.getDrawable(resources.getIdentifier(
                "sub_item_back_ground_single", "drawable", SETTINGS_PKG)));
        search.setSettingsSearchIcon(safeDrawable(resources, drawable(resources, "zz_pro3_main_search")));
        search.getEditText().setHint("搜索应用");
        search.getEditText().setContentDescription("搜索应用");

        // Keep the shared choice-page layout untouched; only APP_ICON_LIST gets a fixed bar.
        // Never disable clipping on the page root so the scrolling ListView cannot draw over
        // the fixed search bar or Title bar.
        final RelativeLayout page = (RelativeLayout) list.getParent();
        RelativeLayout.LayoutParams listParams = (RelativeLayout.LayoutParams) list.getLayoutParams();
        FrameLayout searchHost = search.createSettingsHost(context);
        searchHost.setId(View.generateViewId());
        RelativeLayout.LayoutParams hostParams = new RelativeLayout.LayoutParams(-1, -2);
        hostParams.addRule(RelativeLayout.BELOW, listParams.getRules()[RelativeLayout.BELOW]);
        page.addView(searchHost, page.indexOfChild(list), hostParams);
        listParams.addRule(RelativeLayout.BELOW, searchHost.getId());
        list.setLayoutParams(listParams);

        // Retain one ListView header slot so adapter/preview positions keep their contract.
        FrameLayout headerSlot = new FrameLayout(context);
        headerSlot.setLayoutParams(new AbsListView.LayoutParams(-1, -2));
        headerSlot.setClipChildren(false);
        headerSlot.setClipToPadding(false);
        LinearLayout headerContent = new LinearLayout(context);
        headerContent.setOrientation(LinearLayout.VERTICAL);
        headerContent.setClipChildren(false);
        headerContent.setClipToPadding(false);
        LinearLayout.LayoutParams headerLp = new LinearLayout.LayoutParams(-1, -2);
        headerLp.topMargin = dp(context, 2);
        headerContent.addView(header, headerLp);
        headerContent.addView(buildAppIconFilterBar(activity, context, resources),
                new LinearLayout.LayoutParams(-1, -2));
        headerSlot.addView(headerContent, new FrameLayout.LayoutParams(-1, -2));
        list.setTag(search.getEditText());

        search.setCancelListener(new View.OnClickListener() {
            public void onClick(View view) {
                search.getEditText().setText("");
                search.getEditText().clearFocus();
                page.requestFocus();
                hideInputMethod(activity, search);
            }
        });
        search.getEditText().setOnFocusChangeListener(new View.OnFocusChangeListener() {
            public void onFocusChange(View view, boolean focused) {
                boolean querying = AppIconSearchIndex.normalize(
                        search.getEditText().getText().toString()).length() > 0;
                header.setVisibility(querying ? View.GONE : View.VISIBLE);
                if (focused) list.setSelection(querying ? 0 : 1);
            }
        });
        search.setBackListener(new com.smartisanos.launcher.quicksearch.ui.OriginalSearchEditTextCompat.BackListener() {
            public void onSearchBack() {
                search.getEditText().clearFocus();
                page.requestFocus();
                hideInputMethod(activity, search);
            }
        });
        search.getEditText().addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence value, int start, int count, int after) {}
            public void afterTextChanged(Editable value) {}
            public void onTextChanged(CharSequence value, int start, int before, int count) {
                applyIconListSearchQuery(list, value.toString());
                boolean querying = AppIconSearchIndex.normalize(value.toString()).length() > 0;
                header.setVisibility(querying ? View.GONE : View.VISIBLE);
                list.setSelection(!querying && search.getEditText().hasFocus() ? 1 : 0);
            }
        });
        list.addHeaderView(headerSlot, null, false);

        final LinearLayout footer = new LinearLayout(context);
        footer.setOrientation(LinearLayout.VERTICAL);
        final TextView loading = text(context, "正在加载应用图标...", 14, 0xff9d9fa6, false);
        loading.setGravity(Gravity.CENTER);
        footer.addView(loading, new LinearLayout.LayoutParams(-1, dp(context, 88)));
        list.addFooterView(footer, null, false);

        final int restoreY = currentRestoreIconPageScrollY();
        if (renderCachedIconPageIfAvailable(generation, activity, context, resources, list, footer, restoreY)) {
            return;
        }
        list.setAdapter(new BaseAdapter() {
            public int getCount() { return 0; }
            public Object getItem(int position) { return null; }
            public long getItemId(int position) { return position; }
            public View getView(int position, View convertView, ViewGroup parent) { return new View(parent.getContext()); }
        });
        list.post(new Runnable() {
            public void run() {
                loadIconPageDataAsync(generation, activity, context, resources, list, footer, false, restoreY);
            }
        });
    }

    private static View buildIconPageHeader(final Activity activity, SettingsResourceContext context,
                                            Resources resources) {
        LinearLayout root = new LinearLayout(context);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setClipChildren(false);
        root.setClipToPadding(false);
        root.setLayoutParams(new AbsListView.LayoutParams(-1, -2));

        root.addView(SettingsSubpageBuilder.createActionRow(context, resources,
                getString(resources, "icon_style_title", "图标样式"),
                iconSourceSubtitle(activity),
                "selector_setting_sub_item_bg_top",
                new View.OnClickListener() {
                    public void onClick(View v) { showGlobalIconSourcePage(activity); }
                }, true, TAG_ICON_PACK_SUBTITLE),
                new LinearLayout.LayoutParams(-1, -2));

        root.addView(SettingsSubpageBuilder.createActionRow(context, resources,
                getString(resources, "default_icon_shape_title", "默认应用图标框"),
                defaultIconShapeSubtitle(activity),
                "selector_setting_sub_item_bg_middle",
                new View.OnClickListener() {
                    public void onClick(View v) { showDefaultIconShapePage(activity); }
                }, true, null),
                new LinearLayout.LayoutParams(-1, -2));

        root.addView(SettingsSubpageBuilder.createActionRow(context, resources,
                getString(resources, "desktop_icon_size_title", "桌面图标调整"),
                iconSizeSubtitle(activity),
                "selector_setting_sub_item_bg_middle",
                new View.OnClickListener() {
                    public void onClick(View v) { showIconSizePage(activity); }
                }, true, TAG_ICON_SIZE_SUBTITLE),
                new LinearLayout.LayoutParams(-1, -2));

        root.addView(SettingsSubpageBuilder.createActionRow(context, resources,
                getString(resources, "desktop_text_size_title", "桌面文字调整"),
                desktopTextSizeSubtitle(activity),
                "selector_setting_sub_item_bg_middle",
                new View.OnClickListener() {
                    public void onClick(View v) { showDesktopTextSizePage(activity); }
                }, true, TAG_DESKTOP_TEXT_SIZE_SUBTITLE),
                new LinearLayout.LayoutParams(-1, -2));

        final SettingItemSwitch illumination = new SettingItemSwitch(context);
        illumination.setTitle(getString(resources, "icon_illumination_title", "图标感应光影"));
        illumination.setChecked(IconIlluminationCompat.enabled(activity));
        setBackground(illumination, resources, "selector_setting_sub_item_bg_bottom");
        bindSwitchControlOnly(illumination, new View.OnClickListener() {
            public void onClick(View view) { toggleIconIllumination(activity, illumination); }
        });
        root.addView(illumination, new LinearLayout.LayoutParams(-1, -2));

        com.smartisanos.home.widget.sys.TipsView tips =
                new com.smartisanos.home.widget.sys.TipsView(context);
        tips.setText(getString(resources, "icon_illumination_summary",
                "开启后，桌面图标的投影会跟随当前环境的天气、光照情况以及手机握持视角动态变化。开启此功能会增加桌面耗电"));
        LinearLayout.LayoutParams tipsLp = new LinearLayout.LayoutParams(-1, -2);
        tipsLp.topMargin = dp(context, 6);
        root.addView(tips, tipsLp);
        return root;
    }

    private static View buildAppIconFilterBar(final Activity activity, final Context context,
                                              final Resources resources) {
        final String[] labels = appIconFilterLabels(context);
        int current = Math.max(0, Math.min(sAppIconFilter, labels.length - 1));
        LinearLayout wrapper = new LinearLayout(context);
        wrapper.setOrientation(LinearLayout.VERTICAL);
        wrapper.setClipChildren(false);
        wrapper.setClipToPadding(false);
        int gap = settingDimen(resources, "settings_item_top_bottom_margin", dp(context, 14));
        wrapper.setPadding(0, gap, 0, dp(context, 10));

        RelativeLayout row = SettingsSubpageBuilder.createActionRow(context, resources,
                getString(resources, "icon_filter_title", "筛选应用"),
                labels[current],
                "selector_setting_sub_item_bg_single",
                new View.OnClickListener() {
                    public void onClick(View v) { showAppIconFilterPage(activity); }
                }, true, null);
        wrapper.addView(row, new LinearLayout.LayoutParams(-1, -2));
        return wrapper;
    }

    private static String[] appIconFilterLabels(Context context) {
        return new String[]{
                getString(context, "icon_filter_all", "全部应用"),
                getString(context, "icon_redrawn", "已重绘"),
                getString(context, "icon_original", "未重绘")
        };
    }

    static void showAppIconFilterPage(final Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        final int returnPos = currentIconListPosition(activity);
        final Resources resources = getMaintainedResources(activity);
        final String[] labels = appIconFilterLabels(activity);
        final int current = Math.max(0, Math.min(sAppIconFilter, labels.length - 1));
        final Runnable back = new Runnable() {
            public void run() { showIconPage(activity, Math.max(0, returnPos), false); }
        };
        SettingsSubpageBuilder.showSingleChoicePage(activity,
                getString(resources, "icon_filter_title", "筛选应用"),
                "APP_ICON_FILTER", labels, current, null, back,
                new SingleChoiceListener() {
                    public void onSelected(int which) {
                        if (which >= 0 && which < labels.length) {
                            sAppIconFilter = which;
                        }
                        showIconPage(activity, which == current ? Math.max(0, returnPos) : 0, false);
                    }
                });
    }

    /** Standalone Pro 3 global-source chooser. Nothing is persisted until Apply is tapped. */
    static void showGlobalIconSourcePage(final Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        final int returnPos = Math.max(0, currentIconListPosition(activity));
        final Runnable backAction = new Runnable() {
            public void run() { showIconPage(activity, returnPos, false); }
        };
        try {
            final SettingsSubpageBuilder.Shell shell = SettingsSubpageBuilder.createShell(
                    activity,
                    getString(getMaintainedResources(activity), "choose_icon_style_title", "图标样式"),
                    "ICON_SOURCE", backAction);
            final IconSourceManager.Selection[] temporary =
                    new IconSourceManager.Selection[]{IconSourceManager.get(activity)};

            // Top preview card with 3 sample apps
            final LinearLayout previewCard = new LinearLayout(shell.context);
            previewCard.setOrientation(LinearLayout.HORIZONTAL);
            previewCard.setGravity(Gravity.CENTER);
            setBackground(previewCard, shell.resources, "selector_setting_sub_item_bg_single");
            previewCard.setPadding(dp(shell.context, 18), dp(shell.context, 18),
                    dp(shell.context, 18), dp(shell.context, 14));
            shell.content.addView(previewCard, new LinearLayout.LayoutParams(-1, dp(shell.context, 114)));

            final LinearLayout choicesContainer = new LinearLayout(shell.context);
            choicesContainer.setOrientation(LinearLayout.VERTICAL);
            choicesContainer.setClipChildren(false);
            choicesContainer.setClipToPadding(false);
            LinearLayout.LayoutParams choicesLp = new LinearLayout.LayoutParams(-1, -2);
            choicesLp.topMargin = settingDimen(shell.resources, "settings_item_top_bottom_margin",
                    dp(shell.context, 14));
            shell.content.addView(choicesContainer, choicesLp);

            final TextView scanning = text(shell.context,
                    getString(shell.resources, "icon_pack_scanning", "正在读取图标包…"),
                    13, 0x80000000, false);
            scanning.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams scanLp = new LinearLayout.LayoutParams(-1, dp(shell.context, 44));
            scanLp.topMargin = dp(shell.context, 6);
            shell.content.addView(scanning, scanLp);

            final ArrayList<IconSourceManager.Selection> selections = new ArrayList<IconSourceManager.Selection>();
            final ArrayList<String> optionLabels = new ArrayList<String>();
            selections.add(IconSourceManager.Selection.defaultIcon());
            optionLabels.add(getString(shell.resources, "default_icon_text", "默认图标"));
            selections.add(IconSourceManager.Selection.improved());
            optionLabels.add(getString(shell.resources, "improved_icon_text", "改进版图标"));

            rebuildGlobalIconSourceRows(activity, shell, choicesContainer, previewCard,
                    temporary, selections, optionLabels);
            refreshGlobalIconPreview(activity, shell.context, shell.resources, previewCard, temporary[0]);

            SettingsSubpageBuilder.bindTitleAction(shell.context, shell.resources, shell.titleBar,
                    getString(shell.resources, "apply", "应用"),
                    new View.OnClickListener() {
                        public void onClick(View v) {
                            if (temporary[0].type == IconSourceManager.Type.IMPROVED
                                    && !requireIconHub(activity)) {
                                return;
                            }
                            applyGlobalIconSource(activity, temporary[0]);
                            showIconPage(activity, returnPos, false);
                        }
                    });

            setSettingsContentView(activity, shell.context, shell.resources, shell.root, true);

            new Thread(new Runnable() {
                public void run() {
                    final ArrayList<String> packs =
                            IconPackManager.getIconPackPackages(activity.getApplicationContext());
                    new Handler(Looper.getMainLooper()).post(new Runnable() {
                        public void run() {
                            if (isActivityInvalid(activity) || !choicesContainer.isAttachedToWindow()) return;
                            scanning.setVisibility(View.GONE);
                            for (int i = 0; i < packs.size(); i++) {
                                String packageName = packs.get(i);
                                selections.add(IconSourceManager.Selection.pack(packageName));
                                optionLabels.add(IconPackManager.getIconPackLabel(activity, packageName));
                            }
                            rebuildGlobalIconSourceRows(activity, shell, choicesContainer, previewCard,
                                    temporary, selections, optionLabels);
                            SettingsAppearance.updateAttachedAppearance(
                                    activity, shell.resources, shell.content, choicesContainer);
                        }
                    });
                }
            }, "icon-source-pack-scan").start();
        } catch (Throwable t) {
            t.printStackTrace();
            backAction.run();
        }
    }

    private static void rebuildGlobalIconSourceRows(final Activity activity,
                                                    final SettingsSubpageBuilder.Shell shell,
                                                    final LinearLayout choicesContainer,
                                                    final LinearLayout previewCard,
                                                    final IconSourceManager.Selection[] temporary,
                                                    final List<IconSourceManager.Selection> selections,
                                                    final List<String> labels) {
        choicesContainer.removeAllViews();
        final List<SettingsSubpageBuilder.CheckRow> rows =
                new ArrayList<SettingsSubpageBuilder.CheckRow>(selections.size());
        for (int i = 0; i < selections.size(); i++) {
            final int index = i;
            final IconSourceManager.Selection selection = selections.get(i);
            boolean checked = sameIconSource(temporary[0], selection);
            SettingsSubpageBuilder.CheckRow row = SettingsSubpageBuilder.createCheckRow(
                    shell.context, shell.resources, labels.get(i), null, checked,
                    SettingsSubpageBuilder.cardBackgroundName(i, selections.size()),
                    new View.OnClickListener() {
                        public void onClick(View v) {
                            temporary[0] = selection;
                            for (int j = 0; j < rows.size(); j++) {
                                rows.get(j).setChecked(j == index);
                            }
                            if (selection.type == IconSourceManager.Type.PACK) {
                                IconPackManager.preloadIconPackAsync(activity, selection.packageName);
                            }
                            refreshGlobalIconPreview(activity, shell.context, shell.resources,
                                    previewCard, selection);
                            for (int attempt = 1; attempt <= 4; attempt++) {
                                previewCard.postDelayed(new Runnable() {
                                    public void run() {
                                        if (previewCard.isAttachedToWindow()
                                                && sameIconSource(temporary[0], selection)) {
                                            refreshGlobalIconPreview(activity, shell.context,
                                                    shell.resources, previewCard, selection);
                                        }
                                    }
                                }, attempt * 260L);
                            }
                        }
                    });
            rows.add(row);
            choicesContainer.addView(row.view, new LinearLayout.LayoutParams(-1, -2));
        }
    }

    static void showDefaultIconShapePage(final Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        final int returnPos = Math.max(0, currentIconListPosition(activity));
        final Resources resources = getMaintainedResources(activity);
        final boolean oldCircle = DefaultIconCircleRenderer.isCircleEnabled(activity);
        String[] labels = {
                getString(resources, "default_icon_shape_follow_app", "跟随应用"),
                getString(resources, "default_icon_shape_circle", "圆形")
        };
        final Runnable back = new Runnable() {
            public void run() { showIconPage(activity, returnPos, false); }
        };
        SettingsSubpageBuilder.showSingleChoicePage(activity,
                getString(resources, "default_icon_shape_title", "默认应用图标框"),
                "ICON_SHAPE", labels, oldCircle ? 1 : 0,
                "选择后将自动重载桌面使效果立即生效",
                back,
                new SingleChoiceListener() {
                    public void onSelected(int which) {
                        boolean circle = which == 1;
                        if (circle == oldCircle) {
                            back.run();
                            return;
                        }
                        if (!DefaultIconCircleRenderer.setCircleEnabled(activity, circle)) {
                            SmartisanToast.show(activity, "图标框设置保存失败，请重试", Toast.LENGTH_LONG);
                            return;
                        }
                        if (LauncherColdReloadCoordinator.beginDefaultIconShapeReload(activity)) {
                            activity.finish();
                            activity.overridePendingTransition(0, 0);
                        } else {
                            DefaultIconCircleRenderer.setCircleEnabled(activity, oldCircle);
                            SmartisanToast.show(activity, "桌面重载未启动，请返回桌面后重试", Toast.LENGTH_LONG);
                        }
                    }
                });
    }

    static void showIconSizePage(final Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        final int returnPos = Math.max(0, currentIconListPosition(activity));
        final int[] values = {-20, -10, 0, 10, 20, 30, 40, 50};
        String[] labels = new String[values.length];
        int currentPercent = normalizeIconSizePercent(readIconSizePercent(activity));
        int currentValue = currentPercent - 100;
        int selected = 0;
        for (int i = 0; i < values.length; i++) {
            labels[i] = values[i] == 0 ? adjustmentDefaultLabel(activity)
                    : (values[i] > 0 ? "+" : "") + values[i];
            if (values[i] == currentValue) selected = i;
        }
        final int oldPercent = currentPercent;
        final Resources resources = getMaintainedResources(activity);
        final Runnable back = new Runnable() {
            public void run() { showIconPage(activity, returnPos, false); }
        };
        SettingsSubpageBuilder.showSingleChoicePage(activity,
                getString(resources, "desktop_icon_size_title", "桌面图标调整"),
                "ICON_SIZE", labels, selected,
                "选择后将重载桌面并应用新的图标尺寸",
                back,
                new SingleChoiceListener() {
                    public void onSelected(int which) {
                        if (which < 0 || which >= values.length) return;
                        int percent = values[which] + 100;
                        if (percent == oldPercent) {
                            back.run();
                            return;
                        }
                        saveIconSizePercent(activity, oldPercent, percent);
                    }
                });
    }

    static void showDesktopTextSizePage(final Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        final int returnPos = Math.max(0, currentIconListPosition(activity));
        final int oldValue = readDesktopTextSize(activity);
        final int[] values = {0, 2, 4, 6, 8, 10};
        final String[] labels = {adjustmentDefaultLabel(activity), "+2", "+4", "+6", "+8", "+10"};
        int selected = 0;
        for (int i = 0; i < values.length; i++) {
            if (values[i] == oldValue) selected = i;
        }
        final Resources resources = getMaintainedResources(activity);
        final Runnable back = new Runnable() {
            public void run() { showIconPage(activity, returnPos, false); }
        };
        SettingsSubpageBuilder.showSingleChoicePage(activity,
                getString(resources, "desktop_text_size_title", "桌面文字调整"),
                "DESKTOP_TEXT_SIZE", labels, selected,
                "选择后将重载桌面并应用新的文字大小",
                back,
                new SingleChoiceListener() {
                    public void onSelected(int which) {
                        if (which < 0 || which >= values.length) return;
                        int newValue = values[which];
                        if (newValue == oldValue) {
                            back.run();
                            return;
                        }
                        boolean saved = activity.getSharedPreferences(
                                "launcher_settings", Context.MODE_PRIVATE).edit()
                                .putInt(KEY_DESKTOP_TEXT_SIZE, newValue).commit();
                        if (saved) {
                            LauncherColdReloadCoordinator.beginDesktopTextSizeReload(
                                    activity, oldValue, newValue);
                        }
                    }
                });
    }

    static void showProfileAppsPage(final Activity activity) {
        try {
            final SettingsSubpageBuilder.Shell shell = SettingsSubpageBuilder.createShell(
                    activity,
                    getString(getMaintainedResources(activity), "profile_apps_title", "应用分身"),
                    "PROFILE_APPS", backToMainAction(activity));
            shell.content.addView(privacySectionLabel(shell.context,
                    getString(shell.resources, "profile_apps_section", "系统可用的分身应用")));
            final TextView status = new TextView(shell.context);
            status.setText(getString(shell.resources, "profile_apps_loading", "正在读取分身应用…"));
            status.setTextColor(0xff8b8b8b);
            status.setTextSize(14f);
            status.setGravity(Gravity.CENTER);
            shell.content.addView(status, new LinearLayout.LayoutParams(-1, dp(shell.context, 96)));
            setSettingsContentView(activity, shell.context, shell.resources, shell.root, true);

            final Context app = activity.getApplicationContext() == null
                    ? activity : activity.getApplicationContext();
            new Thread(new Runnable() {
                public void run() {
                    final List<ProfileAppEntry> entries = discoverProfileApps(app, true);
                    activity.runOnUiThread(new Runnable() {
                        public void run() {
                            if (activity.isFinishing() || activity.isDestroyed()
                                    || !shell.content.isAttachedToWindow()) {
                                return;
                            }
                            shell.content.removeView(status);
                            if (entries.isEmpty()) {
                                TextView empty = new TextView(shell.context);
                                empty.setText(getString(shell.resources, "profile_apps_empty",
                                        "未发现分身应用，或当前系统不支持读取分身应用"));
                                empty.setTextColor(0xff8b8b8b);
                                empty.setTextSize(14f);
                                empty.setGravity(Gravity.CENTER);
                                empty.setPadding(dp(shell.context, 28), 0, dp(shell.context, 28), 0);
                                shell.content.addView(empty, new LinearLayout.LayoutParams(-1, dp(shell.context, 110)));
                                SettingsAppearance.updateAttachedAppearance(
                                        activity, shell.resources, shell.content, empty);
                                return;
                            }
                            for (int i = 0; i < entries.size(); i++) {
                                final ProfileAppEntry entry = entries.get(i);
                                final SettingItemSwitch item = new SettingItemSwitch(shell.context);
                                String title = entry.label;
                                if (TextUtils.isEmpty(title)) {
                                    title = entry.packageName;
                                }
                                item.setTitle(getFormattedString(shell.resources, "profile_app_suffix",
                                        "%1$s分身", title));
                                item.setChecked(isProfileAppEnabled(app, entry));
                                setBackground(item, shell.resources,
                                        SettingsSubpageBuilder.cardBackgroundName(i, entries.size()));
                                View.OnClickListener click = new View.OnClickListener() {
                                    public void onClick(View v) {
                                        boolean enabled = !item.isChecked();
                                        item.setCheckedAnimated(enabled);
                                        setProfileAppEnabled(app, entry, enabled);
                                    }
                                };
                                bindSwitchControlOnly(item, click);
                                shell.content.addView(item, new LinearLayout.LayoutParams(-1, -2));
                                SettingsAppearance.updateAttachedAppearance(
                                        activity, shell.resources, shell.content, item);
                            }
                        }
                    });
                }
            }, "ProfileAppsSettings").start();
        } catch (Throwable t) {
            t.printStackTrace();
            SmartisanToast.show(activity, getString(activity, "profile_apps_load_failed",
                    "应用分身页面加载失败"), Toast.LENGTH_SHORT);
            show(activity, settingsPageScroll("MAIN"));
        }
    }
}
