# 桌面设置与 Smartisan Icon「我的」统一方案

Launcher 首页已实施，二级与更深页面按[重构方案](SETTINGS_REWRITE_PLAN.md#下一次从这里继续)继续。B7.1 与 B8 全部验收前暂停 IconHub。两端静态界面唯一基准是坚果 Pro 3 原版系统设置。直接提取原机素材。转场也以 Pro 3 原机为准，Smartisan-OneStep 仅辅助核对实现。优先保证桌面和「我的」同类行、卡片、开关看起来一致。所有路径相对于 E:\FANG\smartisan 下各自项目。先独立验收翻页，再分批实施界面，避免性能回归难以定位。

## 复核基准

2026-12-19 读取 DT1902A 的系统设置 8.0.0（100），前台为 `com.android.settings.Settings$Settings2`。屏幕 1080 × 2340，物理密度 480，实际覆盖为 400 dpi，字体缩放 1.0。按 2.5 px/dp 换算。截图是滚动中段，顶部首行被遮挡，不能用于量行高。

| 部位 | 原机观测 | 实现目标 |
| --- | --- | --- |
| 顶栏 | y=108–228 | 状态栏单独取 inset，固定白色 48 dp 标题栏，深灰居中标题，底部细线与轻阴影 |
| 卡片 | x≈32–1050，组间约 34 px | 左右 12 dp，组间约 14 dp。原机左侧有 2 px 分栏线，单栏不用复制 |
| 单行 | 游戏模式 y=340–490，语言和键盘 y=490–640 | 最小 60 dp，白底，浅色整行分隔线，首尾圆角，组外轻投影 |
| 图标 | 左容器 x=32–182，图标 x=77–137 | 容器宽 60 dp，24 dp 灰色图标居中，标题从卡片左侧 60 dp 起排 |
| 尾部 | 箭头容器 x=980–1035，右缘余 15 px | 右侧状态值与箭头垂直居中，长标题让位，开关行不叠加箭头 |

本机证据在 `build/pro3-reference/settings.xml` 和 `stock.apk`，不随仓库分发。可用 adb 指定设备导出系统设置首页层级及 `pm path com.android.settings` 对应 APK。资源表中 `setting_item_height` 为 60 dp，`settings_item_title_size` 和 `settings_item_sub_title_size` 为 18 和 13.5 sp，仍需核对具体行引用。圆角、阴影、按下态优先对照原机框架素材。此次未采集深色、开关按下态和二级页面，不凭截图猜测。

## 给实施者的页面规则

| 页面 | 左侧 | 主体与尾部 |
| --- | --- | --- |
| 桌面设置首页 | 普通功能行带同风格灰色图标 | 保留宫格预览、主题预览及现有分组顺序。详情显示值和箭头，开关行只放开关 |
| IconHub「我的」首页 | 普通功能行带灰色图标，用户头像不再叠图标 | 保留登录、账号状态、会员信息与现有操作。标题、说明、右值、红点和箭头随内容显示 |
| 两端二级及更深设置页 | 普通行不带前导图标，释放图标列 | 标题和说明左对齐，单选勾、状态、开关保持尾部对齐。返回按钮、用户头像、应用图稿、作品预览属实际内容，照常保留 |
| 普通选择、编辑与多步流程 | 优先使用原版独立页面 | 保留取消、确认、加载、失败重试。仅系统接管、必要危险确认或有原机依据的短提示保留弹窗 |

## 首页左侧图标实测

用户 2026-12-21 对照图，图一为坚果 Pro 3 系统设置 1080×2340，图二为桌面设置 1260×2800。以白底上 RGB 平均值低于 242 的可见像素取外框，分隔线中心间距为行高。比较同款素材，排除字、卡片边缘和阴影。

| 样本 | Pro 3 | 桌面设置 | 结论 |
|---|---|---|---|
| 更新、齿轮、关于 | 50×50 px，行高约 150 px | 67×67 px，行高约 197 px | 占行高约 33.3% 与 34.0%，折合 60 dp 行约 20 和 20.4 dp |
| 云形 | 53×38 px | 70×51 px | 宽占行高约 35.3% 与 35.5%，不要强制拉成方形 |
| 圆形图标占屏宽 | 4.63% | 5.32% | 相对屏宽大约 15%。两图行高占屏宽也不同，不能据此把全部图标缩小 15% |

**B5 核对方式。** UI 画布 24 dp 与可见图案约 20 dp 分开量。先用同密度、同字体和显示缩放重测同款素材，记录正常、按下与深色。核对 PNG 透明边界、vector viewport、ImageView 与 compound drawable 是否额外缩放。按原机同款图标与行高比例校准，圆形样本在 197 px 行约 66 px；阈值改为 220 时图二约 65 px，边缘约 1 px 不能单独作为调整依据。保留 72 dp 文字参考线和整行触控区。自绘天气、快速启动等分别核对视觉重量，不能直接套用圆形宽度或统一缩放卡片。

## 原版选图与勾选

以本机 `build/pro3-reference/` 下 DT1902A 解包资料为线索，先核实原机同一业务的运行页面和资源引用，记录包名、资源名、密度、状态、尺寸和使用位置。缺文件需从原机或已归档参考包补证据。不要把 maintained 的同名资源自动认定为原版。

- **应用图标列表** 先看 `stock-decoded/res/layout/app_icon_settings_layout.xml`、`app_icon_settings_item_layout.xml` 的官方图标、改进图标、作者、选中状态及进入详情动作。保留应用真实图稿及用户标识。
- **选择或替换图标** 先核对 `stock-decoded/res/layout/common_icon_picker_layout.xml`、`common_icon_picker_adapter_item.xml`。已核实这套通用布局有标题、列表、分类及一行三格，底框与选中层引用 `stock-decoded/res/drawable-xxhdpi/common_icon_frame_bg.png` 和 `common_icon_frame_selected.png`。应用替换页与通用选择器是否同一路径仍需原机确认，同业务原版优先。复用原框、留白、选中层、间距和点击反馈，不另画勾或用系统通用选择框。宿主 addChoiceCell 目前传入 preview_picture_selected，需对照原图标选择场景，禁止全局替换其他预览控件。加载失败、重试、已选、未选和滚动复用分别验。
- **普通单选行** 参考 `framework-decoded/res/layout/setting_item_check_layout.xml` 的尾部 item_check，`drawable/selector_check_icon.xml` 普通态为 selected，按下及聚焦为 selected_highlight。核实应用自身 selector 覆盖、暗色及禁用态。单选勾、预览角标、图标选中框、开关和导航箭头各用对应原件。
- **导入和验证** 只导入使用到的资源及其依赖，保留密度、透明通道、状态和 NinePatch 拉伸边界，在维护资源包中做独立命名。复核最终包实际加载的资源、Git 跟踪情况及两种宿主截图。找不到原件时保留现有路径并标待验，不宣称原版完成。

## 原机素材与落地

已从连接的 DT1902A 核验 SettingsSmartisan.apk 和 framework-smartisanos-res.apk。本机素材目录为 `build/pro3-reference/pro3-settings/`，`index.csv` 逐项记录包哈希、原路径、落盘路径和提取文件哈希。首批含设置图标、状态图、箭头以及框架卡片、阴影、开关、返回和标题栏候选。属于本地对照素材，尚未写入应用。缺少原机资源时先核查原机实际行的引用，禁止按名称猜测或自行重绘。

- 复现提取时通过指定序列号的 adb 获取 `/system/priv-app/SettingsSmartisan/SettingsSmartisan.apk` 与 `/system/framework/framework-smartisanos-res/framework-smartisanos-res.apk`。核对索引中的 SHA-256。普通图标使用原始 PNG；编译后的 XML 和 NinePatch 用项目 apktool 解码并核对拉伸区，追查引用的颜色、尺寸和 selector。不能直接复制编译后的二进制 XML 或引用私有系统 ID。
- 首页优先查找 setting_item_icon_launcher、display、wallpaper、update、about 等普通竖屏资源。focus 和 land 变体单列。组背景核对 group_list_item_bg_single、top、mid、bottom 选择器与 group_list_single、group_list_single_pressed。整组阴影核对 list_content_item_single_shadow，避免行间叠影。开关核对 switch_ex_bottom、mask、frame、pressed、unpressed 及 dark 变体。顶栏核对 title_bar_bg、title_bar_shadow 与 standard_icon_back_selector。框架有同名素材也必须验证实际引用和截图。
- 追加原机二级页、开关按下、长标题、深色和大字体截图，标注测量值与推定值。按两端逐项列出原始文件、密度、用途、状态、许可和目标资源名。两端分别随包提供已确认资源，不依赖对方或系统私有框架。无对应图标的项目保留现有图形并单列缺口。

## 原机转场与 OneStep 实现对照

1. 核对实际使用的 OneStep 构建与入口。以设置首页进入边栏设置、顶栏设置并返回作为样例，追踪 ShizukuFusionActivity、EdgeBarSettingsActivity、TopBarSettingsActivity 的启动、主题与 finish。排除多任务、侧栏拉出及 OneStepStageActivity 的无动画路径。不要拿 stage-pro3-motion.py 的最近任务动效替代设置转场。
2. 同机同系统动画倍率录制进入、返回、手势中断、快速连点。以首个可见变化为零点，逐帧记录总时长、旧页和新页位移比例、透明度、顶栏和阴影是否独立运动、结束帧与触摸恢复。未实测前不指定时长或曲线。
3. 在桌面原有页面切换和 IconHub 的导航容器分别实现同一进度语义。若 OneStep 使用系统窗口默认动画，优先复用对应系统过渡。避免窗口和内容双重动画。返回取消后恢复滚动位置与开关状态，系统关闭动画时立即到终态。按相同动画进度截图对照，禁止以固定延时阻塞输入。

## 桌面实施顺序

1. 在 `launcher/tools/maintained_settings_res/res/layout/setting_main.xml` 对照现有入口，先做首页静态对照。保留原分组含义、ID、可见性、12 / 20 宫格预览、主题缩略图和设置项。保留桌面设置标题。原机搜索和语言旗帜有独立功能，不能贴无响应按钮。仅普通单行使用 60 dp，双行与预览按内容扩展，不能全局把 122 dp 替换成 60 dp。
2. 标题沿用 `title_layout.xml` 和 `com/smartisanos/home/widget/sys/Title.java`。保留返回、完成和下载中状态。卡片沿用 `theme/SettingsAppearance.java`，按 SINGLE、TOP、MIDDLE、BOTTOM 处理首尾与中间分隔。按上述原机资源表验证背景和行高。每组只画一次外阴影，保留 GRID 预览独立几何。不要引入对系统私有资源 ID 或 OneStep 安装状态的依赖。
3. 在 `SettingItemTextVertical.java`、`SettingItemSwitch.java` 和现有 `SwitchEx.java` 复用行绑定和控件，逐项对照原机图标与开关图层。缺少同义原版图标先列清单，保持现有素材。压下、禁用、拖动、点击整行和读屏均需可用。先验首页再推广到二级页和弹窗。
4. 继续通过 `MaintainedLauncherSettingsHost` 与现有浮层绑定。保留设置键、语言、深浅色、导航返回、图标同步和分身路由。外观变更不改 GL 翻页、光影、桌面启动链路。不在滑动或绘制回调中解码图像、扫描包或重建全树。

5. 第一阶段保留内置 `assets/settings_maintained/maintained-settings-res.apk`、现有语言配置和缓存。现有包只含资源。是否迁移资源另立任务，先清点动态资源名、布局变体、ID、主题与回退，在等价性验证通过之前保留旧载入路径。保持设置与翻页修复各自可独立回退。

## IconHub 实施顺序

仅在 Launcher B7.1 及 B8.1–B8.6 全部签收后执行。

1. 从 Smartisan-IconHub 的 `android/app/src/main/java/com/smartisan/iconhub/ui/` 开始。先读该仓库 AGENTS、smartisan-icon-ui 技能和生态总规范，对照 `screens/MineScreens.kt` 的 MineScreen 按当前身份导出入口和截图。覆盖未登录、未激活、普通用户、会员、审核和管理员。每种身份只展示现有权限允许的项目。
2. 第一批保留头像选择、登录、激活、会员与状态区的点击和反馈。第二批依次处理共创组的作品、投稿、批量导入、需求，审核组的审核、举报与下架、用户和邀请码，以及图标包、主题、语言、检查更新、清理缓存、诊断、关于。保留原顺序和显示条件，隐藏行后不残留分隔线或空卡片。
3. 复用 `components/Common.kt` 的 SAppBar、SCard、SListRow、SSwitch 和已有 SmartisanIcons。通过只在「我的」设置树启用的可选样式处理行高、图标列和分组背景，默认调用保持原样。二级页不传 leadingIcon，检查没有空白占位。尺寸、颜色和文字样式集中在 `theme/Tokens.kt`、`theme/Theme.kt`。Drawable 在 Compose 中按主题与密度缓存，避免滚动时逐行解码。图标库、投稿表单、作品网格与审核业务页只检查返回路径，不随通用组件被动改版。
4. IconHub 现行规范要求卡片细描边、无常规投影、组间 20–28 dp。与坚果 Pro 3 的整组阴影和 14 dp 间隔有差异。实施前把用户要求的局部例外写入该项目的样式说明，限定在「我的」设置树，避免全局修改。沿用原有朱砂强调色语义和状态色，不改变会员或审核状态含义。
5. 不改导航参数、账号权限、登录、API、OTA、上传审核、图标包生成、缓存清理语义及发布路径。严格保留安装应用全部匹配样式的原图拉取与校验、当前桌面优先、两端选图同步及第三方手机独立运行。不得新增第二份适配状态。

## 交付与验收

- 阶段一提交两端同尺寸首页和二级页对照图、资源清单及缺项。阶段二只落实桌面首页和「我的」普通行。阶段三分别接入二级页、开关及深色模式。每阶段保留变更前截图和可单独撤销的差异，未经核验不扩大影响范围。
- 交付物包含两端改动文件、构建命令、在机版本、逐角色回归结果、未验证项和回退路径。桌面走根目录 build.bat，IconHub 走本项目 Android Gradle 构建。仅撤销样式与资源即可回退，无需清数据或迁移数据库。
- 对照条件包含 1080 与 1260 宽度、相同 dp 密度和字号。比对顶栏中心、首尾圆角、滚动裁切、按压范围、换行、状态和开关中心。测试触摸、读屏、禁用、旋转或重建后恢复、网络失败和重复点击。确认二级无装饰图标、首页无双图标、返回后滚动位置和状态正确。
- 两端共同安装时验证双向改图、桌面及时刷新、备选样式完整。另在只有 IconHub 的设备验证「我的」与图库正常。对比修改前后的冷开、滚动、回桌面快翻和内存，保留实际采样与异常日志。出现越权入口、状态丢失、图标同步回归或持续增加长帧时撤回对应阶段。

- 先取旧包基线，再比较同分辨率和密度下的截图，核对顶栏、完整行、图标中心、分隔、组间和滚动遮挡。覆盖浅深色、简繁英、放大字体、手势和三键导航，逐项验证设置保存、重启恢复和返回。
- 分开测设置首次打开、连续滚动、关闭后立即快翻。比较主线程布局、资源解码、GL 工作和实际呈现间隔。未打开设置时也取一组对照。保留原机系统桌面，移植包只装到测试设备。每个阶段可独立回退。
