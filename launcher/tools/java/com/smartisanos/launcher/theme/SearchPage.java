package com.smartisanos.launcher.theme;

import android.app.Activity;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.HashMap;

import static com.smartisanos.launcher.theme.MaintainedLauncherSettingsHost.*;

final class SearchPage {
    private SearchPage() {}

    static void showSearchPage(final Activity activity, final long searchSession) {
        qsPerf(searchSession, "QS_SHOW_PAGE_BEGIN");
        logOperation(activity, "PAGE", "show_search");
        final ArrayList<SearchEntry> all = new ArrayList<SearchEntry>();
        final ArrayList<SearchEntry> visible = new ArrayList<SearchEntry>();
        final SettingsResourceContext context;
        final Resources resources;
        try {
            context = createSettingsContext(activity);
            resources = context.getResources();
        } catch (Throwable t) {
            SmartisanToast.show(activity, "无法打开搜索页：" + shortError(t), Toast.LENGTH_SHORT);
            return;
        }
        final LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xffedf3f8);
        activity.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                | WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);

        LinearLayout searchArea = new LinearLayout(activity);
        searchArea.setGravity(Gravity.CENTER_VERTICAL);
        searchArea.setPadding(dp(activity, 10), dp(activity, 9), dp(activity, 10), dp(activity, 9));
        searchArea.setBackgroundColor(0xfff7f7f7);
        root.addView(searchArea, new LinearLayout.LayoutParams(-1, dp(activity, 56)));

        RelativeLayout searchBar = new RelativeLayout(activity);
        searchBar.setBackground(roundedDrawable(0xffffffff, 0xffd8dbe0, dp(activity, 22)));
        searchArea.addView(searchBar, new LinearLayout.LayoutParams(-1, dp(activity, 38)));

        ImageView searchIcon = new ImageView(activity);
        int searchIconId = resources.getIdentifier("search_icon", "drawable", SETTINGS_PKG);
        if (searchIconId != 0) {
            searchIcon.setImageDrawable(resources.getDrawable(searchIconId));
        }
        searchIcon.setAlpha(0.45f);
        RelativeLayout.LayoutParams searchIconLp = new RelativeLayout.LayoutParams(dp(activity, 23), dp(activity, 23));
        searchIconLp.leftMargin = dp(activity, 12);
        searchIconLp.addRule(RelativeLayout.CENTER_VERTICAL);
        searchBar.addView(searchIcon, searchIconLp);

        final EditText query = new EditText(activity);
        query.setSingleLine(true);
        query.setHint("搜索本机和在线内容");
        query.setTextColor(0xff3f4656);
        query.setHintTextColor(0xffc6cbd1);
        query.setTextSize(17);
        query.setIncludeFontPadding(false);
        query.setGravity(Gravity.CENTER_VERTICAL | Gravity.LEFT);
        query.setPadding(dp(activity, 2), 0, dp(activity, 2), dp(activity, 1));
        query.setBackgroundColor(Color.TRANSPARENT);
        query.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        query.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
        RelativeLayout.LayoutParams queryLp = new RelativeLayout.LayoutParams(-1, -1);
        queryLp.leftMargin = dp(activity, 46);
        queryLp.rightMargin = dp(activity, 45);
        searchBar.addView(query, queryLp);

        TextView clearButton = new TextView(activity);
        clearButton.setText("×");
        clearButton.setGravity(Gravity.CENTER);
        clearButton.setTextColor(0xff8d939b);
        clearButton.setTextSize(24);
        clearButton.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        RelativeLayout.LayoutParams clearLp = new RelativeLayout.LayoutParams(dp(activity, 42), -1);
        clearLp.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
        clearLp.addRule(RelativeLayout.CENTER_VERTICAL);
        searchBar.addView(clearButton, clearLp);

        final LinearLayout emptyPanel = new LinearLayout(activity);
        emptyPanel.setOrientation(LinearLayout.VERTICAL);
        emptyPanel.setPadding(0, dp(activity, 22), 0, 0);
        root.addView(emptyPanel, new LinearLayout.LayoutParams(-1, 0, 1));

        // Restore the original search-page shortcut presentation as one fixed row.
        // It deliberately binds only five already-loaded launcher activities.
        final LinearLayout commonApps = new LinearLayout(activity);
        commonApps.setOrientation(LinearLayout.HORIZONTAL);
        commonApps.setGravity(Gravity.CENTER);
        commonApps.setVisibility(isSearchCommonAppsEnabled(activity) ? View.VISIBLE : View.GONE);
        emptyPanel.addView(commonApps, new LinearLayout.LayoutParams(-1, dp(activity, 92)));
        final int commonItemWidth = activity.getResources().getDisplayMetrics().widthPixels / 5;

        RelativeLayout historyTitle = new RelativeLayout(activity);
        TextView history = new TextView(activity);
        history.setText("搜索历史");
        history.setTextSize(16);
        history.setTextColor(0xffa2a7ae);
        history.setGravity(Gravity.CENTER_VERTICAL);
        RelativeLayout.LayoutParams historyLp = new RelativeLayout.LayoutParams(-2, dp(activity, 28));
        historyLp.leftMargin = dp(activity, 28);
        historyLp.addRule(RelativeLayout.CENTER_VERTICAL);
        historyTitle.addView(history, historyLp);
        TextView historyClear = new TextView(activity);
        historyClear.setText("×");
        historyClear.setGravity(Gravity.CENTER);
        historyClear.setTextSize(14);
        historyClear.setTypeface(Typeface.DEFAULT_BOLD);
        historyClear.setTextColor(0xff9da3aa);
        historyClear.setBackground(roundedDrawable(0xffffffff, 0xffdde2e8, dp(activity, 11)));
        RelativeLayout.LayoutParams historyClearLp = new RelativeLayout.LayoutParams(dp(activity, 22), dp(activity, 22));
        historyClearLp.rightMargin = dp(activity, 28);
        historyClearLp.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
        historyClearLp.addRule(RelativeLayout.CENTER_VERTICAL);
        historyTitle.addView(historyClear, historyClearLp);
        emptyPanel.addView(historyTitle, new LinearLayout.LayoutParams(-1, dp(activity, 50)));

        final LinearLayout chipBox = new LinearLayout(activity);
        chipBox.setOrientation(LinearLayout.VERTICAL);
        chipBox.setPadding(dp(activity, 20), 0, dp(activity, 20), 0);
        emptyPanel.addView(chipBox, new LinearLayout.LayoutParams(-1, -2));
        historyClear.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                clearSearchHistory(activity);
                for (SearchEntry entry : all) {
                    entry.historyRank = -1;
                }
                chipBox.removeAllViews();
            }
        });

        final LinearLayout resultPanel = new LinearLayout(activity);
        resultPanel.setOrientation(LinearLayout.VERTICAL);
        resultPanel.setVisibility(View.GONE);
        root.addView(resultPanel, new LinearLayout.LayoutParams(-1, 0, 1));

        TextView appGroupTitle = new TextView(activity);
        appGroupTitle.setText("应用程序");
        appGroupTitle.setTextColor(0xffa4a9b0);
        appGroupTitle.setTextSize(15);
        appGroupTitle.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        appGroupTitle.setGravity(Gravity.CENTER_VERTICAL);
        appGroupTitle.setPadding(dp(activity, 22), 0, 0, 0);
        appGroupTitle.setBackgroundColor(0xfff3f4f5);
        resultPanel.addView(appGroupTitle, new LinearLayout.LayoutParams(-1, dp(activity, 40)));

        final ListView list = new ListView(activity);
        list.setDividerHeight(1);
        list.setDivider(new android.graphics.drawable.ColorDrawable(0xffececef));
        list.setCacheColorHint(Color.TRANSPARENT);
        list.setBackgroundColor(0xffffffff);
        list.setSelector(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
        resultPanel.addView(list, new LinearLayout.LayoutParams(-1, 0, 1));

        final ArrayList<com.smartisanos.launcher.quicksearch.SearchIconBackend.IconRequest>
                iconRequests = new ArrayList<com.smartisanos.launcher.quicksearch.SearchIconBackend.IconRequest>();
        final boolean[] searchPageActive = new boolean[]{true};
        final SearchAdapter adapter = new SearchAdapter(activity, context, resources, visible,
                searchSession, iconRequests, searchPageActive);
        list.setAdapter(adapter);

        clearButton.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                if (query.getText() != null && query.getText().length() > 0) {
                    query.setText("");
                } else {
                    activity.finish();
                }
            }
        });

        activity.setContentView(root);
        final ViewTreeObserver.OnPreDrawListener firstDrawListener =
                new ViewTreeObserver.OnPreDrawListener() {
                    public boolean onPreDraw() {
                        ViewTreeObserver observer = root.getViewTreeObserver();
                        if (observer.isAlive()) {
                            observer.removeOnPreDrawListener(this);
                        }
                        qsPerf(searchSession, "QS_VIEW_VISIBLE");
                        return true;
                    }
                };
        root.getViewTreeObserver().addOnPreDrawListener(firstDrawListener);
        final boolean[] imeVisibleLogged = new boolean[]{false};
        root.getViewTreeObserver().addOnGlobalLayoutListener(
                new ViewTreeObserver.OnGlobalLayoutListener() {
                    public void onGlobalLayout() {
                        if (imeVisibleLogged[0] || root.getHeight() <= 0) {
                            return;
                        }
                        Rect visibleFrame = new Rect();
                        root.getWindowVisibleDisplayFrame(visibleFrame);
                        if (root.getRootView().getHeight() - visibleFrame.bottom
                                > root.getRootView().getHeight() * 0.15f) {
                            imeVisibleLogged[0] = true;
                            qsPerf(searchSession, "QS_IME_VISIBLE");
                            qsShow(searchSession, "QS_SHOW_IME_VISIBLE", null);
                            ViewTreeObserver observer = root.getViewTreeObserver();
                            if (observer.isAlive()) {
                                observer.removeOnGlobalLayoutListener(this);
                            }
                        }
                    }
                });
        query.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String text = s == null ? "" : s.toString();
                filterSearchEntries(text, all, visible, adapter);
                boolean searching = text.trim().length() > 0;
                emptyPanel.setVisibility(searching ? View.GONE : View.VISIBLE);
                resultPanel.setVisibility(searching ? View.VISIBLE : View.GONE);
            }

            public void afterTextChanged(Editable s) {
            }
        });
        query.requestFocus();
        final Runnable imeRequest = new Runnable() {
            public void run() {
                qsPerf(searchSession, "QS_IME_REQUEST");
                Object service = activity.getSystemService(Context.INPUT_METHOD_SERVICE);
                if (service instanceof InputMethodManager) {
                    ((InputMethodManager) service).showSoftInput(query, InputMethodManager.SHOW_IMPLICIT);
                }
            }
        };
        query.postDelayed(imeRequest, 250);

        final Context appContext = activity.getApplicationContext() == null
                ? activity : activity.getApplicationContext();
        new SearchPageBackendController(activity, appContext, root, query, commonApps, chipBox,
                all, visible, adapter, commonItemWidth, searchSession, iconRequests,
                searchPageActive, imeRequest).start();
    }

    private static View searchShortcut(final Activity activity, final SearchEntry entry, int itemWidth,
            final long searchSession,
            final ArrayList<com.smartisanos.launcher.quicksearch.SearchIconBackend.IconRequest> requests,
            final boolean[] pageActive) {
        LinearLayout item = new LinearLayout(activity);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER);
        item.setClickable(true);
        item.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                launchSearchEntry(activity, entry);
            }
        });

        ImageView icon = new ImageView(activity);
        icon.setImageDrawable(entry.icon);
        icon.setTag(entry.backendEntry == null ? null : entry.backendEntry.iconKey);
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        item.addView(icon, new LinearLayout.LayoutParams(dp(activity, 42), dp(activity, 42)));
        requestVisibleSearchIcon(activity, icon, entry, searchSession, requests, pageActive);

        TextView label = new TextView(activity);
        label.setText(entry.label);
        label.setTextSize(11);
        label.setTextColor(0xff2f3440);
        label.setGravity(Gravity.CENTER);
        label.setSingleLine(true);
        label.setEllipsize(TextUtils.TruncateAt.END);
        int labelWidth = Math.max(dp(activity, 58), Math.min(itemWidth - dp(activity, 8), dp(activity, 78)));
        LinearLayout.LayoutParams labelLp = new LinearLayout.LayoutParams(labelWidth, dp(activity, 24));
        labelLp.topMargin = dp(activity, 5);
        item.addView(label, labelLp);
        return item;
    }

    /**
     * Adds five frequently used normal apps to the fixed search-page row. Usage
     * data is collected by the already-running background loader; this method
     * creates no additional package scan, scroll listener, or delayed work.
     */
    static void addSearchCommonApps(final Activity activity, LinearLayout commonApps,
                                             ArrayList<SearchEntry> entries, int itemWidth,
                                             final long searchSession,
            ArrayList<com.smartisanos.launcher.quicksearch.SearchIconBackend.IconRequest> requests,
            boolean[] pageActive) {
        qsPerf(searchSession, "QS_COMMON_APPS_BIND_BEGIN");
        commonApps.removeAllViews();
        HashMap<String, Boolean> seenPackages = new HashMap<String, Boolean>();
        int added = 0;
        int decodedHits = 0;
        int encodedHits = 0;
        int asyncRequests = 0;
        int misses = 0;
        while (added < 5) {
            SearchEntry selected = null;
            for (int i = 0; i < entries.size(); i++) {
                SearchEntry entry = entries.get(i);
                if (entry == null || entry.isPinnedShortcut()
                        || seenPackages.containsKey(entry.packageName)) {
                    continue;
                }
                if (selected == null || entry.usageForegroundTime > selected.usageForegroundTime
                        || (entry.usageForegroundTime == selected.usageForegroundTime
                        && entry.label.compareToIgnoreCase(selected.label) < 0)) {
                    selected = entry;
                }
            }
            if (selected == null) {
                break;
            }
            seenPackages.put(selected.packageName, Boolean.TRUE);
            if (selected.icon != null) decodedHits++;
            else if (selected.backendEntry != null
                    && com.smartisanos.launcher.quicksearch.SearchIconBackend
                    .getEncoded(selected.backendEntry) != null) {
                encodedHits++;
                asyncRequests++;
            } else misses++;
            commonApps.addView(searchShortcut(activity, selected, itemWidth, searchSession,
                    requests, pageActive),
                    new LinearLayout.LayoutParams(itemWidth, -1));
            added++;
            if (added == 1) {
                qsPerf(searchSession, "QS_COMMON_FIRST_ICON_BOUND");
                if (selected.icon != null) {
                    qsShow(searchSession, "QS_SHOW_FIRST_ICON", "source=decoded_cache");
                }
            }
        }
        qsPerf(searchSession, "QS_COMMON_APPS_BOUND", "count=" + added);
        qsShow(searchSession, "QS_SHOW_ICON_CACHE", "scope=top5 visibleRequested=" + added
                + " decodedHits=" + decodedHits + " encodedHits=" + encodedHits
                + " asyncRequests=" + asyncRequests + " misses=" + misses);
        if (asyncRequests == 0) {
            qsShow(searchSession, "QS_SHOW_VISIBLE_ICONS_READY", "scope=top5");
        }
        commonApps.post(new Runnable() {
            public void run() {
                qsPerf(searchSession, "QS_COMMON_APPS_VISIBLE");
            }
        });
    }

    private static void requestVisibleSearchIcon(final Activity activity, final ImageView view,
            final SearchEntry entry, final long searchSession,
            ArrayList<com.smartisanos.launcher.quicksearch.SearchIconBackend.IconRequest> requests,
            final boolean[] pageActive) {
        if (entry == null || entry.icon != null || entry.backendEntry == null
                || com.smartisanos.launcher.quicksearch.SearchIconBackend
                .getEncoded(entry.backendEntry) == null) return;
        final String expectedKey = entry.backendEntry.iconKey;
        final long expectedGeneration =
                com.smartisanos.launcher.quicksearch.SearchIconBackend.getSourceGeneration();
        com.smartisanos.launcher.quicksearch.SearchIconBackend.IconRequest request =
                com.smartisanos.launcher.quicksearch.SearchIconBackend.requestDecoded(activity,
                entry.backendEntry,
                new com.smartisanos.launcher.quicksearch.SearchIconBackend.IconCallback() {
                    public void onIconReady(String iconKey, long generation, Bitmap bitmap) {
                        if (!pageActive[0] || bitmap == null || generation != expectedGeneration
                                || !expectedKey.equals(iconKey)
                                || !expectedKey.equals(view.getTag())) return;
                        Drawable drawable = new BitmapDrawable(activity.getResources(), bitmap);
                        entry.icon = drawable;
                        view.setImageDrawable(drawable);
                        qsShow(searchSession, "QS_SHOW_FIRST_ICON", "iconKey=" + iconKey);
                    }
                });
        if (request != null) requests.add(request);
    }

    static void addSearchHistoryChips(final Activity activity, LinearLayout chipBox,
                                              ArrayList<SearchEntry> entries) {
        LinearLayout row = null;
        int added = 0;
        for (int i = 0; i < entries.size() && added < 8; i++) {
            final SearchEntry entry = entries.get(i);
            if (entry.historyRank < 0) {
                continue;
            }
            if (added % 4 == 0) {
                row = new LinearLayout(activity);
                row.setGravity(Gravity.LEFT);
                chipBox.addView(row, new LinearLayout.LayoutParams(-1, dp(activity, 40)));
            }
            LinearLayout chip = new LinearLayout(activity);
            chip.setOrientation(LinearLayout.HORIZONTAL);
            chip.setGravity(Gravity.CENTER);
            chip.setPadding(dp(activity, 10), 0, dp(activity, 12), 0);
            chip.setBackground(roundedDrawable(0xffffffff, 0xffd8dde4, dp(activity, 8)));
            ImageView icon = new ImageView(activity);
            icon.setImageDrawable(entry.icon);
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(activity, 20), dp(activity, 20));
            iconLp.rightMargin = dp(activity, 7);
            chip.addView(icon, iconLp);

            TextView text = new TextView(activity);
            text.setText(entry.label);
            text.setSingleLine(true);
            text.setEllipsize(TextUtils.TruncateAt.END);
            text.setTextSize(14);
            text.setTextColor(0xff565d68);
            text.setGravity(Gravity.CENTER_VERTICAL);
            chip.addView(text, new LinearLayout.LayoutParams(-2, -1));
            chip.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    launchSearchEntry(activity, entry);
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, dp(activity, 30));
            lp.leftMargin = dp(activity, 4);
            lp.rightMargin = dp(activity, 4);
            if (row != null) {
                row.addView(chip, lp);
            }
            added++;
        }
    }
}
