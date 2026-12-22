package com.smartisanos.launcher.theme;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Typeface;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import com.smartisanos.home.settings.SettingItemSwitch;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import static com.smartisanos.launcher.theme.MaintainedLauncherSettingsHost.*;

final class WeatherSettingsPage {
    private WeatherSettingsPage() {}

    static void showDynamicWeatherPage(final Activity activity) {
        showDynamicWeatherPage(activity, true);
    }

    private static void showDynamicWeatherPage(final Activity activity, boolean forward) {
        try {
            final SettingsResourceContext context = createSettingsContext(activity);
            final Resources resources = context.getResources();
            final View root = inflate(activity, context, "setting_dynamic_weather");
            bindBackTitle(activity, resources, root, "view_title", "动态天气",
                    "DYNAMIC_WEATHER", backToMainAction(activity));
            View automaticView = find(resources, root, "weather_auto_location");
            final SettingItemSwitch automatic = automaticView instanceof SettingItemSwitch
                    ? (SettingItemSwitch) automaticView : null;
            if (automatic != null) {
                automatic.setChecked(WeatherBridge.isAutomaticLocation(activity));
                bindWeatherAutomaticSwitch(activity, resources, root, automatic);
            }
            View manual = find(resources, root, "weather_manual_city");
            if (manual != null) manual.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    showCitySearchPage(activity);
                }
            });
            View refresh = find(resources, root, "weather_refresh");
            if (refresh != null) refresh.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    if (!requireLauncherNetwork(activity)) return;
                    if (WeatherBridge.isAutomaticLocation(activity)
                            && !WeatherBridge.hasLocationPermissionForSettings(activity)) {
                        WeatherBridge.requestLocationPermission(activity);
                        SmartisanToast.showCrossApp(activity, "请允许粗略位置后再刷新", Toast.LENGTH_SHORT);
                    } else {
                        WeatherBridge.scheduleRefresh(activity, true);
                        SmartisanToast.show(activity, "正在刷新天气", Toast.LENGTH_SHORT);
                    }
                }
            });
            updateDynamicWeatherStatus(activity, resources, root);
            bindWeatherStatusUpdates(activity, resources, root);
            tuneScrollBars(root);
            setSettingsContentView(activity, context, resources, root, forward);
            WeatherBridge.scheduleCityResolution(activity);
        } catch (Throwable failure) {
            Log.w(LOG_TAG, "Unable to open dynamic weather settings", failure);
            showInfoDialog(activity, "动态天气", "无法打开动态天气设置");
        }
    }

    private static void bindWeatherAutomaticSwitch(final Activity activity,
            final Resources resources, final View root, final SettingItemSwitch automatic) {
        bindSwitchControlOnly(automatic, new View.OnClickListener() {
            public void onClick(View button) {
                boolean checked = !automatic.isChecked();
                automatic.setCheckedAnimated(checked);
                WeatherBridge.setAutomaticLocation(activity, checked);
                if (checked && !WeatherBridge.hasLocationPermissionForSettings(activity)) {
                    WeatherBridge.requestLocationPermission(activity);
                }
                updateDynamicWeatherStatus(activity, resources, root);
            }
        });
    }

    static void bindWeatherStatusUpdates(final Activity activity,
            final Resources resources, final View root) {
        final Runnable update = new Runnable() {
            @Override public void run() {
                if (root.isAttachedToWindow() && !activity.isFinishing()
                        && !activity.isDestroyed()) {
                    updateDynamicWeatherStatus(activity, resources, root);
                }
            }
        };
        final SharedPreferences.OnSharedPreferenceChangeListener listener =
                new SharedPreferences.OnSharedPreferenceChangeListener() {
                    @Override public void onSharedPreferenceChanged(SharedPreferences prefs, String key) {
                        if (!root.isAttachedToWindow()) return;
                        root.removeCallbacks(update);
                        root.post(update);
                    }
                };
        root.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View view) {
                WeatherBridge.registerStatusListener(activity, listener);
                root.post(update);
            }
            @Override public void onViewDetachedFromWindow(View view) {
                WeatherBridge.unregisterStatusListener(activity, listener);
                root.removeCallbacks(update);
            }
        });
    }

    private static void updateDynamicWeatherStatus(Activity activity, Resources resources,
            View root) {
        TextView location = (TextView) find(resources, root, "weather_location_status");
        if (location != null) location.setText("天气位置：" + WeatherBridge.getLocationLabel(activity));
        WeatherBridge.scheduleCityResolution(activity);
        TextView manualSubtitle = (TextView) find(resources, root,
                "weather_manual_city_subtitle");
        if (manualSubtitle != null) manualSubtitle.setText(
                WeatherBridge.isAutomaticLocation(activity)
                        ? "搜索城市并改用固定位置"
                        : "当前：" + WeatherBridge.getLocationLabel(activity));
        TextView update = (TextView) find(resources, root, "weather_update_status");
        if (update != null) {
            long time = WeatherBridge.getWeatherUpdatedAt(activity);
            String when = time <= 0L ? "尚未更新"
                    : new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                            .format(new Date(time));
            String provider = WeatherBridge.getWeatherProvider(activity);
            String error = WeatherBridge.getWeatherLastError(activity);
            update.setText("当前温度：" + WeatherBridge.getTemperatureLabel(activity)
                    + "\n最近更新：" + when
                    + (provider.length() == 0 ? "" : "\n数据源：" + provider)
                    + (error.length() == 0 ? "" : "\n刷新失败：" + error));
        }
    }

    private static void showCitySearchPage(final Activity activity) {
        if (activity == null || activity.isFinishing()) return;
        try {
            final Runnable backToWeather = new Runnable() {
                public void run() {
                    hideInputMethod(activity, activity.getCurrentFocus());
                    showDynamicWeatherPage(activity, false);
                }
            };
            final SettingsSubpageBuilder.Shell shell = SettingsSubpageBuilder.createShell(
                    activity, "手动选择城市", "WEATHER_CITY_SEARCH", backToWeather);

            LinearLayout inputCard = new LinearLayout(shell.context);
            inputCard.setOrientation(LinearLayout.HORIZONTAL);
            inputCard.setGravity(Gravity.CENTER_VERTICAL);
            setBackground(inputCard, shell.resources, "selector_setting_sub_item_bg_single");
            inputCard.setMinimumHeight(dp(shell.context, 60));
            inputCard.setPadding(dp(shell.context, 30), dp(shell.context, 8),
                    dp(shell.context, 24), dp(shell.context, 8));

            final EditText input = new EditText(shell.context);
            input.setSingleLine(true);
            input.setTextSize(17f);
            input.setTextColor(0xcc000000);
            input.setHintTextColor(0x66000000);
            input.setBackgroundColor(Color.TRANSPARENT);
            input.setHint("输入城市名称，例如北京、深圳");
            input.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
            inputCard.addView(input, new LinearLayout.LayoutParams(-1, -2));
            shell.content.addView(inputCard, new LinearLayout.LayoutParams(-1, -2));

            SettingsSubpageBuilder.addOptionalTips(shell, "可输入中文或英文城市名，点击搜索后选择准确地区");

            final LinearLayout resultsBox = new LinearLayout(shell.context);
            resultsBox.setOrientation(LinearLayout.VERTICAL);
            resultsBox.setClipChildren(false);
            resultsBox.setClipToPadding(false);
            LinearLayout.LayoutParams resLp = new LinearLayout.LayoutParams(-1, -2);
            resLp.topMargin = dp(shell.context, 12);
            shell.content.addView(resultsBox, resLp);

            final int[] generation = {0};
            final TextView[] searchBtnRef = {null};
            final Runnable runSearch = new Runnable() {
                public void run() {
                    final String query = input.getText() == null ? "" : input.getText().toString().trim();
                    if (query.length() < 2) {
                        input.setError("请输入至少两个字");
                        return;
                    }
                    input.setError(null);
                    hideInputMethod(activity, input);
                    final int token = ++generation[0];
                    if (searchBtnRef[0] != null) {
                        searchBtnRef[0].setEnabled(false);
                        searchBtnRef[0].setText("搜索中");
                    }
                    resultsBox.removeAllViews();
                    com.smartisanos.home.widget.sys.TipsView loading =
                            new com.smartisanos.home.widget.sys.TipsView(shell.context);
                    loading.setText("正在搜索“" + query + "”…");
                    resultsBox.addView(loading, new LinearLayout.LayoutParams(-1, -2));

                    WeatherBridge.searchCities(activity, query, new WeatherBridge.CitySearchCallback() {
                        public void onResult(final List<WeatherBridge.CityResult> cities,
                                final String error) {
                            activity.runOnUiThread(new Runnable() {
                                public void run() {
                                    if (activity.isFinishing() || !shell.root.isAttachedToWindow()
                                            || generation[0] != token) {
                                        return;
                                    }
                                    if (searchBtnRef[0] != null) {
                                        searchBtnRef[0].setEnabled(true);
                                        searchBtnRef[0].setText("搜索");
                                    }
                                    resultsBox.removeAllViews();
                                    if (error != null) {
                                        com.smartisanos.home.widget.sys.TipsView errView =
                                                new com.smartisanos.home.widget.sys.TipsView(shell.context);
                                        errView.setText(error);
                                        resultsBox.addView(errView, new LinearLayout.LayoutParams(-1, -2));
                                        SmartisanToast.show(activity, error, Toast.LENGTH_LONG);
                                        return;
                                    }
                                    if (cities == null || cities.isEmpty()) {
                                        com.smartisanos.home.widget.sys.TipsView emptyView =
                                                new com.smartisanos.home.widget.sys.TipsView(shell.context);
                                        emptyView.setText("没有找到这个城市，请换一个关键词重试");
                                        resultsBox.addView(emptyView, new LinearLayout.LayoutParams(-1, -2));
                                        SmartisanToast.show(activity, "没有找到这个城市", Toast.LENGTH_SHORT);
                                        return;
                                    }

                                    TextView header = new TextView(shell.context);
                                    header.setText("选择准确地区");
                                    header.setTextSize(13.5f);
                                    header.setTypeface(Typeface.DEFAULT_BOLD);
                                    header.setTextColor(0x80000000);
                                    LinearLayout.LayoutParams headerLp = new LinearLayout.LayoutParams(-1, -2);
                                    headerLp.leftMargin = dp(shell.context, 30);
                                    headerLp.bottomMargin = dp(shell.context, 6);
                                    resultsBox.addView(header, headerLp);

                                    int count = Math.min(cities.size(), 12);
                                    for (int i = 0; i < count; i++) {
                                        final WeatherBridge.CityResult city = cities.get(i);
                                        String bg = SettingsSubpageBuilder.cardBackgroundName(i, count);
                                        RelativeLayout row = SettingsSubpageBuilder.createActionRow(
                                                shell.context, shell.resources, city.displayName(),
                                                null, bg, new View.OnClickListener() {
                                                    public void onClick(View v) {
                                                        WeatherBridge.setManualLocation(activity, city);
                                                        SmartisanToast.show(activity,
                                                                "已切换到 " + city.displayName(),
                                                                Toast.LENGTH_SHORT);
                                                        showDynamicWeatherPage(activity, false);
                                                    }
                                                }, false, null);
                                        resultsBox.addView(row, new LinearLayout.LayoutParams(-1, -2));
                                    }
                                    if (isSettingsDarkMode(activity)) {
                                        SettingsAppearance.applyDarkThemeRecursive(
                                                activity, shell.resources, resultsBox, false);
                                    } else {
                                        SettingsAppearance.restoreLightTheme(
                                                activity, shell.resources, resultsBox);
                                    }
                                }
                            });
                        }
                    });
                }
            };

            input.setOnEditorActionListener(new TextView.OnEditorActionListener() {
                public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                    if (actionId == EditorInfo.IME_ACTION_SEARCH
                            || actionId == EditorInfo.IME_ACTION_DONE) {
                        runSearch.run();
                        return true;
                    }
                    return false;
                }
            });

            searchBtnRef[0] = SettingsSubpageBuilder.bindTitleAction(
                    shell.context, shell.resources, shell.titleBar, "搜索",
                    new View.OnClickListener() {
                        public void onClick(View v) { runSearch.run(); }
                    });

            setSettingsContentView(activity, shell.context, shell.resources, shell.root, true);
            input.post(new Runnable() {
                public void run() {
                    input.requestFocus();
                    try {
                        InputMethodManager imm = (InputMethodManager)
                                activity.getSystemService(Context.INPUT_METHOD_SERVICE);
                        if (imm != null) {
                            imm.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT);
                        }
                    } catch (Throwable ignored) {
                    }
                }
            });
        } catch (Throwable t) {
            Log.w(LOG_TAG, "Unable to open city search page", t);
            showInfoDialog(activity, "手动选择城市", "无法打开城市搜索页面");
        }
    }
}
