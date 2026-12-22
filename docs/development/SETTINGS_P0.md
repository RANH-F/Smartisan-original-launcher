# 设置重写 P0 基线

分支 codex/settings-rewrite 从 GitHub main 的 fc8103d015a2a816cf3666732fc9ac85bfa5919d 切出。范围为[分阶段方案](SETTINGS_REWRITE_PLAN.md)的验证准备和 P1 只读试点。未更改用户设置。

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

会话 33 项及接线、缓存 70 项、主题状态 29 项通过。ABI 检查验证 classes2.dex 公开静态成员、当前 Smali 引用集合与冻结清单，不能替代方法体行为测试。

## P0 补验与 P1 边界

X200s 点击 Dock 后前台为 ThemeChooserActivity。静态搜索未找到 LauncherSettingsOverlayHost.openFromDesktop 的直接调用者，不能据此删除浮层。保留原路径，只验证了浮层会话与缓存夹具。后续如果恢复该入口，需要单独实测转场、返回与宿主销毁。

以下为旧 P1 试点记录。当前候选见下文 Pro 3 公共样式。P1 局部替换仅在 showAboutPage 原绑定位置执行。SettingsAppearance.PRO3_PREVIEW 为当前测试构建开关，设为 false 后重新构建可走原绑定。未找到控件或所需资源 ID 时保留原页。继续使用原有透明标志、致谢文本及横线、标题、开发者支持、作者链接、滚动和返回处理。不新增设置键、后台服务或外部安装依赖。两个原始底图取自坚果 Pro 3 的 framework-smartisanos-res.apk，密度 xxhdpi，原名 group_list_single.9.png 和 list_content_item_single_shadow.9.png。对应 build/pro3-reference/pro3-settings/index.csv 的哈希已核对。只读卡片使用未按下态，深色沿用 SettingsAppearance 的滤镜。

复测时先核对 git 工作树与 build 下既有产物，保留原包后从仓库根目录执行 `.\build.bat`。构建输出为 build/launcher-signed.apk，另存到对应测试目录。默认 SettingsAppearance.PRO3_PREVIEW=false 对应 legacy。单独做试点包时在隔离副本将该常量设为 true 对应 trial，其他输入保持一致。回退只需用 false 重新构建并同签名覆盖，不清数据。以下目录为本机留档，换环境需从 P0 提交和当前源码分别构建。

用 `adb devices -l` 核对设备。先确认签名与在机版本匹配，在非桌面前台使用 `adb -s $serial install --no-incremental -r $apk` 覆盖安装，回到桌面后执行下列检查。探针校验 APK 身份、资源 ID 与开关，在独立进程直接绘制卡片，不修改系统语言、字号或夜间模式。legacy 也会绘制试点素材，因此还要核对真实页面。

```powershell
$serial = Read-Host '测试机序列号'
$mode = 'legacy' # set to trial for the opt-in build
$apk = "build/p1-${mode}4/launcher-signed.apk"
$jdk = Split-Path (Split-Path (Get-Command java).Source)
python -B tools/tests/settings_session/check_settings_abi.py --apk $apk --dexdump D:/sdk/build-tools/37.0.0/dexdump.exe
python -B tools/tests/settings_resources/run_about_probe.py --baseline build/settings-p0-base/launcher-signed.apk --apk $apk --jdk $jdk --sdk D:/sdk --serial $serial --expect $mode
```

资源表原有 4,579 个 ID 全部保持，新增两个 drawable。4 个密度、简繁英、两档 fontScale 配置下检查非空文案及浅→深→浅的 72 次卡片绘制。探针不能证明整页大字体排版、翻译准确或系统深色切换。曾尝试在独立 shell 进程测字体排版，ROM 默认字体未初始化导致该测试进程中止，未计作通过。

### 独立功能验证边界

开发者支持 15 项及语言、离线素材检查通过。使用隔离数据通过备份偏好 33 项、图像 184 项、预览 52 项、恢复任务 122 项、检查点 144 项、主题回退 31 项、撤销保护 85 项。未使用个人备份或触发真实恢复。导出异常用例已补验，见开发日志 2026-12-20。完整放行前还需验证其他 ROM、真实进程冷启、完整页面语言及大字体切换、授权拒绝及系统安装返回。P1 测试包不得作为全量通过的发布包。

## X200s 顺序对照 2026-12-20

最终候选 build/settings-p1-final/launcher-signed.apk 在机 SHA-256 为 `924d9391991e96ab87b58ac735b87cb813f92d25da1476aad4d5a0e58b479e12`。同签名覆盖，未清数据。旧包和最终包各 3 轮，每轮 am start -W 启动 ThemeChooserActivity 10 次，再对“关于我们”进入和返回各测 20 次。系统报告 HOT 或 WARM。两版顺序测试，中间有一版调整前的试装，不能视为交替随机实验。原始结果在 build/x200s-ab/ 下的 oldp1、finalp1 前缀日志、截图及帧 CSV。

| 测项 | 基线中位 / P95 / 最大 ms | 最终中位 / P95 / 最大 ms |
|---|---|---|
| 设置启动 TotalTime，各 30 次 | 88.50 / 99.30 / 102 | 88.00 / 108.05 / 124 |
| 进入关于，1439 / 1440 帧 | 7.15 / 13.49 / 28.17 | 7.14 / 13.29 / 24.00 |
| 返回首页，1380 / 1377 帧 | 7.33 / 11.55 / 27.09 | 7.13 / 11.31 / 28.04 |

设置启动 P95 增幅约 8.8%，超过 5% 警戒值。旧版首个样本为 HOT 74 ms，候选首次为覆盖安装后 WARM 124 ms。作为敏感性分析，分别剔除各自第一个样本，P95 为 99.6 / 100.4 ms。主结果保留全部样本。不能把差异归因于卡片，也不能宣称启动性能通过。扩大试点前补相同安装条件、进程状态和交替轮次的对照，单列首次资源复制及 PSS。

实测从 Dock 进入设置、关于、开发者支持，系统返回至关于，点标题返回箭头回到首页原位置，再返回桌面。未触发外部链接。通知监听安装前后均连接，未验证真实消息增减。本轮未见新增 Launcher 崩溃。应用窗口帧数据不代表桌面 GL 性能。

### 相同安装条件复测

X200s 依次覆盖安装 A B B A A B，A 为 settings-p0-base，B 为 settings-p1-final。每轮校验在机 SHA-256，返回 HOME 等待 8 秒，使用 am start -W 启动 ThemeChooserActivity，核对焦点和进程后按返回键。每轮 11 次均为 WARM，首个单列。原始记录在本地 build/x200s-ab/p1abba.txt。

| TotalTime（ms） | A | B |
|---|---|---|
| 每轮首次 | 128 / 115 / 121 | 120 / 128 / 135 |
| 后续每轮 10 次 P95 | 104 / 100.2 / 108.2 | 94.95 / 105.65 / 94.4 |
| 后续各 30 次 P50 / P95 / 最大 | 91 / 105.55 / 110 | 85.5 / 101.75 / 107 |
| 每轮结束后进程 PSS（KiB） | 791081 / 790238 / 703838 | 702052 / 缺失 / 708959 |

第三轮结束采集内存时 ADB 短暂断连，第四轮起续测。后续启动 P95 未复现上次回退，轮间有波动。首次中位数 121 → 128 ms，仅各 3 次，未拆出资源复制时间。缺少完整内存样本、触摸到可交互时间及规定的冷开和热开轮次，不作为发布结论。

备份修复后另构建 settings-p1-journal，SHA-256 为 `7f87255ab79626d3ecb68e4e93cd357fe9e6aadb6b635d4b35473aff93670da1`。与 B 逐项解压对比，仅 classes2.dex 及签名条目有变化。两包均为 58,252,270 字节。以上性能样本属于 B。

最终包在 X200s 覆盖安装并核验哈希。Dock 区域和历史截图的平均通道差约 4.2，略超 4 的自动阈值。人工核对设置入口位置后保留设置内截图校验，首页、关于、开发者支持及两种返回操作通过。资源 ID、72 次绘制、设置 ABI 及通知服务连接复核通过，测试时段未发现新增 Launcher Java 崩溃。

### P1 双路径复核 · 2026-12-20

以下是布局修正前的两个样包。前面的 WARM 统计来自上一轮，不代表这两个包的性能。均经 build.bat 构建，v1/v2/v3、16 KiB 对齐、62 个 ABI 成员及 91 处引用通过。解压比对只差 classes2.dex 和签名条目。会话 33、首页缓存 70、主题状态 29 项通过。

