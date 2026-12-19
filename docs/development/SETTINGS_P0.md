# 设置重写 P0 基线

分支 codex/settings-rewrite 从 GitHub main 的 fc8103d015a2a816cf3666732fc9ac85bfa5919d 切出。范围为[分阶段方案](SETTINGS_REWRITE_PLAN.md)的验证准备。当前没有新旧页面切换，也没有更改用户设置。

## 可复现输入

- 以源码构建，不使用仓库中历史 APK 代替。2026-12-19 根目录 build.bat 成功，1.6.41 / 54，v1、v2、v3 签名验证与 16 KiB 对齐通过。此轮本地归档在 build/settings-p0-base/launcher-signed.apk。SHA-256 为 `19adc28dd438f63ff3ee3fca26a15c5c2ce9ffc8fbf111abc807269095674729`。
- X200s V2458A，API 37，1260×2800，525 dpi，桌面设置显示 120 Hz。在机包 SHA-256 为 `40e8b31891f34301fca256b34f0d8aef7b2ef76acf8fdb16054ee8b92b7c72d1`，与本地 build/x200s-ab/badge1 样包一致。样包与重建包 1,960 个 ZIP 条目逐个解压后内容一致，整包字节有别。没重装，未授权改变的系统设置保持原状。
- [冻结清单](SETTINGS_REWRITE_INVENTORY.md)覆盖 25 个 Smali 文件，89 次静态调用、1 次读取和 1 次写入。sLauncherFrameReportPending 必须保持 public static volatile boolean 且可写。已补入返回 View 的 showBackupPreviewPage。实际测试仍需覆盖 Java、反射、动态布局和跨应用入口。

## 首页绑定核对

全部以 MaintainedLauncherSettingsHost.bindPage 为入口。下表为代码静态映射，不能当作真机逐项通过。每组改造前补齐各二级页、默认值、失败返回和写回证据。原有拼写保持不变。

| setting_main.xml 中的 ID | 原有处理和验收约束 |
|---|---|
| view_title、single_block_viewstub、launcher_settings_switcher_viewstub | Title 和 bindGrid。旧资源 9、16 对应 12、20 宫格。保留 confirmLauncherMode 的确认和取消，检查动态插入的 multi_block_fast_launch_app |
| item_id_themes、item_page_flip_anims、item_id_launcher_wallpaper | showThemePage、showPageFlipPage、showWallpaperPage。透明模式隐藏主题和动画并强制默认动画。壁纸还取决于 shouldShowLauncherWallpaperSetting |
| item_id_icons、item_id_profile_apps、item_id_privacy_password | showIconPage、showProfileAppsPage、showSettingsPagePasswordEntry。保留分身用户、认证和返回 |
| setting_ocd_options、item_id_status_bar_compat、item_id_search_vertical_gestures | showOcdOptionsPage、showStatusBarSettingsPage、showSearchVerticalGesturesPage。区分首页隐藏项与子页开关 |
| setting_onestep_entry | 已安装才显示入口。布局无该行时检查 attachSettingsSwitchTo 兼容路径 |
| item_id_quick_desktop_enabled、id_quick_desktop_enabled_tips | bindQuickDesktopEnabledSwitch。开关交给 QuickDesktopController，点击标题独立导航 |
| item_id_transparent_theme、id_transparent_theme_tips | bindTransparentThemeSwitch。保留透明模式键和动画互斥 |
| setting_dynamic_weather、id_dynamic_weather_tips | launcher_dynamic_weather_calendar_enabled 默认 false，启用才进入 showDynamicWeatherPage |
| item_id_hide_lable、item_id_hide_navigation_bar、item_id_hide_badge、item_id_badge_swipe_clean、item_id_unlock_anim、id_unlock_anim_tips | 首页隐藏。绑定分别涉及 launcher_hide_lable、launcher_hide_navigation_bar、launcher_hide_badge、launcher_badge_swipe_clean、launcher_unlock_animation_enabled。角标隐藏键反向，禁止绑定回显时改权限 |
| item_id_enable_cellular、id_enable_cellular_tips、setting_share、setting_feedback、setting_user_experience | bindPage 显式隐藏，保留原条件，不因布局中存在而启用 |
| more_check_upgradation、more_check_upgradation_text | 版本显示 appVersionName 和 bindUpdateBadge。保留检查、下载和已验证安装入口分流 |
| setting_battery_optimization、setting_high_refresh_rate、setting_high_refresh_rate_status | showBackgroundRuntimePage、bindHighRefreshRateItem，返回刷新实际状态 |
| setting_switch_launcher、setting_open_recents、item_id_desktop_backup | showDefaultHomeOptions、canOpenVivoRecents 条件、showDesktopBackupPage。保留系统返回和恢复锁 |
| setting_about_us、setting_language_bar | showAboutPage、showLanguagePage。返回原位置，语言变化后重取文案 |

## P1 试点前现场

X200s 点击 Dock 进入 ThemeChooserActivity，滑到末尾打开“关于我们”后返回。先手动路径核对一次，再在同一进程三轮采集 gfxinfo framestats。每轮进退后核对页面截图，三次均回到原滚动位置，最终返回 HOME。未进入作者外链或开发者支持。现场在 build/x200s-ab 的 p0main、p0bottom、p0about、p0back 截图和 p0_frames.csv，本地保存。

| 方向 | 三轮有效帧数 | 每轮帧耗时中位数 ms | 每轮最长帧 ms |
|---|---|---|---|
| 首页底部进入关于 | 24 / 24 / 24 | 5.06 / 7.39 / 7.37 | 16.51 / 15.40 / 23.41 |
| 返回首页底部 | 23 / 23 / 23 | 7.51 / 5.96 / 7.02 | 17.96 / 18.62 / 20.90 |

同窗口前后 IntendedVsync 差集，限 Flags 为 0 且完成时间有效，耗时为 FrameCompleted 减 IntendedVsync。该值反映应用绘帧，无法推断物理触摸到呈现或 GL 桌面快翻。当前只测热路径，样本量不满足发布门槛。

保留 setting_about_us 的 ABOUT 返回标记、about_logo_image 深色覆盖、隐藏的 setting_more_product、setting_follow_view 与 setting_tips_view。保留 setting_follow_weixin 实际打开的作者链接、失败提示、setting_developer_support、原有信息行及异常时的版本信息弹窗。首次只读试点不得更改这些动作。

## 运行方式

PowerShell 在项目根目录执行。JDK 与 SDK 按本机替换，APK 可指向本次归档或下一版候选。

```powershell
$jdk = Split-Path (Split-Path (Get-Command java).Source)
python tools/tests/settings_session/run_tests.py --jdk $jdk
python tools/tests/settings_resources/run_main_cache_probe.py --jdk $jdk --output build/settings-p0-base/main-cache
python tools/tests/settings_resources/run_theme_state_probe.py --jdk $jdk --output build/settings-p0-base/theme
python tools/tests/settings_session/check_settings_abi.py --apk build/settings-p0-base/launcher-signed.apk --dexdump D:/sdk/build-tools/37.0.0/dexdump.exe
```

会话 33 项及接线、缓存 70 项、主题状态 29 项通过。ABI 检查验证 classes2.dex 公开静态成员、当前 Smali 引用集合与冻结清单，不能替代方法体行为测试。待补桌面浮层、其他设备、冷开和热开完整采样、夜间/语言/字体截图及敏感操作隔离验证。P0 尚未放行生产页面替换。
