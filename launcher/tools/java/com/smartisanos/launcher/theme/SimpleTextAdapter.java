package com.smartisanos.launcher.theme;

import android.content.Context;
import android.content.res.Resources;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.AbsListView;
import android.widget.LinearLayout;
import android.widget.TextView;

import static com.smartisanos.launcher.theme.MaintainedLauncherSettingsHost.*;

final class SimpleTextAdapter extends BaseAdapter {
    private final Context context;
    private final Resources resources;
    private final String[] titles;
    private final String[] subtitles;

    SimpleTextAdapter(Context context, Resources resources, String[] titles, String[] subtitles) {
        this.context = context;
        this.resources = resources;
        this.titles = titles;
        this.subtitles = subtitles;
    }

    public int getCount() {
        return titles.length;
    }

    public Object getItem(int position) {
        return titles[position];
    }

    public long getItemId(int position) {
        return position;
    }

    public View getView(int position, View convertView, android.view.ViewGroup parent) {
        LinearLayout row;
        if (convertView instanceof LinearLayout) {
            row = (LinearLayout) convertView;
        } else {
            row = new LinearLayout(context);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(context, 30), 0, dp(context, 30), 0);
            row.setLayoutParams(new AbsListView.LayoutParams(-1, dp(context, 86)));
        }
        row.removeAllViews();
        TextView title = text(context, titles[position], 20, 0xff333333, false);
        TextView subtitle = text(context, subtitles[position], 14, 0xff999999, false);
        row.addView(title, new LinearLayout.LayoutParams(-1, -2));
        row.addView(subtitle, new LinearLayout.LayoutParams(-1, -2));
        row.setBackgroundColor(0xfff7f7f7);
        return row;
    }

    private String backgroundFor(int position, int count) {
        if (count == 1) return "selector_setting_sub_item_bg_single";
        if (position == 0) return "selector_setting_sub_item_bg_top";
        if (position == count - 1) return "selector_setting_sub_item_bg_bottom";
        return "selector_setting_sub_item_bg_middle";
    }
}