| 本地 build 子目录 | 编译开关 | launcher-signed.apk SHA-256 |
|---|---|---|
| p1-trial2 | true | 51df30145b1cf0ca7aee4dc04d3304f7358a937e3ad6702e1b437098ae33008a |
| p1-legacy2 | false | 7be4dfd49437c35981b5cdcc1b1b94eb8856270ac6b64d6985f4ca8a8dac9aa9 |

X200s 先装 trial 再覆盖 legacy，结束时为默认旧样式。各包核对在机哈希、编译常量、4,579 个旧资源 ID 和 72 次卡片绘制。由 Dock 进设置，滑到底部进入关于，打开支持开发者，系统返回后点标题箭头，核对首页底部位置。每包再做 3 次进入关于后约 120 ms 发返回键，均回到原位置，最后返回 HOME。通知监听已连接，本轮 crash 缓冲未见新增 Launcher Java 崩溃。未触发真实消息。

本机 build/x200s-ab 下 trial2_about.jpg 与 finalp1about.jpg、legacy2_about.jpg 与 oldp1about.jpg 分别比较，315×700 缩略图排除顶部 36 行后同组像素差为零。仅证明当前中文浅色截图一致，不能代替原分辨率、其他配置、动画或完整数据写入验证。

### P1 最新整页验证 · 2026-12-20

用 X200s V2458A 测试。build/p1-legacy4 的 launcher-signed.apk SHA-256 为 9203ae7a2d540bcfa578d7de3863b32141352a9a913585d95763d20a017eb228，build/p1-trial4 为 d0bbd42e179170d14c7542b72486547a1eb6549abe096a30e5fb460710e69679。两包 v1/v2/v3、16 KiB 对齐及设置 ABI 均通过，设置资源归档一致。手机已覆盖安装并保留 legacy4，4,579 个资源 ID、72 次绘制、Dock → 首页 → 关于 → 支持开发者及返回、3 次快速返回通过。trial4 仅在隔离环境运行。默认包与 legacy2 相比，除签名外只变更设置资源归档。

复测前填好上文的 $jdk 和 $serial。下列命令只安装独立临时测试包，不覆盖 Launcher。需已解锁且允许安装测试包的设备。运行前确认测试机可用，结束后检查临时包已移除。输出目录每次换新，避免覆盖证据。

```powershell
$out = "build/p1-matrix/run-$(Get-Date -Format yyyyMMdd-HHmmss)"
foreach ($mode in 'legacy','trial') {
    $apk = "build/p1-${mode}4/launcher-signed.apk"
    python -B tools/tests/settings_resources/run_about_matrix.py --jdk $jdk --sdk D:/sdk --serial $serial --apk $apk --output $out
    if ($LASTEXITCODE -ne 0) { throw "About matrix failed for $mode" }
}
```

- build_about_matrix.py 将原包的两个 DEX 和设置资产放入独立测试 APK，使用临时签名、独立 UID 和缓存，不注册 HOME、通知服务或网络权限。Page.java 调用实际 showAboutPage，在重建测试 Activity 时切换配置。run_about_matrix.py 核验测试包身份，收集结果后卸载本次测试包。工具只用于本项目可信构建。
- 本地证据在 build/p1-matrix/final/test.about.p 加源包哈希前 12 位的目录。results.txt 对应 0–11.png。每 4 项一组，依次为简中、繁中台湾、英语。组内为 1.0 浅、1.0 深、1.5 浅、1.5 深。每版 12 项通过，人工抽查 0、7、10。完整滚动内容由 View.draw 导出，不含系统栏与转场。每组检查标题、配置、文本高度、两列交叠、标签对齐和页面绑定前后测试包 launcher_settings 的值。未证明同值重复写入次数、其他偏好文件、实际手机数据、港版配置或真实宿主热切换。
- 复查 launcher 的 Java 和 Smali，openFromDesktop 仅见定义，私有 open 由它调用。Launcher.smali 对浮层的直接引用为 isShowing、handleSettingsBackKey、onBackPressed、onDestroyed、handleNewIntent、onLauncherStopped。handleNewIntent 只处理已显示浮层的 HOME 关闭。没有确认反射或厂商外部调用，浮层仍标未实测。保留原有代码。

### P1 原宿主交互验证 · 2026-12-20

在上一节循环的 run_about_matrix.py 命令末尾加 `--host`，需要 API 31 以上。在同一独立测试包注册源 DEX 的 ThemeChooserActivity 和测试专用 HostProbe。脚本只对测试包执行 am start -S，每种语言分别启动。点击语言选项后返回首页，滚到末尾确认关于行可见，进入关于，调用测试包自己的 setApplicationNightMode 浅→深→浅，检查标题及标志卡片背景的绿色通道。进入支持开发者，连续两次调用原 Activity 的 onBackPressed，再点关于约 120 ms 后返回。没有设置手机全局夜间模式或字号。

X200s 本机记录为 build/p1-matrix/host3 下两个测试目录的 host0.txt 至 host2.txt。legacy4 与 trial4 各通过简中、繁中台湾、英文三次流程，卡片采样均为 255/32/255，普通及快速返回的首页滚动位置均保持，简繁 5378 px，英文 5513 px。每次选择语言后至最后返回，测试包 3 个已落盘偏好文件对应的 SharedPreferences 值未见差异。两版静态布局各 12 项同时通过，测试包已移除。

结论只适用于独立 UID 下的实际宿主类和测试 Application。未统计同值重复写入、瞬间写入再撤销、数据库与外部动作。快速返回通过程序点击及回调验证最终位置，不代表手指事件、逐帧动效或系统预测返回。每种语言独立启动，未连续跨语言切换。同一页面的夜间热切换已测，字号仍为单独布局测试。未将该记录计为生产包冷启动或浮层验收。

### P1 页面拆分后的集中验收 · 2026-12-20

本机 build/p1-batch133503 下 trial.apk 与 legacy.apk 均通过 build.bat、签名、16 KiB 对齐及 ABI（62 个成员、91 处引用）。原有 4579 个设置资源 ID 保留，新增三张 zz_pro3_about 九宫格，两包设置归档一致。标题底图直接取自 build/pro3-reference/pro3-settings/framework/res/drawable-xxhdpi/title_bar_bg.9.png。沿用 background.xml、title_bar_shadow、bindBackTitle 和 SettingsAppearance。

X200s 上仅用 trial.apk 的独立包，证据见 check 与 host2。12 组布局标题高 158 px（525 dpi，约 48 dp），无文字溢出。三种语言夜间切换、进入支持页、正常和快速返回、滚动位置及偏好快照通过。简中另重建 ThemeChooserActivity，在隔离进程中以 1.5 倍字号从首页重新打开关于并点标题返回。未修改系统字号，未打开外链。点击回调单样本约 22–24 ms，不能换算成首帧或判断性能提升。

复跑沿用上节命令。仅修改 HostProbe 时将 --host 换成 --host-only，指定新的输出目录，无需重打桌面 APK。完整验收仍用 --host。浮层、正式桌面进程、跨机和性能对照不计入上述结果。

### X200s 集中对照与 P2 首批 · 2026-12-20

P1 使用 build/p1-batch133503 下 legacy.apk 和 trial.apk，各 58,252,270 字节。X200s 525 dpi、120 Hz，AB 交替三轮。隔离包只带候选 DEX 和设置归档，系统 am start -S -W 每轮 10 次 COLD。正式同签名包交替覆盖安装，每轮另记安装后首次启动，再测 20 次 WARM 和 20 次关于往返。未清数据，已恢复 eb72db93515f 开头的原在机包。原始记录见本地 build/p1-perf20，分析脚本在 build/x200s-ab 下的 stats20、segments20、timeline20。

| 指标（毫秒，P50 / P95） | 旧版 | 试点 |
|---|---|---|
| 隔离进程冷开，各 30 次 | 458.5 / 522.1 | 459.5 / 530.3 |
| 正式包热开，各 60 次 | 91 / 106.05 | 90 / 105.05 |
| 进入关于绘帧，各 1439 帧 | 3.75 / 8.85 | 3.75 / 9.14 |
| 返回首页绘帧，1379 / 1380 帧 | 3.41 / 6.77 | 3.47 / 6.98 |
| 输入事件至进入首个报告呈现帧，各 57 次 | 30.64 / 37.19 | 30.66 / 35.56 |
| 返回事件至首个报告呈现帧，各 60 次 | 39.64 / 47.80 | 41.01 / 52.21 |
| 返回事件至过渡末帧 | 176.44 / 182.41 | 177.43 / 185.31 |

