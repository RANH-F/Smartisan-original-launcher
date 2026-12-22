package com.smartisanos.launcher.theme;

import android.app.Activity;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;

import static com.smartisanos.launcher.theme.MaintainedLauncherSettingsHost.*;

/**
 * Shared Nut Pro 3 standalone settings subpage presentation builder.
 * Provides title + shadow shell, single-choice radio cards, secondary action rows,
 * and text-input pages inside the existing SettingsSession stack.
 */
final class SettingsSubpageBuilder {
    private SettingsSubpageBuilder() {
    }

    static final class Shell {
        final SettingsResourceContext context;
        final Resources resources;
        final RelativeLayout root;
        final View titleBar;
        final ScrollView scroll;
        final LinearLayout content;

        Shell(SettingsResourceContext context, Resources resources, RelativeLayout root,
                View titleBar, ScrollView scroll, LinearLayout content) {
            this.context = context;
            this.resources = resources;
            this.root = root;
            this.titleBar = titleBar;
            this.scroll = scroll;
            this.content = content;
        }
    }

    static final class CheckRow {
        final RelativeLayout view;
        final TextView titleView;
        final TextView subtitleView;
        final ImageView checkView;

        CheckRow(RelativeLayout view, TextView titleView, TextView subtitleView, ImageView checkView) {
            this.view = view;
            this.titleView = titleView;
            this.subtitleView = subtitleView;
            this.checkView = checkView;
        }

        void setChecked(boolean checked) {
            view.setSelected(checked);
            checkView.setVisibility(checked ? View.VISIBLE : View.INVISIBLE);
        }
    }

    interface InputCallback {
        boolean onConfirm(EditText input, String value);
    }

    static Shell createShell(Activity activity, String titleText, String pageKey, Runnable backAction)
            throws Exception {
        tuneWindow(activity);
        SettingsResourceContext context = createSettingsContext(activity);
        Resources resources = context.getResources();

        RelativeLayout root = new RelativeLayout(context);
        root.setFitsSystemWindows(true);
        setBackground(root, resources, "background");

        View titleBar = inflate(activity, context, "title_layout");
        titleBar.setId(View.generateViewId());
        root.addView(titleBar, new RelativeLayout.LayoutParams(-1, -2));
        bindTitleBar(activity, resources, root, titleText, pageKey, backAction);
        View tvTitle = find(resources, titleBar, "tv_title");
        if (tvTitle instanceof TextView) {
            RelativeLayout.LayoutParams tlp = new RelativeLayout.LayoutParams(-2, -2);
            tlp.addRule(RelativeLayout.CENTER_IN_PARENT);
            tvTitle.setLayoutParams(tlp);
            ((TextView) tvTitle).setMaxWidth(dp(context, 220));
            ((TextView) tvTitle).setSingleLine(true);
            ((TextView) tvTitle).setEllipsize(TextUtils.TruncateAt.END);
        }

        ScrollView scroll = new ScrollView(context);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setOverScrollMode(View.OVER_SCROLL_ALWAYS);
        RelativeLayout.LayoutParams scrollLp = new RelativeLayout.LayoutParams(-1, -1);
        scrollLp.addRule(RelativeLayout.BELOW, titleBar.getId());
        root.addView(scroll, scrollLp);

        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setClipChildren(false);
        content.setClipToPadding(false);
        int topPad = settingDimen(resources, "settings_item_top_bottom_margin", dp(context, 14));
        int bottomPad = dp(context, 24);
        content.setPadding(0, topPad, 0, bottomPad);
        scroll.addView(content, new ScrollView.LayoutParams(-1, -2));

        View shadow = inflate(activity, context, "title_bar_shadow");
        if (shadow != null) {
            RelativeLayout.LayoutParams shadowLp = new RelativeLayout.LayoutParams(-1, -2);
            shadowLp.addRule(RelativeLayout.BELOW, titleBar.getId());
            root.addView(shadow, shadowLp);
        }

        tuneScrollBars(root);
        return new Shell(context, resources, root, titleBar, scroll, content);
    }

