package com.smartisanos.launcher.theme;

import android.app.Activity;
import android.content.pm.ResolveInfo;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AbsListView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.smartisanos.home.settings.icons.IconPreviewRepository;
import com.smartisanos.launcher.data.redirectIcon.RedirectIconInfo;

import static com.smartisanos.launcher.theme.MaintainedLauncherSettingsHost.*;

/**
 * Display-only row creation, binding, and recycling delegate for the app icon
 * list.
 * Owns no caches, icon sources, grouping state, or session lifecycle.
 */
final class AppIconRowRenderer {
    interface Callbacks {
        Drawable loadOfficialIcon(ResolveInfo resolveInfo);

        Drawable loadManagedIcon(ResolveInfo resolveInfo);

        void onSelectOriginal(View rowView, RedirectIconInfo info);

        void onOpenIconChoice(View rowView, RedirectIconInfo info);
    }

    private final Activity activity;
    private final SettingsResourceContext context;
    private final Resources resources;
    private final LayoutInflater inflater;
    private final Callbacks callbacks;

    AppIconRowRenderer(Activity activity, SettingsResourceContext context, Resources resources,
            LayoutInflater inflater, Callbacks callbacks) {
        this.activity = activity;
        this.context = context;
        this.resources = resources;
        this.inflater = inflater;
        this.callbacks = callbacks;
    }

    static String cardBackgroundFor(boolean first, boolean last) {
        if (first && last)
            return "selector_setting_sub_item_bg_single";
        if (first)
            return "selector_setting_sub_item_bg_top";
        if (last)
            return "selector_setting_sub_item_bg_bottom";
        return "selector_setting_sub_item_bg_middle";
    }

    View bindSectionHeader(View convertView, ViewGroup parent, String title) {
        LinearLayout header = convertView instanceof LinearLayout ? (LinearLayout) convertView
                : createSectionHeader();
        ((TextView) header.getChildAt(0)).setText(title);
        SettingsAppearance.updateAttachedAppearance(activity, resources, parent, header);
        return header;
    }

