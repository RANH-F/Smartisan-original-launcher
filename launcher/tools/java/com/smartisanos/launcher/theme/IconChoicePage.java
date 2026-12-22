package com.smartisanos.launcher.theme;

import android.app.Activity;
import android.content.Context;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageInfo;
import android.content.pm.ResolveInfo;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.smartisanos.home.settings.icons.AppIconCandidate;
import com.smartisanos.home.settings.icons.IconChoiceCell;
import com.smartisanos.home.settings.icons.IconLibrarySearchIndex;
import com.smartisanos.home.settings.icons.IconLibrarySearchPage;
import com.smartisanos.home.settings.icons.IconManager;
import com.smartisanos.home.settings.icons.IconPreviewRepository;
import com.smartisanos.launcher.data.redirectIcon.RedirectIconDB;
import com.smartisanos.launcher.data.redirectIcon.RedirectIconInfo;

import java.lang.ref.WeakReference;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static com.smartisanos.launcher.theme.MaintainedLauncherSettingsHost.*;

/**
 * Display presentation for the per-app icon replacement page, installed icon-pack browser host,
 * and standalone app rename page. Business state, candidate discovery, DB writes, and session
 * ownership remain in MaintainedLauncherSettingsHost / AppIconAdapter via Callbacks.
 */
final class IconChoicePage {
    interface Callbacks {
        IconPreviewRepository.RequestSession session();
        boolean isActivityInvalid();
        boolean isApplyPending();
        void setApplyPending(boolean pending);
        boolean sameCandidates(Object cached, List<AppIconCandidate> current);
        void discoverCandidates(RedirectIconInfo info, IconPreviewRepository.CandidateCallback callback);
        Drawable loadCandidateDrawable(RedirectIconInfo info, AppIconCandidate choice);
        Drawable plusIconDrawable();
        void applyCandidate(View row, RedirectIconInfo info, AppIconCandidate choice,
                            int returnScrollY, String verifiedDigest);
        void pickFromAlbum(RedirectIconInfo info, int returnScrollY);
        void invalidateAfterRename();
        String resolveSelectedKey(RedirectIconInfo info);
        void reopenChoice(View row, RedirectIconInfo info, int returnScrollY,
                          int choiceScrollY, boolean forward);
    }

    private IconChoicePage() {}

