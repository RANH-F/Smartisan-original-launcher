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

## P2 首页入口覆盖表

原 bindPage 委托 MainSettingsPage.bind，仅在新建首页时按原顺序执行。缓存复用仍归原宿主，首页不再动态替换主题缩略图。各组沿用以下目标，行 ID 与跳转见 MainSettingsPage.java。

| 组 | 行及目的 | 保留条件 |
|---|---|---|
| bindAppearance | 主题、壁纸、翻页动画、应用图标、应用管理、隐私密码、强迫症选项 | bindMainThemeRows 保留透明主题隐藏、默认翻页限制和壁纸条件。隐私仍过密码入口 |
| bindGestures | 状态栏、上下滑手势 | 继续使用原 click 防误触 |
| bindSystem | 默认桌面、桌面备份 | 备份仍以 forward=true 进入，不执行备份 |
| bindHelp | 后台运行、关于、语言 | 系统刷新率独立读取状态并跳转，顺序不变 |
| 条件入口 | OneStep、vivo 最近任务、动态天气、检查更新 | 安装检测与旧布局反射回退、机型检测、动态天气开关、更新角标和点击保持原路径 |
| 显示与写入 | 矢量图标、标题、分组、隐藏行 | bindMainControls 保留宫格、角标、透明主题、快捷桌面等原有写入与监听。未新增配置源 |

## 批量拆分后的代码入口

位于 launcher/tools/java/com/smartisanos/launcher/theme/。交接时包含未跟踪的 Java 文件，不能只复制宿主差异。

- MainSettingsPage 负责首页组装、入口和控件。SettingsSwitchBindings 复用通用开关、角标开关绑定。SettingsAppearance 统一标题和返回区（48 dp + 18 sp 粗体居中 + 原版 14 dp 顶栏投影）、原机卡片（去裁剪柔和阴影）和明暗遍历，宿主管理窗口和页面生命周期。SwitchEx 复用单份资源缓存和原事件路径，按明暗和按压状态选取素材。首页核心项优先采用 Pro 3 原版 `zz_pro3_main_*.png` 素材（含放大镜搜索、脚印一步、原版箭头 `zz_pro3_item_arrow`），其余入口使用 Pro 3 风格的 `zz_home_*.xml` 矢量图。setting_main.xml 绑定 6 个双行入口（68 dp）、11 个普通文本导航入口（60 dp）及底部原版 6 国旗语言条 `setting_language_bar`（60 dp），旧独立透明主题行 `item_id_transparent_theme` 隐藏并收口到单板块卡片内；MainSettingsPage.bindIcons 只给剩余 3 个首页开关绑定图标。24 dp 图标居中，文字起点相对整行 72 dp。launcher_single_block_options.xml 还原坚果 Pro 3 三段式卡片（水滴屏手机框 `zz_pro3_preview_phone.png` 嵌 `assets/theme_preview/<id>/{12,20}/delta_L.jpg` 预览 + 原版 12/20 宫格与材质/透明主题选项，保留原控件 ID、setChecked 与透明主题写入链路）。主题和壁纸详情页保持原实现。
- LanguageSettingsPage、OcdSettingsPage、GestureSettingsPage、RuntimeSettingsPage、WeatherSettingsPage 负责各页显示与绑定。已有状态栏、快捷桌面、默认桌面和关于页继续走原独立实现。
- ThemeSettingsPage 负责主题列表与详情，WallpaperSettingsPage 负责壁纸与翻页，IconSettingsPage 负责图标和资料应用列表，PrivacySettingsPage、BackupSettingsPage 负责隐私和备份入口。BackupPreviewPage 绑定准备中、备份与恢复详情、权限提示和格式化。标题、命名、确认、操作状态及异步回调仍由宿主管理。
- MaintainedLauncherSettingsHost 保留对外方法、导航会话、异步任务及原业务回调。不得因拆出界面再建一份偏好、主题状态或图标缓存。

## B7 全路径逐页对账表与保留弹窗清单

