# 开发与修复记录

当前本地版本为 **1.6.41 / versionCode 54**。最近一次线上发布记录为 **1.6.0-T / 47**。

## 当前状态

- 设置重构重新打开验收，先查清后台重启，再完成全量排版与逐页验收。暂停 IconHub，见[交接入口](SETTINGS_REWRITE_PLAN.md#下一次从这里继续)。

- 已保留：原生批量数组越界修复、按需内存分配、失败纹理单元隔离旧绑定、Shader／Material及普通纹理随EGL代际失效、公共Mesh缓冲代际保护、阴影WX接入EGL重建、普通FBO代际保护与失败清理、深度目标创建／采样有效性准入、EGL重建后的离屏生产者重绘通知、一次性模糊背景原生产者恢复、文件夹动态背景原工厂恢复及缩略图独立生产者／素材失效处理、保留前景纹理恢复与当前动画几何解耦、动态日历清理后位图合成及原阴影来源恢复、文件夹缩略图天气／日历Owner正确分流、自动改进图标的系统别名优先及共享电话／联系人包分流、默认圆框 v14 底板分类／透明图稿保留与原始资源回退、作者整行跳转、桌面自身卸载保护，以及此前已验证的兼容修复。
- 尚未解决：整体冷启动慢、Folder 打开／关闭的可感知停顿、OPPO 手势返回闪回。
- 待定位／补验：主题切换中EGL恢复的经典黑→毛玻璃已在X200s／X21A受控通过，其他主题／动画及目标GPU矩阵仍缺；系统图标跨机来源一致性的目标机验收（时钟X21A受控恢复已通过）、故障 NewBox 双机、iQOO百叶窗及Z8公共翻页串图、vivo S20 Pro手势返回空档、X200s升级后智能模式高刷差异、魅族高刷及完整跨 ROM／长稳矩阵。局部通过不代表整项关闭。
- 下一步顺序及验收条件统一见[专项计划](LAUNCHER_FIX_AND_OPTIMIZATION_PLAN.md)，不在每条记录重复安排“下一项”。

- 暂停开发：GestureNavContract移植；协议／限定图稿几何／finish回调已验证，未观察到系统动画采用目标，S1未通过、S2不启动。正式入口隐藏并默认禁用，见11-04记录及实验归档。

## 记录规则

本页只保留近期合并记录和历史入口。每个日期一节，每个问题按“修改、验证、剩余”记录；同一问题当天直接更新原条目，不追加试验流水。

完整旧日志与旧专项计划已合并到**一份[历史归档](archive/DEVELOPMENT_HISTORY.md)**，保留原始样本、哈希、失败尝试和旧锚点，停止滚动追加。新证据放对应 `build/` 目录，本页只写结论和入口。构建方法、架构合同只有实际变化时才更新，不再复制每日记录。旧记录中的“下一项”不作为当前施工安排。

## 近期记录

### 2026-12-22

#### 桌面设置四项体验与原版细节收口（单手操作优化 / 选择页去确定 / 应用图标搜索与原图标 / 替换页文字防溢出）

- **根因**：
  1. 原「反转 Dock 栏手势方向」仅以文字开关放在「搜索与桌面手势」内，缺少坚果 Pro 3 原版「单手操作优化」左右手与 12/20 宫格滑动图解入口。实查 DT1902A 真机（`launcher_switching_orientation=0`、`one_hand_mode=1`）与 `V.smali`/`fa.smali` 确认：`SLIDE_DOCK_ACTION_TYPE=0` 对应右手习惯（下方卡片从右向左滑切多板块），`1` 对应左手习惯（上方卡片从左向右滑切多板块）。
  2. 默认应用图标框、桌面图标调整、桌面文字调整、状态栏高度调整与 DOCK 栏高度调整 5 个单选页调用 `showConfirmedSingleChoicePage`，在顶栏右侧多出一枚冗余「确定」按钮。
  3. 应用图标页与已安装图标包页的搜索框宿主固定 `64dp` 且默认 `clipChildren=true`，截断 `StockCard(SINGLE)` 底部投影并沿用旧版 QuickSearch 图标；同时 `AppIconAdapter`、`IconManager.getOfficialIcon`、`IconPreviewRepository.requestOfficial`、`previewIconDrawable` 与 `effectiveIconDrawable` 直接调用 `ResolveInfo.loadIcon(pm)`，在启用系统主题（如 vivo iTheme）的设备上返回厂商主题图标而非 APK 出厂默认图标（桌面端此前已用 `loadApkIcon` 绕过）。
  4. `IconChoiceCell` 在 `fullOverlay` 模式下将 `48dp` 图标居中并把 `label` 固定在 `Gravity.BOTTOM`（`bottomMargin=10dp`），落在 `zz_pro3_common_icon_frame_bg` 底部边框线（约 `11%` 处）上造成文字越界。
- **修改**：
  - **单手操作优化与去重**：从 `build/pro3-reference/stock-decoded` 导入原版 `zz_pro3_main_onehand.png`、`zz_pro3_onehand_check.png` 及裁去 1px 九宫格引导边的 `zz_pro3_onehand_flip_{48,80}_{right,left}.png`（6 张）和简/繁（TW/HK）/英原版文案；新增 `OneHandSettingsPage.java`（含左右手选项、提示语与随 12/20 宫格自动切换的上下两张图解卡片及深色滤镜适配，不含拨号面板），在 `setting_main.xml` / `MainSettingsPage.java` 接入并从 `setting_search_vertical_gestures.xml` / `GestureSettingsPage.java` 移除「反转 Dock 栏手势方向」开关；`MaintainedLauncherSettingsHost.applyDockSlideDirectionPreference` 支持显式 `one_hand_dock_flip_direction` 并兼容旧 `dock_slide_reverse_enabled` 升级与 Smali ABI。
  - **单选页移除确定按钮**：5 处调用改为 `SettingsSubpageBuilder.showSingleChoicePage` 即选即生效，删除零调用的 `showConfirmedSingleChoicePage`（保留文本输入页「确定」、城市搜索「搜索」与预览型图标样式页「应用」）。
  - **搜索框统一与出厂默认图标**：`OriginalSearchBarCompat` 改为不裁切阴影的 `WRAP_CONTENT` Pro 3 卡片宿主（`14dp` 顶距 / `10dp` 底距 / `52dp` 卡片 / `zz_pro3_main_search` / 明暗文字还原），同步更新 `app_icon_settings_layout.xml`、`IconSettingsPage.java`、`IconLibrarySearchPage.java` 与 `IconChoicePage.java`；将设置内全部官方/默认图标加载路径统一改走 `loadApkIcon` / `loadRawApkIcon` 读取目标 APK 原生图标资源。
  - **替换图标文字防溢出**：`IconChoiceCell` 在 `fullOverlay` 模式改用框内安全区（左右 `13dp` 边距）居中纵向布局并监听标签文本，无标签时保持 `48dp` 居中图标，有标签时将图标缩至 `38dp` 置于标签上方（间距 `4dp`、`9.5sp` 单行省略）。同步扩展 `HostProbe.java` 并修正 `SETTINGS_REWRITE_INVENTORY.md` B7 表格首列以免触发 ABI 解析误报。
- **验证**：候选 `build/settings-polish-r2/final/launcher-signed.apk`（`57,103,854 B`，SHA-256 `8197F52971BBEAB408D1AFBF7E1E85D156A7651C6CE35586303BEA2947D41AEA`，根 `build/launcher-signed.apk` 保持 `FBC899FC...EFFDE` 逐字节未变）通过 v1/v2/v3 签名、16 KiB 对齐、`aapt2` 版本核验（`1.6.41 / 54`）、Smali ABI `62 signatures / 91 call sites`、17 组离线套件（`settings_session` 33、`app_icon_candidates` 216+19、`row_renderer` 31、`icon_preview` 167、`oem_compat` 114+47+10、`developer_support` 15、`launcher_network_policy`、`settings_read_restore` 13,131、`backup_export` 637+8、`backup_preferences` 33、`backup_images` 184、`restore_pages` 52、`main_cache` 70、`theme_state` 29、`status_bar_height` 906、`search_icons`、`search_index_state` 6）、`build_about_matrix` 隔离探针编译与内嵌资源/二进制 XML/`classes2.dex` 断言。详见[验收记录](SETTINGS_P0.md#2026-12-22-桌面设置四项交互与原版单手操作优化补丁)。
- **剩余**：本轮 `adb devices -l` 未见 vivo X200s（仅见参考机 DT1902A 与锁屏 X21A），上述 4 项修改在 X200s 上的真机浅/深色实屏核验、vivo iTheme 环境下 `loadApkIcon` 实显效果与隔离矩阵实跑待 X200s 接入后补验。

#### 统一底部浮窗提醒（SmartisanToast）、搜索框 Pro 3 阴影、主题切换确认弹窗、全量滚动裁剪与单手操作优化收口

- **根因**：
  1. `Smartisan-OneStep` 采用 `targetSdkVersion=35` 并在 `OneStepStageRuntime.showStageToast` 中按同款规格实现了纯白/深灰柔影圆角胶囊、应用图标与弹性弹出动效；而本桌面因原版 Smali 及 `AssetManager.addAssetPath` 兼容要求必须保持 `targetSdkVersion=28`，直接调用 `Toast.makeText(...)` 会落回旧版 Android 9 深灰方框提示，观感与动画较生硬。
  2. `OriginalSearchBarCompat` 由 `OriginalQuickSearchResources` 构造，而 `IconChoicePage` 顶部两张卡片等视图由 `Activity` 构造，其 `view.getResources()` 并非内嵌 `maintained_settings_res`；`SettingsAppearance.setCard` 仅凭 `view.getResources()` 查找 `zz_pro3_about_surface` / `zz_pro3_about_shadow` 导致 `StockCard.create` 返回 `null` 并静默回退到旧版 `CardSurface`（硬灰描边 + `2.75dp` 深灰底影），与下方 Pro 3 柔影卡片不一致。
  3. 单板块视图下方的「材质主题」「透明主题」选项点击后原直接调用 `applyTransparentThemeSetting` 触发桌面冷重载，缺少与 12/20 宫格切换一致的二次确认弹窗防误触。
  4. 此前为了给 Pro 3 卡片阴影留边，在 `app_icon_settings_layout.xml` / `IconSettingsPage.java` 的页面根 `RelativeLayout`、`IconLibrarySearchPage` 容器、以及全部 13 份二级设置 XML 与 `SettingsSubpageBuilder` / `IconChoicePage` 的 `ScrollView` 本身上错误设置了 `clipChildren="false"`，触发 Android 关闭子滚动视口 `RenderNode` 裁剪，导致「应用图标」等页面向上滚动时内容直接覆盖固定搜索栏与顶部 `Title` 栏。
  5. 单手操作优化页的左右手切换此前只更新了 `Constants.SLIDE_DOCK_ACTION_TYPE`，未同步更新桌面原版 `Constants.sHandHabit`（`HandHabit.LEFT`/`RIGHT`）与 `J.Xf` / `t.1` → `V.ap()` 重排链路（`x.1.smali` 按 `sHandHabit` 决定多板块设置齿轮按钮 `V.HJ` 的左右位置）；同时下方两张滑动示意图卡片将 `StockCard` 直接挂在可点击容器上，按压时触发 `zz_pro3_group_list_*_pressed` 整卡变蓝（`#5985EB`），与 Pro 3 原版点击仅移动红勾不闪蓝不符。
- **修改**：
  - 新增 [`SmartisanToast.java`](../../launcher/tools/java/com/smartisanos/launcher/theme/SmartisanToast.java)：复刻 `Smartisan-OneStep` 柔影胶囊视觉（浅色 `0xFAFFFFFF` / 深色 `0xF22B2E33`、`22dp` 胶囊圆角、`0.5dp` 细描边、`10dp` 柔影、`18dp` 原始 `ic_launcher` 图标、`13.5sp` `#222222`/`#F1F1F2` 文案）与丝滑动效（`220ms` `OvershootInterpolator(1.08f)` 弹性上浮 + `170ms` `DecelerateInterpolator` 收起）；前台通过无拦截 `PopupWindow` 依 `DecorView` 窗口坐标与导航栏/IME 安全区定位并随 `ActivityLifecycleCallbacks` 自动防 `WindowLeaked`；跨应用跳转/重载/权限拉起提供 `showCrossApp`（前台自定义胶囊 `Toast` 跨窗续显），无前台 Activity 时自动回退普通系统 `Toast.makeText` 避开 Android 11+ 后台自定义 Toast 拦截。
  - 全链路接入：将桌面原版 `Bb.smali`（手机模式 `L(II)V`/`q(String,I)V`，保留大屏 `ToastSmt` 分支）及设置与兼容层全部 13 个 Java 文件（`MaintainedLauncherSettingsHost` 88 处 + `onSettingsDesktopResumed`/`show` 注册跟踪、`MainSettingsPage`、`AboutPage`、`UpdateSettingsPage`、`SearchPage`、`StatusBarSettingsHost`、`IconSettingsPage`、`IconChoicePage`、`PrivacySettingsPage`、`WeatherSettingsPage`、`QuickDesktopActions`、`IconLibrarySearchPage`、`UninstallCompat`）的底部提示全部切至 `SmartisanToast`；同步为 4 份提取式单测补齐 `SmartisanToast` stub（`theme_wallpaper_sync`、`test_download`、`test_uninstall_bridge`、`PublicationFixture`）。
  - **搜索框与卡片 Pro 3 柔影修复**：`SettingsAppearance` 新增带 `Resources` 参数的 `setCard`/`applyCard`/`applySettingsCard`，在 `applyDarkThemeRecursive`/`restoreLightTheme` 与 `MaintainedLauncherSettingsHost.setBackground` 中透传内嵌设置 `Resources`，并在缺省时兜底查询 `MaintainedLauncherSettingsHost.settingsResources(Context)`；当已挂旧 `CardSurface` 时允许就地升级为 `StockCard`，使「应用图标」「已安装图标包」搜索框及 `Activity` 构造的卡片（含「替换图标」页）统一使用原版 `zz_pro3_about_surface` + `zz_pro3_about_shadow` 柔影且支持深浅色无缝切换。
  - **材质/透明主题切换确认弹窗**：`MaintainedLauncherSettingsHost` 新增 `confirmTransparentThemeMode(Activity, boolean)`（前置检查 `com.smartisanos.launcher.theme.trans` 安装状态，复用与 `confirmLauncherMode` 相同的 `showConfirmDialog`、「取消」/「切换」按钮及深浅色弹窗样式），在 `bindGrid` 中将 `themeClassic`/`themeTransparent` 点击接入确认门控；在 4 语言 `strings.xml`（`en`/`zh-rCN`/`zh-rTW`/`zh-rHK`）补齐 `theme_switch_to_{transparent,material}_{title,message}` 文案并同步登记于 `SETTINGS_REWRITE_INVENTORY.md`。
  - **全量页面滚动视口裁剪修复**：统一对齐 `setting_main.xml` 规范——移除 `app_icon_settings_layout.xml` 根 `RelativeLayout`、`IconSettingsPage.java`、`IconLibrarySearchPage.java`、`SettingsSubpageBuilder.java`、`IconChoicePage.java` 以及全部 13 份二级设置 XML 中 `ScrollView` 上的 `clipChildren="false" / clipToPadding="false"`（仅保留视口内部卡片容器的阴影不裁切）；将 `OriginalSearchBarCompat.createSettingsHost` 底距扩至 `12dp`（完整容纳 `8.3dp` 可见底影）并配平 `IconSettingsPage` 头部顶距 `2dp` / 筛选栏底距 `10dp`；在 `SettingsAppearance.ensureShadowUnclipped` 增加 `ScrollView` / `HorizontalScrollView` / `fitsSystemWindows` 根布局防护。
  - **单手操作优化齿轮随动与卡片去蓝闪**：在 `MaintainedLauncherSettingsHost.applyDockSlideDirectionPreference` 内新增 `applyOneHandHabitPreference`（冷启由 `data/O.smali:819` 自动调用，运行时由 `OneHandSettingsPage` 调用），写入原版 `Constants.sHandHabit`（`LEFT`/`RIGHT`，大屏保留 `RIGHT`）并在变化时按原版 `ja.1.smali:2982` 置位 `J.Xf = true`（浮层模式直接经 `com.smartisanos.launcher.t(J, 100).q(0f)` 投递 GL 线程 `V.ap()`），让多板块设置齿轮（`V.HJ`）、Dock 与波浪动效完整跟随左右手；`OneHandSettingsPage.createDiagramCard` 改为外层 `StockCard` 不可点击（`setAddStatesFromChildren(false)`）+ 内层透明 `hitLayer` 响应点击，彻底消除按压蓝闪、仅移动红勾，且 `isPreferLeftHand` 未显式保存时优先读取系统 `one_hand_mode`。
- **验证**：候选 `build/settings-toast-polish/final/launcher-signed.apk`（`57,107,950 B`，SHA-256 `95D8B27EA7A0EBBEAB67C30935554B111E7C612402F6B29544CBD23A8B40DF8A`，根 `build/launcher-signed.apk` 保持 `FBC899FC...EFFDE` 逐字节未变）通过 v1/v2/v3 签名、16 KiB 对齐、`aapt2` 版本核验（`1.6.41 / 54`、`targetSdk 28`）、Smali ABI `62 signatures / 91 call sites`、14/14 份已编译二进制 XML 视口裁剪审计、DEX 与内嵌资源核验（`classes.dex` 零 `Toast.makeText` 且 `Bb` 指向 `SmartisanToast.show`；`classes2.dex` 含 `SmartisanToast`、资源感知 `SettingsAppearance.setCard`、`getFitsSystemWindows` 裁剪守卫、`confirmTransparentThemeMode`、`applyOneHandHabitPreference`、`HandHabit`/`t` 调度与 `setAddStatesFromChildren`；`maintained-settings-res.apk` 含 4 条 `theme_switch_*` 四语言文案）、21 组离线测试套件、`SmartisanToast` 15 项 JVM 断言与最新一轮复跑 `settings_session`（33）。详见[验收记录](SETTINGS_P0.md#2026-12-22-统一底部浮窗提醒smartisantoast搜索框柔影主题确认滚动裁剪与单手齿轮收口)。
- **剩余**：本轮 `adb devices -l` 未连接 vivo X200s（仅见 DT1902A 与锁屏 X21A），上述五项修复在真机上的滚动贴边裁剪、多板块齿轮左右随动、单手示意图点击无蓝闪、胶囊动效、搜索框柔影及材质/透明主题确认弹窗待手机覆盖安装后实屏复核。

### 2026-12-21

#### 桌面设置 B4–B7 全路径 Pro 3 展示层重构、单板块内存修复与最终签收

- **根因**：应用图标下级选择、剩余 6 处常规设置选择/输入/城市搜索、隐私密码键盘、备份命名/预览与检查更新原仍停留在宿主大类内或使用旧式弹窗；B7 首轮均衡 A3 还发现单板块视图 XML 直接加载 `480 dpi` 的 `zz_pro3_preview_phone.png`（在 525 dpi X200s 上被系统放大至 `781×1754` / `5.23 MiB`）且 `loadSingleBlockPhonePreview` 全分辨率解码 `delta_L.jpg`（`3.24 MiB`）并在每次退出设置时清空缓存，导致 21 次热启反复上传新纹理引起 Skia `GL mtrack` 累积约 `+41.5 MiB`、`Bitmap` 常驻高出 `+7.3 MiB`，以及 Android 17 `dumpsys gfxinfo framestats` 首段为空窗口 `smt_launcher` 导致进退帧解析归零。
- **修改**：
  - **B4（应用图标与下级页）**：导入 10 张 DT1902A 原版选图框/蓝勾/确认按钮 PNG 与 2 个 selector，新增 `SettingsSubpageBuilder.java`、`IconChoicePage.java` 并扩展 `IconSettingsPage`、`AppIconRowRenderer`、`IconChoiceCell`、`Title` 与 `app_icon_settings_item_layout.xml`（宿主 `-1,049` 行），业务缓存与 IconHub 联动保持原实现。
  - **B5（统一导航与剩余二三级页）**：将状态栏/Dock 高度、快捷桌面签名/音乐/支付与动态天气城市搜索等全部 6 处常规弹窗迁为 `SettingsSession` 独立 Pro 3 页面；语言页与支持开发者页切至原版 Pro 3 蓝勾；统一 12 份二级布局（顶栏阴影、无裁切投影、60dp 行高与原版箭头），修复 `DefaultHomeSettingsPage` 恢复态覆盖 `StockCard` 与深色模式 `zz_pro3_item_arrow` 偏暗（`DARK_ARROW`）；扩展 `HostProbe` 自动验收。
  - **B6（隐私、备份与更新）**：将隐私密码页/键盘/全屏解锁迁入 `PrivacySettingsPage`，备份预览/进度/失败迁入 `BackupPreviewPage` 并改备份命名为独立页 `BACKUP_NAME_EDIT`，新增 `UpdateSettingsPage` 承载独立 `UPDATE_CHECK` 检查更新/日志/页内下载进度页（宿主再减 `875` 行），同步 `tools/tests/backup_export/run_tests.py` 提取位置并保留全部 8 项失败 UI 断言。
  - **B7（清理、内存修复与签收）**：清理 `MaintainedLauncherSettingsHost.java` 内 7 处零调用旧展示与弹窗辅助（`-344` 行，累计净减 `2,148` 行至 `18,386` 行）；移出 `launcher_single_block_options.xml` 的 `android:src`，按显示尺寸降采样 `zz_pro3_preview_phone`（`357×802`）与 `delta_L.jpg`（`313×678`）并由独立 `sSingleBlockPreviewCache` 跨热启复用纹理句柄（仅低内存/非夜间配置变更释放），为 `AboutReadOnlyCards` 补弱引用复用；补齐全路径逐页对账表与保留弹窗清单（见[冻结清单](SETTINGS_REWRITE_INVENTORY.md#b7-全路径逐页对账表与保留弹窗清单)）。
- **验证**：最终固定签收候选 `build/settings-b7/final2/launcher-signed.apk`（`57,066,990 B`，SHA-256 `6C5C6DC641559AC9D54CE8BF41B635E5D85A30CA6E28E9825080FA5C2860401A`，根 `build/launcher-signed.apk` 保持 `FBC899FC...EFFDE` 未变）通过 v1/v2/v3 签名、16 KiB 对齐、`aapt2` 版本核验（`1.6.41 / 54`）、ABI 62/91、全部 14 组离线套件、X200s 隔离三语言矩阵、修复窗口解析后的全新均衡 `A-B-B-A-A-B` A3 基准（冷开 P50 `-0.8%`/P95 `+2.6%`，温开 P50 `-4.7%`/P95 `-6.8%`，关于进退 691/690 帧 P95 `-1.0%`/`+3.0%`，设置内 `GL mtrack` `-23.6 MiB`、`Bitmap` `-29.7 MiB`，退后翻页稳态常驻 PSS `-11.8 MiB / -1.8%`）、X200s 实机 B3 五组业务回归 + 光影关→重载→开后单页 12× 快翻 + 文件夹开合 + 三语言往返 + 三步覆盖回退演练（`final2 → 基线 → final2` 读写一致，0 崩溃，角标监听在线）。详见[验收记录](SETTINGS_P0.md#2026-12-21-b7-全路径审计单板块内存修复均衡-a3-复测与最终签收)。
- **剩余**：36 宫格双指捏合多页快翻（非 root ADB 无法注入捏合）、X21A 60 Hz（锁屏未解锁）、小米/魅族/ColorOS/One UI/AOSP、API 23/26/31/35/36、10 分钟外部返回、真实低内存回收与更高版本线上 OTA 真装待补；当时的 C3 放行结论已由[新交接要求](SETTINGS_REWRITE_PLAN.md#下一次从这里继续)取代，本轮未改动 `Smartisan-IconHub`，commit/push/改版本待用户另行指令。

#### 设置首页左侧图标尺寸

- X200s 显示宽度约 384 dp，固定 24 dp 图标比 Pro 3 的 432 dp 宽屏占比大。仅首页 11 个导航行、3 个开关、6 个双行入口共用 HomeRowIcon，按屏幕短边的 1/18 取图稿画布，限制 20–24 dp，保留文字起点和行高。X200s 画布 79 → 70 px，可见圆形图案预计约 58 px。未调整 B4–B7。
- 候选 `build/settings-icon-fit/run1/launcher-signed.apk`（c0cbbd446ee1）。签名、16 KiB 对齐、设置 ABI 62/91、会话 33、缓存 70 和六组尺寸计算通过。X200s 隔离包在 vivo 身份确认环节超时，已退出安装界面，未覆盖正式桌面。待核对实际像素、标题对齐、深浅色和大字号。接手须带上新增的 HomeRowIcon.java。

#### 设置下级菜单交接

- 旧记录覆盖首页和部分功能路径，选图详情、普通选择、密码、备份及更新的展示仍有残留。已补 B4–B7 顺序、逐页验收表和[原机选择素材与图标实测](PRO3_SETTINGS_PLAN.md#首页左侧图标实测)。本次只更新文档，未修改产品、运行真机或重新认定历史性能结果。

#### 设置暂存审计

- B1/B2 展示代码和测试原先分散在暂存区、工作区与新增文件中。交接命令已指向 B1 候选并核验哈希。天气测试补齐网络策略代际及过期定位回调，设置读取测试改用独立优先级预期，避免暂存后无法提取旧方法或同源自比。复测见[验收记录](SETTINGS_P0.md)。X200s 未连接，下一步为 A1，暂不清理旧资源。

#### 设置重构 A0–C2 全流程推进与 X200s 真机收口

- **根因与边界**：`app_icon_candidates` 夹具在 IconHub 接入与平铺筛选改版后未同步，导致提取 `ManagedIconSource`、双重载 `resolveManagedIconSource` 及 `filterSearchRows` 时失败；`MaintainedLauncherSettingsHost` 仍内联 `AppIconAdapter` 的列表行创建/绑定/回收、部分 B2 纯展示辅助，并残留确认零调用的历史设置宿主与 15 张未压缩 PNG 素材（约 `2.40 MiB`）。
- **修改**：
  - **B1/B2 拆分**：先在未改生产源码前修复 `tools/tests/app_icon_candidates/{run_tests.py, AppIconProbe.java}` 取得改前绿线；随后新增同包 `AppIconRowRenderer.java` 承接 `AppIconAdapter` 行展示与回收（保留内部类委托、原缓存、会话、多用户 `ownerId` 身份与分组/筛选业务，补充 `boundOfficialKey`/`boundEffectiveKey` 空值与 `isSessionActive` 防护）；迁出 B2 残留展示辅助至 `WeatherSettingsPage.java`、`GestureSettingsPage.java`、`RuntimeSettingsPage.java`，登记 B2 全量键表并新增 `run_row_renderer_tests.py`（31 项）。
  - **C1（P5）资源评估**：主包复用原版 `resources.arsc`（2,523 ID，Smali 14,347 处 `0x7f` 引用，二进制 Manifest 6 处 `@0x7f`），与内嵌 `maintained-settings-res.apk`（4,657 ID）存在 2,010 个 ID 重叠与 1,577 个同名冲突；强行合并会破坏原 ID 且增大主包体积与 HOME 冷启 `mmap`，且桌面图标/天气城市/加载窗/恢复 Toast/T9 键均依赖该包，**正式结论为保留内嵌资源包**。
  - **C2 废弃清理**：在 X200s A1–B3 验收无回归后，删除确认零调用的 `NativeLauncherSettingsHost.java`、`SmartisanNativeSettingsHost.java`、`launcher/assets/settings_native/`（15 张 PNG）及宿主 10 个零调用私有方法，宿主累计净减 691 行（`21,116 → 20,425`）。
  - **坚果 Pro 3 1:1 视觉规格与原版素材收口**：对照 DT1902A 解包资源修复尺寸偏大、顶栏偏左、阴影裁切及自绘组件问题——`title_layout.xml` 固定 `48dp`、`18sp` bold 严格居中并换用原版 `14dp` 顶部阴影；`StockCard` 取消 `top=1dp / bottom=4dp` 挤压并开放父级 `clipChildren=false`，实现 `60.0dp` 单行高度、`14.0dp` 组距与完整无裁切 Pro 3 外投影；统一主字号 `17sp`、组标题 `13.5sp` bold、右值 `13.5sp` 及 Pro 3 原版右箭头（右缘 `18dp`）；单板块视图 1:1 复刻 Pro 3 三段原版预览卡（真机边框 + 当前主题 `delta_L.jpg` / `dot.png` / 透明主题实切，删废弃自绘 `gridPreviewBitmap()`）；底部语言恢复原版 6 枚国旗 `60dp` 卡片；一步换回原版脚印、搜索与桌面手势改原版放大镜、多板块快捷启动改为 2×2 多板块+闪电图标，首页原版图标统一复用 Pro 3 `72×72px` PNG。
- **验证**：
  - **X200s（V2458A，Android 17 / API 37，120 Hz）A1/A2/A3/B3 全通（候选 `build/settings-b1/run1/launcher-signed.apk`，`BF1BBC61…23F4`，0 崩溃）**：A1 隔离三语言矩阵（12 组关于布局、1.5x 字号、明暗 `255/32/255`、72 dp 文字起点、全部二级页）通过；A2 正式宿主全入口（含 B1 快滑复用/筛选/搜索/微信选图、B2 手势实写复原与选城弹窗、正式搜索双微信分身）通过；A3 三轮均衡 `A-B-B-A-A-B` 对照旧基线 `FBC899FC…EFFDE`，隔离冷开 P95 `420.10 → 390.65 ms`（-7.0%）、正式温开 P95 `82.15 → 69.05 ms`（-15.9%）、关于进退 `DisplayPresentTime` P95 持平（`46.02→46.20 / 37.22→37.18 ms`）且 >8.33 ms 慢帧减少 12.3%/13.2%、进设置 PSS `758.7 → 738.4 MiB`（-20.3 MiB）；B3 主题/透明/光影冷重载/文件夹、IconHub 389 原图与 2,276 图标包、实时角标、隐私门控、隔离备份套件（637+8/33/184）与检查更新全部通过。
  - **C2 与 Pro 3 1:1 收口验证通过**：C2 候选 `build/settings-c2/run1/launcher-signed.apk`（`55,764,462 B`，净减 `2.44 MiB`，`251D9DEA…B408`）完成离线全检及 X200s 三步升级/回退读回/再升级演练（0 崩溃）；最终 Pro 3 视觉收口候选 `build/settings-pro3-polish/run2/launcher-signed.apk`（`57,030,126 B`，SHA-256 `CE8E52BB7D61600BEB759DB72BCECABCD1602C1DF3E10A52EDFBA0DD85BBD863`）通过 v1/v2/v3 签名、16 KiB 对齐、ABI 62/91、全部离线测试、X200s 隔离三语言矩阵及实机逐屏核对（顶栏 `48.2dp` 居中 `630.0px`、单行 `60.0dp`、组距 `14.0dp`、透明↔材质主题实切复原、角标监听在线、0 崩溃），根 `build/launcher-signed.apk` 已按字节恢复为原基线。详细数据与截图路径见[验收记录](SETTINGS_P0.md)。
- **剩余**：跨 ROM（小米/魅族分身确认框、ColorOS、One UI、AOSP）、API 23/26/31/35/36、X21A 60 Hz、10 分钟停留返回、真实低内存回收及 Android 17 `SurfaceFlinger` GL 逐帧计量待补；先执行[桌面设置 B4–B7](SETTINGS_REWRITE_PLAN.md#下一次从这里继续)，B7 通过后才做 C3；commit/push/改版本待用户另行指令。

#### 设置首页图标统一

- 首页原先混用缩略图、PNG 和无图标开关，返回时还会覆盖主题及壁纸图标。改用 22 个矢量图标和 4 个宫格状态图，语言改用地球图标，保留二级页预览与翻页逻辑。候选 build/home-vectors/run2/launcher-signed.apk 已通过签名、对齐、设置 ABI、会话、主题状态和首页缓存检查。已核对 APK 内 26 个矢量资源，扩展 HostProbe 并构建隔离包。X200s 离线，待验首页深浅色、大字号、宫格切换、语言入口及主题和壁纸返回。

#### 设置重构交接

- [后续实施顺序与验收](SETTINGS_REWRITE_PLAN.md#下一次从这里继续)已核对首页矢量版。拆分前本地 icon_preview 167 项通过，app_icon_candidates 因 ManagedIconSource 可见性匹配失败未执行行为检查，列入 B1 前置修复。本次仅更新文档，未改运行代码。

#### 设置宿主与搜索列表拆分

- 宿主混合页面布局、列表复用和会话。拆出 SearchPage、SearchAdapter、PageFlipAdapter、ThemePreviewAdapter、SimpleTextAdapter 和 SmartisanChoiceDot，保留原业务和外部签名。主题测试同步改为读取独立类。宿主净减 969 行。候选 build/settings-adapters/batch1/launcher-signed.apk，方法体对照、六类 DEX 描述符、签名、对齐、62 个 ABI 成员和 91 个调用点通过。设置会话、首页缓存、主题状态、搜索图标、手势及索引六组本地测试通过。X200s 未连接，真机交互与性能未验，不能沿用上一批设备结论。

### 2026-12-20

#### 与 Smartisan Icon 打通「使用原图标」双向同步（`capabilities >= 7`）

- **修改**：`IconHubSource.java` 新增 `ORIGINAL_ICON_SOURCE_ID = "__original__"`、`isOriginalIconSourceId()`、`isSyncedOriginalChoice()`、`markSyncedOriginalChoice()` 与 `setOriginalIcon()`（`capabilities >= 7` 时推送 `__original__`，v6 回退清除已同步本地自定义图标）；`MaintainedLauncherSettingsHost.java` 在应用图标页点击左侧原图标（`selectOriginal`）时反向推送 `__original__`，并在 `updateIconHubMatches()` 收到对端 `__original__` 或取消原图标时自动在 `MODE_ORIGINAL` 与 `MODE_AUTO` / `MODE_CUSTOM` 间双向同步（未关联的离线原图标与第三方图标包保持隔离）。
- **验证**：`build.bat` 全量编译与正式签名通过，`aapt2 dump badging` 确认 `versionCode='54' versionName='1.6.41'`，产物 `build/launcher-signed.apk`（`58,256,366 B`，SHA-256 `FBC899FC23F3345488BF9C784863B8B7172ACD2B03425F8E82548B7983AEFFDE`）。
- **剩余**：需在真机同时安装本包与 Smartisan Icon `v1.2.14+` 实测双端点击原图标切换、恢复与专属图标包跳过打包闭环。

#### ColorOS 17 从应用返回时误回首页

- PKX110 日志中两次上滑各触发间隔 50 / 43 ms 的两次 HOME。桌面停止后重新启动，第二次投递早于窗口首次获焦，标准 HOME 分支却允许触发回首页动画。
- `LauncherHomeCompat` 跟踪当前 Launcher 自停止后是否获过焦。`J.smali` 在写入防抖时间和请求动画前检查该状态，未获焦时保留当前页。已获焦后短暂失焦仍允许主动回首页，未增加固定冷却时间。
- 构建、签名和对齐检查通过。手势测试 `--home-return` 14 项、`--experimental-build` 193 项通过。X200s 覆盖安装后，第三页打开系统设置，上滑返回仍在第三页，再次上滑回首页。另用命令模拟间隔 22 ms 的双 HOME，13:28:07.014 命中 `HOME_KEEP_PAGE_AWAITING_FOCUS`，.035 获焦，截图仍在第三页。
- 待 PKX110 原机从第三页打开 QQ 后上滑复验。未经过 onStop 的快速往返、首次获焦后补发 HOME 不在本次保护范围。

#### P1 性能与设置页面批量拆分

- 按本轮要求启用坚果 Pro 3 公共外观。原先开关只用四张旧图，卡片手绘，明暗遍历分散在宿主。现由 SwitchEx 使用原机明暗和按压素材，SettingsAppearance 统一卡片、标题和外观遍历。首页前四行改为内容高度居中，两条状态行固定左侧起点。宿主 22,483 → 22,144 行，业务与会话保留。X200s 三语言隔离复测通过，字号变化后的返回位置按实际范围核实，见[验收记录](SETTINGS_P0.md)。以下旧样式结论仅适用于此前试点。

- 首页普通入口原先仅有文字，11 行改用坚果 Pro 3 设置原图并给版本和刷新率留位，保留已有动态预览。备份和恢复共用的准备态、详情及格式化迁入 BackupPreviewPage，不变更读写。X200s 隔离包通过简繁英导航布局和离屏准备态检查，完整样本及跨 ROM 待验，详见[验收记录](SETTINGS_P0.md)。

- 大宿主混合页面构建和业务回调，本轮拆出首页控件、常规二级页及主题、图标、隐私、备份等页面绑定，集中公共开关和标题处理。销毁后清理外观记录，异步回显检查页面是否仍在窗口中。保留宿主入口和原业务。构建、ABI、132 项本地检查和 X200s 隔离包三语言往返通过。壁纸隐藏、真实业务和跨 ROM 仍待验，范围见[冻结清单](SETTINGS_REWRITE_INVENTORY.md)。

- 关于页试点返回首帧 P95 增加 9.2%，耗时差异集中在应用帧完成至报告呈现之间，原因待确认，默认保持旧样式。首页绑定已从原宿主提取到 MainSettingsPage，保留原条件、动作、防误触、缓存及写入。X200s 集中验证结果和限制见[设置验收记录](SETTINGS_P0.md)。

#### P0 补验与关于页只读卡片

- 设置大宿主内联了关于页的视图和操作绑定，已移到 AboutPage，原宿主管理会话和过渡。试点改用坚果 Pro 3 的 48 dp 标题底图，复用条纹背景与返回逻辑，默认关闭。补齐 X200s 隔离大字重建及标题返回检查，支持只复跑宿主交互，详见[集中验收](SETTINGS_P0.md)。正式包性能对照待测。

- 增加测试包 HostProbe 和 --host 选项，前台启动原 ThemeChooserActivity，避开后台测试进程冻结。用实际内容高度和入口可见性校验滚动。两版各三种语言通过，详见[验收记录](SETTINGS_P0.md)。本批未改生产宿主。

- X200s 隔离运行两版关于页均复现英文 1.5 倍字号作者行重叠。setting_follow_view 中两列独立测量，现将作者和微博标题固定在父布局左侧，右界留出名称和 8dp 间隔，允许换行。修正繁体「關於我們」「先後」。新增整页配置检查，覆盖横向交叠、标签左对齐及偏好快照，两版各 12 组通过。真实宿主配置切换仍待验。
- 试点源码开关曾保持开启，普通构建会误用未验收样式。将新旧标志的解码与样式选择归入 AboutReadOnlyCards.bind，恢复默认旧版，宿主保留行为。探针增加编译开关核对。X200s 两包往返和快速返回通过，缩略图分别匹配原基准。未据此放行 P2。
- 旧页使用通用卡片底色，顶部标志和致谢组改用坚果 Pro 3 的 group_list_single 和 list_content_item_single_shadow。保留原页、跳转与开关回退。阴影利用原有空白，避免底部文案贴边。设置归档旧 ID 全保留，主 DEX 和 Manifest 未变。X200s 样本与限制见[设置基线](SETTINGS_P0.md)。整页深色、大字、其他 ROM 和进程冷开仍待验证。
- 隔离备份导出用例 fail-cleanup 在 fc8103d0 与试点源码同时失败。写入出错且 AtomicFile.failWrite 在关闭流前抛错时，Windows 上重试未能提交。新增直接断言复现文件流未关闭。BackupOperationJournal 仅在回滚异常时补关流，保留原错误和失败返回，不改变文件格式或成功路径。导出 637 项及失败提示 8 项通过，隔离日志见 build/settings-p1-journal/backup_export-run_tests.log。未操作手机上的实际备份，不能据此推断已有数据损坏。

### 2026-12-19

#### 设置重写 P0

- 首页缓存夹具缺少 Configuration.diff 和 CONFIG_UI_MODE，补齐模拟配置差异并覆盖仅夜间、字体、语言混合变化，70 项通过。新增 APK 宿主成员检查，冻结 61 个方法与 1 个可写帧上报字段。会话和主题测试通过。X200s 原有设置页三轮关于页进退恢复滚动位置。详见[基线和未验范围](SETTINGS_P0.md)。尚未修改运行代码。

#### X200s 通知监听断连与 QQ 合并消息

- 现场权限已授权但系统实际监听列表缺 Launcher，重新绑定后微信从 1 增至 7。首次断连诱因未定。BadgeBridge 在冷启和回桌面时独立检查未同步的监听连接，避免旧计数哈希跳过重连。服务销毁时清除同步状态，撤权时不请求。
- QQ 合并通知 number 为 0，标题从 3 条增到 12 条，旧逻辑一直计 1。沿用现有分组、清除和 UID 隔离，在微信和 QQ 对明确的数量摘要与系统数字取较大值，不按回调累加。纯 Java 用例、标准构建、签名、16 KiB 对齐通过。X200s 保留数据安装后自动连接，QQ 13→15、微信 7 与系统通知对应。未打开聊天清除未读，未测分身、其他 ROM 或长时间断线恢复。证据见 `build/x200s-ab/badge1/` 和同级 before12、after12、next2 截图。

#### 启动应用、文件夹预览与光影恢复

- 补查 18:20:10 崩溃，`build/x200s-ab/asset-failure.txt` 显示 LoadedApk 的旧安装路径已无法加载 base.apk，系统在 handleBindApplication 更新语言配置时解引用空资源。启动未到 LauncherApplication，不在桌面加空资源兜底。新增 `tools/install_launcher.py`，系统设置前台流式覆盖并核验安装路径和 SHA-256 后再请求 HOME。X200s 同流程换包三次（后两次使用正式脚本）未新增该异常，未证明 ROM 自发拉起或 OTA 路径已修复。凌晨同栈缺少先行日志，原因未定。
- X200s 真机对照见 `build/x200s-ab/results.csv`。A 为 paging-drag-1219，B 为 smooth-1219。每版单页和多页各两轮，每轮关闭再开启光影，桌面可操作后单页直接快翻，多页先捏合。每轮 12 次快滑，SurfaceFlinger 桌面 BLAST 层从首个按下到末次按下后 320 ms 均无超过 12.5 ms 的呈现间隔。无法据此判断触摸跟手性改善。每版两次重启后首开四项文件夹，采样起点为发出点击命令前最后一次取样后的第一帧。前 400 ms 均平稳，A 在约 574、582 ms 处各一次 16.6 ms，B 前 600 ms 最长 8.48 ms。可能涉及动画收尾或静止降频，不能推断打开提速。
- 两版各在系统时钟停留 3 分钟，返回录屏未见明显光影闪烁，进程均保留。恢复在机 B 包并核对哈希。换装 A 时 18:20:10 出现启动期 Resources 空指针，系统栈 ConfigurationController.updateLocaleListFromAppContext，随后桌面恢复。当天 00:04 也有同栈，根因待查，见 `build/x200s-ab/install-crash.txt`。
- BadgeBridge 合并角标清零时重复的包名和 UID，使用一次快照。新旧 Android 夹具对照中广播从 5 次降至 3 次，最终计数一致，无匹配时省去一次写入。未测应用首帧耗时。
- IconIlluminationCompat 跳过已有有效光影层的重复预读，逐层交付串行预读结果，消费或失效后丢弃迟到结果。复用现有容量和八层投影。缓存 516、生命周期 788、恢复绑定 2686、传感器交接 23011、文件夹时序 64、创建与收尾 362 项检查通过。
- Android 14 临时虚拟机开启光影，桌面打开时钟返回，新建文件夹后打开信息返回，多页快翻再切回单页。同页传感器变化前后截图可见光影响应，检查期间桌面进程稳定，未见桌面崩溃或 ANR。证据在 `build/smooth-1219/`。尚需真机复测长时间离开、进程回收、大文件夹首开和返回首帧闪烁。

#### 魅族、小米默认桌面启动确认与分身

- 用户复测两台 ROM 仍出现主应用和分身选择器。上次直开未解决此项，不能以虚拟机用户分流成功结案。

- 用户已设默认桌面仍遇启动确认。原版区分当前用户和跨用户启动，移植版普通图标优先经过 LauncherApps。参考 maintained，魅族、小米、Redmi、POCO 的当前用户普通显式 MAIN／LAUNCHER 入口优先用干净 Intent 直开，找不到组件或被拒时回到原路径。分身仍指定 UserHandle，不传主用户动画参数，失败不改开主号。系统确认框由 ROM 决定，尚未证明启动路径是提示的原因。
- 标准构建、签名、16 KiB 对齐通过。Android 14 临时虚拟机覆盖安装后，桌面点击时钟分别验证默认路径和 DEBUG 直开路径，前台均为 u0。桌面未自动显示分身图标。独立测试 Activity 抽取启动方法并模拟品牌，魅族、小米分别进入 u0 和克隆资料 u11，小米另测工作资料 u10。无效 u91 请求返回后仍在桌面。测试替代了资料查找和角标等外围依赖，不能代替 Flyme、MIUI／HyperOS 的实际图标、确认框及账号验收。

#### X200s 快翻首个移动事件和滑动中的图标刷新

- 对照 maintained，120 Hz 下快速等速拖动仍有逐帧位移交替。Ha 和 PageDragSampler 仅在快速单指横向同向短采样间隔内按事件年龄分配位移，保留未消费量，结束前归还。X200s 每模式 12 次注入，540 像素宽录屏中段相对理想位移的绝对误差中位数，单页 4.74→2.26、多页 4.74→3.26 像素，maintained 分别 4.26、0.74。两桌面布局不同，数据不代表手指端到端延迟。初次候选浮点比较引起启动 VerifyError，已改用 cmpl-float，重新验类并在机复测。见 `build/x200s-ab/velocity-results.txt`。仍需验证手动反向快拖、长驻后台和其他机型。

- 坚果 Pro 3 在机 LauncherSmartisanNew.apk 与 clean 的翻页进度类一致，移植版增加诊断，未替换插值。X200s 120 Hz 光影开启，单页、多页各 12 次注入快滑，详见 `build/x200s-ab/result-motion.txt`。系统派发 DOWN 到首个 MOVE 中位 5.51、5.16 ms，桌面层缓冲就绪至呈现中位 28.22、28.39 ms。连续同向手势未见进度反转，多页存在短暂同位置样本，独立录屏未发现持续运动中明显整帧重复。仅翻页期间合并请求无明显收益，全程按 Choreographer 合并虽缩短约 3 ms 等待，单页首组出现 33.30 ms 间隔。两个实验均已撤回，回装原包并关开光影复测。未测真实触屏至发光全链路，仍需降低显示等待且避免长帧。
- 图标刷新此前只检查滑动动画，漏掉原版 Ha.Ny 对应的手指拖动状态。fa.isPagingOrDragging 现在同时服务光影和图标批量刷新，沿用 Ha.Mb(2)、单页进度和多页滚动器。按批限流仍允许同轮多次回调和单项刷新叠加。Ra.T 和 fa.updateCellBatch 改为拖动及动画期间每轮 GL 更新合计一项，静止后每批最多 20 项。大量变更在持续拖动时可能稍晚显示。复测 Smali 夹具 58 组通过，标准构建、签名及 16 KiB 对齐通过。
- 标准构建、验签及 16 KiB 对齐通过。Android 14 临时虚拟机运行实际 Smali 分批方法的 56 组夹具、光影恢复 2686 项和传感器交接 23011 项检查通过。安装候选，加入 92 个测试入口后单页和多页各注入 12 次快滑，截图核对多页跨屏和返回，Launcher PID 未变，无桌面崩溃或 ANR。证据在 `build/paging-drag-1219/`。未复测 X200s，旧 m2OnM 在起滑 17.32 ms 处的 16.66 ms 呈现间隔不能据此归因或结案。

- 后续优化：原版 ba 每次续帧都复制剩余列表，逐项刷新时复制量随数量平方增长。现在只在第一次续帧建立逆序副本，此后从尾部按原顺序取出。Android 14 虚拟机快速往返三轮未见崩溃。下方 X200s 数据早于该改动，本次未复测真机帧耗时。

- 原版桌面在视图收到触摸后交给 GL 场景。X200s 样本中，Activity 和根视图收到按下时系统已经合并了移动事件，等到按下回调再请求直接派发已晚。Android 11 起在桌面 Surface 创建时请求指针事件直接派发，销毁时撤销。保留原有手势、速度和动画。
- 原版 `fa.y` 每轮最多更新 20 个应用图标。诊断样本 srOff 的 `data.v` 在 GL 线程占用 16.67 ms。翻页动画进行中改为每轮一项，余项沿用 `ba` 队列。glOff 中两次更新分别为 5.90、8.19 ms。单项仍可能超过 8.33 ms。
- 多页首组三连滑的 24 次分配来自 12 张页面图集和 12 张页标题。替换存储方式未降低总耗时，保留原版建图和释放逻辑。诊断记录见 `build/light-check/` 下 acOffM、srOffM、glOffM 和 glOnM。
- 标准构建、验签、16 KiB 对齐通过。X200s 逐次切换光影后用 uinput 三连滑，按触摸按下时间到系统派发首个 MOVE 统计。上轮无探针候选 96 次中位数 15.28 ms，本轮 108 次中位数 6.06 ms。36 组中单页关光影、多页开光影各一次 16.66 ms，18 组回翻最长 8.84 ms。仍有起滑长间隔，未证明消除。证据见 `build/light-check/` 的 m1、m1b、m2 样本和 batch.py、total.py。已回装原在机包。
- maintained 参考版本 77ceaf8 也按需绘制、按实际时间推进动画。其 InputManager 非批量路径按执行队列长度每帧处理一或两项。用 sr 组 48 次滑动的事件与 GL 时间离线回放，此策略增加排队时间，未移植。回放脚本 replay.py 不代表在机运行 maintained 的帧率或触摸延迟。

### 2026-12-17

#### 与 Smartisan Icon 打通相册自定义图标双向同步（`capabilities >= 6`）
- **修改**：
  - `launcher/tools/java/com/smartisanos/home/settings/icons/IconHubSource.java`：将 `readOriginal()` 上限提升至 `2 MB` 以兼容 512×512 透明/实底相册 PNG；新增 `isLocalCustomSourceId()`、`lastSyncedLocalChoice()`、`markSyncedLocalChoice()` 与后台推送接口 `setLocalCustomIcon()`（仅在已安装同签名 Smartisan Icon 且 `capabilities >= 6` 时生效，未安装或旧版静默跳过）；切换回图库图标时同步清理 `synced_local.` 记录。
  - `launcher/tools/java/com/smartisanos/launcher/theme/MaintainedLauncherSettingsHost.java`：桌面从相册保存自定义图标（`REQUEST_PICK_CUSTOM_ICON`）后自动推送 PNG 至 Smartisan Icon（优先使用 ≤400 KB 的 `.original.png`，兜底使用 192px `iconData`）；在图标选择页切回原版图标（`selectOriginal`）时同步清除 IconHub 对应的本机相册自定义记录；`updateIconHubMatches()` 对已与 IconHub 关联的 `MODE_CUSTOM` 项自动感知对端变更（换新相册图时拉取更新，切回图库/恢复默认时切回 `AUTO`），未关联的离线 `MODE_CUSTOM` 与第三方图标包继续保持独立隔离。
- **验证**：`build.bat` 全量编译（含图标源审计、维护设置资源、`classes2.dex`、zipalign 与正式签名）通过，`aapt2 dump badging` 确认 `versionCode='54' versionName='1.6.41'`，产物 `build/launcher-signed.apk`（`58,235,886 B`，SHA-256 `2019A2B7C8C51463D953648889FC7CCAB8E6AB220E2124B67DE3F3C3275CD5D4`）。
- **剩余**：需在真机同时安装本包与 Smartisan Icon `v1.2.12+` 实测双端相册换图、替换与恢复默认闭环。

#### 彻底切断一步融合运行时对 `com.smartisan.onestep` 的跨包 `pkgDeps` 依赖（修复更新一步时连带杀桌面回系统桌面）
- **根因**：此前 `LauncherFusionHook.stageApkSnapshot()` 仅将 `PathClassLoader` 代码加载隔离到 `codeCacheDir/onestep_bridge/runtime_*.apk`，但运行在桌面进程内的 `OneStepStageRuntime` 与 `FusionMenu` 仍通过 `createPackageContext("com.smartisan.onestep", 0)` 与 `getResourcesForApplication("com.smartisan.onestep")` 访问原包，导致 AMS 向桌面进程登记 `ProcessRecord.pkgDeps` 并在更新安装 `Smartisan-OneStep` 时连带 `SIGKILL` 杀掉 `com.smartisanos.launcher` 退回系统桌面。
- **修改**：
  - 本仓库 `launcher/tools/java/com/smartisan/onestep/fusion/LauncherFusionHook.java`（及 `Smartisan-OneStep/poc/launcher-fusion/LauncherFusionHook.java` 同步副本）在加载 `OneStepStageRuntime` 后通过可选反射调用 `setCompanionApkPath(snapshotPath)` 注入私有只读快照路径（兼容旧版一步）；
  - `Smartisan-OneStep/poc/launcher-fusion/OneStepStageRuntime.java` 新增 `setCompanionApkPath()` 与 `loadCompanionResources()`（通过 `PackageManager.getPackageArchiveInfo(snapshotPath, 0)` + `getResourcesForApplication(archive.applicationInfo)` 从私有快照加载并缓存资源，并用 `ContextWrapper` 替代 `createPackageContext` 供 `AnimationUtils.loadAnimation` 加载动画；`uninstall()` 时清缓存）；
  - `Smartisan-OneStep/poc/launcher-fusion/FusionMenu.java` 改用 `OneStepStageRuntime.loadCompanionResources(host)`。
- **验证**：本仓库 `build.bat` 全量编译与正式签名通过（`versionCode='54' versionName='1.6.41'`，SHA-256 `84C23BEC87AD4543F1E93F8188D814BB83AD7E68C307D8756F2364F73B1CBCB9`）；在 vivo X200s（`10AG6F1XUR00DD0`）crash 缓冲抓到更新一步 `1.1.59` 后 3 秒 `OneStepStageRuntime$LauncherPanel.styleBars()` 因热重载旧面板 `leftBar == null` 触发的真实主线程 NPE 崩溃栈，在 `Smartisan-OneStep` 中补充 `replies` 的 `installedPanel != this` 守卫、`styleBars()` 空守卫及 `dispose()` 置空 `replies` 并构建 `Smartisan-OneStep-1.1.60.apk`（`versionCode=170`，SHA-256 `e216dfd4419100a86bec81e992c1398c5f6badca26a7663b8750a68c733862f8`）；X200s 连续 2 轮覆盖安装（`1.1.59 -> 1.1.60` 与 `1.1.60 -> 1.1.60`）桌面 PID 始终保持 `26768` 不变、默认桌面保持 `com.smartisanos.launcher`、`OneStepBridge` 热重载 `versionCode=170` 通过、0 新增崩溃；PHN110（ColorOS 17）覆盖安装亦零闪退。
- **剩余**：X200s 两轮 ADB 覆盖安装已通过；后续可补测手机端安装器覆盖安装与打开一步交互后再覆盖更新的长稳场景。

#### OPPO ColorOS 17 小布助手第三方桌面启动秒退根因定案（已撤回无效 Action 补丁）
- **根因（反编译 `speechassist_base.apk.1` 实锤）**：ColorOS 17 小布助手（`com.heytap.speechassist`，`vc=130502`）在 `SpeechAssistMainActivity.onCreate() -> q3() -> B6()` 中，通过反射读取 `Activity.mReferrer`（`rd0.a.a(Activity)`）获取真实调用方包名，并经 `DeeplinkRemoteConfig.c("/entrance", "AIChatHomeActivity", mReferrer)` / `k.p()` 严格放行仅限：① 自身、② 系统应用（`ApplicationInfo.flags` 含 `FLAG_SYSTEM | FLAG_UPDATED_SYSTEM_APP`，因此原厂桌面 `com.android.launcher` 与 `adb shell` 可过）、③ OPPO 云端白名单包名。所有第三方桌面（非系统应用）无论传 `ACTION_MAIN` 还是 `heytap.intent.action.NEW_AI_CHAT_HOME_ENTRANCE`，均会被 `B6()` 返回 `false` 并由 `q3()` 主动 `finish()` 秒退。
- **修改**：确认无法通过更改 Intent Action/Flag 在第三方桌面侧合规绕过该访问控制后，撤回此前在 `MaintainedLauncherSettingsHost.java` 中试验性添加的 `tryOplusSpeechAssistDirectLaunch()`，保持启动链路干净。
- **结论／建议**：属 OPPO ColorOS 17 小布助手对第三方桌面的系统级准入限制；用户可在锤子桌面下通过系统级入口（长按电源键、语音唤醒「小布小布」、侧边栏／快捷开关）唤起小布助手。

#### 1.6.41（`versionCode 54`）：快捷桌面显示前同步回调一步预缩放（从根源消除一步内首次翻页闪全屏）
- **修改**：
  - `launcher/tools/java/com/smartisan/onestep/fusion/LauncherFusionHook.java` 新增 `onQuickDesktopWillShow(PopupWindow)` 桥接方法（对旧版一步或未安装一步零报错兼容）；
  - `launcher/tools/java/com/smartisanos/launcher/quickdesktop/QuickDesktopController.java` 在 `hostWindow.showAtLocation(...)` 前一行通过缓存反射同步调用 `LauncherFusionHook.onQuickDesktopWillShow(hostWindow)`，让一步在快捷桌面窗口提交 `WindowManager` 前即完成缩放与触摸拦截绑定（未打开一步时零副作用，其他页面无改动）；
  - 使用 `tools/set_launcher_version.py 1.6.41 54` 同步版本。
- **验证**：`build.bat` 全量编译与正式签名通过，`aapt2 dump badging` 确认 `versionCode='54' versionName='1.6.41'`，产物 `build/launcher-signed.apk`（`58,231,790 B`，SHA-256 `E517BEF72D183B0739BD99B95A766D521D937ACE7C1A344BC445F7EC547A3A1F`）。
- **剩余**：真机覆盖安装配合一步 `v1.1.49` 验证首次翻页快捷桌面零闪全屏。

### 2026-12-15

#### 1.6.4（`versionCode 53`）：OTA 下载域名白名单新增 `dl.fangbianmian.fun`
- **修改**：在 `launcher/tools/java/com/smartisanos/launcher/theme/MaintainedLauncherSettingsHost.java` 中抽离 `isAllowedOtaReleaseUrl()`，同步在版本检测校验（`installable` / `update_release_without_apk`）与下载候选构造（`updateDownloadCandidates`）三处同时放行 `https://icon.fangbianmian.fun/v1/app/releases/` 与 `https://dl.fangbianmian.fun/v1/app/releases/`；使用 `tools/set_launcher_version.py 1.6.4 53` 同步版本。
- **验证**：`build.bat` 全量编译与正式签名通过，`aapt2 dump badging` 确认 `versionCode='53' versionName='1.6.4'`，产物 `build/launcher-signed.apk`（`58.2 MB`，SHA-256 `101D669CB15E130861B5FC7CDBE0DF7A8A6AAFE7314C8FEA09BE8BB7B6D181F4`）。

#### 1.6.3（`versionCode 52`）：桌面设置新增原生「一步 ›」跳转入口
- **修改**：在 `launcher/tools/maintained_settings_res/res/layout/setting_main.xml` 中于 `setting_ocd_options` 下方新增原生 `setting_onestep_entry`（与上下条目共用 `@dimen/setting_item_text_left` 与 `@drawable/setting_next`，跨分辨率/全 DPI 0px 对齐），在 `MaintainedLauncherSettingsHost.java` 中按 `com.smartisan.onestep` 是否安装自动显隐并点击跳转 `ShizukuFusionActivity`；使用 `tools/set_launcher_version.py 1.6.3 52` 同步版本。
- **验证**：`build.bat` 全量编译、图标源审计、维护设置资源打包与正式签名通过，产物 `build/launcher-signed.apk`（`versionCode=52`，`versionName=1.6.3`，SHA-256 `C04F6F2067CD747E3D4FD51B914C665E7CFA4C13AD68FC5E6DECBD75FD71081E`）。

### 2026-12-14

#### 感应光影重开后的单页、多页快翻与应用返回

- 原版 `Oa` 亮度过渡会逐帧刷新整棵场景树。此前移植版的翻页判断只覆盖 `Qa` 姿态更新。X200s 在机 1.6.41 重开光影时还记录到 10 ms 内 95 次投影刷新。现在 `Qa`、`Oa` 共用拖动与滑行动画判断，`Ra` 在停稳后恢复过渡并合并投影刷新，保留每层纹理版本校验与失效处理。新注册光照读数回到当前亮度的 10 lux 死区时，取消未完成的旧目标。
- 标准构建、验签及 16 KiB 对齐通过。X200s 实机恢复与绑定探针 2686 项、传感器交接 23011 项通过。修前探针可复现旧亮度目标继续生效。系统设置停留约 68 秒后返回，进程未变，未复现明显闪影。进程回收及长时间后台仍待验证。
- 仅合并刷新时单页首组最长呈现间隔仍为 16.64 ms。按下前已开始的帧也纳入分析后，X200s 诊断样本 qOn2 中，GL 队列的天气更新 activeicon.B 占 43.24 ms，对应 41.60 ms 呈现间隔。原版同样在 g.gj 同步编码 PNG，移植版合成时还同步写八层投影。已有投影或正在生成时，GL 线程改用现有图稿快照队列更新，保留首次缺图与队列拒绝时同步路径。g.gj 复用 ProjectionPng 快速无损编码，非适用位图回原路径。标准构建、验签、16 KiB 对齐和真机 512 项缓存及像素检查通过。
- X200s 实际关开光影后注入四组三连滑（每次 78 ms，起点间隔 142 ms）。同为就绪后约 25 ms 起滑，在机包 xOn 与无探针候选 fOn2 的天气帧耗时分别为 37.84 / 9.16 ms（扣除 dequeueBuffer），首组最长呈现间隔 33.27 / 8.38 ms。候选五轮单页重开首组 8.35–8.53 ms，kOn 最后一组仍有一次 16.65 ms。四页预览捏合后首组关 / 开为 8.38 / 8.43 ms，未稳定复现多页掉帧。关闭光影单页仍有约 25 ms 间隔，data.v 更新及多页纹理分配仍需独立定位。证据见 `build/light-check/` 下 qOn2、xOn、fOn、fOn2、iOn、jOn、kOn、fmOff、fmOn 与 summary.py。已回装测试前在机包。

#### 一步桥接壳 `codeCacheDir` 私有只读副本加载（修复更新一步偶发挤掉桌面与重置默认桌面）
- **修改**：`launcher/tools/java/com/smartisan/onestep/fusion/LauncherFusionHook.java` 新增 `stageApkSnapshot()`，在 `PathClassLoader` 加载前先将已验签的一步 `base.apk` 原子拷贝到桌面自有只读 `codeCacheDir/onestep_bridge/runtime_<vc>_<ts>.apk`（`setReadOnly()` 符合 Android 14+ DCL 规范，兼容 Android 11–17），并保留上一代快照防止卸载期 `SIGBUS`；同时对 `PACKAGE_REPLACED` 热重载增加 `350ms` 安全延迟。
- **验证**：`build.bat` 全量编译与签名通过，产物 `build/launcher-signed.apk`（SHA-256 `87B9833C5BB8E9B1E350FA1EF30B0D6BD8F79F3D26EEA45E0E7528A7D857FEB7`）。
- **剩余**：需在真机覆盖安装后配合一步 OTA 更新回归验证零闪退、零默认桌面重置。

#### 一步融合层彻底解耦为永久极简动态加载桥接壳

- **修改**：将 `launcher/tools/java/com/smartisan/onestep/fusion/` 精简为**唯一 1 个永久桥接文件 `LauncherFusionHook.java`**（移除 `FusionMenu.java`、`FusionOptions.java`、`FusionTrust.java`），完整舞台运行时 `OneStepStageRuntime` 收回 `Smartisan-OneStep` APK。桌面启动时校验一步 APK 证书 SHA-256（`9bc454f4...`）后通过只读 `PathClassLoader` 动态加载并监听一步安装/更新广播实现无重启热重载；后续一步所有功能与 UI 迭代均不再需要更新锤子桌面。
- **验证**：`build.bat` 标准全量构建与 16 KiB 对齐签名通过，产物 `build/launcher-signed.apk`（SHA-256 `6521E6D1C1E3FDC91D06DA8A602A137DD70B57C4769CF3AB0995839758CAD1EE`，签名证书 `414a7363...66fa`）；Android 14 `user` 模拟器验证冷启动动态加载与不重启桌面覆盖更新一步热重载全部零崩溃通过（`OneStepBridge: Hot-reloaded OneStepStageRuntime after companion update`，`LEAKED_DISPLAYS=0`）。MEMORY.md 未改。

### 2026-12-13

#### 接入 Smartisan OneStep 一步融合桥接与桌面设置开关

- **修改**：将 `Smartisan-OneStep` 融合层 4 个隔离 Java 类（`LauncherFusionHook.java`、`FusionTrust.java`、`FusionOptions.java`、`FusionMenu.java`）同步至 `launcher/tools/java/com/smartisan/onestep/fusion/`，默认关闭且仅在 API 30+ 且用户于「桌面设置 → 一步」手动开启并安装同信任签名（`9bc454f4...0503`）配套应用时生效，未开启时不增加后台常驻开销。在 1.6.2 基线接入 4 处最小 Smali Hook：`Launcher.smali`（`onCreate` 安装 Hook、`onNewIntent` 在一步主窗存在应用时经 `consumeHomeIntent` 拦截误滚回首页）、`a/N.smali`（一步内桌面图标启动与点击「一步」直启主窗）、`data/ItemInfo.smali`（旧库「一步」图标名升级）；保留既有暂存的 `smengine/Qa.smali`、`Ra.smali` 未动。更新 `build.bat`，在保持既有设置宿主 `javac -bootclasspath` 编译参数不变的前提下，将 `com/smartisan/onestep/fusion/` 独立编译并打入同一 `classes2.dex`，并将 `d8` 参数 `--classpath "%ANDROID_JAR%"` 修正为 `--lib "%ANDROID_JAR%"`，避免 `d8 --min-api 23` 对 `ActivityLifecycleCallbacks` 默认方法误生成不存在的 `$-CC` 脱糖调用。
- **验证**：`build.bat` 标准全量构建通过（图标源审计、1.6.2 维护设置资源、QuickSearch 资源、apktool、`classes2.dex`、16 KiB zipalign 与正式签名）。同步 `FusionOptions.java` 的三次贝塞尔圆弧指示条与可调弧度参数后，最新产物 `build/launcher-signed.apk`（SHA-256 `C50ADB5EC7C5F18215DE7ABE9157FE9111832E3DED18E62BFB7C6EF132ABE6A2`，签名证书 `414a7363...66fa`）已在 X200s（Android 17）验证桌面零闪退启动及「桌面设置 → 强迫症选项」下方固定显示「一步」开关。
- **剩余**：1.6.2 新开关与一步主副窗联合操作待真机交互复核。MEMORY.md 未改。

### 2026-12-11

#### 1.6.2 版本与更新摘要

- 构建前签名 APK 实测为 1.6.1／50。使用版本脚本同步两个 Manifest 与设置页显示，升至 1.6.2／51，支持从 50 覆盖升级。用户可见变更见 [README 更新摘要](../../README.md#v162-更新摘要)。
- 标准构建、签名和 16 KiB 对齐通过。成品包名和版本为 `com.smartisanos.launcher / 1.6.2 / 51`，内嵌设置资源显示 1.6.2。与升版前 50 比较，APK 非签名载荷仅 Manifest 与内嵌设置资源变化。X21A 从 50 保留数据覆盖到 51，核对在机 SHA-256，桌面正常进入前台。签名包归档于 `build/release-1.6.2-vc51/launcher-signed.apk`。未发布 OTA。MEMORY.md 未改。

#### Dock 高度、名称显示和主题补位

- 按 v1.5.8 恢复 Dock 基础高度加手动 dp 的公式。原版系统 APK 的反编译、clean 与 maintained 均以布局 Dock 高度推导页面行距。移植版新增的导航区最小高度吞掉了手动调整区间，现已撤掉这条限制。保留顶部开孔适配和 Dock 点击遮罩按槽位对齐。强迫症选项新增「隐藏 Dock 栏文字」，默认关闭，复用 Dock 自己的名称可见性和无文字位置。
- 「桌面主题自动补位」默认开启。此前误把开关接到主题缺包回退，主题列表仍会复制首张卡片补齐奇数末行。现由主题列表适配器读取该值，本地和在线各组独立处理。关闭后显示实际卡片，开启后保留原补位行为。主题包卸载和启动回退恢复原逻辑。
- 标准构建、签名、16 KiB 对齐、906 项状态栏与 Dock 计算检查和 X200s 保留数据覆盖安装哈希通过。12 宫格下，Dock 高度从默认改为 +6 dp 后，Dock 上边界从 y2299 到 y2283。隐藏 Dock 标签后桌面标签仍显示，恢复后位置和文字与基准一致。字号在默认和 +10 间对照，首屏设置图标均宽 263 px，而文字从 79 px 变为 98 px。用户两图同一图标宽分别为 218／263 px，文字均约 78 px。实测未复现字号直接改变图标尺寸，两图当时采用不同图标大小的触发条件未确认。已恢复测试前字号和 Dock 设置。证据 `build/iconhub-choice-20261208/dock-*-20261210.png`。MEMORY.md 未改。
- vivo V2435A／Android 16，使用前述 X200s 同一签名包，12 宫格、经典黑。系统导航按全屏手势 → 导航键 → 全屏手势实际切换，分别在显示和隐藏 Dock 文字下重复。两种导航的 Dock 上边界均为 y1967，齿轮边界均为 x446–633／y2065–2252，桌面四排图标与 Dock 图标区域逐像素一致。显示文字时三键导航的 Home 键与「桌面设置」重叠，隐藏文字后重叠消失。已复原 Dock 标签、系统导航和测试前 APK，并核对 APK 哈希。证据见 `build/dock-nav-ab-20261211/`。X21A 仍在锁屏，未计入。
- V2435A 后续截图的高 Dock 由上一轮回装的测试前 APK 复现，同机截图上边界均在 y1839。再次覆盖安装候选并核对 SHA-256 后，上边界为 y1967，Dock 低 128 px。核查 v1.5.8 标签，当前 Dock 高度公式及参与布局的资源一致。历史版本按源码和资源核对，未在该机降级。候选留机。20 宫格两种导航下 Dock 边界均为 y2039，桌面与 Dock 图标区逐像素一致。20 宫格手动 +6／-4／恢复默认后，边界分别为 y2019／2049／2039。12 宫格实际按下截图仅 Dock 齿轮及标签区域变化，释放返回后状态栏以外逐像素恢复，20 宫格多次点击返回亦无残留。
- V2435A 此前验证的是主题包卸载和恢复，不能作为主题列表开关的验收。临时测试主题已清理。备份夹具增加两开关的默认值、写入、读取与旧档兼容检查，共 33 项通过。证据见 build/dock-nav-ab-20261211/ 与 build/iconhub-choice-20261208/v2435a-*.png。
- X21A／Android 9 覆盖安装签名包并核对在机 SHA-256。本地临时加入蓝色形成五张实际卡片，开启显示六张（末行右侧重复经典黑），关闭显示五张（左上经典黑和当前经典蓝仍在），重新开启再次出现补位。清理临时主题，修复包留机，开关留在关闭。主题列表与下载状态夹具 29 项、备份夹具 33 项、构建验签和 16 KiB 对齐通过。证据 `build/theme-grid-fill-20261211/x21a-off.png`、`x21a-on-again.png`。MEMORY.md 未改。

### 2026-12-10

#### OPPO 切回手势后 Dock 高度未恢复

- PDCM00／ColorOS Android 12、1080×2400、12 宫格。故障现场手势导航底部 inset 已是 48 px，但桌面仍保持虚拟按键预留时的紧凑布局，Dock 图标比重启后的手势布局高约 72 px。原版和 maintained 都由 `Constants.initCellSize` 用 Dock 高度推导页面行距。本版只在底部 inset 增大时重算，缩小时只更新缓存，因此要等下次重启才恢复。
- `StatusBarHeightCompat` 在每个布局保留原 Dock 高度和手动调整后的基准。导航区增大或缩小，只有实际 Dock 高度需要改变才复用一次重载。监听真实 Insets 分发，按导航模式匹配缓存，优先使用已测高度，资源尺寸仅作回退。虚拟按键安全区只补实际缺口，并同步调整原 Dock 单元格的纵向偏移，使图标和文字保留原有底部避让，去掉多余的顶部留白。总览的原模式基准继续独立。
- 最终包标准构建、验签、16 KiB 对齐及 OPPO 保留桌面数据覆盖安装哈希核对通过，状态栏／Dock 计算夹具 1080 项通过。虚拟按键下 Dock 上边界从 y1829 移至 y1901，标签底缘仅移动 1 px，仍比按键区上缘高 15 px。切回手势后自动恢复，Dock 区与正常手势参考截图的最大通道差为 1。设备已恢复手势导航。其他 ROM 和此前的宽屏模拟器场景本轮未重测。证据 `build/dock-geometry-20261210/`。MEMORY.md 未改。
- 按用户后续要求，虚拟按键也采用图三的 Dock 与桌面行距，安全区差额全部转为 Dock 单元格纵向偏移。原版启动按压遮罩使用整格尺寸并从 Dock 单元格取中心，抬升单元格后会越过 Dock 上边界。现在单板块 Dock 遮罩按实际槽位居中，原图标按压动画继续由 Cell 处理。最终包构建、验签、覆盖安装哈希通过，1077 项计算通过。OPPO 虚拟键和手势截图的桌面内容区最大单通道差 2，Dock 上边界一致，虚拟键下图标和标签上移约 70 px。点击 Dock 的桌面设置，抓到按压遮罩从 y1974 的 Dock 边界起绘，应用正常打开。已恢复手势导航。证据 `stable-grid-buttons.png`、`stable-grid-gestures.png`、`stable-press-0.png`，均在同目录。

#### 感应光影开启后的首次快速连翻

- X200s 经典蓝 12 宫格，用约 91 ms 的触摸连续滑动，相邻手势起点约 170 ms。原包一个冷启动首滑在 GL 线程解码 12 次，最长绘制回调 20.5 ms。已有后台投影生成仍会在刷新纹理时重新读 PNG，回到 GL 线程解码。复用原材质加载路径，后台生成的八层投影可一次性交接相同像素的位图，保留 PNG、原纹理上传和失效规则。最多暂存 24 层（6 MiB），按原图标键失效并释放。
- 标准构建、验签、16 KiB 对齐及 X200s 覆盖安装哈希通过。503 项真机位图探针通过，八层像素、密度及预乘状态与文件解码一致。候选冷启及锁屏路线各记录到 12 次投影位图交接命中。冷启测试首滑无文件解码，最长绘制回调 12.1 ms，12 次快滑的最长呈现间隔为 8.60 ms。原包冷启样本的呈现间隔已接近 8.4 ms，当前对照验证了去除重复解码，未证明每次翻页都能感知改善。
- 开启光影解锁后仍有一次约 25 ms 的呈现间隔，当时无投影解码，GL 回调最长 5.8 ms。原包另一次解锁后一帧曾有约 29 ms 的显示缓冲归还等待。关闭光影、人工解锁后的同路线最长呈现间隔 8.50 ms。解锁后的偶发卡顿仍开放，光照变化和其他 ROM 待复现。候选留机，开关恢复为关闭。证据 `build/illumination-first-turn-20261210/`。MEMORY.md 未改。
- 补采同一 X200s 的解锁对照，单次触摸约 77 ms，相邻同向滑动起点间隔约 143 ms，每轮连续左翻四次再右翻四次。开启样本在桌面获得焦点后约 21 ms 开始，八次最长间隔 8.52 ms。关闭的两轮分别为 16.64／8.40 ms。关闭时的 16.64 ms 帧有 SurfaceFlinger 的 Display HAL 迟呈现标记，桌面 GL 同区间约 12.8 ms 在睡眠等待缓冲。复核上一轮开启时的 24.96 ms 间隔发生在第八次滑动，当时 GL 已交出数个缓冲，未观察到投影解码或长时阴影绘制。样本不足以定位用户描述的解锁首轮卡顿。
- 从坚果 Pro 3 读取系统分区 Launcher 8.0.4／3 并验签、反编译，`J`、`H`、`r`、`Qa` 与 clean 对应文件一致。原版在前后台注册和注销旋转、环境光传感器，环境光变化超过 10 lux 才启动过渡，注册没有额外的首翻预读。移植版另有后台传感器处理和恢复光照状态，两份抓包未将这些差异与首翻卡顿关联。本轮只记录诊断，未再修改渲染代码。按用户要求停止发起锁屏，X200s 开关停在本轮测试的开启状态。证据 `build/unlock-fast-illumination-20261210/`。
- 用户操作期间被动抓包，未发起锁屏或注入触摸。保留的最后一轮为实际手指连续滑动，追踪显示该轮从微信返回桌面后开始。SurfaceFlinger 收到的桌面缓冲间隔最长 8.91 ms，合并交替的显示轨道后，353 个实际显示帧的最大间隔 8.38 ms。桌面图层延迟统计中的 58–75 ms 缺口由采样覆盖不足造成，逐帧缓冲及显示追踪均未出现对应掉帧。环形缓冲未保留此前完整的解锁动作，因此此轮不能作为解锁首翻通过的证据。记录见该目录 `physical.pftrace`。
- 第二份持续写盘抓包复现手指快翻掉帧，且查明该轮由开启光影后的桌面重载进入。前 12 次多次在 GL 线程解码投影，第 7、8 次实际呈现最长间隔约 16.7 ms。最慢绘制 32.64 ms，其中 24 层 PNG 解码占 12.37 ms。最后 3 次均无投影解码，呈现最长间隔约 8.46 ms。重载页面完成前后，同一渲染线程集中执行了一批延迟投影刷新。原版同样预载投影，移植版的额外刷新此前会移除已有纹理。现在预载与首次材质读取登记文件发布版本，刷新保留同一版本的纹理，继续失效旧版本及写入期间读取的纹理。参见 `physical-next.pftrace` 和 `frame-costs.py`。
- 纹理发布版本修复通过标准构建、验签、16 KiB 对齐和 X200s 在机 APK 哈希核对。510 项位图探针通过，覆盖延迟刷新保留已预载纹理、替换或删除后使旧读取失效。通过桌面设置关闭再开启光影触发重载，自动连续快翻 12 次，手势窗口内无投影解码，最长呈现间隔 8.41 ms。修前普通冷启动对照也有全程平滑的样本，本轮结果只验证开启光影重载后的受控快翻，未做修后真人解锁配对。保留感应光影开启，测试未主动锁屏。证据 `reload-after-toggle.trace`。MEMORY.md 未改。

### 2026-12-09

#### 桌面搜索遵循繁体中文设置

- QuickSearch 内嵌资源包增加台湾和香港繁中翻译，覆盖 11 个界面文案和无障碍标签。搜索页和桌面设置读取同一语言偏好。原先的应用索引沿用桌面模型里的旧标题，应用历史也显示保存时的标题，导致切回简体后混用简繁。现在切换语言会在后台重建索引，搜索页只绑定对应语言的快照。“桌面设置”使用设置页的同一文案，其他应用从所选语言的应用资源取名，保留自定义名称和用户输入的搜索词。历史应用按已有包名读取当前标题。
- 日历由桌面合成图供图，透明留白使可见图案偏左偏上。搜索缓存以日历实际可见像素为准居中，结果行使用适合已居中位图的垂直偏移。桌面图标继续使用原渲染链。
- X200s 隔离资源探针 443 项通过，覆盖繁中搜索框、历史、结果分组、清空确认，简中、英文、跟随香港系统语言及缓存切换。后续从桌面上滑实测繁体切回简体，在同一进程内看到常用应用的“桌面設定”切到“桌面设置”，历史的“日曆”切到“日历”，T9 输入 745 命中“日历”。最终 APK 标准构建、验签、覆盖安装及在机哈希通过。实屏同位置抽样，日历图标和文字的可见垂直中心差由 8 px 降至 1 px。索引排队夹具 40 项、Android 位图夹具 13 项通过。截图和日志见 build/search-language-alignment-20261209/。

#### 已安装应用的候选原图自动补齐

- X200s 的 Apple Music 社区候选原图下载失败。桌面实际收到的 SHA-256 与线上 WebP 缩略图一致，Smartisan Icon 的联动 Provider 复用了允许跨变体回退的预览缓存查询。联动接口改为按原图和发布摘要的精确键取缓存，缺失时复用既有下载和 SHA-256 校验。独立图库预览沿用原先策略。
- 开启「改进版图标」后，桌面优先同步当前图稿，再通过既有 Provider 批量解析并在已有后台队列补齐已安装应用的在线候选原图，纳入首选和其他可选变体，包括本地覆盖应用的在线候选。下载不会更改本地覆盖。沿用有界缓存，发布目录变化会中止旧批次。
- Launcher 与 Smartisan Icon 构建、签名、X200s 保留数据覆盖安装及在机哈希验证通过。双端候选包下，桌面冷重载后尚未打开替换页，日志记录 101 个入口对应的 307 枚在线候选原图全部就绪；Apple Music 社区款复测可见。Smartisan Icon 单测 198 项通过、2 项跳过。证据见 build/iconhub-apple-20261208/。未发布 OTA。

### 2026-12-08

#### 文件夹点击展开时多核并行投影预解（预读过期与大文件夹首开）

- **修改**：原冷启动首页文件夹预读仅覆盖首页首个文件夹前 4 个应用（上限 24 层）且 15s 后过期回收；在 X200s 上实测冷启等待 17s（预读失效）后首次点击打开 4 图标文件夹，落页帧（距点击约 263 ms）出现 `33.90 ms` 单帧长刺，其中 GL 线程同步执行了 24 次 `decodeFileDescriptor`（9.86 ms，含纹理上传与调度合计占 ~18.8 ms）。现于文件夹打开入口 `db.1.smali`（`j(g)`）在点击展开的瞬间触发 `ka.smali:prepareOpenChildLayers()`，收集当前打开文件夹首页最多 12 个静态应用（最多 96 层路径）交由 `IconIlluminationCompat.prepareOpeningFolderLayers(...)` 使用 2–4 线程后台并行解码，同时保留已命中的未过期预读位图避免重复解码，沿用原 15s 回收与图稿失效规则及 GL 线程消费所有权移交语义。
- **验证**：标准构建、签名通过（`build/launcher-signed.apk`，SHA-256 `c8a87ae587529180d502a1755f68d8da1e5b234efe3876fd47f1eb3be4d301f5`）。vivo X200s 覆盖安装后执行同条件 3 轮「冷启动 → 等待 17s 预读过期 → 首开 4 图标文件夹」`atrace` 对照（证据 `build/folder-perf-20261208/`）：GL 线程同步 `decodeFileDescriptor` 由修前 **24 次（9.86 ms）** 全部降至 **0 / 0 / 0 次（0.00 ms）**（后台 `FolderLayerDecode` 并行完成 24 / 24 / 20 次解码），单帧峰值 `onDrawFrame` 由 **33.90 ms** 降至 **18.84 / 24.93 / 22.33 ms**（中位降 **11.57 ms**，最佳降 **15.06 ms / -44.4%**）；展开后首屏截图（`x200s_opt_open.png`）全部 4 个图标与投影渲染正常，无崩溃。12 应用大文件夹及 X21A 低端机冷首开专项对照待后续补测。MEMORY.md 未改。

#### 桌面设置卡片与弹窗的圆角和投影

- 单板块的 12／20 宫格预览与下方列表共用 12dp 左右卡面边距。桌面主题、桌面翻页动画、应用图标、应用分身和隐私密码五项去掉额外图标外框。
- 在坚果 Pro 3 上对照原版系统设置的卡片投影，确认卡面按控件边界绘制，阴影跟随轮廓往外扩展。最终版本在浅色与深色共用卡面轮廓及绘制逻辑，保留设置页背景纹理。早期比对使用的 12 张卡面、按压态和阴影切图已退出构建，相关验证记录见 build/settings-stock-parity-20261208/。
- 首页图标尺寸复核。主题和翻页预览的画面填满原图，应用图标、应用分身和隐私密码素材有较多透明留白。三个入口按素材留白等比调整显示，继续使用同一图标槽和现有素材。标准构建及验签通过，X21A 覆盖安装后核对同一段列表的深浅色实屏及卡片中图标显示，截图留在 `build/settings-icon-size-20261208/`。其他设备本轮未测。
- 设置卡片、筛选浮层和共用弹窗统一使用 12dp 外圆角。卡面和投影共用轮廓，移除浅色卡片额外的纵向内缩和矩形裁剪，绘制分组投影时只向外侧边缘扩展。程序创建的卡片挂载后允许投影溢出，弹窗留透明边距容纳系统投影。修复应用图标列表在切回浅色时仍显示复用行深底的问题，行配色随列表状态更新。标准构建及验签通过，X21A 覆盖安装并核对 APK 哈希，核对了设置首页、搜索卡、筛选菜单和图标样式弹窗的深浅色切换，确认返回浅色后图标列表同步恢复，并检视默认图标框和桌面图标调整弹窗。图标设置卡底边抽样确认投影渐淡延伸约 28px。其余弹窗及其他设备未逐项实测，截图在 build/settings-surfaces-20261208/。

#### 多板块总览 Dock 被单板块标签避让加高

- 12 月 6 日引入的 Dock 标签安全区补偿经 Constants.initCellSize 应用于全部模式。总览隐藏 Dock 标签，仍按标签深度及导航区计算最小高度，导致总览 Dock 增高并挤占页面区。现复用原版 isSinglePageMode，仅向单板块模式应用自动安全区；多板块保留其模式的基础高度及既有手动调整。受控计算 8 项、状态栏 902 项及标签 73 项通过；标准构建和验签通过，产物版本为 1.6.1 / 49。截图设备未连接，底部灰带的来源及整屏效果仍待对应实机核对。

#### 暂存审查补齐主题缓存与冷启动交接

- 主题切换后的纹理回收原来调用了页面专用的 pn() 枚举 Dock，也尝试访问非公开字段及不存在的 getImageName()。现使用 Dock 实际的 Fo()，同时读取 Cell 的纹理键及图标节点的 getTextureName(0)。扫描未完成时跳过图标纹理回收，仅清理已确认的过渡模糊纹理。只有存在已确认使用中版本的同源组才清理旧版本。
- 冷启动预合成按本轮信号量实例判定结果归属，关闭和提交共用锁，避免旧线程在清理之后写入结果。补齐卸载模型测试夹具中的批量校验接口，并清理繁体资源行尾空格。
- 标准构建、签名和 16 KiB 对齐通过。检查成品只保留设置页使用的 400dpi／xxhdpi 背景纹理，繁体资源配置完整。主题纹理回收夹具覆盖 Dock 活动纹理、旧版本、未知纹理组和扫描不完整，卸载模型 188 项、设置与恢复 13131 项、状态栏 902 项和标签 73 项通过。本次审查包未覆盖安装到设备，更新后的主题切换及冷启动还需实机验证。

#### 桌面设置入口的按压反馈

- X200s 的 Dock「桌面设置」打开独立 ThemeChooserActivity。保留 Cell 按压和 Eb 整格启动阴影。固定计时会在应用窗口完成交接前提前消退。只在 Launcher.onStop 向场景事件队列排清理也会滞后，隐藏后的场景可能不再出帧。现在覆盖完成时把同一个释放事件交给 GLSurfaceView 的 GL 线程队列，直接使用原版 Eb.th 收尾并标记下一帧重绘。独立窗口走 Launcher.onStop，同进程设置浮层走进入动画落定，Launcher.onResume 保留原清理兜底。
- 标准构建、验签、X200s 覆盖安装及在机哈希一致。两次打开设置停留约 3 秒，分别按返回键和侧滑返回。GL 日志记录清理完成与桌面 onStop 相差不超过 1 ms，比桌面 onResume 早 3.16 秒和 2.78 秒。录屏保留打开前的按压效果，两次返回都未检出残留压暗，电话打开并返回也正常。其他 ROM、透明主题及同进程浮层未实机验证。证据见 build/settings-press-20261208/settings-covered-timing.log 和 settings-covered.mp4。

#### 在线候选图标与选图同步

- 替换图标页继续按需读取 IconHub 原图并校验 SHA-256。缓存缺失时使用当前发布摘要重取，加载中显示进度，失败提供点按重试，确认取到图稿才保存。Launcher 候选和从 IconHub 返回的两条选图入口共用保存方法，立即登记已校验图稿及对应组件。选图前启动的同步批次不能覆盖新选择；后续仍走原有 Provider 同步。Smartisan Icon 独立入口、接口和缓存结构无改动。
- 标准构建、验签、X200s 覆盖安装与在机哈希通过。快手原空白的机器人候选和其余 6 枚均显示；「搜索更多图标」进入 Smartisan Icon 并正常返回。X21A 从 Smartisan Icon 自身入口打开应用列表和在线图库，缩略图正常。选图交接夹具和目录发布夹具通过。小米微信主身及分身、同机双向改选实测待补。本轮截图与夹具位于 build/iconhub-choice-20261208/。

### 2026-12-07

#### 繁体中文支持（zh-rTW／zh-rHK）、桌面设置浅色／深色自适应与当日改动全链路回归

- **修改**：
  1. 原版主包 `resources.arsc` 已内置 `zh-rTW`，现为内嵌设置资源 `launcher/tools/maintained_settings_res/res/` 补齐完整的 `values-zh-rTW/` 与 `values-zh-rHK/`（含 `strings.xml`、`arrays.xml`、`author_homepage.xml`、`default_home_guidance.xml`、`developer_support.xml`，按繁体中文常用术语校准）；从坚果 Pro 3（`DT1902A`）原版 `SettingsSmartisan.apk` 提取 6 枚原版高清独立国旗素材（`152×152` `flag_china/germany/usa/france/korea/japan.png`）移植至 `setting_main.xml` 底部（`setting_language_bar`，`layout_weight="1"` 自适应任意分辨率宽度），新增「语言」子页（`showLanguagePage`：跟随系统／English／中文（简体）／中文（繁體），文字左右边距严格对齐 `@dimen/setting_item_text_left` `30dp` 与 `@dimen/setting_item_text_right` `25dp`），在 `MaintainedLauncherSettingsHost.settingsResources()` 中实时同步用户选定语言与 `updateConfiguration(...)`。
  2. 设置页深浅色共用原布局、文字字号和现有控件。系统 `uiMode` 改变时，由 `SettingsAppearance` 就地更新已存在的设置页、共享弹窗和筛选菜单。设置卡片和主题网格统一使用 12dp 圆角，两种模式共用布局尺寸和分组方式，并切换描边与背景色。浅色卡片底缘恢复渐淡阴影，应用于独立卡片和分组末行，分组中间只保留分隔线。阴影沿卡面同一条底边与圆角弧线逐层淡出，移除在卡面底部以水平裁切形成的断边。开关沿用原图和绘制几何。应用图标列表在 Adapter 绑定时补齐复用行配色，搜索框最后应用输入与提示色，保证滚动或搜索时新出现的行也跟随当前模式。设置子页两种模式统一使用 IconHub `NavBack` 的 20dp 细线箭头，保留 52×48dp 返回热区、原导航回调和无障碍描述。返回缓存首页时，行绑定原先会重新装上浅色底图，导致检查更新、设置默认桌面、关于我们变白；现在对应绑定入口直接应用当前卡片配色。「开始备份」沿用原按钮的可拉伸背景、尺寸与按压状态，仅在深色模式对原底图施加蓝灰色滤镜。关于我们 Logo 加入统一卡片，深色模式下压低 Power by 横线亮度。设置内图标搜索框、应用筛选浮层与共用设置弹窗改用相同的 12dp 圆角，保留弹窗按钮分区和现有按压状态。
  3. 同步微调 `setting_main.xml`：「检查更新」右侧补齐 `@drawable/setting_next` 箭头，与「屏幕刷新率设置」统一右侧蓝色字号、`44dp` 距右留白及垂直居中对齐（`gravity="center_vertical"` + `includeFontPadding="false"`）。
- **验证**：标准构建、签名通过（最新产物 `build/launcher-signed.apk`）。`aapt2 dump configurations` 确认内嵌 `maintained-settings-res.apk` 已包含 `zh-rCN / zh-rTW / zh-rHK`。X200s 全链路回归压测（冷启动 → 2 次文件夹开合 → 10 次跨远页快滑 → 打开电话返回 → 下滑搜索返回）：`LAUNCH_PAGE_READY=1291 ms`、并行预合成 `87/87` 命中、`GL mtrack` 维持 `45030 KiB` 零增长、同进程无崩溃／无看门狗误触发。vivo X200s 实屏验证（`build/dark-v2-20261207/`）已逐项核对：浅色新版 12／20 宫格预览（`v12_light_main_top.png`）、深色 12／20 宫格与 Dock 居中（`dark_v9_main_top.png`）、底部原版六国国旗栏（`v12_dark_bottom_flags.png`）、「语言」选择子页（`v12_dark_language_page.png`）、「关于我们」无边框深色 Logo 与统一卡片（`v12_dark_about_logo.png`）、「应用图标」放大镜着色与卡片同宽对齐（`dark_v11_app_icons.png`）、「检查更新／刷新率」间距对齐与多板块单卡（`dark_v9_main_bottom.png`），以及当时的深浅色外观（`light_v9_seamless.png`）。本次原地换色修订按标准流程另目录构建并验签，已核对成品 `ThemeChooserActivity` 的 `configChanges=uiMode` 与 X200s 安装包哈希。ADB 连续两轮切换验证设置首页锚点坐标、关于我们页以及应用图标搜索词和焦点均保留，应用图标筛选菜单持续打开且选项坐标一致，实屏截图确认双向换色。X200s 已恢复浅色并回桌面。深浅色细节复测用 X200s 逐页往返比对设置首页、主题、翻页动画、应用图标、状态栏、语言与关于我们，可见标签文本和坐标一致，应用图标列表实屏浅色漏底已消除。覆盖安装后曾在系统 ActivityThread 绑定应用时记录一次 Resources 空引用，完整流式覆盖安装和深浅色各重启一次均未新增崩溃。独立设置入口已验，桌面壁纸入口、内嵌设置浮层与其他 ROM 尚未实测。卡片修订在 X200s 上确认了关于我们返回前后三行颜色一致、Power by 横线降亮、备份按钮原浅色截图逐像素一致且切回浅色恢复、图标搜索与样式弹窗及筛选浮层可原地切换。验签并比对了安装包哈希，备份仅验证预览入口。浅色底缘修订已在 X200s 对照旧 NinePatch 与修订前后实屏，确认渐淡阴影恢复，并放大核对左右下角没有水平断边；深色预览卡片截图区域逐像素一致。修订包已在 X200s 覆盖安装并核对哈希。MEMORY.md 未改。

#### 桌面设置新增「高刷新率设置」系统跳转入口

- **修改**：桌面已默认通过 `preferredRefreshRate` 与 `Surface.setFrameRate` 请求同分辨率最高刷新率，国产 ROM 下的智能刷新率降频由系统策略接管。现于桌面设置「更多」卡片（`setting_main.xml`、`strings.xml` / `values-zh-rCN/strings.xml` 与 `MaintainedLauncherSettingsHost`）新增「高刷新率设置」行：右侧实时显示当前／最高刷新率（如 `120 Hz` 或 `60 / 120 Hz`），点击后优先尝试对应厂商系统刷新率子页（vivo／OPPO／一加／小米／魅族／荣耀等），被系统权限拦截或不存在时自动安全兜底到标准「显示与亮度」`Settings.ACTION_DISPLAY_SETTINGS` 并弹 Toast 引导。
- **验证**：标准构建、签名与 X200s 覆盖安装通过。实机核对设置页显示 `高刷新率设置 | 120 Hz >`（`build/refresh-entry-20261207/settings_refresh_row.png`）；X200s（Android 17 OriginOS）对私有子页 `ACTION_SCREEN_APPLICATION_REFRESH` 做了权限限制，点击后安全回落至系统「显示、亮度与护眼」（`com.android.settings/.Settings$DisplaySettingsActivity`，`build/refresh-entry-20261207/system_refresh_page.png`）并弹出提示，无崩溃。MEMORY.md 未改。

#### 主题切换后孤儿 GL 纹理与过渡模糊纹理回收

- **修改**：主题切换完成清理（`theme/t.1.smali` 释放 `pt[]` 与 `xt.clear()` 后）原漏删全屏过渡模糊纹理 `"t_blur_anim_background"`，且 `ga.smali` 交接新主题 `#raster:` 图标纹理时未删除 `Ea.tT` 中同 `baseKey` 的旧主题孤儿 `#raster:` 纹理。现新增 `IconRasterDiagnostics.pruneOrphanedThemeRasterTextures()` 并在 `theme/t.1.smali` 过渡结束点（GL 线程）调用：若存在 `"t_blur_anim_background"` 即刻释放，并扫描 `Ea.tT` 中同 `baseKey` 存在 `>=2` 个 `#raster:` 键的条目，仅删除当前任何桌面页及 Dock 均不再引用的旧键（触发 `Ea.ab` / `glDeleteTextures`）。
- **验证**：标准构建、签名与 X200s 覆盖安装通过。同进程（`pid=29448`）连续执行三段主题切换（格子 → 毛玻璃 → 经典黑 → 恢复格子）：三段分别回收孤儿 `#raster:` 纹理 `17 / 25 / 15` 张（合计 57 张），`totalEaKeys` 稳定在 `717 / 713 / 718`，`GL mtrack` 四次采样保持 **`45030 KiB (44.0 MiB)` 零增长**，无崩溃，恢复后首屏截图（`build/theme-gl-prune-20261207.png`）全部图标、阴影、动态时钟／日历／天气及文件夹渲染正常。MEMORY.md 未改。

#### 冷启动多核并行图标预合成与包状态批量校验

- **修改**：
  1. 冷启动 `Eb.oh()` 场景绑定阶段原由 GL 线程单线程串行执行全量静态图标解码、缩放与原版阴影合成（X200s 12 宫格 91 个顶层图标约占 1302 ms）。现于 `IconRasterDiagnostics` 新增短生命周期多核预合成器（`beginStartupParallelPrecompose` / `consumeStartupPrecomposed` / `endStartupParallelPrecompose`），在 `Eb.oh()` 入口启动 2–4 线程（受 36 张位图信号量预算约束，约 10 MiB 峰值），按 `(pageIndex, cellIndex)` 顺序（使用 `Constants.getSinglePageMode()` 对齐桌面页渲染模式）与 GL 线程并行预合成 CPU 侧最终图标位图；`e/s.smali` 优先消费预合成结果直接上传 GL 纹理，不改变页绑定顺序、不延迟远页、不新增磁盘缓存，`Eb.oh()` 结束即刻关闭线程池并回收未消费位图。
  2. 冷启动 `DatabaseHandler` 中 `LauncherModelRepository.reconcileStartupItems` 原逐个图标串行发起 `UserManager` / `PackageManager` Binder IPC（约 300 次，占 115–134 ms）。现于 `PackageStateRepository` 新增按用户批量快照 `visiblePackagesForUser` + `queryForStartupReconcile`，启动校验时每个用户仅批量查询一次可见启动包，命中直接判为 `PRESENT`，未命中仍完整回退原 `query()` 校验，保持卸载／停用／分身隔离语义不变。
- **验证**：标准构建、签名与 X200s 保留数据覆盖安装通过。同机 5 轮冷启动对照（对比修前 3 轮均值）：`reconcileStartupItems`（`LAUNCH_DB_PACKAGES_END → LAUNCH_DB_RECONCILE_BEGIN`）由 **115–134 ms** 降至 **8.4 ms**（`6–14 ms`，降 >110 ms）；`LAUNCH_DB_END` 稳态降至 **545–551 ms**；预合成稳态命中 `86–87/87`（`errors=0`），`LAUNCH_SCENE_BIND_END - LAUNCH_SCENE_BX_READY` 由 **1302 ms** 降至 **804.6 ms**；整机冷启动 `LAUNCH_PAGE_READY` 由 **2129 ms** 降至 **1535.2 ms**（稳态 1410–1525 ms，降约 **594 ms / -27.9%**）。冷启动后 12 次往返翻页同进程无崩溃／无 ANR，首页与第 2 页真机截图（`build/startup-parallel-20261207/`）渲染正常；另在 X200s 补抓 5s 文件夹展开＋关闭 `atrace`（`build/folder-close-20261207/`），确认展开 0 解码且关闭阶段实际 GL/CPU 耗时约 2.5 ms（总帧 10.79 ms 中 8.29 ms 为 `waitForBufferRelease`），本机关闭阶段无阻塞栈。20 宫格及其他机型冷启动收益待进一步覆测。MEMORY.md 未改。

#### 努比亚 MyOS 双开精准隔离与主题切换超时恢复看门狗

- **修改**：
  1. 在 `MaintainedLauncherSettingsHost.startActivityForUser` 中新增 `isZteMyOsDoubleAppDevice`（仅在探测到系统包 `com.zte.cn.doubleapp` 时启用，结果缓存，对三星／vivo／OPPO／小米／魅族／原生 Android 零影响）与 `tryZteMyOsDirectLaunch`：仅在 ZTE／努比亚 MyOS 上为启动 Intent 注入 `not_show_double_choose_dialog=true`（主身走干净 `context.startActivity`，分身先尝试 `startActivityAsUser(..., targetUser)`，异常时回退 `LauncherApps.startMainActivity`，绝不降级为主号启动）。
  2. 在 `MaintainedLauncherSettingsHost` 普通主题提交登记成功后新增两阶段主线程看门狗 `scheduleThemeTransitionWatchdog`：1.8s 时若 `t.bg()==true && t.Wf()==false`（系统返回桌面未消费 `SETTING` 请求），自动补调 `J.resumePendingSettingsTheme()`；若 6.3s 后仍停留在待处理或过渡未完成态，自动复用 `LauncherColdReloadCoordinator.beginThemeReload(appContext, false)` 安全恢复，避免用户在故障 ROM 上卡死只能重启。
- **验证**：标准构建、签名与 X200s 保留数据覆盖安装通过；X200s 上桌面冷启动就绪、点击 Dock 应用直接走 `LauncherApps.startMainActivity`（`launcher_apps_requested`，未触发 ZTE 分支）且返回同进程无崩溃。努比亚 Z80 实机 `u0`/`u999` 落点与故障 ROM 主题超时回退仍待对应真机复核。MEMORY.md 未改。

#### X200s 智能适配下连续翻页的长间隔

- 同一 1.6.1／49（含文件夹预读修复）、同进程与同 12 次往返手势，按原系统「高」→「智能适配」→原设置「高」对照。两轮「高」最长呈现间隔分别为 8.79／8.75 ms；智能适配有 10 次手势出现 25–33 ms 间隔，14 个至少 24 ms 的间隔都与 Launcher 缓冲等待重叠至少 8 ms。系统追踪记录 `fling` 选 90 Hz，并按 `UserSetting` 回到 60 Hz；两轮「高」的采样周期为约 120 Hz。各路线的截图落页一致。
- 1.5.8 代码没有目前的桌面 Surface／窗口刷新率请求；此前在同机留存的 1.5.8 两组真机追踪均为约 120 Hz，缺同机智能适配数据。此次测试保留用户布局，另外制作只可临时跳过桌面刷新率请求的隔离对照包。证据见 `build/intelligent-paging-20261207/`。
- 智能适配下用同一个隔离包进行「保留请求 → 跳过请求 → 保留请求」对照，各冷启动一次并完成 12 次相同往返滑动。三轮最大间隔分别为 33.31／33.33／33.31 ms，均有 12／12 次滑动出现 ≥24 ms 间隔。跳过时前台窗口无 `preferredRefreshRate`，系统仍按 `fling` 升至 90 Hz，回 60 Hz 的记录由 `UserSetting` 变为 `windowMinFps`。移除桌面请求没有改善该路线，保留现有实现。已恢复原系统「高」并回装原文件夹优化包，核对在机 SHA-256、桌面前台及诊断开关恢复。未验证完整 1.5.8 在智能适配下的表现，MEMORY.md 未改。
- **翻页动画纳秒级步进与翻页期光影 FBO 重绘门控**：将 `Eb.update()` 的帧差计时由毫秒级 `SystemClock.uptimeMillis()` 升级为纳秒级 `SystemClock.elapsedRealtimeNanos() / 1000000.0f`（保留 `100ms` 上限及原 `fx * 0.06f` 换算），消除 90／120 Hz 下的 1 ms 步进量化抖动；在 `Qa.run()` 更新光影方向向量后、调用 `rootNode.forceUpdateNeedDisplay()` 前检查 `PageView.hasPositivePageScrollProgress()`，翻页动画进行中暂缓触发整页 8 层投影 FBO 重绘。标准构建并保留数据覆盖安装 X200s（120 Hz）冷启动后执行 12 次往返滑动（594 帧，证据 `build/paging-nano-20261207/`）：同进程无崩溃，`latchBuffer` 间隔 `p50=8.32 ms / p95=8.61 ms / max=9.13 ms`，12 次单滑峰值 `8.49–9.13 ms`，活动期 GL `onDrawFrame` 耗时 `p50=0.59 ms / max=2.52 ms`。智能适配下的系统切频 `waitForBufferRelease` 仍由系统调度决定。MEMORY.md 未改。

#### 文件夹首开动画漏预读一个应用的投影

- X200s 标准 49 的追踪将首开分成两个阶段。预读有效时，落页前约 250 ms 的一帧仍有 6 次同步解码；缓存日志定位到文件夹内的联系人图标，原入口只取 3 个应用。沿用同一个异步预读入口及投影路径，覆盖 4 个应用，实际保留最多 24 张不同位图，维持原有效期与图稿失效规则。
- X200s 原生位图夹具验证了 24 层上限、未命中回退和单次移交。候选构建、签名、16 KiB 对齐、覆盖安装及在机摘要核对通过。受控日志确认 24 层准备完成，联系人 6 层全部命中。三个冷进程均正常展开并关闭；对应的落页帧各为 0 次同步解码。开始展开处仍有两轮记录到 8 次解码，桌面图层锁存间隔最大 8.77 ms；本轮仅证实消除指定区域的解码，整体首开提速及预读过期场景仍待验证。证据见 `build/folder-first-open-20261207/`。MEMORY.md 未改。
- **起始帧 8 次同步解码根因与修复**：核对 `fresh-a1/b1-open.atrace` 确认 8 次 `decodeFileDescriptor` 为 4 对（`inJustDecodeBounds` + 实解码）256×256／192×192 改进版应用图标 PNG。原因是冷启动后续 11 页将首页 4 个文件夹子应用挤出 `8 MiB` 的 `sSmartisanIconCache`，首次展开文件夹查询 `desktopTextureCacheKey`（`keyOnly=true`）时，`IMPROVED` 路径缺少与 `DEFAULT` 同等的元数据指纹短路，被迫重新解码 4 张 PNG 并逐像素哈希，随后仍直接命中 `Ea` 既有纹理。现于 `MaintainedLauncherSettingsHost.desktopSourceForItem`（`keyOnly=true`）补充 `improvedDesktopSourceFingerprint`（对已校验的 IconHub `digest` 与已落盘 `online_icon_cache_v4` 文件按路径／摘要／大小／mtime 生成指纹，跳过解码），并在 `IconBitmapDecoder.decodeFileNearTarget` 中以 24 字节 PNG IHDR 读取替代 `inJustDecodeBounds` 额外解码。标准构建、保留数据覆盖安装 X200s 后同条件 3 轮冷进程实测（`build/folder-first-open-20261207/fast-key-run/`）：三轮起始帧同步解码全部降至 **0 次 / 0.00 ms**（修前两轮 8 次 / 4.16 ms、4.07 ms），起始帧耗时由 19.88／19.63 ms 降至 **14.94／14.15／14.55 ms**，展开最大图层锁存间隔 **8.60–8.66 ms**，展开／关闭画面与修前逐像素对照一致。MEMORY.md 未改。

#### 1.6.1 版本与更新摘要

- 使用项目工具同步文本 Manifest、打包用二进制 Manifest 及设置页版本显示。构建号升至 49，以支持从构建 47 和已安装的构建 48 升级。README 汇总从已发布的构建 47 到本地构建 49 的用户可见变更。
- 标准构建通过，成品位于 `build/release-1.6.1-vc49/launcher-signed.apk`。核对最终 APK 为 1.6.1／49，内嵌设置资源显示 1.6.1，签名证书与 47 发布包一致，v1／v2／v3 签名和 16 KiB 对齐检查通过。与 X200s 已验证的 48 方影修复包相比，非签名载荷仅 Manifest 和内嵌设置资源变更。X200s 从 48 保留数据覆盖到同版本号诊断包，采集后回装标准 49，已核对在机 SHA-256 和桌面前台。在线 OTA 尚未验收。MEMORY.md 未改。

#### 冷启动天气两次感应投影的来源

- X200s 原 48 三次冷启动均由 GL 线程在场景绑定和页面就绪后分别生成同一天气入口的八层投影。以 49 独立诊断包记录两次调用栈、源 Alpha 及生成前 256×256 遮罩摘要。两次皆由 `composeActiveIconToBaseBounds` 正常提交，第一次来自初始化，第二次来自天气视图事件刷新。图稿尺寸均为 269×269，源 Alpha 和实际遮罩摘要均不同。第二次提交时旧缓存完整且没有强制重建。
- 保留按实际遮罩更新的现有行为。同键直接合并会让后一个图稿沿用前一状态的阴影。诊断只在隔离包，生产代码未改。X200s 回装标准 49 后冷启动并往返滑动六次，最长桌面图层呈现间隔 8.71 ms。证据见 `build/weather-projection-20261207/`。

#### 默认圆形应用图标补建出方形投影

- 正常渲染先处理默认图标圆形轮廓，再从最终图稿生成投影。缺层补建绕过了图稿准备，圆框模式下合成器会误把原始方形位图当作准备好的图稿；正式版 1.5.8 的补建分支也有这个问题。补建现复用正常静态图标的图源解析、图稿准备和合成，继续由现有后台队列处理。投影缓存仍使用同一个键，待该图标正常生成时按 Alpha 签名替换旧层。
- X200s 原生位图与投影缓存隔离测试通过 24 项，复现旧路径的方形 Alpha，同键 8 层均替换且逐像素等于新生成结果。跟随应用轮廓的设置也通过。标准构建、v1／v2／v3 签名、16 KiB 对齐、覆盖安装和在机 SHA-256 核对通过。新包在实屏同页复查「墨水屏刷新测试」，方影消失，图标中央区域与用户原截图逐像素一致。
- X200s 冷启动后按同一路线左翻三页、右翻返回，各六次输入的最长图层呈现间隔为旧包 8.62 ms、修复包 8.70 ms；修复包另一次冷启动执行 20 次往返滑动，最长 8.52 ms。本轮样本未复现偶发远页掉帧，未验证相对 1.5.8 的整体流畅度。证据见 `build/default-projection-recovery-20261207/`。MEMORY.md 未改。

### 2026-12-06

#### 恢复与撤销时同一应用被附加成重复图标

- X200s 隔离 SQLite 复核旧档三条应用记录。普通恢复按目标用户和入口保留主号与一枚分身，备份后新增应用只保留一次。补充反例中，撤销快照使用组件短名，当前记录使用同一路径的完整类名。旧实现关闭归档去重时也退回原始字符串比较，把当前主号及分身当成新装应用。
- 恢复、撤销和失败回滚共用应用身份判断。撤销和回滚继续按快照写入原记录、原组件文本和原位置，追加时忽略已有同一身份的当前副本，并保留真正新增的应用。用户资料、快捷方式及归档格式沿用原规则。
- 修前新增负控在真实 Android SQLite 复现，修后 108 项资料测试、17 项待安装及 3 项重启检查通过。撤销记录保护 85 项和恢复检查点 144 项通过。48 候选构建、签名、16 KiB 对齐及 X200s 保留数据覆盖安装完成，在机哈希一致，APK 非签名载荷仅 `classes2.dex` 变化。X200s 正常打开「桌面备份与恢复」，只读核对上次备份与撤销状态，未发起恢复或撤销。小米现场旧档以及主号、分身的实际启动仍待对应设备验证。证据 `build/restore-dedup-20261206/`。MEMORY.md 未改。

#### 平板竖屏 Dock 文字与系统手势区重叠

- 1600×1920／280 dpi 模拟器报告底部导航区 56 px，旧包的 Dock 文字落在该区域并接近屏幕底边。Dock 高度沿视口高度缩放，桌面文字按宽度定字号，宽屏上的图标与标签需要更多竖直空间。仅当原 Dock 容不下内容及导航区时，沿用原高度入口增加所需空间。文字深度与常规桌面标签共用现有的图标边缘及间距公式。
- 启动优先复用同尺寸的已测底部 Insets，未取得测量时使用系统窗口指标或当前导航模式的系统尺寸。挂载后的实际空间仍超过 Dock 容量时，复用现有的一次安全区重载。相同视口离开时的临时 0 值不覆盖已测底部空间。对照 clean 的 Dock 高度及导航字段、maintained 的 Dock 布局入口。当前缺原始 APK。
- 48 候选通过构建、签名、16 KiB 对齐，902 项状态栏计算及 73 项标签检查通过。X200s 保留数据安装、哈希核对及 Dock 设置入口通过，修前／修后 Dock 内容区最大通道差 2。1600×1920 与 800×1280 模拟器的无遮挡截图中，Dock 标签底缘分别为 y1854、y1216，均高于导航区起点（对应场景采样 y1864、y1248）。1600×1920 点击桌面设置成功，800×1280 一次安全区重载后到达页面就绪。多次切换模拟尺寸期间遇到系统及 Pixel Launcher 无响应，暂切锤子桌面为模拟器默认 HOME 后完成实测，已恢复原默认 HOME、分辨率及密度。真平板及高负载重载仍待验。证据 `build/dock-safe-area-20261206/`。MEMORY.md 未改。

#### 平板竖屏展开文件夹缺少左侧图标

- 模拟器使用同一三图标文件夹，800×1280 可显示三个，1600×1920 时缩略图仍显示三个，展开画面仅显示两个，内容整体偏左。当前改窄文件夹页宽后，原 `N.r()` 仍以左边距加半页宽确定普通单页的中心，与已居中的书柜及裁剪范围不一致。对照 clean 原版同一计算，并参考 maintained 的单页中心入口。仅让文件夹布局对象的页面横向中心对齐窗口，继续沿用原布局、裁剪和触摸节点。原 APK 当前不在工作区。
- 48 候选通过构建、签名与 16 KiB 对齐，非签名载荷仅 `classes.dex` 有变化。模拟器 1600×1920／280 dpi 与 800×1280／160 dpi 下三图标对齐，1600×1920 能点击原先被裁掉的设置。模拟器尺寸与密度已恢复，保留测试文件夹。X200s 保留数据覆盖安装并核对哈希，两轮打开、点外关闭通过，关闭后比对内容区逐像素一致。
- X200s 修前在预读有效与过期条件各测两轮，均能正常开、关，最长桌面缓冲锁存间隔 9.24 ms。预读过期后首开最长 GL 回调 21.27 ms，后续同进程打开为 9.76 ms，样本不足以关闭文件夹性能项。模拟器另见底部设置文字与手势条重叠，未纳入本次文件夹修复。真实平板、横屏和多页文件夹仍待验。证据 `build/x200s-folder-20261206/`。MEMORY.md 未改。

#### 冷启动天气投影与首次翻页

- X200s 48 候选五轮经典蓝 12 宫格冷启动均在场景绑定期间由 GL 线程生成天气投影。投影模糊每处理一行或一列都会分配三组工作数组，全透明行也做卷积。现沿用原模糊公式，跳过全透明行列，每次模糊仅分配一组工作数组并逐行复用。投影文件、缓存身份和加载顺序不变。原版 APK 不在工作区，对照 clean 原生成入口和已有原生 Alpha 对照约束。
- X200s ART 960 组 Alpha 与旧实现逐字节一致，八轮交替的 256px 投影计算中位 3.64→2.21 ms。候选构建、签名、16 KiB 对齐和保留数据安装通过，在机哈希一致，APK 非签名载荷仅 `classes2.dex` 变化。两包各五个有效冷进程，页面就绪中位 2221→2198 ms，属于小样本差异，整体冷启动改善未证实。冷启动后相同路线各六次滑动，最长桌面图层间隔 8.45→8.43 ms。四处落页截图内容区最大通道差 2，未见错页或图标缺失；未复现用户偶发的远页卡顿。候选留机，证据 `build/x200s-startup-20261206/`。MEMORY.md 未改。

#### 返回桌面后快速点击与首次右滑

- X200s 同一路线从电话返回后点信息。旧包有两次 DOWN／UP 完整送达桌面，距首次点击约 453／475 ms，均未启动信息。当前、clean 原版与 maintained 都保留了全局 500 ms 启动防连点。Launcher 每次进入前台时重置该时间戳，同一前台期间沿用原防连点。
- 48 候选构建、签名、16 KiB 对齐、保留数据安装和在机哈希通过。修后有 4 次在 500 ms 内收到完整触摸，间隔 411～473 ms，信息均打开。早于系统输入交接的 4 次仍未打开，追踪均无 Launcher DOWN。快捷桌面修前、修后各四次，额外等待 0／40 ms 的右滑均未送达桌面，120／240 ms 均正常打开。该部分属于本机系统输入交接，未改手势识别。证据 `build/x200s-home-touch-20261206/`。MEMORY.md 未改。

#### 打开应用后格子残留按压阴影

- 真我 ColorOS 17 录像中可见应用打开、返回和翻页后仍有深色格子。对照当前和 clean 原版发现，`Eb` 在提交启动任务前直接清除格子的按压位，延迟执行的 `X.si()` 因此可能跳过原释放流程。启动交接现在先让原 Cell 动画走完释放并更新该格子，再清理触摸按压标记及提交启动。保留应用启动时单独叠加的过渡阴影。
- 1.6.0-T／48 集成候选通过构建、签名、16 KiB 对齐和保留数据安装，X200s 在机哈希一致。模拟器设置、文件管理各打开并返回两次，四个格子稳定画面与打开前逐像素一致。X200s 电话、信息重复打开及返回后未见深色格子残留。X200s 快速返回再点信息三次，仅一次打开，未打开的两次也未留下按压阴影。极早输入交接仍待处理。模拟器和 X200s 旧包均缺同现象的可比复现，真我故障 ROM 待验证。证据 `build/realme-press-audit-20261206/`。

### 2026-12-04

#### 普通触摸诊断开销与 maintained 同机对照

- 原版和 maintained 都按需绘制，现版额外的 `QuickDesktopGestureDiagnostics` 默认在按下／抬手时格式化并写日志，按下还反射读取编辑状态。改为仅 `log.tag.QuickDesktopGesture=DEBUG` 时执行详细诊断，普通 MOVE 不读取日志开关。手势分发、动画和光影未改。
- 48 候选标准构建、签名、对齐及 X200s 保留数据安装通过。修前／修后各 24 次同路线热态滑动均收到 24 个 DOWN／UP。桌面缓冲锁存间隔 p95 为 9.11／9.03 ms，最大 10.23／10.84 ms，未测出明确体感差异。修后默认日志 0 条，临时 DEBUG 能正常记录并已恢复。证据 `build/paging-compare-20261204/`。
- X200s 同机并存测试 maintained 1.5.1-r12。发布包与现安装桌面有两个重复 Provider authority，仅在测试副本调整对应标识与引用并重新签名，保留翻页实现。maintained 24 次热态滑动均收到完整 DOWN／UP，往返截图确认发生换页。该组桌面缓冲锁存间隔 p95 9.46 ms、最大 34.55 ms，超过 20 ms 共 13 次，布局及图标负载与现版不同。现版冷启动后的三次滑动最大 9.83 ms。maintained 冷启动再次出现要求设置默认桌面的提示，该轮排除。显式从系统设置切回的早期输入样本两包各收到两次滑动中的一次，只用作窗口交接线索。测试结束回到现版，默认 HOME 和原数据保留，maintained 测试副本并存。MEMORY.md 未更新。

#### 快速连翻时的快捷桌面首页判定

- X200s 120 Hz 下缩短手势间隔，44 次快滑均正确落到相邻页。基线 trace 中有帧的整数页码已是 0，原版拖动／落页进度仍大于 0，旧快捷桌面发布状态会把这些帧当作首页。对应原版 `Eb.Dh()` 的左侧入口仍会检查滚动进度。当前渲染器沿用 `PageScrollAnimation` 已写入 `PageView` 的进度，首页候选在仍偏离首页时不发布为可打开，保留原页码算法、拖动和动画。记录实际发布值供和进度对照。
- 工作区快照探针、渲染调用顺序和正向进度条件检查通过。最终 48 候选经标准构建、签名和 16 KiB 对齐核验，与上轮 APK 的非签名载荷仅两个 DEX 有变化。保留数据安装至 X200s，44 次快滑均落到预期页。逐帧核对时，旧包 31 个“整数页码是 0、实际仍偏离首页”的样本会发布为首页，最终包对应 35 个样本均未发布为可用首页。首页停稳后右滑正常打开快捷桌面，返回键关闭，采集开关已恢复。活动期间桌面缓冲最长锁存间隔约 10.60→10.23 ms，未复现每到新页就顿，不能确认整体掉帧改善。证据 `build/page-motion-20261204/`。

### 2026-12-03

#### 48 集成候选的 OTA 手动检查

- X200s 未连接。X21A 保留数据安装 48 集成候选，核对在机 SHA-256 44aab141…。实际从桌面设置点击「检查更新」，线上发布接口同期返回 47，设备弹窗显示当前已是最新版本及本机 1.6.0-T (48)，设置入口未出现更新红点。本轮覆盖本机高于线上版本的真实检查。更高发布版本下载、错误包重新下载及自动失败恢复仍待专门实机验收。回装 X21A 测试前的原 48 并核对哈希，默认 HOME 为锤子桌面。证据 `build/vc48-ota-20261203/`。未改产品源码、线上发布或 MEMORY.md。

#### X200s 首页到末页首次及重复使用

- 当前 APK 为 48 集成候选 SHA-256 44aab141…，系统刷新率「高」120，未见 Android Studio 虚拟屏。改变现场前保存了在末页的截图、Launcher 进程日志和 62 帧呈现历史；其中两个约 16.6 ms 间隔，缺故障当时输入和 GL 追踪，无法锁定用户刚才的卡顿帧。旧进程日志可见个别应用的投影纹理曾重复刷新，缺同帧对应。
- 同机同 APK 的热进程、冷进程各做 30 次近全程滑动，热态最大 8.67 ms，首轮冷态只有第一下 16.65 ms，其余最大 8.67 ms。该 16.65 ms 间隔与缓冲等待重叠约 5.92 ms，不能认定为唯一根因。随后二次冷重载完成首页→第 12 页→首页→第 12 页共 33 次，截图核对两次到达同一末页（含 Play 商店），每次最大间隔 8.38–9.03 ms，追踪的刷新周期均约 8.33 ms。ADB 注入未复现首遍远页连续卡顿。该 16.65 ms 窗口内可见 Launcher GL 三次入队（距窗口起点约 1.56、3.35、9.24 ms），SurfaceFlinger 仍锁存桌面缓冲且全屏 present fence 维持约 8.33 ms。可排除该时段渲染线程整段停产或面板降频，当前追踪未取得逐缓冲 GPU fence 归因。未清缓存、改系统设置、源码或 APK。证据 `build/x200s-full-route-20261203/`。
- 用户补充体感为每个新页面进入时顿一下，是否依赖冷启动未知。用同包、同 120 Hz 设置采真实手指一轮，用户当轮未感觉卡顿。6 次 DOWN 窗口中独立出现 16.64／16.63／25.00 ms 三个间隔，未见每页均有长间隔；间隔与缓冲等待重叠约 6.83／6.83／7.16 ms，不能归为单一根因。随后从系统设置返回按相同首页↔末页路线 22 次，单次最大 8.36–8.64 ms。同包热、冷、返回三个对照未复现逐页都顿。ADB 前置短历史只能确认三个约 16.6 ms 间隔，没有故障时的逐帧输入与渲染关联。证据 `build/x200s-manual-new-page-20261203/`。未改程序、APK 或系统配置。
- 复核手指测试的三个图层统计间隔。两个约 16.6 ms 缺口内各锁存一个新的桌面缓冲（5679、5742），约 25.0 ms 缺口内锁存两个（5805、5806）；每个中间缓冲都有桌面图层 FenceMerger 合成记录，整屏 present fence 仍约每 8.33 ms 完成。将图层 latency 长间隔直接记作面板掉帧不成立；本次未验证具体屏幕像素运动是否均匀，也没有观察到对应的桌面停止提交、系统停止锁存或面板降频。证据 `build/x200s-manual-new-page-20261203/fence-continuity.txt`。未改产品源码。
- 优化普通翻页的输入路径。快捷桌面未参与或接管的 MOVE 直接交回原触摸流程，省去宿主和偏好读取，保留 DOWN、指针与结束事件原逻辑。对照原版反编译确认翻页期间 `PageScrollAnimation` 会将页面父节点归零，改由动画推进自身位置。新增默认关闭的 trace 计数器，分别观测页面父节点、拖动进度和松手后的落页进度。真实合成与动作状态仍需按同一帧对应。
- X200s 保持高刷新率，同路线冷进程下旧包和行为候选各翻 33 次，桌面图层最大呈现间隔分别是 8.74 ms、8.59 ms，未复现逐页卡顿，差异不足以认定性能提升。行为候选实机核对首页右滑打开快捷桌面、返回键关闭，工作区快照探针通过。最终包为 1.6.0-T / 48，签名、对齐和保留数据安装通过。最终包桌面就绪后从首页连续翻到第 12 页，11 次均落到预期页，最大图层呈现间隔 8.59 ms，337 个落页进度样本覆盖全部滑动。最终包冷启动追踪中途打开主题页，该轮不用于帧时对照。采集开关已恢复，证据 `build/page-motion-20261203/`。偶发逐页卡顿仍待同帧证据，保留原动画时钟和翻页策略。

### 2026-12-02

#### 主应用启动对照与连续翻页分配

- Z80 原厂 MiFavor 对当前用户使用 Context.startActivity，对分身使用 LauncherApps.startMainActivity。Z80 日志中同一 LauncherApps 调用已指定分身用户，但 MyOS 将第三方请求转给系统选择器。用现有启动入口增加关闭默认的当前用户对照，仅处理明确组件的 MAIN／LAUNCHER，使用 log.tag.LauncherPrimaryRoute=DEBUG 开启。明确启动异常时回到既有路径。小米与 Z80 共用该入口，未改分身失败处理。X21A 两种设置下点击录音机均进入同一应用，系统日志未捕获分支标记，小米／Z80 直开仍待验。
- 对照 clean 原版页码算法及 maintained 启动参考。快捷桌面状态每帧调用原页码算法，原算法每次分配临时坐标。渲染器现在给同一算法传入自身复用的临时坐标，继续按原几何和规则发布。实际坐标由 SceneNode 覆盖写入。未恢复先前撤回的预加载或帧调度方案。快照状态 10022 项及抓帧顺序 4 项通过。主原版 APK 未找到。
- 1.6.0-T／48 全工作区候选通过标准构建、签名与 16 KiB 对齐，X21A 保留数据覆盖安装通过。热态各 24 次滑动，含首尾边缘手势。旧包最长 33.67 ms，超过 25 ms 的呈现间隔 19 个。全量候选最长 83.49 ms，超过 25 ms 共 20 个，四处落页桌面内容截图像素一致。全量包包括既有未提交改动，结果只作为整包验证。证据 `build/profile-paging-20261202/`。MEMORY.md 未改。

- 基于 X21A 在机包制作仅改 classes.dex 的翻页隔离包，保留原配置及其他实现。24 次滑动超过 25 ms 的呈现间隔为 14 个，最长 166.71 ms 出现在安装后第一轮，第二轮最长 33.60 ms。四处落页内容截图逐像素一致。样本无法证明连翻卡顿改善，长间隔仍需用输入与 GL／系统缓冲同一追踪定位。已保留数据回装 X21A 测试前版本，回拉 APK SHA-256 一致。

#### X200s 连续翻页与系统刷新率对照

- 同一 Android 17 X200s、在机 vc48 SHA-256 74ba94ed…、同一 Launcher PID 6077。Android Studio 虚拟显示关闭后，混合路线仍复现。随后从首页只左右翻普通宫格，用 input/gfx/view 轻量追踪按 Launcher 收到的 DOWN 划窗，SurfaceFlinger 呈现时间用同一追踪的 present fence 对齐。智能适配 12 次均出现约 25–33 ms 间隔。25 个 ≥24 ms 的间隔均与 waitForBufferRelease 重叠至少 8 ms，典型 33 ms 间隔重叠约 25–29 ms。该组每次手势的系统刷新周期均出现约 60→90→60 Hz 的变化。
- 通过普通系统设置临时选择「高」，同路线同进程 12 次最大呈现间隔范围 8.35–8.46 ms，未见 ≥24 ms 间隔，追踪呈现周期约 120 Hz。已恢复「智能适配」并核对设置值；恢复后 6 次有 4 次重新出现约 33 ms 间隔。截图核对高刷新率与智能路线落页一致。支持连续翻页长间隔受本机系统选频及缓冲交接影响，未验证可用的应用内选频修复。未改产品源码、APK 或 MEMORY.md。证据 `build/continuous-page-trace-20261202/`。

#### X200s 48 集成候选的主题与恢复验收

- 在 X200s 保留数据从 11 月 29 日主题候选覆盖到 12 月 2 日集成包，核对在机 SHA-256 44aab141…。从桌面设置正常点「设定」，格子→经典黑→格子两次均录到原翻转动画和正确终态。系统壁纸同步对应主题各记录一次。Launcher 始终为 PID 14484。返回后文件管理可打开，原格子主题恢复，集成包留机。测试仅覆盖 vivo 普通主题正常路径，努比亚／ColorOS 故障与回退分支仍无实机证据。
- 通过系统文件选择器读入 11 月 27 日备份，恢复预览显示格式 2、20 宫格、11 个桌面板块、1 个文件夹及 92 个应用。退出预览保留 11 月 27 日 18:39 的旧撤销记录及现有布局。X200s 隔离 Android SQLite 的资料恢复探针 102 项通过；独立 Android 恢复日志／工作线程／中断重启与快照探针共 112 项通过。资料身份和包状态使用夹具，实际故障机旧档恢复和真布局写入／撤销仍待验。证据 `build/vc48-integration-20261202/`。MEMORY.md 未改。
- 同一集成包按用户授权实际恢复并撤销。11 月 27 日归档的经典黑、20 宫格和 Dock 正常显示，日志核验 93 项，其中保留归档外的去哪儿旅行 1 项，缺失应用、未解析分身和快捷方式均为 0。该归档没有命中重复记录。撤销后日志核验 94 项，首页回到恢复前的格子主题、12 宫格和原 Dock 图标，备份页面显示「暂无可撤销内容」，原备份列表保留。两次均通过实际重载回 HOME。小米已有重复微信旧档及两个实例的实屏身份仍待验证。本次截图与日志在 `build/vc48-integration-20261202/`。

### 2026-11-29

#### 普通主题提交成功判定与返回桌面

- 努比亚反馈设定后无动画、重启桌面才生效。当前设置宿主与 v1.5.8 均把原主题管理器选中目标视为成功，后续登记 SETTING 异常仍返回成功。现以登记完成作为分发成功条件，登记失败复用原有待处理消息；已登记但写配置抛出异常时仅补写配置。返回任务保留原 100 ms，使用主线程队列；带自定义退出动画的启动抛出异常时重试一次普通启动。未增加按机型强制重启。
- 48 工作区候选构建及签名通过，提交阶段五种模拟结果、投影交接 44 项及壁纸 49 项检查通过。X200s 覆盖安装成功，从当前格子主题经桌面设置进入主题列表后设备断开，未执行设定或验证动画；缺努比亚故障机同次操作的输入、窗口、GL 或 ANR 证据。渲染已启动后停滞仍待定位。证据 `build/nubia-theme-handoff-20261129/`。

#### 桌面首翻同步投影生成

- 普通静态应用图稿在 GL 回调中提交独立位图快照，复用现有投影恢复队列。按原投影键只保留最新待处理工件，显式写入、单图标和包级失效取消对应排队项。工作线程沿用原八层生成、校验及写盘，完成后复用原 GL 纹理刷新。天气、日历及文件夹的原生产路径继续使用原入口。
- 完整工作区包构建、签名通过，X200s 拒绝该包覆盖安装。在原在机 48 上只替换投影链路的实现制作隔离对照包，签名、16 KiB 对齐、保留数据安装及在机哈希通过。三个有效冷进程，各连续左翻三页、右翻返回，再完整重复，共 36 次。三次首滑最长呈现间隔为 16.64／16.63／8.41 ms，其余 33 次为 8.35–9.40 ms。候选与原包目标页内容一致，候选重复访问的三页及首页内容区逐像素一致。日志确认主微信和分身的两组重建从 GL 线程移到后台线程，纹理仍由 GL 线程刷新。样本中未见原有 24–33 ms 首滑间隔，仍有偶发少一帧。
- 次日复核主页文件夹两次打开、用 HOME 关闭和返回首页正常。当前在机为隔离对照包。文件夹首开纹理上传优化与跨设备验证未覆盖。证据 `build/projection-first-swipe/`。MEMORY.md 未改。

#### 首页右滑快捷桌面与返回窗口时序

- X200s 沿用隔离投影包。首页稳定后从内容区右滑 12／12，第二页回首页后紧接右滑 12／12，冷启动出现页面就绪标记后 2／2，另一次缺标记未计。稳定首页手势从 DOWN 到 PopupWindow 创建为 55–90 ms。内容区约 300 px 的快速短滑可打开，约 300 px／425 ms 和 140 px／190 ms 会回落。距左边缘 10 或 50 px 的四次右滑未打开。
- 从系统设置按 HOME 返回后立即或附加 40 ms 发起右滑，0／4；附加 100–650 ms 的八次均打开。补采样确认前一组失败的 DOWN 未分发给 Launcher，后一路线 DOWN 到达且打开。这是返回过程的输入交接窗口，尚未复现首页已稳定且收到完整长滑仍不开。分别保留常规翻页残余帧间隔与快捷桌面截图开销的定位。证据 `build/x200s-quick-right-20261129/`。产品代码、在机 APK、MEMORY.md 未改。

#### 返回桌面后立即点击另一个应用

- X200s 隔离投影包，从系统设置分别按 HOME 和从底部上滑回桌面，随即点击首页文件管理。两组脚本附加等待 0／40 ms 的四次均未打开，100／200／400／800 ms 的八次均打开。失败样本的 DOWN 只分发给系统监听通道，Launcher 没有收到。成功样本中 Launcher 收到 DOWN 到系统收到文件管理启动请求约 9–12 ms。一次上滑失败样本中系统已经锁存 Launcher 子 Surface 缓冲，再发出的 DOWN 仍未分发给 Launcher，同一追踪中，失败 DOWN 为 613004.545519 s，系统在 613004.546460 s 开始更新输入窗口，613004.546964 s 才向桌面发送 FOCUS，相隔约 1.45 ms。缓冲锁存本身不证明窗口可触摸或已经可见。
- 快捷桌面在同一返回窗口内的漏开有相同输入分发证据。对照 clean 原版保留的 Launcher → J 生命周期及 RootView 普通点击路径，当前快捷桌面入口也要先收到原始 DOWN。当前 HOME 键样本的 Activity 恢复区间约 9–12 ms，最早失败点击发生在恢复结束之后。1.5.8 留档代码对照包也观测到四次极早点击未到 Launcher。旧版只有安装后的一批早期样本，不能比较两版可点击的最早边界。已回装投影修复对照包并核对哈希。未修改源码和 MEMORY.md。证据 `build/x200s-home-touch-20261129/`。

### 2026-11-28

#### X200s 冷重载后首次翻页

- X200s 在机 48 哈希与阴影缓存修复包一致。经典蓝、12 宫格、动态天气与日历开启，三次有效独立进程均等到页面就绪。两轮邻页首翻与再次翻入的最长呈现间隔均约 8.4 ms。连续翻三页的一轮首翻分别为 24.98、8.64、8.48 ms，相同路线再次翻入为 8.45、16.69、8.49 ms。复核输入时间后，24.98 ms 间隔最晚结束于 548820.652 s，早于首个 ACTION_DOWN（548820.731 s）。该窗口包含触摸前的呈现，不能据此判定首滑掉帧或版本退化。
- 连续路线首页首翻的最长 Launcher GL 绘制跨度为 15.17 ms，再次翻入为 11.69 ms。普通包追踪缺少投影解码和纹理上传的独立分段，因此未归因。中间一次冷进程缺页面就绪标记，排除该轮。未改代码、在机版本或布局。证据 `build/x200s-first-page-20261128/`，MEMORY.md 未改。
- 同一 X200s 保留数据对照 v1.5.8 留档包。安装包仅调整清单的安装版本号至 48，逐项核对代码与资源和留档包一致。页面就绪后，邻页首翻／再次翻入的最长呈现间隔为 8.45／8.57 ms，连续三页首翻为 16.74／8.58／8.45 ms，再次翻入为 8.46／8.47／8.43 ms。旧版连续路线首翻也偶发跨两个刷新周期，本次未复现现版样本的 24.98 ms 间隔。旧版同一首翻的 GL 绘制跨度最高 19.47 ms，现有样本无法定位版本差异的原因。测试结束已回装原在机 48，核对 APK 哈希及桌面可用。证据 `build/x200s-v158-page-ab-20261128/`。

- X200s 当前 48 冷重载后，用户手指实滑确认首次卡、再次顺。按 Launcher 收到的真实 DOWN 对齐，首个手势起始 280 ms 内最长 GL onDrawFrame 为 28.65 ms，下一手势为 7.49 ms。两次滑向相反，后续连续翻页也有长帧。该记录定位到渲染阶段，尚缺单帧内各操作耗时。证据 `build/x200s-first-page-20261128/manual.atrace`。

- 用原在机 48 制作临时诊断包，除主 DEX 的计时插桩外沿用原包内容。在 X200s 的 ADB 冷重载对照中，同一邻页再次翻入的一帧耗时 28.51 ms，其中显示缓冲归还等待 24.18 ms，GL 线程在该段处于睡眠，该帧无 Bitmap 上传或像素读取标记。该现象也发生在热页。用户此前实滑首翻的 28.65 ms 只测得 6.80 ms 缓冲获取耗时，剩余耗时尚未归因。用户本轮反馈两次滑动均顺，回执到达时原包已回装，未将该反馈与某个诊断帧配对。已核对回装包哈希和桌面焦点，产品代码无改动。证据 `build/fp48/auto.atrace`。

- X200s 以 115 ms ADB 滑动对照。以输入事件的单调时钟时间戳筛选 SurfaceFlinger 呈现，修正前一轮脚本时钟混用。原包三次首翻最大 8.43／33.28／8.66 ms，回装后三次为 8.37／24.95／8.39 ms。按 VSync 合并渲染请求候选两次有效首翻为 33.30／16.64 ms，另一次缺页面就绪标记。候选既未消除长间隔，也出现额外约 16.7 ms 间隔，已撤回。
- 同一路线的材质计时包复现 24.96 ms 呈现间隔，并采到同一首滑内 43.50 ms 的 GL 帧。该帧中 GL 线程先后完成两个微信实例各八层投影的位图生成和 PNG 写入，随后才出现六次材质文件解码和短纹理上传。对齐显示 fence 发现原包复现时显示仍按约 8.32 ms 推进，桌面未赶上中间两个刷新周期。同步投影生产是已定位的一条首翻长帧路径，再次翻页曾单独观察到缓冲区归还等待。两个临时包均已撤，核对在机原包哈希。产品源码和 MEMORY.md 未改。证据 `build/fp48/`。

#### X21A 首次翻页与再次翻页对照

- X21A Android 9、毛玻璃主题、12 宫格、同一邻页，原在机 47 和当前 48 各两次独立冷启动。47 两轮首翻的 SurfaceFlinger 最长呈现间隔分别为 33.38／33.31 ms，再次翻入为 33.40／17.04 ms。48 两轮首翻为 16.90／16.82 ms，再次翻入为 33.41／33.36 ms。两版首次与再次翻入的目标页正文区域逐像素一致。48 在此路线未复现只发生在首翻的卡顿，仍有偶发漏过一个刷新周期的帧。普通包追踪里的 GL 绘制跨度最长约 18～27 ms，未取得具体纹理解码／上传的分段证据。
- 使用保留数据覆盖安装，X21A 留在 48，核对在机哈希与 `launcher-vc48-shadow-cache-refresh.apk` 一致。未改产品代码，MEMORY.md 未改。证据 `build/x21a-first-page-20261128/`。

### 2026-11-27

#### 同图稿的主页与 Dock 感应投影深浅

- X200s 原在机 48 的冷重载日志确认系统设置与桌面设置图稿摘要相同，图稿与最终纹理均为 224×224／287×287，且静态阴影模式、颜色及半径相同。原始偏重状态的桌面设置、日历和天气在关闭感应光影后明显变浅。重新开启并重载后，原偏重状态没有重现。
- 按原版对照隔离 Dock 专用投影长度系数。将其设为主页系数的候选已标准构建、签名、对齐并在 X200s 安装。同一姿态对照中，两个齿轮外缘投影强度差约 0.42 灰阶，改前改后基本一致。撤回这一项，恢复测试前的源码、构建交付路径和在机 APK。回装原包及进入系统便签再返回后，仍维持重载后的轻影状态。需要在偏重状态保留进程时采集光照、投影材质和绘制目标，才能继续定位。证据 `build/icon-shadow-compare-20261127/`，MEMORY.md 未改。
- 确认运行中重写投影遮罩会复用原磁盘路径，而 `Ea` 的纹理查找命中时不读文件。动态天气／日历和应用图稿生成可更新磁盘，显存可能继续保留旧轮廓直到进程重载。复用缺层恢复的场景事件及原纹理释放接口，整组八层写完后释放目标的旧纹理，再请求页面重绘。对同一路径的待处理事件合并，保留文件夹共享投影的原刷新归属。未改变光照参数、投影长度或图稿。
- 缓存事件受控检查 8 项、阴影选择与缓存 58 项、主题状态 24 项和图标契约通过。最终 48 构建、签名、16 KiB 对齐与 X200s 保留数据覆盖安装通过。在机 APK 与产物哈希一致，较测试前 APK 的非签名载荷只有 `classes2.dex` 变化。天气、微信在同一 Launcher 进程中记录到旧投影纹理刷新，首页及 Dock 可见。用户在修复包安装前已确认当前阴影正常，原截图的偏重状态仍缺独立复现与同帧归因。证据 `build/icon-shadow-cache-refresh-20261127/`，MEMORY.md 未改。

#### 构建号 48、应用直开和备份恢复的用户身份

- 现有新旧应用图标共用 `LauncherApps.startMainActivity`。只把实际桌面主入口交给该 API，入口失效时只在目标用户下唯一可用入口明确的情况下替换；保留其他 Intent 的原启动语义。分身搜索 URI 始终保留资料身份，序列号缺失、失效或指向当前用户时停止启动，避免改开主应用。厂商确认窗在兼容启动路径的实际行为待真机验证。
- 恢复时统一旧主用户 `-1` 与 `0` 的比较及包状态查询。备份保留正数用户身份，即使暂时不具备读取该用户资料的条件。读取旧档时，曾被错误标记为主应用的正数用户记录仍经过分身匹配，匹配不明时跳过该档案记录并保留在机项。跨设备回退存在多个合格目标时跳过，避免凭顺序选账号。同包不同用户及不同组件仍有独立身份。
- 确认备份后新增且已入桌面数据库的应用会被预览计入保留项，恢复时补到布局末尾，必要时复用空页面槽。确认为已卸载的归档应用保留待安装记录。没有目标分身时，恢复桌面不会替系统创建分身。归档本身已有重复记录、旧档与在机应用入口组件变更以及用户身份读取受 ROM 限制的情况仍需独立验收。
- `build.bat` 构建通过，APK 版本、同证书签名及 16 KiB 对齐已核验。恢复检查点 144 项、撤销保护 85 项、恢复工作线程 122 项通过。已扩充新装应用、重复恢复及微信类同包双用户用例并编译探针。ADB 离线，Android SQLite 实跑、微信双账号与厂商弹窗仍待实测。测试包位于 `build/version48-restore-audit/launcher-vc48-signed.apk`。MEMORY.md 未改。
- 追加修复普通应用图标重复。恢复预览、导入与缺失应用补回沿用目标用户和入口组件判定。分身映射后重复的归档记录保留第一处位置，在机保留项也合并重复。仅在目标用户下系统确认唯一且已启用的入口时采用现入口，用户不同、多有效入口及独立快捷方式保留。普通恢复可通过重新备份并恢复现有布局清理重复，撤销和失败回滚沿用原归档写入语义。
- 去重候选仍为构建号 48，`build/restore-dedup-vc48/launcher-vc48-restore-dedup.apk`。构建、签名、对齐通过。应用身份受控检查 10 项，检查点、撤销保护和恢复工作线程共 351 项通过。新增的同一文件夹双开重复、当前位置保留及回滚测试已编译，ADB 无在线设备，Android SQLite 探针和小米双开真机未运行。
- 小米反馈普通应用仍出现系统「启动应用」确认，选择后两个微信入口可能进入同一实例。现有分身桌面入口在 `LauncherApps` 失败后会再走反射启动，搜索 URI 也有同类回退，旧加密页分身快捷方式允许回退到主用户。分身主入口统一走明确用户的系统桌面接口，失败由现有启动失败提示接管；加密页校验资料序列号，分身快捷方式禁止回退主用户。普通主用户保留启动兼容，并记录系统桌面接口请求、失败及普通启动回退。只有确认新入口且不同于原入口才尝试一次替换。系统直接显示的确认仍由 ROM 决定。
- 构建 48 的启动修复包 `build/profile-launch-vc48/launcher-vc48-profile-launch.apk` 通过构建、签名和对齐，包含上面的恢复去重修复。X200s 同签名覆盖安装，以真实桌面图标分别打开分身微信、主微信、系统便签，系统前台确认为 `u999`、`u0`、`u0`，三次均记录 `launcher_apps_requested` 且无普通回退。证据为同目录 `x200s-launch-identity.log`。小米确认窗的触发路径及该设备实际双开结果待小米设备抓取同一日志和系统前台。MEMORY.md 未改。

#### 手势返回桌面时感应投影的重复重绘

- 用户报告在其他应用中倾斜，返回桌面时投影闪一下。对照 `v1.5.8`、10-09 前的 1.5.8 构建与 clean 原版参考，确认当前每次重新注册后的首个光照样本会进入 `restoreShadowLux`。在已有光照且差异不超过 10 lux 时，即使天气修正后的实际投影透明度没有变化，也会额外标记整场景并申请绘制。该调用行为已证实，是否为用户实屏闪烁的唯一原因待验。
- 沿用 `Ra` 原光照流程，只在已有光照样本且应用恢复后透明度完全一致时跳过额外的场景失效与绘制请求。仍确认该样本已消费。保留首次有效初始化、天气导致透明度变化、超过死区的光照过渡、姿态更新及 EGL 投影纹理恢复。原 APK 缺失，clean 原版 `Ra.V` 的 `SU.z` 字段写入语义一致。
- 直接执行生产 Smali 分支的离线检查 60 项通过，旧版 30 项同值恢复均有冗余重绘。更新既有恢复探针的断言。ADB 无可用真机，手持倾斜回桌面、首次姿态交付及首张可见画面仍待验。证据 `build/shadow-home-return-20261127/`。MEMORY.md 未改。
- 使用 `build.bat` 构建独立测试包 `launcher-vc47-shadow-return-test.apk`，版本为 1.6.0-T（47）。签名与 16 KiB 对齐校验通过，与构建前的 APK 相比，仅 `classes.dex` 的有效载荷变化。

### 2026-11-26

#### 应用直开免系统跳转拦截与三星 Fold5／全分辨率文件夹自适应

- **根因**：
  1. **打开应用弹出「总是允许 [取消] [打开]」及双开微信弹窗**：`MaintainedLauncherSettingsHost.startActivityForUser` 此前对所有主用户应用（旧图标 `userId = -1`、新安装或普通应用 `userId = 0`，即 `userId <= 0`）均直接调用 `context.startActivity(intent, options)`，未走 `LauncherApps.startMainActivity`，且 `Intent` 携带 `com.smartisanos.userId`、`com.smartisanos.doppelganger.had_choose`、`intent_extra_for_flip_animation` 等内部 Extra。在三星 One UI 国行、ColorOS、HyperOS、OriginOS 上，普通 `Context.startActivity` 会被系统当作第三方应用内跨应用拉起或触发双开选择器拦截；同时搜索页（`launchSearchEntry`、`launchSearchUriTarget`）与加密页解锁启动（`startPasswordTarget`）在 `userId <= 0` 分支也直接走了 `activity.startActivity`，长按快捷方式 `d/j.smali` 还硬编码了 `if (userId != 10) userId = 0`，导致 ColorOS/HyperOS 的 `userId = 999` 等双开应用快捷方式被重置为主身。
  2. **三星 Fold5 展开文件夹图标被压成 4px 横线且标题丢失无法改名**：Fold5 内屏（`1812 × 2176`，`sw >= 432dp`）命中 `2340x1080` 资源档（`page_view_margin_top_folder = 645`），而 `LayoutPropertyAdapter` 强制对 `_folder` 全字段按 `scaleX = 1812 / 1080 = 1.6778` 放大，导致上下边距被放大为 `1082.17 × 2 = 2164.33 px`，`Constants.initCellSize(8)` 算出的 3 行总高仅剩 `2176 - 2164.33 = 11.67 px`（单行 `cell_height = 4.0 px`），离屏 `FolderPage` 将图标网格压成水平细线；同时书柜与标题间距按 `scaleX` 放大后标题中心落到 `Y = -336.4 px`（屏幕上方外侧），而 `FolderSceneMetrics.resolve` 仅在 `titleCenterY > 0` 时纳入标题包围盒，导致标题被裁剪且无法点击触发 `EditTitleDialog`。此外 `StatusBarHeightCompat.applyDockHeight` 将 `_folder` 原为 `0` 的 `dock_height` 误改为非零，且 `FolderPageView` 的静态节点与 `cellCamera_just_for_open_camera` 在折叠屏内外屏切换时未按新分辨率重建。
- **修改**：
  1. 在 `MaintainedLauncherSettingsHost.startActivityForUser` 中，对所有外部应用（无论旧应用 `userId = -1`、新安装应用 `userId = 0` 还是双开/工作资料应用 `userId > 0`）统一优先通过 `LauncherApps.startMainActivity(component, targetUser, sourceBounds, options)` 由 `system_server` 以明确 `UserHandle` 直接启动；若应用更新后入口别名变化，则通过 `LauncherApps.getActivityList(targetPackage, targetUser)` 解析当前有效 `ComponentName` 启动并刷新主用户组件缓存；仅对桌面内部 Activity 保留 `context.startActivity`，极端非 Launcher Intent 回退时剥离锤子私有 Extra。同步将 `launchSearchEntry`、`launchSearchUriTarget`、`startPasswordTarget` 统一收敛到 `startActivityForUser`，并将 `d/j.smali` 的 `userId != 10` 限制改为 `if-gez`（保留所有正数双开/多用户 `userId`）。
  2. 在 `LayoutPropertyAdapter` 中将 `_folder` 缩放系数改为 `Math.min(scaleX, scaleY)`，并在 `normalizeFolderGeometry` 中按书柜内部网格高度占比（`1052 / 1356`）围绕当前 `window_height` 居中反推 `page_view_margin_top` 与 `page_view_margin_bottom`、归零 `_folder.dock_height`、清理 `FolderPageView`（`t.1.smali`）静态缓存节点；在 `Constants.initCellSize(8)` 与 `FolderPage`（`a.1.smali`）中以 `folder_bookcase_width` 为基准计算文件夹列宽与居中裁剪框 `TI.x`，并校验 `cellCamera_just_for_open_camera` 宽高；在 `FolderSceneMetrics` 中用 `!Float.isNaN(titleCenterY)` 纳管负坐标标题并在 `t.1.smali` 绑定 `sceneMetrics` 后立即执行 `fitBackgroundToViewport()`；在 `StatusBarHeightCompat` 中跳过 `original <= 0f` 的 `dock_height` 并在折叠屏物理尺寸变化时触发重新适配。
- **验证**：`build\launcher-signed.apk` 标准构建、签名与 `aapt2 dump badging` 校验通过；`status_bar_height` 902 项测试与 `folder_timing` 位置消费回归测试全部通过。三星 Fold5 真机内外屏切换及跨 ROM 双开应用直开待真机实测确认。`MEMORY.md` 未改。

#### P10 竖屏及 IconHub 退出牵连桌面

- ADB 平板为 P10（Masstel Tab10），Android 7.0／API 24、ARM 32 位，物理分辨率 800×1280、210 dpi，原在机 vc47 摘要与发布包一致。实时 `ActivityManager` 两次记录 IconHub 退出后按稳定 Provider 依赖终止桌面，随后系统重新拉起 HOME。原进程均已达 `LAUNCH_PAGE_READY`（约 6 秒）。厂商 `vtservice` 缺 `libvtmal.so` 的重复崩溃属独立系统日志。较早的 IconHub native tombstone 指向系统 Binder，当前每次 IconHub 退出的内部原因尚未确认。
- 复用 `IconHubSource`，将探测、目录和偏好调用、原图读取改走非稳定 Provider 客户端，释放后由现有失败处理接管。保留签名校验、目录协议、原图大小限制、待同步手选及缓存的既有规则。原版 APK 未找到，clean 与 maintained 无此跨应用 Provider。
- 该设备已观察到布局视口 800×1280，普通桌面和展开文件夹走各自现有资源适配。用户图片为另一宽高比且覆盖了跨应用确认框，暂不能从静帧判断图标卡在翻面，还是稳定状态的几何错位。包含 `ActivityManager` 原始证据的本地目录 `build/p10-portrait-20261126/`。MEMORY.md 未改。

### 2026-11-22

#### X200s 冷启动首页节点归因

- 复用已有五份 X200s vc46 经典蓝／12 宫格诊断记录。首页工厂中位 338 ms，天气 75 ms、日历 50 ms，两者逐轮合计中位 128 ms，五轮均为首页最慢两项且主阶段为 `CELL_CONTENT_CREATE`。这是节点总耗时，尚不能拆成素材解码、合成、投影和上传的独立耗时。
- 场景绑定结束后的完成回调从排队到派发中位 154 ms，派发到页面就绪中位 1 ms。当前与 clean／raw 同用原引擎的 100 ms 完成任务参数。保留就绪时序，不能从这段数据推出可安全删除的等待。原版 APK 缺失，maintained 保留原引擎接口但没有可直接替换的渲染路径。
- 复查 11-06 的旧 ART 采样，动态图标缓存帧合成累计约 42.8 ms GL 线程 CPU，其中约 36.7 ms 落在同步投影生成，旧 PNG 压缩约 20.8 ms 已包含其内。当前输出已改用索引 PNG，缓存保留同 Alpha 复用；X200s 保留日志缺启动区间，暂时无法确认当前包仍会同步重写投影。下一次只判断天气／日历是否在页面就绪前重新生成投影，再检查可复用条件。未改生产代码或设备状态，未重新构建或冷启动。原日志校验和与分段结果 `build/x200s-startup-home-owner-20261122/`。MEMORY.md 未改。

#### OTA 自动检查失败后的调度恢复

- 旧实现发出请求就按已成功计算，断网、超时或 HTTP 错误会推迟 24 小时。当前沿用已有检查入口与 Handler，成功结果维持 24 小时间隔，未成功的请求 15 分钟后再尝试。旧版记录只有尝试时间，首次按重试间隔处理；手动检查仍可立即发起。
- 关闭桌面联网时停排，重新开启后按剩余时间恢复。应用结果前核对联网世代和请求顺序，避免关闭前或较早请求的结果覆盖当前状态。可安装版本或既有无发布结果按成功处理，无法校验的版本信息保留上次红点并等待重试。原版 APK 不在当前工作区，clean 和 maintained 无对应移植调度。
- 生产调度受控验证复现旧版等 24 小时，并覆盖修复后的启动延迟、失败重试、成功周期、旧请求、开关联网及旧时间戳。X200s 保留线上 vc47，在机摘要和默认 HOME 已核对；候选真实联网重试和红点实屏待验。证据 `build/ota-auto-check-20261122/`。MEMORY.md 未改。
- 既有联网门禁、下载失败恢复 7 项和直连下载 6 项通过。标准构建、原证书 v1／v2／v3 和 16 KiB 对齐通过，非签名内容相较上一候选仅 `classes2.dex` 变化。候选单独归档，原发布包保留。

#### OTA 更新包校验失败后的重试

- 系统下载记录为成功、但本地 APK 缺失或 SHA-256 校验失败时，旧版保留成功任务。再次检查同一版本仍提供「安装」，无法在正常入口重新下载。原版 APK 缺失，clean 和 maintained 参考中无这套移植 OTA 回调。
- 摘要校验仍在后台运行，回到主线程后核对当前系统下载 ID。只清理校验失败且仍匹配的记录、系统任务和安装通知；系统任务清理失败也释放本地记录。旧验证结果不能取消后发任务或启动旧安装，直连下载校验方式继续沿用现有实现。
- 旧版复现「校验失败后仍提供安装」。提取生产方法受控验证 7 项，通过错误摘要、文件缺失、缺摘要、服务清理异常、正常安装回调、过期失败和过期成功；既有直连下载 6 项通过。X200s 在机已为线上 vc47，APK 摘要和默认 HOME 核实，未改设备数据。真实下载故障、恢复及重试实屏待在可复现环境验收。证据 `build/ota-retry-20261122/`。MEMORY.md 未改。
- 标准构建、原证书 v1／v2／v3 及 16 KiB 对齐通过；相对线上 vc47 仅 `classes2.dex` 变化，包含上一轮的目标构建号显示。候选单独归档，原发布产物和在机版本保留。

#### vc47 OTA 测试包

- 线上 OTA 发布信息为 `1.6.0-T / 46`。保留测试版名，将文本及二进制 Manifest 的 versionCode 升到 47，设置页版本名仍与 APK 一致，README 同步当前候选。
- 标准构建、最终 APK 包名与版本、原 OTA 证书、v1／v2／v3 签名和 16 KiB 对齐通过。与 X200s 上一轮验证的候选比较，排除签名后仅二进制 Manifest 的 versionCode 字节改变。签名包及更新说明见 `build/ota-vc47/`，X200s 保留在机 vc46，46→47 在线升级待发布后验收。MEMORY.md 未改。
- 发布后在获准测试的 X21A／Android 9 从桌面设置手动检查、下载到 vivo 系统安装器，完成 vc46→vc47 覆盖安装。在机 APK SHA-256 与线上及发布归档一致。发现更新后红点出现，升级后消失，手动复查显示 `1.6.0-T (47)` 已是最新。默认 HOME、回到同一板块后的图标和布局、主题及 Dock 正常；两张对照图的桌面板块差异限于顶边一行。未观察到新增 Launcher 崩溃。自动检查、下载失败重试及 X200s 对应试验仍待验。证据 `build/x21a-vc47-ota-20261122/`。
- 实测发现更新提示的目标只显示版本名，导致 `1.6.0-T` 的连续构建只能从更新说明判断目标构建。复用既有中英文提示，目标也显示构建号，名称缺失继续用 `vc` 形式。受控执行三组生产格式逻辑，中英文两条提示的占位参数核对通过。标准构建、原证书及 16 KiB 对齐通过，排除签名后仅 `classes2.dex` 变化。候选独立归档，仓库原发布产物及 X21A 在机 vc47 保留，新的弹窗格式尚无真机截图。

#### X200s 新固件的智能刷新率基线

- 核对在机 vc46 候选哈希，系统「屏幕刷新率」仍为智能适配，固件构建 261110164958，`vivo-services.jar` 哈希已不同于旧 RMS 审计样本。未观察到 HiHz 进程或服务。RMS 请求列表仍受系统诊断开关限制，不能从进程缺席排除全部残留请求。
- 一次临时触摸设备的横向翻页真实改变页面。Perfetto 记录 `reason:touch` 主动选择 90 Hz，活动模式计数 60→90→60 Hz；Launcher 主 Surface 的 62 个呈现时间戳，中位间隔约 11.095 ms。实时文本采样的匹配式未取到数值，结论来自 Perfetto 模式计数和独立 SurfaceFlinger 呈现历史。已返回原首页并移除临时触摸设备。
- 当前固件仍未在该桌面翻页路径升到 120 Hz。RMS 清单不可读且协议样本版本已变，保留既有准入条件。未发 RMS 请求，未改设置、代码、APK 或 MEMORY.md。功耗、长时温控及其他路径另验。证据 `build/x200s-vc46-refresh-baseline-20261122/`。

#### X200s vc46 普通主题往返内存趋势

- 复用当前在机哈希一致的签名候选，在经典蓝启动页连续完成经典蓝→经典黑→经典蓝四轮，最后在原首页观察约 110 秒。合计约 4 分 22 秒，8 次壁纸同步，12 个采样点。全过程同一 Launcher PID，实屏截图中设置图标、文件夹与主题背景正常，未见该进程崩溃。经典蓝已恢复，未改代码、APK、布局或系统设置。
- GL mtrack 从 335456 KiB 升至首次返回经典蓝的 487896 KiB。四次返回同一主题为 487896–491696 KiB，极差约 3.7 MiB。最后两次首页空闲采样持平在 388592 KiB，相比第 4 次切换完成回落约 100 MiB，仍比起点高约 52 MiB。同期 PSS 从 820375 KiB 回落到 612226 KiB，EGL mtrack 保持 45030 KiB。记录仅用于该设备的短时趋势，剩余高水位归属、其他主题及小时级运行仍待验。证据 `build/x200s-vc46-theme-memory-20261122/`。MEMORY.md 未改。
- 归因补验仅受控重启 Launcher 进程，沿同一签名包、原经典蓝和首页做一次黑蓝往返。进程 GPU 从 444096 KiB 升至 580080 KiB，最后回落至 477808 KiB；相对新进程起点的增量 33712 KiB 与 GL mtrack 的增量一致。六个快照中 SurfaceFlinger 归属于 Launcher 的窗口缓冲均为 8 个，合计 113752 KiB；EGL mtrack 一直为 45030 KiB。窗口缓冲未随增量增长，剩余范围已缩到进程 GL 分配，仍缺内部纹理和驱动保留的同轮明细。本次单轮残余约 33 MiB，不能用作前一轮约 52 MiB 的精确分项。现有候选和经典蓝保留，未改生产代码。证据 `build/x200s-vc46-theme-buffer-audit-20261122/`。

#### X200s vc46 内存整理与在线图标磁盘清理

- 检查在机 Launcher 进程退出历史和可用内存。当前历史未记录系统低内存杀掉 Launcher，检查时设备可用约 7.5 GiB。系统把默认 HOME 进程归为前台等级，拒绝注入 `BACKGROUND`；改注入受控 `RUNNING_LOW`，同进程从系统设置返回后首页抽查、文件夹打开及点外侧关闭均正常。
- 确定缺陷：图标下载后的磁盘整理排在位图队列里。遇到内存整理暂停预加载、队列拒绝或淘汰时，标为已排队的清理可能一直不能释放标记。迁回已有目录线程，保持原磁盘上限和一分钟节流，正常、失败和队列拒绝均释放标记。旧代码受控基线在暂停渲染场景失败，候选通过暂停、合并、节流、拒绝和失败后重试的验证。原 Launcher APK 缺失，`clean_launcher` 及 maintained 无同名移植缓存管理实现。
- 标准构建、签名、16 KiB 对齐、图标合同及在机哈希通过。候选相对上一包仅 `classes2.dex` 变化，已在 X200s 覆盖安装和通过上述受控返回测试。真实 LMK、长时间内存趋势及真实磁盘超限仍未验。证据 `build/x200s-vc46-memory-trim-20261122/`。MEMORY.md 未改。

#### X200s vc46 主题切换遇到控制中心及侧边栏缺失

- X200s 当前签名候选从经典蓝提交经典黑后下拉系统控制中心，确认系统面板获得焦点。录屏可见面板背后的桌面仍在变化，收起后经典黑主页、天气、文件夹和 Dock 正常，回到同一 Launcher PID。随后恢复经典蓝。
- 两次切换均出现原版侧边栏 Provider 缺失异常。原版 APK 当前缺失，已核对 `clean_launcher` 中保留的 `e/s.a(Context,String,Bundle)` 调用和 maintained 参考。仅为既有调用增加 Provider 存在检查，缺失时沿用原空结果，有 Provider 则继续原调用。未改主题请求、动画和资源所有权。
- 新候选标准构建、签名、16 KiB 对齐及 X200s 在机哈希一致，非签名内容相对上一候选仅 `classes.dex` 变化。真机同一进程完成经典蓝→经典黑→经典蓝，两次系统壁纸同步均成功，未再观察到该 Provider 异常或 Launcher 崩溃。经典蓝已恢复，候选留机。已安装原版侧边栏的设备、透明和毛玻璃混合场景仍需独立验收。证据 `build/x200s-vc46-theme-control-center-20261122/`。MEMORY.md 未改。

#### X200s vc46 重启后首次最近任务

- 核对在机签名候选哈希，完整重启后由用户正常解锁和执行第一次实际底部上滑停留。锁屏阶段 HOME 解析指向 vivo，解锁后自动回到锤子桌面且默认 HOME 正常。用户确认首次手势无法打开最近任务，恢复前未记录 vivo `RecentsActivity` 启动，桌面进程仍在。
- 使用当前候选中的「桌面设置 → 更多 → 开启最近任务」，确认 vivo `RecentsActivity` 实际打开；返回后用户以相同手势重新打开，系统事件再次记录该 Activity 恢复。默认 HOME 保持锤子桌面，维持同一 Launcher PID。既有入口可恢复当次开机的手势，首次故障仍未修复。
- 首次解锁有 Launcher 启动、获得焦点及 `USER_PRESENT` 记录。Perfetto 环形缓冲未保留首解锁和首次手势的精确交接帧，本轮未录屏；首解锁中间画面及首次手势在 vivo 内部被丢弃的位置仍待验。未改生产代码、APK、默认桌面设置和 MEMORY.md。证据 `build/x200s-vc46-reboot-recents-20261122/`。
- 复核当前固件 261110164958，vivo 桌面 17.0.0.404 和最近任务插件 17.0.0.214 的在机 APK 哈希均不同于历史样本。用 Apktool 对照当前包，插件初始化仍没有已确认的无条件第三方 HOME 补发，持有 Overview 接口时仍按宿主类别与插件标志的差异异步重算。无显示 Activity 仍只有窗口、方向与动画收尾用途，未发现它能同步 HOME。首次故障仍缺 vivo 运行时内部日志，现有系统状态只能支持厂商排查候选。已整理含本版复现及恢复证据的厂商反馈草稿，未外发。证据 `build/x200s-vc46-recents-ota-audit-20261122/`。

#### X200s vc46 解锁时的桌面交接

- 核对当前签名 APK 在机哈希。桌面前台锁屏后由用户在 X200s 上手动解锁，同轮采集 Perfetto、Launcher 解锁日志和左侧桌面局部录像。默认 HOME 保持，回到同一 Launcher PID，随后用 Dock 进入桌面设置并返回成功，未见本次进程崩溃。
- 以系统 `keyguardGoingAway` 起点计算，桌面图层约 64 ms 已有有效缓冲，约 80 ms 开始可见，并与锁屏图层重叠约 283 ms。局部录像在桌面出现后有系统淡入和图标过渡，未见白闪、黑帧或仅剩壁纸的画面。熄屏期间黑屏属于锁屏动作。录屏未保留设备原始时间戳，毫秒数来自系统跟踪。
- 当前 `FOCUS_DEFAULT` 路径获得窗口焦点后只提交原版动画一次，约 4 ms 开始，收到真实 `USER_PRESENT` 后未重播，最终有完成回调。仅覆盖当前签名候选、当前主题与一次暖进程手动解锁。重启后首解锁的中间画面、其他主题及中断仍待验。未改生产代码、APK、系统设置及 MEMORY.md。证据 `build/x200s-vc46-unlock-20261122/`。

#### X200s vc46 最近任务退出转场

- 复用在机哈希一致的签名候选，手势模式下用临时触摸设备从桌面上滑停留进入 vivo `RecentsActivity`，再底部上滑返回。系统设置作为最近任务测试卡片，录屏仅保留中央区域。进入和返回均成功，全程同一 Launcher PID，临时输入设备已移除。此项属于当前已解锁会话的注入手势样本，未覆盖重启后首次手势。
- 裁剪录像中央未发现黑帧，退出时看到卡片退场后短暂只剩蓝色壁纸，随后才出现图标。录像使用 H.264 裸流，转封装后的帧序号可用于核对画面顺序，不能据此换算持续时间。相邻验证首次因 Android 17 图层转储包含外层封装而无法解析，修正解析后采到 25 个快照。退场期间最后一次有 vivo 最近任务可见区域的快照仍未看到桌面 `SurfaceView(BLAST)`，下一次快照已采到桌面有效缓冲和可见区域。快照与录像分属不同轮次，采样未捕获精确交接帧。
- 同次 Perfetto 和裁剪录像再次复现空档。vivo 最近任务退出模糊事件后，系统 Shell 开始 HOME 转场，随后 Launcher 主线程收到 `activityResume`。从该回调开始到 SurfaceFlinger 首个有效桌面缓冲约 22.9 ms，到桌面图层可见约 39.5 ms；缓冲已有、桌面尚不可见的约 16.6 ms 内，系统最近任务图层仍可见。下一次状态切换同时看到最近任务层退出、桌面层出现。录像裸流未保留原始 PTS，未用帧数换算空档长度，也未将合成器可见事件当作面板精确呈现。
- 本次证据将主要等待定位在 vivo 最近任务到 HOME 的系统交接。当前只观察到短暂的 Launcher 恢复及缓冲提交，尚未发现可删的应用侧阻塞。保留原 HOME 链路，未改生产代码、APK、默认桌面或系统设置。证据 `build/x200s-vc46-recents-20261122/`。MEMORY.md 未改。

### 2026-11-21

#### Smartisan Icon 重新启用与手选保护

- 手选资源暂时不可读时，桌面曾在绘制阶段将手选写回自动。选回「改进版」也会通过全局样式对账和旧的一次性迁移重置手选。现在缺图仍按既有顺序回退显示，保留手选记录。选回「改进版」时保留已有逐应用选择。显式切向默认样式或第三方图标包的原有规则继续适用。
- 标准构建、签名、16 KiB 对齐、图标合同静态检查及 X200s 在机 APK 哈希通过。相比上一候选，非签名内容仅 `classes2.dex` 有变化。
- X200s 实测仅执行一次停用和重新启用。停用时微信图标回退，重新启用后设置页可选回「改进版」，但当时系统日志记录无法取得 IconHub Provider，未发生目录同步。手动打开一次 Smartisan Icon 再回桌面后，原 Launcher PID 完成同步，首页和文件夹缩略图发生刷新。配套应用恢复默认启用，桌面保留改进版设置。证据 `build/x200s-vc46-iconhub-preserve-20261121/`。
- 增加主动应用「改进版」时的连接恢复入口：目录解析失败后在后台检查 Provider 是否可达。若已恢复，使用原同步队列再尝试一次。若仍不可达，且应用图标设置仍在前台，提示用户打开经过签名校验的 Smartisan Icon。选择「稍后」保留已选样式。后台例行同步沿用原行为。
- 新候选已在 X200s 覆盖安装。停用、重新启用并应用改进版后显示提示，点击「打开」进入配套应用，返回桌面时原 Launcher PID 收到目录并刷新首页设置图标。配套应用可达后再次应用改进版，设置保持改进版且未显示恢复提示。签名、16 KiB 对齐、在机哈希及图标合同通过，未见本次 Launcher 进程崩溃。证据 `build/x200s-vc46-iconhub-recovery-20261121/`。
- 同一款式更新摘要时，如果新 PNG 暂时缺失或校验失败，保留该 sourceId 已校验的旧图，直到新图通过校验。目录明确撤销时立即停用该来源。相同图稿可能由其他有效来源引用，在全部图稿的可用结果确认后再删除失去引用的旧图。提取生产同步循环做 7 项受控验证，覆盖更新失败与恢复、首次缺图、撤销、共享摘要、处理顺序和缓存命中。标准构建、签名、16 KiB 对齐和图标合同检查通过。X200s 覆盖安装后，在机哈希一致，桌面正常进入首页并同步现有目录。证据 `build/x200s-vc46-iconhub-catalog-20261121/`。
- 重装后的手选恢复沿用已签名的 IconHub Provider。v4 查询无法区分「没有偏好」和「主动清除」。v5 补写由 IconHub 在偏好写入锁内判断，仅补齐缺失组件，保留现有选择、主动清除和适用的包级偏好。Launcher 记录一次成功同步的共享手选，确认安装时间变化后才补写。同一次安装、覆盖升级和 v4 路径继续正常同步。已有本地待发送的选择优先。
- 两端候选在 X200s 覆盖安装，安装时间未变、在机 APK 哈希一致、回桌面同步当前目录正常。IconHub Gradle 构建和单测通过，共 167 项、2 项跳过，其中新增 4 项通过。Launcher 标准构建、签名、16 KiB 对齐、图标合同和 8 项重装逻辑受控验证通过。证据 `build/x200s-vc46-iconhub-reinstall-20261121/`。
- 待验收：自动接通仍取决于 ROM 是否允许访问 Provider。首次重装前需有旧安装的成功同步记录。实际卸载会移除配套应用本地数据，X200s 本轮只做覆盖安装，卸载重装与正式目录换图、撤销和恢复仍须隔离验收。MEMORY.md 未改。

#### 桌面联网关闭后的下载取消与天气门禁

- 系统下载的清理原先会受重新开启联网影响，清理任务可能跳过旧下载。现在关闭操作清理旧的运行、等待和暂停下载，保留重新开启后新建的任务。联网关闭状态启动时也清理遗留下载。
- 天气刷新、城市网络查询和更新直连下载按发起时的联网状态区分任务。关闭后旧任务不能在重开时继续请求或提交结果。更新直连取消后先关闭流再清理未通过校验的文件。天气页的「立即刷新」在离线时复用主题和 OTA 的提示。
- Launcher 构建、签名、16 KiB 对齐、图标合同和在机哈希通过。受控调用生产联网门禁及直连下载代码，覆盖快速关开、保留新任务、断开旧 HTTP、离线启动和残包清理。X200s 在系统联网时关闭桌面联网，点击天气刷新和「叶绿」主题下载均显示开关提示；恢复开启后实际收到天气更新。未触发主题下载或安装。证据 `build/x200s-vc46-network-gate-20261121/`。
- 待验收：实体机上的慢速主题／OTA 下载中途关开与系统级流量采样，以及不同 ROM 的系统下载服务回调。MEMORY.md 未改。

#### X200s vc46 较长停留后的桌面恢复

- 复用当前已签名并在机哈希一致的候选，补测系统设置停留约 3 分钟后底部手势返回、通知中心开关、桌面设置停留约 2 分半后返回，以及最后约 2 分钟的首页观察。全程约 7 分 56 秒，16 个采样点。三次返回均保持同一 Launcher 进程，首页抽查的设置图标及文件夹恢复，未见 Launcher 崩溃、ANR 或进程重启。未改生产代码、安装包及测试机配置。
- PSS 从 550993 降至 513249 KiB，Swap PSS 增加 44720 KiB。GL mtrack 在打开桌面设置后比起点高约 15 MiB，最后三个首页样本持平。观测期间可用内存最低约 4.5 GiB，对真实低内存回收、长期泄漏及解锁／最近任务中间帧仍需独立验收。后台缺失的 EGL mtrack 按缺测记录，修正采样脚本后从原前后台状态续测。证据 `build/x200s-vc46-resume-stability-20261121/`。MEMORY.md 未改。

### 2026-11-20

#### Smartisan Icon 重连复用已校验图稿

- X21A 历史故障待补真实停用／启用。确定的缓存缺口是 Launcher 停用对端时将内存摘要置空，磁盘上已校验的衍生 PNG 仍在。再次取得有效目录摘要后，原条件要求摘要等于旧内存值才复用，重连时误入读原图。现在按当前目录确认的摘要复用既有校验图，旧摘要与新摘要不同时仍标记受影响应用刷新。撤销仍按 sourceId 回退，只有没有其他有效来源共享摘要时才移除该衍生文件。样式对话框使用既有签名对端检查，应用改进版时触发现有后台同步。未改协议、目录规则或用户选择数据结构。
- 抽取实际同步循环做 7 项受控断言，旧循环失败，覆盖重连复用、相同摘要、共享摘要撤销、缺图请求及失败回退。标准构建、签名、16 KiB 对齐、图标合同静态检查及在机哈希通过，非签名内容仅 classes2.dex 变化。对照已安装 IconHub 的 Provider 契约和 maintained 图标参考，原主 APK 当前缺失。
- X200s／IconHub 0.3.34 上，系统设置返回桌面后原 Launcher PID 成功同步。另确认受控停止 IconHub 后无 PID，HOME 时未自动拉起 IconHub。人为打开配套应用后回到桌面，Launcher 保持同 PID 并同步目录，IconHub 新 PID、默认启用及非停止状态已确认。未改变图标样式、手选或清除数据。候选留机。完整「停用包→启用包→选回改进版」仍需独立真机验收，图库换图与撤销也需隔离目录。证据 `build/x200s-vc46-iconhub-reconnect-20261120/`。MEMORY.md 未改。

#### X200s vc46 覆盖安装后的 HOME 自动交接

- 补查上次异常的事件缓冲。旧 PID 因包更新退出后，系统在约 126 ms 内创建了三个同一规范 Launcher 组件的 HOME Activity 记录。后续 HOME 请求被投递给最后一个记录，但直到受控停止并重新走系统 HOME 才出现新 PID 的 `am_proc_start` 与 Launcher 启动日志。该段未见 Launcher 崩溃记录，默认 HOME 始终解析到同一组件。可定位到该样本的系统进程拉起缺口，尚未定位系统内部阻断原因。
- 在相同 X200s 和同一含快捷桌面修复的签名 APK 上，从真实桌面前台做一次保留数据覆盖安装，安装完成后仅观察，不注入 HOME。系统也创建了两个同组件 Activity 记录，随后正常拉起新 PID。ADB 安装返回后约 2.36 秒观察到桌面窗口取得焦点，截图确认经典蓝、布局和 Dock 正常。在机 SHA-256 与安装前一致，默认 HOME 保持，无该轮新增 Launcher 崩溃。这次重复 Activity 记录也出现在成功样本，不能单凭数量判断故障。
- 偶发问题保留开放，下一次真实升级补采进程启动、Activity 记录与画面，当前不追加自动重启或变更 Manifest。未改生产代码、构建产物或 MEMORY.md。证据 `build/x200s-vc46-home-update-20261120/`。

#### X200s vc46 连续使用与快捷桌面快照释放

- 在几何去重签名候选上运行 327 秒。真机 8 轮完成文件夹打开及点外关闭、首页和第二页往返，交替加入 4 次系统设置底部手势返回、4 次快捷桌面打开和左滑退出。以实屏、焦点和 Popup 数核对，全程同一 PID，无新增崩溃或 ANR。首次脚本误从末页开始，不计入有效样本。修正旧脚本会把 EGL mtrack 当作 GL mtrack 的匹配，保留两项原始数据。
- 基线 GL mtrack 327420 KiB，系统设置返回组约 318908–328236 KiB，快捷桌面关闭组约 438128–441576 KiB，后者四轮没有持续阶梯式增长。最后闲置后 GL mtrack 441576 KiB，PSS 从 699101 降至 654248 KiB，EGL mtrack 一直为 45030 KiB。MemAvailable 最低 5420488 KiB。本轮只证明所测路径的短时稳定性，未触发真实系统内存压力或回收，也不能把全部图形增量归因于快照。
- 独立确认普通关闭会保留 Host，但两张截图仍由其 ImageView 强引用，直到下一次打开或宿主分离。现有 `cleanup()` 先取消截图世代并关闭 Popup，再用已有清理方法解除快照引用，保留宿主和卡片状态。未手动回收 Bitmap。原主 APK 不在本机，clean 与 maintained 未找到等价移植宿主。新增受控真实 ART 关闭检查通过，旧控制器在释放断言失败。完整 shell 触摸夹具在 Android 17 遇到 ApplicationSharedMemory 未初始化，使用聚焦的关闭夹具及真机正常入口覆盖。
- 标准构建、v1/v2/v3 签名、16 KiB 对齐、X200s 保留数据安装及在机哈希通过，相对上一候选非签名内容仅 classes2.dex 改变。覆盖安装后有一次系统 HOME 前台为空且未拉起新进程，系统记录旧进程因更新退出，未发现此次 Launcher 崩溃，受控停止后以系统 HOME 恢复，更新自动交接仍需独立复核。之后同一新 PID 两次打开均应用新截图，左滑及 HOME 关闭后 Popup 均为 0，随即翻页并返回首页，无新崩溃。保留候选和经典蓝首页。证据 `build/x200s-vc46-continuous-use-20261120/`。MEMORY.md 未改。

#### X200s vc46 配置序列与板块扫描复核

- 复核前批 7 个 APK 默认图标纹理键，序列 1331→1337 出现在两个冷进程之间，各自的单进程记录内同一条目未出现多个序列。消费方 `Cell.cb() → Ea.bb()` 查的是进程内 SMEngine 纹理表，跨进程本来就需重建；该差异不能解释本轮冷启动。Android 将配置更新顺序 `seq` 与资源路径版本 `assetsSeq` 分开处理。目前保留完整资源配置身份，只有同进程、同场景实际发生因序列变动而重建时再评估。
- 另试把 `Eb.oh()` 扫描 Cell／Folder 并构建应用锁定列表的工作移入原 `status=2` 分支。与 clean 原版比对，原调用只在该分支消费列表，maintained 参考继续沿用 Page 收集逻辑。标准构建、签名、16 KiB 对齐、在机哈希通过，非签名内容仅 classes.dex 变化。沿用上轮五次基线和新包五次有效冷进程，页面就绪中位 2173→2322 ms，首翻最长间隔中位 33.31→33.29 ms。一次 ADB 中断已剔除，分批样本不足以判定退化因果，但未达提速准入。普通首页、第二页正常；应用锁定支路仅做控制流核对，未操作受保护板块。
- 已撤回扫描改动并回装此前几何去重候选，核对 APK SHA-256 与测试前相同，经典蓝首页、用户布局和默认 HOME 正常。生产代码及 MEMORY.md 本轮无净变更。证据 `build/x200s-vc46-page-lock-scan-20261120/`。

#### X200s vc46 图标纹理键复用本次几何读取

- `buildTextureCacheKey` 原先对同一宫格连续解析两次 `IconVisualMetrics`。现在纹理规格与键字段复用同一次解析，合成也复用同一规格中的逻辑尺寸。三个仅供日志的天气、日历、设置几何字段在 DEBUG 时才反射读取。无跨场景缓存，保留原模式、Surface、布局来源和纹理键规则。已对照 clean 原版与 maintained 的 LayoutProperty 用法，原版主 APK 当前缺失。
- X200s 经典蓝 12 宫格，以此前在机候选五次为基线，新包另测五个冷进程。页面就绪中位 2210→2173 ms，场景绑定 1400→1384 ms，首页构建 329→335 ms，首翻最长呈现间隔中位 33.26→33.31 ms。分批对照仅示小幅局部收益。实屏首页、第二页和文件夹正常；第二页抽查最大通道差 2。默认几何明细 0 条，临时 DEBUG 打开文件夹可输出 8 条，验证后恢复原日志级别。
- 真机两组均取得 91 个不同纹理键，其中 84 个原样一致；另 7 个的唯一差异是 APK 默认图标来源身份使用的 Android 配置序列号，归一后 91 个全部对应。配置序列仅记录为后续缓存命中审查线索，当前未更改来源身份。图标合同静态检查、标准构建、签名、16 KiB 对齐及在机 SHA-256 通过，候选相对原包仅 classes2.dex 改变。保留候选及原布局、主题和默认 HOME。证据 `build/x200s-vc46-geometry-reuse-20261120/`。MEMORY.md 未改。

#### X200s vc46 静态图标诊断扫描移出正常合成路径

- 普通静态图标合成在绘制前后各扫描一次 Alpha 可见边界，结果只给画布日志和调试采样使用。使用现有 `LauncherIconRaster` 日志标签门控扫描和相应日志，默认跳过，调试级别仍可开启。保留原画布缩放、合成、分身装饰、阴影、缓存键和投影文件。对照 clean 原版及 maintained 原阴影实现，原主 APK 文件当前缺失。
- X200s 同布局、经典蓝 12 宫格前后各五个冷进程，分批采集。每轮画布诊断日志 88→0；首页工厂耗时中位 353→329 ms，场景绑定 1431→1400 ms，首场景帧线程 CPU 1431→1402 ms。页面就绪中位均为 2210 ms，最慢一次 2238→2384 ms，未证明完整冷启动提速。首次翻页实际呈现最长间隔的五轮中位 33.30→33.26 ms。首屏与第二页实屏显示正常，抽查第二页最大通道差 1，首页部分抽查在微信周边有局部像素差异，未做全像素一致结论。
- 标准构建、签名、16 KiB 对齐及 X200s 保留数据安装和在机 SHA-256 通过，候选相对原在机包仅 classes2.dex 变化。单次显式打开 DEBUG 后重新确认 88 条诊断输出，随后恢复原日志级别。测试前后布局和默认桌面保持，候选留机。仅保留已验证的扫描减负，整体冷启动仍开放。证据 `build/x200s-vc46-canvas-audit-20261120/`。MEMORY.md 未改。

#### X200s vc46 实际启动的投影 PNG 读取

- 同一候选、经典蓝 12 宫格，不清缓存。临时诊断沿 `Eb.oh()` 原预载入口和原材质同步回退入口记录解码，再在后台按文件头核对编码。磁盘有索引 PNG 728 张和旧 RGBA PNG 64 张；该次冷启动预载 504 次、材质同步回退 24 次，记录中的文件均为索引 PNG，解码失败 0。首页和首次左翻实屏正常，翻页窗口内未捕获新的同步投影解码。旧 PNG 共存得到验证，尚缺当前页面实际读旧 RGBA 与索引文件的应用内样本。
- 诊断单样本场景绑定约 1.34 秒墙钟，预载解码约 111 毫秒线程 CPU；两者统计口径不同。该样本只用于找热点，整体冷启动收益需同条件对照。当前布局的下一处优化以普通页面工厂和首屏图标合成为主，保留既有预载范围，不触发缓存迁移。
- 诊断包标准构建、v1／v2／v3 签名、16 KiB 对齐通过，非签名内容仅两份 DEX 变化，在机 APK 核对一致。临时源码、根构建产物及手机原候选均已恢复，核对手机原候选 SHA-256、经典蓝首页及默认 HOME。保留用户数据和现有缓存，未改生产代码或 MEMORY.md。证据 `build/x200s-vc46-projection-mixed-20261120/`。

#### X200s vc46 主题锁屏打断与后台进程恢复

- 在机 SHA-256 与主题交接候选一致。经典蓝→经典黑，录屏最后一个亮屏画面仍有翻转中的立方体，随后锁屏；用户手动解锁，桌面已是经典黑，Dock 与文件夹正常，点开文件夹和点外侧关闭均有效。同一 PID，未发现该进程崩溃记录，之后通过正常主题页恢复原经典蓝。仅验锁屏打断后稳定画面与可操作性，解锁动画中间帧、EGL 换代和 ColorOS 17 不由此代验。
- 从经典蓝首页启动系统设置并确认其在前台。普通 `am kill` 未结束 Launcher，随后受控停止 Launcher，明确旧 PID 已消失，再注入系统底部上滑。新 PID 回到原首页，默认 HOME、布局、主题和 Dock 保持，崩溃缓冲未见新进程条目。315×700 缩图去除状态栏后，RGB 各通道平均差 ≤0.003 色阶，无像素出现任一通道差 >20。本项属于受控进程丢失恢复，内存压力下的系统回收与长稳另验。
- 现有候选留机，原主题和首页已恢复。无生产源码、构建产物或 MEMORY.md 变更。证据 `build/x200s-vc46-theme-lock-20261120/`。

#### X200s vc46 搜索手势返回与快捷桌面取消

- 核对在机 APK 与主题交接候选 SHA-256 一致。通过桌面上滑打开内置搜索，输入 `settings`，点击实际结果启动系统设置，再注入系统底部上滑手势回桌面。焦点由系统设置回到 Launcher，经典蓝首页与 Dock 可见，原 PID 保持。覆盖完整返回终态，未测转场中间帧或真实手指延迟。
- 快捷桌面拖动中实屏已半开且有 1 个 Launcher Popup；注入第二指及取消事件后 Popup 归零，首页恢复。再完整右滑打开并左滑退出，Popup 同样移除，紧接着可翻到第二页并返回首页。全程同一 PID，检查未发现本进程崩溃记录。已清理临时输入工具，保留原候选包和用户设置，无生产代码改动。本轮冻结上述交互范围，首帧成本和长稳仍开放。证据 `build/x200s-vc46-input-closeout-20261120/`。

#### ColorOS 17 普通主题无响应审计

- 用户录屏约 14 秒，从桌面设置进入桌面主题，约第 2 秒起一直显示木纹主题预览和右上角「设定」，最后拉下系统面板。画面未覆盖返回桌面、旧主题持续显示或冷启动后恢复，录屏也无法确认 APK 版本、点击是否进入提交逻辑和目标主题。按用户报告保留 ColorOS 17 故障，未归因给 EGL 或 ROM。
- 普通主题有两个独立交接点。预览色点只更新预览，「设定」才提交。原版 `X.ja()` 成功只确认匹配到主题并更新内存选择，后续登记 `SETTING`、写设置、返回 Launcher 的异常没有逐阶段反馈。正常热切由原 `J.onResume()` 按等待和场景状态消费，`Launcher.onNewIntent()` 不直接消费普通主题。由此存在「选中状态已变、场景还没切换」的路径，冷启动重新读配置可能使两者恢复一致。缺 ColorOS 17 同次操作的日志及画面，具体断点仍待确认。
- 对照 `clean_launcher` 原主题页及处理器和 maintained 参考；当前没有原版主 APK 文件可独立重解。按用户指定使用 X200s 验证普通主题。X200s 正常入口实际为独立主题设置 Activity，源码修正落在 Launcher 返回路径：提取原 `J.onResume()` 的主题启动段共用；桌面重新获焦时，仅在 Launcher 已恢复、有场景和有效目标、原处理器仍有未开始的 `SETTING` 请求时尝试接管。原处理器领取请求时同步清等待并标记运行，避免随后入口重复播放。透明覆盖和原主题动画资源不变。
- 标准构建、既有证书 v1／v2／v3 签名、16 KiB 对齐、壁纸选择与写入顺序 49 项断言、X200s 保留数据安装及在机 APK 校验通过。通过正常「设定」入口完成经典蓝→经典黑→经典蓝，同一 Launcher PID，录像显示经典黑切换一次，首页与 Dock 正常，默认桌面仍是 Launcher。日志有原 Smartisan 侧栏 Provider 缺失的非致命警告，未见该进程崩溃。恢复到原经典蓝，候选留机；候选按当前工作区打包，包含先前的设置资源和 Java 兼容层改动。证据 `build/theme-handoff-x200s-20261120/`。
- X200s 正常往返由原恢复路径接手，未命中新增焦点接管日志。尚无 ColorOS 17 故障机样本，不能确认本修复命中其断点；若录像同样停在预览页，仍需先检查点击提交及返回。实际故障机须验证无需手动重启、动画只执行一次、桌面画面正确；透明覆盖的既有协调重载单独判断。MEMORY.md 未改。

#### X21A 桌面联网独立与配套应用重新启用

- X21A／Android 9 关闭「桌面联网」，系统仍有默认网络。Launcher 手动检查更新显示开关提示；同窗口触发 Smartisan Icon 在线图库刷新，按系统 UID 统计，Launcher 收发增量为 0，Smartisan Icon 接收 6,865,484 字节、发送 128,559 字节。仅验证上述操作窗口，未覆盖天气、主题和在途下载。桌面联网已恢复开启。
- 暂时停用 Smartisan Icon 后重新进入 Launcher，图标样式回退默认，设置与音乐恢复为本机图标。重新启用 Icon 后，在「图标样式」应用改进版，设置页显示已切换，但首页同进程仍留默认图标，重启 Launcher 进程后才恢复。试验包在选择入口补调现有后台目录同步，标准构建、v1／v2／v3 签名、对齐及 X21A 覆盖安装通过，但同一 Launcher PID 下两处图标仍与停用时逐像素一致，试验代码已撤回。根因继续沿本地 Provider、已验素材与首页局部刷新之间定位。证据 `build/x21a-vc46-network-switch/`。

- 已覆盖装回上一版壁纸修复候选。在机 APK SHA-256 与本地一致，首页设置、音乐、Dock 电话图标抽查区域与测试前逐像素一致。保留已有数据。

#### X21A Smartisan Icon 改选和离线冷进程

- X21A／Android 9／vc46 壁纸修复候选。从 Launcher 的电话替换页打开 Smartisan Icon，选官方蓝色话筒替代原绿色电话图稿。替换页勾选与实际桌面 Dock 同步变化。临时关闭 Wi-Fi 和移动数据，确认无默认网络后停止 Launcher 旧进程并通过系统 HOME 重进；新 PID 下蓝色 Dock 图标与断网前逐像素一致。
- 已恢复两项网络开关并确认有默认网络，通过同一图库入口选回原绿色款，Dock 抽查区域与测试前逐像素一致。证据 `build/x21a-vc46-icon-variation/`。显式目录更新后保留手选仍待验。该项无生产代码或 APK 变化，MEMORY.md 未改。

#### X21A 自定义壁纸与图标恢复

- X21A／Android 9／vc46 通过正常入口在毛玻璃主题选测试壁纸，并从相册替换指南针图标。新档包含壁纸原图（与输入文件字节一致）和一张 192×192 RGBA 自定义图标。与测试前归档比较，布局、快捷方式和 Smartisan Icon 共享选择一致，变化限于测试主题、壁纸及指南针图标。用于选图的两份临时图片已从手机下载目录定点移除，保留归档。
- 旧包实际恢复测试前的格子主题与默认壁纸后，再恢复自定义归档失败。撤销快照生成时仍解析到已删除的 Launcher 私有壁纸副本，`exportWallpaperSourceForBackup()` 抛出 `FileNotFoundException`，恢复在写入布局前停止。复用现有壁纸选择入口，只跳过已不存在的 Launcher 私有自定义壁纸副本路径，继续查找下一个来源；其他 URI 和实际存在文件仍按原规则校验。未改归档格式、恢复事务或图标逻辑。证据 `build/x21a-vc46-custom-media/`。
- 修复包标准构建、原证书 v1／v2／v3 签名、16 KiB 对齐和 X21A 保留数据覆盖安装通过，在机 APK 哈希一致。使用同一归档恢复不再被撤销快照拦下，指南针自定义图标在桌面显示。壁纸只显示毛玻璃默认背景，恢复后再导出的诊断归档也记为 `wallpaper.source=default`，自定义壁纸恢复仍开放。已执行撤销，抽查格子背景、指南针和 Dock 与测试前归档恢复后的对应像素完全一致。修复候选留机，未发布，X200s 离线，最近任务本轮未验。MEMORY.md 未改。
- 交接诊断确认，`:reload` 写完时选中的是存在的新副本，但 Launcher 新进程首次读取命中了已不存在的旧路径。恢复现改为原子替换已有固定路径 `launcher_wallpaper.jpg`，继续使用原壁纸读取和撤销入口，使旧路径失效时仍能读取新副本。复用原版移植中已有的固定路径回退；未改壁纸格式、主题切换、图标合成或归档结构。
- X21A／Android 9 使用同一归档实测通过：原始选图文件已不在下载目录，恢复后实际显示自定义壁纸和指南针图标，抽查背景与原画面逐像素一致；重新导出的壁纸原图与自定义图标 PNG 均和输入归档逐字节一致。执行撤销后，格子背景、指南针和 Dock 抽查逐像素恢复。标准构建、原签名证书 v1／v2／v3、16 KiB 对齐、在机 APK SHA-256 一致及崩溃缓冲检查通过；相对上一候选仅 `classes2.dex` 变化（排除签名），最终包不含临时诊断。候选留 X21A，证据 `build/x21a-vc46-wallpaper-handoff/`。未验透明主题、自定义壁纸的跨设备恢复及 X200s。MEMORY.md 未改。

#### 恢复最终确认文案候选验包

- 标准构建完成。候选包仍为 `1.6.0-T / 46`，与原 vc46 证书一致，v1／v2／v3 签名及 16 KiB ZIP 对齐通过。非签名内容仅 `classes2.dex` 和内嵌设置资源包不同，最终 APK 已核对中英文确认文案包含按归档恢复桌面壁纸和替换旧撤销记录的提示。候选位于 `build/x200s-vc46-restore-undo/launcher-vc46-restore-copy.apk`。
- 按用户授权改用 X21A（Android 9），保存原 vc44 APK 后，以同证书保留数据覆盖安装 vc46 文案候选，并拉回核对 APK 一致。vivo 下载选择器首次弹出存储授权提示，允许后可正常打开系统选择器。新建一份 5.02 MB 档案，验证备份入口文案、归档预览，以及最终确认弹窗完整显示壁纸和旧撤销记录提示。取消确认并返回首页，撤销页仍显示无记录，未提交恢复，崩溃缓冲未见 Launcher 条目。候选留机；证据 `build/x21a-vc46-restore-copy/`。
- X200s 本轮未连接，保留 11 月 18 日恢复、撤销和 UC 同款回传的真机结果。候选在 X200s 的实屏和图标联动剩余场景仍待验。MEMORY.md 未改。

### 2026-11-18

#### X200s vc46 更新状态与系统返回

- 现有 vc46 在「检查更新」显示「当前已是最新版本」，设置页无更新红点。此结果覆盖当前无更高可安装更新的分支，红点出现／升级后消除及下载失败重试仍需有更新可用时验收。
- 从实际 HOME 点开系统设置并用底部上滑返回，Launcher PID 保持，经典蓝首页、文件夹和 Dock 可见。该次验证仅覆盖返回终态，未测量中间转场。
- 整机重启后，首次解锁前 HOME 角色仍记录为锤子桌面，此时系统 HOME 查询解析到 vivo 桌面。用户手动解锁后，在未注入 HOME 的情况下确认实际前台和 HOME 查询均为锤子桌面。经典蓝首页、Dock、文件夹和动态图标可见，点开文件夹再点外侧关闭成功，PID 保持，崩溃缓冲未见 Launcher 条目。仅覆盖 X200s、vc46 的一次重启及解锁后终态，未验解锁过渡中间帧和重启后的最近任务手势。证据 `build/x200s-vc46-release-check/`。

#### X200s vc46 稳定性与流畅度基线

- 本轮按用户要求只测 X200s／Android 17。观察到设备从 vc45 进入系统安装界面并升级到 vc46，回拉在机 APK 的 SHA-256 与本地 vc46 一致。锤子桌面仍为默认桌面，首页布局、Dock、经典蓝主题和动态天气／日历可见。升级前未完成可比的五轮性能采样，本轮以 vc46 建立后续同机基线。
- 12 宫格／经典蓝／当前布局，五个独立冷进程。系统 `am start -W` 中位 614 ms 时仍有加载层，提前滑动未翻页。`PAGE_READY` 中位 2019 ms，场景绑定中位 1232 ms，首个场景 GL 帧 CPU 中位 1259 ms。
- 加载结束后五轮首滑和打开首页四图标文件夹均成功。按 SurfaceFlinger 实际呈现时间戳计算，每轮最长帧间隔的中位数分别为首滑 33.30 ms、开文件夹 16.73 ms。复核截图后撤销原 Back 关闭结论：Back 后虽有出帧，但文件夹未关闭，原 22.21 ms 不能作为关合数据。原版主 Launcher 的 Back 入口也是空实现，当前入口只额外处理设置覆盖层和快捷桌面。ADB 输入结果不外推为真实触摸延迟或智能高刷验收。
- 真机检查系统设置图标启动及底部上滑返回、内置搜索及打开常用应用、快捷桌面打开与返回、桌面设置、Smartisan Icon 启动与返回、经典蓝→经典黑→经典蓝通过。15 轮自动输入序列保持同一 PID，采样 PSS 782021→634783 KiB。旧脚本的匹配会把 EGL mtrack 误读为 GL mtrack，旧值撤出 GL 证据。该序列使用 Back，不能作为完整文件夹开合压力测试；内存采样不能代替长稳与内存压力验证。证据见 `build/x200s-vc46-acceptance/`。
- X200s 保留 vc46 并回到经典蓝桌面。本批没有提交性能候选。仍需验证重启及解锁、更新红点、备份恢复和撤销、选图回传及离线、连续使用与触摸高刷。后续只在确认场景绑定内可消除的工作后修改，按同机首滑、正确画面和布局回归准入。MEMORY.md 未改。
- 场景构建分段：复用现有启动诊断，临时统计全部常规页和投影预载。诊断包标准构建、签名和 16 KiB 对齐通过，相对 vc46 非签名内容只改变两份 DEX。X200s 同布局五个独立进程，场景绑定中位 1144 ms，其中 12 页工厂累计中位 949 ms，独立投影预载中位 157 ms。首页工厂 305–346 ms；页工厂内普通阴影合成累计中位 227.12 ms，图标来源解析阶段中位 97 ms。阴影和来源是页工厂内的嵌套区间，诊断包耗时只供归因，不与前批正式包耗时作性能收益比较。下一候选优先查静态阴影是否能复用已有有效结果，同时关注首页天气、日历节点构建，保留页数和远页预载。
- X200s 隔离解码验证：32 组现有投影编码与旧 RGBA PNG 的像素、位图格式和密度一致；五轮交替每轮 128 次读取，线程 CPU 中位旧 58.12 ms、索引 PNG 22.14 ms。受控遮罩、热文件及独立进程结果，未测应用内旧新混用或整体启动收益。手机已保留数据回装原 vc46，拉回 SHA-256 一致，诊断源码和四个工程构建产物均已恢复。证据 `build/x200s-vc46-startup-split/`。
- 正式包复核：回装后五轮首滑有实际呈现。用点外侧关闭重新采集五轮文件夹开合，每轮截图核对状态，最长呈现帧间隔中位开 16.75 ms、关 16.79 ms。显式启动 Launcher 组件后再按系统 HOME 曾创建第二个 Activity，触发原 `J.b(Activity)` 同进程重入保护后自杀重启，日志有自发 SIGKILL。由正常 HOME 路径进入后，重复三轮 HOME 均保持同一 PID。普通使用仍以系统手势的现场证据为准，保留原版重入保护。最终设备回到首页。证据 `build/x200s-vc46-startup-split/`。
- 复核普通阴影复用入口。当前静态合成仍走原 `data/L`，同参数 NORMAL 遮罩已共享，原始 Alpha、NORMAL 与 OUTER 各自用途不同；命中 `Ea` 成品会跳过合成。当前证据未指向第二处可删除的重复工作，冻结此假设，保留冷启动问题，不重复跑既有基线。

#### X200s 桌面备份、恢复预览与壁纸提示

- 在 vc46 经现有备份目录写入新归档 `2026-11-18 18-56.slauncherbackup`（文件选择器显示 17.31 MB），随后通过系统文件选择器读回。恢复预览能识别新档的 12 板块、86 应用及旧档的 11 板块、87 应用。两次均在确认恢复前返回，原布局及「撤销上次恢复」记录保留。证据 `build/x200s-vc46-backup-entry/`。
- 真机发现页面文案声称不会更改壁纸，现有 `ThemeBackupCodec` 实际会保存 Launcher 选中的壁纸原图及壁纸设置，归档有记录时按记录恢复。仅修正备份入口和两种预览的中英文提示，保留归档与恢复逻辑。真实写入恢复、撤销及自定义壁纸往返仍待单独验收。MEMORY.md 未改。
- 文案候选标准构建、签名及 16 KiB 对齐通过。与原 vc46 相比，非签名内容仅内嵌设置资源包不同，最终 APK 内核对三处中英文新文案。候选在 X200s 覆盖安装通过，自动导航截图只到桌面设置页，新文字实屏未确认。已回装原 vc46 并拉回核对 SHA-256，工程原构建产物也已恢复，候选单独归档。
- 经用户明确授权替换旧撤销记录，在 X200s／vc46 用本日新档执行实际恢复及撤销。以快捷桌面开关作为标记，恢复前临时关闭，恢复后按归档开启，撤销后回到关闭，再手动恢复为原开启值。两次 `RESTORE_VERIFY_COMPLETE` 均为 87 条恢复记录，缺失应用、新增保留项、未解析分身和快捷方式均为 0。首页和 Dock 回归正常，撤销记录按设计消耗，三个已有备份仍可在系统选择器里看到。证据 `build/x200s-vc46-restore-undo/`。本机配置不含自定义壁纸验证，旧档仍只覆盖预览。
- 实际恢复时发现最终确认弹窗也残留「当前壁纸保持不变」。补齐该处中英文和 Java 回退文案，并在执行前说明成功恢复会替换旧撤销记录。恢复与撤销逻辑未改。
- X200s／vc46 的 UC 图标联动：从 Launcher 替换页进入 Smartisan Icon，重新确认现用官方松鼠图稿 `com.UCMobile.x86`，回传 `accepted=true`，替换页回显及桌面第 12 页一致。仅验证同款回传后可见，未用不同图稿测刷新、覆盖和离线回退。证据 `build/x200s-vc46-icon-roundtrip/`。

### 2026-11-17

#### vc46 OTA 测试包

- 同步三处版本信息为 1.6.0-T／46。相对已归档的 vc45 OTA 包，加入每天自动检查、应用图标筛选及锤子样式浮层、桌面联网默认开启和关闭影响提示。
- 标准构建、最终 APK 包名与版本、原签名证书、v1／v2／v3 签名和 16 KiB 对齐通过。签名 APK 和更新说明见 build/ota-vc46/。本次未上传或覆盖安装，45→46 OTA 待验收。

### 2026-11-16

#### 应用图标筛选与桌面联网默认值

- 「应用图标」列表以「全部应用／已重绘／未重绘」下拉筛选替代固定分组标题。复用原重绘判定，搜索和筛选可以叠加，返回列表保留所选范围。下拉使用浅色圆角浮层、细分隔线及原有选中勾图稿。
- 本机没有保存开关值时默认开启「桌面联网」，保留现有明确开关值。关闭前用桌面确认弹窗列明 OTA、主题下载、动态天气和在途下载的影响。Smartisan Icon 仍按其独立的网络设置工作。
- Launcher 构建、签名和 V2458A 保留数据安装通过。真机验证三项筛选切换、关闭联网影响提示，并截图核对最终锤子样式浮层，复测点击「未重绘」返回对应列表。截图为 build/smartisan-icon-filter.png。首次安装和明确关闭后的覆盖升级留待单独验证。

### 2026-11-15

#### 桌面设置检查更新红点

- 复用现有 Launcher OTA 检查。打开设置时按桌面联网开关静默查询，同一进程内间隔至少 5 分钟；有效的更高安装包版本在版本号右侧显示朱砂圆点，已安装版本追平后自动隐藏。手动检查、下载和安装流程沿用现有入口。
- 构建、签名及 V2458A 保留数据安装通过。OTA 接口提供 vc43，真机已装 vc44，设置页无红点符合预期。新版本可用时亮点和完成升级后熄灭仍待真机正向验收。

- vc45 OTA 测试包已构建。最终包名和内嵌版本、原签名证书、v1／v2／v3 签名及 16 KiB 对齐已核对。APK 与更新说明在 build/ota-vc45/。留待从 vc44 验证 OTA 到 vc45 的红点、下载安装和重启后状态。

- vc45 OTA 文件归档后补做每日主动检查。桌面联网启用时，首次到期检查在 HOME 首页呈现约 15 秒后进行，之后距上次检查满 24 小时才自动查询。检查时间记在本机，Launcher 重启后仍沿用。手动检查可立即执行；应用进程退出时，下次回桌面再补查。已交付的 vc45 OTA 文件仍是设置页按需静默检查的版本。

#### 改进版图标共享选图、图稿校验与备份联动

- 根因：桌面曾把目录匹配结果回写为手选，微信／企微硬编码会覆盖用户手选；IconHub 与桌面的候选匹配也分别计算。旧图源、撤销判断和备份偏好之间缺少共同约束。
- 修改：组件级共享选图交给 IconHub，桌面按已确认结果解析并保留摘要关联的渲染缓存。撤销集合可双向更新，强制原版和第三方覆盖留在本机。桌面备份记录可读到的共享选择，恢复与撤销完成后提交归档中明确记录的选择。
- 验证：两端构建、IconHub Debug 单测、备份图片与偏好探针均通过；V2458A 同签名覆盖安装后，Launcher 真实进程读取目录修订 6024fb027d918067，查询 86 个组件，记录 55 个图稿摘要项与 13 项撤销。
- 真机回归：IconHub 将已带包名的组件再次拼包名，导致淘宝选择写入错误键；详情路由也只传包名，打开联系人时选中电话。统一组件键并兼容旧键，详情保留组件，联系人单独匹配。IconHub Release 和单测通过，同签名覆盖安装后，桌面淘宝显示此前选择的社区款，联系人详情显示人像官方图。证据存于当前 build 目录。
- 淘宝候选回归：桌面原先只从内置索引收集候选和当前匹配，未选中的在线社区款因此缺失。改进版替换页改由 IconHub 提供组件候选，旧对端回退原路径。双端构建和 IconHub 单测通过。V2458A 同签名覆盖更新后，淘宝保留官方选中状态，候选日志从 3 项变为 4 项（两款在线、两款已安装图标包）。
- 企微与相册首页回归：冷启动先绘制首页，原后台入口才载入已验证的 IconHub 本地匹配，导致首页与替换页不一致。首次解析即载入本地匹配，不等待 IPC 或网络。Launcher 构建与同签名覆盖安装通过，V2458A 首页企微蓝白双气泡、相册沙漠相框，两个纹理均记为 IMPROVED。正式企微 AUTO 条目仍是彩标款，已撤销的 com.huawei.photos 未启用。安装前后时钟盘面不同，未确认是否由此次修改引起。
- 按需求移除替换图标页的「跟随图标库推荐」入口及专用点击处理，AUTO 解析仍按已有目录规则工作。Launcher 构建、签名及 V2458A 保留数据安装通过，真机替换页已确认入口移除。备份图片检查 184 项、备份偏好检查 25 项重新通过；当前版本跨应用归档恢复和撤销仍待真机端到端验收。
- UC 在线选图回传：旧路径写偏好后依赖 Provider 通知，同值写入无通知，导致显示可能回到旧匹配。图库回传使用摘要校验图稿，图库回传与候选格均在确认写入后主动同步。Launcher 构建、签名和 V2458A 覆盖装通过；从搜索更多图标选用 com.UCMobile.x86，日志 accepted=true，替换页大图与红勾、IconHub 当前选用均显示松鼠款。
- 待验收：UC 首页格子及两端连续改选、同包多入口独立手选、指定 AUTO 图稿、正式新增／下架／恢复上架和离线回退，以及新旧备份的真机恢复及撤销。淘宝候选与已有撤销的相册回退属于局部验证。旧缓存兼容路径仍需核对，备份时若无法读取 IconHub，归档只保存桌面本地记录。


#### 单页面与多页面切换的感知光影与普通阴影一致性修复

- **根因**：
  1. 原版桌面页面图标通过 `CellOnPage`（`ga.smali`）批量绘制到单页共享 `mRenderTarget` FBO 图集；单页与多页总览切换时，动画起点调用 `M.Ya(targetMode)` / `V.Ya(targetMode)` -> `g.Ya(targetMode)` 将图标前景 `sc[0]` 的纵向位移立即更新为目标模式 `icon_offset_y`（如 `MODE_12` 为 `+8`、`MODE_48` 为 `-7`）并触发 `setNeedDisplay()` 重绘页面 FBO，但 `g.hH` 要到动画完成回调 `Ka.onComplete()` / `Ma.onComplete()` 调用 `lb(targetMode)` 时才更新（且 `lb(I)` 不触发 `setNeedDisplay()`）。此前 `projectionLayoutOffsetY()` 读取滞后的 `this.hH`（以及候选包在 `preparePageProjectionViewport` 中按 `Qa.Td()` 跳过纵向偏移），导致单／多页切换重绘页面 FBO 时 `sc[27]` 与 `sc[0]` 的纵向锚点发生 `15px` 错位跳变；同时 `g.Ya(I)` 未同步更新普通阴影 `sc[11]`（`0xb`）与非页面批量（如 Dock）的 `sc[27]`（`0x1b`）。
  2. 现代全面屏引入 `preserveOverviewIconAspect` 在多页面总览下将 `sc[0]` 纵向缩放乘以 `factor = sx / sy`（通常约 `1.11`–`1.15`）以抵消页面 FBO 四边形非等比缩放，而 `preparePageProjectionViewport`、`forceUpdateShadowMap`、`rl` 仍按原始 `dH.icon_size_with_shadow / 2` 计算 `sc[27]` 的尺寸与偏移（且 `preparePageProjectionViewport` 在每次页面图集绘制时覆盖 `sc[27]` 缩放，使 `preserveOverviewIconAspect` 直接写入 `sc[27]` 失效并污染缓存基线），导致总览下 `sc[0]` 纵向高度超过 `sc[27]` 投影节点高度，投影上下缘被图标本体遮挡或被纵向压扁。
- **修改**：
  - 在 `launcher/smali/com/smartisanos/launcher/view/a/g.1.smali` 中新增并统一使用 `projectionIconScaleX()`、`projectionIconScaleY()`、`projectionOffsetX()`、`projectionOffsetY()`，以及优先读取 `sc[0].getLocation().y` 的 `projectionLayoutOffsetY()`，使 `Cm()`、`Ya(I)`、`rl()`、`forceUpdateShadowMap()` 与 `preparePageProjectionViewport(Camera)` 中的 `sc[27]` 始终直接跟随 `sc[0]` 的实时纵向位置与宽高缩放比；移除 `preparePageProjectionViewport` 中基于 `Qa.Td()` 的动画期偏移跳过分支；在 `Ya(I)` 中同步更新普通阴影 `sc[11]`（`0xb`）与感知投影 `sc[27]`（`0x1b`）。
  - 在 `launcher/tools/java/com/smartisanos/launcher/theme/LauncherSettingBridge.java` 的 `preserveOverviewIconAspect` 中恢复仅对 `{0, 7}` 维护 `OVERVIEW_ICON_FACTORS` 基线，由 `g.1.smali` 从 `sc[0]` 派生 `sc[27]` 的总览比例与偏移。
- **验证**：`.\build.bat` 标准构建、`aapt2 dump badging`、`apksigner verify`（v1／v2／v3）及 vivo X200s（`V2458A`）保留数据覆盖安装验证通过，无崩溃与异常日志。`MEMORY.md` 未改。

### 2026-11-14

#### X200s 多页面投影复测

- 根据用户观察，撤掉文字对齐的对照包转场正常。候选仅在页面动画持有合成目标时跳过投影文字偏移，动画结束后的稳定画面恢复原对齐。标准构建和 X200s 保留数据覆盖安装通过，录到毛玻璃进出总览。录像包含其他操作，尚未完成同进度对比验收。候选与录像见 build/x200s-overview-shadow/transition-label-candidate.*。MEMORY.md 未改。

- 用户确认 vc44 问题依旧。clean_launcher 中毛玻璃页面原有 sc[27] 淡化动画；尝试仅在感应投影开启时保持颜色，候选标准构建并在 X200s 保留数据覆盖安装。用户实测反馈问题依旧，已撤回本次候选源码并覆盖回装 vc44。淡化并非已证根因，继续定位。后续复用双指探针，在同一 X200s 上完成纵向位置候选与 vc44 的单页／总览／返回对照。采到的蓝色桌面场景中，位置候选未显示可验收改善，该对照未覆盖用户原毛玻璃场景。位置候选源码已撤回，真机回装 vc44 并核对 SHA-256。证据见 build/x200s-overview-shadow/position-ab.png。MEMORY.md 未改。


#### Launcher OTA vc44

- 标准构建通过，APK 为 com.smartisanos.launcher／1.6.0-T／44，v1／v2／v3 签名及 16 KiB 对齐验证通过，证书与 vc43 一致。APK 和 OTA 更新说明位于 `build/ota-vc44/`。多页面投影和最近任务入口待真机验证。MEMORY.md 未改。


#### 最近任务入口

- 将默认桌面页的 vivo 测试入口移到桌面设置「更多」，改名「打开最近任务」。保留原机型、系统版本及默认桌面条件，还有原启动和失败提示。diff 空白检查通过，未重新打包或真机验证。MEMORY.md 未改。


#### 单页与多页面切换时的投影比例

- 对照视频、当前 Cell 与 clean_launcher／maintained 页面路径。多页面已有比例补偿覆盖图标本体和 ActiveIcon 根节点，独立的 Cell 感应投影节点 sc[27] 漏掉了同一缩放。复用原补偿和退出恢复逻辑，将该节点纳入；保留原投影素材、光照和页面淡入淡出。
- Launcher Java 全量编译与 diff 空白检查通过。未签包、未真机验证切换实屏及投影深浅。MEMORY.md 未改。


#### IconHub 候选预览与社区推荐

- Launcher 用同一发布快照校验旧候选及正式变体 ID，并列出已同步的推荐资源。已就绪的社区推荐可在自动模式优先于系统别名，动态应用与手动来源沿用原规则。
- X21A 保留数据覆盖安装 1.6.0-T／43，Nova 原空白变体与抖音两款变体实屏可见。vivo 相册替换页出现新增沙丘候选，页首和勾选项显示沙丘；无真机源 ID 日志，未验在运行中重新发布、阴影和点击应用。标准构建、v1／v2／v3 签名通过。截图和 APK 位于 `build/ota-vc43/`。MEMORY.md 未改。


#### vivo 相册图标映射

- 将 vivo 相册的自动别名从通用 Gallery 资源改为用户指定的官方 `com.huawei.photos`。Launcher 构建复用现有 PNG，IconHub 的系统别名同步调整。手动选图和图标包仍由原选择流程处理。Launcher 标准构建及 v1／v2／v3 签名验证通过，成品 1.6.0-T／41，证书与 vc40 一致。交付见 `build/ota-vc41/`，OTA 与相册图标待真机确认。MEMORY.md 未改。


#### Smartisan Icon 变体取图与入口整理

- Launcher 的取图、缓存寻址、选图回传与备份恢复支持目录已有的 `~` 变体 ID，保留路径字符校验。替换图标页将「搜索更多图标」直连 Smartisan Icon，「已安装的图标包」保留本地浏览，移除桌面旧在线分类的导航分支。保留本地索引、缓存与原版回退。
- 标准构建通过，签名 APK 为 1.6.0-T／40，包名及 v1／v2／v3 签名已核对，签名证书与上一份本地 APK 一致。交付包位于 `build/ota-vc40/Smartisan-Launcher-1.6.0-T-vc40.apk`。OTA 安装及抖音／Nova 的候选取图、选图回传待真机复测。MEMORY.md 未改。


#### X21A 文件夹首次打开复测

- 已装 1.6.0-T／39，经典灰格 12 宫格，首页时钟和日历双图标文件夹。五个独立 Launcher 冷进程各取首次及同进程第二次打开，截图确认文件夹打开。每轮最长 GL 帧中位 82.43／69.94 ms，帧内 GL 线程 CPU 中位 74.29／60.28 ms，首次最慢 112.20 ms。十份 atrace 未溢出。这版首开和再次打开仍有长帧，主要落在 GL 线程运行时间。
- 本批 trace 无 Java 方法分段，尚不能将首开额外耗时归到投影解码、动态节点或纹理上传中的某一项。下一次候选先对当前包补建页、动态时钟／日历及材质分段证据，再做同一文件夹的五轮前后对照。证据 `build/x21a-folder-39/`。未修改生产源码、APK 或 MEMORY.md。

- 空位实现复核：原 `FolderCellContent.create()` 已用 `sm()` 跳过空位的图标、标签和角标绑定。试验仅省掉空位首次 `ll()`，保留后续 `cb(true)` 内的边界初始化。候选仅主 DEX 变化，签名、16 KiB 对齐与保留数据安装通过。相同 X21A 文件夹五个独立进程，首开最长帧中位 82.43→92.17 ms，第二次 69.94→66.67 ms。十份候选 trace 无溢出，截图确认打开。顺序 A/B，首开未显示改善，撤回源码和候选，已覆盖回装原 /39 并回拉核对哈希。未进入拖入测试。证据 `build/x21a-folder-39/candidate/`。MEMORY.md 未改。

- /39 临时分段诊断：首轮 Android 公开 Trace 未捕获自定义区间，改用 GL 线程 CPU 时钟，取得一轮可确认打开的样本。打开事件 31.95 ms，含建格 17.35 ms；其中时钟和日历内容绑定合计 11.94 ms，七个空格内容合计约 1.00 ms。紧随打开事件的首次渲染 32.82 ms，后续单帧渲染明显较低。各嵌套区间不能相加；样本含插桩开销，只有一轮完整记录。优先拆首次渲染内的材质解码、纹理上传和其他绘制工作。诊断源码撤回，真机已回装原 /39 并拉回核对哈希。证据 `build/x21a-folder-39/sections/sections.log`。MEMORY.md 未改。

- /39 首帧渲染归因：X21A 同一时钟／日历文件夹，三个独立进程各取首次与再次打开，截图和同进程 PID 确认。首开第一帧渲染 CPU 26.83–37.93 ms，其中六次 Bitmap 上传 18.36–25.03 ms（中位 23.44 ms），捕获范围内材质文件解码为零。再次打开首帧渲染 7.39–8.59 ms，其中一次上传 0.24–0.62 ms。只统计 Bitmap 版 texImage2D 与材质文件解码的 CPU 区间，不代表 GPU 完成时间或全链路最长帧。下一步按纹理来源、尺寸和 EGL 代拆六次上传，先核对是否有重复或已存在等价纹理。证据 `build/x21a-folder-39/render/`。临时诊断源码已撤回，日志 tag 已恢复，保留数据回装原 /39 并拉回核对哈希。MEMORY.md 未改。

#### 通知角标的数字比例与居中

- 原数字贴图绘入固定宽高的目标矩形时，横纵比例可分别变化。保留原版九宫格、数字资源和多位字距，以红底高度作为单数字底图的宽度，数字在原字格内等比缩放，并以有效 Alpha 边界水平、垂直居中。角标节点沿用原图标右上角定位。
- Smali、Java、D8、320 组尺寸公式检查、APK 完整性、签名及 16 KiB 对齐通过。隔离包为 `build/notification-badge-20261114/launcher-signed.apk`，相对工作区底包仅替换两份 DEX。X21A（Android 9，1080×2280）保留数据覆盖安装，回拉 APK 哈希与测试包一致。现有桌面截图中，「1」「2」红底均约 56×55 像素，数字中心水平偏差 0、垂直偏差约 0.5 像素。「15」胶囊红底约 76×55 像素，两字整体中心约右偏 1.5 像素。原图和裁剪与 APK 同目录。20 宫格、文件夹和其他密度仍待实测。MEMORY.md 未改。

- 后续按用户反馈将水平对齐基准改为笔画 Alpha 重心，并把整串数字作为独立图层重新居中。Smali、Java、D8、签名和对齐通过。X21A 保留数据覆盖安装后取得「1」「2」「15」截图，亮度加权水平偏差约 +1.18、+0.73、−0.44 像素，垂直外框偏差不超过 0.5 像素。最终测试包与截图位于 build/notification-badge-final-20261114/。其他屏幕密度和宫格未实测。

- 随后用同一 APK 补验 X21A 的 12／20 宫格和 Pixel_6_Pro（Android 16，900×2000／360 dpi）的 12／20 宫格，两端回拉 APK 哈希一致。按实际红底边界复算，X21A 的「1」「2」红底分别为 56×56、40×40 像素，横向偏差绝对值不超过 0.09 像素。模拟器两组各用真实通知验 1、2、9、11、15、88、111、999，单数字圆底为 46×46、33×33 像素，最大横向偏差 0.25 像素、最大垂直偏差 0.5 像素。模拟器使用只读实例，结束后关闭。X21A 切回 12 宫格，保留测试包。

- 对照用户给的原版日历截图，白边外径约为图标可见宽度的 36%。通知角标显示比例从含阴影图标尺寸的 0.5 调为 0.535，横纵仍等比。保留 1.6.0-T，递增 versionCode 到 38。隔离 APK 位于 build/notification-badge-ota-38/，Smali、版本、与 37 同签名及 16 KiB 对齐通过。X21A 保留 37 用于 OTA；线上接口 HTTP 200、latest 为 null，候选未发布，38 的视觉及 OTA 下载／安装未验。

- 38 真机截图的「1」约占红底直径 37%，用户提供的原版参考约为 45%。39 从实际九宫格红底读取直径，按 45% 目标等比缩放整串笔画，胶囊内宽限制长数字，沿用整串居中。Java／D8、v1／v2／v3 签名、16 KiB 对齐及 X21A 保留数据覆盖安装通过。X21A 截图的「1」「2」红底均为 60×60，白字分别高 25 和 26 像素。39 未推送 OTA，20 宫格和其他机型在 39 上未复测。证据和 APK 位于 `build/notification-badge-ota-39/`。MEMORY.md 未改。

- 线上桌面 OTA 已启用 /38，发布 SHA-256 与本地签名包一致。/39 尚未成为当前线上版本，真机 OTA 下载和覆盖安装仍待验证。后台上传反馈改动记在 Smartisan IconHub 的开发日志。

#### X200s 重启后最近任务恢复探针

- 已有故障记录显示上滑到达系统手势监听时，vivo 的 `RecentsActivity` 尚未启动。系统 APK 中该 Activity 可从外部打开，RecentsView 挂载后可在 HOME 状态不一致时触发 Overview 目标重算。复用「设置默认桌面」页的检查行，在 X200s（V2458A、API 37、已持有 HOME 角色）增加手动启动入口，用于确认挂载最近任务能否在不切换默认桌面的情况下恢复后续系统上滑。
- Java、D8、设置资源编译、APK 完整性、v1／v2／v3 签名及 16 KiB 对齐通过。隔离包沿用工作区底包 1.6.0-T／37 和现有签名，相对该底包仅替换 Java DEX 和内嵌设置资源。产物位于 `build/vivo-recents-probe-20261114/launcher-signed.apk`。用户在 X200s 确认，保留锤子桌面为默认桌面，手动打开一次 vivo 最近任务后，返回桌面再上滑也恢复正常。实际恢复所经的系统回调和其他机型覆盖仍待确认。MEMORY.md 未改。

- 用户再次关机开机后，系统上滑仍无法打开最近任务。已验证的手动恢复只在当次开机内有效。复查 vivo 的 `RecentsNoDisplayActivity`，其代码处理屏幕方向、窗口显隐和动画结束后的退出，未发现挂载 RecentsView 或同步 HOME 状态的调用，缺少用它做无界面预热的依据。

### 2026-11-13

#### Smartisan Icon 对接候选

- Launcher 改用 Smartisan Icon 的发布原图接口，复用后台取图、PNG 校验及按应用刷新链路。「搜索更多图标」通过显式 Intent 选图，校验返回的目标与资源后写入已有图标记录。开启「改进版图标」时检查对端安装及签名。
- 本地候选采用当前 Launcher 签名和 IconHub 测试包签名。IconHub 调试构建及单测通过。加入按组件批量匹配、目录变更通知和摘要校验。上架及换图在原图就绪后交给既有按应用刷新链路，下架目录返回空摘要时回退。替换图标页接入 PNG 投稿和目标应用求图。感知阴影是否同帧切换、文件夹和 Dock、登录后返回及上下架闭环均待真机验证。投稿使用临时只读 content URI，IconHub 先导入 PNG 再进入登录。Launcher Java、D8 和隔离 APK 完整性检查通过，aapt2 确认最终二进制 Manifest 中的 Provider 禁止导出并支持单 URI 授权。

- X21A（Android 9）保留数据覆盖安装 Launcher 1.6.0-T／34 和 IconHub 0.3.0-integration／4 成功。HOME 启动及两个 Provider 注册正常，从 Launcher 的 Edge 换图页可打开 IconHub 选图，显式求图进入对应应用页面，ADB shell 调用图标 Provider 被签名校验拒绝。完整选图应用、投稿授权、上下架与感应光影待实测。候选和原 APK 备份位于 build/iconhub-review/。

- 后续完善：Launcher 的组件匹配和图片摘要分批读取共用同一目录版本。已确认不可用的 sourceId 写入本机状态，启动时加载，桌面和预览的缓存入口都检查此状态，避免重启后旧 PNG 恢复显示。此修改尚无真机下架／重启闭环证据。

- 用户反馈共享当前图标失败，原分享路径只读取自定义与在线缓存，补充从图标包及当前位图资源取得 PNG。搜索入口提供 Smartisan Icon 和已安装图标包选择，四行间距统一，IconHub 选图按钮去掉多余缩进。Java 编译和 IconHub 构建／单测通过，真机验证待完成。

- 投稿参数校验失败的原因是桌面传入 Activity 类名，服务端要求包名／类名。IconHub 预填及提交时补齐组件格式，并在本地提示格式错误。搜索图标来源对话框改用现有 Smartisan 弹窗，图标包选项直达已有图标包分类。两端构建通过，IconHub 单测通过，真实投稿与页面返回待真机复测。

- X200s 投稿页读取到的入口组件只有类名，按服务端合同会导致组件格式校验失败。桌面共享入口改为自动传递包名／类名，IconHub 保留旧类名自动补全。两端候选已构建，实际投稿仍待验证。

- OTA 对接：桌面检查更新改用 Smartisan Icon 服务现有域名的 `/v1/app/release?package_name=com.smartisanos.launcher`，以 versionCode 判断并展示后台填写的更新说明；更新 APK 下载后按服务端 SHA-256 校验，失败即删除并阻止安装。摘要在后台线程计算。IconHub 后台新增桌面 OTA 通道，版本启停/回滚按包名隔离，原 IconHub 默认通道保持不变。服务端新增 Alembic `20261113_0005` 迁移。OTA 专项用例 5/5 通过，PostgreSQL 离线 SQL 生成通过；Launcher `build.bat`、APK 包名/版本及 v1/v2/v3 签名检查通过，成品 SHA-256 为 `006EC7FED737E4195B8D565BFD56E518113D237E7D05DF9C8EF2DAB804359A6F`。未部署服务、未上传 APK、未安装真机或推送分支。

#### 桌面联网开关

- 在「强迫症选项」复用现有开关控件，增加默认关闭的「桌面联网」。Launcher 的已识别 HTTP 请求及主题／更新下载共用开关，关闭时停止新请求并尝试取消在途连接和下载。检查更新及下载入口提供提示，原有本地图标缓存仍可读取。原 APK 归档缺失，核对了 clean_launcher 的两处原版 HTTP 调用。
- Java、D8、设置资源编译与链接、Smali 打包及 APK 完整性检查通过。隔离产物为 `build/iconhub-network-phase/launcher-network-unsigned.apk`，版本为 1.6.0-T／37。待验证签名包、真机网络行为、天气和下载回归，以及 IconHub 的匹配、选图、投稿、求图和图标／感知阴影同步。MEMORY.md 未改。

### 2026-11-10

#### 感应投影 PNG 读取成本

- 先前真机追踪确认，冷启动及远页投影回退的热点在 PNG 解码，调整预载范围会增加首次翻页长帧。现有投影只含黑色和 256 级 Alpha。原生成器改用标准索引 PNG 表达同一像素，保留八层文件名、原子写入、校验索引、Android 解码、上传和预载顺序。旧 PNG 继续读取，缓存版本保持，更新安装时不会为了换格式重建；收益随投影自然重建获得。原版主 APK 缺失，对照 clean/raw 的 Android PNG 消费入口与 maintained 的既有建页流程，未替换原引擎。
- X21A 原生 Android 直接读取实际新编码器产物，32 组索引图与旧编码逐像素、Bitmap 配置和密度一致。五轮交替每轮128次，线程CPU中位192.35→98.91ms；样本文件体积262515→311038字节。标准构建、v1／v2／v3签名、16 KiB对齐和版本1.6.0-T／37检查通过。测试使用受控遮罩和预热文件；X200s 未连接，未安装候选包、未验证整体冷启动、首次翻页或跨 ROM。证据 `build/projection-palette-20261110/`。MEMORY.md 未改。

### 2026-11-08

#### 显示文字时感应投影的纵向对齐

- **根因／修改：** 图标本体在 `Cell.Cm()` 中按文字显示资格选择 `icon_offset_y`／`icon_offset_y_without_app_name`，感应投影原先只使用天气／光照偏移，未同步该布局位移。仅在 `view/a/g.1.smali` 增加同 Cell 内的偏移读取方法，复用现有 `Constants.mode(hH)` 和 `Um()` 判定；投影创建、布局重算、天气更新及页面 atlas 映射四个入口均叠加一次该值，atlas 在缩放前叠加。现有辅助函数还包含活动图标高度或选择标记距离，不能直接用于纯布局偏移，故在原 Cell 内提取此窄方法。保留图标本体、投影素材和感应算法。clean/raw 参考保留相同的分离定位，原 APK 归档及 maintained 参考当前本机缺失。按用户要求保留原作者版本名 1.6.0-T，versionCode 保持 37；文本／二进制 Manifest 和设置页显示同步。
- **验证／剩余：** 四入口静态调用／atlas 计算顺序检查、图标源及派生审计、原生批量容量检查、Smali／Java 编译、v1／v2／v3 签名、16 KiB 对齐及最终 APK 版本检查通过。沿用本机既有等效构建流程；审计保留既有包名警告。已通过无线 ADB 保留数据覆盖安装至三星 SM_S9310，设备版本为 1.6.3-T / 37，当时回拉 APK 与本地 SHA256 一致。随后按用户要求恢复版本名为 1.6.0-T / 37，重新打包、签名、对齐及最终版本检查通过，改版名后的 APK 已再次通过无线 ADB 保留数据覆盖安装，设备版本确认 1.6.0-T / 37，回拉 APK 与本地 SHA256 一致；用户人工测试反馈“投影测试可用了”，确认本次投影对齐修复可用；具体宫格、Dock／拖拽及跨 ROM 组合未逐项记录，不作为完整矩阵验收。MEMORY.md 未改。

#### 加密板块熄屏后的重新锁定

- **根因／修改：** `SCREEN_OFF` 原先只经 `LauncherBelowKeyguardCompat` 决定是否派发 `action_keyguard_on`，密码验证清除及原版熄屏收起浮层因而受动画开关和前台资格门控。首包仅把清除任务独立投递，用户反馈关闭动画时已展开加密板块仍打开，确认单独清除 `mHasVerifyPassword` 不足以恢复实际页面。保留 `ia.onReceive()` 的独立投递，并在原 `fa` GL任务清除标记后，对当前 `FloatPageNode.zp()==2` 的加密板块按原版 `0x20 && !0x10` 状态条件调用 `Gp()`，复用原无动画收起、页面状态／遮罩恢复及浮层清理。`Gp()` 和原 `_h()` 均与 clean 原版一致，不另写页面恢复逻辑、不新增延迟或重试。本次修复沿用版本 1.6.2-T / 36。
- **验证／剩余：** 首包Smali／Java编译、v1／v2／v3签名、16 KiB对齐、版本及无线ADB安装通过，设备 SM_S9310（Android 17／API 37）。首包人工测试未通过，不作为修复完成。补充浮层恢复后Smali／Java编译、v1／v2／v3签名、16 KiB对齐及同版本覆盖安装再次通过，设备APK与本地SHA256一致；相对上一提交非签名成员仍仅主DEX、Manifest和设置资源变化。用户人工复测反馈“现在可以了”，确认本次关闭动画、已展开加密板块场景修复可用；其他ROM及开合动画中锁屏另待验。MEMORY.md 未改。

### 2026-11-07

#### 壁纸文字及状态栏图标颜色的冷启动时序修复

- **根因／修改：** `initLayoutParams()` 原先先执行 `initByTheme()`，再创建 `layoutPropertyMap`。新增的壁纸文字区域分析在布局为空时返回 false，把冷启动深色壁纸按浅色处理；状态栏图标跟随最终文字颜色。对照 clean 原版整图分析链，交换布局初始化与主题颜色初始化的两个调用，仍同步执行且各一次，不新增延迟、重试或持久化字段。版本递增为 1.6.1-T / 35。
- **验证：** 初始化调用顺序检查、图标源／派生审计、原生批量容量检查、Smali及Java编译、v1／v2／v3签名、16 KiB对齐和最终APK版本检查通过。macOS按 build.bat 对应工具链构建；设置资源缺图从现有完整APK解码补入临时构建目录，未改动的APK内容保留，非签名成员仅Manifest、两份dex与内嵌设置资源变化。图标审计保留既有一条包名警告。
- **安装／剩余：** 已通过无线ADB保留数据安装到三星 SM-S9310，原安装版本v1.5.8 / 33，现为1.6.1-T / 35，设备APK与工程成品SHA256一致。用户人工测试反馈“测试可用了”，本次颜色恢复问题已获用户确认；具体深浅壁纸、主题及宫格覆盖组合未逐项记录，不推广为完整跨ROM矩阵通过。MEMORY.md未改。

#### 投影读取格式的隔离对照

- X200s 隔离进程使用现有模糊实现生成32张投影，比较当前PNG、Deflate压缩Alpha和原始Alpha，均恢复为原ARGB_8888。64次全像素对照一致。五轮交替、每种每轮128次文件读取及位图构建，线程CPU中位约78.04／30.62／17.05ms。32张共262931／274147／2097152字节。压缩Alpha满足局部速度和像素准入，原始Alpha体积约为PNG八倍。使用受控遮罩及预热文件，未计入真机桌面首开、旧文件迁移或GL上传。正式源码和手机APK未改，MEMORY.md未改。下一步沿现有八层生成及校验入口做兼容读写，旧PNG继续可读，避免首启同步重建全部投影。证据 `build/x200s-projection-read-20261107/result.txt`。

#### 冷启动按相邻页面预载的真机对照

- 临时只收窄 `Eb.oh` 的投影预载范围，按原页面对象选取当前页与环形左右邻页，非普通页、定位失败及大屏继续原路径。全部页面仍按原版同步建好，远页投影由原材质按需解码上传。这是用于量化时延转移的对照，未加入后台准备。
- X200s 20宫格前后各五个独立冷进程，页面就绪中位1874→1610ms、场景绑定1578→1317ms、首场景帧线程CPU1576→1305ms。首次连续向前翻六页，最长GL帧从10.67–13.01ms扩大至13.02–35.05ms，最慢帧线程CPU32.10ms。只缩小同步范围不能作为正式修复；候选源码及构建产物恢复，设备回装正式包。后台方案须证明实际消费命中并维持翻页基线，另验直接跳页、天气和EGL换代。本轮MEMORY.md未改。证据 `build/x200s-projection-window-20261107/`。

- **远页后台解码候选：** 同步范围沿用当前页和左右邻页，远页交现有IO队列分批解码，最多96层、启动后15秒清理。由原材质一次取走并在GL线程上传，缺层保留同步回退，素材重写及移除按原图标键撤销。标准构建、签名、对齐通过。X200s 同布局五个新进程页面就绪中位1550ms，沿用相同正式包基线1874ms；分批对照，非交错。首次六页最少消费80张准备图，最长GL帧为15.14／15.13／13.47／13.37／25.34／21.99ms。按同一设备时钟，第5、6个追踪窗首帧距页面就绪约16.6／20.1秒，已越过本候选清理窗口，且第4页后无新命中采样，不能将后两帧归因于上传。前四页也未完全回到原包最长13.01ms的基线。撤回候选并回装正式包。后续如继续该方案，应在单次连续trace中标记命中、回退解码、上传与暂存清理，并测真实快速连翻和停留后首次远跳，不用拉长固定保留时间替代失效与容量设计。未验证直接跳页、天气和EGL换代。证据 `build/x200s-projection-background-20261107/`。

- **连续追踪归因：** 暂时用上轮候选加实际位图上传、投影补解码、命中和清理切片。X200s 两个独立冷进程，每条路线各一段连续追踪。快速连翻前五次最慢帧均无同步解码；第六次最慢帧17.45ms，6张同步解码7.01ms，15次位图上传2.47ms。等待17秒后再翻相同路线，清理在页面就绪后约14.86秒发生，无后台准备命中；第三次最慢帧24.51ms，解码14.15ms、上传2.44ms，第六次最慢帧26.16ms，解码13.32ms、上传2.74ms。上传切片包含该帧其他位图上传，未当作纯投影GPU时间；本轮确认主要新增工作是未命中后的同步解码。等待路线仍是逐页翻，未完成直接跳页。临时诊断源码与APK产物已恢复，X200s 回装正式包。证据 `build/x200s-projection-attribution-20261107/attribution.txt`。

- **前台暂存寿命候选：** 保留96层上限、原素材失效和旧解码回退，去掉启动后固定清理，暂停或场景重建时释放。标准构建、签名和对齐通过。X200s 17秒等待后的首次六页至少命中192张，最长GL帧17.33ms，低于上版同路线26.16ms；快速六页最长19.18ms，仍有长帧。候选这一轮只隔离寿命变量，未改变准备顺序，未证明与正式包同档，也未验证直接跳页、暂停回来后的重新准备、天气及EGL换代。候选源码和产物恢复，X200s 回装正式包。证据 `build/x200s-projection-lifetime-20261107/`。

- 回装正式包后补跑相同六次滑动路线，快速／停留组最长13.40／15.82ms，低于寿命候选的19.18／17.33ms。第一次正式包采集缺页面就绪标记已排除；复测脚本可在缺标记时等待后采翻页，未使用该时间计冷启动。保留正式包及已通过修复，核对安装与工程APK哈希一致。下一项优先解决按目的页调度，寿命候选只保留作对照。MEMORY.md未改。

- **目标页调度候选撤回：** 在前台暂存候选基础上，由原 `PageView` 的目标切换及落页入口通知准备队列，优先目标和同方向下一页；继续96层上限及素材重写失效。X200s 标准构建、签名、16KiB对齐和安装通过。两条路线均记录第1至6页的优先级更新，各至少192次准备命中。快速连翻最长17.94ms（第六次），比寿命候选19.18ms低，仍高于正式包13.40ms；停留17秒组15.85ms，正式包15.82ms。每条只有一段连续样本，未进行五样本启动验收、直接跳页或EGL换代。三处候选源码和工程APK恢复，手机回装正式包。停止继续只调整队列顺序；若继续该方向，先用同帧命中／回退证据验证第六页，再评估降低单张投影读取成本。MEMORY.md未改。证据 `build/x200s-projection-target-20261107/`。

#### 冷启动动态天气与日历节点查找

- 第七页天气 Cell 在全页诊断样本中耗时97ms，不能全算成天气资源加载。拆旧 ART 栈后，天气节点创建约12ms；跨动态节点的几何同步约20ms、阴影归属约22ms，两个区间的主要子项是枚举公有方法和比较名称。当前移植层在这两条路径改用已有的固定签名查找缓存，保留 SceneNode 原方法、节点尺寸计算及建页时序。对照 clean/raw 与 maintained 的引擎签名，原APK归档缺失。仅改 `LauncherSettingBridge.java`。
- 标准构建、签名和16KiB对齐通过，非签名APK成员仅 `classes2.dex` 变化。X200s 隔离探针使用成品 APK 的 SceneNode 与方法查找，10种签名选择一致；五轮各一万次重复查找线程CPU中位约543.45→3.17ms，属于局部微基准。20宫格正式包前后各五个有效冷进程，页面就绪1834→1829ms、首场景帧CPU1500→1498ms，未证明整机提速。首页日历、翻六页到天气再返回通过，天气图标抽查区域最大通道差1，目标PID未见几何/阴影失败或致命异常。候选按局部消除重复查找保留，安装哈希与工程一致。其他主题、12宫格、EGL换代和故障GPU尚未覆盖，MEMORY.md未改。证据 `build/x200s-active-page-20261107/`。

#### 冷启动投影预载的运行时映射审查

- 晴天和非晴天分别选择六个不同物理层与完整八层。切换后原 `Ra.q → Ka → Cell.forceUpdateShadowMap` 重绑纹理名，原材质查不到预载位图时仍走文件解码。图标感应光影开关本身走桌面重载，不能作为同进程天气映射切换的证据。此轮静态确认缺层有加载路径，未测换到八层后的首帧或像素。保留预载优化及原动画，未改生产代码或 MEMORY.md。
- 重查旧 X200s 方法样本，静态图标准备约 439 ms 线程 CPU，原阴影合成约 133 ms、透明边界诊断扫描约 34 ms，后两项均包含在前者中。边界扫描只用于诊断，原阴影参与实际绘制。下一次采样需基于当前包分开统计这两段，确认剩余成本再选修改点。旧样本见 `build/x200s-startup-owner-20261106/startup.json`。

- **边界分块读取候选撤回：** 原诊断逐行读取 Bitmap，候选在同一扫描器分块读取并保持阈值、像素访问顺序与日志。标准构建、签名及对齐通过。X200s 用修前后实际合成与扫描方法、Android Bitmap/Canvas 完成 8056 项等价检查。旧夹具默认预期减少扫描次数，本轮按原次数校验；首次错误模式不计入结果。真机各五个有效冷进程，页面就绪中位 1798→1806ms，首场景帧 CPU 1482→1441ms、墙钟 1606→1554ms。非交错 A/B，不能把帧内差额完全归因于扫描，也未见完整页面更快。撤回候选，保留此前修复，不再重试此候选。证据 `build/x200s-startup-bounds-20261107/`。

- **原阴影分段复算：** 对旧 X200s ART 原始采样按 `composeStaticIconTextureWithOriginalShadow` 栈范围统计，约 132.91ms 线程 CPU 中，`nativeExtractAlpha` 约 65.12ms、`nDrawBitmap` 约 47.73ms，反射调用的 111.35ms 是原帮助方法的嵌套时间。clean 原版及 maintained 的同参数 NORMAL 遮罩曾重复提取，当前 `data/L.smali` 已复用这张遮罩，剩余三次分别服务原始 Alpha、NORMAL、OUTER，不能按同名调用合并。当前未发现另一处可确认的重复绘制。下一步检查原渲染链上已有最终纹理时是否仍在冷启动重建，并按可见页与非当前页区分。旧样本为定位依据，未构建或更换真机包。

- **当前包冷启动纹理查找：** X200s 20宫格、原正常包哈希一致，一次冷进程采到页面 0 与 1 分别有 10／8 次静态纹理生成和上传，以及 10／8 次原阴影合成。两页构造 317／84ms，后者在首页完成标记前已构建。原 `Cell.cb → Ea.bb` 命中有效成品即跳过合成；现有 `textureCacheHit` 计数在下游，覆盖不到该短路，故日志的 0 不代表两页没有任何命中。这次确认了 18 次实际生成，未证明它们重复生成或其余页面各占多少。页面 1 构造结束距场景绑定结束仍约 1.02s，含后续页面和其他场景工作，不能全归入图标。保留原版建页顺序，未改生产源码或换包。证据 `build/x200s-startup-texture-20261107/`。

- **第二页之后的实机分段：** 仅扩展日志覆盖到全部普通页，并在原 `Eb.oh` 的建页循环和投影预载边界打点。X200s 20宫格单次冷进程，第二页结束到场景绑定结束共 1059ms。后续八页占 695ms，生成并上传 57 张静态纹理；全场景投影预载占 337ms，其余间隔合计 27ms。带诊断的墙钟值用于归因，不作优化收益。旧 ART 样本与当前调用顺序也均指向建页和投影预载，不能归因于 Dock。诊断源码与构建产物逐字节恢复，未改变建页顺序或渲染。后续评估时应独立计量投影预载的解码与上传，并检查首次翻页是否会把省下的时间补回来。证据 `build/x200s-startup-texture-20261107/split-startup.log`。

- **投影同内容层审查：** 历史逐路径数据已排除同一路径重复解码。本轮发现移植生成器为第 1、2 层使用相同 sigma 和输入，但以不同文件名注册。X200s 隔离探针用现有模糊实现及 Android PNG 编码验证 32 对字节相同，sigma 改成 2 的 32 组对照均不同。历史 12 宫格五轮每轮各有 65 张第 2 层参与预载，该层整组解码线程 CPU 约 33ms，仅作潜在上限，未核实所有在机旧文件或原版固定素材都等价，也未测出本层的独立上传成本。后续若复用，应由原生成器证明同批来源，两个逻辑采样位保留，GL 生命周期只由一个纹理键拥有，并验证缺层修复、天气映射和 EGL 换代。未改生产源码或安装 APK。证据 `build/x200s-projection-equivalence-20261107/result.txt`。

- **在机文件补证与复用边界：** X200s 当前20宫格就绪后，临时诊断从应用私有目录逐字节比较所有带第1层的投影组，92对相同、0对不同、0对缺失。91对带现有生成索引，1对无索引；目录总数不等同实际预载数。原材质命中后仍调用 `Da.e` 更新采样参数，失败后按键失效；同一 `Da` 直接挂两个键会改变生命周期。候选只考虑生成器已验证的同批内容，且须在原预载和材质读取解析成同一键、保持各采样位的参数语义。无索引和不匹配应保留旧路径。第一次临时构建的上下文变量错误已修正后重建，正式源码和产物已恢复，X200s 回装正式包并核对哈希。未交付纹理复用或启动提速。证据 `build/x200s-projection-equivalence-20261107/installed-pairs.log`。

- **纹理复用候选撤回：** 只让原生成器已验证的第2层在 `Eb.oh` 和原多纹理材质查找中映射到第1层，八个采样位和八个磁盘文件保留。标准构建、签名和对齐通过，非签名 APK 成员仅两个 DEX 变化。旧隔离夹具缺少文件夹准备队列的替身，补齐后 X200s 实际 Bitmap/PNG 夹具通过492项，含同批映射、读失败撤销与再生；未计数桌面真实合并量。X200s 同配置 A/B/A 各五个有效冷进程，页面就绪中位1911／1810／1833ms，场景绑定1571／1500／1500ms，渲染线程CPU1574／1502／1469ms，回测说明首轮差值不能归给候选。首次翻页各一轮最长GL帧13.03／13.76ms，截图存在差异，未取得等像素、天气切换或 EGL 真机换代验收。源码与工程产物恢复，手机正式包哈希一致。该候选无稳定收益，停止重试。证据 `build/x200s-projection-alias-20261107/`。

#### X200s连续提交主题时桌面与系统壁纸不一致

- 旧包从格子提交蓝色后迅速进入设置并提交经典黑，系统桌面壁纸连续写入两次，最终为经典黑，桌面实屏仍为蓝色，同进程且无新增崩溃。兼容主题预览页绕过原版预览页的忙状态检查，在原动画仍占用时提前写入第二主题。复用原处理器的等待和播放状态，在改主题及壁纸前拦截并提示稍后重试。原 APK 文件缺失，以 clean 原版预览页及 maintained 对应处理器对照。
- 标准构建、16 KiB 对齐及 v1/v2/v3 签名通过。与旧机包对比，非签名成员仅 classes2.dex 变化。X200s 安装并核对哈希，同路线快速提交只增加一次系统壁纸 ID（152→153），结束后重新提交经典黑，系统壁纸 ID 变为 154，实屏桌面与 Dock 正常，锁屏壁纸 ID 始终为 65。忙提示未单独录像。修复包留机，MEMORY.md 未改。EGL 换代叠加覆盖及其他设备仍待验。证据 `build/x200s-theme-replace-20261107/`。

#### 文件夹打开的图标来源复核

- **X200s首开投影准备修复：** 原版首次绘制在纹理未命中时同步解码文件夹图标的投影PNG。场景完成回调取可见页第一个文件夹的前三个应用，使用原Cell的投影路径和层映射，交给既有后台IO队列。原材质按同一路径一次接收Bitmap并上传。准备结果最多24层，15秒清理；相关图标移除或投影重写时失效，未命中继续走原解码。首个候选准备后未观察到消费，最终把失效限定到对应图标路径；实机逐文件核对18张准备与18张消费完全一致。
- **验证：** X200s灰格20宫格三图标，前后各五个独立冷进程，首开最长GL帧中位31.49→19.37ms，线程CPU29.28→15.03ms，页面就绪1966→1980ms。五轮抽查文件夹画面无可见差异，无新增崩溃，构建／v1–v3签名／16KiB对齐通过。正常包留机且SHA256一致，诊断日志开关恢复。只覆盖当前启动页第一文件夹最多三项和预准备有效期内，等待19秒后首次打开画面正常，超时回原路径；其他文件夹及更大内容仍待扩大验收。未改MEMORY.md。证据`build/x200s-folder-prepared-20261107/`。

- **X200s材质实际文件读取：** 在原`Material.hb()`文件解码入口一次记录路径、尺寸及线程CPU，原解码仅调用一次。正式包当前三图标文件夹首次打开新增18条读取，均为`files/shadow/`下256×256 PNG，每应用层1／2／3／4／5／7，解码CPU合计17ms；第二次打开新增0条。确认首次素材未入纹理表、后续已复用，不再按同路径重复解码假设优化。上轮候选使用的`enabled(context)`是传感光影开关，原材质文件读取并不受同一开关控制，需验证预准备是否被错误门控；该原因尚无本机开关值证明。诊断源码和正式产物已恢复，专属设备文件已清理。MEMORY.md未改。证据`build/x200s-folder-png-20261107/reads.json`及三个阶段的读取记录。

- **X200s首开热点及预解码候选：** 当前灰格20宫格三图标文件夹，五个独立冷进程的首次打开最长GL帧中位32.80ms，线程CPU30.16ms。带阶段标记的诊断样本中，开文件夹事件约7.77ms CPU，另在首轮渲染的`Material.hb()`采到`BitmapFactory.nativeDecodeFileDescriptor`约17.26ms CPU，GL Bitmap上传约4ms。原版材质在取到路径时同步解码。试验借现有后台队列仅预解码当前页第一个文件夹最多三个图标的当前投影层，原材质上传与按需回退保留。构建／签名／对齐通过；排除一次就绪标记缺失和一次通知横幅拦截后，五次有效候选中位30.23ms、线程CPU28.75ms，仍有41.39ms长帧，未证明稳定收益，候选及工程包已撤回。未验证预解码命中率，不把差值当作确定收益。下一步在原材质读取处核对实际PNG路径和查表缺失原因。MEMORY.md未改。证据`build/x200s-folder-first-owner-20261107/`。

- **X200s同包复验：** 安装与X21A相同的正式包`b59be151…358a0ee`并核对哈希，沿用X200s当前灰格20宫格及三图标文件夹。首轮打开捕获窗口的最长GL帧50.74ms、线程CPU39.97ms；后续同PID 9015五轮开／关最长帧中位12.90／11.15ms，对应线程CPU11.86／3.35ms。相比X21A同包12宫格双图标63.61／42.78ms及CPU54.84／36.95ms，差距主要伴随GL线程执行时间，ROM、布局及图标内容不同，无法拆出纯硬件贡献。截图确认开关正常，无新增崩溃，tracing关闭，正式包留在X200s。仍需分解首开长帧，单次采样未证明物理点按延迟或卡顿全解。未改生产代码及MEMORY.md。证据`build/x200s-folder-position-20261107/`。

- **建页坐标局部优化：** 原版一次提供整页坐标，移植兼容层复制坐标时仍在逐格重复验证布局和查横向尺寸、复制构造器。修改`FolderCellPositionAdapter.adaptPositions()`，在同次建页内读取横向尺寸一次，同类点复用反射构造器。原坐标公式、每格副本、非文件夹及异常回退保留。现有839项检查坐标逐位一致，夹具模式查询1548→1200。原版APK缺失，以clean／raw原坐标入口为对照。
- **验证：** 标准构建、16KiB对齐、v1／v2／v3签名通过，仅`classes2.dex`变化。X21A同一12宫格双图标文件夹，热态前后各五轮，打开最长GL帧中位69.22→63.61ms、线程CPU60.80→54.84ms。关闭中位39.58→42.78ms，未改善；非交错A/B。另保留候选未预热首轮117.10ms长帧，不与热态样本混算，首次打开仍开放。两对打开区域及关闭缩略图抽查逐像素一致，无新增崩溃。修复包留机并核对哈希，MEMORY.md未改。证据`build/x21a-folder-position-20261107/`。

- X21A原安装包DEX包含`ICON_CACHE_PIPELINE_KEY`，同一双图标文件夹开关三轮的系统日志未暴露该标记，不能把空日志当零调用或缓存命中。设备回到原图标库。核对来源入口，主用户精确组件的原图路径已有APK／资源指纹，受管图仍保留实时来源判断，尤其在线图标或图标包可能在首次未命中之后到达。后续用一次诊断在原`Cell.cb()`的`Ea.bb()`处成对记录真实命中和当前来源类型，不凭稳定键假定纹理命中。未换包、未改生产代码。证据`build/x21a-folder-keys-20261107/`。

- 重析X21A打开栈：`M.fn`约19.7ms CPU，Cell创建13.9ms，纹理键7.6ms，其中实际来源查询4.5ms、来源哈希2.4ms，区间嵌套。Mode 8普通应用已共享桌面纹理，`Cell.cb()`先计算带当前来源的完整键，再查询原纹理表；下游已复用完整键。历史批量读像素候选已撤回。原版建页也同步创建节点，移植层的来源键不能直接删。待按图标核对一次打开实际命中情况，以及已装组件、图标包、在线图和自定义图变更的失效来源，再评估能否先复用纹理。未改源码、APK或MEMORY.md，未进行新真机操作。

### 2026-11-06

#### X200s冷启动与文件夹性能基线

- **关闭时复用缩略图FBO候选撤回：** 原版关闭时释放并重建目标。候选只在同EGL代、同尺寸且纹理仍绑定原目标时复用FBO，仍重算和绘制图标内容。根构建、签名及16KiB对齐通过，两正常包仅`classes.dex`不同。X21A同一12宫格双图标文件夹前后各五轮，关闭最长GL帧中位43.79→41.56ms，CPU中位36.59→37.22ms，未证明收益；抽查打开区域及关闭后的缩略图逐像素一致。首次点按偏离到联系人页的无效轮已排除。四处候选源码与构建产物撤回，保留前批冷启动优化。后续优先定位打开建页CPU及关闭`Ui()`图稿来源重算，不重测本候选。证据`build/x21a-folder-target-reuse-20261106/`。MEMORY.md未改。

- **X21A文件夹方法采样：** 当前工程的临时诊断包在同一12宫格双图标文件夹取一次开／关方法栈。打开样本中`db.j`约26.6ms CPU，其内`M.fn`建页19.7ms、Cell创建13.9ms、纹理键7.6ms。关闭样本中`ka.fb → FolderIcons.Ui`约12.5ms CPU、纹理键9.3ms，另见FBO创建。各项嵌套，不相加。原版也在关闭时重建缩略图；当前样本未证明可跳过，也未命中此前关闭的内核等待。下一步先核对无编辑关闭是否已有有效缩略图，以及图标、动态内容、主题和EGL失效边界。诊断源码和工程包已逐字节恢复，未改生产代码和MEMORY.md。证据`build/x21a-folder-owner-20261106/`。

- **X21A文件夹长帧复现：** 设备当前经典灰格12宫格、已装`ac717a5d…`，沿用原双图标文件夹，未换包或宫格。五轮开／关在同PID 32325，最长GL帧中位61.28／36.54ms，对应CPU中位52.01／28.91ms。打开五次均约60–62ms，主要有持续CPU工作；关闭一次59.10ms中约50.42ms处于内核等待态，未取得阻塞调用栈。不能套用一个共同根因，也不能直接和旧20宫格数值判作提速。旧采样的开路进入原建页及图标准备，关路含缩略图FBO重建。当前开路优先补分段CPU，关闭离群另抓阻塞栈。未改生产代码、APK或MEMORY.md。证据`build/x21a-folder-recheck-20261106/`。

- **文件夹首次建页补测：** X200s当前投影优化包、蓝色20宫格，每轮确认独立冷启动PID与页面就绪后，首次打开首页三图标文件夹并关闭，共5轮。设备时钟录像中首次显著变化距打开命令返回11–31ms，关闭13–26ms；显著变化段约217–233ms，未见首次打开特有冻结，无新增崩溃。仍缺大文件夹及旧慢机样本，未据此更改原版动画时序。生产代码、APK及MEMORY.md未改。证据`build/x200s-folder-first-open-20261106/`。

- **文件夹可见时间补测：** 当前投影优化包、X200s蓝色20宫格、首页三图标文件夹。用同一设备时钟对齐命令前后和带时间戳录像，5开5关的首次显著画面变化在`input tap`命令返回后4–32ms，命令执行前到变化45–80ms。两段时间夹住注入事件附近的延迟，无法替代物理触点时间。60fps重采样下，连续显著变化约217–233ms，未发现该样本中的长时间画面冻结；重采样不用于证明屏幕刷新率或逐帧呈现。保留原动画，不改生产代码。测试只覆盖当前首页文件夹，未覆盖大文件夹、每次进程的首次打开及X21A旧长帧。触摸显示设置已恢复，无新增崩溃。证据`build/x200s-folder-visible-20261106/`。MEMORY.md未改。

- **投影预载按当前材质映射收窄：** 原版`Eb.oh()`按Cell的1–8物理层同步解码。原材质按`Ra.lm()`映射取图，部分配置仅用六个不同层。启动仍为所有页面预载当前会用的层，只略过当前映射未引用的层；完整八层文件和材质缺失时的原`f.hb()`按需解码保留。映射不可用时继续全预载。原版主APK缺失，本轮以clean_raw及既有原配置审计对照，maintained没有可直接移植的同款预载。
- **正常包验收：** 根构建、v1／v2／v3签名及16KiB对齐通过，相对基线非签名成员仅`classes.dex`不同。X200s蓝色20宫格、各五个不同进程、非交错A/B，页面就绪中位2095→1984ms，场景绑定1417→1320ms，首场景帧GL线程CPU1431→1326ms。一次候选缺就绪标记，排除并补采。首屏与首次翻页终态对照正常；各一轮首次翻页最长GL帧13.54→12.97ms，此项仅作相邻回归。候选已留机且APK哈希与工程一致。尚未覆盖运行中映射切换、全ROM或文件夹性能。证据`build/x200s-startup-projection-20261106/`。MEMORY.md未更新。

- **冷启动方法采样补证：** 当前包仅替换诊断DEX后做一次真实新进程启动，2ms采样定位`Eb.oh()`直接解码投影PNG约323ms线程CPU，在线图标文件解码约69ms，GL上传约85ms。图标合成`composePreparedStaticSource`包含约315ms CPU，其中部分子阶段有重叠。原版clean_raw同样在`oh()`遍历页面预载投影。采样用于定位，未证明重复解码或任何优化收益。后续按页核对预载与首次采样顺序。生产诊断源码和构建产物逐字节恢复，正常包回装并核对哈希。证据`build/x200s-startup-owner-20261106/`。

- **冷启动：** 当前正常包、蓝色20宫格、保留数据，5个新进程的首次GL绘制标记中位451ms，页面就绪2137ms。场景创建首帧中位1592ms，其中线程CPU1479ms，后续场景帧约10–13ms。以完整启动日志为准，部分atrace开始前默认HOME已自动拉起，冷启动atrace不用于完整计时。后续对原`ActivityProxy → Eb.Vh()`的首屏图标合成与投影解码／上传分段，定位当前版本可删的同步工作。
- **文件夹：** 同配置、首页三图标文件夹预热后开／关各5轮，最长`onDrawFrame`中位12.56／11.57ms，最长帧对应线程CPU中位11.42／3.21ms。抽查开关前后画面正常，样本未复现此前X21A量级的长GL帧；还缺触点到首个可见变化、动画帧间隔的测量。没有新增崩溃或候选改动，tracing已关闭，正常包留机。证据`build/x200s-cold-folder-20261106/`。MEMORY.md未更新。

#### X200s透明主题开启实屏

- **透明20宫格静置首页换代：** 复用已签名诊断包，与当前正常包非签名成员仅`classes2.dex`不同。X200s同PID 12145、同场景41493480的EGL真实1→2，前后截图抽样区域内，壁纸像素一致，文件夹／Dock／日历最大通道差分别为2／1／1；录像恢复段抽帧未见黑块，崩溃缓冲一致。日志记录活动节点`m`／`H`换代前后均在。正常修复包已回装并核对设备哈希，透明20宫格留机。此项验证透明首页静置恢复，未覆盖主题动画中活动图标切换、展开的文件夹换代或动画覆盖与清理。证据`build/x200s-transparent-egl-20261106/`。

- **开启：** 用桌面设置的透明主题开关，从毛玻璃20宫格开启透明覆盖。录像确认返回桌面后显示系统壁纸，首页文件夹及三枚Dock图标可见。打开文件夹，三个条目正常；随后回到桌面，左右翻页并返回首页，两个页面的图标各自正确。未见该次崩溃。证据`build/x200s-transparent-followup-20261106/`。
- **关闭及相邻主题路径：** 原开关关闭透明覆盖后恢复原毛玻璃20宫格。打开蓝色预览后退出，录像确认回到毛玻璃。重新选择并正式应用蓝色，同PID 7203，录像抽帧可见时钟、日历、文件夹及Dock参与过渡并正常显示，崩溃缓冲无新增。蓝色20宫格和原正常修复包留机。提交后原路径返回HOME播放动画，预览返回仅覆盖提交前取消。动画已开始时的取消或覆盖、透明模式EGL换代和活动图标换代仍未验。未改生产代码或MEMORY.md。证据`build/x200s-theme-closeout-20261106/`。

#### 20宫格主题动画中EGL换代

- **动态天气补验：** X200s保持含天气的第7页可见，毛玻璃→蓝色20宫格，同PID 17898、同场景114820154、同动画Owner，动画active且有33个临时键时EGL 1→2。录像抽帧中天气图标和角标可见，过渡后显示15°C，未见天气图标黑块。主动请求`FINAL`得到`active=false targets=0`及模糊源`absent=true`，崩溃缓冲一致。取消／覆盖分支仍待验。生产代码和MEMORY.md未改。证据`build/x200s-weather-theme-egl-20261106/`。

- **动态日历与清理补验：** X200s蓝色→毛玻璃20宫格，同PID 15123、同场景120134840、同动画Owner，动画active且有36个临时键时EGL 1→2。首页日历在换代后的过渡录像中仍显示6日，前后均为原CalendarView、`ownerSame=true`、`day=2026-310`。主动请求`FINAL`得到`active=false targets=0`及模糊源`absent=true`，崩溃缓冲一致。正常修复包回装且设备哈希一致，毛玻璃20宫格留机。动态天气位于其他页，本次无其过渡画面。取消／覆盖分支仍待验。生产代码与MEMORY.md未改。证据`build/x200s-active-theme-egl-20261106/`。

- **X200s受控复现：** 沿用4×5布局与当前合包的生产渲染代码。蓝色→毛玻璃动画仍在运行时，同进程、同场景完成EGL 1→2，换代后仍有36个临时键。Dock与最终桌面正常，动画结束后临时键清零、模糊源释放，无崩溃。逐帧对照发现首页文件夹仅在注入换代的录像中出现短暂黑块，本项未通过。测试结束后撤回诊断包，核对正常包哈希并恢复蓝色。证据`build/theme-mode20-egl-20261106/`。
- **根因与修复：** 原版反编译参考中，临时立方体通过`ItemInfo.Ne()`采样文件夹前景，`Cell.draw()`进入立方体分支后跳过常驻`FolderIcons.oa()`，主题恢复的`bx()`也跳过文件夹。EGL重建后，立方体因此采样了尚未重绘的前景。在`ThemeCubeCells.draw()`采样前让原`FolderIcons`检查代际并通过既有`oa(true)`补绘。同代走原路径，复用原FBO与几何。
- **修复验证：** 标准构建、16 KiB对齐、v1／v2／v3签名通过。与修复前正常包相比仅`classes.dex`变化。X200s按原路线再次在动画active时完成同进程同场景EGL 1→2，换代后的前四个诊断帧仍为active且有36个临时键。录像抽帧中原黑块消失，最终文件夹与Dock正常，未见该次崩溃。该轮未采到诊断`FINAL`，不据此确认清理时序。诊断包已撤回，正常修复包设备哈希与工程一致，留在毛玻璃20宫格首页。证据`build/theme-mode20-egl-folder-fix-20261106/`。MEMORY.md未更新。

#### 主题切换时Dock静态图标尺寸跳变

- **X200s 20宫格补验：** 沿用设备现有4×5布局与正常合包。蓝色→毛玻璃录像抽帧中，Dock电话绿色图稿在翻转及交接的有效帧宽约40像素，终态同宽。毛玻璃首页与Dock实屏正常，同PID4595，崩溃缓冲为空。验收后恢复蓝色，保留现有宫格、布局和安装包，设备APK哈希与工程一致。只验证该设备该主题组合的正常过渡，未注入EGL换代或取消。证据`build/theme-mode20-followup-20261106/`。

- **根因与修复：** `DockView.a(Z,F)`在创建目标Dock后，把已按Dock尺寸生成的静态前景换成`target/--/`旧式页图稿。X200s三项对应记录中，旧快照344×344、常驻合成前景287×287。`clean_launcher_raw`同样无条件切换快照，maintained保留原目标前缀。移植版已有Dock静态合成器，故仅在目标节点已引用且原TextureManager仍持有该合成纹理时保留它。活动、特殊及缺失前景仍走原快照；保留原立方体节点、翻转、时序与收尾。
- **验证：** 标准构建、v1／v2／v3签名通过，与显存优化包相比非签名成员仅`classes.dex`改变。X200s经典黑→毛玻璃，720×1600录像逐帧对照，电话绿色图稿宽54→62→54变为交接段54，信息三点64→74→64变为交接段64，原翻转可见，最终三个图标正常，无该次崩溃。通话打断的一轮不计入验收。最终合包设备与工程SHA256一致，证据`build/theme-offscreen-foreground-20261106/`。动画中EGL强制换代、20宫格、其他主题组合和故障ROM不由此代验。MEMORY.md未更新。
- **后台打断恢复：** X200s正常合包SHA256与工程一致。蓝色→毛玻璃立方体已在录像3.33–3.67秒转动，3.83秒系统设置开始覆盖桌面。约2秒后按HOME，录像6.00秒起重新出现中间态，6.67–7.83秒完成毛玻璃交接，首页背景及Dock正常，同PID21594且该进程崩溃缓冲为空。该路线验证后台打断后继续完成，未触发明确取消或确认EGL换代。验收后恢复蓝色，当前包留机，未改生产代码。证据`build/theme-interruption-followup-20261106/`。

#### X200s主题往返显存增长：纹理归属诊断

- **保留的局部修复：** 原版`ChangeThemeHandler.bx()`会为非当前页预上传旧式前景，X200s每次65张。当前移植版部分Cell已有存活的`#raster`前景。本轮仅对非当前页、静态非黑白、当前生成纹理存在、原模型能用同一ItemInfo和有效图稿字节重载的Cell，释放旧式键后跳过重建。若后续材质请求旧键，沿原`f.hb→f.s→Aa.g→e/s.c`解码同一数据。保留当前页、Dock、活动及特殊图标原生产链；对照`clean_launcher_raw`的`bx`及maintained的`loadIconForThemeChange`，原包文件当前缺失。
- **配对真机验收：** 根`build.bat`及v1／v2／v3签名通过，候选非签名成员仅`classes.dex`变化，X200s Android17保留数据安装后哈希一致。两包冷起点GL mtrack 364020／364172 KiB，回毛玻璃598432→523384 KiB，总PSS 995204→916537 KiB。首次左翻SurfaceFlinger呈现间隔p95 8.568→8.517 ms，最大16.660→16.654 ms；首页、第二页及Dock对照每通道最大差超过20色阶的像素为0，无该次崩溃。此次一次配对、不外推长稳及其他主题／宫格／ROM。改善约73 MiB GL及77 MiB总PSS，剩余首轮增量仍待归属。证据`build/theme-offscreen-foreground-20261106/`。

- **预览与实际提交分离：** X200s正常包同PID5928，冷进程毛玻璃首页GL mtrack 363088 KiB、HWUI 47.10 MiB。只预览经典黑后按HOME，主题窗仍在后台，GL mtrack 404696 KiB、HWUI 101.78 MiB。重新进入并返回退出主题窗后，ViewRoot由2变1，GL mtrack 329680 KiB、HWUI 46.87 MiB。随后用「设定」自动回桌面，经典黑和毛玻璃各只剩1个ViewRoot，GL mtrack分别543680和552856 KiB。空闲后毛玻璃HWUI已降至46.98 MiB，但GL mtrack仍547792 KiB。两项计量范围不同，不互相扣减。预览窗口和可回收HWUI缓存无法解释实际提交后的主要增量。证据`build/theme-preview-control-20261106/`。
- **纹理注册归属：** 复算旧日志的EGL代际／GL编号，跟踪到的存活位图纹理面积从约208.96增至246.16 MiB（按RGBA基准面积估算，未计驱动对齐及mipmap），未见同一对象覆盖未删除编号。X200s同PID12516的注册诊断在两次提交中分别记录187及165次已上传对象注册，均接收，无拒收；各有65个无目标前缀的旧式`_fore`键，对应`ChangeThemeHandler.bx()`的非当前页预上传。原版保留该预热链，maintained亦保留按键接管，后续优化须先核对延后上传对首次翻页的影响。诊断包已撤回，正常包及工程产物哈希一致。证据`build/theme-owner-audit-20261106/`。本轮无生产修复，GL mtrack剩余差额仍待归属。

- **真机证据：** X200s Android 17安装仅`classes.dex`增加`TextureAudit`日志的临时包，保留数据、同PID14113完成毛玻璃→经典黑→毛玻璃。稳定GL mtrack为340436→503684→547272 KiB，回到同主题增加206836 KiB；画面正常。带`target/--/`的临时主题纹理在同一GLThread、EGL generation 1下执行`GL_DELETE`，最终未留存此类纹理；两次`t_blur_anim_background`也均删除。按Java纹理对象追踪，B及A2阶段新上传而未见删除的对象合计约63622 KiB（宽×高×4估算），包含当前主题正常使用的纹理，不能解释全部GL mtrack增量；15次`RELEASE_NO_GL`主要是未生成GL纹理的按钮／文件夹背景。GL mtrack还含FBO、缓冲及驱动分配，不能据此判定泄漏或归咎本批主题修复。日志、截图、分析脚本及临时包在`build/theme-texture-audit-20261105/`。
- **恢复与边界：** 诊断源码及根目录构建产物按测试前哈希逐字节恢复；X200s重新安装正常包，设备APK及根包SHA256均为`ac717a5d41e4665ad3904d360525592d0fe1e1b82f3e899f4cd3e0192cad5245`，毛玻璃首页实屏正常。未改生产逻辑、清数据或改变布局。下一次只追踪RenderTarget／FBO／驱动对象生命周期与同一场景的稳定GPU读数，确认归属后再决定修复；不对已经正常删除的临时主题纹理做猜测性重构。
- **FBO归属补证：** X200s临时包仅`classes.dex`加入`N(RenderTarget)`的CREATE／DELETE日志，同PID30441完成毛玻璃→经典黑→毛玻璃；GL mtrack为340660→538544→505028 KiB，同主题终点高164368 KiB，但从B及A2阶段创建而最终仍有效的RenderTarget仅2个、按RGBA面积约704 KiB（当前毛玻璃背景及文件夹前景）。日志显示两阶段创建76次、DELETE调用229次；重复DELETE含已无GL编号对象，不能当成229个实际FBO删除。此证据排除“仍存活的普通RenderTarget附件直接占用全部增量”，尚不能区分其他纹理／驱动保留分配，不能据GL mtrack单独下泄漏结论。临时包已撤回，正常包设备哈希与根包一致，毛玻璃首页保留；证据`build/theme-fbo-audit-20261106/`。生产源码／构建产物恢复测试前哈希，未改核心逻辑。
- **旧版本核对及正常包连续两轮：** Git历史中的主题提交`e195b6e8`修首次切换动画竞态，`b2f46220`／`4261056c`修主题、壁纸和设置状态；没有“GL mtrack往返增长已修复”的代码或真机验收记录，旧版不能当成此项已解决基线。X200s恢复正常包后同PID32639、毛玻璃起点376848 KiB；第一轮黑533128→毛586216 KiB，第二轮黑542500→毛571328 KiB（各稳定约18秒），第二次同主题较第一次下降14888 KiB，首页、Dock实屏正常。这否定本样本“每轮必定累加约200 MiB”的假设，不证明长期有界或解释首轮高水位。此前临时主题纹理和FBO已核对释放，故不对原版管理器做猜测性全局清理或大重构；首轮峰值／长期压力留作独立优化范围。

### 2026-11-05

#### X200s 智能高刷：在线 Gate 3 预检停止

- **只读实机结果：** V2458A 当前为 Android 17/API37、`PD2458C_A_17.2.11.2.W10`；Launcher 已安装包与工程正常签名包 SHA256 均为 `ac717a5d41e4665ad3904d360525592d0fe1e1b82f3e899f4cd3e0192cad5245`，版本 1.6.0-T/34，前台进程 PID31282。设备 `vivo-services.jar` SHA256 为 `59201b0570b056bb955133061b9af600613f220700a73c8405a046419ae2541b`，与离线协议样本一致；`rms` 服务存在，内屏支持 120/90/60Hz。系统 peak_refresh_rate=120 不能单独证明当前为智能模式。
- **停止原因：** `dumpsys rms --display --window-settings` 仍被系统 `allow_dump` 门控；`jp.androplus.vivohz` 0.5.0 已安装且进程及 AppSwitchService 正在运行，SurfaceFlinger 只读快照为 120Hz。无法排除 HiHz 活动或潜在重申票，也无法从当前 120Hz 取得桌面智能模式 90Hz 的干净 A 基线。遵照 Gate 3 前置条件，未制诊断包、未提交 RMS 请求、未更改 HiHz／刷新率设置、未安装或重启。当前高刷问题未修复，需有可观察且无干扰票的基线后再进入有限票验证；不以本次 120Hz 快照宣称解决。

#### 主题切换中EGL恢复：正常包留机及图标交接回归

- **正常包真机回归：** 按用户指示，两机保留数据安装同一正常构建包，安装后回拉SHA256均为`ac717a5d41e4665ad3904d360525592d0fe1e1b82f3e899f4cd3e0192cad5245`，与根`build/launcher-signed.apk`一致；诊断包未留机。X200s及X21A各完成一次经典黑→毛玻璃→经典黑正常往返，首页、Dock实屏正常且各自进程在往返期间保持同PID。X200s最后一次连接时PID31282、经典黑，随后设备断开；X21A测试时PID24428，后续仍连接且Launcher进程存活。没有清数据、改壁纸、布局或默认HOME。截图及回拉APK位于`build/theme-transition-x200s-20261104/prod-x200s-*`和`build/theme-transition-device-20261104/prod-x21a-*`。
- **回归夹具：** 既有`tools/tests/icon_metadata/run_generated_recovery_tests.py`原只抽取旧恢复方法，新增键合同后无法编译。现补入实际`sameRasterExceptShadowSpec`方法与原Dock／SceneNode替身，51项执行检查通过，覆盖相同键、仅阴影规格变化、Dock Owner、投影变化拒绝和旧来源分支；静态纹理Owner检查6项通过。`git diff --check`通过。此夹具不替代真机画面；动画中取消／覆盖、20宫格、透明主题、内存峰值及跨ROM尚未验。`MEMORY.md`未更新，未提交／推送。
- **X21A主题预览取消及HOME紧邻提交：** 测试前实屏为毛玻璃／第二页，PID26857；系统`launcher_theme`键为null，故以主题选择页“毛玻璃 当前”与实屏为准。经典黑预览页按BACK退出后仍为毛玻璃；随后提交经典黑并立即发送HOME，录屏、日志和稳定桌面截图均保留，最终经典黑图标／Dock无可见黑块且PID未变；再经原选择页恢复毛玻璃并回到原第二页，PID仍26857，图标／Dock可见正常。前后内容区域因动态内容和模糊背景不同，不记逐像素一致。录屏未与`t`的`active`状态同步，不能证明HOME命中动画中途或取消回调已清除所有临时纹理；前后两份meminfo也不是峰值／回落曲线，不据此关闭计划的取消／覆盖及内存项。未改生产代码、APK、用户布局或默认HOME，设备临时录像已清；证据`build/theme-cancel-20261105/`。
- **X200s新增路线：** 当前正常包／Android17，经典黑下预览毛玻璃后BACK＋HOME，原主题与同PID31282保持；随后经原主题页提交毛玻璃并约252ms内发送HOME，录屏及最终截图显示首页普通／活动图标和Dock正常、无可见黑块，PID仍31282。毛玻璃按用户“正常则留机”的指示保留。没有同步记录动画`active`与临时纹理最终键数，本样本只确认紧邻提交返回及最终画面，不等同动画中途取消／覆盖或资源峰值验收；录像与截图见`build/x200s-preflight-20261105/`。未修改生产代码、APK、布局或默认HOME。
- **X200s内存A/B/A及静态归属：** 同PID31282的毛玻璃首页稳定读数GL mtrack 665264 KiB／PSS 959262 KiB；经原主题页切经典黑，25秒后GL mtrack 770664 KiB；再切回毛玻璃、25秒后GL mtrack 875848 KiB／PSS 1215184 KiB，较首个同主题读数增加210584 KiB GL mtrack。三次实屏图标与Dock正常，最终保留毛玻璃。过程中的`dumpsys meminfo`约1.5秒一次，只是采样最高值，不是GPU瞬时峰值；未取得纹理键／GL ID归属，不能把增长直接判为泄漏或归咎本批修复。静态核对`q.onComplete`删除模糊源、`l.onComplete`清`theme-anim`、`k.run`执行`Ea.Is()`标记`target/--/`删除，`q.1.smali`与clean_raw逐字节相同；`Ea.ab()`走`Da.Ka(true)`后移除描述符。无证据跳过原清理或全局清纹理，暂不改生产代码。后续只需一份纹理键／GPU对象归属及删除时GL线程／context证据，定位增长来自临时主题资源还是常驻图标缓存；证据`build/theme-memory-x200s-20261105/`。

#### iQOO Z8翻页串图：现场采集准备

- **当前边界：** 旧Z8视频只有转动中图标区域串图、停稳后恢复，拍摄时的APK哈希未取得，且早于后续Mesh／纹理／FBO修复。对照clean_raw，当前`PageRenderTarget(D)`、Renderer队列`J`、批量材质`r/t`逐字节相同，`PageWithRenderTarget(ka)`仅有无关主题ID差异；maintained继续使用原页面目标结构。原主APK当前缺失，不称已重新核对原包。当前仅X21A在线，用户确认Z8暂不能连接；不据旧视频重构原页面链或把其他机通过写成Z8修复。
- **准备／验证：** 新增只读主机工具`tools/capture_page_flip.py`，按指定序列号记录安装包SHA256、ROM/API、GPU驱动、显示与动画设置；采集模式同步保存录屏、前后截图及图形错误日志，只清理由本工具生成的设备录像。`py_compile`通过；X21A/API28预检取得已装／本地包一致的`ac717a5d…cad5245`及Adreno 512，10秒录制链路自检产生录像、截图和日志，前后Launcher PID均26857，设备临时录像已清。未切换动画、安装或修改系统设置；这不是Z8复现，也不能观察内部源纹理／FBO。证据`build/page-flip-preflight-x21a-20261105/`及`build/page-flip-capture-smoke-x21a-20261105/`。
- **剩余：** Z8上线后先核当前APK哈希并分别录默认／百叶窗真实异常帧；若仍复现，再在同帧区分图标源、整页目标与最终采样的第一个坏Owner，才决定最小代码修复或有界重构。生产代码、APK及`MEMORY.md`本批未改；未提交／推送。

### 2026-11-04

#### 自适应刷新率：第一阶段审计及Gate 3离线协议／有限诊断设计

- **审计／结论：** 以实际工作区定位Bridge中的Window／Surface请求及两处Surface生命周期调用，当前无交互空闲释放；未找到任务书预设的AnimationFrameRateController／EMA／144Hz固定档位，现有Eb真实时间差和文件夹独立换算必须保留。最新标题／语义基类／uinput候选已补验撤回，更正此前口头评审“标题待测”的旧状态，不重做既有同参数实验。原主APK当前缺失，以clean／clean_raw和maintained作参考，未声称重新核对原包。
- **新机制／边界：** 本地留存X200s服务Smali确认支持真实进程归属登记、duration>0系统定时释放及进程扩展重置清理链；这只是RMS可回收请求的新验证假设，不证明普通Launcher调用可用、实际120Hz或异常退出已验。REA拒绝JAR后直接读取既有解码，没有改名冒充APK或新增工具。后续先核协议和有限租期／进程归属，不照搬caller=0长期FixRate，也不为此新增逐帧请求或轮询。
- **Gate 3离线交付：** 核对RMNative的23／24／26／31／36及包装调用链、V2完整13个int布局；acquire／release无返回生效确认，方法链未见UID校验不等于SELinux／普通APK已可用。确认caller进程归属、client状态／后台释放、duration毫秒uptime租期与死亡清理；冻结不等于死亡、Surface无RMS自动归属。上游HiHz源码固定到dafa514f并比对，未复制其caller0／零时长／flags14长期票。新增[协议与诊断设计](../compatibility/RMS_GATE3_PROTOCOL_20261104.md)及证据账本：唯一候选为真实caller=client PID、内屏vendor index、120Hz／8000ms、priority=-1、reqStates0x409、flags0x10000；先准备原包及只释放恢复手段，A–F同参数无续期，失败即停。仅离线设计准入，在线普通APK访问、干扰票排除、显示索引及恢复可观察性前置条件未满足，不制诊断APK。本轮无ADB调用或真机操作，不重复Gate 1／2，不宣称修复或正式集成。
- **验证／文件／风险：** ADB只读清单仅X21A及模拟器，X200s不在线，未安装／输入／改设置或发厂商请求。新增[第一阶段报告](../compatibility/ADAPTIVE_REFRESH_AUDIT_20261104.md)及索引；生产代码、构建产物、用户已有修改保留，MEMORY.md未改。报告列出后续受控A/B及释放／超时／异常死亡准入条件；完整动画Owner契约、目标机高刷／功耗及跨品牌验收尚未完成，不宣称修复。

#### 主题切换中EGL恢复：X200s受控场景通过，扩大验收待补

- **真实故障：** 用户授权X21A临时主题及诊断包并恢复。第一份稳定场景遍历诊断误读主题拆卸中的空文件夹Owner、自身退出且未执行EGL丢失，该样本作废。修正诊断后，PID21546／scene143909199在原动画active、26个target键时真实context1→2，崩溃栈为t_blur_anim_background缺失。逐步候选后续又分别暴露target主题back1.png及原bx的target图标快照缺失，说明三类源不能用普通asset路径统一恢复；局部解除异常不等于整项修复。
- **撤回：** 最后一份快照保留候选仅构建、未部署。用户指出崩溃后立即停止设备实验并回装直接测试前正常包；theme/t.1.smali完整恢复本批前内容，mymaterial/f.1.smali只撤销本批新增分支，诊断HomeCompat恢复，既有修改保留。未通过候选隔离在build/theme-transition-audit-20261103的candidate-unverified文件，不是当前产品实现。不关闭动画、限制页数或吞异常掩盖缺口。
- **恢复：** 正常1.6.0-T／34安装成功，拉回SHA256与测试前一致：5731f8ee37291f9f93afc905b258536f27c5fc6c4970961c54659ee4e6901f77；短时检查PID24666保持、崩溃缓冲无新增，经典黑首页y90以下与测试前逐像素一致，原Dock及用户时钟＋日历文件夹保留。不清数据、不改壁纸／权限／默认HOME、不操作另一台设备。仅定点清理本批设备请求／日志／录像，原同名文件如存在则还原；崩溃后误录其他应用的本地画面已删除。证据见[正常包恢复](../../build/theme-transition-audit-20261103/emergency-restore-proof.json)与[画面及清理](../../build/theme-transition-audit-20261103/rollback-state-proof.json)。恢复后同工程另一任务新增代码并重建根APK，保留其改动，不再覆盖根产物；不再假定设备与根产物一致。
- **当前状态：** 本项未修复，本轮不再向用户手机安装诊断包；后续先离线统一核对三类源及原清理边界，不继续逐个崩溃试错。仅更新日志与专项计划，MEMORY.md未更新，未提交／推送。
- **续查三类源（仅离线）：** `Da.bind`在`Tb(true)`的首次上传后回收`mBitmap`；EGL换代后`Ea.bb`会移除没有留存像素的旧描述符，调用者必须由原生产者重建。`t_blur_anim_background`由主题`t.e(Bitmap)`对输入位图缩放／模糊生成，随后输入与中间位图均回收；`target/--/Textures/.../back1.png`由`t.d(theme,...)`从目标主题`mResources.getAssets()`读取，键前缀不是AssetManager路径；`target/--/..._fore`由`t.bx()`从ItemInfo图稿和活动图标合成，`Sf()`仅在`it`为真时调用`bx()`。正常完成由`Ea.Is()`清目标前缀、`q`清模糊过渡纹理；不能在换代时提前执行完成清理。三类源的重建时机与动画继续／完成交接尚未统一证明，因此不改生产Smali、不构建或安装；本次仅静态审查，原APK文件当前缺失，不能称原包重新核对。下一步需先确认原动画恢复入口能否在首次绘制前重跑三生产者，且不会改变`it`／主题提交顺序。
- **恢复合同补充：** 已找到模糊输入的`t.s(v)`与`e/s.l(null)`两条原分支，并核对主题`t.a(EGLContext)`把主context交给原`Z`主题工作线程。写入[主题EGL恢复合同](../compatibility/THEME_EGL_RECOVERY_DESIGN.md)，明确三生产者、代际门、完成／取消清理和验收；未证明重新读取等同动画初始快照或首次重绘前可统一调度，因此没有把全目标Bitmap保留候选接入生产。本轮未构建／安装，未关闭故障。
- **有界候选（本日后续）：** 在原`t`内新增恢复入口，仅当`et`／`gt`、活动动画`st`和目标主题`nt`均存在时重跑原`t.d(nt,true)`与`bx()`；`vc.onSurfaceCreated`只在EGL代际大于1、交接主context之后调用，不重启`Sf()`。`t.e(Bitmap)`只将单张模糊输出设为上传后暂留，复用原`q`清理，不保留整套目标背景。根`build.bat`成功，apktool Smali与Java编译、v1／v2／v3签名及badging 1.6.0-T／34通过；主题状态49项与图标交接44项邻接检查通过，`git diff --check`通过。原根构建产物已先复制到`build/theme-transition-local-baseline-20261104/`，本次候选未安装；X21A仍保持之前的正常包。未验证动画中真实EGL、画面、内存峰值、取消／连续切换；候选不可称已修复，`MEMORY.md`未更新。
- **真机验收失败及撤回（历史候选）：** 用户明确授权X21A测试，先拉回安装包并核对SHA256 5731f8ee…e6901f77；只操作该设备。诊断包仅classes2.dex与有界候选不同，vivo安装确认后拉回核对。经典黑→毛玻璃原动画active、26个target键、同PID12196／scene143909199、EGL 1→2，模糊Da保留85×141位图；第一帧后仍发生`target/--/4_com.smartisanos.launcher_fore`缺失崩溃。源码`cx()`在无需重载图标数据时可设`it=false`，而跨代快照仍需恢复；本候选把`bx()`绑在`it`上是已定位的门控缺口，不证明其他源及取消链通过。第二版解除`it`门控，PID13591／同scene动画active及26个target键、EGL 1→2，第二帧仍因同一键缺失崩溃。离线确认`Ea.a(key,Da)`遇非空旧对象跳过注册，原生产者重跑也不能替换旧代描述符。第三版先移除旧`target/--/`描述符、再调用原`d(v,true)`和`bx()`，构建与签名通过；X21A首轮因ThemeChooser早于Launcher场景建立而在首代`UnlockAnimationXML`空Camera崩溃，未得目标样本。用户指示改在X200s测试，先备份其原APK 9a439c87…1933952及首页。X200s Android17经典黑→毛玻璃动画active、28个target键、同PID16295／scene89706444 EGL 1→2后无崩溃，但真实画面Dock三图标变黑方块；`ICON_RETAINED_TEXTURE_UNAVAILABLE reason=owner_or_key_changed`对应Dock itemId 11／3／30。再按原`DockView.Fo()`补找真实Cell，PID21661／scene259750174同场景仍有三黑块与相同告警，说明仅清旧target并重跑生产者、补查Dock列表不足以恢复完整引用链。`clean_launcher`原`t.bx()`／`d()`同结构，maintained DockView亦引用target前缀；原APK文件缺失，未宣称已重核原包。所有旧试验源码及根APK四产物撤回至本批前备份，诊断Java哈希恢复；证据见`build/theme-transition-device-20261104/`及`build/theme-transition-x200s-20261104/`。X21A与X200s均回装各自测试前APK并拉回核对全SHA256相同，恢复经典黑；X21A首页y90–1880逐像素一致，X200s首页／Dock实屏恢复且图像均值差小于0.1色阶、PID23338存活；设备端诊断请求／日志已定点清理。未清数据、壁纸或默认HOME。
- **新候选与本轮验收：** X200s日志中的Dock三项完整旧／新纹理键仅`shadowSpec`段不同；`reloadRetainedForegroundTexture()`生成新键，但原前景SceneNode仍引用旧键，构成三黑块直接原因。候选只在其余键段完全相等时从原桌面或Dock定位Cell、调用原工厂并重绑该节点；主题恢复继续仅移除旧`target/--/`描述符并重跑原`d()`／`bx()`，模糊源保留至原完成清理。根`build.bat`及v1／v2／v3签名通过，正常包SHA256 `ac717a5d41e4665ad3904d360525592d0fe1e1b82f3e899f4cd3e0192cad5245`；诊断包仅`classes2.dex`不同。X200s经典黑→毛玻璃动画active、28键、同PID25594／scene134124418 EGL 1→2后，Dock itemId 11／3／30记录`ICON_RETAINED_SHADOW_KEY_REBOUND`，最终实屏三图标正常，状态`active=false targets=0`且模糊源absent，无该次崩溃。证据见`build/theme-transition-x200s-20261104/shadow-key-final-audit.txt`及`shadow-key-home-after.png`。结束回装测试前APK，拉回SHA256 `9a439c8713e87b9021e4510749a3cca6db2d44006dc44bb5a2eb9d6eb1933952`一致，经典黑首页／Dock实屏正常、PID27429存活；未清数据或改壁纸／默认HOME。当前候选源码与正常包保留；取消／连续切换及内存峰值等仍待验，诊断包不可发布。`MEMORY.md`未更新。
- **X21A原崩溃样本复验：** 安装同一诊断候选前先拉回原APK，SHA256 `5731f8ee37291f9f93afc905b258536f27c5fc6c4970961c54659ee4e6901f77`与备份一致；等待Launcher场景建立后启动主题选择，避免旧首代空Camera样本。经典黑→毛玻璃动画active、26个target键、同PID21030／scene143909199 EGL 1→2；最终主题及Dock实屏正常，PID存活，`active=false targets=0`、模糊源absent，未见本次崩溃。证据`build/theme-transition-device-20261104/x21a-shadow-final-audit.txt`及`x21a-shadow-result.png`。结束回装测试前APK，拉回SHA256仍为`5731f8ee…e6901f77`，恢复经典黑及原首页／Dock，PID23096存活；定点清理诊断请求与日志，不清数据、壁纸、布局或默认HOME。两机受控场景通过；取消／连续切换、透明主题、20宫格组合、内存峰值和跨ROM仍待验，诊断包不可发布。


#### 无ROOT应用返回图标动画：S1协议／开关落地，真实图稿几何仍阻塞

- **范围／根因：** S0已核对10月14日Nova／Lawnchair／OPPO历史及失败壁纸实验，设计见[实施设计](../compatibility/GESTURE_NAV_CONTRACT_IMPLEMENTATION_DESIGN.md)。原LauncherHomeCompat只有诊断；S1复用其CREATE／NEW_INTENT及既有Renderer回调，新增HomeGestureContract（协议值／有界会话）、HomeIconTarget（只读精确目标查找）、HomeIconGeometry（纯坐标运算），没有第二套Manager／Service或SMEngine改动。图标收拢、早段壁纸及Recents异常继续独立，不拿旧实验当新验收。
- **实际实现：** Android11+消费并校验component／user／Message／replyTo，保持原HOME字段；requestId、callback token去重、1000ms仅取消期限、一次GL采样、主线程复核和copyFrom保留回调关联。锁屏、旋转／尺寸、Surface／scene换代、新Intent、关闭开关及销毁取消旧请求，冷启动可等待稍后就绪的原场景。OCD按指定文案新增默认false键launcher_home_icon_animation_enabled，写入复用原设置持久化，单独取消，不触发原设置重载；关闭／无合同不创建Handler或GL工作。S1未引入SurfaceControl／FloatingIconSurface。
- **明确阻塞／影响：** 普通可见页与Dock按ItemInfo及ProfileRepository用户精确查找已接通，但唯一目标仍返回native_artwork_geometry_unverified。e.s只用native两组角点生成矩形，sc节点可进入离屏target／viewport，图稿主体与含阴影素材／最终合成的映射未获证明。纯几何函数只接受已证明的图稿四角，不能把其合成输入测试当12／20、图标包或自定义尺寸真实几何通过。**当前产品即使打开开关也不会发送真实坐标，尚不能产生本功能的可见收拢改善**；不重绘／隐藏原图标，不改变原HOME恢复。证据 `build/gesture-nav-s1-20261104/native-geometry-blocker.json`，含具体源码入口；原版APK当前路径缺失，未重新反编译。
- **自动化／构建：** tools/tests/gesture_nav编译完整四个产品类，用受控Android服务／场景替身验证177项协议、字段复制、过期／重复、新旧回调、模型／Dock查找、数学变换及生命周期；消费去重与期限两份负控副本按预期断言失败。真实RectF发送仅由测试反射注入产品完成入口，产品无测试注入Intent，不能等同系统接收／采用。根build.bat最终构建、v1／v2／v3签名、16KiB ZIP对齐及1.6.0-T／34检查通过；设置资源内ID／文案、DEX内产品类及无测试入口检查通过，Manifest与native库和基线相同。APK SHA256 `8172ddacb80762e8db1e7b9aac0ff12274a24df64a8d0e403c1039ce96d5838d`；输出与证据统一在 `build/gesture-nav-s1-20261104/`。该APK构建自含用户原有Smali变更的实际工作区，非干净HEAD独立包；相较先存APK变化为classes.dex、classes2.dex及设置资源，不能将全部二进制差异归因于S1。
- **回滚／剩余：** 开始前实际源码及四份原APK产物保存于证据目录before；只含本批增量的s1-increment.patch经git apply --reverse --check检查，可撤销本批产品／测试／文档，不混入既有改动；暂存区未主动修改，未提交／推送。原已安装设备未操作，本次没有ADB安装、手势或系统设置变更。Android8–10真实ART兼容及vivo／OPPO／小米等ROM、native图稿边界、系统采用及动画改善均未验；需先闭环几何与授权真机A/B/A，S2准入不成立。MEMORY.md未更新；本问题当天记录合并在此，未另加流水。

- **真实几何专项（同日补充）：** 按用户新授权启动现有Pixel_6_Pro／API36虚拟机，保留数据安装一次性HomeGeometry诊断。复用GL帧读取首个可见普通Cell及现有Dock，不改SMEngine；Log tag关闭时不扫描。新增HomeGeometryDiagnostics及离线overlay_geometry.py，HomeCompat仅接一次恢复采样；受控测试177项仍通过，诊断类在该JVM套件为替身，真实native另由模拟器验证。原生方法对NaN预填的12数只写前6数（两个XYZ），相机sc0位于合成局部、Cell投影位于屏幕真实位置。结合实际192图稿／246纹理与原合成偏移(差值/2,差值/4)，静态12宫格候选为[84,229.5,276,421.5]；与蓝色圆形彩色轮廓差2／2.5／2／1.5px。轮廓不是设计边界，不据此开生产门。20宫格、Dock普通图标（原Dock仅设置）、旋转及最终矩阵仍未验；生产仍回退，系统采用／动画A/B/A未验，S1未完成，S2未进入。证据及叠加图见 `build/gesture-geometry-20261104/`。构建曾因首轮安装过早重叠发生文件占用，随后独立签名检查／重新安装及拉回哈希确认诊断包一致，16KiB对齐通过；未把有占用警告的构建exit0单独当签名证明。原模拟器版本码33，普通回装被拒后用-r -d保留数据恢复成功并核对原包哈希；诊断tag恢复空，未操作X21A或V2458A、未改原布局。

- **有限生产接入（同日合并）：** 按用户本轮要求将已采集12宫格普通静态图稿数据接入HomeIconTarget→HomeIconGeometry→HomeCompat→Message回复。准入仅限12／100%／DEFAULT圆形普通静态合成纹理，父链静止、单位缩放、rotation／skew为零，Camera与Surface尺寸相同、单位Cell投影及相同深度、真实纹理／布局尺寸一致，Surface原点0／旋转0／自身无缩放；其他目标继续回退。尺寸来自LayoutProperty与真实纹理、原合成取整及偏移，不写相机RectF或固定边长。根build.bat、v1／v2／v3签名与16KiB ZIP对齐通过，1.6.0-T／34；候选SHA256为3f71848faf1f867b5f636ac8d5351c455596b3ccd82e9cf67628ef623215c89f。187项受控测试通过，含实际resolver→原GL采样入口→Messenger完整链路，不注入RectF；记录GL数据由替身重放，不是本轮真机采集。上批12宫格相机轮廓误差沿用2／2.5／2／1.5px，仅此样本；不同图标、图标包、20、Dock、自定义缩放未扩大验收。本轮未继续设备操作／安装，系统采用及A/B/A视觉改善待用户授权，S1仍未通过、S2未进入。源码基线、构建／签名及回退补丁见 `build/gesture-production-20261104/`；MEMORY.md未更新，原有改动保留，未提交／推送。

- **最终系统采用验证（同日合并）：** 仅操作明确授权的emulator-5554／API36，先保存当时安装原包43a8f180…6f0f2e及设置／UI状态，候选安装后拉回SHA256核对为3f71848f…15c89f。真实相机组件、同一12宫格布局及首次启动定位说明屏，关闭A→开启B→回关A2各3次底部250ms上滑均由前后topResumedActivity确认APP→HOME；HOME键仅准备。B三轮收到有效合同并通过生产几何，发出RectF(83.99994,229.5,275.99994,421.5)，收到至发送162.2／163.8／130.4ms。没有系统接收确认；B录像仍向中下部缩小消失而非左上相机目标，与关闭组未见有意义改善。证据为应用日志＋真实手势录像及30fps重采样彩色窗口轨迹，非系统TargetRect／面板present证据，不宣称系统绝未处理任何回信。单轮核对position字段及copyFrom未发现明确格式错误，缺接收／动画结束时间对齐，原因保留未知，停止试改；不改几何、不重建APK、不开发S2。首次回关未生效组保留为invalid-A2-still-on并排除，确认UI关闭后重录有效A2。完整原视频A／B／A2、B-protocol-only.log、轨迹图、哈希及result.json在 `build/gesture-acceptance-20261104/`。结束用本批实际原包-r -d保留数据回装并拉回核对哈希一致；UI开关关闭，System／Global与log tags还原，临时远端视频／XML清理。新建的应用私有false偏好可能保留（与原未设定同为有效关闭），未清数据；未改HOME Role、导航或布局，未操作连接真机。本环境S1未通过，S2不准入；系统收到协议／Launcher成功发送／系统采用分别记录，壁纸早段空档与Recents长稳不由本轮代验。MEMORY.md未更新，未提交／推送。

- **有界finish确认实验（同日合并）：** 用户明确同意后，仅HomeGestureContract新增默认关闭的HomeFinishProbe log-tag诊断：回信附带独立ParcelUuid／requestId的可选finish Message，静态Messenger无Activity引用，最多4条／3秒清理，不加Surface、不动图标几何／支持范围。193项受控测试、根构建、v1／v2／v3及16KiB对齐通过；仅emulator-5554保留数据安装，拉回核对本次APK b75bc08a…183607一致。三次真实相机→底部上滑均收到有效协议／发送原RectF，且收到匹配FINISH_ACK 3/3，发送到ACK约24.0／25.2／473.4ms；结合已核对系统accept→maybeSendEndMessage代码，确认本轮通过UUID／弱Consumer校验并进入accept，可排除本轮回信完全未到达／被token拒绝，不能倒推上批旧轮。此次收到到发送539.7／494.1／213.2ms，较上批130–164ms不同；ACK到达时间不能证明accept时刻或该时刻spring.isEnded，不认定三次均为迟到。录像仍向中下部消失，未见朝相机目标收拢；系统接受消息与可见目标采用继续区分，S1未通过、S2未进入，不继续试改。证据 `build/finish-probe-20261104/` 含Probe.mp4、probe-only.log、service-dump、轨迹、result.json及增量回退补丁。结束恢复实际安装前原包43a8f180…6f0f2e并拉回逐字节哈希核对，UI开关false、系统键及三个诊断tag恢复，远端文件清理；未操作真机、HOME Role／Quickstep／SystemUI／布局不变。生产几何两源码哈希前后一致；MEMORY.md未更新，未提交／推送。

- **暂停收尾（截至2026-11-04）：** GestureNavContract移植暂停开发。协议收发、限定图标几何、系统finish回调均已验证，未观察到系统动画采用目标坐标，S1未通过，S2不启动，具体阻断点仍未确定。正式设置入口及绑定已移除；HomeCompat的HOME_ICON_EXPERIMENT_AVAILABLE=false使遗留开启偏好也不能启动会话，几何诊断受同门控；关闭时不启动额外GL采样、图标遍历、Messenger或回调Handler。保留协议／几何／诊断代码，193项测试及A/B/A／finish证据冻结，不重复构建／安装／时序／几何实验。暂停前源码与四阶段增量补丁、冻结测试结果保存于 `experiments/gesture-nav-20261104/experimental-source-before-pause.zip`；证据哈希索引及恢复说明同目录，收尾增量补丁单独保留。静态核对XML入口移除、绑定移除、编译门控及证据哈希、Python语法和diff检查；不把这些检查当新APK或真机验证。本项与OPPO早段壁纸闪回、vivo最近任务异常分别保持独立，后两者未由本项修复。后续仅获得新的系统动画目标更新证据才重新评估。MEMORY.md未更新，既有用户改动保留，未提交／推送。

### 2026-11-03

#### 主题／壁纸临时纹理：完成调用与交接审查，中断恢复仍待受控验证

- **实际入口：** 普通设置选主题仍调用原ChangeThemeHandler，不是全部走冷重载；设置选壁纸经Eb.lh合并待处理事件，再由zb生成背景。四指换壁纸是另一条a.n链，依赖Smartisan wallpaperprovider；当前ADB仅连接X21A，包查询未发现该provider，不能把普通设置换壁纸当作四指路径已经运行。未安装替代provider或改壁纸。
- **所有权结论：** 四指路径的texture_back_anim／t_blur_background_anim与主题路径的t_blur_anim_background不是同一个键。a.l先释放生产节点，按透明模糊条件将输出转交texture_back_anim；a.m完成回调再转交正式background.png及必要的t_blur_background，最后cb只移除临时别名。不能将cb改成ab，否则会释放已被正式背景接管的同一个Da。主题正常完成沿l→k调用Ea.Is释放target/--/，再提交主题；原q负责相应主题过渡背景清理。这里只确认正常完成路径，不认定所有分支均无泄漏，也不据此关闭切换中断问题。
- **对照／验证：** 生成与交接等6个方法分别与clean及clean_raw逐字一致；maintained的ChangeThemeHandler／TextureManager亦保留目标前缀、主题过渡背景与remove／delete区分，未直接移植。原主APK仍缺失，不声称本批重新反编译。10项源码合同检查通过，明确不是运行覆盖或性能收益；证据[源码检查与参考哈希](../../build/theme-transition-audit-20261103/proof.json)。未改生产代码、构建或安装，正常APK哈希仍为5731f8ee37291f9f93afc905b258536f27c5fc6c4970961c54659ee4e6901f77。
- **尚缺与下一步：** 稳定主题恢复通过不证明切换进行中的一次性输出、旧主题快照及完成回调能跨EGL代际正确交接。下一步只验证“主题动画进行中→同进程EGL重建→完成交接”，记录临时键／Owner／代际与实际画面，再按真实异常最小修复；本项保持开放，不重跑稳定背景样本。已请求X21A临时主题与诊断包授权，收到答复后实施；不触碰用户壁纸、布局、权限或默认桌面。仅更新本条与专项计划，MEMORY.md未更新，未提交／推送。

#### 外部Surface导入审查：当前原版调用链无输入入口，停止空跑

- **调用与归属：** 检查RenderTarget N的全部方法、全Smali字段引用及构造调用，另核对Java／可见本地native源码。当前N只有String＋尺寸及标志两种构造形式，9个构造调用点均不传Surface；没有Surface参数方法。mSurface只在N内部访问，两个写入分别为Ka(true)清空、create失败清理时保存并还原原值，不是外部注入；跨代ensureTargetContext继续Ka(false)只作废旧GL编号。create里虽保留非空Surface时调用Smartisan OpenGLHelper.nativeImageTargetTex2D的分支，但正常源码路径没有非空来源。
- **原版／参考边界：** clean_raw同样没有Surface构造入口。maintained RenderTarget另有String／Surface／尺寸构造器，但它不是当前构建源码，不能据此新增当前Launcher没有的导入功能。Android支持库MediaPlayer里的同名mSurface属于其他Owner，不能算引擎入口。原版主APK当前缺失，本批未重新反编译原包；也未证明外部ROM反射／JNI注入绝对不可能，只认定当前可见普通调用链无使用入口。
- **处理／验证：** 不改生产代码，不删除保留兼容分支，不新建Surface、Manager或失效恢复系统。可复核的9项源码可达性／写入边界检查通过，含全部9处构造调用，明确不是外部Surface导入运行覆盖。证据[audit.py与proof.json所在目录](../../build/surface-import-audit-20261103/proof.json)。未运行构建、安装、设备手势或旧FBO回归；没有相关生产修改，不以重复测试充当进度。正常APK哈希仍为5731f8ee37291f9f93afc905b258536f27c5fc6c4970961c54659ee4e6901f77。
- **结论／后续：** 将此项从当前施工队列移出，标记“当前无码入口”；不是宣称外部Surface跨代兼容已验证。未来出现真实调用、厂商注入证据或明确需求再开放。下一项只核主题／壁纸切换中断时的临时纹理生产者与释放链，和已通过的稳定t_blur_background恢复区分，不重跑普通FBO／静态主题样本。仅更新本条与专项计划；MEMORY.md未更新，未提交／推送，既有暂存及未暂存修改保留。

#### 毛玻璃／透明主题EGL：恢复已移除的一次性模糊背景生产者

- **审查／真实负控：** t_blur_background不是PNG，而是Eb.uh→y→GaussianBlurEffectMaterial／TwoPassFilterMaterial两遍绘制生成的FBO。原Ab在生成后清理F节点，但保留命名输出；Da.needsSourceReload对RenderTarget不走CPU源重载，root.refreshRenderTarget也无法通知已移除生产者。X21A／Android9用户授权临时主题切换与受控包并恢复；旧整合包毛玻璃PID12738、同scene173870237、真实contextGen1→2后背景丢失，并出现重复／翻转图标，内容区2033793像素变化、无新增崩溃。这是受控恢复故障，不归因到分辨率，也不把所有iQOO翻页问题直接等同此缺口。原Eb.uh／y、Ab.run、C.Tt／It五段与clean_raw逐字相同；maintained MainView与TwoPassFilterMaterial同样保留原两遍生产／清理结构，未找到可直接替代的现代恢复通知；原主APK当前缺失。透明与aero包虽theme_id同名，背景素材分别全透明RGBA与RGB，运行分支不能混为一谈。
- **最小修复／新增理由：** 从Eb.Vh抽出原Gaussian源准备→原uh→force draw→原Ab清理体到rebuildGaussianBackground(Camera)，首次加载也委托同一段，抽取体哈希一致；原壁纸URI选择、素材处理、尺寸、模糊参数、材质及清理流程不改。Renderer在保留场景context>1且sIsGaussianTheme时，复用原n事件队列安排一次恢复，位于原EGL共享初始化之后。新增极小GaussianBackgroundRestore仅作为既有事件队列回调，校验当前代际及同一Eb Owner后委托原工厂／相机；没有新增Manager、缓存、位图合成或模糊算法。必须在原事件阶段执行，保证Ab清理在生产之后，不能直接在onSurfaceCreated外置绘制再提前清理，也不加随机延迟。普通主题／首代不安排该恢复，透明主题默认翻页约束保留。生产涉及Eb.smali、vc.smali及此事件类。
- **专项验证／边界：** 现有run_generated_recovery_tests.py增加gaussian-owner-only：12项抽取体哈希、冷载单委托、原URI、事件时序／条件、首代／空Owner、非逐帧、过时代际／场景保护及原相机工厂边界静态检查通过；旧Eb准确负控失败。静态项不当运行分支覆盖。修后毛玻璃PID13636、同scene49722595、context1→2首屏内容区差0；继续打开文件夹及编辑态至context4，每次恢复仅一次，累计3次原生产者恢复，文件夹差0、编辑态仅3像素差1色阶。透明主题PID14186、同scene31745298、context1→2内容区差0，原生产者恢复一次，未新增崩溃。真实画面通过，不以回调日志代替实屏；本批不是启动／文件夹性能优化，不重复冻结Mesh／FBO／深度及性能五样本。证据[毛玻璃连续场景](../../build/egl-theme-20261103/fixed/aero-scenes-proof.json)、[透明主题](../../build/egl-theme-20261103/trans/aero-proof.json)、旧包aero-proof.json／aero-pair.png及source-owner-proof.json。
- **最终包／恢复：** 根build.bat、v1／v2／v3签名、16KiB ZIP对齐、1.6.0-T／34通过；相较本批前d29f518e正常包，非签名APK成员仅classes.dex改变。正常包SHA256为5731f8ee37291f9f93afc905b258536f27c5fc6c4970961c54659ee4e6901f77，保留数据回装并拉回核对，临时HomeCompat与事件标记源码恢复，最终DEX无SCENE_AUDIT_REQUEST／EGL_AUDIT暂停／GAUSSIAN_BACKGROUND_RESTORE诊断标记。已关闭透明覆盖、恢复经典黑／12宫格，35项布局字段集合相同，保留用户联系人Dock与Folder46；未设置壁纸、权限、默认HOME或系统日志，没有操作另一台连接设备。正常包翻页、文件夹、底部上滑搜索、设置及返回与清理见[收尾证据](../../build/egl-theme-20261103/normal-proof.json)。只定点清理本批设备请求／计时和两份输入DEX，不清数据。
- **剩余：** 此次关闭本机当前毛玻璃首屏／文件夹／编辑态及透明首屏的确定背景恢复缺口，不等于所有透明光影／atlas边缘、主题切换中断、四指换壁纸中断、其他GPU／ROM已验；不恢复早先撤回的wrap／alpha猜测修复。下一项只核原生外部Surface导入目标是否有真实Launcher调用及上下文所有权，不重跑普通FBO专项。仅更新本条与专项计划，MEMORY.md未更新，未提交／推送。

#### 20宫格真实动态图标恢复：日历黑块、阴影丢失与缩略图日期回退

- **范围／真实负控：** 用户授权X21A／Android9临时20宫格、启用动态天气／日历并恢复。原12宫格／动态图标关闭；联系人在三图标Dock中间、Folder46“时钟＋日历”保留。天气sc[7]实际为H、文件夹日历实际为m，不用静态素材冒充活动Owner。PID32767、同scene195341127、contextGen1→2→3→4完成天气页→打开文件夹→编辑态连续换代；日历变192px黑块。系统日志未提供有效栈，故仅在临时诊断包把既有恢复异常写入本应用测试日志；取得真实NPE：CalendarView.createComposedBitmap读取空Nn.calendar_back_size。异常由恢复入口捕获、没有进程崩溃，不能称整条链通过。
- **根因／最小修改：** Calendar.g(ZZ)原清理将Nn及活跃子树释放，但其保留Owner仍可用于缓存位图恢复。生产`view/activeicon/m.smali`仅在createComposedBitmap以局部变量使用原Nn；为空时沿原构造函数Eb.Ih→getSinglePageMode→Constants.mode重新取得CPU布局参数。保留g原清理，不复活节点、不另建几何Owner，不改日期素材、Canvas绘制、尺寸算法或sc[0]。原绘制主体重组哈希一致。黑块消失后实屏发现阴影丢失：原composeActiveIconToBaseBounds只遍历活跃子树，而Calendar的activeIconShadowNode仍持有正确素材路径。`LauncherSettingBridge.java`仅在缓存合成找不到已挂载阴影时读取该保留路径，复用原解码／合成；不重挂／绘制已清理节点，通用findLiveShadow及实时阴影归属逻辑不变。
- **缩略图来源修复／参考：** 编辑态日历还从当前“3”回退旧原图“20”。`view/a/la.smali`新增恢复段此前用Qe选天气Owner，但ItemInfo.Qe是通用活动图标判别、包含Te日历；现只将这一次判别改为天气专用bf，再按Te选日历。原初始化及缺失Owner工厂保留。对照clean／clean_raw的Calendar构造、清理、合成及maintained view/CalendarView，原版同样释放布局引用，没有可直接照搬的现代保留恢复；原APK当前缺失，不声称重新反编译。没有修改图标资源、另建缓存、Manager或关闭动态功能。
- **专项与实屏：** 9项合成／清理／阴影读取边界、14项FolderIcons Owner与原绘制主体静态检查通过，明确不是运行分支覆盖；旧Calendar源码准确负控失败。旧整合APK黑块与上述真实栈是运行负控。修后PID8787连续四代样本中文件夹内容区逐像素差0、无恢复异常；修正Owner后，一份编辑态中途退回普通页的样本不计入编辑态通过，未猜测归因。随后有效PID9946、同scene173870237、contextGen1→2→3，文件夹差0；编辑态当天“3”及阴影保持，变化集中在活动天气区域，区域外仅2像素差1色阶，无普通图标偏移，崩溃缓冲未新增。天气页真实H恢复有动画画面差异，不将整幅动态图标截图差异当故障或声称逐像素一致。证据[有效连续路径](../../build/egl-mode20-20261103/confirm/proof.json)，同目录保存旧包黑块、异常栈、分阶段素材对比及被剔除样本，不追加流水报告。
- **构建／恢复与正常包：** 根build.bat、v1／v2／v3签名、16KiB ZIP对齐、1.6.0-T／34通过。正常classes2.dex无RETAINED_FAILURE／EDIT_BIND／SCENE_AUDIT_REQUEST／EGL_AUDIT暂停入口，临时HomeCompat及IconRasterDiagnostics源码逐字节恢复。已恢复12宫格、关闭本次动态图标开关；原35项id／page／cell／folder／mode集合完全一致，保留用户Dock和Folder46。vivo临时“定位手机”授权已关闭，原Android COARSE granted=true与AppOps allow未改，不把厂商额外授权和Android权限混为一谈。最终正常包及相邻UI结果见[收尾记录](../../build/egl-mode20-20261103/normal-ui-proof.json)，[构建签名记录](../../build/egl-mode20-20261103/apk-proof.json)。本批设备请求、计时及两份输入DEX定点清理；不改主题／默认HOME／自启动／系统日志。
- **边界：** 仅关闭本机当前普通主题下确认的日历恢复缺陷与20宫格局部链；不是文件夹性能、冷启动或所有跨ROM翻页问题已解决。更多主题／动画／活动组合、12宫格实际动态图标、故障GPU／iQOO及Android15／16／17仍有未验条件，不循环重测已过静态12宫格。仅更新本条与专项计划，MEMORY.md未更新，未提交／推送。

#### 自动改进图标来源一致性：系统别名优先及电话／联系人共包分流

- **来源证据／确定缺陷：** 上批X21A／Android9实际com.android.BBKClock没有活动Owner，raw／legacy未变；尚未销毁EGL时，解析器已选包名512浅盘，而初始实屏／保留键仍为内置clock的192深盘。继续代码审查确认，resolveImprovedIconSource先选Repository候选、失败才用含标签／外部设置资源上下文的系统别名，候选可用性会改变优先级。另IconManager在电话／联系人组件判断前直接返回包名映射，com.android.contacts.activities.DialtactsActivity会被包级contacts规则截走。这是两处具体选择缺陷，不是两个动态／静态时钟交替；不把未完整追踪的候选就绪时刻猜成网络故障。
- **最小生产修改／参考：** 仅改`MaintainedLauncherSettingsHost.java`与`home/settings/icons/IconManager.java`。AUTO／全局改进图标下，确认system／updated-system应用且别名素材实际可用时，先复用既有系统别名与非联网素材加载器；不可用仍走原候选／回退。普通第三方候选优先不变，显式RESOURCE／PACK／CUSTOM／ORIGINAL及全局DEFAULT／PACK仍在此前终止；不新建缓存、Manager，不改图像、圆框、材质／几何或动态Owner。电话／联系人包级别名返回前，复用既有标签／Activity判别，精确组件映射仍优先，其他包级映射不变。clean_raw的data.T原本按拨号组件区分电话；maintained包目录仅作原版资源／组件参考，不移植其核心；原APK当前缺失，不声称重新反编译对照。
- **修前负控／定向验证：** 新增既有app_icon_candidates测试目录下`run_system_source_tests.py`，复用其方法摘录器，执行实际生产源选择／手动覆盖方法及实际IconManager别名方法。旧Host失败于“warm package candidate displaced canonical system alias”，旧IconManager失败于共享包DialtactsActivity应选电话；修后49项JVM方法夹具通过（12项实际别名分类＋37项来源／覆盖检查）。覆盖电话／联系人共包、标签与Activity分流、精确组件保留、非电话包映射不变、冷暖包名候选、别名不可用回退、第三方及手动／全局设置。不把夹具中的OEM包名当作对应手机实测。
- **真机EGL定向结果：** 只对本次已变来源链补一次既有授权的受控测试，不重复Mesh／FBO／性能五样本。源优先级修复包在X21A同PID16118、scene143909199，真实EGL句柄改变、contextGen1→2，SCENE_CREATE一次；时钟三阶段键均192x192:71066659、active=null，时钟和整个首屏内容区y90..2280逐像素差0，崩溃缓冲不变。随后电话共包补丁不改变clock分支，另以实际分类方法负控及最终正常包相邻UI验收；未冒充最终包重跑了全部EGL矩阵。clock-review.png及egl-proof.json在本批证据目录。
- **最终构建／恢复：** 根build.bat、v1／v2／v3签名、16KiB ZIP对齐及1.6.0-T／34通过，较本批前正常包非签名成员仅classes2.dex变化。正常包保留数据回装并拉回核对SHA256一致：ae3be48e419c4c23daf4d641867893fb3845b3ff9849b185be42d069068a3978。最终正常DEX无EGL_AUDIT／CLOCK_ORIGIN，LauncherHomeCompat源码逐字节恢复；首屏、底部上滑搜索／键盘、设置和返回、翻页及原第三页实屏通过，同PID16601、崩溃缓冲不变。电话仅做Dock点击／返回及图标观察，未作为完整拨号功能验收。诊断外部文件与本次输入DEX定点清理，主题、布局、权限、默认HOME和系统日志设置未改。
- **剩余／风险：** AUTO系统图标会稳定优先规范别名，可能不同于此前偶然选中的包名候选；用户显式选图不受影响。仅修已确认选择缺陷，不承诺所有包都能识别、别名缺失也能统一或所有手机图标相同。故障双机电话／NewBox、三星S25U、文件夹／编辑态和其他主题／动画的EGL恢复、故障iQOO／Mali及跨ROM长稳仍未验。证据统一`build/system-icon-source-20261103/`；早期来源观察保留在`build/clock-origin-20261102/`。更新本条与专项计划，MEMORY.md未改，未提交／推送。

#### 文件夹／编辑态EGL补验：背景、缩略图及连续恢复后的普通图标偏移已修

- **授权／布局基线：** X21A／Android9原先无文件夹，用户允许临时建“文件管理＋日历”并恢复；用户随后手动建了“时钟＋日历”，已再次确认保留。真正拖动前的诊断基线已记录FolderInfo46及其余35个场景布局项；这时日历已进用户文件夹、联系人占原空位，测试拖动实际短暂生成“文件管理＋联系人”。本批已拆除此测试文件夹，恢复文件管理／联系人原位置，不拆用户的46号文件夹。最早拖动前与最终受控恢复后的布局字段集合完全一致，不声称DB字节不变；普通正常包最后实屏也保留该布局。
- **真实负控／背景根因：** 首轮PID18622、同一场景和Surface，主动preserve=false暂停／恢复使contextGen1→2，打开文件夹的真实Mode8子Cell能被Eb.q正确找到，但首个绘制抛出`load image error: t_blur_background_folder`，落到xa.getBitmap的APK图片入口。原FolderPageView.Ur原本调用e.s.ug取得当前主题的动态背景并注册原TextureManager；重建后这张生成图丢失，Material未重新通知它。生产`mymaterial/f.1.smali`只在缓存缺失且键精确等于此名称时调用原Ur，再从原Manager取回Da，成功沿原采样／绑定分支；失败返回false并沿已有失败单元隔离旧绑定，不伪造图片、不误读APK路径。普通资产／主题包装／前景恢复保留。这是普通主题的文件夹生成背景，不等同于aero毛玻璃主题；透明／Gaussian其他背景键未改。已对照clean_raw原Ur／使用点，maintained的FolderPageView背景所有者仅作参考；原APK当前缺失。
- **编辑态缩略图根因／最小修复：** 背景修后PID19594已能在文件夹换代后逐像素恢复，但接着编辑态换代显示文件夹黑块。FolderIcons是Object而非SceneNode，jz独立门控不受root.refreshRenderTarget覆盖。先只接原dj后，PID20304外框恢复、两个小图仍黑，说明不能只改脏标记。小图是FolderIcons持有的F而非应用Cell，素材不能仅依赖Eb.q找应用Cell。生产`view/a/la.smali`增加每Owner一个代际值，复用主EGL代际；换代时按现有iz和FolderInfo.nf的共同上限，恢复原小图素材，再调用原dj。静态复用原a(F,ItemInfo)，已有Weather／Calendar控制器走原e.s工厂而不替换控制器，缺失Owner仍走原初始化。首代不额外重载，同代不反复触发；不创建替代Manager／缓存，不重建F节点，不改视口、坐标、尺寸、宫格或原两条绘制分支。原oa主体逐字保留，含当前已有的空对象保护；与clean_raw同类脏标记机制区分，不说整段本来完全一致。
- **前批受控结果／本批负控依据：** PID20992、scene143909199，SCENE_CREATE仅一次、Surface代际保持；两次受控换代contextGen1→2→3，真实句柄533802943488→533804868096→534125611136。冷载仅作测试准备，不把进程重启当作换代通过。打开文件夹的内容区y90..2280差异0；编辑态文件夹缩略图ROI(215,650)-(325,800)差异0，两个小图及外框均恢复。35个布局项前后相同、崩溃缓冲未新增。当时整个编辑态仍有181106个变化像素，主要为第二／第三页普通图标纵向变化，未提前认定通过；本批沿这份证据定位并修复，见下。
- **前批检查／正常包收尾：** 当时生产只改上述两处Smali。既有run_generated_recovery_tests.py增加6项背景调用顺序和13项缩略图Owner／首代／同代门控、原工厂、活动控制器保留及原绘制主体哈希静态检查，19项通过，明确不是运行时分支覆盖；未重跑冻结的46项前景／Mesh／FBO／性能五样本。run_resume_probe.py仅补新增引用所需的F／FolderPageView夹具，未冒充旧专项已重跑；两份Python语法检查通过。根build.bat、v1／v2／v3签名、16KiB ZIP对齐、1.6.0-T／34通过，较本批前ae3be48e正常包非签名成员仅classes.dex变化。正常包已保留数据回装并拉回核对SHA256：153c3be8a704e6c445dcca1f384666c390e3dda10d2de86c0e9cbdd1e0d437bb；正常DEX无SCENE_AUDIT_REQUEST／EGL_AUDIT，LauncherHomeCompat源码逐字节恢复。最终正常包PID21634下文件夹开关、双指进入／退出编辑态、底部上滑搜索／键盘、Dock设置及返回实屏通过，崩溃缓冲未新增；测试请求、计时文件及两个输入DEX定点清理。未主动改变主题、权限、默认HOME或系统日志。
- **连续恢复偏移根因／最小修复：** 直接冷载进入编辑态再换代没有可见变化（两份样本仅8个以内像素相差1色阶），不能由此推断fb无副作用。真实连续“文件夹换代→关闭→编辑态换代”在PID27886、同scene173870237／contextGen1→2→3稳定重现181106像素差异。原恢复入口调用fb(false)，它末尾仍调用Cm；延迟生成非当前页纹理时，真实sc[0]位置先由-7变8，再于后续换代由8变-7，完整键、Owner未变。原版clean／clean_raw的fb也包含Cm；maintained的Cell同类刷新不作为现代EGL恢复替代，原APK当前缺失。生产仅把Cell.fb既有纹理生成段抽为reloadRetainedForegroundTexture，普通fb继续委托它并保留原后续逻辑；IconRasterDiagnostics恢复改调这个原工厂段，不再触发整Cell刷新。没有新增素材解析、Manager、缓存或坐标补偿，不改sc[0]／sc[7]位置、缩放、视口及活动Owner。抽取后重组fb与本批前逐字等价。
- **修后连续路径验收：** PID28872、同scene20365172，真实contextGen1→2→3且场景只创建一次；文件夹内容区逐像素差0，编辑态全内容区仅11像素相差1色阶、没有>1色阶差异，无可见偏移；68对真实恢复前后绑定记录的位置／缩放／视口／目标／队列相同。既有方法夹具增加动画锚点保护，旧Java方法准确负控失败，修后46项方法夹具与6项调用边界静态检查通过；夹具不是完整运行分支覆盖。只集中验证新增连续恢复链，不重跑冻结Mesh／FBO／深度和性能五样本。
- **本批最终包／环境恢复：** 根build.bat、v1／v2／v3签名、16KiB ZIP对齐、1.6.0-T／34通过。正常包保留数据回装，拉回SHA256一致：f666b45d39395b937069d52dcdfda1772bb4a8671b1f72321292cbc8cd0a67a1；classes2.dex无EDIT_BIND／EDIT_REDRAW_NO_CONTEXT_LOSS／SCENE_AUDIT_REQUEST／EGL_AUDIT暂停入口，LauncherHomeCompat源码逐字节恢复。正常包编辑态进出、翻页往返、底部上滑搜索／键盘、Dock设置和返回实屏验证，崩溃缓冲未新增。用户本批手动将联系人移到Dock中间，已明确确认，保留新三图标Dock及Folder46，不恢复更旧布局。诊断请求／计时文件与本批两份输入DEX定点清理；未调整主题、宫格、权限或默认HOME。证据统一[连续路径与绑定结果](../../build/egl-edit-viewport-20261103/fixed-sequence-proof.json)、[正常包收尾](../../build/egl-edit-viewport-20261103/normal-ui-proof.json)及同目录修前sequence样本、构建与签名记录。
- **未关闭范围／证据：** 本批不是文件夹打开停顿的性能修复。X21A当前12宫格连续恢复偏移已关闭并冻结；真实活动Weather／Calendar控制器的恢复、20宫格、更多文件夹内容／页数、其他主题／动画、故障GPU和跨ROM仍未验。原Ur源不可用失败分支仅静态检查，未做真机故障注入。证据统一`build/egl-scenes-20261103/`：旧包folder-crash.txt、背景修后fixed-proof.json、仅脏标记修后final-proof.json、最终owner-proof.json／owner-scenes-review.png、restoration-proof.json及正常包normal-ui-proof.json。只更新本条与专项计划；MEMORY.md未改，未提交／推送。

### 2026-11-02

#### 完整场景EGL集成：崩溃／黑图及普通图标恢复已修，时钟盘面仍开放

- **授权／真实负控：** 用户授权在X21A安装临时诊断包，单次preserve=false→GLSurfaceView.onPause→onResume销毁／重建上下文，再恢复preserve=true；未杀进程或重建Activity／场景，不用普通返回／冷启动冒充。25秒等待仅为采样准备，诊断HOME_TIMING写入应用external-files，未改系统日志／诊断设置。第一轮PID2999、scene1146514保持，真实EGL句柄改变且代际1→2，随后把普通生成前景键`4_com.smartisanos.launcher_fore#raster:...`当APK路径读取并崩溃。
- **生成图标来源根因／本批最小修复：** 最初仅扩展生成键识别，虽然越过按APK路径读取的崩溃，但把Aa.g的旧iconData重新静态合成，导致普通图标圆框／比例与初次加载不同。生产`IconRasterDiagnostics.java`新增严格的保留前景键准入与原Owner恢复：通过既有Eb.q(id)找到Cell，Ol校验当前完整键，再调用原fb(false)更新已有前景，最后从原TextureManager.bb取回实际Texture；静态素材、圆框、活动图标对象和布局参数由原Cell／e.s决定，不新增缓存／Manager／遍历查找或自己拼图。恢复前后键不匹配、Owner不存在或原工厂失败则明确告警并返回失败，不伪造图片。生产`mymaterial/f.1.smali`仅在缓存缺失且识别为该类键时接入，成功复用原采样参数／绑定分支；失败直接返回false，沿已有失败单元解除旧绑定，不再误读为APK路径。普通资产及target/--/主题过渡原Bitmap回退保留。已对照clean_raw的Cell.fb／Eb.q、maintained的updateForegroundRect／loadIconToTexture，未修改这些原Owner或e.s核心。
- **定向验证／边界：** 扩展既有run_generated_recovery_tests.py，摘录实际Java方法；显式Cell／Manager／Bitmap夹具46项通过，覆盖12／20模式、静态及活动键、原Owner只调用一次且不重建Cell、错误／改变键、Owner移除、工厂异常、空结果后恢复，以及旧主题包装回退。旧源码适配器实际调用原Bitmap恢复，准确失败于“recovery bypassed the original retained Cell factory”；它是受控方法负控，不当作GPU或真实合成证据，修前真实外观差异仍由上批截图证明。另5项仅为Material调用顺序静态检查。run_resume_probe.py只补所依赖的新方法夹具，本批未重跑其旧专项；两份Python语法编译检查通过。
- **第二处原Owner修复：** 对照clean_raw的Ec.wz／Bi与maintained SettingButton，原设置按钮两张程序生成贴图上传后释放CPU像素，但EGL恢复未通知原重建入口。生产`view/vc.smali`仅在主EGL代际>1且已有场景按钮时调用Ec.Bi；首次构建继续原create，不改绘制／尺寸／资源，不常驻Bitmap、不新增Manager或兜底图片。原版APK当前缺失，未声称重新反编译对照。
- **黑图根因／本批最小修复：** 上批PID5656虽然越过两处崩溃，主页面图标／背景仍黑，不能计为恢复通过。本批先不改生产，沿同一授权路线在PID7308、scene1146514取得真实脏标记：200个节点／24个离屏目标，换代后仍仅12个目标为dirty。Cell的ga／da和背景tc沿原isNeedDisplay门控跳过生产绘制，消费端重建的是没有旧像素的新FBO。调用既有SceneNode.refreshRenderTarget后，200节点／24目标全部标脏，黑图立即消失，未重建进程／场景。ga.draw、tc.draw、refreshRenderTarget及其ka遍历体与clean_raw逐字一致；maintained也保留同类NodeTravel刷新入口，只作参考。生产本批仅在`view/vc.smali`的onSurfaceCreated中，主代际>1且已有Q／root时调用一次原refreshRenderTarget，位于代际／投影失效之后；首次构建、普通返回及逐帧绘制不调用。不改FBO算法、原绘制门控、宫格／动画／阴影，不新增缓存或Owner。
- **本批集中验证／仍非完整视觉通过：** 修后诊断包移除事后补刷入口，只保留一次上下文销毁与脏标记观察。PID7948、scene1146514、同一GL线程和Surface代际保持，真实EGL句柄改变、contextGen1→2、SCENE_CREATE仅一次；重建后首轮绘制前200节点／24目标均dirty，三页实屏均恢复内容，崩溃缓冲不变。原始日志开头包含旧诊断进程安装时暂停的尾巴，按ACTIVITY_CREATE PID7948切出会话，未混算为一次恢复。另6项仅为回调顺序／首代及空根保护／非逐帧调用的静态检查，不当运行覆盖数。该批实屏还发现免费电子书、使用技巧、云服务、时钟等外观变化，促成本批改用保留Cell的原前景入口，未用常驻Bitmap或猜测阈值掩盖差异。诊断和录屏时间不作为启动／性能收益，GL完成及SF呈现记录仍不证明首个buffer内容正确。
- **本批真实来源一致性结果：** X21A／Android9同一进程PID9718、scene1146514，真实EGL句柄改变、contextGen1→2、SCENE_CREATE仅一次，三页均有内容、崩溃缓冲不变。首屏重建前后内容ROI（y90..2280）逐像素差异仅位于时钟盘面x433..647／y1089..1303，其余11格及Dock一致；第二／第三页恢复后内容与随后正常包冷载对应页像素差0，这是跨进程对应内容比较，不冒充它们在同进程换代前已有截图。免费电子书／使用技巧／云服务等圆框、比例差异已消除。时钟仍从深色盘面变浅色，不能解释为指针正常走时，因此完整视觉验收仍开放；下一项只核对时钟首次预载、实际Cell／活动Owner及重建素材，不重测已一致的普通图标、不硬编码盘面图或关闭动态功能。
- **构建／正常包恢复：** 根build.bat、v1／v2／v3签名、16KiB ZIP对齐、1.6.0-T／34通过；较本批前7e8764d6包，非签名成员仅classes.dex／classes2.dex改变。正常包已保留数据回装并拉回核对SHA256一致：aa8f039e3b9f5d89ac4d3965dade1076139954c45f0d0a7d135b0a00cc87722d；正常DEX无EGL_AUDIT／auditDirtyState，LauncherHomeCompat源码逐字节恢复。正常翻页往返、底部上滑搜索／键盘、Dock设置及返回通过，同PID10453、崩溃缓冲不变；原第三页实屏恢复。普通页面的初次加载链未改，未重跑冻结的Mesh／FBO／深度或性能五样本。
- **恢复／边界：** 用户主题／宫格／动画／布局／权限／默认HOME不变；设备本次计时文件、录屏和输入DEX清理，系统日志／诊断键不调整，Android17设备未操作。受控暂停不等价所有驱动丢失；故障iQOO／Mali、其他动画／主题／Android15／16／17、文件夹／编辑态、缺失Owner的真实场景及长稳未验。时钟差异仍未关闭，不将已恢复内容说成全视觉通过。本批[验证汇总](../../build/egl-source-owner-20261102/proof.json)、方法负控、首屏逐格像素结果及正常恢复截图在`build/egl-source-owner-20261102/`；黑图证据在`build/egl-redraw-20261102/`，此前崩溃证据在`build/egl-integration-20261102/`。仅更新本条／专项计划，MEMORY.md未改，未提交／推送。

#### 深度纹理目标：创建完整性检查与绘制／采样准入

- **根因／参考：** DepthRenderTarget原create没有检查FBO完整性，失败目标仍被清屏；bind／Ac也未检查WX归属，EGL换代后尚未重建时可能绑定新上下文同编号的外来对象。ShadowManager的fu／gu／hu没有失败准入，fu已切换阴影相机。修前深度目标与clean_raw一致；maintained具名DepthRenderTarget也只有代际比较而无完整性检查，原版APK当前缺失，未声称重新对照原包。
- **最小修改／文件：** 生产仅改`launcher/smali/com/smartisanos/smengine/c/b.smali`与`c/i.smali`。深度目标生成挂接后检查有效编号及FBO完整性，成功才ready；失败释放本次纹理／FBO、解绑并每代告警一次。同代失败不逐帧重新分配，等原有context／theme的WX变化或新目标创建才重试。bind拒绝未就绪目标，Ac对未就绪目标只解除请求单元旧绑定；fu失败恢复原主相机，gu不进入阴影节点绘制，hu不进入无效目标采样。正常阴影算法、尺寸、颜色、shader、宫格及动画保持不变，不关闭阴影配置。
- **专项验证：** 扩展既有MaterialBindingProbe.java与run_binding_state_tests.py。旧APK两项真实负控分别失败于“incomplete depth target was cleared before completeness check”和“stale depth sampler exposed foreign texture”。Android9真实APK深度目标方法／EGL／GLES修后13项创建失败检查及19项跨代采样检查通过，覆盖同代复用、两非共享上下文、同编号外来绿色纹理／FBO不被误采样或误删、正常重建恢复。零宽FBO为明确故障夹具，不是用户现场尺寸。另5项仅为fu／gu／hu源码顺序静态断言，不计为完整失败场景运行验证。证据`build/depth-admission-20261102/`。
- **构建／真机回归：** 根build.bat、v1／v2／v3签名、16KiB ZIP对齐及1.6.0-T／34通过；较上一批非签名APK成员仅classes.dex变化。X21A／Android9保留数据安装并拉回核对SHA256一致：ce384dc7e483266e44430b7c1b365a5c48d25a754a581b3454ac0b07a3049fee。一次左右翻页、底部上滑搜索、Dock设置、BACK返回通过，同PID32756、崩溃缓冲逐字节不变；最终实屏确认恢复测试前第三页。未改主题／宫格／动画／布局／权限／默认HOME，临时输入DEX及探针清理；Android17连接设备未操作。完整[产物与回归记录](../../build/depth-admission-20261102/apk-proof.json)留证，不重跑已冻结专项或性能五样本。
- **边界／风险：** 同代瞬时创建失败也需原有context／theme重建或新目标才重试，该期间跳过无效深度绘制／采样，不承诺立即恢复阴影。完整桌面失败注入时fu／gu／hu动态链、完整Launcher同进程EGL恢复、iQOO／Mali现场、Android15／16／17集成及长稳尚未验证，本批不关闭全部翻页故障。用户暂存内容保留，未提交／推送；仅更新本日志与专项计划，MEMORY.md未更新。

#### 普通离屏RenderTarget：补代际保护与不完整FBO清理

- **根因／负控：** N(RenderTarget)只检查xG创建成功标记，不检查EGL代际；换上下文后bind／Rk／Uk／Qk／Ka等可继续使用或删除新代同编号对象。另保留的FBO不支持回退直接return，留下已分配纹理／附件／FBO及绑定，重试再次分配。Android9／X21A实际旧APK方法与真实GLES分别准确失败于“stale FBO bound after EGL recreation”和“incomplete FBO resources retained across retry”；后者以零宽目标触发确定的不完整状态，属于显式故障夹具，不当作用户现场尺寸。
- **最小修改／文件：** 生产只改`launcher/smali/com/smartisanos/smengine/N.smali`。七个GL入口复用现有主EGL代际，换代先记录归属，再经原Ka(false)仅作废GL编号与成功标记，避免删除外来新代对象；重置mipmap就绪状态，未创建时不生成mipmap。完整性检查失败仍保持既有不抛异常策略，但经原Ka(true)释放本次资源，并保留外部mSurface描述供后续重试。未改颜色／深度／模板分配格式、阴影算法、动画、宫格、尺寸或原生Surface导入。clean_raw对照确认修前唯一差异为原FBO RuntimeException改成return，本批未恢复旧抛错；maintained具名RenderTarget同样按mCreateOK直接返回，未整块移植；原版APK当前缺失。
- **专项结果：** 扩展现有MaterialBindingProbe.java及run_binding_state_tests.py：fbo-context485项通过，覆盖4种颜色／depth／stencil组合、7种操作、两个非共享EGL上下文、同编号外来对象碰撞、绿色像素不被清除、附件重建完整及新代正常释放；fbo-failure14项覆盖三次不完整创建清理、绑定回零、有效尺寸恢复。测试实际执行APK RenderTarget及平台GLES，不包装替身FBO。深度目标异步删除另在本批前包检查16项通过：同WX删除、更换WX保留纹理／FBO／renderbuffer；该16项是显式WX变化的回调门控检查，不宣称完整深度纹理绘制恢复，c/a未改，也不为已有通过重复跑一遍。证据`build/fbo-context-20261102/negative-context/`、`negative-failure/`、`fixed-context/`、`fixed-failure/`与`depth-release/`。
- **构建／安装／回归：** 根build.bat、v1／v2／v3签名、16KiB ZIP对齐、1.6.0-T／34通过；较上一批整合包非签名成员仅classes.dex变化。X21A保留数据安装并拉回核对SHA256一致：9c8de1087c5142a21e76797da16c3423e52274e6dd3449940100c1ed2210e2cd。一次左右翻页、底部上滑搜索、Dock设置及BACK返回实屏通过，同PID31545，崩溃缓冲无新增。未调整主题／宫格／动画／权限／默认HOME／布局，恢复测试前第三页；本批输入DEX及探针均清理。[产物与回归记录](../../build/fbo-context-20261102/apk-proof.json)集中留证，不重跑已冻结的Mesh／WX或无关性能五样本。
- **剩余／风险：** 普通FBO这两处确定缺陷已修，不等于iQOO／Mali翻页故障关闭。尚未验证原生外部Surface导入、深度纹理目标完整重建及绘制前失败准入、完整Launcher同进程EGL恢复、Android15／16／17集成和长稳；下一项只查深度目标的创建／采样失败链，不重复普通FBO同条件测试。未提交／推送，用户暂存内容保留；更新本条与专项计划，MEMORY.md未更新。

#### 阴影资源代际：将原WX失效链接入真实EGL重建回调

- **根因／负控：** ShadowManager已有WX／SX／UX比较，但WX仅在Launcher场景初始化的两处init调用推进；SMRenderer.onSurfaceCreated只推进主兼容代际、清理纹理绑定和设置帧监听，没有推进WX。用旧整合APK真实SMRenderer回调、ShadowManager单例及私有oB／nB在Android9两个非共享EGL上下文执行，发生新代同编号外来缓冲碰撞时，准确失败于“renderer context recreation reused foreign shadow vertex”；不是仅手动修改计数器的推演。
- **最小修复／文件：** 生产仅`launcher/smali/com/smartisanos/launcher/view/vc.smali`与`launcher/smali/com/smartisanos/smengine/c/i.smali`。把原init的WX递增体提为静态advanceContextGeneration，init继续委托该原逻辑；onSurfaceCreated在主EGL代际推进后、任何后续资源操作前调用一次。使用静态入口是为避免GL线程为失效通知额外构建带HandlerThread的ShadowManager单例，复用既有失效／重建链，不新增Manager、缓存或第二计数器。未改阴影算法、CPU缓冲、动画、几何或FBO实现。修前ShadowManager与clean_raw逐字一致；maintained具名ShadowManager同样由init递增_surfaceIndex，Renderer未提供可直接照搬的现代失效通知；原版APK当前缺失。
- **专项验证／边界：** 扩展现有MaterialBindingProbe与run_binding_state_tests的shadow-context，29项通过：真实Renderer回调每次推进WX一次、同代缓冲复用、跨代顶点／索引重新上传、外来缓冲不被覆盖、显式init仍有效，且回调不额外创建ShadowManager工作线程。测试使用显式World路由和主题EGL接收替身，Ea／Renderer／ShadowManager及GLES为真实APK／平台实现；ThreadVerify由夹具初始化，首次漏初始化报错仅为夹具错误，修正后才取得上述有效负控。隔离测试不等于完整桌面EGL恢复、阴影程序及所有离屏目标已验。证据`build/shadow-generation-20261102/negative/`、`fixed/`、`source-proof.json`。
- **构建／真机相邻回归：** 根build.bat、v1／v2／v3签名、16KiB ZIP对齐、1.6.0-T／34通过；较上一批公共Mesh整合包，非签名APK成员仅classes.dex改变。X21A保留数据安装，普通系统安装确认完成；拉回安装包与构建包SHA256一致：9a439c8713e87b9021e4510749a3cca6db2d44006dc44bb5a2eb9d6eb1933952。既有稳定downTime输入完成左右翻页、底部上滑搜索、Dock设置、BACK返回，实屏可见，同PID28280，崩溃缓冲无新增；恢复测试前第三页，本批输入DEX及探针已清理。未改主题／宫格／动画／权限／默认HOME／布局。参见[产物及回归记录](../../build/shadow-generation-20261102/apk-proof.json)。
- **剩余：** 本批关闭WX未接EGL回调这个确定遗漏，不宣称iQOO／Mali翻页问题已全部修复，Android15／16／17及长稳未补验，也没有性能／高刷收益结论。下一项进入普通RenderTarget／深度附件及异步释放的FBO所有权，不重跑公共Mesh或本轮已通过的同条件检查。未提交／推送，保留用户暂存内容；仅更新本条与专项计划，MEMORY.md未更新。

#### 公共Mesh缓冲：修复EGL重建后旧VBO／索引编号复用与误删

- **根因／负控：** 公共Mesh的Ak／rk仅凭bF／cF非负就复用编号；Dk／Yx／Ta可更新旧编号，ok／za可删除旧编号，没有上下文归属校验。Android9／X21A的隔离EGL测试实际执行旧APK的Mesh方法：先上传CPU夹具数据，销毁上下文，在新上下文创建同编号的外来缓冲，旧Mesh准确失败于“recover reused foreign vertex instead of restoring CPU data”。这证明局部资源所有权缺陷，不证明其就是iQOO翻页视频的全部原因。
- **最小修复／文件：** 生产只改`launcher/smali/com/smartisanos/smengine/y.1.smali`，新增本对象缓冲代际字段及私有ensureBufferContext，复用已有LauncherHomeCompat.getEglContextGeneration；在两个取编号、两个上传、索引更新与两个释放入口共七处校验。换代仅作废两个GL编号，不在新上下文删除旧编号；保留原CPU数组／Buffer、共享aF语义及原懒上传。未新增Manager／缓存，不改动画、几何、Shader、纹理及FBO。修前Mesh与clean_launcher_raw逐字同哈希；maintained的具名Mesh也直接复用非负编号，没有可直接借用的代际修复；原版APK当前缺失，未声称重新反编译原APK。ShadowManager已有WX机制，但与真实EGL重建关联仍待独立闭环，不算本批已修。
- **专项验证：** 扩展既有`MaterialBindingProbe.java`和`run_binding_state_tests.py`的mesh-context模式，真实Android9 GLES／两个不共享EGL上下文、实际APK Mesh方法150项通过；覆盖同代编号复用与共享保留、跨代顶点／索引重建、直接删除／释放／共享释放、顶点更新和索引更新不伤及外来缓冲、新代正常释放。CPU顶点／索引数据由显式测试夹具提供，不替代完整桌面建模与EGL恢复验收。证据`build/mesh-context-20261102/negative/`、`fixed/`及[产物与回归记录](../../build/mesh-context-20261102/apk-proof.json)。本批是正确性修复，没有冷启动／文件夹性能收益结论，不重跑无关五样本。
- **构建／安装／相邻回归：** 根build.bat成功，v1／v2／v3签名、16KiB ZIP对齐、1.6.0-T／34通过；相较本批前整合包，非签名APK成员仅classes.dex变化。X21A保留数据安装，普通系统“继续安装”确认完成；安装后首次检查仍在安装器、进程未就绪，不误记为Launcher崩溃，明确启动后正常。拉回APK与构建包SHA256一致：33ca2c1715f528768d9c1592efefdd6ce0642afc131431d1d3defa1fe7dc316d。一次左右翻页、底部上滑搜索、Dock设置与BACK返回实屏通过，同PID27207，崩溃缓冲无新增（存量DisplayStreamer错误不是Launcher崩溃）。普通input swipe未触发翻页／搜索，排除该输入路线后复用既有稳定downTime的TouchInput完成，不重复查生产搜索逻辑。未改主题／宫格／动画／权限／默认HOME／布局，最终回到测试前第三页；本批探针与输入DEX均清理。
- **剩余／风险：** 未验证故障iQOO／Mali、Android15／16／17集成、完整Launcher同进程EGL恢复或长稳；本次只关闭公共Mesh的确定缺口，不关闭百叶窗／翻页问题。下一处先核ShadowManager的WX与EGL关联，再处理FBO／深度附件，停止重复本批同条件测试。原暂存内容保留，未提交／推送；仅更新本日志及专项计划，MEMORY.md未更新。

### 2026-11-01

#### 应用自行隐藏／更换启动图标：补齐组件变更同步

- **根因／修改：** X200s 的 Aurora 10.1 仍安装，但 SkinInfoActivity 已被应用禁用；旧 InstallManager 将无 Launcher Activity 当安装未就绪重试，非首次安装仅保留旧项。CHANGED／REPLACED 现经既有 LauncherModelRepository，在原版 DB worker 读取同包完整行及公开组件状态，复用 data/A 的原版更新／迁移／放置执行器；禁用入口清理前再次确认，查询异常／未知删除／挂起／跨用户包保留，不伪造 Package REMOVED_CONFIRMED。模型就绪时补清已经残留的禁用入口。未新增 Manager、Service、轮询或权限。
- **验证／边界：** 生产组件保护30项、原卸载保护188项及原动画／身份检查通过。Aurora itemId=91 的失效入口已消失，应用仍安装。独立测试 App 自己切换别名，实际蓝A→绿B、同位置名称／图案更新、隐藏消失及重新启用恢复；留有实屏。补验点击时曾受页位置和已有任务恢复影响，未将失败的自动点按当生产启动故障，也未宣布全部启动矩阵通过。测试 App 已卸载。证据及限制见 [报告](../../build/component-refresh-20261101/REPORT_ZH.md)。
- **恢复显示说明：** 这版 Aurora APK 只有禁用主入口的 Hideicon，未提供启用调用；“返回主页面”只启动已禁用 Activity。已更正“关闭隐藏开关即可恢复”的说法。本机普通 ADB enable／default-state 均被系统拒绝；普通恢复需卸载后重装 Aurora，可能丢失其自身设置，不需卸载 Poweramp。本轮未卸载或清除 Aurora 数据。MEMORY.md 未更新。

#### 默认圆框：保留完整的不规则透明图稿

- **根因／修改：** 旧 v13 在完整底板判定失败后仍添加浅色圆底，导致 Smartisan模块的透明重绘图标被装进圆框。DefaultIconCircleRenderer 复用原有完整底板分类：方形／圆角／完整圆底继续原路径，不符合底板的 legacy 透明图稿保留完整画布、轮廓和边距；空图保持透明。未改光影算法或几何 Owner，版本升 v14 使最终纹理键失效，保留248 Alpha门槛、完整底板Shader及API26门控。
- **验证：** X200s 原生Canvas127项、实际DEFAULT来源回退334项通过；从已安装 Smartisan模块读取真实APK PNG，新输出与同源规范画布逐像素一致（0差异），旧输出53918像素不同。生产投影缓存477项通过，另用该模块旧圆底／新透明轮廓验证8层全部重建，和强制参考逐像素一致，合计522项。仅RGB改变、Alpha不变时复用遮罩是现有正确行为；主图／颜色经原版更新路径刷新。原图、前后结果和日志见 `build/smart-circle-20261101/`。
- **边界：** 上述为真实Android Bitmap／Canvas／遮罩文件检查，不等于持机传感器到GPU的全部可见投影验收；跨ROM、分身及完整新旧Android矩阵未完成。既有用户修改保留；MEMORY.md未更新。
- **交付：** 整合包正常构建、v1／v2／v3签名、16KiB ZIP对齐及X200s保留数据安装通过；拉回安装包与构建包SHA256一致（021ef44c…6822cd），相较任务前正常包仅classes.dex／classes2.dex改变（排除签名）。设置页实读为“圆形”、感应光影开启；[最终实屏](../../build/smart-circle-20261101/desktop-module-final.png)同时显示BieCuiLe圆形底板和Smartisan模块透明原形，没有更改最终开关选择。[产物与检查](../../build/smart-circle-20261101/final-proof.json)。崩溃缓冲另有系统media.swcodec／libvpx溢出，未将它当Launcher崩溃或宣称整机无新崩溃。

#### X200s系统升级后高刷：已取得系统touch选择90Hz的直接事件，规则命中待核

- **设备／版本：** 用户确认当前X200s的开发者刷新率显示由120降为90／60；ADB实际V2458A、Android17／API37、PD2458C_A_17.2.11.2.W10。手机原安装包SHA256为87ca6d81，虽同为1.6.0-T但早于当前工程；先保留数据安装当前正常e5a093b1，再做单变量对照，不混算版本。另一台X21A未操作。
- **实证：** 智能适配下，窗口preferredRefreshRate=120.00001、GL Surface requestedFrameRate=120，系统支持同分辨率120／90／60但实际mode3、SF renderRate=60；3次ADB滑动均60，用户手动滑动报告90。系统DisplayInfo的high类别为90、hasArrSupport=false，不把该类别单独认作完整因果，也不把静止60当动画只能60FPS。读取系统设置页确认选中“智能适配”；系统页说明其自适应场景，应用帧率请求不突破系统设置。证据集中 `build/refresh-upgrade-20261101/`。
- **请求候选／撤回：** 临时同分辨率preferredDisplayModeId=1，WindowManager确认收到120Hz模式，3次ADB滑动仍60；另临时在API35+给GL View及Decor设置setRequestedFrameRate，智能模式静止仍60。两份诊断包正常构建并保留数据安装，仅用于因果对照，均不保留生产。原版clean_raw／maintained没有现代Surface刷新率API请求；原主APK当前缺失，没有改原版引擎时钟、动画参数、私有接口或添加机型白名单。
- **系统设置对照：** 沿用此前同V2458A临时刷新率对照授权，把“智能适配”临时改为“高（最高120Hz）”，View候选实际120；随后回装完全未改高刷代码的正常e5a093b1包，3次滑动SF均120。恢复原智能适配后实际再回60。此对照只证明切换全局模式可使桌面达到120，不能解释同一智能模式下QQ与桌面不同，不能据此关闭兼容问题；新增请求改法未准入，不宣称恢复为高可保证所有机型／所有场景。只读取设置页、切换获授权的刷新率模式，不改其他设置／默认HOME／权限／布局，不进入工程模式。
- **收尾／边界：** 高刷源码逐字恢复到本批前，四份正常构建产物恢复；当前手机拉回包SHA256确认为 `e5a093b11c55533a83fac87017c883f8eb7711727379f3bdacbed7c6fa19f4ba`，仍1.6.0-T／34。正常v1／v2／v3签名、16KiB ZIP对齐、既有34项Window／Surface受控检查通过。系统页XML确认恢复智能适配，临时设备XML清理；[对照汇总](../../build/refresh-upgrade-20261101/proof.json)保留全部候选及正常包边界。SF选择／开发者Hz不等于呈现FPS；未测稳定120FPS、温控、长稳或其他ROM。本批不新增生产修复，仅更新日志与计划，MEMORY.md未更新。
- **用户纠正／同模式实证：** 用户补充同一智能模式QQ手动滚动120、桌面手动翻页90，原“主要是智能适配策略”的结论过早，明确撤回完整归因。先做ADB模拟触摸，两者均60，该输入未复现触摸升频，不能否定用户观察。随后由用户实际滑动，约35秒被动采集仅保存前台应用和SF renderRate：QQ在3.31–14.33秒共15个样本均120；切回桌面中途出现搜索页，已按焦点隔离；真实GL主页4.10秒短暂120，4.89–14.48秒13个样本均90，尾段回60。当前同一正常e5a093b1、同一智能模式，确实存在应用／交互路径差异，非仅全局最高120设置问题。原始数据 `physical-qq-compare.json`、[摘要](../../build/refresh-upgrade-20261101/physical-summary.json)保留全部时间点，不当作呈现FPS统计。
- **当前定位边界：** Window／Surface请求120已确认；系统允许面板120已确认；QQ持续手动滚动120与自绘GL主页持续90已复现。厂商应用分类／独立限帧与自绘滚动未触发新系统持续高刷识别仍是候选，尚无直接策略日志，不能任选其一当根因。mode编号候选曾收到用户手动90反馈；View候选只测了静止及全局高模式，未完成真实手指同条件对照，撤回不等于证明它在所有交互中无效。当前SMGLSurfaceView触摸仍经原GLSurfaceView分发，未见新增固定90限制，本轮不凭猜测新增触摸增频、私有API或更换动画时钟。问题保持开放，下一步对齐真实手指输入／应用分类／GL提交与SF选择，先确认限制落点再窄修；源码与正常包未再修改，系统设置未再调整，最终留在锤子桌面。
- **系统策略只读审查／诊断受阻：** 从当前手机拉取vivo-services.jar后只读解码，确认WindowRequest先以优先级10接收应用请求，XML条目优先级不低于它时可覆盖reqFps，且另有touchMinFps／touchMaxFps；这只是确定的策略优先级，不等于已查到Launcher的90Hz条目。继续追踪发现mFrameRateOverrides来自DisplayEventReceiver.FrameRateOverride，不把它误说成已发现独立的厂商限帧表。详细入口应为`dumpsys rms --display --window-settings`，`vivo_rrm`本身只打印简介；正确入口实测被isAllowDump门控。用户授权临时诊断后，仅尝试写persist.sys.rms.allow_dump=true一次，系统明确拒绝，复查原空值未变，无需额外恢复；未尝试其他属性、提权或修改限帧命令。QQ／桌面实时XML、触摸上下限及优先级仍未取得，不能归因为白名单。证据`build/refresh-upgrade-20261101/oem-policy-findings.json`。高刷生产源码仍与本批前逐字一致，本次未构建／安装新候选，问题未关闭。
- **View候选真实手指补验：** 复用既有da8f7b1c诊断包，与正常包比较非签名成员仅classes2.dex不同，生产源码保持原样。用户实际连续左右翻页反馈仍90Hz，View数值请求候选未解决本机问题，不准入生产。同期被动采样误用`dumpsys window windows`，该ROM不返回mCurrentFocus，全部焦点为空；其60／瞬时120样本不作目标交互证据，不能据此否定用户90反馈。已确认应使用`dumpsys window`，不为补无效样本再让用户重复相同实验。证据`build/refresh-upgrade-20261101/view-physical-result.json`；用户确认安装后，正常包回装成功，重新拉回APK核对SHA256为e5a093b11c55533a83fac87017c883f8eb7711727379f3bdacbed7c6fa19f4ba；焦点已回到smt_launcher，诊断属性仍原空值。
- **平台边界：** Android官方明确preferredRefreshRate／preferredDisplayModeId是偏好，系统可不采纳；应用应在允许范围内申请、按实际节奏推进，不能承诺所有手机始终达到面板最高频率。参考[窗口刷新率API](https://developer.android.com/reference/android/view/WindowManager.LayoutParams#preferredRefreshRate)及[自适应刷新率](https://developer.android.com/develop/ui/views/animations/adaptive-refresh-rate)。
- **自动复查／呈现间隔：** 再次连接同一V2458A／API37，前台smt_launcher窗口仍请求120.00001Hz，GL Surface仍请求120Hz；该窗口`frameRateBoostOnTouch=true`，公开Display的`mFrameRateOverrides=[]`，因此没有依据再加触摸开关或认定存在当前UID覆盖。保持系统设置、APK及布局不变，自动成对左右翻页；有效四组各63个新增呈现时间戳，组内间隔中位数16.650–16.654ms、无100ms以上间隔，同期SF均60Hz，只证明ADB注入输入下呈现节奏与系统选择一致，不证明真实手指90Hz原因或稳定120FPS。Android17的`--list`输出带RequestedLayerState包装，首次未去包装／未正确引用层名得到零帧，该结果无效；按包含`#id`的准确层名及shell引用纠正后才取得上述数据。[有效结果](../../build/refresh-upgrade-20261101/selfcheck-result.json)、原始latency、SF及Window证据均以`selfcheck-`命名。系统在线配置路径`/data/bbkcore/sceneconfig.0.xml`所属目录只读列举也被拒绝，未绕过权限或再写属性；未新增生产修复、未构建／安装，MEMORY.md未更新。可用临时方案仍为此前已验证的系统“高（最高120Hz）”，智能模式兼容根因保持开放。
- **AT_LEAST专项A/B／未准入：** 公开main、HEAD、origin/main均为4e171048，三个刷新率入口及Surface脚本本批前与main一致；未发现所述AnimationFrameRateController／GL frameIntervalEma实现。系统普通设置页“使用高刷新率的应用”中锤子桌面已存在且开启，未改应用开关，检查后恢复智能适配；不能再归因为漏开可见开关。API36+仅将Surface DEFAULT改为AT_LEAST，API30–35保留原策略、seamless／同分辨率最高值／Window逻辑不变；系统SF实际收到120Hz／Gte。A／B各5组成对ADB翻页、10个样本，SF呈现分别59.09–60.06／59.11–60.08FPS，系统均60Hz，前后静止均60；这不是GL回调FPS，也不能否定真实手指路径可能不同。B安装后首次采样碰上Surface重建，旧层零帧结果无效，已用稳定新层重测全部样本。保存完整[专项报告](../../build/refresh-upgrade-20261101/AT_LEAST_REPORT.md)、候选源码／APK及ADB原始证据。候选正常构建、v1／v2／v3签名、16KiB对齐及保留数据安装通过，非签名ZIP仅classes2.dex变化；现有两份测试扩展支持A/B源码，35+47项两种策略均通过，补齐Surface旧脚本原已缺失的Activity／ContextWrapper替身。用户随后回复并完成真实手指补验：A桌面前台54样本均90Hz，另2个其他应用前台样本排除；B全程桌面前台54样本中26个90Hz、后段28个60Hz，无120Hz。按新增SF呈现间隔，A／B的90Hz阶段中位数均约11.10ms（90.09帧/秒），仍不代表GL回调FPS；B后段60不据此认定持续触摸退化。证据`atleast-physical-summary.json`及原始样本同目录。补验后再次回装正常包；未完成12场景五次矩阵、功耗或多版本真机验收；USB满电短测不作功耗结论，无有效120Hz验收录像。候选不作生产修复，刷新率源码逐字恢复、正常四产物及正常包回装；保留测试支持与证据，不新增动态调度／轮询／Service、不改引擎。问题保持开放，MEMORY.md未更新。

- **系统决策轨迹／限制点已定位：** 本轮使用系统Perfetto公开诊断入口，无生产改动／安装／系统设置变更。20秒桌面轨迹明确记录system_server PID1908／TID2040执行`performSetActiveConfig modeid:1, fps:90, handle:1908_2175, reason:touch`，同期338个真实MOVE投递smt_launcher，ActiveModeFps从60到90，GL swap起点间隔中位数16.64→11.20ms且dequeue存在等待。因此本次90Hz有系统主动选频的直接证据，不能再仅归因为Launcher画不动或未申请高刷。45秒对照保留QQ入场转场120→桌面获焦点→touch90；不能把转场120误写为QQ触摸请求的原因码。与设备哈希一致的vivo-services代码核对到InteractionScene输入场景及窗口touchMaxFps链路，但当前命中XML、flags及调整配置仍不可读，不把白名单、第三方HOME分类或high类别90任选其一当最终根因。两份轨迹均记录采集局限：长轨迹有缓冲覆盖，短轨迹无覆盖但存在11个discarded chunks，保留事件有效，不依据缺失事件排除其他分支。[中文报告与证据](../../build/refresh-upgrade-20261101/SYSTEM_DECISION_REPORT_ZH.md)列出时间戳、GL／呈现区别和厂商需核对的配置；尚无满足约束的应用侧已验证修复，不宣称OTA一定可解决。未进行功耗／多版本验收，MEMORY.md未更新。

- **窗口标题匹配续查／诊断包待设备：** 公开`rms --promotion-settings`只读入口返回空表及Version:-1；完整缓冲按RRM标签过滤的logcat为零字节，不据此认定规则不存在。系统WindowRecord.getSettingsLocked确认先精确／前缀匹配窗口标题，再包名／前缀，最后common；主窗口`smt_launcher`来自原版ua.1，J中的launchpad不是主窗口。尚无证据证明旧标题命中90Hz规则，但可进行独立因果对照；因此“只能等待厂商配置”的路径判断应收窄。已生成仅API37+将标题改为自身真实组件名的诊断包，包名／Surface DEFAULT／Window120／渲染动画不变；不伪装其他应用。正常构建、v1／v2／v3签名及16KiB对齐通过，非签名成员仅classes.dex改变，证据`title-artifact-proof.json`。X200s当时已从ADB消失，只剩X21A，本批未操作其他设备、未安装候选；源码和四正常产物已逐字恢复。[中文报告](../../build/refresh-upgrade-20261101/SYSTEM_DECISION_REPORT_ZH.md)补充A/B/A验收条件；无真机结果，不准入生产，MEMORY.md未更新。

- **标题候选自动补验／撤回：** 用户要求后续全部自行测试，不再请求手指操作。重连核对正常包和智能模式后，标题候选实际安装通过；首次往返滑动出现A60／B120／回装A仍120，完整重启后的A亦120，未建立标题因果。正常包轨迹另记录到windowMinFps60及UserSetting120，含快捷桌面PopupWindow，截图确认仅按smt_launcher焦点不能排除混合场景；最初120不计标题收益。随后固定每次HOME归位、仅向左翻页并保存画面，A／B／回装A各5个有效呈现样本均60.06–60.08FPS、系统60Hz、静止60，见`title-workspace-summary.json`。普通注入仍不替代既有真实touch90路径；无状态底层事件写入探针权限拒绝，未ROOT或提权。标题候选不准入、正常包已回装并核对e5a093b1…19f4ba，生产源码／正常四产物保持原样。仅更新[专项报告](../../build/refresh-upgrade-20261101/SYSTEM_DECISION_REPORT_ZH.md)与本条；MEMORY.md未更新，问题仍未根治，不重复同一候选。

- **uinput自动复现与识别候选排除：** 用户要求无需其操作，改用系统自带uinput、shell现有权限注册临时DIRECT触摸设备，确认映射内屏；正常包5次均复现触摸90Hz、静止60Hz，区别于普通ADB swipe的60Hz。标题、GL View语义基类、真正触摸Owner RootView语义基类及正常包应用高刷开关关／开后恢复智能模式，分别5次仍90Hz；候选均撤回。新读取的本机Framework确有按View及父类名称识别滚动组件，以及厂商isRespectAppRequested门控公共dVRR的机制，但候选没有恢复120，不能把类名差异当最终根因；实时VSPA／RRM配置仍未取得，未写新属性、ROOT或隐藏API。正常构建、签名／对齐及保留数据安装通过，原生产源码／四产物与正常e5a093b1…19f4ba均已恢复，各组临时输入设备已注销；[自动汇总](../../build/refresh-upgrade-20261101/uinput-final-summary.json)及[最小复现说明](../../build/refresh-upgrade-20261101/VIVO_ENGINEERING_REPRO.md)留证。没有根治、功耗或跨版本通过结论，MEMORY.md未更新。

### 2026-10-28

#### 默认圆框：修正真实音乐／日历底板误判及旧边缘重复绘制

- **实际复现／根因：** 从X21A／Android9的真实Launcher组件按现有640dpi APK资源路径读取音乐 `com.android.bbkmusic` 与日历 `com.bbk.calendar`，旧v12重放准确出现内层圆角矩形及白色外圈。音乐第一条不透明横截面宽86／256，小于旧35%门槛而被拒绝；日历底板内部一个Alpha249像素低于250，被误认为真实镂空。另确认底板Shader已经包含完整图案，随后再次绘制原Bitmap会叠回旧圆角的软阴影／轮廓。证据 `build/circle-plate-20261028/`，含两份原始PNG、修前／修后及[同源对照图](../../build/circle-plate-20261028/comparison.png)。
- **最小修复／文件：** 生产只改 `DefaultIconCircleRenderer.java`：近不透明底板阈值248；已有高覆盖、连续、对称、单调及中段完整轮廓约束保留，删除多余的35%首横截面限制。确认底板的既有Shader绘制完成后不再叠画原图，保持原前景矩阵及源Bitmap所有权；真正镂空、不规则／含歧义圆形、角落图案及成功命中的managed来源保持保守规则。VERSION升v13使旧最终纹理键失效；不清用户数据、不新增缓存、不放大或中心裁掉前景。对照clean_raw圆形clip／Bitmap绘制与maintained IconManager来源管理，均无当前智能底板分类器，不替换原版核心；原版APK当前缺失。
- **验证：** 扩展原有 `DefaultCircleProbe.java`、`CircleVisualProbe.java`、`run_device_tests.py`，后者支持真实组件资源重放。Android9原生Canvas127项通过，覆盖窄首行、249像素、源软阴影，legacy／adaptive、128／256／384画布，且借用源像素不变、完整前景／真镂空负例保留；旧渲染器新增负控在白圈断言准确失败。334项有效DEFAULT回退策略通过；两枚实际资源原始PNG前后相同，修后不再出现内层圆角边／白圈。测试允许Skia预乘取整的每通道2级差，不将其当形状退化。
- **构建／真机：** 正常构建、v1／v2／v3签名、16KiB ZIP对齐通过，仍1.6.0-T／34；较上一批非签名成员仅classes2.dex变化，资源／Smali／原生库不变。X21A保留数据覆盖安装并拉回核对SHA256；真实桌面音乐红底铺满圆形，日历旧轮廓消失；翻页、底部上滑搜索、设置和BACK返回通过，同PID27997、崩溃缓冲无新增。首次相邻脚本未确保Launcher前台，后续2240底边滑动被系统HOME接管，均未计通过；显式启动Launcher并复用已验2180入口后完成回归，不改默认HOME。
- **交付／边界：** [当前测试APK](../../build/circle-plate-20261028/launcher-1.6.0-T.apk)，SHA256 `e5a093b11c55533a83fac87017c883f8eb7711727379f3bdacbed7c6fa19f4ba`，[验证汇总](../../build/circle-plate-20261028/proof.json)。未拖动图标、调整主题／图标来源／布局／权限／默认桌面；本轮开始时Dock已为设置左／电话右，未按上轮截图回改。临时DEX与PNG清理；原版DT1902A虽连接但未操作。本次确认修复截图同源的两个实例，不宣称所有机型／所有图案完美；三星实际资源及Android15／16本批集成仍待验，图案自带白色设计不无条件删除。仅更新本日志与计划状态，MEMORY.md未更新。

#### 长按桌面设置：禁止通过桌面自身入口卸载Launcher

- **根因／参考：** 原版公共删除资格 `e/s.j(ItemInfo)` 依赖原系统数据与isCanUninstall，未显式排除自身；移植为普通用户应用后，桌面设置指向Launcher自身，跨ROM卸载桥也未拦截该包。已对照clean_launcher_raw相同资格方法及maintained系统应用身份判断；原版APK／clean_launcher对应文件当前缺失。无需伪装系统应用、改数据库或改变其他应用身份。
- **最小修复／文件：** `UninstallCompat.java` 共用精确包名判断，包名及Item两条入口在发起系统卸载前拒绝自身并复用原取消场景；已有其他卸载待确认时不打断它。`e/s.smali` 在原公共删除资格方法最前返回false，覆盖长按菜单及桌面／文件夹拖动入口，后续原规则逐字保留。主题包、普通应用、快捷方式及多用户隔离逻辑保留；只限制Launcher内的自身卸载，系统设置卸载能力不变。
- **验证：** 扩展已有 `test_uninstall_bridge.py` 和 `UninstallTargetProbe.java`；旧桥在新增自身保护断言准确失败，修后包名／Item自身拒绝、普通应用、主题包、确认取消及失败回退通过，既有用户目标95项及Smali执行器回归通过。X21A／Android9真实Intent／Parcel受控46项通过，发起被测试替身拦截，不实际卸载应用。首次设备脚本因Launcher未运行停在pidof，随后直接运行相同DEX；预期计数误写53已按实际46校正，不重复采样凑结果。
- **构建／真机：** 正常构建、v1／v2／v3签名、16KiB ZIP对齐、1.6.0-T／34通过；较上批仅classes.dex／classes2.dex改变，原生库资源不变。保留数据覆盖安装并拉回核对哈希；长按及拖动桌面设置后出现原版“该应用程序无法被删除”提示，未进入系统自身卸载。设置打开、翻页往返通过，同PID23841；默认HOME仍为测试前vivo，未更改。普通应用真实卸载确认／取消UI未验，不能用受控Intent替代。
- **恢复／交付：** 拖动回归曾误改首页顺序和Dock顺序并生成临时文件夹，已解散文件夹并按测试前截图恢复图标顺序，最终实屏留证；未卸载任何包。首次触摸工具漏传swipe参数产生shell探针异常，修正后设独立UI基线，后续崩溃缓冲无新增，非Launcher崩溃。本次设备临时DEX已清理，暂存区不变。证据 `build/self-uninstall-20261028/`；[测试APK](../../build/self-uninstall-20261028/launcher-1.6.0-T.apk)，SHA256 `b571b3ebb509379da436051e89878559775974b81804635c8151380e48cc80e7`。其他ROM／Android15／16本批未验；只更新本条日志，专项优化顺序不变，MEMORY.md未更新。

#### 普通纹理：EGL换代后重建来源及隔离旧编号删除

- **确定根因：** 真实APK的Material→TextureManager→Texture在独立、不共享的GLES上下文换代后仍持有旧普通纹理编号；该编号被新上下文绿色纹理复用时，旧包实际采样为绿色。另一个负控确认释放旧描述符会删除新上下文同编号纹理。两项是受控复现，不当作Z8现场全部根因。对照clean_launcher_raw及maintained Texture／TextureManager；原版APK及clean_launcher对应源码当前缺失。
- **最小修改：** 生产仅改 `smengine/Da.smali` 和 `Ea.smali`。复用已有EGL代际，普通纹理换代后不再暴露旧ID；保留Bitmap／像素Buffer走原上传，已释放像素的旧描述符通过原Manager移除键、原来源加载器重建。构造时区分从未上传与已失效，缺失来源不逐帧重复读取；旧代普通纹理禁止GL删除，新代仍正常删除。保留原retain／recycle规则，不新增Bitmap缓存，不改图标裁剪、阴影、几何、Shader或动画；离屏目标继续原Owner委托，不宣称修复FBO。
- **受控验证：** 扩展既有 `MaterialBindingProbe.java` 与 `run_binding_state_tests.py`。API35 SwiftShader普通纹理恢复48项、删除19项通过，旧包负控分别命中串图及误删；共享来源每代只重建一次、保留像素及别名身份不变、Buffer重新上传、缺失来源不反复解码通过。真实APK Material／TextureManager／Texture执行，测试专用World路由仅接入真实Manager，hb来源受控；不等于完整Launcher同进程EGL恢复。Shader292项、绑定402项回归通过。
- **产物／界面：** 根目录正常构建、v1／v2／v3签名、16KiB ZIP对齐、1.6.0-T／34通过；较Shader修复包非签名成员仅classes.dex变化，原生库不变。API35 ARM64翻译保留数据安装并拉回核对哈希；四页12宫格三动画共18次停稳切页、6组快速反向及搜索、真实系统设置结果、Dock设置、HOME键返回通过，同PID11594，停稳页面／最终首页与修前Golden内容区域像素差0，崩溃缓冲无新增。默认动画已恢复；HOME键不代验全面屏手势。
- **交付／剩余：** [当前测试APK](../../build/texture-context-20261027/launcher-1.6.0-T.apk)，SHA256 `2046688d9d5c0f50828d44e86d9a49ec669fbf3cf2bd822f48175c50620c1767`；[验证汇总](../../build/texture-context-20261027/final-proof.json)及负控／源码／产物证据同目录。真机未操作；Z8／Mali、真实ARM64、Android9本批集成、完整EGL恢复及S20 Pro手势仍待验。收尾时模拟器已断开，两份测试临时文件尚未清理，待该AVD接入后仅移除本次文件，不重跑已通过测试。暂存区未变；仅更新本日志与计划，MEMORY.md未更新。

### 2026-10-27

#### Android15模拟与公共绘制兼容审查

- **参数／环境：** 已读取[iQOO Z8官方参数](https://www.vivo.com.cn/vivo/param/iqooz8)：V2314A、天玑8200／Mali-G610 MC6、1080×2388、最高120Hz、8／12GB RAM；官网为出厂Android13／OriginOS3，不作为用户升级Android15的版本证明。独立AVD使用核对SHA1的Google API35 Play镜像，实际API35、1080×2388、活动显示120Hz；480dpi是假设、RAM受宿主余量限制为3GB。x86_64／ARM64翻译、NVIDIA／SwiftShader不能还原OriginOS或Mali，不作性能或120fps等价结论；原Android16 AVD及真机未操作。基础证据 `build/api35-emulator-20261027/`。
- **ABI确定修复：** x86_64首次启动在SceneNode之前因误入ARM64专用分配器、缺失launcher_batch_compat而失败。`NativeBatchAllocation` 改按现有ClassLoader选中的launcher_opt路径识别ABI，未知路径才看架构；其他ABI继续原JNI，ARM64翻译仍配对ARM64引擎。18个独立JVM、API19／22／23／28／35／36共496项与旧源码负控通过；API35原生x86_64及ARM64翻译实际进入桌面。初次产物79c3456f与此前1127fd75仅classes2.dex不同，原生库未改；真实ARM64门控集成仍待验。
- **公共缓冲审查：** GL封装P、实际Mesh格式x.1／数据y.1、Ca、Shader宿主sa及r／t批量材质在初查时与clean_raw一致，修前f六个公共绑定方法也一致；原版APK及clean_launcher对应文件当前缺失，已读maintained具名对应实现。API35 ART直接加载真实APK Mesh，8种格式、4／48／80顶点及三种坐标宽度72组／22140项通过，覆盖位置、UV、阴影UV、索引、步长／容量／字节序及游标复用；仅排查CPU打包，不证明GPU实际绑定正确，证据 `mesh-readonly/`。
- **纹理失败确定修复：** 受控失效Texture Owner、真实Material.Ht／Texture.Sb及独立采样shader回读证实：一层绑定失败但其他层成功时，原逻辑仍采样上张红图，像素255／0／0。仅在f.Ht失败单元解除旧GL_TEXTURE_2D绑定；正常绑定、UV／矩阵／阴影及Owner恢复逻辑不变。负控79c3456f准确失败，ce994d4c修后12组正常／缺失／恢复402项通过；三动画及搜索／设置回归通过。证据 `build/texture-binding-20261027/` 保留旧Smali、像素结果、误收安装Loading的无效基线及有效四页Golden轮。本修复不恢复缺失素材，不保证缺失采样时没有空白／黑色。
- **Shader代际确定修复：** 本轮直接复用APK真实sa／f，在独立GLES上下文销毁后保留相同对象，再创建无共享的新上下文。旧ce994d4c把正数program3视为可复用；新上下文测试绿色program也为3，实际输出0／255／0，准确复现错误对象复用。生产仅改 `sa.smali` 与 `mymaterial/f.1.smali` 的create及各一个代际字段，复用已有LauncherHomeCompat EGL计数：Shader换代清program与有效位置缓存计数，Material换代复用既有clear清其49个uniform／7个attribute位置。不删除新上下文中的旧数字ID，不改shader源码／原生库／几何，不新增Manager或GL查询；同代际保留原缓存。SceneNode原本每次绘制前即调用Material.create，Gaussian代理create继续进入已有内部Material；原版sa没有此代际门控，maintained显式delete清缓存仅作参考。
- **Shader验证／产物：** 扩展上批两份 `tools/tests/icon_illumination/MaterialBindingProbe.java` 和 `run_binding_state_tests.py`，编译桩不进入DEX。API35 SwiftShader四个独立上下文、两个Material共享Shader、每代20轮重复准备共292项通过，含新program红像素、两层缓存失效、同代不重建／不清缓存、新上下文无关program不被误删；旧包负控准确失败。纹理绑定402项再次通过。正常构建、v1／v2／v3签名、16KiB ZIP对齐及1.6.0-T／34通过；较ce994d4c非签名成员仅classes.dex改变，原生库不变。当批[Shader修复APK](../../build/shader-context-20261027/launcher-1.6.0-T.apk)，SHA256 `5c32505f724a89eea5d9ab53ca8928ae6b89beea2b660ed76b641b29a0546d0b`，安装拉回核对一致，证据 `build/shader-context-20261027/`。
- **本轮界面／路线边界：** API35 ARM64翻译保留数据安装后，四页12宫格三动画各6次停稳翻页、2组快速反向通过，停稳内容与修前Golden差0，动画轮同PID9710。额外CLEAR_TASK尝试触发与clean_raw一致的Launcher.onDestroy→J.c→ua.dc主动kill，9710变10641且首页恢复，不能计为同进程保留Shader的EGL验收。随后10641内搜索、真实系统设置结果、Dock设置、HOME键及翻页通过；生成的底部滑动实际进入AOSP Recents，未计为HOME手势通过，也不据此修改导航。崩溃缓冲无新增，既有PID7012为上批故意失败的探针，非Launcher。默认动画恢复，设备临时文件清理、暂存区不变；final-proof.json分别保留有效与不适用路线。
- **开放范围／停止条件：** 宿主GPU加录屏旧轮仅默认动画完成，百叶窗中全虚拟机／ADB无响应，不能判为Launcher崩溃或由软件轮成功反推单一GPU／录屏原因。Z8现场仍未复现，不能把受控纹理失败或上下文重建当其全部根因；S20 Pro手势空档、普通纹理／VBO／离屏目标随EGL失效、跨ROM／真实ARM64／Android9本批集成仍有未验范围。不重跑纯CPU或同一正常动画来冒充目标机证据；普通纹理后续处理见10-28记录。只更新本日志及计划，MEMORY.md未更新。

#### 定位：融合服务拒绝时保留权限内的provider回退

- **根因／修改：** `WeatherBridge.requestSingleLocation` 在Criteria融合请求抛SecurityException后立即结束，未区分“COARSE权限已撤销”与“融合provider拒绝但网络provider可用”。受控案例复现后，仅在此异常分支复查已有 `hasLocationPermission`；权限仍在时进入现有enabled-provider循环，权限撤销仍立即报错。原20秒期限、单个listener、清理／迟到回调防护、GPS精确权限门控和手动城市优先不变，不新增provider系统或扩大权限。原版依赖独立天气服务、maintained沿用粗定位许可和末次位置；本次复用当前兼容层，未搬换天气核心，原版APK当前缺失。
- **验证／文件：** `tools/tests/oem_compat/run_tests.py` 扩展实际方法摘录，修前在融合拒绝／网络可用断言准确失败；修后336项通过，覆盖API23／28／30／31／35／36条件、粗定位网络成功、无精确权限不转GPS、真实权限撤销立即停止及后续重试。Android9真实LocationListener接口7项通过，服务／权限／偏好仍为替身，不能说已验证真实定位。生产仅改WeatherBridge，另改该测试脚本；相较本轮前b34a9d48正常包，非签名APK成员只有classes2.dex改变。
- **构建／相邻回归：** 正常构建、v1／v2／v3签名、16KiB ZIP对齐、1.6.0-T／34通过。X21A／Android9保留数据安装并拉回逐字节核对；翻页、文件夹、底部上滑搜索／系统设置结果、Dock设置和HOME通过，同PID18446、崩溃缓冲无新增。不修改主题／宫格／动画／权限／默认HOME／定位开关；没有在该机启用真实定位冒充S23现场测试，设备临时文件已清理，暂存区不变。
- **交付／风险：** [测试APK](../../build/android15-compat-20261027/launcher-1.6.0-T.apk)，SHA256 `1127fd752c3b468d11c59ee25bd0cdcdd017962d7a80470b7d48471962e461e0`，包含上一批圆框v12修复。证据 `build/android15-compat-20261027/`，含负控、原生接口、签名及[相邻实屏](../../build/android15-compat-20261027/device-review.png)。S23／其他Android15真机的provider状态、实际定位回调与天气请求未验，不能认定这就是全部自动定位失败的原因；ROM拒绝所有provider仍会报错并清理。仅更新本日志和计划，MEMORY.md未更新。

#### Android15新视频：Z8公共翻页串图与S20 Pro手势返回空档

- **证据／分类：** 用户确认两段视频均为最新1.6.0-T、Android15；第一段为iQOO Z8，第二段为vivo S20 Pro，未取得故障机ADB属性或APK哈希。Z8可见翻页中的图标区域混入其他图标碎片／黑色矩形；用户补充默认动画也不正常，因此转查公共纹理、UV、变换及投影绑定，不能只按百叶窗缺陷处理。S20 Pro明确为底部全面屏手势：抽帧2.65–3.15秒未见首页图标，3.25秒恢复；这不是已量出的Surface丢失时长，视频不足以判断进程重建、窗口可见性或Wallpaper图层归属。
- **原版与边界：** 只读对照clean_launcher_raw，r／t批量材质与原版一致，f包含既有投影／生成纹理恢复，g包含既有投影偏移shader兼容修改；这些差异不等于已确认根因，本轮未修改材质、shader、原生库、HOME或动画。视频约30fps且经压缩，不能测手机刷新率；第二段容器android标记为16，与用户系统说明不一致，按“用户报告15、待设备属性确认”记录，不凭编码元数据改判系统版本。
- **验收／后续：** 两项均未修复，先查Z8所有动画共用的纹理／UV及投影绑定，再按S20 Pro实际手势对齐Activity→Surface→首个有效buffer→SF可见画面；既有Android9／16通过不外推这些故障机。证据同目录的 `video-findings.json`、[Z8抽帧](../../build/android15-compat-20261027/video-1-detail.jpg)及[S20 Pro抽帧](../../build/android15-compat-20261027/video-2-detail.jpg)。兼容验收按同一APK哈希、ROM/API、GPU／驱动、宫格／主题、导航路线及定位provider分开记录；保留原版核心，能力／失败回退由现有兼容Owner承担，不新增机型白名单、随机延迟、页数限制或禁用效果。

#### 默认圆框：补齐组件无法解析时的应用级资源回退

- **确定遗漏／边界：** v11只在存在ResolveInfo时优先读取APK资源；`loadIconForComponentSource` 和 `loadDefaultIconForDesktopItem` 的无组件分支仍直接调用 `PackageManager.getApplicationIcon`，可能重新引入ROM包装图案。新增受控的“Activity解析失败但应用仍存在”案例，修前代码在原始资源优先断言准确失败。这是已复现的代码遗漏，尚不能认定就是S25U截图的唯一根因；当前未连接三星，未取得其真实组件／icon／roundIcon与包装来源。
- **最小修改／文件：** `MaintainedLauncherSettingsHost.java` 将已有原始资源读取收为私有共用方法，两处无组件分支经应用元数据读取同一640dpi资源；组件资源及resolve命名空间优先级保留，资源／包／权限不可用或icon为0时沿原系统回退，分身用户已找到的图标继续原路径。原helper需要ResolveInfo，不能直接处理无组件输入，因此复用内部资源操作而不伪造Activity。`DefaultIconCircleRenderer.java` 仅VERSION改为v12，使旧最终纹理键失效；裁剪、颜色、阴影、白色素材及绘制算法未改，无新Manager／缓存，也不清用户图标数据。
- **回归脚本／结果：** 扩展 `tools/tests/oem_compat/run_tests.py` 的实际摘录方法，114项通过，涵盖组件／应用资源、规范密度、资源缺失／拒绝、空输入和分身优先；旧源码负控命中上述遗漏。`icon_metadata/run_key_source_device_tests.py` 仅补新依赖的夹具与版本失效断言，Android9两次新ART进程各480组／1685项通过，圆框版本、开关、来源更新和来源缺失改变相应键；受控Owner检查不等于三星资源验证。Android9原生圆框回退策略334项通过，裁剪源码除VERSION外与修前完全一致。
- **构建／真机：** 正常构建、v1／v2／v3签名、16KiB ZIP对齐、1.6.0-T／34检查通过。X21A／Android9保留数据安装并拉回核对哈希，相较87ca6d81非签名成员只有classes2.dex改变。20宫格原布局下，翻页、文件夹、底部上滑搜索／系统设置结果、Dock设置和HOME通过，同PID17119、崩溃缓冲无新增；第二页抽检区域与修前像素差0，不扩展为整屏／全部图标一致性证明。无组件分支由受控案例验证，本机正常组件路线只作相邻回归。
- **交付／剩余：** [测试APK](../../build/default-circle-source-20261027/launcher-1.6.0-T.apk)，SHA256 `b34a9d485419cd04e7959d2257162093555d5667ae48ed89cd7ec91c02e780a4`；完整证据 `build/default-circle-source-20261027/`，含旧源码负控、资源／键检查、签名、产物及[实屏](../../build/default-circle-source-20261027/final-review.png)。未改手机主题／动画／宫格／权限／默认HOME／快捷桌面开关，临时触摸文件已清理，暂存区不变；仅更新本日志及计划，MEMORY.md未更新。三星实际素材、平台选中的icon／roundIcon、分身包装和Android16／跨ROM最终像素仍待验；资源不可用时保留的系统回退仍可能带ROM外观，不强行抹除白边或内容。

#### 快捷桌面：首次布局／绘制耗时归因

- **范围／证据：** 复核10-26正常87ca6d81包在V2458A／Android16的现有五份首次打开atrace，不新增设备样本或把旧样本记成新回归。五份均无缓冲溢出，按同一Popup首个draw和所属RenderThread帧拆解；脚本及结果集中在 `build/quickdesktop-draw-20261027/`，主结果为 `historical-five.json`。
- **定位：** 五次实际layout为0.074／0.074／0.126／0.130／0.091ms；每次首次遍历有两次框架measure和一次layout，未见自定义重复布局循环。Popup首draw中位12.876ms，其中 `Record View#draw()` 2.259ms、`postAndWait` 9.384ms；对应RenderThread帧34.819ms，包含prepareTree 9.252ms、全分辨率1260×2800背景上传5.544ms和flush layers 19.472ms。上述包含／跨线程耗时不能相加，也不等于SF物理可见首帧或整页打开时长。
- **来源／结论：** 每份记录中同一纹理上传ID均只出现一次，全分辨率背景上传一次；这只证明当前可见标记没有重复，不扩大成所有图片来源绝无重复。当前Content无自定义measure/layout，素材在构造时加载，绘制消费现有Bitmap，普通位移不重解码；clean原版通过独立卡片树呈现，当前原版APK缺失，maintained无等价移植宿主，未以不同Owner替换当前实现。剩余主要指向首次RenderThread资源／硬件层工作，没有确认可删除的重复调用。
- **处理／边界：** 本轮不改生产、不构建／安装、不调整手机状态，不删除硬件层或新增预载／缓存；是否改变层策略需目标GPU的首帧和动画全程对照，当前未实施，首次绘制成本仍开放。静态布局／指令录制审查到此收口，不重跑Popup或裁剪实验。现有五份范围／嵌套／layout／纹理ID检查通过，APK仍87ca6d81，暂存区不变；仅更新本文及计划，MEMORY.md未更新。

#### 快捷桌面：Android9真实UI与触摸交接补验

- **基线／范围：** X21A／Android9、当前20宫格／默认动画，安装包拉回核对为87ca6d81（1.6.0-T／34）。沿已有授权将原来关闭的快捷桌面临时开启；不改生产代码、不重建或重装，不调整主题、布局、权限、日志及默认HOME。本轮是10-26裁剪修复后的旧系统UI补验，不是新的性能对照。
- **真实路线：** 首屏右滑打开后分别左滑、HOME、BACK关闭；三条路线均打开时1个Launcher Popup、关闭后0个，随后真实翻页成功。快捷桌面搜索交接时Popup为0，输入settings并实际打开系统设置，再HOME及翻页通过；文件夹开关、底部上滑搜索也通过。全程同PID4246，崩溃缓冲无新增，未复现本范围内的关闭后触摸遮挡，不据此增加无依据修复。
- **恢复／证据：** 开关恢复原关闭，实屏确认；关闭状态右滑不出现Popup，最终回到首页。设备临时XML及触摸DEX清理，暂存区不变；仅更新本文及计划，MEMORY.md未更新。证据 `build/quickdesktop-real9-20261027/`，含三条关闭路线窗口快照、搜索结果Activity、原始／恢复设置实屏及 `final-proof.json`；[实屏对照](../../build/quickdesktop-real9-20261027/final-review.png)。滚动后uiautomator曾返回空Root，未把旧XML当新状态，开关判断与恢复使用当次实屏。
- **边界：** 当前支付卡片提供方为支付宝；微信裁剪原生检查和Android16实屏结果见10-26，不声称本轮覆盖Android9微信完整UI。其他ROM、首次布局／绘制耗时及长稳仍开放；本轮通过的窗口清除／触摸／搜索路线冻结，不重复循环代替扩大覆盖。

#### 动画：Android16当前12宫格九页补验

- **目的／基线：** 补10-26按需批量分配后、最新无诊断1.6.0-T／34的Android16真实三动画短测。当前仅操作V2458A，APK为87ca6d81，12宫格、现有9页，原动画为默认0；原System／Global的 `launcher_page_animation` 均为null，已先保存界面／XML与值。本轮不改生产代码、不重建、不安装APK，不改宫格、主题、布局或默认HOME。
- **范围：** 默认0、百叶窗4、立体翻转3各完成现有9页前后翻动（8次前进＋8次后退）及4组快速反向；合计48次停稳页间翻动、12组快速反向。每动画保存17张停稳页面、4张快速反向结果，以及35秒1080×2400录屏。没有缩减页数或图标数，也未将当前12宫格的通过扩大为20宫格／任意布局证明。
- **图标／标题：** 每动画128处可见Cell标题的二值字形与默认基线完全一致，未见停稳后镜像；对应128处图标占用检查均保留图案，最低比值约0.998。12组快速反向均回到首页；停稳内容区域与基线的平均RGB差最大约0.011／255，差异限于动态时钟等，不能声称全屏逐像素相同。所抽取的百叶窗／翻转慢速区间可见旋转页片间隙，停稳后消失；本轮未复现持续黑条、整页图标丢失或标题反转，不把任何旋转间隙一概标为故障或已修复。
- **稳定性／相邻路线：** 全程同PID19906、崩溃缓冲无新增。恢复默认后文件夹开关、搜索结果启动系统设置、Dock设置、快捷桌面打开及HOME返回通过，最终无Launcher Popup残留。屏幕录制及有限抽帧不等于真实显示fps、120Hz或长期稳定性验收。
- **恢复／证据：** 选择页已确认“默认动画／当前”，动画恢复0，System／Global键恢复原null；原12宫格与布局保持，安装包SHA256仍为 `87ca6d81678d0ac7b1e3cf343a9f7a4950294e46507250e2ea7ebacde3dfb91a`。设备临时录屏／XML清理，暂存区不变，仅更新本日志与计划；MEMORY.md未更新。完整证据 `build/animations-real16-20261027/`；[百叶窗录屏](../../build/animations-real16-20261027/blinds/route.mp4)、[标题与恢复对照](../../build/animations-real16-20261027/final-review.png)。
- **剩余：** V2458A当前范围补验完成；故障iQOO11、其他GPU／ROM、20宫格、32位实装、实际16KiB内核及长稳仍未全部验收，不能关闭百叶窗全机型反馈。后续只按新风险或待验设备补矩阵，不重跑本轮72次手势冒充扩大覆盖。

#### 冷启动：首屏采样与分类方法元数据候选撤回

- **当前证据：** 在最新87ca6d81正常实现上补Android9／16方法采样，首屏GL仍主要花在图标创建／合成，以及绑定后的投影图片解码／上传。未取得可删重复投影读取的证据；图标目录拼音索引属于并行后台CPU，不能算成GL阻塞。Android16采样wall字段与标记时间单位不一致，已从分析结论排除；采样CPU与栈仅用于找Owner，不能将采样条目当精确调用次数或稳定耗时。
- **候选范围：** `resizeClassification` 每张图都反射查找同一个原版 `f.c(Bitmap)`。试验只在现有分类Owner保存固定Method，仍对当前Bitmap每次调用原分类器；未缓存Bitmap／分类结果、改色彩算法、提前释放Loading或新增Manager。clean原版直接调用该分类器；maintained是不同引擎，未替换其核心。原版主APK当前缺失，没有声称完成新的APK反编译对照。该生产候选最终撤回。
- **隔离检查：** 新增 `tools/tests/icon_raster/run_classifier_metadata_tests.py`。两台真机各1553项通过，覆盖当前像素而非旧Item颜色、空／回收输入、异常／空返回回退、失败查找重试及并发每次调用；512次普通调用的方法查找512→1，分类调用次数不减。旧源码负控在预期查找次数处失败；这是生产反射逻辑＋受控分类器，不能代替真实GPU／完整色彩回归。恢复原实现后，该工具默认控制组也通过（查找512→512）。
- **性能准入：** 两包使用相同临时启动标记，五样本未启用方法采样。中断约两小时后两台仍为同一基线、布局和解锁状态，补采修前组作为主对照；原组保留，不混算。主对照PAGE_READY中位：X21A／Android9为2156→2272ms，场景绑定1417→1447ms；V2458A／Android16为1867→1901ms，场景绑定1547→1585ms。非交错A/B，没有收益，不能以查找次数下降宣称冷启动变快，也不凭小样本断言候选造成因果退化。候选正常APK为6c4188c0，未交付；元数据复用实验冻结。
- **撤回与验证：** 生产 `IconRasterDiagnostics.java` 及临时 `LauncherStartupDiagnostics.java` 逐字节恢复，四份正常构建产物恢复为原文件。两台保留数据回装87ca6d81并拉回核对，签名／16KiB ZIP对齐通过，仍为1.6.0-T／34。恢复后Android9同PID27526、Android16同PID19906完成文件夹／翻页／搜索结果／设置／HOME；Android16另验快捷桌面打开及HOME清除Popup，崩溃缓冲无新增。最终DEX无候选字段或采样标记，设备临时文件已清理；未改主题／布局／权限／动画／日志／默认HOME，暂存区不变。
- **保留与剩余：** 本批仅保留上述测试工具和本日志／计划状态更新，未保留性能候选生产代码。证据集中在 `build/startup-gl-current-20261026/`，含完整两机30次非采样标记运行（中断前各5、续测修前各5、候选各5）及两份探索采样；这些不等于物理首帧、首次安装或全ROM验收。继续使用[正常测试APK](../../build/quickdesktop-window-20261026/launcher-1.6.0-T.apk)，SHA256 `87ca6d81678d0ac7b1e3cf343a9f7a4950294e46507250e2ea7ebacde3dfb91a`。整体冷启动仍开放；原定Android16动画补验见本日对应记录，不重跑此元数据实验。MEMORY.md未更新。

### 2026-10-26

#### 快捷桌面：窗口链审计与首次微信角标裁剪

- **定位：** V2458A／Android16正常包首次右滑的RootView输入处理约128ms，热开约0.95ms。临时分段五轮确认：每轮Popup仅创建／显示一次，构造配置中位0.065ms、`showAtLocation`约11.125ms，背景就绪回调约11.349ms；三者有包含关系，不能相加。资格检查中位约0.026ms，未删实时工作区校验或触摸交接。窗口链无可安全删除的重复显示，按计划冻结，不池化常驻窗口或改动画。
- **真实热点：** 现有微信支付角标为698×698；首次创建内容时 `loadProjectWechatBadge → cropTransparentBounds` 逐像素调用 `getPixel`，共487204次。诊断中裁剪102.830ms、内容初始化116.117ms，发生在Popup显示之前；普通关闭／重开沿用内容，不能称每次打开都会裁剪。这里是移植宿主的现有角标边界处理；clean原版及maintained没有同一宿主实现，保留原版手势、资源、布局和现有裁剪语义，未替换核心。原版主APK当前缺失，未声称完成新的APK反编译对照。
- **最小修复／文件：** 仅 `QuickDesktopContentView.java::cropTransparentBounds` 改为本次调用内逐行 `getPixels`，同一Alpha扫描及min/max边界不变；实图变为698次行读取，仅增加约2.73KiB临时行数组。空／已回收／全透明／全幅的返回规则、原Bitmap所有权和裁剪结果不变，不新增Bitmap缓存、Manager、线程或延时。Controller／Host／Capture未保留修改。
- **原生验证：** 新增 `tools/tests/quickdesktop/run_badge_crop_tests.py`，提取修前／修后实际方法，在Android9与16各通过569项检查：原PNG和140组尺寸／Alpha形状的输出尺寸、像素、返回身份及源图不变；旧方法负控在逐行读取断言准确失败。同图预热后交替调用的五样本裁剪中位：Android9为135.776→8.618ms，Android16为74.681→1.884ms；这些是该函数耗时，不冒称整页或Launcher启动指标。
- **正常包首次打开五样本：** V2458A同数据／12宫格／原微信支付配置，前后各五次新进程，桌面就绪后首次右滑；非交错A/B。最长RootView输入处理wall中位134.958→28.455ms，CPU中位134.696→28.198ms；每轮Popup显示1个、关闭后0个，证明本次减少同步阻塞。正常包与诊断包样本严格分开，不将上述数值当成SF可见首帧、完整快捷桌面显示时间、整体冷启动或120fps证明。
- **回归／边界：** Android16最终包的五轮首次开关、快捷桌面内搜索交接／结果启动、BACK／HOME、短滑反向、关闭后桌面翻页、文件夹及设置通过，同PID27367，崩溃缓冲无新增。Android9最终包文件夹、翻页、搜索结果／设置／HOME通过，同PID20701，最终回归基线后崩溃缓冲无新增；Android9真实快捷桌面UI未操作，不能由原生裁剪测试代验。实屏角标视觉正常，整屏含时钟／通知等动态内容，不作全屏逐像素相同结论。其他ROM、不同支付提供方完整UI与长稳仍待验收，剩余首次布局／绘制停顿没有关闭。
- **交付／恢复：** 完整构建、签名、16KiB ZIP对齐、两机保留数据安装及拉回哈希通过，版本1.6.0-T／34；相较4410a6ed正常包仅classes2.dex改变（排除签名），原PNG／资源／Smali／原生库不变。[测试APK](../../build/quickdesktop-window-20261026/launcher-1.6.0-T.apk)，SHA256 `87ca6d81678d0ac7b1e3cf343a9f7a4950294e46507250e2ea7ebacde3dfb91a`。诊断源码／产物已恢复，最终DEX确认无 `QuickDesktopWindowProbe` 等临时类／文件名，临时设备文件清理且tracing关闭。未调整开关／支付提供方／主题／布局／权限／默认HOME／日志，暂存区不变。证据集中在 `build/quickdesktop-window-20261026/`；MEMORY.md未更新。

#### 文件夹开关：元数据、标题纹理与建页坐标复用

- **已保留的前两批：** `Cell.draw → alignStaticIconPixelGrid` 复用既有Field／Method缓存；应用标题仅在同GO画笔身份、尺寸及EGL代际内复用现有纹理描述符，保留原释放责任。匿名诊断三轮文字上传3／3／3→3／1／1；最终代际限制通过518项标题准入、103项多页／Dock比例及29项像素／元数据检查。前两批最长帧未证明改善，不再重复计数和字段缓存实验。证据保留在 `build/folder-metadata-20261026/`、`build/folder-textures-20261026/`。
- **本批根因：** 剩余打开长帧的方法采样中，输入／打开事件约51ms CPU，建页链进入 `M.fn()`；`fa.ir()` 已返回适配后的本页坐标副本，创建循环却逐格再次执行 `adjustY`（采样约6.9ms）。原版clean实现直接消费返回坐标；当前原版APK缺失，未冒称完成APK新比对。maintained不是同一场景引擎，不替换其核心。自定义atrace分段标记在本机未出数，诊断包启动采样本身有开销，只用方法样本定位调用，不用诊断帧作性能收益。
- **最小修改／文件：** `view/b/M.smali` 建页循环直接消费已适配快照Y；空／原始数组仍走既有 `adjustY`。没有更换几何公式、跨次缓存坐标、改变图标大小／页数／动画或新增Bitmap缓存。前两批的 `F.smali`、`Da.smali`、`LauncherSettingBridge.java`、`LauncherHomeCompat.java` 保留；本批未再修改它们。测试新增 `run_position_consumption_tests.py`，扩展既有 `run_creation_gate_tests.py` 解释器。
- **行为检查：** 实际Smali分支10项、生产几何1187项、既有创建门控346项通过；覆盖适配快照、原始／空数组及普通页面。旧M源码负控在重复适配处失败。最终DEX无临时 `FolderSceneProbe`／纹理／方法采样类，诊断源码已恢复，未夹带诊断构建。
- **最终五样本：** X21A／Android9、20宫格／默认动画、原两应用文件夹，预热一次、同PID16312五轮，无atrace溢出。基线沿用紧邻前版91e38f0c同配置五样本（PID13980），**非交错A/B**。每轮最长GL帧中位：打开94.790→71.619ms，关闭53.284→59.132ms；本组打开下降，关闭未改善，**文件夹可感知停顿仍开放**，不据此宣称整体流畅度或冷启动解决。五轮开／关文件夹区域与前版逐像素相同。原始数据及CPU／缓冲拆分见 `build/folder-scene-20261026/`。
- **实机回归／工具修正：** X21A文件夹五轮、翻页、设置、底部上滑搜索、结果启动与HOME通过，同PID16312，崩溃缓冲无新增。V2458A／Android16、12宫格原三应用文件夹三轮及同类相邻路线通过，同PID12004、默认HOME未变；其安装前包为4b7e2440，早于多批修复，只作功能覆盖，不作本次单改动像素／速度A/B。Android16新增崩溃来自shell触摸工具PID12833：旧 `InputManager.getInstance()` 存在但依赖Application，在app_process中空指针。仅修测试工具 `TouchInput.java` 的该失败回退，并扩展 `search_gesture/run_tests.py`；81项手势及旧接口／新接口／无Application／拒绝／缺失5组通过，旧工具负控准确失败；两台真机工具复查通过，无新崩溃。未修改生产搜索入口。
- **交付／恢复：** 构建、签名、16KiB ZIP对齐、版本1.6.0-T／34及两机安装拉回哈希通过；相对91e38f0c仅classes.dex改变（排除签名）。[建页修复测试APK](../../build/folder-scene-20261026/launcher-1.6.0-T.apk)，SHA256 `98e9a55ea0cf7ecc7cfeebeb5f2799d23d2c55b92e735a4466bfde30fc0d2df2`。两机回到桌面，主题／宫格／布局／权限／默认桌面／动画／日志开关均未调整；临时设备采样与触摸文件已清理，tracing关闭，暂存区不变。MEMORY.md未更新。
- **续查来源键：** `FolderIcons.la.Ui → buildTextureCacheKey` 内已有单次来源快照；CUSTOM文件解码、IMPROVED请求分别仍为每键1次，不能跨调用缓存而跳过后续来源到达／替换检查。确认重复的是该键内两次 `IconVisualMetrics.resolve`，试验仅改为调用现有快照重载，未新增缓存。clean原版没有移植层的物理来源键，maintained为另一引擎，均不能直接替换现有身份与失效规则。
- **未准入候选：** 扩展既有 `icon_metadata/run_key_source_device_tests.py`，补当前依赖的测试替身。Android9／16各两次新ART进程，每次480组来源、192组几何对照共2074项检查通过；键全文、来源失效／缺失、几何不可用及下次调用实时变化保留，几何解析2→1，旧源码负控准确失败。候选SHA256 `45b3b9ad65fb0dc32ce1da3ba892c67c849fffa6f26c1bfa9b28f27c0cb4c994`，两机安装及相邻路线通过，但**不交付为性能优化**；这些是受控Owner与Android Bitmap检查，不是目标三星／魅族验收。
- **本轮五样本与撤回：** X21A同配置、前后各预热一次并新采五轮，非交错A/B；最长GL帧中位打开65.173→75.262ms、关闭48.739→54.913ms；全部GL帧CPU累计中位打开205.184→217.469ms、关闭130.272→144.218ms。未证明收益，不能仅凭调用次数减少准入，也不据小样本断言因果退化。五轮开／关文件夹区域逐像素相同；Android9／16候选翻页、设置、搜索结果启动和HOME通过，同进程18511／17519，崩溃缓冲无新增。生产Java逐字节恢复，正常包重建／回装结果见本条末尾；试验源码、被否决APK与证据仅保留在 `build/folder-key-geometry-20261026/`，不反复重做该试验。
- **本轮恢复交付：** 正常包重建成功，签名／16KiB ZIP对齐通过；相对任务前98e9a55e，全部非签名APK成员逐字节一致。两机已保留数据回装并拉回核对哈希，文件夹打开／关闭及HOME正常，同进程19624／19237，崩溃缓冲无新增，默认HOME仍为锤子；Android9文件夹区域与基线逐像素一致。采样关闭、临时触摸／测试文件清理，未调整主题／宫格／权限／动画／日志，暂存区不变。[恢复后的正常测试APK](../../build/folder-key-geometry-20261026/launcher-1.6.0-T.apk)，SHA256 `4410a6ed70c02eca878b9586420a1ebd3af7cf8999ffb32ab726178ec1a43c16`，版本仍为1.6.0-T／34；本轮仅保留测试工具和本文／计划变更，未保留性能候选生产代码。
- **剩余：** 文件夹可感知停顿继续开放，真实主题／倍率／改名及EGL重建全矩阵、目标三星／魅族／iQOO和长稳未验。本轮来源键重复解析核对已结束；下一项按专项计划转到快捷桌面资格检查／Popup创建和显示链，不新加裸Bitmap缓存。MEMORY.md未更新。

#### 魅族高刷、三星默认图标与自动定位兼容候选

- **基线：** 用户确认旧包为官方 [v1.5.8](https://github.com/RANH-F/Smartisan-original-launcher/releases/tag/v1.5.8)，对应提交 `5d13886328d94840391a946132f393ad940a84ba`，与本地 HEAD／tag 一致。已对照该版本源码；未把其他同号历史构建当基线，也未在故障魅族上完成前后对照。
- **高刷：** 当前 GL Surface 已请求高刷，但所属 Activity Window 缺少同步请求；复用已有同分辨率最高刷新率选择，在 Surface 回调处同时申请 Window。保留 vivo 已有效的 Surface 路径、显式显示模式和系统刷新策略。本项是兼容候选，尚不能断定该缺口就是魅族锁60Hz的现场根因，也不承诺系统批准或每帧达到120fps。
- **默认图标：** API26以上原来经 `PackageManager.loadIcon`，可能取得厂商加工的 Drawable，旧系统却直接取 APK 资源。现统一优先读取组件资源并固定取图密度，保留资源不可用时的原回退；圆框版本升为 v11，使旧最终合成缓存失效。未改圆框绘制算法或抹除素材中的白色设计。系统也可能在元数据中选择不同 icon／roundIcon，且尚无 S25U 实际资源，故同应用跨 ROM 一致性及白边反馈仍开放。
- **定位：** 旧实现仅请求 network provider，没有超时；网络定位服务不可用或不回调时会一直等待。改为平台 Criteria 融合定位，缺失时仅尝试已启用且有权限的 provider；20秒超时、成功／失败统一注销监听和定时任务，允许后续重试，不新增权限。天气页改为随既有天气偏好变更刷新，离开即注销，替换固定时间轮询，避免晚到结果不显示。
- **文件：** `LauncherSettingBridge.java`、`MaintainedLauncherSettingsHost.java`、`DefaultIconCircleRenderer.java`、`WeatherBridge.java`；新增 `tools/tests/oem_compat/run_tests.py`。复用现有刷新率选择、图标来源和天气状态所有者，未新增 Manager／Service／Bitmap 缓存。
- **验证：** 受控测试：定位258、原始图标44、Window／Surface请求34、页面监听生命周期10；前三项旧源码负控均在对应行为失败。Android9真实框架定位回调接口兼容检查通过（服务为替身，未采集位置）；原生圆框88、回退策略334通过。构建、签名、16KiB ZIP对齐、版本1.6.0-T／34、保留数据安装及拉回哈希通过。X21A实屏文件夹开关、翻页、设置、底部上滑搜索、结果启动与HOME返回通过，同PID5755，崩溃缓冲无新增。天气开关保持关闭，未进行真实定位或天气页实屏验收，未更改权限／布局／主题／默认桌面。
- **剩余／交付：** Meizu20／S25U／S23均未连接，三项故障现场验收仍未完成；真实定位还受系统服务、权限和网络条件影响。证据 `build/oem-compat-20261026/`；[候选APK](../../build/oem-compat-20261026/launcher-1.6.0-T.apk)，SHA256 `b9a27b98da3bb5e8d4d430253b190e92113fb1629adaabcd34a71ee1c0a99850`。相较本轮基线，仅 `classes2.dex` 改变（排除签名）。Folder性能修复按新增反馈暂停，未夹带改动。MEMORY.md未更新。

#### 搜索入口回归与冷启动候选评估

- **搜索：** 相同包、设置及上滑位置，系统 `input swipe` 未打开搜索，现有连续触摸工具可以打开；完成五轮搜索 `settings`、启动系统设置及 HOME 返回，同 PID 20339。先前未打开归于自动化输入路线差异，本轮未证实搜索生产回归，未修改入口判断。
- **修复：** `tools/tests/search_gesture/run_tests.py` 的旧夹具缺少新增多指接口，导致编译失败；补齐后81项手势检查及新旧输入服务、拒绝／缺失服务检查通过，覆盖2／3／4指取消。
- **冷启动：** 当前包方法采样定位到候选检查重复获取私有目录。只复用目录路径的候选虽通过204项实时文件／目录、Owner及并发检查，五样本 PAGE_READY 中位却为2077→2173ms，未通过性能准入，生产与专用测试改动已撤回，不作为交付优化。该指标是 Activity 到页面就绪，含临时标记，不等于物理首帧或完整冷启动。
- **证据／边界：** `build/search-entry-20261026/`、`build/startup-current-20261026/`。安装未完成的一组采样已排除；临时采样源码逐字节恢复，已回装不含采样的1.6.0-T，签名／对齐及安装哈希核对通过；非签名APK成员与任务前完全一致。正式包搜索／设置结果启动、文件夹开关和翻页实屏通过，7处静态区域像素一致，最终回装后无新增崩溃条目；11:04的夹具断言来自预期负控，不是Launcher崩溃。Loading期间一次文件夹点按已排除并在就绪后补验。临时设备文件已清理。最终SHA256 `829fb680f22fc57dd3f42cf93d8206fbd75f7b42d01e8bf53499bd82fe561ede`。整体冷启动仍未解决，目录复用候选冻结，不再重复该微任务。MEMORY.md未更新。

#### 测试版命名与文档整理

- **修改：** 三处版本入口同步为 `1.6.0-T / 34`。主日志按问题合并，完整旧流水与旧计划集中归档；删除重复的每日长摘要和过时的固定偏移改版本示例。
- **验证：** 最终 APK 与真机设置页均显示 `1.6.0-T`；文档检查覆盖正文保留、日期顺序、章节锚点、新增链接及暂存区不变。
- **文件：** 版本三处、README、AGENTS、文档索引、构建指南、APK 结构及本日志／专项计划。仅整理文档的这一轮未改代码、未重建或安装 APK。

#### 关于我们：编译作者整行跳转

- **原因／修改：** 监听原来只绑在右侧名字。改绑既有整行 `setting_follow_weixin`，移除名字单独的焦点设置，保留布局及 B 站地址。
- **文件：** `MaintainedLauncherSettingsHost.java`、`setting_follow_view.xml`。
- **验证：** vivo X21A／Android9 的左侧标题、中间空白、右侧名字均打开 `https://space.bilibili.com/284480387`，返回正常。构建、签名、对齐、保留数据安装及拉回哈希核对通过。
- **剩余：** 其他 ROM、已安装 B 站客户端时的接管路径未实测。

#### 默认圆框：跨包装差异与白边

- **原因／修改：** Bitmap 与 Adaptive 前景走了不同底板判断；已有圆底又带透明留白时会叠出白圈。复用原扫描算法统一判断，识别满足条件的大底板，并在替换背景前清空本次私有画布；缓存版本升为 v10。
- **文件：** `DefaultIconCircleRenderer.java`；相应原生绘制测试及可视对照工具。
- **验证：** Android9 原生 Canvas 88 项、来源回退策略 334 项通过；旧实现负控复现差异。合成素材对照见 `build/default-circle-wrapper-20261026/native-comparison.png`。
- **剩余：** 未取得两台故障手机上 NewBox 的实际 Drawable，双机反馈尚未关闭；合成测试不能替代该现场。

#### 原生批量节点：按需扩容

- **原因／修改：** 前一版为修越界而扩大全部节点，普通节点也多占内存。现只扩三类批量写入节点，普通节点恢复原分配；保留原构造／释放责任、12／20宫格、动画和页数。
- **文件：** `SceneNode.smali`、`NativeBatchAllocation.java`、原生桥源码及 arm64 库、补丁／构建工具。
- **验证：** Android9／16 原生边界 162 项、初始化及 10000 轮创建释放通过；受控 5000 节点且 5% 为批量节点的五样本，分配 39.37→11.35MiB。Android9 三动画短测、五次启动及文件夹／设置往返通过，动画已恢复默认值 0。
- **剩余：** 上述分配量不是整机内存收益。整体启动、长稳、故障 iQOO、32位实装、12宫格和真实16KiB内核未全部验收；本轮搜索上滑未打开，不能记通过。

**本日交付与证据：** [测试 APK](../../build/docs-order-20261026/launcher-1.6.0-T.apk)；SHA256 `4b7e244037a8fc47a33d91035a78c9460f0f1fe98d45e088155b7cc1556e06b3`。证据目录：`build/docs-order-20261026/`、`build/default-circle-wrapper-20261026/`、`build/blinds-video-20261025/selective-allocation/`。[完整原始记录](archive/DEVELOPMENT_HISTORY.md#2026-10-26)。

### 2026-10-25

#### 百叶窗、标题镜像与闪退

- **原因／修改：** 主线程读取了 GL 临时坐标；arm64 批量光照数组从第17格起越出原对象。改用 GL 发布的标量快照，并修复原生存储边界。
- **验证：** 原库越界及旧线程路径负控有效；V2458A 上默认、百叶窗、立体翻转及相邻功能短测通过。
- **后续状态：** 当天的“全部节点扩容”已被 10-26 按需分配取代，不能恢复。目标 iQOO 与长期稳定仍缺实测。

#### 快捷桌面：取消读回与模糊计算

- **修改：** 场景更新后补查已失效请求，避免无效整屏读回；一次模糊调用内复用精确整数商表，保留原参数及像素结果。
- **验证：** 世代、手势、像素／预算检查及 V2458A 功能回归通过；模糊中位 6.645→3.079ms，首次总链未改善，不能称首次打开卡顿已解决。
- **已撤回：** 常驻13.46MiB的单缓冲池与无时间收益的索引预计算。后续只查窗口创建／显示链，不重复池化实验。

#### 图标、备份与设置页

- **修改：** 自定义图标改用抗碰撞身份，修复新写入／导出／恢复的命名碰撞；资源图标复用正确的设置资源表。About 的作者链接、QQ群及本地支持开发者页沿用原设置导航。
- **验证／边界：** 对应原生检查、实际备份恢复／撤销及有限主题、压力路线已记录。旧算法已经覆盖的图片无法自动找回；时钟白盘有合法资源来源，不能将其直接判成缓存错误。作者点击范围由 10-26 的整行实现取代。

证据：`build/blinds-video-20261025/`、`build/quickdesktop-stages-20261025/`、`build/quickdesktop-preread-20261025/`、`build/finish-real16-20261025/`、`build/theme-icon-refresh-160-20261025/`。[完整原始记录](archive/DEVELOPMENT_HISTORY.md#2026-10-25)。

### 2026-10-24

#### 快捷桌面触摸与覆盖返回

- **原因／修改：** 零进度终止事件遗漏可留下触摸遮挡；修复终止清理，并核对半开、多指及截图失败路径。
- **验证：** Android9／16 的相应有限路线通过；没有据此关闭全部窗口、厂商 ROM 或长稳矩阵。

#### 刷新率、HOME 与图标

- **修改：** 修复设置窗口高刷申请交接及 HOME 别名重复初始化；默认圆框处理实心圆角底板。默认桌面设置文案和页面职责收敛。
- **验证／边界：** vivo 设置页有90→120Hz五轮对照；模拟器只验证30／60节拍。魅族120Hz、OPPO手势闪回仍开放，系统刷新率显示不等于实际渲染帧率。圆框后续以10-26修复为准。

#### 冷启动与授权审计

- **结论：** 投影 PNG 预载为剩余热点，但逐图检查未发现可删除的重复解码；不新加裸 Bitmap 缓存。许可审计保留既有木兰授权，非商业草案的权属仍待确认。

[完整原始记录及逐次设备证据](archive/DEVELOPMENT_HISTORY.md#2026-10-24)。

### 2026-10-23

- **修改：** 修复多页总览 Dock 图标比例／尺寸、加载结束后的状态栏黑带；复用同次合成几何与实际圆框策略，减少重复反射和变体数组复制，跳过普通主题零几何阶段的提前壁纸分析。
- **验证：** 对应 Android9 原生检查、五样本、像素与搜索／设置回归见原始记录。
- **边界：** 局部调用成本下降不代表整体冷启动已解决，透明／毛玻璃与其他 ROM 未全部验收。
- **证据：** [10-23 完整记录](archive/DEVELOPMENT_HISTORY.md#2026-10-23)。

### 2026-10-22

- **修改：** 同次静态合成及键生成复用已解析来源；修复图标数据库写入结果误报，并处理 P10／Android7 的启动与资源兼容问题。
- **已否决：** 最终纹理磁盘缓存、无条件延后页面；不以启动更快但首滑变差的候选交付。
- **边界：** P10 路线和局部缓存测试不能代表完整跨 ROM 或整体启动验收。
- **证据：** [10-22 完整记录](archive/DEVELOPMENT_HISTORY.md#2026-10-22)。

### 2026-10-21

- **修改：** 修复来源目录构建与发布的世代失效交接；复用已有预热线程，减少重复 Alpha 提取、颜色分类逐像素调用及诊断边界扫描。
- **已否决：** 软件准备简单前移后再等待的候选，完整启动变慢，未保留。
- **边界：** 局部读取／分类收益不代表首屏完成链已优化完。
- **证据：** [10-21 完整记录](archive/DEVELOPMENT_HISTORY.md#2026-10-21)。

### 2026-10-20

- **修改：** SAF 导出补齐同名保护、取消清理、真实 URI 追踪、journal 写后确认、损坏停止及权限失效处理。
- **验证：** Android16 专用目录实际导出／回读／取消与授权失效路线完成，备份位置按约恢复；没有恢复或覆盖用户桌面数据。
- **边界：** 该目录、Provider 与设备范围的通过，不等于全 ROM 全历史备份格式通过。
- **证据：** [10-20 完整记录](archive/DEVELOPMENT_HISTORY.md#2026-10-20)。

### 2026-10-19

- **修改：** 默认未匹配圆框按实际来源判定；修复恢复预览、孤儿／环引用、旧撤销快照取消保护及操作锁；减少 Folder 单次几何重复计算并修复首次动画步长。
- **验证／边界：** 对应隔离与设备测试保留；Android9 当天搜索入口曾通过，不替代10-26未打开路线的核对；Folder 可感知停顿未关闭。
- **证据：** [10-19 完整记录](archive/DEVELOPMENT_HISTORY.md#2026-10-19)。

### 2026-10-18

- **修改：** Folder 来源键、单次组件解析、坐标复制及资源查询复用；对照原版 DT1902A 与原版代码，核对动画推进和 Surface 节拍。
- **结论：** 部分长帧属于缓冲等待，打开前 CPU 停顿仍有缺口；未以坐标自适应已完成为由宣称流畅。
- **证据：** [10-18 完整记录](archive/DEVELOPMENT_HISTORY.md#2026-10-18)。

### 2026-10-17

- **修改：** 复用同次来源、键、准备结果及合成输入；补齐图标预览队列淘汰、缓存载荷与镜像边界。
- **用户确认：** 清理后台后返回桌面恢复正常；A22 不再作为独立问题重复复测，没有新证据不重开。
- **边界：** GPU／持久化分段调查不是新的整体性能修复。
- **证据：** [10-17 完整记录](archive/DEVELOPMENT_HISTORY.md#2026-10-17)。

### 2026-10-16

- **修改：** 搜索常用图标淘汰后补载、缺图回退、被暂停补写恢复及 Dock 上滑起点；修复图标库页面后台取消后的旧结果绑定与重试显示，并减少元数据重复读取。
- **验证：** Android9 当天搜索、图标及设置有限回归通过；Android16 模拟器与 Android9 启动基线完成分段采集。
- **边界：** 三星 S25U／Share 现场、完整恢复与跨 ROM 未验收；当时启动样本不作为当前整机提速结论。
- **证据：** [10-16 完整记录](archive/DEVELOPMENT_HISTORY.md#2026-10-16)。

## 更早记录

2026-06 至 2026-10-15 的完整内容只保存在[历史归档](archive/DEVELOPMENT_HISTORY.md)，不继续占用当前日志正文：

| 时间范围 | 主要内容 | 历史入口 |
|---|---|---|
| 2026-10-01～15 | 主题／壁纸、光影、图标库、HOME 返回、全项目审计及备份 | [10月](archive/DEVELOPMENT_HISTORY.md#2026-10-15) |
| 2026-09 | 图标几何、动画、兼容与感应光影试验 | [9月](archive/DEVELOPMENT_HISTORY.md#2026-09-30) |
| 2026-08 | 搜索、来源／绘制合同、图标加载 | [8月](archive/DEVELOPMENT_HISTORY.md#2026-08-31) |
| 2026-07 | 启动、宫格、动态图标及兼容功能 | [7月](archive/DEVELOPMENT_HISTORY.md#2026-07-31) |
| 2026-06 | 初期设置、图标和主题修复 | [6月](archive/DEVELOPMENT_HISTORY.md#2026-06-30) |

`MEMORY.md` 未更新。本页记录结论，原始数据按证据目录查阅；历史候选、失败试验和未验证范围均保留在归档中。

## 2026-11-08 — IconHub 跨仓库生态方案 S0 检查点

- 已同步用户提供的全链路架构规范；本仓库规范路径为 `docs/architecture/SMARTISAN_ICON_ECOSYSTEM_MASTER_SPEC.md`，与 Smartisan-IconHub 版本 SHA-256 一致。
- 双仓库分支、构建版本、Launcher 图标源审计和正式 API 空目录现状记录于 `docs/phase-reports/S0-cross-repo-baseline-20261108.md`。
- S0 未修改 Launcher 运行时代码。后续 Launcher 改造前继续按本仓库要求对比当前实现、原版 APK、clean_launcher 和 maintained 参考。