    static void showChoicePage(final Activity activity, final SettingsResourceContext context,
                               final Resources resources, final IconManager iconManager,
                               final View row, final RedirectIconInfo info,
                               final int returnScrollY, final int choiceScrollY,
                               final boolean forward, final Callbacks callbacks) {
        final ResolveInfo resolveInfo = iconManager.getResolveInfo(info.packageName, info.componentName);
        final IconPreviewRepository.RequestSession session = callbacks.session();
        try {
            tuneWindow(activity);
            final View page = inflate(activity, context, "app_icon_settings_layout");
            bindBackTitle(activity, resources, page, "view_title", "替换图标", "ICON_CHOICE", new Runnable() {
                public void run() { showIconPage(activity, returnScrollY, false); }
            });
            TextView back = (TextView) find(resources, page, "btn_back");
            if (back != null) {
                back.setOnClickListener(settingsTitleBackClick(activity, "ICON_CHOICE"));
            }
            ListView list = asList(find(resources, page, "icons_list_view"));
            if (list != null && list.getParent() instanceof ViewGroup) {
                ViewGroup parent = (ViewGroup) list.getParent();
                int index = parent.indexOfChild(list);
                ViewGroup.LayoutParams lp = list.getLayoutParams();
                int id = list.getId();
                parent.removeView(list);

                ScrollView scroll = new ScrollView(context);
                scroll.setId(id);
                scroll.setFillViewport(false);
                scroll.setFocusable(false);
                scroll.setVerticalScrollBarEnabled(false);
                scroll.setOverScrollMode(View.OVER_SCROLL_ALWAYS);

                final LinearLayout content = new LinearLayout(context);
                content.setOrientation(LinearLayout.VERTICAL);
                content.setClipChildren(false);
                content.setClipToPadding(false);
                content.setPadding(0, settingDimen(resources, "settings_item_top_bottom_margin", dp(activity, 14)),
                        0, dp(activity, 24));

                content.addView(createChoiceAppCard(activity, context, resources, iconManager,
                        row, info, resolveInfo, returnScrollY, callbacks));
                content.addView(settingsSectionHeader(activity, resources, "可选图标"));
                List<AppIconCandidate> cachedChoices = IconPreviewRepository.get(activity)
                        .cachedCandidates(info.packageName, info.componentName, info.ownerId);
                View cachedGrid = createChoiceGridCard(activity, resources, row, info,
                        returnScrollY, cachedChoices, callbacks);
                cachedGrid.setTag(cachedChoices);
                content.addView(cachedGrid);

                int groupGap = settingDimen(resources, "settings_item_top_bottom_margin", dp(activity, 14));
                LinearLayout.LayoutParams groupTop = new LinearLayout.LayoutParams(-1, -2);
                groupTop.topMargin = groupGap;
                LinearLayout.LayoutParams groupCont = new LinearLayout.LayoutParams(-1, -2);

                content.addView(SettingsSubpageBuilder.createActionRow(context, resources,
                        "搜索更多图标", "", "selector_setting_sub_item_bg_top",
                        new View.OnClickListener() {
                            public void onClick(View view) { launchIconHubPicker(activity, info); }
                        }, true, null), groupTop);
                content.addView(SettingsSubpageBuilder.createActionRow(context, resources,
                        "已安装的图标包", "", "selector_setting_sub_item_bg_middle",
                        new View.OnClickListener() {
                            public void onClick(View view) {
                                showInstalledIconPacksPage(activity, context, resources, iconManager,
                                        row, info, returnScrollY, currentScrollY(activity), callbacks);
                            }
                        }, true, null), groupCont);
                content.addView(SettingsSubpageBuilder.createActionRow(context, resources,
                        "从相册选择", "", "selector_setting_sub_item_bg_bottom",
                        new View.OnClickListener() {
                            public void onClick(View view) { callbacks.pickFromAlbum(info, returnScrollY); }
                        }, true, null), groupCont);

                LinearLayout.LayoutParams contribTop = new LinearLayout.LayoutParams(-1, -2);
                contribTop.topMargin = groupGap;
                content.addView(SettingsSubpageBuilder.createActionRow(context, resources,
                        "共享此图标", "", "selector_setting_sub_item_bg_top",
                        new View.OnClickListener() {
                            public void onClick(View view) { launchIconHubContribution(activity, info, false); }
                        }, true, null), contribTop);
                content.addView(SettingsSubpageBuilder.createActionRow(context, resources,
                        "申请适配此图标", "", "selector_setting_sub_item_bg_bottom",
                        new View.OnClickListener() {
                            public void onClick(View view) { launchIconHubContribution(activity, info, true); }
                        }, true, null), groupCont);

                callbacks.discoverCandidates(info, new IconPreviewRepository.CandidateCallback() {
                    public void onCandidates(List<AppIconCandidate> choices) {
                        if (callbacks.session() != session
                                || !IconPreviewRepository.get(activity).isSessionActive(session)
                                || callbacks.isActivityInvalid() || content.getChildCount() < 3) {
                            return;
                        }
                        View old = content.getChildAt(2);
                        if (callbacks.sameCandidates(old.getTag(), choices)) return;
                        View oldHeader = content.getChildAt(0);
                        content.removeViewAt(0);
                        View freshHeader = createChoiceAppCard(activity, context, resources, iconManager,
                                row, info, iconManager.getResolveInfo(info.packageName, info.componentName),
                                returnScrollY, callbacks);
                        content.addView(freshHeader, 0, oldHeader.getLayoutParams());
                        content.removeViewAt(2);
                        View updatedGrid = createChoiceGridCard(activity, resources, row, info,
                                returnScrollY, choices, callbacks);
                        updatedGrid.setTag(choices);
                        content.addView(updatedGrid, 2, old.getLayoutParams());
                        SettingsAppearance.updateAttachedAppearance(activity, resources, content, freshHeader);
                        SettingsAppearance.updateAttachedAppearance(activity, resources, content, updatedGrid);
                    }
                });

                scroll.addView(content, new ScrollView.LayoutParams(-1, -2));
                parent.addView(scroll, index, lp);
                if (choiceScrollY > 0) {
                    final ScrollView restored = scroll;
                    restored.post(new Runnable() {
                        public void run() { restored.scrollTo(0, choiceScrollY); }
                    });
                }
                tuneScrollBars(scroll);
            }
            setSettingsContentView(activity, context, resources, page, forward);
        } catch (Throwable t) {
            SmartisanToast.show(activity, "打开图标选择失败", Toast.LENGTH_SHORT);
        }
    }

