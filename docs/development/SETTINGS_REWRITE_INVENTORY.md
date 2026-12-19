# 设置迁移冻结清单

对应[分阶段方案](SETTINGS_REWRITE_PLAN.md)。采样自 2026-12-19 本地工作树，含未提交变更。行号仅用于定位。每次合入前按当前工作树重扫，对差异逐项说明。

## Smali 直接引用的 61 个方法和 1 个字段

类为 `com.smartisanos.launcher.theme.MaintainedLauncherSettingsHost`。调用点相对 launcher/smali。保留类、静态性、访问级别、参数及返回类型。另查 Java、反射、Manifest 内部类和跨应用入口。

| 成员描述符 | 调用点 |
|---|---|
| `appendProfileSerialToSearchUri(Landroid/content/Context;Landroid/net/Uri;I)Landroid/net/Uri;` | com/smartisanos/launcher/data/SearchProvider.smali:1481 |
| `applyDockSlideDirectionPreference(Landroid/content/Context;)V` | com/smartisanos/launcher/data/O.smali:819 |
| `applyLauncherNavigationBarSetting(Landroid/app/Activity;)V` | com/smartisanos/launcher/ConfirmPasswordActivity.smali:750<br>com/smartisanos/launcher/StartActivityForSearch.smali:199<br>com/smartisanos/launcher/theme/ThemeItemActivity.smali:2412<br>com/smartisanos/launcher/theme/ThemeChooserActivity.smali:109 |
| `applyNavigationBarIfChanged(Landroid/app/Activity;)V` | com/smartisanos/launcher/Launcher.smali:198<br>com/smartisanos/launcher/Launcher.smali:543 |
| `blockSettingsHomeGestureScroll(Landroid/app/Activity;Landroid/view/MotionEvent;)Z` | com/smartisanos/launcher/theme/ThemeChooserActivity.smali:156 |
| `currentLauncherWallpaperUri(Landroid/content/Context;)Ljava/lang/String;` | com/smartisanos/launcher/e/s.smali:1589<br>com/smartisanos/launcher/e/s.smali:8472<br>com/smartisanos/launcher/e/s.smali:10906 |
| `decodeLauncherWallpaperBitmap(Landroid/content/Context;Ljava/lang/String;)Landroid/graphics/Bitmap;` | com/smartisanos/launcher/e/s.smali:1601<br>com/smartisanos/launcher/e/s.smali:10918<br>com/smartisanos/launcher/e/s.smali:10936 |
| `displayNameForDesktopItem(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;` | com/smartisanos/launcher/Aa.smali:1917 |
| `doppelgangerBadgeDrawable(Landroid/graphics/drawable/Drawable;Landroid/content/pm/PackageManager;Landroid/graphics/drawable/Drawable;)Landroid/graphics/drawable/Drawable;` | com/smartisanos/launcher/Cb.smali:49 |
| `doppelgangerBitmap(Landroid/graphics/Bitmap;)Landroid/graphics/Bitmap;` | com/smartisanos/launcher/Cb.smali:60 |
| `doppelgangerIconBytes([BI)[B` | com/smartisanos/launcher/data/ItemInfo.smali:1322 |
| `handleSettingsBackPublic(Landroid/app/Activity;)Z` | com/smartisanos/launcher/theme/ThemeChooserActivity.smali:137 |
| `hasEffectiveManagedIcon(Ljava/lang/Object;)Z` | com/smartisanos/launcher/Aa.smali:1421 |
| `hasEnabledProfilePackage(Landroid/content/Context;Ljava/lang/String;)Z` | com/smartisanos/launcher/a/na.smali:556 |
| `hasLauncherPagePassword(Landroid/content/Context;)Z` | com/smartisanos/launcher/a/I.smali:544 |
| `hasSecondaryLauncherProfile(Landroid/content/Context;)Z` | com/smartisanos/launcher/data/A.smali:14357 |
| `iconOverrideDrawable(Landroid/content/pm/ResolveInfo;Landroid/content/pm/PackageManager;)Landroid/graphics/drawable/Drawable;` | com/smartisanos/launcher/e/s.smali:2174 |
| `interceptLauncherPasswordActivityFinish(Landroid/app/Activity;)Z` | com/smartisanos/launcher/ConfirmPasswordActivity.smali:672 |
| `isLauncherWallpaperTheme(Landroid/content/Context;)Z` | com/smartisanos/launcher/e/s.smali:1581<br>com/smartisanos/launcher/e/s.smali:8464<br>com/smartisanos/launcher/e/s.smali:10898 |
| `isSwipeUpSearchEnabled(Landroid/content/Context;)Z` | com/smartisanos/launcher/a/a/a.smali:184<br>com/smartisanos/launcher/a/a/a.smali:327<br>com/smartisanos/launcher/a/a/a.smali:441<br>com/smartisanos/launcher/a/a/a.smali:498 |
| `keepSettingsPageOnDesktopReturn(Landroid/app/Activity;Landroid/content/Intent;)Z` | com/smartisanos/launcher/theme/ThemeChooserActivity.smali:70 |
| `launchSearchUriTarget(Landroid/app/Activity;Landroid/net/Uri;)Z` | com/smartisanos/launcher/StartActivityForSearch.smali:38 |
| `launcherIconBundle(Landroid/content/Context;Landroid/os/Bundle;)Landroid/os/Bundle;` | com/smartisanos/launcher/data/ExportDataProvider.smali:499 |
| `loadIcon(Landroid/content/pm/ResolveInfo;Landroid/content/pm/PackageManager;)Landroid/graphics/drawable/Drawable;` | com/smartisanos/launcher/data/A.smali:5540<br>com/smartisanos/launcher/data/A.smali:6525<br>com/smartisanos/launcher/data/A.smali:14733 |
| `loadIconForDesktopItem(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Landroid/graphics/drawable/Drawable;` | com/smartisanos/launcher/view/a/g.1.smali:17340 |
| `localizedDesktopSettingsItemLabel(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;` | com/smartisanos/launcher/data/ItemInfo.smali:171<br>com/smartisanos/launcher/data/ItemInfo.smali:556 |
| `localizedDesktopSettingsLabel(Ljava/lang/String;)Ljava/lang/String;` | com/smartisanos/launcher/Aa.smali:3804 |
| `logFlingUpReset(Ljava/lang/String;ZZZ)V` | com/smartisanos/launcher/a/a/a.smali:601<br>com/smartisanos/launcher/a/a/a.smali:619 |
| `logSettingsBackFallbackPublic(Landroid/app/Activity;)V` | com/smartisanos/launcher/theme/ThemeChooserActivity.smali:146 |
| `normalizeNotificationBadgeBitmap(Landroid/graphics/Bitmap;)Landroid/graphics/Bitmap;` | com/smartisanos/launcher/e/s.smali:9676 |
| `onActivityResult(Landroid/app/Activity;IILandroid/content/Intent;)Z` | com/smartisanos/launcher/Launcher.smali:62<br>com/smartisanos/launcher/theme/ThemeChooserActivity.smali:56 |
| `onLauncherFirstFrame()V` | com/smartisanos/launcher/view/vc.smali:305 |
| `onLauncherPageReady()V` | com/smartisanos/launcher/J.smali:4898 |
| `onLauncherResumeFrame()V` | com/smartisanos/launcher/view/vc.smali:311 |
| `onOriginalThemeLoadingUiDismissed()V` | com/smartisanos/launcher/widget/c.smali:84 |
| `onOriginalThemeLoadingUiPrepared(Landroid/content/Context;Landroid/app/Dialog;Ljava/lang/String;)V` | com/smartisanos/launcher/widget/c.smali:180 |
| `onOriginalThemeLoadingUiShown(Landroid/app/Dialog;)V` | com/smartisanos/launcher/widget/c.smali:197 |
| `onRequestPermissionsResult(Landroid/app/Activity;I[Ljava/lang/String;[I)V` | com/smartisanos/launcher/Launcher.smali:453<br>com/smartisanos/launcher/theme/ThemeChooserActivity.smali:87 |
| `onSettingsConfigurationChanged(Landroid/app/Activity;Landroid/content/res/Configuration;)V` | com/smartisanos/launcher/theme/ThemeChooserActivity.smali:34 |
| `onSettingsDesktopResumed(Landroid/app/Activity;)V` | com/smartisanos/launcher/Launcher.smali:419 |
| `onSettingsExternalLaunch(Landroid/app/Activity;)V` | com/smartisanos/launcher/theme/ThemeChooserActivity.smali:189<br>com/smartisanos/launcher/theme/ThemeChooserActivity.smali:199 |
| `onSettingsHostDestroyed(Landroid/app/Activity;)V` | com/smartisanos/launcher/theme/ThemeChooserActivity.smali:118 |
| `onSettingsHostPaused(Landroid/app/Activity;)V` | com/smartisanos/launcher/theme/ThemeChooserActivity.smali:177 |
| `onSettingsHostResumed(Landroid/app/Activity;)V` | com/smartisanos/launcher/Launcher.smali:433<br>com/smartisanos/launcher/theme/ThemeChooserActivity.smali:97 |
| `onSettingsScreenOff()V` | com/smartisanos/launcher/ia.1.smali:106 |
| `openLauncherPasswordFallback(I)V` | com/smartisanos/launcher/view/tc.1.smali:3334<br>com/smartisanos/launcher/view/tc.1.smali:3412<br>com/smartisanos/launcher/view/tc.1.smali:3504<br>com/smartisanos/launcher/view/tc.1.smali:4421 |
| `openLauncherSearch(Landroid/content/Context;)V` | com/smartisanos/launcher/e/e.smali:134 |
| `openLauncherSearchFromSwipeUp(Landroid/content/Context;)V` | com/smartisanos/launcher/a/a/a.smali:280 |
| `prepareLauncherDeferredTasks(Landroid/app/Activity;)V` | com/smartisanos/launcher/Launcher.smali:196 |
| `resolvePortLauncherMode(Landroid/content/Context;I)I` | com/smartisanos/launcher/data/O.smali:441 |
| `resolvePortLauncherMultiMode(Landroid/content/Context;II)I` | com/smartisanos/launcher/data/O.smali:547 |
| `sLauncherFrameReportPending:Z` | com/smartisanos/launcher/view/vc.smali:293<br>com/smartisanos/launcher/view/vc.smali:299 |
| `safeInstalledPackagesForDoppelganger(Landroid/content/Context;)Ljava/util/List;` | com/smartisanos/launcher/e/s.smali:12413 |
| `scheduleLauncherPostFirstFrameTasks(Landroid/app/Activity;)V` | com/smartisanos/launcher/Launcher.smali:229<br>com/smartisanos/launcher/Launcher.smali:425 |
| `shouldUseManagedIcon(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)Z` | com/smartisanos/launcher/view/a/g.1.smali:17330 |
| `show(Landroid/app/Activity;)V` | com/smartisanos/launcher/theme/ThemeChooserActivity.smali:46<br>com/smartisanos/launcher/theme/ThemeChooserActivity.smali:76 |
| `showLauncherPasswordActivity(Landroid/app/Activity;)V` | com/smartisanos/launcher/ConfirmPasswordActivity.smali:752 |
| `showPendingLauncherReloadLoading(Landroid/app/Activity;)V` | com/smartisanos/launcher/Launcher.smali:200 |
| `showSearchPage(Landroid/app/Activity;)V` | com/smartisanos/launcher/StartActivityForSearch.smali:232 |
| `startActivityForUser(Landroid/content/Context;Landroid/content/Intent;Landroid/os/Bundle;I)V` | com/smartisanos/launcher/a/N.smali:135 |
| `transparentWallpaperDrawableFallback(Landroid/content/Context;)Landroid/graphics/drawable/Drawable;` | com/smartisanos/launcher/ua.1.smali:1075<br>com/smartisanos/launcher/ua.1.smali:1086 |
| `userIdForResolveInfo(Landroid/content/pm/ResolveInfo;)I` | com/smartisanos/launcher/data/A.smali:8182<br>com/smartisanos/launcher/Aa.smali:1931 |

