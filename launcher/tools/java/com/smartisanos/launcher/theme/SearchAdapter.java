package com.smartisanos.launcher.theme;

import android.app.Activity;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.text.SpannableString;
import android.text.Spanned;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.AbsListView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;

import static com.smartisanos.launcher.theme.MaintainedLauncherSettingsHost.*;

final class SearchAdapter extends BaseAdapter {
    private final Activity activity;
    private final SettingsResourceContext context;
    private final Resources resources;
    private final ArrayList<SearchEntry> entries;
    private final long searchSession;
    private final ArrayList<com.smartisanos.launcher.quicksearch.SearchIconBackend.IconRequest>
            iconRequests;
    private final boolean[] pageActive;
    private boolean firstResultBoundLogged;
    private boolean firstIconBoundLogged;
    private boolean resultsVisibleLogged;
    private long bindGeneration;
    private int pendingVisibleIcons;
    private String query = "";

    SearchAdapter(Activity activity, SettingsResourceContext context, Resources resources,
                  ArrayList<SearchEntry> entries, long searchSession,
            ArrayList<com.smartisanos.launcher.quicksearch.SearchIconBackend.IconRequest>
            iconRequests, boolean[] pageActive) {
        this.activity = activity;
        this.context = context;
        this.resources = resources;
        this.entries = entries;
        this.searchSession = searchSession;
        this.iconRequests = iconRequests;
        this.pageActive = pageActive;
    }

    public int getCount() {
        return entries.size();
    }

    public Object getItem(int position) {
        return entries.get(position);
    }

    public long getItemId(int position) {
        return position;
    }

    void setQuery(String query) {
        this.query = query == null ? "" : query.trim().toLowerCase();
    }