    static void showInstalledIconPacksPage(final Activity activity, final SettingsResourceContext context,
                                           final Resources resources, final IconManager iconManager,
                                           final View row, final RedirectIconInfo info,
                                           final int returnScrollY, final int choiceScrollY,
                                           final Callbacks callbacks) {
        cancelCurrentIconPageSession(activity);
        final IconPreviewRepository.RequestSession session =
                IconPreviewRepository.get(activity).openSession("ICON_LIBRARY");
        sCurrentIconPageSession = session;
        sCurrentIconPageOwner = new WeakReference<Activity>(activity);
        try {
            tuneWindow(activity);
            final View page = inflate(activity, context, "app_icon_settings_layout");
            final Runnable exitAction = new Runnable() {
                public void run() {
                    hideInputMethod(activity, page);
                    reopenChoicePage(activity, context, resources, iconManager, row, info,
                            returnScrollY, choiceScrollY, false, callbacks);
                }
            };
            bindBackTitle(activity, resources, page, "view_title", "已安装的图标包",
                    "ICON_LIBRARY", exitAction);
            ListView list = asList(find(resources, page, "icons_list_view"));
            ViewGroup parent = (ViewGroup) list.getParent();
            int index = parent.indexOfChild(list);
            ViewGroup.LayoutParams params = list.getLayoutParams();
            parent.removeView(list);
            RedirectIconInfo latest = RedirectIconDB.getRedirectIconMetadata(
                    activity, info.packageName, info.componentName);
            String selected = RedirectIconDB.MODE_RESOURCE.equals(RedirectIconDB.modeOf(latest))
                    ? "IMPROVED:" + RedirectIconDB.resourceNameOf(latest)
                    : RedirectIconDB.MODE_PACK.equals(RedirectIconDB.modeOf(latest))
                    ? "PACK:" + RedirectIconDB.packNameOf(latest) + "#" + RedirectIconDB.packDrawableNameOf(latest) : "";
            IconLibrarySearchPage browser = new IconLibrarySearchPage(activity, session,
                    info.packageName, info.componentName, info.ownerId, selected,
                    safeDrawable(resources, drawable(resources, "sub_item_back_ground_single")),
                    new IconLibrarySearchPage.Host() {
                        public Drawable cellBackground() { return choiceCellBackground(activity, resources); }
                        public Drawable selectedMarker() { return choiceSelectedMarker(resources); }
                        public View categoryRow(String title, View convertView, ViewGroup rowParent) {
                            if (convertView instanceof RelativeLayout) {
                                for (int i = 0; i < ((RelativeLayout) convertView).getChildCount(); i++) {
                                    View child = ((RelativeLayout) convertView).getChildAt(i);
                                    if (child instanceof TextView) {
                                        ((TextView) child).setText(title);
                                        break;
                                    }
                                }
                                return convertView;
                            }
                            View item = SettingsSubpageBuilder.createActionRow(context, resources,
                                    title, "", "selector_setting_sub_item_bg_single", null, true, null);
                            item.setClickable(false);
                            item.setLayoutParams(new AbsListView.LayoutParams(-1, dp(activity, 60)));
                            return item;
                        }
                        public void apply(IconLibrarySearchIndex.Entry entry) {
                            String sourceId = entry.sourceId;
                            Log.i("SmartisanPerf", "ICON_LIBRARY_APPLY target=" + info.packageName
                                    + " component=" + info.componentName + " source=" + sourceId
                                    + " mode=" + (entry.isPack() ? "PACK" : "RESOURCE"));
                            AppIconCandidate choice = entry.isPack()
                                    ? new AppIconCandidate(AppIconCandidate.TYPE_PACKED, entry.packPackage, "",
                                            true, entry.drawableName, entry.packVersion, true)
                                    : new AppIconCandidate(AppIconCandidate.TYPE_LIBRARY, sourceId, "", true);
                            callbacks.applyCandidate(row, info, choice, returnScrollY, null);
                            exitAction.run();
                        }
                        public void openCategory(String category, int firstVisible, int top) {
                            // The installed pack page opens directly in its fixed category.
                        }
                        public void back() { activity.onBackPressed(); }
                        public void hideKeyboard(View view) { hideInputMethod(activity, view); }
                    }, "__packs__", 0, 0, new IconLibrarySearchPage.State());
            browser.setId(list.getId());
            browser.setSearchIcon(safeDrawable(resources, drawable(resources, "zz_pro3_main_search")));
            sCurrentIconLibraryPage = browser;
            final IconLibrarySearchPage selectedBrowser = browser;
            IconPreviewRepository.get(activity).schedule(session, IconPreviewRepository.Priority.P0_VISIBLE,
                    new Runnable() {
                        public void run() {
                            final String current = callbacks.resolveSelectedKey(info);
                            new Handler(Looper.getMainLooper()).post(new Runnable() {
                                public void run() {
                                    if (IconPreviewRepository.get(activity).isSessionActive(session)) {
                                        selectedBrowser.updateSelectedSource(current);
                                    }
                                }
                            });
                        }
                    });
            parent.addView(browser, index, params);
            setSettingsContentView(activity, context, resources, page, true, true);
            hideInputMethod(activity, page);
        } catch (Exception error) {
            Log.w(LOG_TAG, "ICON_LIBRARY_PAGE_OPEN_FAILED", error);
            cancelCurrentIconPageSession(activity);
            reopenChoicePage(activity, context, resources, iconManager, row, info,
                    returnScrollY, choiceScrollY, false, callbacks);
            SmartisanToast.show(activity, "打开图标搜索失败", Toast.LENGTH_SHORT);
        }
    }