    View bindAppRow(View convertView, ViewGroup parent, final RedirectIconInfo info,
            final ResolveInfo resolveInfo, final IconPreviewRepository previews,
            final IconPreviewRepository.RequestSession requestSession,
            final IconPreviewRepository.IconRenderKey officialKey,
            final IconPreviewRepository.IconRenderKey effectiveKey,
            boolean hasCandidate, String label, String cardBackground,
            final int bindGeneration) {
        if (convertView == null) {
            convertView = createIconRow(parent);
        }
        final View rowView = convertView;
        IconRowHolder existingHolder = convertView.getTag() instanceof IconRowHolder
                ? (IconRowHolder) convertView.getTag()
                : null;
        final IconRowHolder holder = existingHolder == null ? new IconRowHolder(convertView) : existingHolder;
        if (existingHolder == null)
            convertView.setTag(holder);

        SettingsAppearance.restore(convertView);
        setBackground(convertView, resources, cardBackground);

        holder.boundOfficialKey = officialKey;
        holder.boundPackageName = info.packageName;
        holder.boundComponentName = info.componentName;
        holder.bindGeneration = bindGeneration;
        previews.request(requestSession, officialKey, IconPreviewRepository.Priority.P0_VISIBLE,
                new IconPreviewRepository.DrawableLoader() {
                    public Drawable load() {
                        return callbacks.loadOfficialIcon(resolveInfo);
                    }
                },
                new IconPreviewRepository.Callback() {
                    public void onIconReady(String key, Bitmap bitmap) {
                        if ((requestSession != null && !previews.isSessionActive(requestSession))
                                || holder.boundOfficialKey == null
                                || !key.equals(String.valueOf(holder.boundOfficialKey))
                                || bindGeneration != holder.bindGeneration)
                            return;
                        if (holder.officialIcon != null && bitmap != null) {
                            holder.officialIcon.setImageBitmap(bitmap);
                        }
                    }
                });
        Drawable official = previews.cachedDrawable(officialKey);
        if (holder.officialIcon != null)
            holder.officialIcon.setImageDrawable(official);

        final boolean isRightSelected = hasCandidate;
        holder.boundEffectiveKey = hasCandidate ? effectiveKey : null;
        if (holder.unofficialIcon != null) {
            holder.unofficialIcon.setImageDrawable(
                    hasCandidate ? previews.cachedDrawable(effectiveKey) : null);
        }
        if (hasCandidate) {
            previews.request(requestSession, effectiveKey, IconPreviewRepository.Priority.P0_VISIBLE,
                    new IconPreviewRepository.DrawableLoader() {
                        public Drawable load() {
                            return callbacks.loadManagedIcon(resolveInfo);
                        }
                    },
                    new IconPreviewRepository.Callback() {
                        public void onIconReady(String key, Bitmap bitmap) {
                            if ((requestSession != null && !previews.isSessionActive(requestSession))
                                    || holder.boundEffectiveKey == null
                                    || !key.equals(String.valueOf(holder.boundEffectiveKey))
                                    || bindGeneration != holder.bindGeneration)
                                return;
                            if (holder.unofficialIcon != null) {
                                holder.unofficialIcon.setImageBitmap(bitmap);
                            }
                        }
                    });
        }

        if (hasCandidate) {
            if (holder.unofficialLayout != null)
                holder.unofficialLayout.setVisibility(View.VISIBLE);
            if (holder.officialFrame != null) {
                holder.officialFrame.setVisibility(isRightSelected ? View.GONE : View.VISIBLE);
            }
            if (holder.unofficialFrame != null) {
                holder.unofficialFrame.setVisibility(isRightSelected ? View.VISIBLE : View.GONE);
            }
        } else {
            if (holder.unofficialLayout != null)
                holder.unofficialLayout.setVisibility(View.GONE);
            if (holder.officialFrame != null)
                holder.officialFrame.setVisibility(View.VISIBLE);
            if (holder.unofficialFrame != null)
                holder.unofficialFrame.setVisibility(View.GONE);
        }

        bindIconClick(holder.officialLayout, info, new View.OnClickListener() {
            public void onClick(View v) {
                callbacks.onSelectOriginal(rowView, info);
            }
        });
        bindIconClick(holder.unofficialLayout, info, new View.OnClickListener() {
            public void onClick(View v) {
                callbacks.onOpenIconChoice(rowView, info);
            }
        });
        convertView.setClickable(true);
        convertView.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                callbacks.onOpenIconChoice(rowView, info);
            }
        });

        if (holder.appName != null) {
            holder.appName.setText(label == null ? info.packageName : label);
        }
        if (holder.authorName != null) {
            holder.authorName.setText(isRightSelected
                    ? getString(resources, "unofficial_icon", "改进版图标")
                    : getString(resources, "official_icon", "默认图标"));
        }
        SettingsAppearance.updateAttachedAppearance(activity, resources, parent, convertView);
        return convertView;
    }

    private LinearLayout createSectionHeader() {
        LinearLayout header = new LinearLayout(context);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setClickable(false);
        header.setFocusable(false);
        header.setBackgroundColor(0x00ffffff);
        header.setPadding(0, 0, 0, 0);
        header.setLayoutParams(new AbsListView.LayoutParams(-1, dp(activity, 42)));
        TextView title = settingsSectionHeader(context, resources, "");
        title.setClickable(false);
        header.addView(title, new LinearLayout.LayoutParams(-1, -1));
        return header;
    }

    private View createIconRow(ViewGroup parent) {
        int layoutId = resources.getIdentifier("app_icon_settings_item_layout", "layout", SETTINGS_PKG);
        View row = layoutId == 0 ? new LinearLayout(activity) : inflater.inflate(layoutId, parent, false);
        row.setLayoutParams(new AbsListView.LayoutParams(-1, dp(activity, 92)));
        View officialFrame = byId(row, resources, "official_icon_frame");
        View unofficialFrame = byId(row, resources, "unofficial_icon_frame");
        if (officialFrame != null) {
            officialFrame.setVisibility(View.INVISIBLE);
        }
        if (unofficialFrame != null) {
            unofficialFrame.setVisibility(View.INVISIBLE);
        }
        if (row instanceof RelativeLayout) {
            RelativeLayout relative = (RelativeLayout) row;
            ImageView arrow = new ImageView(context);
            arrow.setId(View.generateViewId());
            int arrowId = resources.getIdentifier("zz_pro3_item_arrow", "drawable", SETTINGS_PKG);
            if (arrowId == 0) {
                arrowId = resources.getIdentifier("setting_next", "drawable", SETTINGS_PKG);
            }
            if (arrowId != 0) {
                arrow.setImageDrawable(resources.getDrawable(arrowId));
            }
            arrow.setScaleType(ImageView.ScaleType.CENTER);
            RelativeLayout.LayoutParams arrowLp = new RelativeLayout.LayoutParams(-2, -2);
            arrowLp.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
            arrowLp.addRule(RelativeLayout.CENTER_VERTICAL);
            arrowLp.rightMargin = dp(activity, 18);
            relative.addView(arrow, arrowLp);
            View author = byId(row, resources, "author_info_layout");
            if (author != null && author.getLayoutParams() instanceof RelativeLayout.LayoutParams) {
                RelativeLayout.LayoutParams lp = (RelativeLayout.LayoutParams) author.getLayoutParams();
                lp.addRule(RelativeLayout.LEFT_OF, arrow.getId());
                lp.rightMargin = dp(activity, 10);
                author.setLayoutParams(lp);
            }
        }
        return row;
    }

    private void bindIconClick(View target, RedirectIconInfo info, View.OnClickListener listener) {
        if (target != null) {
            target.setTag(info);
            target.setClickable(true);
            target.setFocusable(false);
            target.setOnClickListener(listener);
            if (target instanceof ViewGroup) {
                ((ViewGroup) target).setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);
            }
        }
    }

    final class IconRowHolder {
        final ImageView officialIcon;
        final ImageView unofficialIcon;
        final View officialFrame;
        final View unofficialFrame;
        final View officialLayout;
        final View unofficialLayout;
        final TextView appName;
        final TextView authorName;
        IconPreviewRepository.IconRenderKey boundOfficialKey;
        IconPreviewRepository.IconRenderKey boundEffectiveKey;
        String boundPackageName;
        String boundComponentName;
        int bindGeneration;

        IconRowHolder(View row) {
            officialIcon = (ImageView) byId(row, resources, "official_icon");
            unofficialIcon = (ImageView) byId(row, resources, "unofficial_icon");
            officialFrame = byId(row, resources, "official_icon_frame");
            unofficialFrame = byId(row, resources, "unofficial_icon_frame");
            officialLayout = byId(row, resources, "official_icon_layout");
            unofficialLayout = byId(row, resources, "unofficial_icon_layout");
            appName = (TextView) byId(row, resources, "app_name");
            authorName = (TextView) byId(row, resources, "icon_author_name");
        }
    }
}