- 隔离首次启动 657 / 618 ms，正式安装后首次分别 138、114、122 / 124、127、123 ms，包含启动工作，未独立计时复制。关于 PSS 中位数 699.3 / 705.2 MiB，离开后 626.0 / 638.4 MiB。电池温度随轮次从 20.0 升至 23.4 ℃。
- 进入及返回最长帧分别 35.50 / 33.94、27.06 / 25.86 ms。超过 8.33 ms 的进入帧 86 / 91，返回各 60，所取有效帧没有超出系统 FrameDeadline。点击采用 input_interaction 匹配 gfxinfo DisplayPresentTime，每轮首次进入缺独立事件已剔除。首个呈现帧可能是按压反馈，不能等同可交互画面。
- 返回首帧 P95 增加 9.2%，超过旧版三轮 45.03–48.74 ms 范围。HandleInputStart 至 FrameCompleted 的 P95 为 18.84 / 18.72 ms，FrameCompleted 至 DisplayPresentTime 为 13.56 / 19.03 ms。不同区间分位数不可相加，尚不能归因于样式。最后一轮各 20 次退出设置，Perfetto 的桌面 BLAST 事务结束 P95 为 52.53 / 47.82 ms，呈现类型未指定，不能证明桌面首个有效图像。
- P2 旧样式候选在 build/p2-batch135455。构建、签名、16 KiB 对齐、ABI 62/91、会话 33、缓存 70、主题 29 通过。展开方法后原首页顺序、条件和动作等价。X200s 用 --host-only 在独立 UID 下验证首页 16 个监听及 6 个隐藏项、三语言夜间往返、支持页、滚动、偏好快照和简中 1.5 倍字号重建。未逐项执行外部跳转或写入，正式桌面未安装 P2。

## 2026-12-20 Pro 3 公共样式

当前候选 build/settings-bulk20/run190652/launcher-signed.apk，1.6.41 / 54，SHA-256 前缀 1ef73c82c580。签名、16 KiB 对齐、62 个 ABI 成员与 91 个调用点通过。使用下文同一命令更换 APK 路径和输出目录，加 --host-only --pages。最终隔离测试结果位于 run190652/range/test.about.p1ef73c82c580/，含中英文三组 host 报告和 9 张视图绘制图。首页图为整段滚动内容，使用灰色底，不含系统栏。12 组关于布局在对齐修正前的 run190348 验证。

X200s 验证 11 个首页导航行的文字起点与垂直中心（1 dp 容差）、右侧状态避让、三语言页面返回、两个开关按压与取消后单次写入、简中强迫症页深浅切换。切换系统外观时隔离包注入的字号 1.5 被设备原配置 0.9 替换，原页底 4840 px 超过新上限 4116 px，实际返回 4116 px。字号不变时要求原位返回。未改系统字号。壁纸入口隐藏。未覆盖所有选择器、跨 ROM、真实数据恢复和返回首帧 P95，不能作为性能放行依据。正式桌面未覆盖，隔离包已卸载。

## 2026-12-20 首页导航与备份预览

候选 build/settings-bulk20/run185113/launcher-signed.apk。复用下方命令，将 run183836 改成 run185113，并给 --output 指定新目录。X200s 隔离包证据在 run185113/check/test.about.pc1ea8702e399。三语言检查 11 行图标和 60 dp 文字起点、可见状态值避让，以及离屏加载的准备提示与五个恢复专用行隐藏。12 组布局和原有宿主回归通过。壁纸仍隐藏。未做真实文件操作或完成态预览，未验证所有行的像素、读屏及其他 ROM。会话、缓存、主题状态和 settings_read_and_restore_listener 均通过。旧测试对宿主 readSystemBool 的定位已同步包内可见性。

## 2026-12-20 批量拆分验收

候选 build/settings-bulk20/run183836/launcher-signed.apk，1.6.41 / 54。签名、16 KiB zipalign、62 个 ABI 签名及 91 个调用点通过。会话 33、首页缓存 70、主题状态 29 项通过。根目录 build 下原有四个产物已按哈希核对恢复。

在 X200s 上使用隔离包，复测命令如下，输出目录需空闲。

```powershell
python -B tools/tests/settings_resources/run_about_matrix.py --jdk $jdk --sdk D:/sdk --apk build/settings-bulk20/run183836/launcher-signed.apk --serial 10AG6F1XUR00DD0 --pages --output build/settings-bulk20/recheck
```

check/test.about.p13808300a4cb 下 results.txt 和 host0–2.txt 记录 12 组关于页布局、简繁英三组宿主往返、明暗切换和滚动位置，简中另测 1.5 倍重建。状态栏、上下滑手势、后台运行、备份入口、翻页、强迫症均可进入返回。主题自动补位和解锁等待焦点各切换两次，逐次检查一次偏好变化通知、值及开关回显。壁纸入口三组均隐藏，未验。测试结束已卸载隔离包。未覆盖真实桌面、主题应用、图标同步、系统授权、备份恢复和 OTA。历史 PSS 是整个进程的占用，不能作为关于页独占内存。本轮不更新 P1 性能结论。

## 2026-12-21 A0 核对与 B1/B2 展示层离线验证

- **A0 现场与包身份**：分支 `codex/settings-rewrite`，HEAD `0786783f`，确认无并发构建占用 `build/`；参考目录 `clean_launcher`、`clean_launcher_raw`、`build/pro3-reference/pro3-settings`、`build/decompiled_theme_check/com.smartisanos.launcher-3` 齐全（缺 `original_apks/com.smartisanos.launcher-3.apk`）。证书均为 `414a736325830c0357e6fc3977195ae0b0e42e48288624fbc2fc415df30566fa`，版本 `1.6.41 / 54`（`minSdk 23 / targetSdk 28`）：
  - 根 `build/launcher-signed.apk`（构建前后按字节恢复核对）：`58,256,366 B`，SHA-256 `FBC899FC23F3345488BF9C784863B8B7172ACD2B03425F8E82548B7983AEFFDE`
  - P0 基线 `build/settings-p0-base/launcher-signed.apk`：`58,235,886 B`，SHA-256 `19ADC28DD438F63FF3EE3FCA26A15C5C2CE9FFC8FBF111ABC807269095674729`
  - 上批候选 `build/home-vectors/run2/launcher-signed.apk`：`58,321,902 B`，SHA-256 `D0AE54F0A2261F97F7DD32036BB68684EE782CD0EDB7FF9B263D6D14A13B75F0`（ABI 62/91 通过）
  - 本批新候选 `build/settings-b1/run1/launcher-signed.apk`：`58,321,902 B`，SHA-256 `BF1BBC61979FFFFBE9ABDD226D005F5FFB826ECF226BFA1B80D5370A704723F4`
- **B1 改前基线与拆后验证**：先在未改生产源码前仅修复 `tools/tests/app_icon_candidates/{run_tests.py, AppIconProbe.java}` 对 `static final class ManagedIconSource`、双重载 `resolveManagedIconSource`、IconHub 边界及平铺筛选 `sAppIconFilter` 的夹具偏移，取得改前绿线（`PRODUCTION_ICON_CHECKS=216`、`UI_WIRING_STATIC_CHECKS=18`、`icon_preview=167`）。拆出 `AppIconRowRenderer.java` 并迁出 B2 天气/手势/后台运行残留展示辅助后，通过 `build.bat` 集中构建新候选 `build/settings-b1/run1/launcher-signed.apk`，全部离线检查通过：
  - `apksigner verify` v1/v2/v3 通过，证书一致；`zipalign -c -P 16 4` 通过；`aapt2 dump badging` 确认 `1.6.41 / 54`、`minSdk 23 / targetSdk 28`；`dexdump` 确认 `classes2.dex` 含 `AppIconRowRenderer`、`WeatherSettingsPage`、`GestureSettingsPage`、`RuntimeSettingsPage`
  - `check_settings_abi.py`：`PASS settings ABI: 62 signatures, 91 call sites`
  - `settings_session/run_tests.py`：33 项及生命周期接线通过
  - `settings_resources/run_main_cache_probe.py --output build/settings-b1/run1/main-cache`：70 项通过
  - `settings_resources/run_theme_state_probe.py --output build/settings-b1/run1/theme`：29 项通过
  - `app_icon_candidates/run_tests.py`：216 项生产行为检查 + 19 项静态接线检查 + 目录搜索检查通过
  - `app_icon_candidates/run_row_renderer_tests.py`：31 项真实行渲染器测试通过（空列表头、卡片底图、视图复用清理、主身 `ownerId=0` 与分身 `ownerId=999` 隔离、代际递增拦截、取消会话拦截、热缓存与离线回退）
  - `icon_preview/run_tests.py`：167 项及适配器/渲染器会话身份与销毁接线通过
  - `oem_compat/run_tests.py --suite status`：10 项天气状态生命周期监听测试通过（已指向 `WeatherSettingsPage.java`）
  - 暂存复核追加完整 oem_compat 的定位 390、图标 114、刷新率 47、天气状态 10 项；设置读取优先级与恢复监听 13,131 项。均为本地测试，不能代替 ROM 验收。
