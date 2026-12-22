package com.smartisanos.launcher.theme;

import android.app.Activity;
import android.app.DownloadManager;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import java.util.ArrayList;

import static com.smartisanos.launcher.theme.MaintainedLauncherSettingsHost.*;

final class ThemePreviewAdapter extends BaseAdapter {
    private final Activity activity;
    private final SettingsResourceContext context;
    private final Resources resources;
    private final boolean local;
    private final ArrayList<ThemeEntry> entries;
    private String currentThemeId;
    private final int itemLayoutId, previewId, nameId, downloadingId, progressId, checkedId, fallbackId;
    private ThemeListState state;

    ThemePreviewAdapter(Activity activity, SettingsResourceContext context, Resources resources, boolean local,
                        ThemeListState initialState) {
        this.activity = activity;
        this.context = context;
        this.resources = resources;
        this.local = local;
        this.entries = new ArrayList<ThemeEntry>(themeEntriesFor(initialState, local));
        this.state = initialState;
        this.currentThemeId = initialState.currentThemeId;
        itemLayoutId = resources.getIdentifier("theme_preview_block", "layout", SETTINGS_PKG);
        previewId = resources.getIdentifier("theme_preview_block", "id", SETTINGS_PKG);
        nameId = resources.getIdentifier("theme_name_preview", "id", SETTINGS_PKG);
        downloadingId = resources.getIdentifier("theme_downloading_text", "id", SETTINGS_PKG);
        progressId = resources.getIdentifier("theme_block_downloading_progress", "id", SETTINGS_PKG);
        checkedId = resources.getIdentifier("checked_image", "id", SETTINGS_PKG);
        fallbackId = drawable(resources, "theme_preview_phone_black");
    }

    public int getCount() {
        int size = entries.size();
        return state.fillThemeGrid ? size + (size & 1) : size;
    }

    public Object getItem(int position) {
        return entryAt(position);
    }

    public long getItemId(int position) {
        return position;
    }

    ThemeEntry entryAt(int position) {
        if (position < 0 || position >= getCount() || entries.isEmpty()) return null;
        return entries.get(position == entries.size() ? 0 : position);
    }

    void applyState(ThemeListState updated) {
        state = updated;
        currentThemeId = updated.currentThemeId;
        entries.clear();
        entries.addAll(themeEntriesFor(updated, local));
        super.notifyDataSetChanged();
    }

    public View getView(int position, View convertView, android.view.ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(activity).cloneInContext(context).inflate(itemLayoutId, parent, false);
        }
        ThemeEntry entry = entryAt(position);
        if (entry == null) {
            return convertView;
        }
        ImageView preview = (ImageView) convertView.findViewById(previewId);
        TextView name = (TextView) convertView.findViewById(nameId);
        TextView downloading = (TextView) convertView.findViewById(downloadingId);
        View progress = convertView.findViewById(progressId);
        if (preview != null) {
            String previewKey = entry.id + "#" + readLauncherMode(activity);
            Bitmap bitmap = cachedThemePreviewBitmap(activity, entry.id);
            if (bitmap != null) {
                preview.setImageBitmap(bitmap);
                preview.setTag("loaded:" + previewKey);
            } else if (!("loaded:" + previewKey).equals(preview.getTag())) {
                preview.setTag("pending:" + previewKey);
                if (fallbackId != 0) {
                    preview.setImageResource(fallbackId);
                }
                requestThemePreview(activity, entry.id, preview);
            }
        }
        if (name != null) {
            name.setText(themeDisplayName(resources, entry));
        }

        boolean installed = state.installed.contains(entry.pkg);
        int[] prog = state.downloads.get(entry.pkg);

        boolean current = entry.id.equals(currentThemeId);
        if (installed) {
            if (downloading != null) {
                downloading.setText(current
                        ? getString(resources, "current_theme_tag", "当前") : "");
                downloading.setVisibility(current ? View.VISIBLE : View.GONE);
            }
            if (progress != null) {
                progress.setVisibility(View.GONE);
            }
        } else if (prog != null) {
            if (prog != null) {
                int status = prog[0];
                int downloadedBytes = prog[1];
                int totalBytes = prog[2];
                if (status == DownloadManager.STATUS_SUCCESSFUL) {
                    if (downloading != null) {
                        downloading.setText("待安装");
                        downloading.setVisibility(View.VISIBLE);
                    }
                    if (progress != null) {
                        progress.setVisibility(View.GONE);
                    }
                } else if (status == DownloadManager.STATUS_RUNNING || status == DownloadManager.STATUS_PENDING) {
                    if (downloading != null) {
                        int percent = totalBytes > 0 ? Math.max(1, Math.min(99, downloadedBytes * 100 / totalBytes)) : 1;
                        downloading.setText("下载中: " + percent + "%");
                        downloading.setVisibility(View.VISIBLE);
                    }
                    if (progress != null) {
                        progress.setVisibility(View.VISIBLE);
                    }
                } else {
                    if (downloading != null) {
                        downloading.setText("");
                        downloading.setVisibility(View.GONE);
                    }
                    if (progress != null) {
                        progress.setVisibility(View.GONE);
                    }
                }
            } else {
                if (downloading != null) {
                    downloading.setText("");
                    downloading.setVisibility(View.GONE);
                }
                if (progress != null) {
                    progress.setVisibility(View.GONE);
                }
            }
        } else {
            if (downloading != null) {
                downloading.setText("");
                downloading.setVisibility(View.GONE);
            }
            if (progress != null) {
                progress.setVisibility(View.GONE);
            }
        }

        ImageView checked = (ImageView) convertView.findViewById(checkedId);
        if (checked != null) {
            checked.setVisibility(current ? View.VISIBLE : View.GONE);
        }
        bindGridCellAppearance(convertView, position, getCount());
        return convertView;
    }
}
