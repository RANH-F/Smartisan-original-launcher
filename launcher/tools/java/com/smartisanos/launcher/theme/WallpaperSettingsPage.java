package com.smartisanos.launcher.theme;

import android.app.Activity;
import android.content.res.Resources;
import android.view.View;
import android.widget.GridView;
import android.widget.ListView;

import static com.smartisanos.launcher.theme.MaintainedLauncherSettingsHost.*;

final class WallpaperSettingsPage {
    private WallpaperSettingsPage() {}

    static void showWallpaperPage(final Activity activity) {
        logOperation(activity, "PAGE", "show_wallpaper");
        try {
            armSettingsClickGuard();
            tuneWindow(activity);
            SettingsResourceContext context = createSettingsContext(activity);
            Resources resources = context.getResources();
            View root = inflate(activity, context, "app_icon_settings_layout");
            bindBackTitle(activity, resources, root, "view_title", getString(resources, "launcher_wallpaper_setting_text", "桌面壁纸"),
                    "WALLPAPER", backToMainAction(activity));
            ListView list = asList(find(resources, root, "icons_list_view"));
            if (list != null) {
                final SimpleTextAdapter adapter = new SimpleTextAdapter(activity, resources,
                        new String[]{
                                getString(resources, "launcher_wallpaper_pick_text", "选择图片"),
                                getString(resources, "launcher_wallpaper_restore_default_text", "恢复默认壁纸")
                        },
                        new String[]{
                                "从系统图片选择器选择桌面壁纸",
                                "恢复锤子桌面内置背景"
                        });
                View wallpaperScroll = replaceSimpleListWithScroll(activity, context, resources, list, adapter,
                        new View.OnClickListener[]{
                                new View.OnClickListener() {
                                    public void onClick(View v) {
                                        pickWallpaper(activity);
                                    }
                                },
                                new View.OnClickListener() {
                                    public void onClick(View v) {
                                        restoreDefaultWallpaper(activity);
                                    }
                                }
                        });
                if (isTransparentThemeEnabled(activity)) {
                    addWallpaperBlurSwitch(activity, context, resources, wallpaperScroll);
                }
            }
            tuneScrollBars(root);
            setSettingsContentView(activity, context, resources, root, true);
        } catch (Throwable t) {
            showFailure(activity, t);
        }
    }

    static void showPageFlipPage(final Activity activity) {
        try {
            tuneWindow(activity);
            SettingsResourceContext context = createSettingsContext(activity);
            Resources resources = context.getResources();

            View root = inflate(activity, context, "launcher_anim_chooser_layout");
            bindBackTitle(activity, resources, root, "view_title", getString(resources, "flip_anim_title", "桌面翻页动画"),
                    "PAGE_FLIP", backToMainAction(activity));
            GridView grid = asGrid(find(resources, root, "grid_view"));
            if (grid != null) {
                final PageFlipAdapter adapter = new PageFlipAdapter(activity, context, resources);
                grid.setNumColumns(2);
                grid.setVerticalSpacing(0);
                grid.setHorizontalSpacing(0);
                grid.setSelector(android.R.color.transparent);
                grid.setPadding(dp(activity, 12), dp(activity, 42), dp(activity, 12), 0);
                grid.setClipToPadding(false);
                grid.setAdapter(adapter);
                grid.setOnItemClickListener(new android.widget.AdapterView.OnItemClickListener() {
                    public void onItemClick(android.widget.AdapterView<?> parent, View view, int position, long id) {
                        if (position >= 0 && position < adapter.getCount()) {
                            adapter.setSelected(position);
                            savePageAnimation(activity, adapter.valueAt(position));
                        }
                    }
                });
            }
            tuneScrollBars(root);
            setSettingsContentView(activity, context, resources, root, true);
        } catch (Throwable t) {
            showFailure(activity, t);
        }
    }
}
