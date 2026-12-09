package com.smartisanos.launcher.compat;

import android.content.Context;
import android.content.res.Configuration;
import java.util.Locale;

/** Shared language preference for Launcher-owned user interfaces. */
public final class LauncherUiLanguage {
    public static final String PREFERENCE = "settings_language_override";

    private LauncherUiLanguage() { }

    public static Configuration configuration(Context context) {
        Configuration config = new Configuration(context.getResources().getConfiguration());
        String language = context.getSharedPreferences("launcher_settings", Context.MODE_PRIVATE)
                .getString(PREFERENCE, "");
        if ("zh-CN".equals(language)) {
            config.setLocale(Locale.SIMPLIFIED_CHINESE);
        } else if ("zh-TW".equals(language)) {
            config.setLocale(Locale.TRADITIONAL_CHINESE);
        } else if ("en".equals(language)) {
            config.setLocale(Locale.US);
        }
        return config;
    }
}