- **设备阻塞与未验范围**：本轮 `adb devices -l` 仅见 `61edbd2a (DT1902A)` 与 `b2a4da1c (vivo_X21A)`，**vivo X200s（`10AG6F1XUR00DD0` / `V2458A`）未连接**，未用其他机型替代。A1 隔离矩阵、A2 正式宿主（含 B1 真实应用图标列表滚动/主分身/选图返回及 B2 常规设置交互）、A3 性能与 P0/P1 缺口均待 X200s 接入后使用 `build/settings-b1/run1/launcher-signed.apk` 补验。

## 2026-12-21 C1（P5）资源去耦评估与 C2 只读盘点

- **资源表与硬编码 ID 冲突**：
  - 主包 `build/settings-b1/run1/launcher-signed.apk`（`com.smartisanos.launcher`，Package ID `0x7f`）通过 `apktool b` 直接拷贝原版 `launcher/resources.arsc`（`477,624 B`，2,523 个 ID），二进制 `launcher/original/AndroidManifest.xml` 含 6 个 `@0x7f......` 硬编码引用，`launcher/smali/` 含 **132 个文件、14,347 处引用、2,530 个唯一 `0x7f......` ID**。
  - 内嵌包 `assets/settings_maintained/maintained-settings-res.apk`（`com.smartisanos.home`，Package ID 同为 `0x7f`）含 4,657 个 ID、1,872 个 ZIP 条目（`resources.arsc` `1,883,404 B`）。
  - 两表存在 **2,010 个数字 ID 重叠**（其中 1,970 个映射到不同 `type/name`）及 **1,577 个同名同类型冲突**（`style` 323、`drawable` 299、`string` 233、`attr` 225、`id` 147、`dimen` 100、`color` 93、`array` 72、`layout` 41、`integer` 24、`anim` 15、`bool` 3、`xml` 1、`interpolator` 1，其中 1,537 个数字 ID 不同）。并入主包必然触发 `resources.arsc` 重排与海量重命名，直接命中 P5 保留条件。
- **动态查询、自定义属性、多语言/夜间隔离与反射边界**：
  - `launcher/tools/java/` 含 30 个文件、103 处 `getIdentifier(...)`（56 处显式查 `SETTINGS_PKG`）。`maintained_settings_res/res/` 含 43 处自定义 XMLNS（`res-auto` 32、`com.smartisanos.home` 7、`smartisanos` 3、`com.smartisan.feedbackhelper` 1），由 `SettingItemSwitch`、`SettingItemTextVertical`、`PreviewSettingItemView`、`Title` 等 8 个类消费，依赖 `SettingsResourceContext.getPackageName() == "com.smartisanos.home"`。
  - 内嵌包携带 55 个配置目录（`values-zh-rCN`/`zh-rTW`/`zh-rHK` 各 861 条、`values-en` 46 条、`values-night-v8` 7 条）；设置内独立语言切换仅通过 `applySettingsLocaleConfiguration` 作用于 `sSettingsResources`，与桌面主进程 `Resources` 天然隔离。
  - 反射 `AssetManager.addAssetPath(String)` 在 `minSdk 23 / targetSdk 28` 下已于 API 23–37（含 X200s API 37）稳定运行；仅当未来另行专项抬高 `targetSdkVersion` 时需替换该反射调用。
- **非设置路径依赖**：未打开设置时，桌面冷启与日常路径仍依赖该内嵌包，包括改进版/内置图标加载（`iconOverrideDrawable`、`loadIconForDesktopItem`、`launcherIconBundle`、`loadLibraryIconForPreview`）、天气离线城市表（`bundledWeatherCities` 查 `array/city_cn`、`city_base`）、冷重载进度框（`OriginalLoadingContentFactory.java:94`）、桌面恢复结果底部 Toast（`showRestoreStatusToast`/`showRestoreResultToast`）及搜索页 T9 键盘底图。
- **包体与复制成本**：主 APK 内 `assets/settings_maintained/maintained-settings-res.apk` 原始 `8,338,699 B`，DEFLATE 压缩后占 **`6,299,143 B`（6.01 MiB）**；而 `launcher/apktool.yml` 配置 `doNotCompress: [arsc, dex, jpg, ogg, png, so]`（Android 11+ 也强制主 APK 的 `resources.arsc` 不压缩）。若强行合并，主 APK 的 PNG/JPG 与 `~1.88 MB` `resources.arsc` 均变为不压缩存储，包体反增且 HOME 每次冷启 `mmap` 体积由 `477 KB` 涨至 `~2.3 MB`。`copySettingsResources()` 仅在首次安装或 `lastUpdateTime` 变更时复制一次，后续启动命中缓存即返回。
- **C1 正式结论**：**保留 `assets/settings_maintained/maintained-settings-res.apk`，不向主包 `resources.arsc` 合并，不改动构建链。** 备忘一项可选微优化（非本批改动）：`copySettingsResources` 可改用临时文件 + `renameTo` 原子落盘并将 8 KiB 缓冲扩至 64 KiB。
- **C2 只读废弃盘点（尚未删除，待 X200s 真机验收通过后决策）**：
  - 零外部调用遗留宿主类：`NativeLauncherSettingsHost.java`（`39,693 B`）、`SmartisanNativeSettingsHost.java`（`12,538 B`），以及仅由前者引用的 `launcher/assets/settings_native/`（15 张未压缩 PNG，合计 **`2,521,796 B` ≈ 2.40 MiB**）。
  - `MaintainedLauncherSettingsHost.java` 中零调用私有/包内遗留方法：`styleNotificationAccessLink`、`cardBg`、`sectionTitle`、`sectionTitleLp`、`showLegacyIconSizeDialog`、`AppIconAdapter.selectImprovedOrPick`、`AppIconAdapter.isImprovedSelected`、`AppIconAdapter.packedIcon`（实例版，静态版仍有调用须保留）、`AppIconAdapter.setIcon`、`AppIconAdapter.requestImprovedDiskPreparation`。

## 2026-12-21 X200s 真机验收（A1 / A2 / A3 / B3）、C2 清理与坚果 Pro 3 1:1 视觉收口

- **A1 / A2 / A3 / B3 真机全量验收（vivo X200s `10AG6F1XUR00DD0` / `V2458A`，Android 17 API 37）**：
  - 验证包：`build/settings-b1/run1/launcher-signed.apk`（SHA-256 `BF1BBC61979FFFFBE9ABDD226D005F5FFB826ECF226BFA1B80D5370A704723F4`），全程 0 崩溃，默认桌面与用户原配置全程无损。
  - **A1 隔离矩阵**（`build/settings-b1/run1/x200s-a1/test.about.pbf1bbc61979f/`）：12 组关于页、简繁英三语言、1.5 倍字号重建、浅/深/还原 `255/32/255`、72 dp 文字参考线、离线备份预览及全部二级页往返通过。
  - **A2 正式宿主回归**（`build/settings-b1/run1/x200s-a2/`）：桌面与设置主链、所有常规二级页（含上下滑手势真实切换回写与复原、动态天气城市弹窗）、B1 应用图标列表（3 次快滑回收、筛选浮层、搜索、微信选图弹窗、加载中途退进）、正式搜索页（双开微信检索与清空）全部通过。
  - **A3 性能对照**（`build/settings-b1/run1/x200s-a3/a3_summary.json`，`A-B-B-A-A-B` 平衡对照，基线 A=`FBC899FC` vs 候选 B=`BF1BBC61`，16.7–18.4°C）：
    - `COLD`（n=30）：A P50/P95 `386.50 / 420.10 ms` vs B **`347.00 / 390.65 ms`**（-10.2% / -7.0%）；
    - `WARM`（n=60）：A P50/P95 `60.00 / 82.15 ms` vs B **`58.00 / 69.05 ms`**（P95 -15.9%）；
    - 进关于帧耗时（n=555）：A >8.33ms `155` 帧 vs B **`136` 帧**（-12.3%）；返回桌面帧耗时（n=539）：A >8.33ms `91` 帧（max `29.70 ms`）vs B **`79` 帧（max `23.77 ms`）**；
    - 进程 PSS 中位数（进设置前 / 设置内 / 退回后 / 翻页后）：A `618.3 / 758.7 / 638.8 / 629.1 MiB` vs B **`615.3 / 738.4 / 628.7 / 623.1 MiB`**（设置内 -20.3 MiB，退出后 -10.1 MiB）。
  - **B3 高风险专项**（`build/settings-b1/run1/x200s-b3/`）：主题/透明/光影冷重载/文件夹、IconHub 389/389 与 2,276 图标包浏览、角标/搜索、隐私数字键盘与离线备份三套件（637+8 / 33 / 184）、检查更新实连（`1.6.41 (54)`）均通过。