> 此表保留 B7 当时的功能覆盖。当前按[主方案 B7.1 与 B8](SETTINGS_REWRITE_PLAN.md#下一次从这里继续)重新核验展示与条件入口。首批必查透明主题首行间距、壁纸旧列表、关于页标签和赞助卡。后续新增入口也要登记。每个状态单独填一行。

| 页面与触发条件 | 展示文件与业务回调 | Pro 3 对照与目标 | 候选哈希和设备配置 | 实测偏差与证据 | 功能及视觉结果 | 待办 |
| --- | --- | --- | --- | --- | --- | --- |
| 首页 → 透明主题 | MainSettingsPage / bindMainThemeRows | 无标签组间距 | 待测 | 待测 | 待调整 | 验双向切换 |
| 桌面壁纸 → 透明 / 毛玻璃（复测分行） | WallpaperSettingsPage / pickWallpaper | 双行组与独立开关 | 待测 | 待测 | 待迁移 | 验选图与恢复 |
| 关于我们 → 两组标题 | AboutReadOnlyCards / setting_follow_view / setting_tips_view | 有标签分组 | 待测 | 待测 | 待校准 | 验阴影与留白 |

### B7 历史记录

对应[主方案 B4–B7](SETTINGS_REWRITE_PLAN.md#下一次从这里继续)，于 2026-12-21 对固定最终候选 **`build/settings-b7/final2/launcher-signed.apk`**（`57,066,990 B`，SHA-256 `6C5C6DC641559AC9D54CE8BF41B635E5D85A30CA6E28E9825080FA5C2860401A`，宿主 `18,386` 行，累计较 B4 前 `20,534` 行净减 `2,148` 行，ABI `62 签名 / 91 调用点`通过）逐路径反查所有首页入口、二级/三级/更深页、条件项、异常态与外部返回。

| 入口与条件 | 实际页面与标签 | 展示类 | 业务持有者 | 原机依据（DT1902A） | X200s 真机结果（`6c5c6dc6`） | 未验项及原因 |
|---|---|---|---|---|---|---|
| Dock / Launcher 打开桌面设置 | 首页 `MAIN`（`setting_main.xml` + `launcher_single_block_options.xml`） | `MainSettingsPage`、`SettingsAppearance`、`HomeRowIcon`、`PreviewSettingItemView` | `MaintainedLauncherSettingsHost`、`SettingsSession` | 顶栏 48dp/18sp 居中+14dp 投影、60/68dp 行高、14dp 组距、三段式单板块预览、6 国旗条 | 隔离三语言矩阵 + Dock 实机进入、浅/深色、A3 均衡基准通过 | `LauncherSettingsOverlayHost.openFromDesktop` 无直接调用者，仅夹具覆盖；X21A 60 Hz 锁屏待测 |
| 单板块视图 → 12/20 宫格、材质/透明主题 | 首页顶部三段预览卡（切换宫格带二次确认框） | `PreviewSettingItemView` + `loadSingleBlockPhoneFrame/Preview/ThemeDot`（降采样复用 `sSingleBlockPreviewCache`） | `MaintainedLauncherSettingsHost`（`confirmLauncherMode`、`applyTransparentThemeSetting`） | DT1902A `zz_pro3_preview_phone` + 12/20 宫格与材质/透明原图 | 透明↔材质实切隐藏/恢复主题与翻页并通过壁纸页，复原灰岩；A3 GL/Bitmap 无退化 | 真实宫格切换改变用户桌面排布，保留原确认框，未在主设备执行破坏性切宫格 |
| 桌面主题（非透明模式显示） | 主题列表 `THEME_LIST` → 主题详情 `THEME_ITEM` | `ThemeSettingsPage`、`ThemePreviewAdapter` | `MaintainedLauncherSettingsHost`（`sThemePreviewCache`、轮询与应用链） | Pro 3 顶栏/投影 + 原版主题网格与详情真实预览 | 主题列表实机打开退返通过；隔离与早期 A2 覆盖详情页 | 多主题完整长稳切换归入专项计划 |
| 桌面壁纸（透明或壁纸主题显示） | 壁纸页 `WALLPAPER` → 系统图片选择器 | `WallpaperSettingsPage` | `MaintainedLauncherSettingsHost`（`pickWallpaper`、`onActivityResult`） | Pro 3 顶栏/投影 + 原版壁纸管理 | 透明模式下可见并实机打开壁纸页退返 | 第三方图库裁剪异常归跨 ROM 矩阵 |
| 桌面翻页动画（非透明模式显示） | 翻页列表 `PAGE_FLIP` | `WallpaperSettingsPage`、`PageFlipAdapter` | `MaintainedLauncherSettingsHost` | Pro 3 顶栏/卡片 + 翻页单选 | 隔离三语言矩阵通过 | 多机百叶窗串图归专项计划 |
| 应用图标 → 筛选/样式/默认框/图标大小/文字大小 | `ICON_LIST`、`APP_ICON_FILTER`、`ICON_SOURCE`、`ICON_SHAPE`、`ICON_SIZE`、`DESKTOP_TEXT_SIZE` | `IconSettingsPage`、`AppIconRowRenderer`、`SettingsSubpageBuilder`、`OriginalSearchBarCompat` | `MaintainedLauncherSettingsHost`（`AppIconAdapter`、多用户 `ownerId`、`loadApkIcon`、IconHub 同步、`IconIlluminationCompat`） | Pro 3 选图框/蓝勾/统一无裁切搜索栏；单选页即点即生效（无冗余确定按钮），预览型 `ICON_SOURCE` 保留 `应用` | 2026-12-22 补丁：搜索栏统一 Pro 3 无裁切卡片、左侧官方图标与默认预览改走 `loadApkIcon` 读取 APK 原图、5 个单选页去确定按钮；离线全通，X200s 实机视觉待接入复验 | 双指捏合进 36 宫格多板块快翻；X200s 实机核验本次 4 项修改 |
| 应用图标 → 替换图标 → 改名 / 图标包 / 相册 | `ICON_CHOICE`、`ICON_RENAME`、`ICON_LIBRARY`（`IconLibrarySearchPage`） | `IconChoicePage`、`IconChoiceCell`、`SettingsSubpageBuilder` | `MaintainedLauncherSettingsHost`（`selectIcon`、`IconHubSource`、`onActivityResult`） | DT1902A `zz_pro3_icon_frame_*`、`zz_pro3_common_icon_frame_*` 红勾与卡片（带文字时图标缩至 38dp 置于框内防溢出） | 2026-12-22 补丁修复底部文字越界与已安装图标包页搜索框统一；离线全通，X200s 实机视觉待接入复验 | 双端 IconHub 实时同步闭环待 C3 交叉验证 |
| 应用分身 | `PROFILE_APPS` | `IconSettingsPage` | `MaintainedLauncherSettingsHost`（多用户 `UserHandle`、分身开关） | Pro 3 顶栏/列表卡片 | 实机进入退返通过 | 小米/魅族分身系统确认框需对应真机 |
| 隐私密码 / 桌面板块锁 | `PRIVACY_SETTINGS`、`BLOCK_LOCK_INFO`、数字验证键盘、`ConfirmPasswordActivity` | `PrivacySettingsPage`、`SettingsSubpageBuilder` | `MaintainedLauncherSettingsHost`（密码哈希校验、页面锁 ABI） | Pro 3 顶栏/阴影/卡片 + 原版数字键盘 | 实机进入验证隐私密码键盘并取消退返，未改用户密码；B6 覆盖浅/深色键盘 | 真实改密/板块加锁不在用户主设备破坏性执行 |
| 强迫症选项 | `OCD_OPTIONS` | `OcdSettingsPage`、`SettingsSwitchBindings` | `MaintainedLauncherSettingsHost`、`BadgeBridge`、`LauncherNetworkPolicy` | Pro 3 60dp 卡片/开关/阴影 | 隔离三语言矩阵 + B2 键表校验 + `SmartisanBadgeListenerService` 在线 | 角标撤权/拒权与网络开关真实断流需跨 ROM 补测 |
| 单手操作优化 | `ONE_HAND_MODE`（左右手选项 + 单/多板块 Dock 滑动方向，不含拨号面板） | `OneHandSettingsPage`、`SettingsSubpageBuilder` | `MaintainedLauncherSettingsHost`（`one_hand_prefer_left`、`one_hand_dock_flip_direction`、`applyDockSlideDirectionPreference`） | DT1902A `setting_item_icon_onehand`、`preview_picture_selected`、`flip_{48,80}_{right,left}`（随 12/20 宫格自动切换，深色滤镜适配） | 2026-12-22 新增，构建与离线/资源/DEX/ABI 62/91 全通；X200s 未连接，实机浅深色与滑动方向待接入复验 | X200s 实机浅/深色、12/20 宫格图稿及单手左右切换实测 |
| 一步（条件：已装 `com.smartisan.onestep`） | 外部跳转 `ShizukuFusionActivity`（旧布局回退反射） | `MainSettingsPage.bindOneStep` | 外部 OneStep 应用 | DT1902A 原版脚印图标 `zz_pro3_main_onestep.png` | 首页入口与原版图标核对通过 | 未安装 OneStep 机型的隐藏态与旧布局反射回退待跨机补测 |
| 状态栏适配 → 状态栏/Dock 高度 | `STATUS_BAR_COMPAT`、`STATUS_BAR_EXTRA_CHOICE`、`DOCK_EXTRA_CHOICE` | `StatusBarSettingsHost`、`SettingsSubpageBuilder` | `StatusBarHeightCompat`、`LauncherColdReloadCoordinator` | Pro 3 独立蓝勾单选页（2026-12-22 移除右侧确定按钮，选择即生效） | 隔离探针已扩展断言无确定按钮；X200s 实机待接入复验 | 真实修改高度触发布局冷重载未在主设备变更用户偏好 |
| 搜索与桌面手势 | `SEARCH_VERTICAL_GESTURES` | `GestureSettingsPage`、`SettingsSwitchBindings` | `MaintainedLauncherSettingsHost`、`ContactSearchRepository` | Pro 3 放大镜主图 + 60dp 卡片/开关（2026-12-22 移除重复的反转 Dock 手势开关，迁由单手操作优化承载） | 三步回退演练实写/读回/复原 `vertical_gesture_direction_reversed` 通过；本次离线核验 XML 已移除 `item_id_dock_slide_reverse` | 联系人权限拒绝与使用情况授权拒权待跨 ROM 补验 |
| 快捷桌面（开关启用后进二级页）→ 个性签名 / 媒体与支付 → 音乐/支付选择 | `QUICK_DESKTOP`、`QUICK_DESKTOP_MEDIA`、`QUICK_DESKTOP_SIGNATURE`、`QUICK_DESKTOP_MUSIC_APP`、`QUICK_DESKTOP_PAYMENT` | `QuickDesktopSettingsHost`、`SettingsSubpageBuilder` | `QuickDesktopController` | Pro 3 独立文本输入页 + 独立蓝勾单选页 | B5 真机浅/深色实测 5 页全通 | 跨进程支付/音乐拉起待跨 ROM 补验 |
| 动态天气和日历（开关启用后进二级页）→ 手动选城 | `DYNAMIC_WEATHER`、`WEATHER_CITY_SEARCH` | `WeatherSettingsPage`、`SettingsSubpageBuilder` | `WeatherBridge`、`oem_compat`（10 项测试） | Pro 3 独立城市搜索+地区结果单页（零弹窗） | `oem_compat status` 10 项 + B5 真机搜索 `"Shanghai"` 实返「上海市 · 中国」 | 定位权限拒绝回退待跨 ROM 补验 |
| 多板块视图快速启动应用 | 首页开关 `multi_block_fast_launch_app` | `MainSettingsPage`、`SettingsSwitchBindings` | `MaintainedLauncherSettingsHost`（`fast_launch_app_on`） | 2×2 多板块+闪电首页图标 + Pro 3 开关 | 隔离矩阵与首页绑定校验通过 | 36 宫格实际点按快启待手工捏合复验 |
| 检查更新 | `UPDATE_CHECK`（独立页面 + 页内进度条 + 共享下载进度框） | `UpdateSettingsPage`、`SettingsSubpageBuilder` | `MaintainedLauncherSettingsHost`（`LauncherNetworkPolicy`、SHA-256 校验、后台红点轮询） | Pro 3 独立页卡片/阴影/重新检查按钮 | 隔离三语言矩阵 + 真机实连 `1.6.41 (54)` 呈现单行清晰详情并通过 | 更高 `versionCode` 线上真下真装留待下次发版验 |
| 后台运行设置 | `BACKGROUND_RUNTIME` | `RuntimeSettingsPage` | `MaintainedLauncherSettingsHost`（`background_runtime_*`、自启/电池外部跳转） | Pro 3 60dp 卡片与外部返回状态刷新 | 隔离三语言矩阵 + B5 真机通过 | 小米/ColorOS/One UI 自启页差异待跨机补测 |
| 屏幕刷新率设置 | 首页只读状态 + 外部系统设置跳转 | `MainSettingsPage.bindHighRefreshRateItem` | 系统 `Display.Mode` + 品牌 Intent 候选降级 | Pro 3 首页行 + 蓝字状态右对齐 | X200s 实显 `120 Hz` | 非 vivo 品牌跳转候选与 X21A 60 Hz 锁屏待测 |
| 设置默认桌面 / 开启最近任务（条件：vivo） | `DEFAULT_HOME` / vivo 最近任务跳转 | `DefaultHomeSettingsPage` | `RoleManager` / `PackageManager` | Pro 3 60dp 卡片（修复恢复态覆盖 `StockCard`） | 隔离三语言矩阵 + B5 真机通过 | 非 vivo 机型隐藏 `setting_open_recents` 与多 ROM 授权返回待补测 |
| 桌面备份与恢复 → 预览 → 命名 | `DESKTOP_BACKUP`、`BACKUP_PREVIEW`、`BACKUP_NAME_EDIT` | `BackupSettingsPage`、`BackupPreviewPage`、`SettingsSubpageBuilder` | `DesktopBackupController`、`DesktopRestoreController`、`BackupOperationJournal` | Pro 3 卡片 + 独立备份名称编辑页 + 进度/失败反馈 | 4 组隔离备份套件（637+8 / 33 / 184 / 52）+ 真机入口/预览/独立命名取消全通 | 不在用户主设备执行破坏性恢复 |
| 关于我们 → 支持开发者 | `ABOUT`、`SUPPORT_DEVELOPER` | `AboutPage`、`AboutReadOnlyCards`、`DeveloperSupportPage` | `MaintainedLauncherSettingsHost`（作者外链容错） | DT1902A 标题/卡片/阴影 + 蓝勾 + `about_logo_dark` 弱引用复用 | 12 组布局 + 隔离三语言 + `developer_support` 15 项 + A3 进退 691/690 帧全通 | 浏览器缺失异常仅静态/隔离验证 |
| 底部六国旗语言条 → 语言页 | `LANGUAGE` | `LanguageSettingsPage`、`SettingsSubpageBuilder` | `MaintainedLauncherSettingsHost`（`selectSettingsLanguage`） | DT1902A 6 国旗条 + 原版 Pro 3 蓝勾单选卡片 | 隔离三语言矩阵 + X200s 真机 `简→繁→英→跟随系统` 往返通过 | 港版 `zh-HK` 配置未单独实机切换 |
| 桌面搜索页（`launcher_show_search` / 上滑） | `SEARCH` | `SearchPage`、`SearchAdapter` | `MaintainedLauncherSettingsHost`（T9/历史/分身/联系人） | 保持原版自绘搜索体验 | 真机 `launcher_show_search` 启动 + `wx` 检索双微信通过 | 联系人权限拒绝与大历史量滚动待跨 ROM 补测 |

### B7 保留弹窗清单与保留理由

常规选择、单行输入与城市搜索弹窗（`showSmartisanSingleChoiceDialog`、`showSmartisanConfirmedSingleChoiceDialog`、`showSingleInputDialog`、`chooseIconPack` 等）已在 B4–B7 全部迁为独立页面并清理归零。其余保留的弹窗全部经逐点复核，仅限**危险操作二次确认、系统权限前置说明、阻塞进度/异常短提示或极低概率兜底**，不迁整页：

| 弹窗类型 | 位置与调用 | 保留理由 |
|---|---|---|
| 二次确认（`showConfirmDialog`） | `MaintainedLauncherSettingsHost.confirmLauncherMode`、`confirmTransparentThemeMode` | 切换 12/20 宫格会重排桌面、切换材质/透明主题会重载桌面并变更背景/翻页动画范围，均需阻塞二次确认防误触 |
| 权限前置确认（`showConfirmDialog`） | `MaintainedLauncherSettingsHost` 通知监听/使用情况/定位权限说明（`:5983`、`:6338`、`:7025`、`:8271`、`:15091`） | 跳转系统授权页或连接 Smartisan Icon 前的前置说明与取消门控 |
| 关闭联网确认（`showConfirmDialog`） | `OcdSettingsPage` 关闭联网确认（`:45`） | 关闭全局联网将中断更新/天气/在线图标，需明确二次确认 |
| 备份/恢复确认（`showConfirmDialog` / `showChoiceDialog`） | `BackupPreviewPage` 覆盖/恢复确认与同名冲突选项（`:156`、`:191`）、`MaintainedLauncherSettingsHost` 恢复/撤销确认（`:12688`、`:12703`） | 涉及覆盖备份文件或改写桌面布局的不可逆高风险确认 |
| 备份失败提示（`showInfoDialog`） | `BackupPreviewPage`（`:137`、`:202`、`:295`）、`BackupSettingsPage`（`:86`）、`MaintainedLauncherSettingsHost` 备份校验与权限失败（`:12406`–`:12713`） | 备份/恢复权限缺失、文件损坏、校验失败与操作锁冲突的短提示 |
| 共享下载进度框（`Dialog`） | `UpdateSettingsPage.showApkDownloadProgress`（`:301`） | 兼容非独立页触发下载时的共享进度框，支持转入后台下载 |
| 密码兜底框（`Dialog`） | `MaintainedLauncherSettingsHost.openLauncherPasswordFallback`（`:7885`） | 仅在 `ConfirmPasswordActivity` 无法拉起时的桌面 Smali 紧急兜底 |
| 异常降级提示（`showInfoDialog`） | 各页 `catch` 异常提示（`DefaultHomeSettingsPage`、 `DeveloperSupportPage`、`GestureSettingsPage`、`OcdSettingsPage`、`OneHandSettingsPage`、`QuickDesktopSettingsHost`、`RuntimeSettingsPage`、`StatusBarSettingsHost`、`WeatherSettingsPage`、`MaintainedLauncherSettingsHost` `:6287` / `:12219`） | 页面/外部 Intent 打开失败时的安全降级提示，正常路径不触发 |
| 历史静默检查内分支 | `MaintainedLauncherSettingsHost.checkForUpdatesLegacy`（`:10687`–`:10806`） | `checkForUpdates(app, null)` 后台红点轮询恒为 `interactive=false` 不弹窗；前台点击已全部路由至独立 `UpdateSettingsPage`（`UPDATE_CHECK`） |

## 既有拆分边界

2026-12-21 B1+B2+C2+Pro 3 收口批次后宿主共 19,388 行（含 C2 清理 10 个零调用遗留私有方法、删除零调用的 `NativeLauncherSettingsHost.java` / `SmartisanNativeSettingsHost.java` 及独用资产 `launcher/assets/settings_native/` 15 张 PNG 共 2.40 MiB，以及 Pro 3 单板块收口后删除自绘 `gridPreviewBitmap()`），行数仅作定位参考。SearchPage 负责搜索页构建、常用应用和历史，SearchAdapter 负责结果行绑定及回收。PageFlipAdapter、ThemePreviewAdapter、SimpleTextAdapter、SmartisanChoiceDot 已独立。本批新增 `AppIconRowRenderer` 负责 `AppIconAdapter` 的分组头与列表行创建、绑定、回收与异步写回防护，原 `AppIconAdapter` 内部类、多用户 `ownerId` 身份、分组、筛选、缓存键、在线原图同步与第三方图标包本地状态仍留在宿主。同时将天气自动定位开关/状态监听/城市搜索弹窗迁入 `WeatherSettingsPage`，上下滑手势反转提示绑定迁入 `GestureSettingsPage`，后台运行状态文本刷新迁入 `RuntimeSettingsPage`（权限结果与页面恢复钩子仍留宿主）。主题轮询、搜索会话、分身识别、图标缓存、权限及下载仍由原有实现持有。原有公开入口不变，跨文件访问限同包。

### B2 常规设置键与读写登记表

对应[分阶段方案](SETTINGS_REWRITE_PLAN.md) B2 要求，覆盖常规二级页及帮助入口的全部设置键、默认值、反向语义、单位、监听与恢复路径（未改变既有持久化存储位置）：

| 页面 | 存储与键名 | 默认值 / 反向 / 单位 | 监听与界面绑定 | 写入与恢复路径 |
|---|---|---|---|---|
| 语言 `LanguageSettingsPage` | `launcher_settings` / `settings_language` | `""`（跟随系统）；正向；代码串（`""`/`en`/`zh-CN`/`zh-TW`） | 点击行调用 `selectSettingsLanguage` | `prefs.edit().putString(...).commit()`，清理首页缓存与搜索索引并重绘语言页；重进直读 prefs |
| 强迫症 `OcdSettingsPage` | 系统+Prefs `launcher_hide_lable` | `false`；正向；布尔 | `bindSwitch` 仅开关控件触发 | `toggleBoundSwitch` → `writeBoolSetting` + 桌面重载通知；重进 `readSystemBool` |
| 强迫症 `OcdSettingsPage` | `launcher_settings` / `launcher_hide_dock_labels` | `false`；正向；布尔 | `bindDesktopPreferenceSwitch` | `prefs.edit().putBoolean(...).commit()` + `LauncherColdReloadCoordinator.beginDockLabelReload`（失败回滚原值） |
| 强迫症 `OcdSettingsPage` | `launcher_settings` / `launcher_fill_theme_grid` | `true`；正向；布尔 | `bindDesktopPreferenceSwitch` | `prefs.edit().putBoolean(...).commit()`（无冷重载）；重进直读 prefs |
| 强迫症 `OcdSettingsPage` | 系统+Prefs `launcher_hide_navigation_bar` | `false`；正向；布尔 | `bindSwitch` | `toggleBoundSwitch` + `applyLauncherNavigationBarSetting` |
| 强迫症 `OcdSettingsPage` | 系统+Prefs `launcher_hide_badge` | `true`（**反向**：UI 勾选 = `!readSystemBool(..., true)`）；布尔 | `SettingsSwitchBindings.bindBadgeVisibilitySwitch`（`sBadgeReminderSwitch`） | 未授权时先走通知监听授权，不直接置开；授权后 `applyBadgeReminderSetting` 写反向值并同步 `BadgeBridge` |
| 强迫症 `OcdSettingsPage` | 系统+Prefs `launcher_badge_swipe_clean` | `false`；正向；布尔 | `SettingsSwitchBindings.bindBadgeSwipeCleanSwitch`（`sBadgeSwipeCleanSwitch`） | 同上校验通知监听权限后 `applyBadgeSwipeCleanSetting` |
| 强迫症 `OcdSettingsPage` | 系统+Prefs `launcher_unlock_animation_enabled` | `false`；正向；布尔 | `bindSwitch` | `toggleBoundSwitch` → `applyUnlockAnimationEnabled` 更新 `Constants.ENABLE_UNLOCK_ANIMATION` 与 `LauncherBelowKeyguardCompat` |
| 强迫症 `OcdSettingsPage` | `launcher_settings` / `launcher_unlock_wait_for_focus` | `false`；正向；布尔 | `bindUnlockCompatibilitySwitch` | `prefs.edit().putBoolean(...).apply()`（下次锁屏生效，不中断当前动画） |
| 强迫症 `OcdSettingsPage` | `LauncherNetworkPolicy` / `enabled` | `true`；正向；布尔 | 关闭时弹确认框后写入 | `applyLauncherNetworkSetting` → `LauncherNetworkPolicy.setEnabled` + 取消进行中下载/更新检查 |
| 手势 `GestureSettingsPage` | 系统+Prefs `swipe_up_search_enabled` | `true`；正向；布尔 | `bindSwitch`（先跑 `migrateSearchGestureSetting`） | `toggleBoundSwitch`；重进 `readSystemBool` |
| 手势 `GestureSettingsPage` | 系统+Prefs `search_t9_enabled` | `false`；正向；布尔 | `bindSwitch` | `toggleBoundSwitch` |
| 手势 `GestureSettingsPage` | 系统+Prefs `launcher_search_common_apps_enabled` | `false`；正向；布尔 | 宿主 `bindSearchCommonAppsSwitch`（`sSearchCommonAppsSwitch`） | 无使用情况访问权时强制复位 `false` 并弹窗跳转授权，返回 `onSettingsHostResumed` 核验后回显 |
| 手势 `GestureSettingsPage` | 系统+Prefs `search_contacts_enabled` | `false`；正向；布尔 | 宿主 `bindSearchContactsSwitch`（`sSearchContactsSwitch`） | 无 `READ_CONTACTS` 时请求权限，回调在 `onRequestPermissionsResult` 落盘并启停 `ContactSearchRepository` |
| 手势 `GestureSettingsPage` | 系统+Prefs `swipe_down_system_panels_enabled` | `true`；正向；布尔 | `bindSwitch` | `toggleBoundSwitch` |
| 手势 `GestureSettingsPage` | 系统+Prefs `vertical_gesture_direction_reversed` | `false`；正向；布尔 | `GestureSettingsPage.bindVerticalGestureDirectionSwitch` | `writeBoolSetting` + 联动更新三条提示文案，下次 `ACTION_DOWN` 生效 |
| 单手操作优化 `OneHandSettingsPage` | `launcher_settings` / `one_hand_prefer_left`、`one_hand_dock_flip_direction`（同步写回 `dock_slide_reverse_enabled`） | `prefer_left=false`（右手）、`dock_flip_direction=0`（右向左滑）；正向；布尔 / `0\|1` | 左右手单选卡片与 12/20 宫格 Dock 滑动示意图卡片 | 写 prefs 并立即调用 `applyDockSlideDirectionPreference` 刷新 `Constants.SLIDE_DOCK_ACTION_TYPE`；升级保留旧 `dock_slide_reverse_enabled` 兼容回退 |
| 动态天气 `WeatherSettingsPage` | `WeatherBridge` prefs / `automatic_location`、`manual_city`、`manual_latitude_bits`、`manual_longitude_bits` | `automatic_location=true`；正向；坐标以 `Double.doubleToLongBits` 存 `long`，时间 ms | `bindWeatherAutomaticSwitch`、`bindWeatherStatusUpdates`（随 attach/detach 注册注销 `SharedPreferences` 监听） | `WeatherBridge.setAutomaticLocation` / `setManualLocation`（手动选城自动关闭自动定位）；无位置权限请求粗略位置 |
| 状态栏 `StatusBarSettingsHost` | `StatusBarHeightCompat` / `status_bar_auto_enabled`、`status_bar_extra_dp`、`dock_extra_dp` | `auto=true`，`extra_dp=0`，`dock_extra_dp=0`；正向；`dp`（范围 `-4..16`，步进 2） | 开关与确认单选弹窗 | 同步 `commit()` 后触发 `LauncherColdReloadCoordinator.beginStatusBarCompatReload`；保存失败弹 Toast 不重载 |
| 快捷桌面 `QuickDesktopSettingsHost` | `QuickDesktopController` / `enabled`、`card_*`、`custom_header_text`、`selected_music_package`、`payment_provider` | `enabled=false`、四张卡片默认 `true`、`custom_header_text="0步"`、`payment_provider="alipay"` | 开关控件独立响应，卡片/签名行点击进子页或弹窗 | `QuickDesktopController` 唯一读写入口 |
| 后台运行 `RuntimeSettingsPage` | `launcher_settings` / `background_runtime_{autostart,power}_{pending,checked}` | `false`；正向；布尔 | `trackRuntimeSettings` + `RuntimeSettingsPage.updateStatus` | 跳自启/电池设置前设 `pending`，返回 `onSettingsHostResumed` 核对并置 `checked` |
| 默认桌面与帮助 `DefaultHomeSettingsPage` / `AboutPage` / `MainSettingsPage` | `launcher_settings` / `default_home_pending_v1`、`default_home_return_page_v2`；刷新率为只读系统显示模式（`Hz`） | 默认无挂起状态；关于/支持开发者/刷新率入口不写桌面设置键 | `DefaultHomeSettingsPage` 返回时清理挂起键；`AboutPage` 外链缺失捕获 `ActivityNotFoundException`/`SecurityException` 提示不崩溃 | 系统 `RoleManager` / `PackageManager` 实时查询，刷新率跳转按品牌候选降级至 `ACTION_DISPLAY_SETTINGS` / `ACTION_SETTINGS` |

原机资源来自 build/pro3-reference/pro3-settings/index.csv。framework 目录中的开关、单列 NinePatch 和 shadow 直接复用，单卡用已有 zz_pro3_about_surface/shadow。stock 双列 16 张含编译后的 npTc，须用 tools/apktool.jar 的 ResNinePatchStreamDecoder.decode 还原拉伸边界。缺原机资源时沿用旧绘制。PRO3_PREVIEW 只控制卡片和标题，完整回退需一并恢复布局、SwitchEx 和资源。