    public View getView(int position, View convertView, ViewGroup parent) {
        final SearchEntry entry = entries.get(position);
        View row = convertView;
        SearchRowHolder holder;
        if (row == null) {
            row = createSearchResultRow(activity);
            holder = new SearchRowHolder((ImageView) row.findViewById(0x53500101),
                    (TextView) row.findViewById(0x53500102));
            row.setTag(holder);
        } else {
            holder = (SearchRowHolder) row.getTag();
        }
        final SearchRowHolder boundHolder = holder;
        final long token = ++bindGeneration;
        boundHolder.bindToken = token;
        boundHolder.boundIconKey = entry.backendEntry == null
                ? null : entry.backendEntry.iconKey;

        ImageView icon = holder.icon;
        if (icon != null) {
            icon.setVisibility(View.VISIBLE);
            icon.setImageDrawable(entry.icon);
            if (entry.icon != null && !firstIconBoundLogged) {
                firstIconBoundLogged = true;
                qsPerf(searchSession, "QS_FIRST_ICON_BOUND");
                qsShow(searchSession, "QS_SHOW_FIRST_ICON", "source=decoded_cache");
            } else if (entry.icon == null && entry.backendEntry != null
                    && com.smartisanos.launcher.quicksearch.SearchIconBackend
                    .getEncoded(entry.backendEntry) != null) {
                pendingVisibleIcons++;
                final long sourceGeneration =
                        com.smartisanos.launcher.quicksearch.SearchIconBackend
                        .getSourceGeneration();
                com.smartisanos.launcher.quicksearch.SearchIconBackend.IconRequest request =
                        com.smartisanos.launcher.quicksearch.SearchIconBackend.requestDecoded(
                        activity, entry.backendEntry,
                        new com.smartisanos.launcher.quicksearch.SearchIconBackend.IconCallback() {
                            public void onIconReady(String iconKey, long generation,
                                    Bitmap bitmap) {
                                pendingVisibleIcons = Math.max(0, pendingVisibleIcons - 1);
                                if (pageActive[0] && bitmap != null
                                        && generation == sourceGeneration
                                        && boundHolder.bindToken == token
                                        && iconKey.equals(boundHolder.boundIconKey)) {
                                    Drawable drawable = new BitmapDrawable(
                                            activity.getResources(), bitmap);
                                    entry.icon = drawable;
                                    boundHolder.icon.setImageDrawable(drawable);
                                    if (!firstIconBoundLogged) {
                                        firstIconBoundLogged = true;
                                        qsShow(searchSession, "QS_SHOW_FIRST_ICON",
                                                "source=async_encoded");
                                    }
                                }
                                if (pendingVisibleIcons == 0) {
                                    qsShow(searchSession,
                                            "QS_SHOW_VISIBLE_ICONS_READY", null);
                                }
                            }
                        });
                if (request != null) {
                    iconRequests.add(request);
                } else {
                    pendingVisibleIcons = Math.max(0, pendingVisibleIcons - 1);
                }
            }
        }

        TextView label = holder.label;
        if (label != null) {
            label.setText(highlightMatch(entry.label, query));
            label.setSingleLine(true);
            if (!firstResultBoundLogged) {
                firstResultBoundLogged = true;
                qsPerf(searchSession, "QS_FIRST_RESULT_BOUND");
            }
        }

        if (!resultsVisibleLogged) {
            resultsVisibleLogged = true;
            row.post(new Runnable() {
                public void run() {
                    qsPerf(searchSession, "QS_RESULTS_VISIBLE");
                }
            });
        }

        row.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                launchSearchEntry(activity, entry);
            }
        });
        return row;
    }

    void cancelIconRequests() {
        for (com.smartisanos.launcher.quicksearch.SearchIconBackend.IconRequest request
                : iconRequests) {
            if (request != null) request.cancel();
        }
        pendingVisibleIcons = 0;
    }

    private static final class SearchRowHolder {
        final ImageView icon;
        final TextView label;
        String boundIconKey;
        long bindToken;

        SearchRowHolder(ImageView icon, TextView label) {
            this.icon = icon;
            this.label = label;
        }
    }

    private static View createSearchResultRow(Activity activity) {
        LinearLayout row = new LinearLayout(activity);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(activity, 27), 0, dp(activity, 24), 0);
        row.setMinimumHeight(dp(activity, 56));
        row.setLayoutParams(new AbsListView.LayoutParams(-1, dp(activity, 56)));
        row.setBackground(searchRowBackground());

        ImageView icon = new ImageView(activity);
        icon.setId(0x53500101);
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(dp(activity, 42), dp(activity, 42));
        row.addView(icon, iconLp);

        TextView label = new TextView(activity);
        label.setId(0x53500102);
        label.setSingleLine(true);
        label.setIncludeFontPadding(false);
        label.setTextColor(0xff333743);
        label.setTextSize(15);
        label.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams labelLp = new LinearLayout.LayoutParams(0, -1, 1);
        labelLp.leftMargin = dp(activity, 17);
        row.addView(label, labelLp);
        return row;
    }

    private static Drawable searchRowBackground() {
        android.graphics.drawable.StateListDrawable states = new android.graphics.drawable.StateListDrawable();
        GradientDrawable pressed = new GradientDrawable();
        pressed.setColor(0xfff1f2f3);
        pressed.setStroke(1, 0xffe6e8eb);
        GradientDrawable normal = new GradientDrawable();
        normal.setColor(0xffffffff);
        normal.setStroke(1, 0xffececef);
        states.addState(new int[]{android.R.attr.state_pressed}, pressed);
        states.addState(new int[]{}, normal);
        return states;
    }

    private static CharSequence highlightMatch(String label, String query) {
        if (label == null || query == null || query.length() == 0) {
            return label;
        }
        String lower = label.toLowerCase();
        int index = lower.indexOf(query.toLowerCase());
        if (index < 0) {
            return label;
        }
        android.text.SpannableString span = new android.text.SpannableString(label);
        span.setSpan(new android.text.style.ForegroundColorSpan(0xffd94b45),
                index, Math.min(label.length(), index + query.length()),
                android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return span;
    }
}