- **C2 废弃清理与三步升级/回退/再升级演练**：
  - 删除零调用的 `NativeLauncherSettingsHost.java`、`SmartisanNativeSettingsHost.java`、`launcher/assets/settings_native/`（15 张 PNG，2.40 MiB）及 `MaintainedLauncherSettingsHost.java` 内 10 个零调用遗留私有方法。
  - 验证包 `build/settings-c2/run1/launcher-signed.apk`（`55,764,462 B`，净减 `2.44 MiB`，SHA-256 `251D9DEA212752CCFBAF65C0BC6D5B2020FA90AF316F087570209B7B9050B408`）在 X200s 完成「C2 写入 `vertical_gesture_direction_reversed=ON` → 回退旧包 `FBC899FC` 读回 ON 并复原 OFF → 再升级 C2 读回 OFF」三步演练（`build/settings-c2/run1/x200s-c2/`），角标监听连接正常且实时角标刷新正常，0 崩溃。
- **坚果 Pro 3（`DT1902A`）原版 1:1 视觉与素材收口**：
  - 依据反编译的 `build/pro3-reference/stock.apk` 原版布局与素材，对齐 5 项视觉细节：
    1. 卡片/字体/图标/间距/顶栏及卡片投影：顶栏收口至 `48dp` + `18sp` 粗体绝对居中（修复此前偏左 28 px）+ 原版 `zz_pro3_title_bar_shadow.png`（`14dp`）；主行字号 `17sp`、副标 `12.5sp`、分组头与右侧状态 `13.5sp`；单行高 `60dp`、双行高 `68dp`、分组间距 `14dp`；替换原版 `zz_pro3_list_arrow`（`66×80 px`）并去掉 `StockCard` 纵向内缩与父容器裁剪，完整呈现原版柔和卡片阴影（深色模式下隐藏浅色外阴影）；
    2. 底部恢复坚果原版 6 枚国旗语言条（`setting_language_bar`，`60dp` 高）；
    3. 单板块视图替换为原版 3 段式卡片（顶部真实水滴屏手机框 `zz_pro3_preview_phone.png` 714×1604 搭配 `assets/theme_preview/<id>/{12,20}/delta_L.jpg` 626×1356 精确嵌屏，中段 12/20 宫格原图选项，下段材质/透明主题原图选项并复用既有透明主题切换链路，隐藏旧独立透明开关行，删除自绘 `gridPreviewBitmap()`）；
    4. 「一步」复用原版 Pro 3 脚印图标 `zz_pro3_main_onestep.png`（已核对与原厂包逐字节一致）；
    5. 「搜索与桌面手势」切换原版 Pro 3 放大镜 `zz_pro3_main_search.png`，「多板块视图快速启动应用」改为更直观的 2×2 多板块+闪电样式，同时其余自定义首页矢量统一为 Pro 3 `#C6C6C8` 柔和填充与 API 23 安全非零环绕路径。
  - **最终候选包**：`build/settings-pro3-polish/run2/launcher-signed.apk`（`57,030,126 B`，SHA-256 `CE8E52BB7D61600BEB759DB72BCECABCD1602C1DF3E10A52EDFBA0DD85BBD863`；根 `build/launcher-signed.apk` 保持 `FBC899FC...EFFDE` 逐字节不变）。
  - **最终验证**：`apksigner` v1/v2/v3（证书 `414a7363...66fa`）、`zipalign -c -P 16 4`、`aapt2 dump badging`（`1.6.41 / 54`、`targetSdk 28`）、`check_settings_abi.py`（62 签名 / 91 调用点）、7 组离线套件（`settings_session` 33、`main-cache` 70、`theme-state` 29、`app_icon_candidates` 216+19、`row_renderer` 31、`icon_preview` 167、`oem_compat status` 10）、X200s 隔离三语言矩阵（`build/settings-pro3-polish/run2/x200s-matrix/test.about.pce8e52bb7d61/`，12 组关于页、72 dp 文字参考线、6 国旗语言条、三语言与 1.5x 字号）及 X200s 真机安装实测（`build/settings-pro3-polish/run2/x200s-live/`：顶栏 `48.2dp`、`tv_title` 水平 0.0 px 偏差、单行 `60.0dp`、双行 `68.0dp`、组间距 `14.0dp`、透明↔材质实切与回滚、桌面 `smt_launcher` 与 `SmartisanBadgeListenerService` 正常、0 崩溃）全部通过。

## 2026-12-21 B4.0 现场核对与 B4 应用图标及下级选择页验收

- **B4.0 改前快照与多包登记**：
  - 根基线 `build/launcher-signed.apk`：`58,256,366 B`，SHA-256 `FBC899FC23F3345488BF9C784863B8B7172ACD2B03425F8E82548B7983AEFFDE`（构建前后按字节恢复未变）。
  - 改前在机包 `build/settings-icon-fit/run1/launcher-signed.apk`：`57,030,126 B`，SHA-256 `C0CBBD446EE1C39EA3C8DCB8C6FEC266559C53298869976645ADD0D1B12F3DD8`。
  - 改前 X200s 截图证据：`build/settings-b4/before/`（`01_icon_list.png` 至 `09_album_picker.png`）。
- **B4 候选与变更**：
  - 候选包 `build/settings-b4/run1/launcher-signed.apk`：`57,066,990 B`，SHA-256 `931B11E0AA4F66E5C6C984BD72B9F2EC5E9E87B2607C9BD38E3829C96BCEFD91`（同证书 `414a7363...66fa`，`1.6.41 / 54`）。
  - 新增 DT1902A 原版素材 10 张 PNG + 2 个 XML selector（`zz_pro3_check_selected*`、`zz_pro3_common_icon_frame_*`、`zz_pro3_icon_frame_*.9`、`zz_pro3_title_btn_ok_*.9`、`zz_pro3_selector_check_icon.xml`、`zz_pro3_selector_title_btn_ok.xml`）。
  - 展示拆分：新增 `SettingsSubpageBuilder.java`、`IconChoicePage.java`，扩展 `IconSettingsPage.java`、`AppIconRowRenderer.java`、`IconChoiceCell.java`、`SettingsAppearance.java`、`Title.java` 与 `app_icon_settings_item_layout.xml`，`MaintainedLauncherSettingsHost.java` 净减 `1,049` 行（`20,534 → 19,485`）；`tools/tests/app_icon_candidates/run_tests.py` 同步静态接线检查位置并校验原版选图框引用。
- **离线与 X200s 真机验收**：
  - 离线全通：`apksigner` v1/v2/v3、`zipalign -c -P 16 4`、`check_settings_abi.py`（62/91）、`settings_session`（33）、`app_icon_candidates`（216+19）、`run_row_renderer_tests`（31）、`icon_preview`（167/0 fail）、`main-cache`（70）、`theme-state`（29）。
  - X200s（`10AG6F1XUR00DD0`，API 37）真机实测（`build/settings-b4/run1/x200s/`）：`01_icon_list`、`02_filter_page`、`03_icon_style`、`04_default_frame`、`05_icon_size`、`06_text_size`、`07_choice_page`、`08_rename_page`、`09_installed_packs`、`10_after_album_cancel`、`11_after_scroll_3x`、`12_choice_dark`、`13_icon_list_dark`、`14_wechat_dual_search`、`15_wechat_choice` 全部通过；列表与替换页 1:1 呈现 Pro 3 选图框与红勾角标、普通单选行使用原版蓝勾、确认型选项带顶栏右侧原版高亮按钮且取消零写入；全链路 0 崩溃，`SmartisanBadgeListenerService` 在线，桌面焦点恢复至 `smt_launcher`。
  - 发现并留待 B5 统修：深色模式下 `zz_pro3_item_arrow` 在 `#202024` 卡片上偏暗，需在 `SettingsAppearance` 增加深色箭头提亮并在浅色时复位。

## 2026-12-21 B5 统一导航、公共控件与剩余二三级菜单验收

