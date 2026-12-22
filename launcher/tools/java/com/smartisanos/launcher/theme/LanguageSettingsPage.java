package com.smartisanos.launcher.theme;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import static com.smartisanos.launcher.theme.MaintainedLauncherSettingsHost.*;

final class LanguageSettingsPage {
    private LanguageSettingsPage() {}

    static void showLanguagePage(final Activity activity) {
        try {
            SettingsResourceContext peek = createSettingsContext(activity);
            String title = getString(peek.getResources(), "setting_language_title", "语言");
            SettingsSubpageBuilder.Shell shell = SettingsSubpageBuilder.createShell(
                    activity, title, "LANGUAGE", backToMainAction(activity));

            final SharedPreferences prefs = activity.getSharedPreferences(
                    "launcher_settings", Context.MODE_PRIVATE);
            final String currentLang = prefs.getString(PREF_SETTINGS_LANGUAGE, "");

            final String[] codes = new String[]{"", "en", "zh-CN", "zh-TW"};
            final String[] labels = new String[]{
                    getString(shell.resources, "setting_language_follow_system", "跟随系统"),
                    "English",
                    "中文（简体）",
                    "中文（繁體）"
            };

            for (int i = 0; i < codes.length; i++) {
                final String code = codes[i];
                final boolean selected = code.equals(currentLang);
                String bgName = SettingsSubpageBuilder.cardBackgroundName(i, codes.length);
                SettingsSubpageBuilder.CheckRow row = SettingsSubpageBuilder.createCheckRow(
                        shell.context, shell.resources, labels[i], null, selected, bgName,
                        new View.OnClickListener() {
                            public void onClick(View v) {
                                selectSettingsLanguage(activity, prefs, code);
                            }
                        });
                shell.content.addView(row.view,
                        new LinearLayout.LayoutParams(-1, ViewGroup.LayoutParams.WRAP_CONTENT));
            }

            setSettingsContentView(activity, shell.context, shell.resources, shell.root, true);
        } catch (Throwable t) {
            showFailure(activity, t);
        }
    }
}