    static void showRenameAppPage(final Activity activity, final SettingsResourceContext context,
                                  final Resources resources, final IconManager iconManager,
                                  final View row, final RedirectIconInfo info,
                                  final ResolveInfo resolveInfo, final int returnScrollY,
                                  final int choiceScrollY, final Callbacks callbacks) {
        if (info == null) return;
        String currentName = iconManager.getLableForPackage(info.packageName, info.componentName);
        final Runnable returnToChoice = new Runnable() {
            public void run() {
                reopenChoicePage(activity, context, resources, iconManager, row, info,
                        returnScrollY, choiceScrollY, false, callbacks);
            }
        };
        SettingsSubpageBuilder.showTextInputPage(activity, "修改应用名称", "ICON_RENAME",
                currentName, "请输入应用名称",
                getString(resources, "activity_title_confirm", "确定"),
                "修改后的名称将同步显示在桌面上",
                returnToChoice,
                new SettingsSubpageBuilder.InputCallback() {
                    public boolean onConfirm(EditText input, String displayName) {
                        if (displayName.length() == 0) {
                            input.setError("名称不能为空");
                            return false;
                        }
                        String originalName = info.originalName;
                        if (TextUtils.isEmpty(originalName) && resolveInfo != null) {
                            try {
                                CharSequence label = resolveInfo.loadLabel(activity.getPackageManager());
                                originalName = label == null ? "" : label.toString();
                            } catch (Throwable ignored) {
                            }
                        }
                        RedirectIconDB.updateDisplayName(activity, info.packageName,
                                info.componentName, displayName, originalName);
                        updateDesktopItemTitle(activity, info.packageName, info.componentName, displayName);
                        callbacks.invalidateAfterRename();
                        SmartisanToast.show(activity, "应用名称已修改", Toast.LENGTH_SHORT);
                        returnToChoice.run();
                        return true;
                    }
                });
    }

    private static void reopenChoicePage(Activity activity, SettingsResourceContext context,
                                         Resources resources, IconManager iconManager,
                                         View row, RedirectIconInfo info, int returnScrollY,
                                         int choiceScrollY, boolean forward, Callbacks callbacks) {
        callbacks.reopenChoice(row, info, returnScrollY, choiceScrollY, forward);
    }

    static View createChoiceAppCard(final Activity activity, final SettingsResourceContext context,
                                    final Resources resources, final IconManager iconManager,
                                    final View row, final RedirectIconInfo info,
                                    final ResolveInfo resolveInfo, final int returnScrollY,
                                    final Callbacks callbacks) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        setBackground(card, resources, "selector_setting_sub_item_bg_single");
        card.setPadding(dp(activity, 18), dp(activity, 28), dp(activity, 18), dp(activity, 24));
        card.setLayoutParams(new LinearLayout.LayoutParams(-1, -2));