- **候选包**：`build/settings-b5/run1/launcher-signed.apk`（`57,066,990 B`，SHA-256 `B90861BA4AC73836F0FC123999D1A90E27428E52FA40B8DC5D26CA1086019CA9`；同证书 `414a7363...66fa`，`1.6.41 / 54`；根 `build/launcher-signed.apk` 保持 `FBC899FC...EFFDE` 逐字节未变）。
- **核心改动**：
  - 迁出剩余 6 处普通选择/输入/城市搜索弹窗为 `SettingsSession` 独立 Pro 3 页面：`StatusBarSettingsHost`（`STATUS_BAR_EXTRA_CHOICE`、`DOCK_EXTRA_CHOICE`）、`QuickDesktopSettingsHost`（`QUICK_DESKTOP_SIGNATURE`、`QUICK_DESKTOP_MUSIC_APP`、`QUICK_DESKTOP_PAYMENT`）、`WeatherSettingsPage`（`WEATHER_CITY_SEARCH`，合并搜索输入与准确地区结果为单页，零 Dialog 残留）。
  - `LanguageSettingsPage` 迁入 `SettingsSubpageBuilder` 改用原版 Pro 3 蓝勾（`zz_pro3_selector_check_icon`），`setting_developer_support.xml` 勾选图标同步切换原版蓝勾；统一 12 份二级布局（补齐 `title_bar_shadow`、`clipChildren=false`/`clipToPadding=false`、`60dp` 最小行高与 `zz_pro3_item_arrow`）；`DefaultHomeSettingsPage` 返回刷新改用 `SettingsAppearance.setCard` 保留 `StockCard`。
  - `SettingsAppearance` 增加 `DARK_ARROW` 滤镜修复 `zz_pro3_list_arrow`（原图纯黑 30% alpha）在深色卡片上偏暗的问题并在浅色恢复；`HostProbe` 扩展校验语言页原版蓝勾、`STATUS_BAR_EXTRA_CHOICE`、`DOCK_EXTRA_CHOICE` 与 `DEFAULT_HOME`。
- **离线与 X200s 真机验收**：
  - 离线全通：`apksigner` v1/v2/v3、`zipalign -c -P 16 4`、`check_settings_abi.py`（62/91）、`settings_session`（33）、`app_icon_candidates`（216+19）、`row_renderer`（31）、`icon_preview`（167/0）、`oem_compat status`（10）、`main-cache`（70）、`theme-state`（29）。
  - X200s 隔离三语言矩阵（`build/settings-b5/run1/x200s-matrix/test.about.pb90861ba4ac7/`）：简繁英三语言、12 组关于布局、1.5x 字号重建、浅深浅 `255/32/255`、语言蓝勾、状态栏/Dock 独立选择页、默认桌面、后台运行、备份、翻页、强迫症全通，临时包已自动卸载。
  - X200s 真机实测（`build/settings-b5/run1/x200s-live/`，20 张浅/深色截图）：状态栏设置及其两个独立选择页、快捷桌面设置及其个性签名/音乐与快捷支付/选择音乐应用/选择快捷支付应用、动态天气及其手动选择城市独立页（实搜 `"Shanghai"` 返回「上海市 · 中国」）、后台运行、默认桌面、支持开发者、语言页、深色首页/状态栏/高度选择页均呈现清晰 Pro 3 卡片/蓝勾/提亮箭头，0 崩溃，`SmartisanBadgeListenerService` 在线。

## 2026-12-21 B6 隐私、备份恢复与更新流程验收

- **候选包**：`build/settings-b6/run2/launcher-signed.apk`（`57,071,086 B`，SHA-256 `1AB8FEE572FB2D14A083409DDAC630A9BC8BE3363CBA04441E17BC8DF952FF23`；同证书 `414a7363...66fa`，`1.6.41 / 54`；根 `build/launcher-signed.apk` 保持 `FBC899FC...EFFDE` 逐字节未变）。
- **核心改动**：
  - **6.1 隐私**：`PrivacySettingsPage.java` 升级为 `SettingsSubpageBuilder` Pro 3 样式并接管全部密码设置/验证/全屏解锁键盘与退出拦截展示，保留宿主 ABI 与哈希校验逻辑。
  - **6.2 备份**：`BackupPreviewPage.java` 接管预览页面、进度框与失败重试对话框，备份命名改为 `BACKUP_NAME_EDIT` 独立 Pro 3 输入页；保留 6 参 `bind` 与全部备份控制器；`tools/tests/backup_export/run_tests.py` 同步提取位置并保留 8 项失败 UI 断言。
  - **6.3 更新**：新增 `UpdateSettingsPage.java` 提供独立 `UPDATE_CHECK` 页面（当前版本、实时检查、更新日志、页内下载进度条与后台下载）及共享 `showApkDownloadProgress`；保留 `LauncherNetworkPolicy`、后台红点轮询与 SHA-256 安装包校验；`HostProbe.java` 新增 `UPDATE_CHECK` 路由验收。
  - **6.4 共用路径**：常规单选/确认单选/单行输入弹窗调用归零，`MaintainedLauncherSettingsHost.java` 再减 `875` 行（`19,485 → 18,610`）。
- **离线与 X200s 真机验收**：
  - 全部 14 组离线测试通过：`apksigner` v1/v2/v3、`zipalign -c -P 16 4`、`check_settings_abi.py`（62/91）、`settings_session`（33）、`app_icon_candidates`（216+19）、`row_renderer`（31）、`icon_preview`（167/0）、`oem_compat status`（10）、`developer_support`（15）、`test_launcher_network_policy`、`test_settings_read_and_restore_listener`（13,131）、`backup_export`（637+8）、`backup_preferences`（33）、`backup_images`（184）、`restore_pages`（52）、`main-cache`（70）、`theme-state`（29）。
  - X200s 隔离三语言矩阵（`build/settings-b6/run2/x200s-matrix/test.about.p1ab8fee572fb/`）：简繁英三语言、12 组关于页、1.5x 字号、语言蓝勾、状态栏/Dock 选择页、默认桌面、`UPDATE_CHECK`、备份/翻页/强迫症全通。
  - X200s 真机实测（`build/settings-b6/run2/x200s-live/`，9 张浅/深色截图）：验证隐私密码键盘（浅/深）、独立检查更新页（实连 `1.6.41 (54)` + 重新检查 + 深色）、桌面备份与恢复（浅/深）+ 备份桌面预览 + 独立备份名称编辑页取消退返全通，0 崩溃，`SmartisanBadgeListenerService` 在线，未修改用户密码与真实桌面数据。

## 2026-12-21 B7 全路径审计、单板块内存修复、均衡 A3 复测与最终签收

- **零调用清理与单板块预览内存根因修复**：
  - 经 Java/Smali/反射/测试全量复核后，清理 `MaintainedLauncherSettingsHost.java` 内 7 处零调用旧展示与对话框辅助（`privacyCard`、`cardLayoutParams`、`privacyRow`、`SingleInputListener`、`showSmartisanSingleChoiceDialog`、`showSingleInputDialog`、`showSmartisanConfirmedSingleChoiceDialog`、`chooseIconPack`，`-344` 行）并精简 `UpdateSettingsPage` 最新态提示为单行清晰文案；
  - B7 首轮候选 `build/settings-b7/final/launcher-signed.apk`（`3A7B07A4…7D47`）在 X200s 均衡 A3 对照中暴露两项阻塞：① Android 17 `dumpsys gfxinfo framestats` 先输出空窗口 `smt_launcher` 再输出 `ThemeChooserActivity`，导致解析进退帧数为 0；② 连续 21 次 `WARM` 打开后，B 组设置内/退后 PSS 偏高（`+53–74 MiB`）。分桶排查定位根因：`launcher_single_block_options.xml` 直接用 `android:src` 加载 `480 dpi` 的 `zz_pro3_preview_phone.png`（`714×1604`，在 525 dpi X200s 上被系统放大至 `781×1754` / `5.23 MiB` CPU+GPU），且 `loadSingleBlockPhonePreview` 以全分辨率解码 `delta_L.jpg`（`626×1356` / `3.24 MiB`）并在每次 `onSettingsHostDestroyed` 时调用 `sThemeLargePreviewCache.evictAll()` 清空，迫使 21 次热启反复上传新纹理引起 Skia `GL mtrack` 累积约 `+41.5 MiB`、`Bitmap` 常驻高出 `+7.3 MiB`。
  - 修复方案：移出 XML `android:src`，在 `bindGrid` 中按控件显示尺寸（`94×211dp` / `82.5×178.5dp`）降采样解码 `zz_pro3_preview_phone`（`357×802` / `1.09 MiB`）与 `delta_L.jpg`（`313×678` / `0.81 MiB`），存入独立 `sSingleBlockPreviewCache`（上限 4 MiB，跨页面复用同一 `Bitmap`/纹理句柄，仅在 `onTrimMemory(TRIM_MEMORY_RUNNING_LOW)`/`onLowMemory`/非夜间配置变更时释放），并为 `AboutReadOnlyCards` 补弱引用复用 `about_logo_dark`。