    static TextView bindTitleAction(Context context, Resources resources, View titleBar,
            CharSequence actionLabel, View.OnClickListener click) {
        View candidate = find(resources, titleBar, "btn_ok");
        if (!(candidate instanceof TextView))
            return null;
        TextView ok = (TextView) candidate;
        Drawable bg = safeDrawable(resources, drawable(resources, "zz_pro3_selector_title_btn_ok"));
        if (bg == null) {
            bg = safeDrawable(resources, drawable(resources, "selector_title_button_ok"));
        }
        if (bg != null) {
            ok.setBackground(bg.mutate());
        }
        ok.setText(actionLabel);
        ok.setTextSize(14f);
        ok.setTextColor(Color.WHITE);
        ok.setTypeface(Typeface.DEFAULT_BOLD);
        ok.setGravity(Gravity.CENTER);
        ok.setSingleLine(true);
        ok.setMinWidth(dp(context, 54));
        ok.setMinHeight(dp(context, 30));
        ok.setPadding(dp(context, 12), dp(context, 4), dp(context, 12), dp(context, 4));
        ok.setVisibility(View.VISIBLE);
        ok.setClickable(true);
        ok.setOnClickListener(click);
        ok.bringToFront();
        return ok;
    }

    static String cardBackgroundName(int index, int total) {
        if (total <= 1)
            return "selector_setting_sub_item_bg_single";
        if (index == 0)
            return "selector_setting_sub_item_bg_top";
        if (index == total - 1)
            return "selector_setting_sub_item_bg_bottom";
        return "selector_setting_sub_item_bg_middle";
    }

    static Drawable pro3CheckDrawable(Resources resources) {
        Drawable d = safeDrawable(resources, drawable(resources, "zz_pro3_selector_check_icon"));
        if (d != null)
            return d.mutate();
        d = safeDrawable(resources, drawable(resources, "zz_pro3_check_selected"));
        if (d != null)
            return d.mutate();
        return safeDrawable(resources, drawable(resources, "selector_check_icon"));
    }

    static Drawable pro3ArrowDrawable(Resources resources) {
        Drawable d = safeDrawable(resources, drawable(resources, "zz_pro3_item_arrow"));
        if (d != null)
            return d.mutate();
        return safeDrawable(resources, drawable(resources, "setting_next"));
    }

    static CheckRow createCheckRow(Context context, Resources resources, String titleText,
            String subtitleText, boolean checked, String bgName,
            View.OnClickListener click) {
        RelativeLayout row = new RelativeLayout(context);
        setBackground(row, resources, bgName);
        row.setMinimumHeight(dp(context, TextUtils.isEmpty(subtitleText) ? 60 : 68));
        row.setClickable(true);
        row.setFocusable(true);
        row.setOnClickListener(click);

        ImageView check = new ImageView(context);
        check.setId(View.generateViewId());
        check.setImageDrawable(pro3CheckDrawable(resources));
        check.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        check.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        RelativeLayout.LayoutParams checkLp = new RelativeLayout.LayoutParams(dp(context, 26), dp(context, 26));
        checkLp.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
        checkLp.addRule(RelativeLayout.CENTER_VERTICAL);
        checkLp.rightMargin = dp(context, 18);
        row.addView(check, checkLp);

        LinearLayout texts = new LinearLayout(context);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setGravity(Gravity.CENTER_VERTICAL);
        texts.setPadding(0, dp(context, 10), 0, dp(context, 10));
        RelativeLayout.LayoutParams textsLp = new RelativeLayout.LayoutParams(-1, -2);
        textsLp.leftMargin = dp(context, 30);
        textsLp.rightMargin = dp(context, 12);
        textsLp.addRule(RelativeLayout.ALIGN_PARENT_LEFT);
        textsLp.addRule(RelativeLayout.LEFT_OF, check.getId());
        textsLp.addRule(RelativeLayout.CENTER_VERTICAL);
        row.addView(texts, textsLp);

        TextView title = new TextView(context);
        title.setText(titleText);
        title.setTextSize(17f);
        title.setTextColor(0xcc000000);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        texts.addView(title, new LinearLayout.LayoutParams(-1, -2));

        TextView subtitle = null;
        if (!TextUtils.isEmpty(subtitleText)) {
            subtitle = new TextView(context);
            subtitle.setText(subtitleText);
            subtitle.setTextSize(12.5f);
            subtitle.setTextColor(0x80000000);
            subtitle.setSingleLine(false);
            subtitle.setMaxLines(2);
            subtitle.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams subLp = new LinearLayout.LayoutParams(-1, -2);
            subLp.topMargin = dp(context, 2);
            texts.addView(subtitle, subLp);
        }

        CheckRow holder = new CheckRow(row, title, subtitle, check);
        holder.setChecked(checked);
        return holder;
    }