        final ImageView icon = new ImageView(activity);
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        final IconPreviewRepository previews = IconPreviewRepository.get(activity);
        final IconPreviewRepository.RequestSession session = callbacks.session();
        final IconPreviewRepository.IconRenderKey topKey = new IconPreviewRepository.IconRenderKey(
                info.packageName, info.componentName, info.ownerId, "CHOICE_CURRENT",
                String.valueOf(previews.candidateRevision()),
                packageVersionStamp(activity, info.packageName), dp(activity, 72),
                activity.getResources().getDisplayMetrics().densityDpi, 1);
        icon.setImageDrawable(previews.cachedDrawable(topKey));
        previews.request(session, topKey, IconPreviewRepository.Priority.P0_VISIBLE,
                new IconPreviewRepository.DrawableLoader() {
                    public Drawable load() {
                        return effectiveIconDrawable(activity.getApplicationContext(), resolveInfo, resources, null);
                    }
                }, new IconPreviewRepository.Callback() {
                    public void onIconReady(String key, Bitmap bitmap) {
                        if (bitmap != null && previews.isSessionActive(session)) icon.setImageBitmap(bitmap);
                    }
                });
        card.addView(icon, new LinearLayout.LayoutParams(dp(activity, 58), dp(activity, 58)));

        final TextView title = text(activity,
                iconManager.getLableForPackage(info.packageName, info.componentName),
                18, 0xcc000000, false);
        title.setGravity(Gravity.CENTER);
        title.setClickable(true);
        title.setPadding(dp(activity, 14), dp(activity, 5), dp(activity, 14), dp(activity, 5));
        title.setBackgroundDrawable(roundedDrawable(0x03ffffff, 0x22000000, dp(activity, 6)));
        title.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                showRenameAppPage(activity, context, resources, iconManager, row, info,
                        resolveInfo, returnScrollY, currentScrollY(activity), callbacks);
            }
        });
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(-2, -2);
        titleLp.topMargin = dp(activity, 12);
        titleLp.gravity = Gravity.CENTER_HORIZONTAL;
        card.addView(title, titleLp);

        TextView subtitle = text(activity, versionSubtitle(activity, resolveInfo), 13, 0x80000000, false);
        subtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(-1, -2);
        subLp.topMargin = dp(activity, 4);
        card.addView(subtitle, subLp);

        TextView hint = text(activity, "可选用精心设计过的图标替换应用默认图标", 13, 0x80000000, false);
        hint.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams hintLp = new LinearLayout.LayoutParams(-1, -2);
        hintLp.topMargin = dp(activity, 8);
        card.addView(hint, hintLp);
        return card;
    }

    static View createChoiceGridCard(final Activity activity, final Resources resources,
                                     final View row, final RedirectIconInfo info,
                                     final int returnScrollY, List<AppIconCandidate> choices,
                                     final Callbacks callbacks) {
        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        setBackground(card, resources, "selector_setting_sub_item_bg_single");
        card.setPadding(dp(activity, 20), dp(activity, 14), dp(activity, 20), dp(activity, 14));

        GridLayout grid = new GridLayout(activity);
        grid.setColumnCount(3);
        card.addView(grid, new LinearLayout.LayoutParams(-1, -2));

        int visible = 0;
        for (AppIconCandidate choice : choices) {
            if (choice.type != AppIconCandidate.TYPE_LIBRARY && choice.type != AppIconCandidate.TYPE_PACKED) continue;
            addChoiceCell(activity, resources, grid, row, info, choice, returnScrollY, visible++, callbacks);
        }
        if (visible == 0) {
            TextView empty = text(activity, "暂无匹配图标，可搜索更多图标", 13, 0x80000000, false);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, dp(activity, 16), 0, dp(activity, 16));
            card.addView(empty, new LinearLayout.LayoutParams(-1, -2));
        }
        card.setLayoutParams(new LinearLayout.LayoutParams(-1, -2));
        return card;
    }

    private static void addChoiceCell(final Activity activity, final Resources resources,
                                      final GridLayout grid, final View row,
                                      final RedirectIconInfo info, final AppIconCandidate choice,
                                      final int returnScrollY, int index, final Callbacks callbacks) {
        final IconChoiceCell cell = new IconChoiceCell(activity,
                choiceCellBackground(activity, resources),
                choiceSelectedMarker(resources));
        GridLayout.LayoutParams lp = new GridLayout.LayoutParams(
                GridLayout.spec(GridLayout.UNDEFINED, 1f), GridLayout.spec(GridLayout.UNDEFINED, 1f));
        lp.width = 0;
        lp.height = -2;
        lp.setMargins(0, 0, 0, 0);
        cell.setLayoutParams(lp);
        final ProgressBar progress = cell.progress;
        cell.label.setText(choice.type == AppIconCandidate.TYPE_PACKED ? choice.packLabel : "");
        final IconPreviewRepository.RequestSession owner = callbacks.session();
        final android.view.ViewTreeObserver[] observer = new android.view.ViewTreeObserver[1];
        final android.view.ViewTreeObserver.OnPreDrawListener lazy =
                new android.view.ViewTreeObserver.OnPreDrawListener() {
                    public boolean onPreDraw() {
                        if (!IconPreviewRepository.get(activity).isSessionActive(owner)) {
                            if (observer[0] != null && observer[0].isAlive()) {
                                observer[0].removeOnPreDrawListener(this);
                            }
                            return true;
                        }
                        android.graphics.Rect rect = new android.graphics.Rect();
                        if (cell.isShown() && cell.getLocalVisibleRect(rect) && !rect.isEmpty()) {
                            if (observer[0] != null && observer[0].isAlive()) {
                                observer[0].removeOnPreDrawListener(this);
                            }
                            bindChoiceIcon(activity, resources, cell, info, choice, callbacks);
                        }
                        return true;
                    }
                };
        cell.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            public void onViewAttachedToWindow(View view) {
                observer[0] = cell.getViewTreeObserver();
                observer[0].addOnPreDrawListener(lazy);
            }
            public void onViewDetachedFromWindow(View view) {
                if (observer[0] != null && observer[0].isAlive()) {
                    observer[0].removeOnPreDrawListener(lazy);
                }
            }
        });
        cell.setClickable(true);
        cell.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                if (choice.type == AppIconCandidate.TYPE_CUSTOM
                        || choice.type == AppIconCandidate.TYPE_ORIGINAL) {
                    callbacks.applyCandidate(row, info, choice, returnScrollY, null);
                    if (choice.type != AppIconCandidate.TYPE_CUSTOM) {
                        showIconPage(activity, returnScrollY, false);
                    }
                    return;
                }
                if (callbacks.isApplyPending()
                        || !IconPreviewRepository.get(activity).isSessionActive(owner)) {
                    return;
                }
                callbacks.setApplyPending(true);
                progress.setVisibility(View.VISIBLE);
                IconPreviewRepository.IconRenderKey base = IconPreviewRepository.get(activity)
                        .candidateRenderKey(info.packageName, info.componentName, info.ownerId, choice);
                IconPreviewRepository.IconRenderKey confirm = new IconPreviewRepository.IconRenderKey(
                        base.packageName, base.componentName, base.userSerial,
                        base.sourceType + "_CONFIRM", base.sourceId, System.nanoTime(),
                        base.targetPixelSize, base.densityDpi, base.renderRevision);
                final AtomicReference<String> digest = new AtomicReference<String>();
                IconPreviewRepository.get(activity).request(owner, confirm,
                        IconPreviewRepository.Priority.P0_VISIBLE,
                        new IconPreviewRepository.DrawableLoader() {
                            public Drawable load() {
                                return choice.type == AppIconCandidate.TYPE_LIBRARY
                                        ? loadChoiceLibraryIcon(activity, resources, choice.sourceId, false, digest)
                                        : callbacks.loadCandidateDrawable(info, choice);
                            }
                        },
                        new IconPreviewRepository.Callback() {
                            public void onIconReady(String key, Bitmap bitmap) {
                                if (callbacks.session() != owner
                                        || !IconPreviewRepository.get(activity).isSessionActive(owner)
                                        || callbacks.isActivityInvalid()) {
                                    return;
                                }
                                callbacks.setApplyPending(false);
                                progress.setVisibility(View.GONE);
                                if (bitmap == null) {
                                    cell.label.setText("点按重试");
                                    SmartisanToast.show(activity, "图标加载失败，请重试", Toast.LENGTH_SHORT);
                                    return;
                                }
                                callbacks.applyCandidate(row, info, choice, returnScrollY, digest.get());
                                showIconPage(activity, returnScrollY, false);
                            }
                        });
            }
        });
        grid.addView(cell);
    }

    private static void bindChoiceIcon(final Activity activity, final Resources resources,
                                       IconChoiceCell cell, final RedirectIconInfo info,
                                       final AppIconCandidate choice, final Callbacks callbacks) {
        final ImageView icon = cell.icon;
        final ProgressBar progress = cell.progress;
        final ImageView check = cell.check;
        final boolean libraryChoice = choice.type == AppIconCandidate.TYPE_LIBRARY;
        final IconPreviewRepository.IconRenderKey renderKey = IconPreviewRepository.get(activity)
                .candidateRenderKey(info.packageName, info.componentName, info.ownerId, choice);
        final IconPreviewRepository.RequestSession session = callbacks.session();
        icon.setTag(renderKey);
        Drawable drawable = IconPreviewRepository.get(activity).cachedDrawable(renderKey);
        if (drawable != null) {
            progress.setVisibility(View.GONE);
            icon.setImageDrawable(drawable);
            icon.setVisibility(View.VISIBLE);
            check.setVisibility(choice.selected ? View.VISIBLE : View.GONE);
            return;
        }
        progress.setVisibility(libraryChoice ? View.VISIBLE : View.GONE);
        icon.setVisibility(View.VISIBLE);
        if (choice.type == AppIconCandidate.TYPE_CUSTOM) {
            icon.setImageDrawable(callbacks.plusIconDrawable());
            check.setVisibility(choice.selected ? View.VISIBLE : View.GONE);
        } else {
            icon.setImageDrawable(null);
            check.setVisibility(View.GONE);
        }
        final WeakReference<ImageView> iconRef = new WeakReference<ImageView>(icon);
        final WeakReference<IconChoiceCell> cellRef = new WeakReference<IconChoiceCell>(cell);
        IconPreviewRepository.get(activity).request(session, renderKey,
                IconPreviewRepository.Priority.P0_VISIBLE,
                new IconPreviewRepository.DrawableLoader() {
                    public Drawable load() { return callbacks.loadCandidateDrawable(info, choice); }
                }, new IconPreviewRepository.Callback() {
                    public void onIconReady(String key, Bitmap bitmap) {
                        ImageView target = iconRef.get();
                        IconChoiceCell current = cellRef.get();
                        if (target == null || current == null || !key.equals(String.valueOf(target.getTag()))) {
                            return;
                        }
                        ImageView targetCheck = current.check;
                        current.progress.setVisibility(View.GONE);
                        if (libraryChoice) current.label.setText(bitmap == null ? "点按重试" : "");
                        if (bitmap != null) {
                            target.setImageBitmap(bitmap);
                            if (targetCheck != null) {
                                targetCheck.setVisibility(choice.selected ? View.VISIBLE : View.GONE);
                            }
                        } else if (choice.type == AppIconCandidate.TYPE_CUSTOM) {
                            target.setImageDrawable(callbacks.plusIconDrawable());
                            if (targetCheck != null) {
                                targetCheck.setVisibility(choice.selected ? View.VISIBLE : View.GONE);
                            }
                        } else {
                            target.setImageDrawable(null);
                            if (targetCheck != null) {
                                targetCheck.setVisibility(View.GONE);
                            }
                        }
                    }
                });
    }

    static Drawable choiceCellBackground(Context context, Resources resources) {
        Drawable pro3 = safeDrawable(resources, drawable(resources, "zz_pro3_common_icon_frame_bg"));
        if (pro3 != null) return pro3.mutate();
        Drawable visual = safeDrawable(resources, drawable(resources, "icon_preview_frame_visual"));
        if (visual != null) return visual.mutate();
        GradientDrawable fallback = new GradientDrawable();
        fallback.setColor(Color.TRANSPARENT);
        fallback.setCornerRadius(dp(context, 5));
        fallback.setStroke(1, 0x12000000);
        return fallback;
    }

    static Drawable choiceSelectedMarker(Resources resources) {
        Drawable pro3 = safeDrawable(resources, drawable(resources, "zz_pro3_common_icon_frame_selected"));
        if (pro3 != null) return pro3.mutate();
        return safeDrawable(resources, drawable(resources, "preview_picture_selected"));
    }

    private static String versionSubtitle(Activity activity, ResolveInfo resolveInfo) {
        try {
            ActivityInfo ai = resolveInfo == null ? null : resolveInfo.activityInfo;
            if (ai == null || ai.packageName == null) return "";
            PackageInfo pkg = activity.getPackageManager().getPackageInfo(ai.packageName, 0);
            return pkg == null || pkg.versionName == null ? "" : pkg.versionName;
        } catch (Throwable ignored) {
            return "";
        }
    }
}