- **最终固定签收候选**：
  - 候选包：`build/settings-b7/final2/launcher-signed.apk`（`57,066,990 B`，SHA-256 **`6C5C6DC641559AC9D54CE8BF41B635E5D85A30CA6E28E9825080FA5C2860401A`**，版本 `1.6.41 / 54`，`minSdk 23 / targetSdk 28`，证书 `414a736325830c0357e6fc3977195ae0b0e42e48288624fbc2fc415df30566fa`）；
  - 根基线 `build/launcher-signed.apk` 及 3 个伴随产物已逐字节核对保留（SHA-256 `FBC899FC23F3345488BF9C784863B8B7172ACD2B03425F8E82548B7983AEFFDE`）。
- **离线全检与 X200s 隔离三语言矩阵（同一 `6C5C6DC6` 哈希）**：
  - `apksigner verify` v1/v2/v3 通过、`zipalign -c -P 16 4` 通过、`aapt2 dump badging` 核验通过、`check_settings_abi.py` 通过（`62 signatures, 91 call sites`）；
  - 全部 14 组离线套件全通：`settings_session`（33+接线）、`app_icon_candidates`（216+19）、`row_renderer`（31）、`icon_preview`（167）、`oem_compat status`（10）、`developer_support`（15）、`test_launcher_network_policy`、`test_settings_read_and_restore_listener`（13,131）、`backup_export`（637+8）、`backup_preferences`（33）、`backup_images`（184）、`restore_pages`（52）、`main-cache`（70）、`theme-state`（29）；
  - X200s 隔离三语言矩阵（`build/settings-b7/final2/x200s-matrix/test.about.p6c5c6dc64155/`）：12 组关于布局、简繁英、1.5x 字号、浅深浅 `255/32/255`、72 dp 文字参考线、6 国旗条、`id_launcher_mode_frame` 同步绘制、语言蓝勾、状态栏/Dock 独立单选页、默认桌面、`UPDATE_CHECK`、备份/翻页/强迫症全通，临时包已自动卸载。
- **X200s 全新均衡 `A-B-B-A-A-B` A3 性能与内存对照（`build/settings-b7/final2/x200s-a3/a3_summary.json`，A=`FBC899FC` vs B=`6C5C6DC6`，18.9–19.9 °C）**：

| 指标 | 基线 A（`FBC899FC`） | B7 最终候选 B（`6C5C6DC6`） | 变化与结论 |
|---|---|---|---|
| 隔离冷开（n=30）P50 / P95 / Max | `644.0 / 673.1 / 698 ms` | **`639.0 / 690.3 / 717 ms`** | P50 `-0.8%`、P95 `+2.6%`（<5% 门槛，通过） |
| 正式温开（n=60）P50 / P95 / Max | `106.0 / 133.1 / 142 ms` | **`101.0 / 124.1 / 141 ms`** | P50 `-4.7%`、P95 **`-6.8%`**（通过） |
| 正式安装后首开（3 轮 WARM） | `138 / 155 / 146 ms` | `181 / 166 / 169 ms` | 一次性首启资源解包/缓存建立，后续温开反快 |
| 进入关于绘帧（716 / 691 帧）P50 / P95 / Max | `6.15 / 14.41 / 50.02 ms` | **`6.55 / 14.27 / 42.61 ms`** | P95 `-1.0%`、Max `-14.8%`；`DisplayPresentTime` P50/P95 `22.89/31.30 → 22.89/31.14 ms`（通过） |
| 返回首页绘帧（690 / 690 帧）P50 / P95 / Max | `5.97 / 11.01 / 29.70 ms` | **`5.95 / 11.34 / 26.17 ms`** | P50 `-0.3%`、P95 `+3.0%`、Max `-11.9%`；`DisplayPresentTime` P50/P95 `22.91/31.28 → 22.88/31.22 ms`（通过） |
| 设置内 / 退后 `GL mtrack` 中位 | `399.8 / 385.3 MiB` | **`376.2 / 375.4 MiB`** | **`-23.6 MiB` / `-9.9 MiB`**（纹理复用心显著降低） |
| 设置内 / 退后 `Bitmap` 中位 | `73.3 / 31.4 MiB` | **`43.6 / 34.9 MiB`** | 设置内 **`-29.7 MiB`**，退后 `+3.5 MiB` |
| **退出翻页后稳态常驻 PSS（`pss_paged`，3 轮）** | `648.5 / 650.5 / 643.7 MiB`（中位 `648.46`） | **`639.5 / 636.7 / 636.5 MiB`（中位 `636.70`）** | **`-11.76 MiB`（`-1.8%`），三轮全低于基线（通过）** |

  - 说明：原始未触发 GC 的设置内瞬时 `pss_in` 中位为 B `769.4` vs A `697.9 MiB`（`pss_after` `648.6` vs `619.0 MiB`），核对分桶数据确认原因在于 A 在 `r3/r4` 因 `Bitmap` 达 `73–103 MiB` 提前触发了 ART GC（`java` 从 `98.9 → 46.5 MiB`），而在同为未 GC 状态时 A `r0` 为 `865.8 MiB`（较 B 高出 `96 MiB`），且退出静置后三轮稳态常驻 `pss_paged`（`java=42.5 / native=109.6 / gl=404.2`）B 全部低于 A。
- **X200s 实机 B3 五组业务回归、快翻与三步回退演练（`build/settings-b7/final2/x200s-b3/`，同一 `6C5C6DC6` 哈希）**：
  - Group 1：真实文件夹 `(630,410)` 开合、Dock 入口进设置、主题列表、透明主题开启（隐藏主题与翻页、显示并打开桌面壁纸）→ 恢复材质灰岩、图标感应光影关→冷重载→开→冷重载后立即 12 次单页快翻（6 正向 + 6 反向）全通；
  - Group 2：应用图标列表、图标样式、`com.tencent.mm` 微信候选页（6 枚 IconHub + 2 套图标包）、已安装图标包（2,276 枚）、应用分身页全通；
  - Group 3：`launcher_show_search` 直达搜索页 + `wx` 检索双微信 + `SmartisanBadgeListenerService` 在线核验通过；
  - Group 4：隐私密码数字键盘取消（未改密码）、独立检查更新页实连 `1.6.41 (54)`、桌面备份入口→备份预览→独立 `BACKUP_NAME_EDIT` 取消退返（未破坏用户桌面）全通；
  - Group 5：底部六国旗语言条 `简中 → 中文（繁體） → English → 跟随系统` 完整往返通过；
  - 三步覆盖回退演练（`rollback_drill.json`）：`final2` 切换 `vertical_gesture_direction_reversed` 为 `True` → 同签名覆盖根基线 `FBC899FC` 读回 `True` 并复原 `False` → 重升 `final2`（`6C5C6DC6`）读回 `False`，全程 `crash_lines=0`、`badge_active=true`、`default_home_ok=true`，默认桌面 `smt_launcher` 与用户原设置无损。
- **明确未验范围（禁止计为已通过）**：
  - 36 宫格多板块视图双指捏合切换与 12 次多页快翻（非 root ADB 单指输入无法注入双指捏合）；
  - vivo X21A 60 Hz（`b2a4da1c` 全程处于锁屏态 `mInputRestricted=true`，按规则未强行解锁）；
  - 跨 ROM 与跨版本矩阵：小米/魅族分身系统确认框、ColorOS 返回页、One UI、AOSP、API 23/26/31/35/36；
  - 其他应用停留 10 分钟返回、真实系统低内存回收重建、以及真实更高 `versionCode` 线上 OTA 下载安装。

## 2026-12-22 桌面设置四项交互与原版单手操作优化补丁

