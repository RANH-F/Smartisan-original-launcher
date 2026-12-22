package com.smartisanos.launcher.theme;

import android.app.Activity;
import android.content.res.Resources;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import static com.smartisanos.launcher.theme.MaintainedLauncherSettingsHost.*;

final class PageFlipAdapter extends BaseAdapter {
    private final Activity activity;
    private final SettingsResourceContext context;
    private final Resources resources;
    private final String[] names;
    private final int[] values = new int[]{0, 3, 4, 6};
    private final String[] thumbnails = new String[]{
            "flip_animation_thumbnail_default",
            "flip_animation_thumbnail_grid_flip",
            "flip_animation_thumbnail_shutter",
            "flip_animation_thumbnail_cut_card"
    };
    private final String[] previews = new String[]{
            "flip_animation_default",
            "flip_animation_grid_flip",
            "flip_animation_shutter",
            "flip_animation_cut_card"
    };
    private int selected;

    PageFlipAdapter(Activity activity, SettingsResourceContext context, Resources resources) {
        this.activity = activity;
        this.context = context;
        this.resources = resources;
        int arrayId = resources.getIdentifier("page_flip_anim_name", "array", SETTINGS_PKG);
        this.names = arrayId == 0
                ? new String[]{"默认动画", "立体翻转", "百叶窗", "切牌"}
                : resources.getStringArray(arrayId);
        int current = readPageAnimation(activity);
        this.selected = 0;
        for (int i = 0; i < values.length; i++) {
            if (values[i] == current) {
                this.selected = i;
                break;
            }
        }
    }

    public int getCount() {
        return Math.min(names.length, values.length);
    }

    public Object getItem(int position) {
        return names[position];
    }

    public long getItemId(int position) {
        return position;
    }

    public View getView(int position, View convertView, android.view.ViewGroup parent) {
        if (convertView == null) {
            int layoutId = resources.getIdentifier("gridview_chooser_item_layout", "layout", SETTINGS_PKG);
            convertView = LayoutInflater.from(activity).cloneInContext(context).inflate(layoutId, parent, false);
        }
        ImageView icon = (ImageView) byId(convertView, resources, "icon");
        ImageView checked = (ImageView) byId(convertView, resources, "checked_image");
        TextView name = (TextView) byId(convertView, resources, "name");
        TextView current = (TextView) byId(convertView, resources, "current");

        if (icon != null) {
            int thumbId = drawable(resources, thumbnails[position]);
            if (thumbId != 0) {
                icon.setImageResource(thumbId);
            }
        }
        if (name != null) {
            name.setText(names[position]);
        }
        if (checked != null) {
            checked.setVisibility(position == selected ? View.VISIBLE : View.GONE);
        }
        if (current != null) {
            current.setVisibility(position == selected ? View.VISIBLE : View.GONE);
        }
        bindGridCellAppearance(convertView, position, getCount());
        return convertView;
    }

    void setSelected(int position) {
        selected = position;
        notifyDataSetChanged();
    }

    int getSelected() {
        return selected;
    }

    int valueAt(int position) {
        return values[position];
    }

    String nameAt(int position) {
        return names[position];
    }

    String previewAt(int position) {
        return previews[position];
    }
}