## 20 个 show…Page 方法名

按方法名去重，重载、弹窗、动态路由和复用布局需要另外检查。

- showAboutPage
- showBackgroundRuntimePage
- showBackupPreviewPage
- showDesktopBackupPage
- showDesktopBlockLockInfoPage
- showDynamicWeatherPage
- showIconPage
- showLanguagePage
- showLauncherMainPage
- showOcdOptionsPage
- showPageFlipPage
- showPrivacyPasswordPage
- showProfileAppsPage
- showQuickDesktopSettingsPage
- showSearchPage
- showSearchVerticalGesturesPage
- showStatusBarSettingsPage
- showThemeItemPage
- showThemePage
- showWallpaperPage

## setting_main.xml 的 40 个布局 ID

包含标题、提示、状态、占位和隐藏行。逐个核对 bindPage 和动态插入项，禁止按清单直接展示隐藏入口。

- view_title
- single_block_viewstub
- item_id_themes
- item_id_launcher_wallpaper
- item_page_flip_anims
- item_id_icons
- item_id_profile_apps
- item_id_privacy_password
- setting_ocd_options
- setting_onestep_entry
- item_id_status_bar_compat
- item_id_search_vertical_gestures
- item_id_quick_desktop_enabled
- id_quick_desktop_enabled_tips
- item_id_transparent_theme
- id_transparent_theme_tips
- setting_dynamic_weather
- id_dynamic_weather_tips
- item_id_hide_lable
- item_id_hide_navigation_bar
- item_id_hide_badge
- item_id_badge_swipe_clean
- item_id_unlock_anim
- id_unlock_anim_tips
- launcher_settings_switcher_viewstub
- item_id_enable_cellular
- id_enable_cellular_tips
- setting_share
- more_check_upgradation
- more_check_upgradation_text
- setting_feedback
- setting_user_experience
- setting_battery_optimization
- setting_high_refresh_rate
- setting_high_refresh_rate_status
- setting_switch_launcher
- setting_open_recents
- item_id_desktop_backup
- setting_about_us
- setting_language_bar