    static RelativeLayout createActionRow(Context context, Resources resources, String titleText,
            String valueText, String bgName, View.OnClickListener click,
            boolean showArrow, Object valueTag) {
        RelativeLayout row = new RelativeLayout(context);
        setBackground(row, resources, bgName);
        row.setMinimumHeight(dp(context, 60));
        row.setClickable(click != null);
        row.setFocusable(click != null);
        row.setOnClickListener(click);

        int rightAnchorId = 0;
        if (showArrow) {
            ImageView arrow = new ImageView(context);
            arrow.setId(View.generateViewId());
            arrow.setImageDrawable(pro3ArrowDrawable(resources));
            arrow.setScaleType(ImageView.ScaleType.CENTER);
            arrow.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            RelativeLayout.LayoutParams arrowLp = new RelativeLayout.LayoutParams(-2, -2);
            arrowLp.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
            arrowLp.addRule(RelativeLayout.CENTER_VERTICAL);
            arrowLp.rightMargin = dp(context, 18);
            row.addView(arrow, arrowLp);
            rightAnchorId = arrow.getId();
        }

        if (valueText != null && valueText.length() > 0) {
            TextView value = new TextView(context);
            value.setId(View.generateViewId());
            value.setGravity(Gravity.CENTER_VERTICAL);
            value.setSingleLine(true);
            value.setEllipsize(TextUtils.TruncateAt.END);
            value.setIncludeFontPadding(false);
            value.setText(valueText);
            value.setTextColor(0x80000000);
            value.setTextSize(13.5f);
            RelativeLayout.LayoutParams valLp = new RelativeLayout.LayoutParams(-2, -2);
            valLp.addRule(RelativeLayout.ALIGN_PARENT_RIGHT);
            valLp.addRule(RelativeLayout.CENTER_VERTICAL);
            valLp.rightMargin = showArrow ? dp(context, 40) : dp(context, 24);
            if (valueTag != null) {
                value.setTag(valueTag);
            }
            value.setContentDescription(valueText);
            row.addView(value, valLp);
            rightAnchorId = value.getId();
        }

        TextView title = new TextView(context);
        title.setGravity(Gravity.CENTER_VERTICAL);
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        title.setText(titleText);
        title.setTextColor(0xcc000000);
        title.setTextSize(17f);
        RelativeLayout.LayoutParams titleLp = new RelativeLayout.LayoutParams(-1, -2);
        titleLp.leftMargin = dp(context, 30);
        titleLp.rightMargin = rightAnchorId == 0 ? dp(context, 24) : dp(context, 12);
        titleLp.addRule(RelativeLayout.ALIGN_PARENT_LEFT);
        if (rightAnchorId != 0) {
            titleLp.addRule(RelativeLayout.LEFT_OF, rightAnchorId);
        }
        titleLp.addRule(RelativeLayout.CENTER_VERTICAL);
        row.addView(title, titleLp);
        return row;
    }

    static void showSingleChoicePage(final Activity activity, String titleText, String pageKey,
            String[] labels, int checkedIndex, String tipsText,
            final Runnable backAction,
            final SingleChoiceListener onSelected) {
        if (activity == null || activity.isFinishing() || labels == null || labels.length == 0)
            return;
        try {
            Shell shell = createShell(activity, titleText, pageKey, backAction);
            final List<CheckRow> rows = new ArrayList<CheckRow>(labels.length);
            for (int i = 0; i < labels.length; i++) {
                final int index = i;
                CheckRow row = createCheckRow(shell.context, shell.resources, labels[i], null,
                        i == checkedIndex, cardBackgroundName(i, labels.length),
                        new View.OnClickListener() {
                            public void onClick(View v) {
                                for (int j = 0; j < rows.size(); j++) {
                                    rows.get(j).setChecked(j == index);
                                }
                                if (onSelected != null) {
                                    onSelected.onSelected(index);
                                }
                            }
                        });
                rows.add(row);
                shell.content.addView(row.view, new LinearLayout.LayoutParams(-1, -2));
            }
            addOptionalTips(shell, tipsText);
            setSettingsContentView(activity, shell.context, shell.resources, shell.root, true);
        } catch (Throwable t) {
            t.printStackTrace();
        }
    }