- **候选包**：`build/settings-polish-r2/final/launcher-signed.apk`（`57,103,854 B`，SHA-256 **`8197F52971BBEAB408D1AFBF7E1E85D156A7651C6CE35586303BEA2947D41AEA`**，版本 `1.6.41 / 54`，`minSdk 23 / targetSdk 28`，证书 `414a736325830c0357e6fc3977195ae0b0e42e48288624fbc2fc415df30566fa`）；根 `build/launcher-signed.apk` 及 3 个伴随产物已按字节恢复核对（SHA-256 `FBC899FC23F3345488BF9C784863B8B7172ACD2B03425F8E82548B7983AEFFDE`）。
- **核心改动**：
  1. 移植 DT1902A 原版「单手操作优化」为独立页 `OneHandSettingsPage`（`ONE_HAND_MODE`，左右手选项 + 12/20 宫格 Dock 滑动示意图 + 原版红勾徽标 + 深色滤镜，去掉拨号面板），移除「搜索与桌面手势」里的「反转 Dock 栏手势方向」开关，保持 `KEY_DOCK_SLIDE_REVERSE_ENABLED` 与 `applyDockSlideDirectionPreference` 升级与 Smali ABI 兼容；
  2. 移除 5 个单选页（默认应用图标框、桌面图标调整、桌面文字调整、状态栏高度调整、DOCK 栏高度调整）顶栏右侧「确定」按钮并改为即选即生效，删除零调用的 `showConfirmedSingleChoicePage`；
  3. 统一应用图标与已安装图标包页搜索框为不裁切阴影的 Pro 3 卡片样式；将 `AppIconAdapter`、`IconManager`、`IconPreviewRepository`、`previewIconDrawable` 与 `effectiveIconDrawable` 的官方/默认图标路径全部切换为 `loadApkIcon` / `loadRawApkIcon` 直读目标 APK 原始资源；
  4. `IconChoiceCell` 在 `fullOverlay` 模式下将有标签时的图标缩至 `38dp` 并与标签居中置于线框安全区内，消除底部文字压线越界。
- **离线验证全通**：
  - `apksigner verify` v1/v2/v3、`zipalign -c -P 16 4`、`aapt2 dump badging`（`1.6.41 / 54`）、`check_settings_abi.py`（`62 signatures, 91 call sites`，并修正 `SETTINGS_REWRITE_INVENTORY.md` B7 表格首列格式）；
  - 17 组离线套件全通：`settings_session`（33）、`app_icon_candidates`（216+19）、`row_renderer`（31）、`icon_preview`（167/0）、`oem_compat`（`RAW_APK_ICON` 114 + `WINDOW_SURFACE_REFRESH` 47 + `WEATHER_STATUS_LIFECYCLE` 10）、`developer_support`（15）、`launcher_network_policy`、`settings_read_restore`（13,131）、`backup_export`（637+8）、`backup_preferences`（33）、`backup_images`（184）、`restore_pages`（52）、`main_cache`（70）、`theme_state`（29）、`status_bar_height`（906）、`search_icons`、`search_index_state`（6）；
  - `build_about_matrix.py` 成功构建隔离探针包 `test.about.p8197f52971bb`（校验扩展后的 `HostProbe.java` 编译通过）；核对内嵌 `maintained-settings-res.apk` 含 6 张 Pro 3 单手素材、4 语言文案、`res/layout-v9/setting_main.xml` 含 `id/setting_one_hand_mode`（`0x7f0f0229`）、`setting_search_vertical_gestures.xml` 已移除 `item_id_dock_slide_reverse`、`app_icon_settings_layout.xml` 已设 `clipChildren/clipToPadding=false`，`classes2.dex` 含 `OneHandSettingsPage` / `setSettingsSearchIcon` / `updateOverlayContentMetrics` / `loadRawApkIcon` 且零 `showConfirmedSingleChoicePage`。
- **设备未验范围**：本轮 `adb devices -l` 未连接 vivo X200s（仅见参考机 DT1902A `61edbd2a` 与锁屏 X21A `b2a4da1c`），待 X200s 接入后使用 `build/settings-polish-r2/final/launcher-signed.apk` 补跑 `run_about_matrix.py --pages` 及实机浅/深色逐屏核验（重点核验 vivo iTheme 下左侧出厂默认图标、`单手操作优化` 12/20 宫格图稿与方向切换、无确定按钮单选页、搜索框阴影及 `替换图标` 文字框内居中）。

## 2026-12-22 统一底部浮窗提醒（SmartisanToast）、搜索框柔影、主题确认、滚动裁剪与单手齿轮收口

- **候选包**：`build/settings-toast-polish/final/launcher-signed.apk`（`57,107,950 B`，SHA-256 **`95D8B27EA7A0EBBEAB67C30935554B111E7C612402F6B29544CBD23A8B40DF8A`**，版本 `1.6.41 / 54`，`minSdk 23 / targetSdk 28`，证书 `414a736325830c0357e6fc3977195ae0b0e42e48288624fbc2fc415df30566fa`）；根 `build/launcher-signed.apk` 及 3 个伴随产物已按字节恢复核对（SHA-256 `FBC899FC23F3345488BF9C784863B8B7172ACD2B03425F8E82548B7983AEFFDE`）。
- **核心改动**：
  - 新增 `SmartisanToast.java`，1:1 复刻 `Smartisan-OneStep` 底部纯白/深灰柔影圆角胶囊与弹性动效，并全量接入桌面 `Bb.smali` 与 13 个 Java 文件；
  - 修复 `SettingsAppearance.setCard`/`applyCard`/`applySettingsCard` 资源查找与 `MaintainedLauncherSettingsHost.setBackground` 透传，使搜索框与 `Activity` 构造卡片统一使用 Pro 3 `StockCard` 柔影；
  - 为单板块视图「材质主题」「透明主题」互切新增 `confirmTransparentThemeMode` 二次确认弹窗及四语言文案；
  - 全量清除 `app_icon_settings_layout.xml` 根布局、`IconSettingsPage`、`IconLibrarySearchPage`、`SettingsSubpageBuilder`、`IconChoicePage` 与 13 份二级 XML 的 `ScrollView` 上的 `clipChildren="false"`，并给 `ensureShadowUnclipped` 增加 `ScrollView`/`fitsSystemWindows` 防护；
  - **单手操作优化收口**：`applyDockSlideDirectionPreference` 同步写入原版 `Constants.sHandHabit`（`LEFT`/`RIGHT`）并在变化时触发 `J.Xf = true`（浮层模式直接调度 `com.smartisanos.launcher.t(J, 100).q(0f)` → `V.ap()`），使多板块设置齿轮按钮 `V.HJ` 及 Dock/波浪动效随左右手实时切换且冷启恢复；`OneHandSettingsPage.createDiagramCard` 改为外层 `StockCard` 不可点击 + 内层透明 `hitLayer` 响应点击，消除按压蓝闪。
- **离线验证全通**：
  - `apksigner verify` v1/v2/v3、`zipalign -c -P 16 4`、`aapt2 dump badging`（`1.6.41 / 54`、`targetSdk 28`）、`check_settings_abi.py`（`62 signatures, 91 call sites`）；
  - 二进制 XML 与 DEX 审计：14/14 份已编译二进制 XML 确认无 `ScrollView` 或根 `RelativeLayout` 携带 `clipChildren=false`；`classes.dex` 无 `Toast.makeText` 且 `Bb` 调用 `SmartisanToast.show`；`classes2.dex` 含 `SmartisanToast`、资源感知 `SettingsAppearance.setCard`、`getFitsSystemWindows` 裁剪守卫、`confirmTransparentThemeMode`、`applyOneHandHabitPreference`、`HandHabit`/`t` 调度与 `setAddStatesFromChildren`；`maintained-settings-res.apk` 含 4 条 `theme_switch_*` 四语言文案；
  - 离线套件全通（含更新后复跑）：`settings_session`（33）、`app_icon_candidates`（216+19）、`app_icon_row_renderer`（31）、`icon_preview`、`oem_compat`（10）、`developer_support`（15）、`settings_read_restore`（13,131）、`backup_export`（8）、`backup_preferences`、`backup_images`（184）、`restore_journal`、`status_bar_height`（906）、`search_icons`、`search_index_state`（6）、`theme_state`（29）、`theme_wallpaper_sync`（49）、`stability_download`（6）、`stability_uninstall_bridge`、`stability_uninstall_target`（95）、`icon_library_publication`（25），另加 `SmartisanToast` 15 项 JVM 断言全通。
- **设备未验范围**：本轮 `adb devices -l` 未连接 vivo X200s（仅见 DT1902A `61edbd2a` 与锁屏 X21A `b2a4da1c`），待真机安装 `build/settings-toast-polish/final/launcher-signed.apk`（`95D8B27E...B40DF8A`）实屏复核多板块齿轮随左右手切换、单手示意图点击无蓝闪、滚动裁剪、搜索框柔影、材质/透明主题弹窗与底部胶囊动效。
