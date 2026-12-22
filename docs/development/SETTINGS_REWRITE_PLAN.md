# 桌面设置分阶段重写与功能保护方案

## 接手先读 · B7.1 与 B8

从[下一次从这里继续](#下一次从这里继续)开始。文件与职责见[冻结清单](SETTINGS_REWRITE_INVENTORY.md)末节。隔离包 --pages 未覆盖实际搜索和主题业务。

**按用户要求，当前工作树已启用 Pro 3 公共样式。首页与使用公共卡片的二级页一起切换。仅供验收，尚未发布。** 目标是把设置的显示代码逐页从大宿主分离，保留原版交互、数据和兼容处理。视觉以坚果 Pro 3 系统设置为准，过渡也以原机为准。首页有灰色图标，二级页不加图标列。素材和动作对照见[原机方案](PRO3_SETTINGS_PLAN.md)。

1. 先读仓库 AGENTS.md 和其中的必读文档。执行 `git status -sb`、`git log -3 --oneline`、`git diff --stat`、`git diff --cached --stat`。工作分支为 `codex/settings-rewrite`，保护基线为 `fc8103d0`，P0 提交为 `f4f422ce`。两者版本均为 1.6.41 / 54，核对包时要看哈希。
2. 本次交接包含本地未提交文件。仅检出 P0 提交不会得到 P1。至少核对 AboutPage.java、AboutReadOnlyCards.java、setting_tips_view.xml 的 about_sponsor_note、三张 zz_pro3_about_*.9.png、AboutCardProbe.java 和 run_about_probe.py。缺文件先找交接工作树，不要用历史 APK 覆盖源码。已有暂存的 APK、签名副产物和 pyc 不属于设置改动。
3. [冻结清单](SETTINGS_REWRITE_INVENTORY.md)查现有入口和 ABI，[P0 与 P1 验收记录](SETTINGS_P0.md)查复测命令、证据和缺口。本文是阶段进度的唯一入口。每批更新下面的状态表和首个待办，将新证据放验收记录，问题原因和修复只记入[开发日志](DEVELOPMENT_LOG.md)当天条目。

| 范围 | 已完成 | 还没完成 |
|---|---|---|
| P0 | 固定 Smali 调用、布局、入口条件，建立会话、资源和 ABI 检查；X200s 补齐隔离冷开、正式温开与安装首开对照；备份回滚异常以隔离数据验证 | 其他 ROM（小米/魅族/ColorOS/One UI/AOSP）、API 23/26/31/35/36、授权拒绝及真实低内存回收 |
| P1 | AboutPage 管页面创建，SettingsAppearance.PRO3_PREVIEW=true，X200s ABBAAB 三轮实测进入/返回绘帧与 DisplayPresentTime 均无回退 | X21A 60 Hz 复测与跨 ROM 实测；见 SETTINGS_P0.md |
| P2 | MainSettingsPage 统一组装首页和 14 个跳转入口；X200s 隔离三语言矩阵（A1）及正式宿主全入口回归（A2）通过 | 跨 ROM 实测与不可达条件入口（无 OneStep / 非 vivo）跨机补验 |
| P3/P4 | 已拆出常规二级页主体、B1 AppIconRowRenderer 与 B2 键表；X200s 完成正式宿主回归（A2）及 B3 五组高风险专项验收 | 小米/魅族分身系统确认框实测、10 分钟外部停留返回与真实低内存重建；复杂选择器与权限回调按边界保留 |
| P5/P6 | C1（P5）资源去耦结论为保留内嵌设置资源 APK；C2（P6）已清理零调用旧宿主与素材（-2.44 MiB），完成离线全检及 X200s 三步升级/回退/再升级演练（0 崩溃） | 其他 ROM/API 矩阵与发布前提交、改版本、推送（按用户另行指令执行） |
| B4 应用图标与下级页 | 已完成 B4.0 现场核对与 B4 展示层拆出（`SettingsSubpageBuilder`、`IconChoicePage`、`IconSettingsPage` 扩展，宿主净减 1,049 行），导入 10 张 DT1902A 原版选图框/蓝勾/确认按钮 PNG + 2 个 XML selector，X200s 真机完成全部二级/三级/更深页浅深色实测（0 崩溃） | 跨 ROM 矩阵留待后续补测 |
| B5 统一导航与剩余二三级页 | 已完成剩余 6 处普通选择/输入/城市搜索弹窗整页化（状态栏高度/Dock 高度、快捷桌面签名/音乐应用/快捷支付、动态天气手动选城独立页）、语言页与支持开发者页原版 Pro 3 蓝勾、12 份二级布局统一 Pro 3 行高/阴影/无裁切、`DefaultHomeSettingsPage` 恢复态卡片修复、深色模式 `zz_pro3_item_arrow` 提亮（`DARK_ARROW`）与 `HostProbe` 扩展；X200s 隔离三语言矩阵 + 20 张真机浅深色实测全通（0 崩溃） | 跨 ROM 与 60 Hz 复测并入 B7 核对 |
| B6 隐私、备份与更新流程 | 已完成 6.1 隐私密码页面/验证键盘/全屏解锁迁入 `PrivacySettingsPage`、6.2 备份预览/独立备份命名页（`BACKUP_NAME_EDIT`）/进度与失败框迁入 `BackupPreviewPage`、6.3 新增 `UpdateSettingsPage` 独立检查更新/更新日志/页内下载进度页（`UPDATE_CHECK`）及共享进度框、6.4 共用弹窗全量复核（宿主再减 875 行）；14 组离线/备份/网络/监听套件 + ABI 62/91 + X200s 隔离三语言矩阵 + 真机 9 张浅深色实测全通（0 崩溃） | 隔离测试以外的线上新版本真下真装与跨 ROM 待后续覆盖 |
| B7 全路径审计与签收 | 已完成全路径逐页对账与保留弹窗复核、清理 7 处零调用旧展示/弹窗辅助、修复单板块手机框与壁纸预览纹理重复上传导致的内存增长并补齐 Android 17 `framestats` 窗口解析；固定最终候选 `build/settings-b7/final2/launcher-signed.apk`（`6c5c6dc6`），完成 14 组离线套件 + ABI 62/91 + X200s 隔离三语言矩阵 + 全新均衡 `A-B-B-A-A-B` A3（冷/温开、进退 691/690 帧及稳态常驻 PSS `-1.8%` 全达标）+ B3 五组业务回归/光影后 12× 单页快翻/文件夹/三语言往返 + 三步覆盖回退演练（0 崩溃） | 36 宫格双指捏合多页快翻、X21A 60 Hz（锁屏）、小米/魅族/ColorOS/One UI/AOSP、API 23/26/31/35/36、10 分钟外部返回、真实低内存回收与线上新版本 OTA 真装（已单列待验） |
| B7.1 | 清后台重启待取证 | 先分清自退、系统回收、崩溃或同进程重建 |
| B8 | 设置视觉与逐页验收重新打开，尚未实施 | 按 B8.1–B8.6 执行 |
| C3 | 暂停 IconHub | Launcher 完整签收后再开始 |

### 下一次从这里继续

**首个待办 B7.1。暂停 C3。** B7 的 `build/settings-b7/final2/launcher-signed.apk`（SHA-256 `6c5c6dc641559ac9d54ce8bf41b635e5d85a30ca6e28e9825080fa5c2860401a`）仅代表当时覆盖的路径。后续还有单手操作、单选页、搜索和图标替换等改动。先核对[开发日志](DEVELOPMENT_LOG.md)、暂存与工作树及在机包，重新冻结本批基线。禁止用旧包或旧提交覆盖现状。

**交接顺序**　B7.1 先取证，B8.1 → B8.2 → B8.3 → B8.4 → B8.5 → B8.6。缺故障机时可继续独立的 B8 工作，B7.1 保持待验。进入 C3 前必须满足下文放行条件。下方 B4–B7 为历史批次记录。

#### B7.1　清理后台后桌面重启（待复现，优先）

1. **固定现场。** 记录报告机型、ROM/API、默认 HOME、导航方式、时间、主题、起始页、安装包哈希与构建来源。先保存已有退出记录。区分最近任务一键清理、单独划掉应用卡片、划掉设置任务（仅当可见）、正常 HOME 返回。清理其他任务须由用户操作或明确授权，不自动锁屏、清数据、强停或用 `CLEAR_TASK` 代替原操作。
2. **对照复现。** 从第三页打开同一应用后分别正常返回和清理返回，再对照进过/未进桌面设置、材质/透明主题。每条故障路径与正常对照各至少 3 次，记录每次操作、可见首帧、页码、图标/角标与光影。单独验证已停留桌面再按 HOME 回首页。X200s 可用于回归，不能代替用户故障机。
3. **拼接证据。** 用 `adb devices -l` 确认序列号，后续均加 `-s <serial>`。操作前后取 `pidof com.smartisanos.launcher`、`dumpsys activity activities`、`dumpsys window windows`，API 30+ 补 `dumpsys activity exit-info com.smartisanos.launcher`。同步读 `logcat -b main -b system -b events -b crash -v threadtime`，按时间、进程名和旧 PID 关联任务移除、onDestroy/onCreate/onResume、am_kill、am_proc_died、am_proc_start、AndroidRuntime、ANR、native crash、冷重载原因、smt_launcher 与首个可见帧。分清主进程和 `:reload`，证据脱敏。只见 SIGKILL 或 PID 改变不足以归因。
4. **按证据修。** 优先核对 `Launcher.smali:onDestroy → J.smali:c(Activity) → ua.1.smali:dc → killProcess(myPid())`，同时检查旧 Activity 重入、NEED_REBOOT、LauncherColdReloadCoordinator。对照原版 APK、clean_launcher、maintained。历史 CLEAR_TASK 曾走该链，用户这次尚未证实。若确认主动退出，先核对当前 Activity 身份、引擎/GL、监听和单例释放重建，再缩小退出条件，保留合法冷重载。若系统回收，查最近有效页和场景恢复，避免强行保活。若 PID 不变，分查 Activity 重建、HOME 重复投递、Surface/EGL 和资源重绑。崩溃按首个异常栈处理。证据不足时只补最小诊断，勿全局删 kill、吞异常或加延时。
5. **签收。** 同机同路径复测并附逐次前后表。普通返回无意外退出、回首页或闪空，真实系统回收单列，核对恢复状态、页码合法性与可交互首帧。验证主题/宫格合法重载、设置返回、文件夹、通知角标、光影及单多页快翻，无重复实例、崩溃、ANR 或泄漏趋势。未复现、缺日志、仅模拟器通过均保留待验。涉及生命周期的变更与视觉变更分开留可回退候选。

#### B8.1　原版取证与全量清点（待做）

- 唯一裁准为[坚果 Pro 3 原机与素材规范](PRO3_SETTINGS_PLAN.md)。核实 DT1902A 的设置 APK、框架和实际资源限定符，采集首页、分组、双行、开关、选择、输入、关于及页面进退。原机缺少的移植功能套用同类原机组件，标出对应样本。OneStep 仅可辅助理解实现，冲突以原机为准。不可将讨论中的 18/14/17sp 或旧 XML 数值当作定稿。
- 从[逐页清单](SETTINGS_REWRITE_INVENTORY.md#b7-全路径逐页对账表与保留弹窗清单)出发，反查当前首页、所有下级路由、条件入口、布局 include、Java 动态行、Adapter、自绘和运行时覆盖。按页面 × 状态登记入口、触发条件、展示文件、业务回调、原机参照、当前差异、目标、证据、结果。补最新单手操作等后续入口。隐藏项必须切到可见状态测，外部系统页面只验跳转与回传。
- **验收**　交付原机截图与参数表，记录密度覆盖、fontScale、语言、主题、分辨率、资源名、可见边界和基线。历史 400 dpi 样本中顶栏 48dp、左右 12dp、无标题组间约 14dp、单行最小 60dp 仅适用对应场景。取停稳无遮挡行，分开量有标题和无标题组。每个可达页面有负责人可查的实现位置和判定样本，缺样本写待取证。

#### B8.2　统一文字和分组间距（待做）

1. 对照原机整理顶栏、分组标签、主副标题、右值、链接、正文、提示与错误文字的字号单位、字重、颜色、基线、行距、字体留白、换行和缩放。检查 `values*/dimens.xml`、样式、选择器、Java setTextSize 和自绘 Paint。复用既有语义资源，XML 与动态行用同一来源，避免重复换算或全局替换 dp/sp。
2. 定义卡片到标签、标签到卡片、无标签组间、卡片到脚注、首尾留白和左右起点。按可见卡面量，分离九宫格透明边、阴影 padding、额外占位和 margin，每段距离只由一处负责。以首页“更多”“单板块视图”和关于页“关注我们”“Power by”作首批对照。
3. **验收**　同角色逐项对照原机，量上一卡片底到标签、标签到下一卡片顶及文字起点，保留原始 px 与按有效密度换算的 dp。事先按原机重复测量记录允许误差，超差附原因与复验。中英文比较基线和行框，避免用字形高度强行对齐。大字、长文本无截断、重叠或异常空白。

#### B8.3　统一公共组件（待做）

- 沿用 Title、SettingsAppearance、现有 SettingItem、SwitchEx 和原版素材。按顶栏、分组标题、单/双行、说明、右值/箭头、开关、单选、输入、搜索、只读内容逐类收口。统一 SINGLE/TOP/MIDDLE/BOTTOM、分隔线、阴影、防裁切、按压、禁用和深浅色。首末项隐藏或列表复用后重算位置并清除旧状态。
- 首页保留已校准的左图标，二三级普通行无图标列。使用原版选中素材。常规选择、输入走独立页，保留原有确认语义及清单中的破坏性确认、系统授权。保持导航栈、返回、滚动与读屏，避免双重过渡。
- **验收**　每类至少覆盖 XML 和实际存在的动态实现、单项与多项、正常与禁用、内容变长和缓存返回。验证整行点击仅触发一次，状态与持久化一致，按压不越界。禁止重写已正常业务或另建平行主题系统。

#### B8.4　按页面批量迁移（待做）

先统一组件，再按表完成整批迁移。保留设置键、默认值、原有数据、回调、ABI、资源回退和厂商兼容逻辑。每项核对首次进入、修改/取消、返回、重新进入及进程恢复。

| 顺序与入口 | 已知问题或实施边界 | 必验行为 |
| --- | --- | --- |
| 1 首页单板块与主题组 | `setting_main.xml` 仅 themes 行带上边距，`MainSettingsPage.bindMainThemeRows` 隐藏后壁纸仅换 TOP。把组间距放在组边界或首个可见行，初建、缓存返回和双向切换共用显示规则，别在刷新时重复写业务设置 | 材质显示主题和翻页，毛玻璃的壁纸在组内不多加间距，透明时壁纸为首行、隐藏主题和翻页。三种状态依次切换再反向切换，无粘连、双间距或错圆角。保留 launcher_grid_theme、launcher_theme 分工与透明默认动画限制 |
| 2 桌面壁纸 | `WallpaperSettingsPage` 仍经 SimpleTextAdapter 旧 86dp 浅色行与 replaceSimpleListWithScroll，宿主 addWallpaperBlurSwitch 另拼开关。选择图片/恢复默认合为双行首尾卡，模糊选项单卡，复用原路由、文案资源、选择器和回调，排查借用图标页滚动状态 | 透明与毛玻璃分别进入，仅透明显示模糊开关。验证选图成功/取消/无可用图库/失败、恢复默认、模糊切换、持久化和返回预览。复查旧证据 `build/settings-b7/final2/x200s-b3/{06_transparent_on,07_wallpaper_page}.png` 对应位置 |
| 3 关于我们、支持开发者、语言 | `setting_follow_view.xml` 与 `setting_tips_view.xml` 的标签共用尺寸，但 AboutReadOnlyCards 运行时调整边距与阴影。连同 setting_about_us、空占位、SponsorNoteTextView 的行数与留白一起量，保留原版标志与纸纹 | 两组标签间距匹配同类原机样本，赞助内容短、长、换行时无意外空行或裁切，作者整行、链接、支持和语言切换有效 |
| 4 主题详情、翻页、强迫症选项、单手操作、一步、快捷桌面、天气 | 检查条件入口、图解、滑块与单选、状态栏/Dock、签名、音乐、支付、选城及下级页 | 12/20 宫格、左右手、实时预览、原有立即生效/取消逻辑、权限拒绝、应用缺失和返回正常 |
| 5 应用图标、图标包、替换/改名/相册/图库、分身 | 复查搜索框阴影、原图标行、长标签、选择标记、列表复用与空/加载/失败态，沿用图标生态规范 | 搜索与清空、主身分身、切源、选择/取消、恢复默认、滚动位置和既有同步不退化 |
| 6 隐私密码、后台运行、刷新率、默认桌面、最近任务、备份与恢复、更新 | 核对输入键盘、错误提示、机型分支、外部跳转、预览和确认。沿用原授权及安装边界 | 正常/取消/拒绝/不可用路径均可返回。隔离数据验证失败恢复，不覆盖个人备份，不触发线上发布 |

**验收**　以上分组不替代 B8.1 逐页清单。对新增、隐藏、缓存及未命中探针的页面逐项补证。标明已统一、待迁移、待实测、外部系统所有和有依据的例外。禁止把未出现行计为通过。

#### B8.5　集中验证（待做）

1. **离线检查**　复用 HostProbe、AboutCardProbe 和现有资源/会话测试。补齐实际文字尺寸、标签与卡面边距、条件行可见性、圆角角色、深色与缓存复用断言。扫描硬编码与旧适配器残留，逐项解释。按[历史验收命令](SETTINGS_P0.md)核实当前脚本，运行原 B7 离线组及 ABI 对照。整批完成后用根目录 `build.bat` 构建，查签名、对齐、最终二进制 Manifest、版本与 SHA-256。下方旧命令中的包和哈希仅为历史样例。
2. **视觉对照**　同一候选在 X200s 正式宿主分组走完所有入口，原机作对照。逐页保存浅/深色停稳截图及差异表，覆盖简中、繁中、英文、默认与大字、1080/1260 宽度。优先隔离包模拟配置，不擅改用户系统设置。重点页和有差异页补全组合，记录实际覆盖格子。原机无对应模式时标注推导依据，单验可读性。切主题、返回、旋转或重建后复核。自动量边缘和文字，人工复查阴影、材质、选中与转场。探针不代替正式回调。
3. **功能与性能**　复用下文 B3、A3 和[既有验收标准](SETTINGS_P0.md)，以本批改前包为 A、同一最终候选为 B，等条件 A-B-B-A-A-B，比较冷温开、进退帧耗时、掉帧、PSS 和重复预览增长。补光影关后再开立即单页/36 宫格多页快翻、首次文件夹、外部停留 10 分钟返回及 B7.1。确认无闪烁、异常重启或新增崩溃。分别记录 X200s 120 Hz、60 Hz 及原 B7 未覆盖 ROM/API、真实回收与 OTA 的证据和缺口，禁止用模拟器替代指定真机。
4. **交付**　建议证据分目录 `build/settings-b8/<批次>/<设备>/<路由>/<状态>/`。每行记录候选哈希、设备/ROM、操作、原机图、候选图、实测与允许差、功能与日志结论、未验原因、复测结果。失败先归到公共组件或页面，批量修后复测受影响的全部入口。回退使用核验过的同签名基线，保留数据与用户现场。

#### B8.6　清理与 C3 放行（待做）

- 按 XML、反射、动态资源名、旧资源包回退、Smali/Java 调用和测试核实零引用，才移除废弃样式、旧行和宿主重复展示代码。保留 ABI 与必要兼容路径。若清理改变产物，重新构建并以最终哈希补跑离线、受影响页面及性能回归，不沿用旧包签收。
- **全部满足才进入 IconHub**　B7.1 有故障机结论与回归证据，B8.1–B8.6 逐项签收，Launcher 所有设置入口及下级页无待迁移、漏验或未解决的视觉/功能问题，性能与回退通过。不可执行的跨机或发布专项单列范围与风险，涉及上述必验项时继续阻塞。不得因历史 B7 通过自动放行。
- 每批更新本节状态、首个待办及逐页清单，证据索引写入 SETTINGS_P0，修复结论按开发日志规则记录。交班注明改动、未完成项、阻塞条件和下一条操作。通过后再读 Smartisan-IconHub 仓库规则，仅改“我的”及子页，独立安装和两端新旧组合分别验证。

#### B4　应用图标及下级选择页面（已完成 · X200s 通过）

- **候选包**：`build/settings-b4/run1/launcher-signed.apk`（`57,066,990 B`，SHA-256 `931B11E0AA4F66E5C6C984BD72B9F2EC5E9E87B2607C9BD38E3829C96BCEFD91`；根 `build/launcher-signed.apk` 保持 `FBC899FC...EFFDE` 逐字节未变）。
- **核心改动**：导入 10 张 DT1902A 原版 PNG（`zz_pro3_check_selected*`、`zz_pro3_common_icon_frame_*`、`zz_pro3_icon_frame_*.9`、`zz_pro3_title_btn_ok_*.9`）与 2 个 selector；新增 `SettingsSubpageBuilder.java`、`IconChoicePage.java` 并扩展 `IconSettingsPage.java`、`AppIconRowRenderer.java`、`IconChoiceCell.java`、`SettingsAppearance.java`、`Title.java` 与 `app_icon_settings_item_layout.xml`；`MaintainedLauncherSettingsHost.java` 净减 `1,049` 行（`20,534 → 19,485`），业务、缓存、会话失效与 IconHub 联动保留在现有业务层。
- **验收**：离线全检（签名 v1/v2/v3、16 KiB 对齐、ABI 62/91、`settings_session` 33、`app_icon_candidates` 216+19、`row_renderer` 31、`icon_preview` 167、`main-cache` 70、`theme-state` 29）与 X200s 真机改前后对照（`build/settings-b4/before/` 与 `build/settings-b4/run1/x200s/`，覆盖应用图标列表/筛选应用/图标样式/默认应用图标框/桌面图标调整/桌面文字调整/替换图标/修改应用名称/已安装图标包/相册取消/3×快滑/微信检索退返/深色态，0 崩溃）通过。详见证据记录 `SETTINGS_P0.md`。
- **随记**：深色模式下 `zz_pro3_item_arrow` 在 `#202024` 卡片上偏暗，纳入 B5 `SettingsAppearance` 统一提亮。

#### B5　统一导航、公共控件与剩余二三级菜单（历史功能回归，B8 复核展示）

- **候选包**：`build/settings-b5/run1/launcher-signed.apk`（`57,066,990 B`，SHA-256 `B90861BA4AC73836F0FC123999D1A90E27428E52FA40B8DC5D26CA1086019CA9`；根 `build/launcher-signed.apk` 保持 `FBC899FC...EFFDE` 逐字节未变）。
- **核心改动**：
  - 全量盘点所有 `Dialog`/`PopupWindow` 调用点，将全部 6 处普通设置选择/输入/城市搜索弹窗迁入 `SettingsSession` 独立 Pro 3 页面：`StatusBarSettingsHost`（状态栏高度调整、Dock 高度调整）、`QuickDesktopSettingsHost`（个性签名、选择音乐应用、选择快捷支付应用）、`WeatherSettingsPage`（合并城市搜索与地区选择为单一 `WEATHER_CITY_SEARCH` 独立页，零 Dialog 残留）；
  - `LanguageSettingsPage` 迁入 `SettingsSubpageBuilder`（原版 Pro 3 蓝勾 `zz_pro3_selector_check_icon` + 顶栏阴影 + 无裁切卡片投影），`setting_developer_support.xml` 勾选图标同步切至原版蓝勾；
  - 统一 12 份二级布局（`setting_background_runtime`、`setting_default_home`、`setting_developer_support`、`setting_dynamic_weather`、`setting_status_bar_compat`、`setting_quick_desktop*`、`setting_ocd_options`、`setting_search_vertical_gestures`、`setting_backup_restore*`、`theme_preview_gridview`、`setting_about_us`）补齐 `title_bar_shadow`、`clipChildren=false`/`clipToPadding=false`、`60dp` 最小行高与 `zz_pro3_item_arrow`；修复 `DefaultHomeSettingsPage` 返回刷新覆盖 `StockCard`；
  - `SettingsAppearance` 增加 `DARK_ARROW` 滤镜修复深色模式下 `zz_pro3_list_arrow`（原图纯黑 30% alpha）偏暗问题，浅色复位；`HostProbe` 新增 `LANGUAGE` 原版蓝勾与 `STATUS_BAR_EXTRA_CHOICE`/`DOCK_EXTRA_CHOICE`/`DEFAULT_HOME` 自动验收。
- **验收**：全离线套件 + ABI 62/91 + X200s 隔离三语言矩阵（`build/settings-b5/run1/x200s-matrix/test.about.pb90861ba4ac7/`）+ X200s 真机 20 张浅/深色截图（`build/settings-b5/run1/x200s-live/`，含天气搜索 `"Shanghai"` 实返「上海市 · 中国」、音乐应用与快捷支付独立选择页、深色箭头对比度，0 崩溃，`SmartisanBadgeListenerService` 在线）全部通过。详见 `SETTINGS_P0.md`。

#### B6　隐私、备份恢复与更新流程（已完成 · X200s 通过）

- **候选包**：`build/settings-b6/run2/launcher-signed.apk`（`57,071,086 B`，SHA-256 `1AB8FEE572FB2D14A083409DDAC630A9BC8BE3363CBA04441E17BC8DF952FF23`；根 `build/launcher-signed.apk` 保持 `FBC899FC...EFFDE` 逐字节未变）。
- **核心改动**：
  - **6.1 隐私**：`PrivacySettingsPage` 升级为 Pro 3 独立页并接管 `showSettingsPagePasswordEntry`/`Verify`/`Set`、`showSettingsPasswordPad`（补齐 `title_bar_shadow`）、`showLauncherPasswordActivity`、`showLauncherPasswordSetStep`、`showPasswordPageContent`、`interceptLauncherPasswordActivityFinish` 及数字键盘/圆点/抖动反馈展示；密码哈希、验证与目标应用启动安全逻辑保留在 `MaintainedLauncherSettingsHost` 及公开 ABI。
  - **6.2 备份**：`BackupPreviewPage` 接管 `showBackupPreviewPage`、`showProgress`/`updateProgressMessage`/`dismissProgress` 与 `showFailureDialog`，备份命名由 `showSingleInputDialog` 迁至 `SettingsSubpageBuilder.showTextInputPage`（`BACKUP_NAME_EDIT`），保留 `DesktopBackupController`、`DesktopRestoreController`、`BackupOperationJournal` 与 6 参 `BackupPreviewPage.bind` 反射签名；同步 `tools/tests/backup_export/run_tests.py` 提取位置并保留全部 8 项失败 UI 断言。
  - **6.3 更新**：新增 `UpdateSettingsPage.java`，提供独立 Pro 3「检查更新」页面（`UPDATE_CHECK`，含当前版本、实时状态、更新日志卡片、页内水平进度条、重新检查/下载/后台下载/安装操作及防重/离页保护），分离 `showApkDownloadProgress` 与进度刷新逻辑；后台红点轮询 `checkForUpdates(app, null)` 与 SHA-256 校验逻辑保持不变。
  - **6.4 共用路径**：`showSmartisanSingleChoiceDialog`、`showSmartisanConfirmedSingleChoiceDialog`、`showSingleInputDialog` 在常规设置中已归零；其余 `showConfirmDialog`/`showInfoDialog` 仅保留危险操作二次确认、权限说明与异常短提示；宿主净减 `875` 行（`19,485 → 18,610`）。
- **验收**：全部 14 组离线测试（含 `backup_export` 637+8、`backup_preferences` 33、`backup_images` 184、`restore_pages` 52、`developer_support` 15、`network_policy`、`settings_read_and_restore_listener` 13,131）+ ABI 62/91 + X200s 隔离三语言矩阵（含 `UPDATE_CHECK`）+ X200s 真机 9 张浅/深色实测（隐私键盘、检查更新与重新检查、桌面备份与预览及独立备份名称编辑页，0 崩溃，未修改用户密码与桌面数据）全通。详见 `SETTINGS_P0.md`。

#### B7　全路径审计（历史 X200s 批次，视觉与生命周期待补）

- **最终签收候选**：`build/settings-b7/final2/launcher-signed.apk`（`57,066,990 B`，SHA-256 `6C5C6DC641559AC9D54CE8BF41B635E5D85A30CA6E28E9825080FA5C2860401A`；根 `build/launcher-signed.apk` 保持 `FBC899FC...EFFDE` 逐字节未变）。
- **核心改动**：
  1. 完成全路径逐页对账与保留弹窗复核（见[冻结清单](SETTINGS_REWRITE_INVENTORY.md#b7-全路径逐页对账表与保留弹窗清单)），确认 35+ 独立页面标签均归属独立展示类，保留弹窗均限确认/权限/异常/进度；
  2. 清理 `MaintainedLauncherSettingsHost.java` 内 7 处经全量检索确认零调用的旧展示与弹窗辅助（`-344` 行）并精简 `UpdateSettingsPage` 最新态提示；
  3. 定位并修复首轮 B7 A3 暴露的单板块预览内存增长：移除 `launcher_single_block_options.xml` 中会导致 525 dpi 系统放大的 `android:src="@drawable/zz_pro3_preview_phone"`，改为按控件显示尺寸降采样 `zz_pro3_preview_phone`（`357×802`）与 `delta_L.jpg`（`313×678`）并由独立 `sSingleBlockPreviewCache` 跨热启复用纹理句柄（仅低内存/非夜间配置变更释放），同时为 `AboutReadOnlyCards` 补弱引用复用；修复 A3 脚本对 Android 17 `dumpsys gfxinfo framestats` `ThemeChooserActivity` 窗口段的解析。
- **验收**：同一 `6c5c6dc6` 哈希通过 v1/v2/v3 签名、16 KiB 对齐、ABI 62/91、全部 14 组离线套件、X200s 隔离三语言矩阵（`build/settings-b7/final2/x200s-matrix/`）、全新均衡 `A-B-B-A-A-B` A3 基准（`build/settings-b7/final2/x200s-a3/a3_summary.json`：冷开 P50 `-0.8%`/P95 `+2.6%`、温开 P50 `-4.7%`/P95 `-6.8%`、关于进退 691/690 帧 P95 `-1.0%`/`+3.0%`、设置内 `GL mtrack` `-23.6 MiB`、`Bitmap` `-29.7 MiB`、稳态常驻 `pss_paged` `-11.8 MiB / -1.8%`）、X200s 实机 B3 五组业务回归 + 感知光影关→重载→开后单页 12× 快翻 + 文件夹开合 + 语言往返 + 三步覆盖回退演练（`build/settings-b7/final2/x200s-b3/`，0 崩溃，角标监听在线）。未验项（36 宫格双指捏合、X21A 60 Hz 锁屏、跨 ROM/API、10 分钟返回、真实低内存与线上新版本 OTA）已明文登记于 `SETTINGS_P0.md`。已放行至 C3。

#### 既有批次记录和后续依赖

本表保留旧批次记录。当前顺序以 B4–B7 为准，P0 至 P6 仍按第 4 节划分功能范围。每行结束记为通过、失败或待验，有失败先定位第一处差异，只复测相关路径。跨页面公共逻辑变动再扩大回归。

| 顺序及现状 | 具体工作 | 进入下一步的条件 |
|---|---|---|
| A0 现场核对，已完成 | 2026-12-21 已核对 `codex/settings-rewrite` HEAD `0786783f`、139 项暂存变更与本地新增源码/资源/测试，确认无并发构建，登记了根 `build/`、`settings-p0-base`、`home-vectors/run2`、`settings-b1/run1` 与最终 `settings-c2/run1` 的哈希和同源证书，确认参考目录齐全（缺 `original_apks/com.smartisanos.launcher-3.apk`）且 ABI 62/91 通过。证据见 `SETTINGS_P0.md` | 已满足 |
| A1 首页与二级页，X200s 通过 | 2026-12-21 在 X200s 执行 `run_about_matrix.py --pages`（候选 `bf1bbc61`）：12 组关于布局 0 溢出、简繁英三语言、1.5x 字号重建、浅深浅 `255/32/255`、首页矢量图标与 72 dp 文字起点、离屏备份准备态、状态栏/手势/后台/备份/翻页/强迫症二级页与单次开关写入全部通过，临时包已自动卸载。证据见 `build/settings-b1/run1/x200s-a1/` | 已满足（跨 ROM 待补） |
| A2 正式宿主，X200s 通过 | 2026-12-21 在 X200s 安装正式候选 `bf1bbc61` 逐项回归：桌面首页、设置首页（含主题详情返回后矢量图未覆写）、关于与支持开发者、语言、默认桌面、后台运行、备份、状态栏、强迫症、动态天气与选城弹窗、手势反转实写与复原、翻页、主题列表与毛玻璃详情、应用分身、B1 应用图标（3 轮快滑复用/筛选弹窗/搜索/微信选图/加载中退返）、正式搜索（双微信分身与清空恢复）全部通过，0 崩溃。证据见 `build/settings-b1/run1/x200s-a2/` | 已满足（不可触发厂商入口待跨机） |
| A3 性能与 P0/P1 缺口，X200s 通过 | 2026-12-21 在 X200s（120 Hz，16.7–18.4 ℃）执行三轮均衡 `A-B-B-A-A-B` 对照（A=`fbc899fc`，B=`bf1bbc61`）：隔离冷开 P50/P95 `386.5/420.1 → 347.0/390.65 ms`（-10.2%/-7.0%）；正式温开 P50/P95 `60.0/82.15 → 58.0/69.05 ms`（-15.9% P95）；关于进退 `DisplayPresentTime` P95 `46.02→46.20 / 37.22→37.18 ms` 持平且 >8.33 ms 慢帧分别减少 12.3%/13.2%；进设置 PSS `758.7 → 738.4 MiB`（-20.3 MiB），退出后 `638.8 → 628.7 MiB`（-10.1 MiB）；安装首开 `131 → 147 ms` 仅一次性解包差异。注：API 37 `SurfaceFlinger --latency` 对 BLAST 层名无行输出，未替代 GL 逐帧计量。证据见 `build/settings-b1/run1/x200s-a3/` | 已满足（未触发 >5% 退化门槛；X21A 60 Hz 与 GL 逐帧留档待补） |
| B1 列表行展示层拆分，X200s 通过 | 已先修复 `app_icon_candidates` 夹具取得 216+18 / `icon_preview` 167 改前基线，拆出 `AppIconRowRenderer.java` 并新增 `run_row_renderer_tests.py`（31 项）；已在 X200s A2 与 C2 冒烟中完成初始列表、3 轮快滑复用（0 错图）、筛选切换、搜索、微信 6 张 IconHub 原图 + 2 套图标包选图与退返复验 | 已满足 |
| B2 常规设置收口，X200s 通过 | 已将天气状态/选城弹窗、手势反转提示、后台状态刷新迁入独立页并登记全量 B2 键表，`oem_compat --suite status`（10 项）通过；已在 X200s A1/A2/C2 复验初值、写入、取消、重进、深浅色与回退读回 | 已满足（读屏/窄屏跨 ROM 留档待补） |
| B3 高风险收口，X200s 通过 | 2026-12-21 在 X200s 依次通过五组专项：① 主题/光影/文件夹（4 图标文件夹开合、透明主题隐藏主题与翻页并显示壁纸、壁纸页打开、恢复灰岩、光影关→冷重载→恢复开）；② 图标/分身/图标包（IconHub 389/389 原图、微信分身、`IconLibrarySearchPage` 2,276 图标）；③ 角标/搜索（监听在线、企微 3 与微信 2→3 实时递增、T9/历史/双微信）；④ 隐私/备份（隐私密码数字门控退返 + 备份导出 637+8 / 偏好 33 / 图像 184 隔离全通）；⑤ 更新（`1.6.41 (54)` 无重复回调）。证据见 `build/settings-b1/run1/x200s-b3/` | 已满足（小米/魅族确认框、10 分钟返回与真实低内存待补） |
| C1 资源评估，已完成（保留内嵌包） | 2026-12-21 已离线核查主包与 `maintained-settings-res.apk` 资源表、132 个 Smali 文件（14,347 处 `0x7f` 引用）、二进制 Manifest（6 处 `@0x7f`）、103 处 `getIdentifier`、43 处自定义 XMLNS、55 个配置目录、非设置热路径及包体/内存成本。两表存在 2,010 个数字 ID 重叠与 1,577 个同名同类型冲突，且主包直接复用原版 `resources.arsc`（不压缩）；并入会迫使重排 ID 并放大主包体积与 HOME 冷启 `mmap` 占用，且桌面图标/天气城市/加载窗/恢复提示/T9 键底图均依赖该包。详见 `SETTINGS_P0.md` | 已满足：明确保留内嵌资源包，不合并主包 `resources.arsc`，不改构建链 |
| C2 发布前收尾，X200s 通过 | 2026-12-21 在 A1–B3 无回归后，删除确认零调用的 `NativeLauncherSettingsHost.java`、`SmartisanNativeSettingsHost.java`、`launcher/assets/settings_native/`（15 张 PNG，2.40 MiB）及宿主 10 个零调用私有方法（宿主 `20,696 → 20,425` 行）；集中构建 `build/settings-c2/run1/launcher-signed.apk`（`55,764,462 B`，净减 `2.44 MiB`，SHA-256 `251D9DEA…B408`），v1/v2/v3 签名、16 KiB 对齐、ABI 62/91 与全部 7 套离线测试通过；X200s 完成「C2 写入手势反转 → 回退旧包 `FBC899FC` 读回并复原 → 重升 C2 读回与冒烟」三步演练（0 崩溃、角标实时响应）。证据见 `build/settings-c2/run1/x200s-c2/` | X200s 放行条件已满足；跨 ROM 矩阵按需补测，提交/推送/改版本/发布待用户另行指令 |
| C3 关联项目，暂停 | B7.1 和 B8 全部通过后进入 `Smartisan-IconHub` 仓库先读该项目规则，仅统一“我的”页面及其子页，对齐 Pro 3 卡片、开关和 OneStep 过渡。桌面核心按第 8 节分项评估 | IconHub 单独安装与两端新旧交叉组合分别验收。桌面性能、设置 UI、图标协议各自留可独立回退的版本 |

#### B1 的代码边界

1. 打开 `launcher/tools/java/com/smartisanos/launcher/theme/MaintainedLauncherSettingsHost.java`，检索 `class AppIconAdapter`、`new AppIconAdapter` 和 `AppIconAdapter.`。记录各构造入口、调用线程、行类型、占位图、异步回写条件和释放时机。参考同包 SearchAdapter、ThemePreviewAdapter 的组织方式。
2. 先在未改动版本执行 `tools/tests/app_icon_candidates/run_tests.py` 与 `tools/tests/icon_preview/run_tests.py`。两者都从宿主提取源码。2026-12-21 交接实跑，icon_preview 167 项通过，app_icon_candidates 在第 40 行提取源码时报 ValueError，尚未执行行为断言。首处不匹配是夹具查找 `private static final class ManagedIconSource`，宿主实际为 `static final class ManagedIconSource`。先仅修夹具，核对两个 resolveManagedIconSource 重载及其依赖，保留生产可见性和测试断言。取得改前可复跑基线后再拆展示层。若测试依赖的方法迁出，同步指向实际源文件，保留断言和失败路径，不复制生产算法进测试。
3. 第一批仅移动创建、绑定、回收行所需的代码。保留原宿主调用入口，能保留内部适配器委托就不扩大可见性。先不迁 loadEntries、rowIdentity、seedKnownRows、rebuildRows、筛选状态、版本校验、权限与线程调度。禁止新建图片缓存、第二个图标来源或绕过旧会话失效判断。
4. 验空列表、快速滚动、切筛选、同包主身与分身、选图后返回、加载中退出重进、旧请求晚到和离线。比较改前后条目数、顺序、标题、角标、点击目标、原图及占位图。错图、串用户、重复请求或退出后更新旧页面时只撤回本批展示委托。

#### B3 独立验收组

- 主题和光影先测普通、毛玻璃、透明、补位关闭、动态天气和翻页限制。详情保留真实预览。随后执行第 6 节快速翻页与长时间返回测试。
- 图标和分身先读[生态总规范](../architecture/SMARTISAN_ICON_ECOSYSTEM_MASTER_SPEC.md)。对已识别的本机应用核对所有已发布候选原图及校验、离线重试、桌面和 Smartisan Icon 双向默认选择、第三方图标包仅本地生效。小米与魅族区分系统确认框和目标用户错误。
- 角标和搜索分别验微信、QQ 多条未读增长及清除，语言切换、T9、历史、联系人权限拒绝、日历对齐。仅记录计数和时序，不收集消息正文。
- 隐私和备份先验密码门控、取消和返回。使用隔离样本验证空数据、有数据预览、权限拒绝、失败回滚和恢复后布局。禁止用用户真实桌面做破坏性恢复。
- 更新与授权核对检查更新、取消、安装器返回、配置重建和重复回调。只用授权测试包，不触发线上发布。不可重复执行安装、恢复或删除。

#### 最短复测路径

从仓库根目录用 PowerShell 执行。先核对本机 JDK、SDK 和设备型号。示例只安装临时隔离包，测试脚本结束后卸载临时包。X200s 无法确认或正在使用时先不执行设备部分。

```powershell
$sdk = 'D:/sdk'
$jdk = 'E:/Tools/rea-deps/jdk-21.0.12.1+1'
$apk = 'build/settings-pro3-polish/run2/launcher-signed.apk'
$out = 'build/settings-handoff/' + (Get-Date -Format 'yyyyMMdd-HHmmss')
$expected = 'CE8E52BB7D61600BEB759DB72BCECABCD1602C1DF3E10A52EDFBA0DD85BBD863'
if ((Get-FileHash $apk -Algorithm SHA256 -ErrorAction Stop).Hash -ne $expected) { throw 'Wrong candidate APK' }
& "$sdk/platform-tools/adb.exe" devices -l
python -B tools/tests/settings_session/run_tests.py --jdk $jdk
python -B tools/tests/app_icon_candidates/run_tests.py --jdk $jdk
python -B tools/tests/app_icon_candidates/run_row_renderer_tests.py --jdk $jdk
python -B tools/tests/icon_preview/run_tests.py --jdk $jdk
python -B tools/tests/oem_compat/run_tests.py --jdk $jdk --suite status
```

确认序列号属于当前已解锁的 X200s 后，再在同一终端执行。按候选同时更换 `$apk` 和 `$expected`，输出目录不得复用。

```powershell
$serial = Read-Host '已核对的 X200s 序列号'
python -B tools/tests/settings_resources/run_about_matrix.py --jdk $jdk --sdk $sdk --apk $apk --serial $serial --pages --output $out
```

只改测试工具可加 `--host-only` 跳过布局采集。生产代码整组完成后先保护 build 下原有产物，再运行根目录 `build.bat`，把新签名包另存到本批证据目录，执行第 6 节检查。详细命令和历史记录见[基线验收](SETTINGS_P0.md)。不自动锁屏，不以延时、强制刷新率或清缓存掩盖失败。

每批交接填写一行，原始截图、日志和跟踪保存在本批证据目录。更新本文顶部首个待办，避免出现两份进度表。

| 批次与候选哈希 | 基线与环境 | 实测结果和证据路径 | 未验、回退边界与下一步 |
|---|---|---|---|
| 首页图标 run2，d0ae54f0a226 | 本地构建，X200s 未测 | build/home-vectors/run2，静态与本地检查见上 | 已由下批 B1+B2 候选替代 |
| B1+B2 展示层拆分 run1，bf1bbc61979f | X200s（V2458A，API 37，120 Hz）对照旧基线 `fbc899fc` | `build/settings-b1/run1/{x200s-a1,x200s-a2,x200s-a3,x200s-b3}`；A1 隔离矩阵、A2 正式回归、A3 均衡 ABBAAB（冷开 P95 -7.0%、温开 P95 -15.9%、进设置 PSS -20.3 MiB、进退 DisplayPresentTime 持平）、B3 五组专项全通，0 崩溃 | 已进入 C2 清理并由下批 `251d9dea` 接替 |
| C2 清理与收尾 run1，251d9dea2127 | X200s（V2458A，API 37，120 Hz）三步升级/回退/再升级演练 | `build/settings-c2/run1/x200s-c2`；删零调用旧宿主与 15 张 PNG（`55,764,462 B`，净减 `2.44 MiB`，宿主 `20,425` 行）；离线 7 套件 + ABI 62/91 + v1/v2/v3 + 16 KiB 全通；X200s 三步升级/回退读回/再升级与冒烟通过，0 崩溃，角标监听在线 | 已由下批 Pro 3 1:1 视觉收口 `ce8e52bb` 接替 |
| Pro 3 1:1 视觉与原版素材收口 run2，ce8e52bb7d61 | X200s（V2458A，API 37，120 Hz）对照 DT1902A 解包规格 | `build/settings-pro3-polish/run2/{x200s-live,x200s-matrix}`；`57,030,126 B`；顶栏/行高/阴影/原版单板块视图/六国旗/一步与搜索图标通过 | 已由下批 B4 候选 `931b11e0` 接替 |
| B4 应用图标与下级页重构 run1，931b11e0aa4f | X200s（V2458A，API 37，120 Hz）改前后对照 DT1902A 原版选图/勾选素材 | `build/settings-b4/{before,run1/x200s}`；`57,066,990 B`；导入 10 张 Pro 3 原版选图框/蓝勾/确认按钮 PNG + 2 selector；新建 `SettingsSubpageBuilder`/`IconChoicePage` 并扩展 `IconSettingsPage`（宿主 -1,049 行）；全离线套件 + ABI 62/91 + X200s 实测 0 崩溃通过 | 已由下批 B5 候选 `b90861ba` 接替 |
| B5 统一导航与剩余二三级页 run1，b90861ba4ac7 | X200s（V2458A，API 37，120 Hz）隔离三语言矩阵 + 真机实测 | `build/settings-b5/run1/{x200s-matrix,x200s-live}`；`57,066,990 B`；6 处常规弹窗整页化、语言与支持开发者原版蓝勾、12 份二级布局 Pro 3 统一、深色箭头提亮全通 | 已由下批 B6 候选 `1ab8fee5` 接替 |
| B6 隐私、备份与更新流程 run2，1ab8fee572fb | X200s（V2458A，API 37，120 Hz）14 组离线套件 + 隔离三语言矩阵 + 真机实测 | `build/settings-b6/run2/{x200s-matrix,x200s-live}`；`57,071,086 B`；6.1 隐私键盘与全屏锁迁入 `PrivacySettingsPage`、6.2 备份预览/独立命名页/进度失败迁入 `BackupPreviewPage`、6.3 新增 `UpdateSettingsPage` 独立检查更新页（宿主 -875 行）；14 组离线套件 + ABI 62/91 + 隔离三语言矩阵 + 9 张真机浅深色实测 0 崩溃通过 | 已由下批 B7 最终签收候选 `6c5c6dc6` 接替 |
| B7 全路径审计与最终签收 final2，6c5c6dc64155 | X200s（V2458A，API 37，120 Hz）对照基线 `fbc899fc` 均衡 ABBAAB + B3 + 三步回退 | `build/settings-b7/final2/{x200s-matrix,x200s-a3,x200s-b3}`；`57,066,990 B`；零调用旧弹窗/辅助清理、单板块手机框/壁纸降采样与独立缓存复用、14 组离线套件 + ABI 62/91 + 隔离三语言矩阵 + A3（冷 P95 +2.6%、温 P95 -6.8%、进退 691/690 帧通过、GL -23.6 MiB、稳态 PSS -1.8%）+ B3 五组业务/光影后单页 12× 快翻/文件夹/三语言往返 + 三步覆盖回退演练全通（0 崩溃） | 36 宫格捏合、X21A 60 Hz 锁屏、跨 ROM/API、10 分钟返回、低内存与线上新版本 OTA 已登记待验；历史批次通过，当前按 B7.1 与 B8 重新验收 |

配套资料包括[冻结清单](SETTINGS_REWRITE_INVENTORY.md)、[原机尺寸、素材来源及两端视觉规范](PRO3_SETTINGS_PLAN.md)、[图标生态总规范](../architecture/SMARTISAN_ICON_ECOSYSTEM_MASTER_SPEC.md)和[构建说明](../build/BUILD_GUIDE.md)。本方案管理工程顺序。先在只读区域验证组件，再按视觉规范验首页、推广至二级页面。

## 1　天气项目可以借鉴到哪一步

依照 [SmartisanWeather-Revived 固定版本](https://github.com/Mangi-11/SmartisanWeather-Revived/tree/860b46d065e8d2b643a93c9aef23c8b11396b548) 审查。该项目可以重新定义数据来源，也明确舍弃旧设置迁移。已装桌面有布局数据库、默认 HOME 身份、通知权限、备份和其他应用调用，不能沿用这个前提。

| 天气实现 | 本项目取舍 |
|---|---|
| [WeatherDrawable](https://github.com/Mangi-11/SmartisanWeather-Revived/blob/860b46d065e8d2b643a93c9aef23c8b11396b548/app/src/main/kotlin/com/smartisan/weather/ui/components/WeatherDrawable.kt) 在 Compose 中使用原版 Drawable | 借鉴按配置加载、复用状态素材。桌面 View 直接使用坚果 Pro 3 对应 selector 和 NinePatch。IconHub 用已有 Compose 容器承载。禁止共享可变 Drawable 实例导致串色或多行一起按下 |
| [ClassicWeatherTheme](https://github.com/Mangi-11/SmartisanWeather-Revived/blob/860b46d065e8d2b643a93c9aef23c8b11396b548/app/src/main/kotlin/com/smartisan/weather/ui/main/ClassicWeatherTheme.kt) 集中管理夜间色板和尺寸 | 复用 SettingsAppearance、SwitchEx 现有主题入口。取 Pro 3 几何与质感，夜间保留当前语义色和可读性。缺失实机状态单列，不照搬天气的专用绘制 |
| [WeatherViewModel](https://github.com/Mangi-11/SmartisanWeather-Revived/blob/860b46d065e8d2b643a93c9aef23c8b11396b548/app/src/main/kotlin/com/smartisan/weather/ui/main/WeatherViewModel.kt) 分离页面状态与动作 | 先通过现有方法读状态、处理动作，局部刷新变更的行。新页面只保存滚动、展开、临时输入等界面状态。保留已有后台任务及权限结果接收者 |
| [构建配置](https://github.com/Mangi-11/SmartisanWeather-Revived/blob/860b46d065e8d2b643a93c9aef23c8b11396b548/app/build.gradle.kts) 使用 Compose、minSdk 27、targetSdk 37 | 当前文本 Manifest 为 23 / 28。整套搬入将丢掉最低版本覆盖并改变平台行为。保持原包名、签名、SDK、进程、任务栈、原始二进制 Manifest。SDK 升级另做兼容专项 |

当前设置宿主约 2.39 万行。build.bat 将设置资源编译后放入 assets/settings_maintained/maintained-settings-res.apk，Java 宿主进入 classes2.dex。样包资源归档 8,209,891 字节，包含在主包内。copySettingsResources 在缓存失效时复制，settingsResources 复用进程内资源，loadExternalResources 反射调用 addAssetPath。不能把这个体积当作可直接节省的空间，也没有证据将每次快翻卡顿归因于设置加载。

## 2　冻结范围和迁移边界

1. 保留 ThemeChooserActivity 的 show、外部结果、新 Intent、配置切换和销毁路径，以及 LauncherSettingsOverlayHost.openFromDesktop。两种入口都要测。先处理更新安装、launcher_show_search、快捷桌面专用 Intent，进入普通设置分支后才选择页面版本。不要把搜索或安装请求重定向到首页。
2. 保留 MaintainedLauncherSettingsHost 对外类名、内部类及[61 个方法和 1 个字段](SETTINGS_REWRITE_INVENTORY.md)。现有 show…Page 逐步委托到同包的展示代码。调用方、权限判定和实际写入方法保持不变。对照 clean_launcher、原版 APK 和 maintained，不能把 maintained 当作正在执行的源码。
3. 继续由 SettingsSession、LauncherSettingsOverlayHost 和 setSettingsContentView 管理页面、返回、缓存和转场。沿用 registerSettingsBackActionPublic、restoreScroll 和既有点击保护。复用缓存须匹配 Activity、配置、密度和页面版本，返回首页重读真实状态。夜间模式沿用原有重新着色规则。宿主销毁解除视图和订阅，不跨 Activity 保留 View。
4. 主页仅在现有 bindPage 对应位置组装行。每行按稳定 ID 读取当前值、可见条件、禁用原因、标题和摘要。初次绑定和回显期间禁止触发写入。点击行或拖动开关只提交一次，先走现有校验，成功后从原来源刷新，拒绝或取消后恢复旧值。异步结果按原请求和所属会话消费，页面离开后不更新旧 View。跨进程恢复不能重放支付、安装、恢复、删除或授权动作。
5. 设置页不接管 HOME 的冷启和恢复任务。保留 syncIconHub、applyBadgeIfDirty、更新检查、壁纸同步、GL、Ha、文件夹和感知光影原路径。无设置页时禁止预建新页面、初始化整套新 UI 运行时或注册额外常驻监听。
6. 所有持久化保持唯一来源。现阶段不换 Room、DataStore，不迁移 SharedPreferences、数据库、Settings 键、用户序号或备份格式。保持默认值、反向布尔值、单位、加载顺序和缺省行为。不要仅因读不到值就写默认。用户凭据和通知内容禁止写入测试报告。

## 3　功能对照与必测场景

实施者以冻结清单为起点，扫描 bindPage、动态插入行、ViewStub、长按、弹窗、隐藏入口、外部 Intent、反射和 Java 调用。每个入口填写一行，包含入口 ID、宿主、可见条件、读写位置与类型、默认值、动作和副作用、失败与返回、旧包证据、新包证据、回退结果。未覆盖的入口保留旧实现。以下分组不改变原菜单顺序。

| 范围 | 必须保留的行为与验收 |
|---|---|
| 桌面首页与模式 | 默认桌面选择、宫格、单页和多页、单板选项、标签、Dock、快捷桌面和媒体、最近任务、OneStep 安装与缺失。切换后桌面即时变化，重启和恢复后不丢布局 |
| 强迫症、手势和系统栏 | 状态栏和 Dock 高度分别调节、隐藏 Dock 文字、主题自动补位、高刷、导航栏、三键和手势、解锁动画、底边返回和滑动冲突。按实际像素和按压边界对照，保留原默认值 |
| 主题、壁纸及翻页 | 普通、透明、毛玻璃分别测。透明只写 launcher_grid_theme 并保留默认翻页限制，普通主题继续走 launcher_theme。覆盖壁纸选取取消、主题预览返回、光影开关、动态天气、日历和时钟 |
| 图标、文件夹和分身 | 内置、原图、自定义、第三方图标包、改进版图标、包名和组件映射、分身和工作资料隔离。保留文件夹预览、拖放、排序及打开关闭。联动开启后已安装应用全部匹配款式拉取发布原图并逐张 SHA-256 校验，当前优先、候选随后。两端改选互相刷新，第三方包仅本地，离线及 IconHub 缺失正常降级 |
| 角标 | 保留通知授权、撤权、拒绝、已授权未连接、清扫、重连、应用启动清除、同一通知更新和 UID 隔离。核对 launcher_hide_badge 反向语义。分别验证微信和 QQ 1→多条→减少→清零，重复回调不能累加。未进入设置也要更新 |
| 搜索及语言 | 双向手势、联系人授权、搜索历史、简繁英即时切换、数字键搜索、日历对齐、分身入口。专用 Intent 直接进搜索，返回原页面和位置 |
| 隐私及系统授权 | 密码建立、修改、验证、页面锁、资料应用、后台运行、电池优化、自启动、默认 HOME 选择。拒绝、返回、进程回收后不能绕过验证或误开启开关 |
| 备份及更新 | 旧备份导入、导出、文件选择取消、恢复中断续作、操作锁、下载进度、更新通知直达、校验和安装返回。使用隔离测试数据，禁止在用户主设备试验破坏性恢复 |
| 其他入口 | 关于、版本、反馈、分享、帮助、提示、使用体验和按条件显示的入口。核对跳转、浏览器缺失、返回和滚动位置。保留已有不可见条件 |
| IconHub「我的」 | 独立发版。未登录、未激活、会员、普通用户、审核、管理员按真实权限检查菜单及返回。无桌面时图库按需预览，不改变授权、投稿、审核、更新、清缓存及图标包流程 |

## 4　实施批次与停工条件

| 批次 | 可修改内容 | 放行证据 |
|---|---|---|
| P0 基线 | 仅文档、测试和证据目录。保存实际在机包及候选包的哈希、证书、版本、Manifest、布局、关键截图、行为和耗时。标记原有缺陷，禁止顺手修复 | 清单每项都有现有负责人方法及测试路径。旧包基线能复跑，旧包与工作树不同时分别记录 |
| P1 只读试点 | 先在 showAboutPage 内替换标题、背景和只读信息组。其余点击、隐藏入口和返回保持原路径。核对当前样式常量，完整回退按冻结清单恢复控件和资源。复用现有资源和控件 | 独立 Activity 和桌面浮层都能进出，重复开关、快速返回、语言和夜间切换，旧版与新版无设置写入差异，未打开设置时启动无新增工作 |
| P2 首页 | 按 setting_main.xml 的顺序与 bindPage 条件逐组迁移。首页带灰色图标，二级页去掉图标列。先迁入口行，再迁开关。只在原绑定点委托，禁止新旧同时绑定 | 入口覆盖表、真实开关写入次数、滚动复用、外部返回、无障碍和深浅色截图对照通过。若新控件与原类型强转不兼容，继续使用旧控件 |
| P3 一般二级页 | 每批一个功能组。先帮助和说明，再语言、状态栏、强迫症、手势、快捷桌面、后台运行。继续调用原业务代码 | 每个设置验证初始值、改动、取消、切后台、杀进程后恢复、改回、回旧界面。重启场景只用测试机 |
| P4 高风险页 | 依次隔离主题和光影、图标与分身、角标、搜索、隐私、备份恢复、OTA。只替换外观和行绑定。复杂选择器可继续使用旧页 | 各组单独提交和验收。出现选错资料、数据丢失、授权异常或渲染回退，立即停在上一批。既有页面可长期保留 |
| P5 资源去耦评估 | 列出动态 getIdentifier、布局变体、资源上下文、反射、自定义属性、语言、夜间及非设置调用。用离线样包证明资源可合入，比较原 resources.arsc 的既有 ID 和最终二进制 Manifest | 原 ID、Smali 常量、XML 引用、图标解码及无设置启动全部等价才能迁移。若需整体重排 ID，保留内嵌包。旧路径仍依赖它时不得删除 |
| P6 收尾 | 稳定后只删除证明确无调用者的旧页面及重复素材。保留必要的兼容入口。按[视觉方案](PRO3_SETTINGS_PLAN.md)另开 IconHub 批次 | 两端分别验证旧新版交叉组合、独立安装和升级。将回退版本及签名产物归档，再评估清理 |

**可选技术验证**　在 P1 通过后，若仍要比较 Compose，用隔离工作树将同一只读组做成原生 View 与 Compose 两个样包，使用同一素材、内容和动画。验证 Kotlin 编译、AndroidX 重复类、资源和 Manifest 合并、D8 多 DEX 打包、API 23 运行、两种宿主的生命周期及组合释放。当前 build.bat 的 Java 编译及 classes2.dex 注入不能视为已支持 AAR 或 Compose。试验不得引入第二个用户 APK、取代正式构建入口或抬高最低版本。无明确收益继续使用 View。IconHub 沿用自身 Compose，不强行共享二进制 UI 库。

## 5　视觉与交互

按[Pro 3 方案](PRO3_SETTINGS_PLAN.md)复核原机和 build/pro3-reference/pro3-settings/index.csv。184 个候选文件逐个确认控件引用、密度、授权和 NinePatch 拉伸区，只导入实际使用的部分。原机未采到的开关拖动态、禁用态、弹窗及二级页先补证据。参考 48 dp 顶栏、60 dp 最小行高、12 dp 侧距、约 14 dp 组距，实际以原机控件与放大字体表现为准。禁止照搬天气配色或虚构原版深色素材。

以 Pro 3 原机进退为准，OneStep 仅辅助定位实现。分别取进入、返回、取消在 0%、25%、50%、75%、100% 的位置、透明度、遮挡、顶栏和阴影。覆盖快速连点、系统动画关闭、手势取消与外部授权返回。复用一次转场，禁止窗口和内容各播一遍。IconHub 样式作用域限定在「我的」树，保留其他页面现状。

## 6　验证与回退

- **本次基线**　2026-12-19 settings_session/run_tests.py 的 33 项及生命周期接线通过。settings_resources/run_main_cache_probe.py 的模拟环境缺 Configuration.diff 与 ActivityInfo.CONFIG_UI_MODE，原脚本编译失败。仅临时目录补齐后 67 项通过。P0 已修复正式夹具，覆盖仅夜间、语言、密度、字体和混合配置，70 项通过。
- **构建**　逐批运行现有 settings_session、settings_resources 及受影响功能测试。运行根目录 build.bat，检查签名、16 KiB 对齐、版本、证书、组件、资源 ID 和最终 DEX 方法描述符。安装前核对设备序列号与包身份。保留数据覆盖安装，查 VerifyError、启动崩溃、ANR、资源异常、权限异常及安装结果。
- **设备**　X200s 120 Hz 做主要性能对照，X21A 60 Hz 测低刷新率，坚果 Pro 3 原机仅采样。小米和魅族验证分身与系统确认框，另覆盖 ColorOS、One UI、AOSP 低内存环境，API 23、26、31、35、36 及实际支持的更新系统。模拟器只补兼容性。缺设备标未验，不能用模拟数据替代厂商实测。未经用户操作不自动锁屏。
- **建议性能门槛**　同机同布局、主题、光影、刷新率和温度区间，旧新版交替至少 3 轮，每轮分别测 10 次冷开和 20 次热开，单列升级后首次复制。记录触摸到首个可交互画面、返回首个有效桌面帧、P50/P95、慢帧比例、最长帧、PSS 和包体。用 Perfetto 或系统帧时间线分析 UI，桌面另对齐 SurfaceFlinger 和实际图像位移。预先通过旧包重复测量建立波动区间。关键耗时或常驻内存恶化超过 5% 且超出基线波动，或新增稳定可复现的卡顿时暂停发布。差异落在噪声内只记无确定收益。
- **桌面回归**　分别在从未打开设置及打开关闭后执行。关闭光影再开启，立即快速连续翻页，单页多页各 12 次，含反向回翻。测首次开文件夹、打开应用、其他应用停留至少 10 分钟后返回、单多页来回、低内存进程重建。比较首帧、重复帧、触摸响应及阴影闪烁。120 Hz 每帧约 8.33 ms，60 Hz 约 16.67 ms，不能单看刷新率或平均值。
- **回退**　有独立开关的页面按构建开关回退，其余按批次从保留的改前快照恢复相关源码、控件和资源，不能覆盖无关改动。PRO3_PREVIEW 仅控制部分样式。已提交的动作不得在异常后自动再执行。发布后使用同签名、更高 versionCode 的修复包覆盖，不能依赖降级或清数据。测试新页写入、旧页读回、再次升级三步。出现新增崩溃、数据差异、入口缺失、越权、状态不一致或持续性能退化立即停止扩大范围。

## 7　交接要求

接手时从本文开头的首个未完成项继续。每批记录变更文件、样包身份、设备与系统、操作步骤、期望与实测、截图或跟踪、已知旧问题、未测范围和回退验证。未通过的页面继续走旧路径。不得以架构更新、编译成功或截图相似代替功能验收。

## 8　整个桌面的重构建议

当前建议逐个整理职责交叉、频繁回归的区域。P1 的性能结果只适用于设置窗口。不要据此启动整套 Launcher 重写。

| 顺序 | 值得整理的边界 | 动手前必须能回答的问题 |
|---|---|---|
| 1 | 设置显示与状态写入 | 退出页面后还有谁持有 Activity、监听器和任务？一项开关操作写几次？从只读绑定开始，保留同一业务入口 |
| 2 | HOME 恢复与后台工作 | 图标同步、角标重连、壁纸、更新检查是否重复执行或阻塞首帧？先录制调用次数和首帧时序，逐项修复，不能合并不同失效条件 |
| 3 | ROM 与系统交互 | 默认桌面、应用分身、权限、安装返回分别由谁判断？用实际设备和用户资料建立契约测试，保持组件、调用权限及原有降级路径 |
| 4 | 原版渲染和手势 | 只有确认耗时落在某段代码时才改该段。分开测触摸派发、位移、纹理上传、GL 完成及最终呈现。保留文件夹、光影、翻页及动态内容的原几何和状态来源 |

备份数据格式、桌面布局数据库、图标协议、构建链和 SDK 升级分别验收。每批先定义一个可复现问题和一项可测结果，避免将性能、技术栈升级与视觉替换同批发布。