    static void showTextInputPage(final Activity activity, String titleText, String pageKey,
            String initialValue, String hintText, String confirmLabel,
            String tipsText, final Runnable backAction,
            final InputCallback onConfirm) {
        if (activity == null || activity.isFinishing())
            return;
        try {
            final Runnable safeBack = new Runnable() {
                public void run() {
                    if (backAction != null)
                        backAction.run();
                }
            };
            final Shell shell = createShell(activity, titleText, pageKey, new Runnable() {
                public void run() {
                    hideInputMethod(activity, activity.getCurrentFocus());
                    safeBack.run();
                }
            });

            LinearLayout inputCard = new LinearLayout(shell.context);
            inputCard.setOrientation(LinearLayout.HORIZONTAL);
            inputCard.setGravity(Gravity.CENTER_VERTICAL);
            setBackground(inputCard, shell.resources, "selector_setting_sub_item_bg_single");
            inputCard.setMinimumHeight(dp(shell.context, 60));
            inputCard.setPadding(dp(shell.context, 30), dp(shell.context, 8),
                    dp(shell.context, 24), dp(shell.context, 8));

            final EditText input = new EditText(shell.context);
            input.setSingleLine(true);
            input.setSelectAllOnFocus(true);
            input.setTextSize(17f);
            input.setTextColor(0xcc000000);
            input.setHintTextColor(0x66000000);
            input.setBackgroundColor(Color.TRANSPARENT);
            input.setImeOptions(EditorInfo.IME_ACTION_DONE);
            if (!TextUtils.isEmpty(hintText)) {
                input.setHint(hintText);
            }
            if (initialValue != null) {
                input.setText(initialValue);
                input.setSelection(input.length());
            }
            inputCard.addView(input, new LinearLayout.LayoutParams(-1, -2));
            shell.content.addView(inputCard, new LinearLayout.LayoutParams(-1, -2));

            addOptionalTips(shell, tipsText);

            final Runnable submit = new Runnable() {
                public void run() {
                    String value = input.getText() == null ? "" : input.getText().toString().trim();
                    if (onConfirm == null || onConfirm.onConfirm(input, value)) {
                        hideInputMethod(activity, input);
                    }
                }
            };
            input.setOnEditorActionListener(new TextView.OnEditorActionListener() {
                public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                    if (actionId == EditorInfo.IME_ACTION_DONE) {
                        submit.run();
                        return true;
                    }
                    return false;
                }
            });

            String okText = TextUtils.isEmpty(confirmLabel)
                    ? getString(shell.resources, "activity_title_confirm", "确定")
                    : confirmLabel;
            bindTitleAction(shell.context, shell.resources, shell.titleBar, okText,
                    new View.OnClickListener() {
                        public void onClick(View v) {
                            submit.run();
                        }
                    });

            setSettingsContentView(activity, shell.context, shell.resources, shell.root, true);
            input.post(new Runnable() {
                public void run() {
                    input.requestFocus();
                    try {
                        InputMethodManager imm = (InputMethodManager) activity
                                .getSystemService(Context.INPUT_METHOD_SERVICE);
                        if (imm != null) {
                            imm.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT);
                        }
                    } catch (Throwable ignored) {
                    }
                }
            });
        } catch (Throwable t) {
            t.printStackTrace();
        }
    }

    static void addOptionalTips(Shell shell, String tipsText) {
        if (TextUtils.isEmpty(tipsText))
            return;
        com.smartisanos.home.widget.sys.TipsView tips = new com.smartisanos.home.widget.sys.TipsView(shell.context);
        tips.setText(tipsText);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(shell.context, 6);
        shell.content.addView(tips, lp);
    }
}
