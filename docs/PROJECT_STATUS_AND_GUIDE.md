# 知行 Android App 项目操作指南与历史交接记录

> **核对日期：2026-12-12（UTC+8）**  
> **仓库：** PaleSquire71029/zhixingapp  
> **默认分支：** main  
> **当前 UI 开发分支：** `docs/ui-first-calculator-roadmap`（PR #92，尚未合并）  
> **文档目的：** 让新对话、开发者或未来的维护者不依赖聊天记录，也能准确知道项目做到哪里、哪些只是代码落地、如何构建 APK，以及下一步应该怎么做。

---

## 1. 先看结论

本项目采用 Android 原生 Kotlin + Jetpack Compose，普通本地计算不强制登录。Zhixing Flow F0–F3、F4.1–F4.5 与 F5.1–F5.5 已有 CI 通过记录。F6.2a–i 已完成标准计算器编辑基础、选区 / Unicode 边界和连续编辑测试（编辑状态测试共 18 项）。Build #566 已完整 success，验证 F6.2h；Build #569 仍在验证 F6.2i。F6.2j 修复空表达式占位提示挤压输入框宽度的问题，并增加 Activity instrumentation 布局断言；Build #571 正在验证。当前 CI 只编译 androidTest 源码，不执行模拟器；设备验收未完成。PR #92 仍 open、未合并 main。

**本文件是开发与交接方法手册，不是进度账本。** 当前代码实现、构建 / Artifact、真机验收和下一步只在 [IMPLEMENTATION_STATUS.md](./IMPLEMENTATION_STATUS.md) 记录；当前计算器任务顺序以 [CALCULATOR_UI_FIRST_ROADMAP.md](./CALCULATOR_UI_FIRST_ROADMAP.md) 为准；既有 C0–C8 数学内核的算法契约和历史验收见 [CALCULATOR_CORE_MIGRATION_PLAN.md](./CALCULATOR_CORE_MIGRATION_PLAN.md)。长期产品范围见 [ANDROID_APP_MASTER_PLAN.md](./ANDROID_APP_MASTER_PLAN.md) 与各专项规划。

必须区分三种状态：

- **已实现并提交：** 仓库中能找到对应代码或资源。
- **代码已提交，待验证：** 代码已经写入，但尚无成功构建、自动化测试或目标真机结果作为依据。
- **尚未开始：** 只有规划或未来步骤，没有对应实现。

不要把“提交成功”“GitHub Actions 已启动”“androidTest 源码编译”“APK 组装”“模拟器执行”和“真机验收”混写成“功能验收通过”。

**接手时的读取顺序：** 先看 [IMPLEMENTATION_STATUS.md](./IMPLEMENTATION_STATUS.md) 的当前状态和下一步，再看数学核心迁移计划与账本指向的专项文档。本文件后面的早期步骤和实施记录都是历史参考，不是当前任务入口。

## 2. 当前仓库与项目配置

### 2.1 仓库

- GitHub：<https://github.com/PaleSquire71029/zhixingapp>
- 默认分支：`main`
- Android applicationId：`ci.us.zhixing.app`
- App 显示名称：`知行`
- 当前工程版本配置：`0.1.2`，versionCode 为 `3`；是否已有同版本仓库归档 APK，以最新成功构建 / 归档记录为准。
- 当前 Gradle 工程只有一个 `:app` 模块；暂时不拆成很多独立 Gradle module，避免早期维护成本。

### 2.2 已核对的构建配置

| 项目 | 当前值 | 说明 |
|---|---|---|
| 语言 | Kotlin | 原生 Android |
| UI | Jetpack Compose + Material 3 | 组件样式由知行自行设计 |
| Android Gradle Plugin | 9.1.1 | 根目录 build.gradle.kts |
| Gradle Wrapper | 9.3.1 | gradle/wrapper/gradle-wrapper.properties |
| Kotlin Compose 插件 | 2.4.21 | 根目录 build.gradle.kts |
| Compose BOM | 2026.06.00 | 与当前 API 36 编译目标匹配 |
| compileSdk | 36 | 编译 SDK |
| targetSdk | 36 | 当前目标 SDK |
| minSdk | 26 | 最低 Android API 暂定 26 |
| Java 编译目标 | 17 | CI 使用 Temurin JDK 17 |
| CI | GitHub Actions | 测试 + Debug APK 构建 + Artifact 上传 |

注意：这里是仓库中当前配置的事实，不等于已在所有 Android 版本和设备上验证兼容。

### 2.3 重要文件位置

| 文件 | 当前作用 | 后续维护提示 |
|---|---|---|
| `settings.gradle.kts` | Gradle 工程名和模块声明 | 新模块加入时同步修改 |
| `build.gradle.kts` | AGP / Kotlin 插件版本 | 升级前先查兼容矩阵 |
| `app/build.gradle.kts` | Android SDK、版本号、Compose 依赖 | 依赖版本变更需跑完整 CI |
| `gradle/wrapper/gradle-wrapper.properties` | Gradle 9.3.1 下载地址 | 始终使用 Wrapper |
| `gradlew` / `gradlew.bat` | Linux/macOS 与 Windows 构建入口 | CI 和本地统一使用 |
| `app/src/main/AndroidManifest.xml` | App 声明、启动 Activity、键盘窗口模式 | 新增权限前说明理由 |
| `app/src/main/java/ci/us/zhixing/app/MainActivity.kt` | 当前主界面、系统栏与页面布局 | 颜色方案已移动到 ui/theme/ColorTokens.kt |
| `app/src/main/java/ci/us/zhixing/app/ui/theme/ColorTokens.kt` | 知行浅色 Material 3 配色方案 | 统一管理浅色配色 |
| `app/src/main/java/ci/us/zhixing/app/ui/theme/SpacingTokens.kt` | 首页常用间距 | 统一管理既有 dp 间距，不改数值 |
| `app/src/main/java/ci/us/zhixing/app/ui/theme/ShapeTokens.kt` | 首页圆角形状 | 统一管理 28.dp / 18.dp 两种圆角 |
| `app/src/main/java/ci/us/zhixing/app/ui/theme/TypeTokens.kt` | 首页文字样式角色 | 统一管理字号、行高、字重和字距；不绑定额外字体文件 |
| `app/src/main/java/ci/us/zhixing/app/ui/theme/ZhixingTheme.kt` | 知行统一主题入口 | 保留 colors / type / spacing / shapes，并新增九类 Tokens 的访问入口 |
| `app/src/main/java/ci/us/zhixing/app/ui/theme/ElevationTokens.kt` | 层级与阴影 Tokens | 集中当前 4dp / 6dp / 10dp 阴影规格 |
| `app/src/main/java/ci/us/zhixing/app/ui/theme/MaterialTokens.kt` | Canvas / Soft Surface / Flow Glass / Overlay 角色 | 只定义材质策略，不替代 Backdrop 渲染 |
| `app/src/main/java/ci/us/zhixing/app/ui/theme/MotionTokens.kt` | 共享动画时序 / 弹簧 / 位移 Tokens | 旧 ZhixingGlassMotion 继续兼容 |
| `app/src/main/java/ci/us/zhixing/app/ui/theme/InteractionTokens.kt` | 触控与选中状态 Tokens | 48dp 最小触控目标、选中底色透明度 |
| `app/src/main/java/ci/us/zhixing/app/ui/theme/LayoutTokens.kt` | 页面与固定层布局契约 | 记录页面间距、68dp Dock 与未来单一 viewport 边界 |
| `app/src/main/java/ci/us/zhixing/app/ui/lab/GlassLabScreen.kt` | Glass Lab 局部背景快照实验 | GraphicsLayer 捕获受控背景 Composable；局部裁切、模糊与手动刷新，不采集窗口内容 |
| `app/src/main/java/ci/us/zhixing/app/ui/lab/BackdropCrop.kt` | 背景快照源区域计算 | 纯函数计算居中面板裁切区域，非法尺寸返回 null |
| `app/src/test/java/ci/us/zhixing/app/ui/lab/GlassBackdropCropTest.kt` | 背景快照裁切单元测试 | 正常、极小和无效输入覆盖；当前待执行 |
| `app/src/main/java/ci/us/zhixing/app/navigation/AppDestination.kt` | 四个底部导航目的地及占位描述 | 未来与真实页面路由连接 |
| `app/src/test/java/ci/us/zhixing/app/navigation/AppDestinationTest.kt` | 导航数据契约的 JVM 单元测试 | 未来逐步增加状态和导航测试 |
| `app/src/main/res/drawable-nodpi/zhixing_logo.webp` | 用户提供的蓝紫渐变图标 | 不随意裁切、重绘或改变比例 |
| `app/src/main/res/drawable-nodpi/zhixing_logo.webp` 与 launcher mipmap XML | 品牌图片与自适应桌面图标资源 | 检查不同启动器遮罩效果 |
| `app/src/main/java/ci/us/zhixing/app/ui/components/` | Zhixing Flow F2 基础组件库 | 只组合 F1 tokens；普通 Surface 不调用玻璃算法；页面迁移后再复用 |
| `app/src/main/java/ci/us/zhixing/app/ui/components/DesignGalleryScreen.kt` | 独立组件展示页，390dp / 720dp Preview，600dp 断点 | 不接入 MainActivity / 导航；仅用于设计与状态验收 |
| `app/src/test/java/ci/us/zhixing/app/ui/components/DesignGalleryLayoutTest.kt` | Gallery 单列 / 双列断点 JVM 测试 | 由 `:app:testDebugUnitTest` 执行 |
| `app/src/androidTest/java/ci/us/zhixing/app/ui/components/ZhixingComponentsTest.kt` | Compose 组件点击、选中、禁用、加载、焦点和错误语义测试 | 当前 CI 只编译 androidTest 源码，不运行模拟器 |
| `.github/workflows/android-build.yml` | 自动测试、打包和上传 Debug APK | 每次主分支 push 会触发 |

品牌图标具体资源文件名以仓库实际文件为准；不要把旧网页的书本图标或其他项目图标替换进来。

## 3. 已经做了什么

**Zhixing Flow F0–F3、F4.1–F4.5 Shell 与 F5.1–F5.5 页面迁移均已通过 CI。** F4.5 的 5 项 JVM 回归实际运行通过；Activity instrumentation 源码只编译、未在模拟器执行。F5.1–F5.5 的迁移记录和 Artifact 见权威账本。F6.1 已完成只读基线审计：当前计算入口仍是占位页，但标准算术可直接复用 `MathArithmeticCalculator.calculate(source)`；更详细的 parser 能力 / 限制、equation solver 模型输入、测试和 UI 复用清单见 [CALCULATOR_UI_BASELINE_AUDIT.md](./CALCULATOR_UI_BASELINE_AUDIT.md)。下一步 F6.2 / UI-1 计算主页骨架与标准模式。PR #92 仍 open、main 尚未合并。

**液态玻璃专项执行路线已于 2026-11-01 重置：** 以用户上传的 Backdrop Catalog APK 为视觉 / 交互基准，锁定上游 tag 1.0.6，直接移植官方 LiquidBottomTabs、DampedDragAnimation、InteractiveHighlight、LiquidButton、LiquidSlider、LiquidToggle 等源码；不升级 Backdrop 2.x，不复制整套 Demo App。详细步骤见 [LIQUID_GLASS_REDESIGN_PLAN.md 第 25 节](./LIQUID_GLASS_REDESIGN_PLAN.md)。

### 3.1 原生工程与主导航

**状态：原生壳、我的页和导航底座已实现；真正业务页面仍在逐步迁移。**

- 已建立单一 `:app` 原生 Android 工程，使用 Kotlin + Jetpack Compose。
- 一级导航为「计算 / 知行 AI / 工具 / 我的」；原来的「历史」不再单独占用一级 Tab。
- 「我的」原生页面已包含轻量身份区、最近使用空状态、历史记录入口、材质设置入口与动态应用版本信息。
- 历史页面当前只呈现真实空状态；尚无 Room 本地计算历史存储，不允许显示虚构记录。
- 材质设置从首页入口迁入「我的」；进入历史 / 材质二级页面有淡入、轻微水平位移和缩放转场，返回时保留主页面状态。
- 底部导航已采用浮动液态玻璃 Dock 和圆润填色图标；玻璃透出页面背景，内容需为 Dock 和系统手势区域留足安全空间。
- 计算、AI、工具 Tab 的业务页面仍未接入；当前展示内容仍有占位性质，不能把导航切换视为功能已经完成。

相关文件：
- `app/src/main/java/ci/us/zhixing/app/MainActivity.kt`
- `app/src/main/java/ci/us/zhixing/app/navigation/AppDestination.kt`
- `app/src/main/java/ci/us/zhixing/app/ui/my/MyScreen.kt`
- `app/src/main/java/ci/us/zhixing/app/ui/history/HistoryScreen.kt`
- `app/src/main/java/ci/us/zhixing/app/ui/glass/` 下的导航玻璃适配组件


### 3.2 知行品牌图标

**0.1.1 状态：图标资源已修复并通过 CI；真机启动待用户验收。**

已确认首版 APK 内 WebP 资源被截断：文件实际 5,193 bytes，而 RIFF 头部声明总长度 9,614 bytes。首页和启动器图标共用该资源，因此可能导致首页启动解码崩溃，同时使桌面图标无法正常显示。修复已合并至 main（PR #3）：替换为 160×160 透明 WebP。GitHub 远端文件实际 4,728 bytes，与 RIFF 声明长度一致，WebP 分块完整。版本为 0.1.1 / versionCode 2。Android Build #32 已通过资源校验、单元测试和 APK 构建，且已将修复版自动归档到仓库 `artifacts/zhixingapp-preview.apk`。真机启动仍待用户验收。

**原始资源的设计内容与用户图标一致；仅重新编码，不重画图形。**

- 用户提供的蓝紫渐变抽象标志已经纳入 Android 资源。
- 已配置 launcher adaptive icon 的普通和圆形入口。
- 首页品牌区也展示同一标志。
- 不需要重新生成图标；后续应沿用这一资源。

### 3.3 浅色视觉基线

**状态：基础版本已实现，正式设计系统尚未建立。**

- 当前使用 `lightColorScheme`。
- 页面背景、文字、基础边框与导航选中状态已经设置。
- 未创建深色主题切换。
- 当前仍然是简单 Surface / NavigationBar 组合；没有实现 iOS 26 风格的实时折射、背景采样或流体玻璃材质。

### 3.4 Gradle Wrapper

**状态：已实现并提交。**

- Gradle Wrapper 版本为 9.3.1。
- 已有 Wrapper properties、JAR、POSIX 启动脚本和 Windows 启动脚本。
- 本地或 CI 都应使用 `./gradlew`，Windows 使用 `gradlew.bat`，而不是依赖机器上不确定的系统 Gradle 版本。

### 3.5 系统栏、安全区和键盘窗口

**状态：代码已提交，构建与真机验收待完成。**

- Activity 使用 AndroidX Activity 的 `enableEdgeToEdge`。
- 状态栏与导航栏使用适合浅色背景的系统图标样式。
- Android 10+ 关闭系统自动对比度 scrim。
- Activity 和 Manifest 配置了 `adjustResize`。
- 页面通过 Material 3 Scaffold 组织内容和底部导航。

需要特别检查：不同系统版本的手势导航、三键导航、状态栏图标、底部导航与键盘是否重叠。代码配置存在不代表这些设备表现已确认。

### 3.6 单元测试与 CI

**状态：测试代码、CI 工作流和首次 Debug APK 构建均已成功。真机验收仍未执行。**

- 已有两个导航契约测试，检查入口数量、路由唯一性和文案非空。
- GitHub Actions 配置为安装 JDK 17 和 Android SDK API 36。
- 使用 Gradle Wrapper 执行：
  - `./gradlew --no-daemon --stacktrace :app:testDebugUnitTest :app:assembleDebug`
- 成功后上传名为 `zhixingapp-debug` 的工作流 Artifact。
- 先运行 `python3 scripts/verify_android_resources.py`，验证 PNG / WebP / JPEG 资源结构和 launcher 引用，防止 Gradle 将损坏图片静默打包。
- 首个工程骨架构建：Android Build #15（Run ID 41206049511）成功。
- 图标修复版构建：Android Build #32（Run ID 41208283410）成功；资源完整性、导航单测、assembleDebug、Artifact 上传与仓库 APK 归档全部成功。
- 修复版 Artifact：`zhixingapp-debug`；APK 名称：`app-debug.apk`；APK 大小：11,490,765 bytes。
- 修复版 APK SHA-256：`d20ff37aaa0b6eb54d19dff1d2bcb5ea3c9f69bd17ffc6d38572bf0e2643d9ba`。
- [查看修复版成功构建](https://github.com/PaleSquire71029/zhixingapp/actions/runs/41208283410)。
- 这只证明构建与当前自动化测试成功，不证明真实设备的安装、渲染和交互已经验收。

## 4. 明确还没有做什么

下面这些能力目前**没有完成原生迁移**，不能在测试 APK 中期待它们已经能用。

### 4.1 计算器核心

**当前开发顺序：** 先按 [CALCULATOR_UI_FIRST_ROADMAP.md](./CALCULATOR_UI_FIRST_ROADMAP.md) 开发主计算页、应用内键盘、结果 / 错误展示、工具页面和现有内核接入；C5.19 等新数学题型暂缓。下方 C0–C8 内容用于说明已有 / 尚未迁移的算法边界，不应被理解成需要先完成全部算法才开始 UI。

**历史阶段记录（2026-11-06）：** C0.1 黄金样例、C1 Tokenizer 已通过 CI；当时 C2 AST / Parser 的右结合幂链测试断言已于 `782dd334` 修正。该阶段后续已由 Build #350、#363 等记录更新，不应将这一旧段落视为当前接续状态。详见 [CALCULATOR_CORE_MIGRATION_PLAN.md](./CALCULATOR_CORE_MIGRATION_PLAN.md)。



- [ ] 可输入并计算完整表达式
- [ ] 自定义数字与数学键盘
- [ ] 科学计算和常用函数
- [ ] 幂、负号与运算符优先级边界
- [ ] 有理数与精确数值处理
- [x] 方程求解纯 Kotlin 内核：多项式至三次、分式定义域与增根剔除、常数右侧线性内部绝对值方程（未接入页面）
- [ ] 方程输入 UI、其它类型方程及步骤展示
- [ ] 不等式求解与分母零点分支
- [ ] 多项式符号区间
- [ ] 线性方程组
- [x] 函数拟合纯 Kotlin 内核：坐标点输入校验、一次 / 二次 / 三次 / 反比例拟合（尚未接入 Compose 页面）
- [ ] 函数表达式、函数图像与坐标交互
- [ ] 单位换算
- [ ] 本地计算历史与收藏

### 4.2 化学工具

- [ ] 化学式解析
- [ ] 化学方程式配平
- [ ] 元素搜索与化学专用键盘
- [ ] 反应条件、气体和沉淀标记
- [ ] 化学反应预测
- [ ] 净离子方程式
- [ ] 原有化学回归测试迁移

### 4.3 知行AI

- [ ] Worker 连通性检查
- [ ] 模型列表读取与模型选择
- [ ] 普通对话请求
- [ ] SSE 流式输出、停止生成与取消
- [ ] 错误恢复、重试与防止重复消息
- [ ] Markdown 与 LaTeX 渲染
- [ ] 图片识题与图片选择
- [ ] 文件选择和附件状态
- [ ] 自动构建计算器上下文
- [ ] 多轮追问与最近对话

### 4.4 账号、云历史和数据层

- [ ] 原生登录与登出界面
- [ ] 用户名登录和会话恢复
- [ ] Android Keystore 保护 Token
- [ ] Room 本地计算历史
- [ ] DataStore 偏好设置
- [ ] Worker / Supabase 云历史
- [ ] 历史删除、同步状态与错误恢复
- [ ] 用户数据隔离和权限回归测试

普通计算不能强制登录。服务端密钥、管理员密钥、Supabase service-role key 和数据库密码不能进入 APK 或仓库。

### 4.5 液态玻璃效果

- [ ] Glass Lab 实验入口
- [ ] 背景采样
- [ ] 模糊半径对比
- [ ] AGSL / RuntimeShader 单通道折射
- [ ] 边缘高光
- [ ] 轻微色散
- [ ] 触摸高光和按压反馈
- [ ] Premium / Standard / Lite / Off 性能档位
- [ ] 在目标手机上测量帧率、GPU 成本、发热和耗电

**因此，当前 APK 的正确定位是“原生 UI 框架预览版”，不是功能完整的计算器或 AI 测试版。**

## 5. APK 构建、获取和安装

### 5.1 仓库已经配置的自动构建方式

工作流文件：

`.github/workflows/android-build.yml`

触发条件：

- push 到 `main`
- 针对 `main` 的 pull request
- 在 GitHub Actions 页面手动运行（workflow_dispatch）

构建任务：

1. 检出仓库；
2. 安装 JDK 17；
3. 配置 Android SDK；
4. 安装 `platforms;android-36`、`build-tools;36.0.0` 和 platform-tools；
5. 运行导航单元测试；
6. 运行 `:app:assembleDebug`；
7. 将 `app/build/outputs/apk/debug/app-debug.apk` 上传为 `zhixingapp-debug` Artifact。
8. 主分支 push 构建成功后，将 APK 复制到仓库 `artifacts/zhixingapp-preview.apk` 并提交；Artifact 路径被设置为 push 触发忽略项，避免自动提交 APK 后再次触发构建循环。

**已验证：** Android Build #22 已成功执行上述归档，仓库 Git Tree 中存在 `artifacts/zhixingapp-preview.apk`（11,491,233 bytes）。日常直接下载入口：<https://raw.githubusercontent.com/PaleSquire71029/zhixingapp/main/artifacts/zhixingapp-preview.apk>。

### 5.2 如何在 GitHub 手机上找到 APK

优先直接打开仓库中的 APK：<https://raw.githubusercontent.com/PaleSquire71029/zhixingapp/main/artifacts/zhixingapp-preview.apk>。该文件现已存在于主分支，是 CI 自动归档的最新 Debug 包；后续主分支构建成功会自动更新它。

1. 打开仓库：<https://github.com/PaleSquire71029/zhixingapp>。
2. 进入 **Actions**。
3. 打开名称为 **Android Build** 的最新一次运行。
4. 先看运行是否显示绿色成功。若红色失败，进入 `Compile and test` 作业查看第一个真正失败的步骤。
5. 成功运行页面底部找到 **Artifacts**。
6. 下载 `zhixingapp-debug` ZIP。
7. 用手机文件管理器解压，找到 `app-debug.apk`。
8. 点击 APK 安装；Android 可能要求允许当前浏览器或文件管理器“安装未知应用”。
9. 安装完成后打开“知行”。

不要把 Artifact ZIP 当作 APK 安装；需要先解压。若 GitHub 运行没有 Artifact，通常表示构建或测试没有成功到上传步骤。

Debug APK 现已直接存入仓库：`artifacts/zhixingapp-preview.apk`。建议通过仓库 README 的下载入口获取最新文件；也可以打开该文件的 Raw 链接。每次主分支构建成功后，CI 会自动更新该文件。

### 5.3 Debug APK 的限制

- 这是调试构建，适合预览、测试，不是 Play Store 正式发布包。
- Debug APK 由 Gradle 的 debug signing 自动签名，不需要将正式签名密钥放入仓库。
- 不同 CI 机器生成的 debug keystore 可能不同；后续更新安装失败时，可能需要先卸载旧的预览版，再安装新 APK。
- 不能把 Debug APK 当作稳定的正式升级渠道。

### 5.4 本地 Android Studio 构建（有电脑时）

1. 安装 Android Studio 与 JDK 17。
2. 安装 Android SDK Platform 36、Build Tools 36.0.0。
3. 克隆仓库并用 Android Studio 打开仓库根目录。
4. 等待 Gradle Sync 完成。
5. 在项目根目录运行：

```bash
./gradlew --no-daemon :app:testDebugUnitTest :app:assembleDebug
```

Windows 命令：

```powershell
.\gradlew.bat --no-daemon :app:testDebugUnitTest :app:assembleDebug
```

生成路径：

`app/build/outputs/apk/debug/app-debug.apk`

构建完成后，建议再运行：

```bash
./gradlew --no-daemon lintDebug
```

Lint 当前不属于现有 CI 的既定验收步骤，运行结果需单独记录。

## 6. 构建失败时的排查指引

| 现象 | 先检查什么 | 不要怎么做 |
|---|---|---|
| 找不到 Android SDK Platform 36 | CI 的 sdkmanager 安装步骤与 SDK 仓库状态 | 不要直接升级一批依赖掩盖问题 |
| Compose 报 compileSdk 版本不足 | Compose BOM 与 compileSdk 的官方兼容要求 | 不要只提高 compileSdk 而不确认 SDK 包能安装 |
| Wrapper 无法启动 | gradlew 文件、JAR、Gradle 9.3.1 URL、JDK | 不要改成依赖系统 Gradle |
| Kotlin 编译错误 | 第一条 Kotlin compiler error 和对应源码行 | 不要一次改很多文件 |
| 单元测试失败 | 失败测试名称、断言值和对应改动 | 不要删除失败测试让 CI 变绿 |
| APK 没有上传 | 先看测试与 assemble 是否成功，再看 upload-artifact 步骤 | 不要把源码 ZIP 误当 APK |
| 安装时提示签名不一致 | 是否安装过另一个 CI 生成的同包名 APK | 预览版可先卸载旧版，再安装新版本 |

修复规则：一次只修第一个确定原因，重新运行构建；通过后再继续下一项。

## 7. 早期实施步骤备忘（历史方案，不作为当前任务清单）

本节保留 2026-11-01 前后制定的原始操作步骤、技术边界和验收思路，便于追溯决策背景。部分步骤已完成、被后续方案替代或已不再适用于当前仓库；其中的“当前进度 / 状态 / 下一步”、旧 Build 号和待办不得用于判断现状。

通用开发要求仍然有效：每个小步骤独立提交，做源代码检查和针对性 JVM 单元测试，并同步更新唯一进度账本。不要求每个小步骤都构建 APK；阶段检查点再执行完整 CI。当前数学步骤只以 `CALCULATOR_CORE_MIGRATION_PLAN.md` 和 `IMPLEMENTATION_STATUS.md` 为准。

### 第 0 步：修复损坏图标并重新验收

**状态：修复版 CI 已通过，真机待验收。**

**目标：** 确认修复后的 APK 可以在真机启动，桌面图标能够显示。GitHub Actions Run #32 已完成资源校验、单元测试和 APK 打包，真实设备安装与界面验收仍待进行。

操作：

1. 打开 GitHub Actions 的最新 Android Build 运行；
2. 检查 API 36 / Compose BOM 2026.06.00 是否成功解析依赖；
3. 确认两个导航测试通过；
4. 确认 Debug APK 成功生成并上传；
5. 在至少一台 Android 真机安装；
6. 确认应用可以启动、首页图标能正常显示、桌面图标出现；
7. 若仍闪退，记录 Android 系统弹出的错误或从开发者选项/Logcat 获取 FATAL EXCEPTION；
8. 截图记录首页、四个导航、系统状态栏和底部区域。

完成条件：CI 绿灯、有 Debug Artifact、真机可安装启动；系统栏无严重遮挡。未完成前不引入新依赖。

### 第 1 步：建立知行设计 Tokens

**当前进度：颜色、间距、形状与文字 Tokens 已完成抽取；ZhixingTheme 统一入口已建立，编译和 UI 验证待安排。**

**目标：** 让颜色、字体、圆角和间距有单一来源。

建议新增：

- `ui/theme/ColorTokens.kt`
- `ui/theme/ShapeTokens.kt`
- `ui/theme/SpacingTokens.kt`
- `ui/theme/TypeTokens.kt`
- `ui/theme/ZhixingTheme.kt`

操作指引：

1. [x] 已从 `MainActivity.kt` 将 `ZhixingLightColors` 抽取到 `ui/theme/ColorTokens.kt`；颜色值保持不变；
2. [x] 已将首页常用留白和内容间距抽取到 `ui/theme/SpacingTokens.kt`；原有 dp 数值未改变；
3. [x] 已将首页两种既有圆角抽取到 `ui/theme/ShapeTokens.kt`；28.dp 与 18.dp 数值未改变；
4. [x] 已定义品牌标题、页面标题、正文、辅助文字、徽标与导航符号样式角色；
5. [x] 暂不绑定字体文件，沿用 Compose / Android 默认字体回退；不把 22.7 MB 的 OPPO Sans 完整文件打进 APK；
6. [x] 已建立 `ZhixingTheme`，统一暴露颜色、文字、形状与间距，并接入 Material 3 浅色主题。

剩余操作：安排一次构建、导航单测与 UI 验证。完成条件：外观没有意外变化；首页和导航测试通过；所有页面只从统一 Tokens 读取基础样式。

本次颜色、间距、形状、文字 Tokens 与统一主题入口的提交均有意跳过 CI，避免生成 APK；因此编译和测试状态保持“待验证”。

### 第 2 步：Glass Lab 静态实验页

**状态：静态页面代码已提交，构建与真机验收待进行。**

已完成：

1. [x] 新建独立实验页面，不覆盖主首页和四个主导航入口；
2. [x] 添加浅色渐变画布、彩色背景形状与半透明样本容器；
3. [x] 提供首页入口、页面内返回和 Android 系统返回键；
4. [x] 明确标注当前仅是静态透明叠层示意，不代表真实 Liquid Glass。

尚未实现：实时背景采样、模糊、折射、色散、动态高光和触摸形变。

完成条件：后续编译通过；真机可进入和退出实验页；主导航仍正常；窄屏滚动无裁切；不出现深色面板。

本次按要求跳过 CI，不生成 APK，以上状态仅代表代码已提交。

### 第 3 步：背景采样和模糊

**当前进度：GraphicsLayer 局部背景快照、面板区域裁切、10.dp 模糊 / 清晰对照及手动重新采样代码已提交；构建与真机验收待进行。**

已完成：

1. [x] 使用 `rememberGraphicsLayer()` 和 `drawWithContent` 录制实验背景 Composable 的实际绘制内容；
2. [x] 使用 `toImageBitmap()` 自动生成初始快照，并支持手动重新采样；
3. [x] 按面板在背景画布中的位置裁切快照，再放入玻璃面板；
4. [x] 支持 10.dp 模糊 / 清晰切换，文字与浅色叠层独立保持清晰；
5. [x] API 31 以下显示原始快照但关闭系统模糊。

技术边界：这是真实的局部 Composable 绘制快照，但它不会读取整个窗口、任意其他页面或任意兄弟组件，也不会随背景每帧自动刷新。后续如需动态 backdrop，需要另行设计可控的共享绘制树或平台渲染方案。AGSL 折射另作为后续独立实验，不应与快照采样能力混为一谈。

已补充裁切源区域纯函数和 JVM 单元测试，覆盖常规尺寸、极小尺寸与无效尺寸；但测试尚未执行。真机还需检查图像裁切坐标、圆角、滚动性能、截图内存、系统栏与设备温度；本轮跳过 CI，不生成 APK。

### 第 4 步：单通道 AGSL 折射

**目标：** 先实现一条可解释的背景位移，不追求复杂视觉堆叠。

操作：

1. 将 Shader 放在独立 glass 包；
2. 第一次只实现单通道坐标位移；
3. 折射仅作用于 Glass Lab 的单个样本；
4. API 33 以下提供简化替代材质；
5. 添加关闭开关，便于做有/无效果的对照。

完成条件：Shader 无崩溃、无明显边缘撕裂，低版本能降级，性能数据已记录。

### 第 5 步：边缘高光、色散和触摸

按小项拆分：先高光，再轻微色散，再按压反馈，最后拖动高光。每次只加一种效果，检查发热和掉帧。不要先做液体融合动画。

### 第 6 步：正式计算器界面（早期方案，已被 C0–C12 内核优先路线取代）

1. 该早期方案曾建议先定义表达式显示区、结果区、输入区和数学键盘的布局；此顺序不再是当前执行基准；
2. 当前应先依据 C0–C12 完成并验收数学 domain，再按 C12 接入主计算器最小页面；
3. 输入文档 / 专用键盘可按产品规划独立设计，但不得伪装尚未实现的计算引擎；
4. 只接入已有验收依据的算法能力；
5. parser、基础求值、科学函数逐项迁移；
6. 专门测试 `-2^2`、`(-2)^2` 和 `-(2^2)`；
7. 再迁移方程、不等式、分母零点和函数图像。

完成条件：数学行为与旧实现的已确认规范一致，关键边界用单元测试覆盖。不得为了视觉进度先接一个不可靠的计算内核。

### 第 7 步：工具模块（早期总览，按当前账本逐项核对）

工具应独立页面、独立测试、独立验收，不要把所有工具塞进一个页面。单位换算已接入原生工具页首版；其余工具当前状态以 [IMPLEMENTATION_STATUS.md](./IMPLEMENTATION_STATUS.md) 为准。

### 第 8 步：知行AI原生客户端

1. 先验证 Worker 的健康检查和真实返回结构；
2. 验证模型列表接口和错误状态；
3. 实现非流式聊天；
4. 实现 SSE 的分段、取消和异常中断；
5. 再加 Markdown / LaTeX；
6. 再加图片和文件；
7. 最后接入计算器上下文。

注意旧项目已发现 `calculator-ai` 的产品 ID 可能被 Worker 归一化成 `learning`，且历史表约束没有该 ID。接入前必须先设计后端和数据库迁移；不可仅在 App 请求里写一个字符串就认为已隔离成功。

### 第 9 步：账号、历史和安全

- 先画登录状态图；
- 再验证用户名登录 API；
- 使用 Keystore 保护会话凭据；
- 本地计算历史用 Room；
- 设置使用 DataStore；
- 云端消息按用户和产品身份隔离；
- 测试删除、登出、Token 过期、断网重试和重复提交。

严禁把管理员密钥、上游模型密钥或 Supabase service-role key 写进 Android 客户端。

## 8. 每一步如何验收

每次合并或提交前至少检查：

- [ ] 修改文件只有本步骤相关内容；
- [ ] 没有引入不必要的大型依赖；
- [ ] 没有深色主题或大面积深色块；
- [ ] 数学逻辑有对应单元测试；
- [ ] 页面在窄屏下不会横向溢出；
- [ ] 输入法弹出时输入框和底部按钮不被遮挡；
- [ ] 动画可取消并尊重系统减少动态效果设置；
- [ ] 未提交 API Key、Token、密码或签名文件；
- [ ] 构建和测试结果真实记录；
- [ ] `docs/IMPLEMENTATION_STATUS.md` 已同步更新。

### 每个步骤的状态写法

- **未开始：** 没有实现代码。
- **进行中：** 有未完成代码或依赖实验。
- **代码已提交，待验证：** 提交存在，但构建、测试或真机验证未全部完成。
- **已验收：** 代码、构建、自动测试和对应设备验证均完成。

## 9. 新对话接续时怎么做

接手本项目时按以下顺序：

1. 阅读 README，了解仓库入口和文档职责；
2. 打开 `docs/IMPLEMENTATION_STATUS.md`，这是唯一当前进度账本，以其中的“当前阶段 / 下一步”为准；
3. 打开 `docs/CALCULATOR_CORE_MIGRATION_PLAN.md`，确认数学阶段范围与依赖；
4. 按账本指向阅读对应专项设计 / 产品规划；
5. 检查 GitHub `main` 最新提交及最近一次 Android Build，不使用旧聊天 SHA 或历史快照作为现状；
6. 只选择账本列出的最靠前未完成步骤；
7. 修改后按计划执行针对性测试 / CI，并准确区分源码编译、设备测试与真机验收；
8. 更新 `IMPLEMENTATION_STATUS.md`，必要时更新专项规划的技术约束，不在其他文档复制当前进度。

如果聊天上下文或其他文档与仓库事实冲突，以当前 main 代码、对应 CI / 测试证据和唯一进度账本为准；若证据不完整，先标记待核实，不猜测。

### 文档增删与链接维护规则

- 普通功能提交不得顺手删除 `docs/` 下仍被引用的文件。
- 文档改名 / 删除时，必须在同一步更新 README、所有本地 Markdown 引用和相关专项文档。
- 外部仓库文件必须写明仓库归属，例如 `zhixing_ai:docs/...` 或 `calculator:ai-proxy/...`，或使用完整 GitHub URL；不得伪装成本仓库相对路径。
- 提交前运行 `python3 scripts/check_markdown_links.py`；GitHub Actions 也会自动执行本地链接检查。失败时先修复断链，不得删除校验步骤或把文档链接删除来规避检查。

## 10. 本手册创建时的历史基线（不代表当前 HEAD）

以下 SHA 和 Build 仅记录本手册创建时核对过的基线，**不能作为当前代码或构建版本**。接手时必须重新查询 GitHub `main`：

- 系统栏与输入法代码提交：`ba4eb6f8c8ed69f75641f3309694db6027ea28a8`
- Manifest 键盘窗口配置提交：`4fab50db2a64b9eb0a8736381bf44f92d363ed9d`
- 成功构建验证：Android Build #15 / `41206049511`
- APK 测试清单已合并到 main：`docs/APK_TEST_CHECKLIST.md`
- 文档与 APK 验收记录已继续提交；接手时仍应重新检查 main 最新 SHA。

以上 SHA 是核对时的参考点；后续开发必须重新检查 main 分支的最新 SHA。构建是否通过、APK 是否生成、真机是否启动，需要以对应的 Actions 运行记录和实际设备验证为准。

---

**接续入口：** 请以 [IMPLEMENTATION_STATUS.md](./IMPLEMENTATION_STATUS.md) 的唯一当前进度账本为准，按其中的“当前下一步”继续；数学阶段依赖以 [CALCULATOR_CORE_MIGRATION_PLAN.md](./CALCULATOR_CORE_MIGRATION_PLAN.md) 为准。本手册不再提供独立的一句话项目状态。


### Glass Lab 动态采样实验（2026-11-01）

**状态：代码已提交，编译与真机性能验收待进行。**

- 动态采样默认关闭，用户手动开启后背景形状轻微移动，局部快照最多每秒更新一次。
- Activity 发出 `ON_STOP` 时暂停采样；回到 `ON_START` 时允许继续。实验页被移出 Composition 时，`LaunchedEffect` 与组合级协程自动取消。
- 手动刷新和动态刷新共享互斥锁，避免同一图形层快照重叠执行。
- 页面显示当前快照次数及采样暂停状态。
- 快照只覆盖 Glass Lab 自己的背景子层，不采集其他页面、兄弟 Composable 或系统窗口；刷新频率约 1 Hz，属于离散快照。
- 本轮仅代码提交，跳过 CI，不生成 APK；尚未在真机上测量耗电、温度、内存或帧时间。

后续验收重点：连续运行 2–5 分钟、切换后台再返回、反复进出实验页、关闭动态采样、比较清晰与模糊状态，并观察快照是否与移动背景同步。


### Glass Lab AGSL 单通道折射实验（2026-11-01）

**状态：代码已提交，Android 编译与真机验收待进行。**

- API 33 及以上使用 Android `RuntimeShader`；Compose 通过 `ShaderBrush` 将 AGSL Shader 绘制进面板背景区域。
- Shader 输入来自 Glass Lab 自己的局部 GraphicsLayer 快照，使用 `BitmapShader` 采样，不读取系统窗口或其他页面。
- AGSL 只沿玻璃轮廓方向轻微位移采样坐标，RGB 通道共用相同坐标；没有色散、双边色差或彩虹边缘。
- 折射强度 0–8 px 可调，默认约 3.5 px；可单独关闭折射，并保留背景模糊开关。
- API 26–32 不调用 RuntimeShader；回退为快照与平台支持的模糊。
- Shader 编译或输入绑定失败时，面板退回普通快照绘制；运行时显示降级状态。
- 已编译 RuntimeShader 实例复用；快照更新时只替换 BitmapShader 输入，不每秒重建 AGSL 程序。
- 本轮跳过 CI，不生成 APK；Android 实际编译、Shader 编译和真机 GPU 性能尚未验证。

参考 Android 官方文档：RuntimeShader 要求 API 33+；Compose 支持通过 ShaderBrush 绘制 RuntimeShader。真机验证时重点看边缘是否自然、强度滑块是否产生连续变化、低版本是否无崩溃、采样更新时是否掉帧。



### Glass Lab 折射方向几何修正（2026-11-01）

在单通道折射原型基础上修正了非正方形面板的位移方向计算：

- 边缘强度继续由按宽、高分别归一化的坐标计算，因此折射强度区域仍随面板边界变化。
- 位移方向改用像素坐标中“当前像素指向面板中心”的单位向量，避免横纵缩放比例影响实际像素位移方向。
- 新增纯 Kotlin 数学镜像函数与 JVM 测试，覆盖中心零位移、内部静止区、非正方形面板方向、最大位移与非法输入。
- 该 Kotlin 函数仅用于独立验证公式，不参与 AGSL 实时渲染。
- 本轮跳过 CI、不生成 APK；JUnit、Android 编译、AGSL 运行与真机 GPU 性能仍未验证。


### Glass Lab 方向性边缘高光实验（2026-11-01）

- 在当前 RuntimeShader 内增加 rim 高光计算，继续复用同一背景 BitmapShader 输入与单通道折射采样，不创建第二个 Shader。
- 高光通过边缘距离带生成：上沿亮度最高，左缘次之，右缘和下沿保留极弱反射；边缘宽度与柔和过渡按 dp 转换成 px。
- 高光输出是白色轻混合，强度最大 0.46；独立开关与折射开关分离，关闭折射时仍可单独看高光。
- Compose 原有圆角裁切决定最终边缘形状。它不是精确的圆角法线光照模型，真机仍需检查角落效果及边缘均匀性。
- 低于 API 33 时不使用 RuntimeShader，按钮不可用，面板继续走快照 / 模糊路径。
- 新增 Kotlin 数学镜像与 JVM 测试，不代表 AGSL 编译或渲染已经通过设备验收。
- 本轮跳过 CI、不生成 APK；编译、JVM 测试、真机观感和 GPU 性能仍待验证。


### Glass Lab 微量 RGB 色散实验（2026-11-01）

- 在单一 AGSL RuntimeShader 中加入可选子像素 RGB 采样偏移，不新增 RuntimeShader 或 BitmapShader 输入。
- 使用同一背景快照采样源：红通道向径向外侧轻微偏移，蓝通道向相反方向偏移，绿通道保持当前折射采样位置。
- 色散受边缘 mask 控制，中心区域偏移为 0；最大偏移限制为 0.8 px，默认预设 0.25 px，开关默认关闭。
- 采样偏移由面板本地像素换算到源快照像素，使用 sourceSize / resolution 比例，保持截图缩放变化时的位移幅度稳定。AGSL 的 child shader 通过 eval() 读取，坐标为 Shader 的局部 Canvas 坐标；实现参考 Android RuntimeShader API 文档。
- 关闭色散时走单次背景 eval() 分支，避免不必要的三路颜色采样。
- 新增纯 Kotlin 偏移镜像函数和 JVM 测试；测试不能证明 RuntimeShader 语法、采样结果或手机 GPU 表现已验证。
- 本轮跳过 CI、不生成 APK；Android 编译、AGSL 编译、真机视觉与性能验收待后续进行。


### Glass Lab 指尖高光与按压反馈实验（2026-11-01）

- 只在 CapturedGlassPanel 样本上增加单指触摸追踪；以局部归一化坐标作为 Shader 输入，避免绑定到屏幕绝对坐标。
- 自定义指针监听仅观察按下、移动和抬起，不调用 consume()；设计目标是让外层纵向滚动仍保持工作。真机仍需验证手势竞争与取消路径。
- 同一 AGSL RuntimeShader 叠加半径约 68 dp 的柔和径向触摸光斑，强度通过 Compose 动画在按下和松开时渐入渐出。
- 按下时样本面板 scale 约 0.992，松开后以 180 ms 级动画恢复；无持续呼吸或循环动画。
- 触摸光斑与边缘高光、折射、色散的 uniforms 独立，触摸不会触发新的背景快照。
- 新增纯 Kotlin 高光衰减镜像与 5 项 JVM 测试；这些测试不验证 Compose PointerInput 的运行行为，也不验证 AGSL 编译或设备帧率。
- 本轮跳过 CI、不生成 APK；Android 编译、JUnit 和真机滚动/触摸验收仍待完成。


### Glass Lab 四档性能策略（2026-11-01）

| 档位 | 背景采样 | 模糊 | Shader | 触摸反馈 | 面板叠层 |
|---|---|---:|---|---|---|
| Premium | 前台最多 1 次 / 秒 | 10 dp（API 31+） | 折射 3.5 px + 边缘高光 | 开 | 0.48 |
| Standard | 进入时一次性采样 | 6 dp（API 31+） | 折射 1.8 px + 边缘高光 | 开 | 0.60 |
| Lite | 进入时一次性采样 | 关闭 | 关闭 | 关 | 0.78 |
| Off | 不采样，隐藏背景快照 | 关闭 | 关闭 | 关 | 0.96 |

- Premium 和 Standard 默认不启用 RGB 色散；用户可在实验页单独开启色散并调整强度。
- 设备 API 能力在解析预设时自动应用：RuntimeShader 要求 API 33；模糊能力按 API 31+ 判断。低版本不创建或调用对应图形能力。
- 手动更改某一项时，模式标题变成“自定义”；再次选中某个预设即可一次性恢复该档参数。
- Off 档不导出背景图层快照，降低无用图形处理；切换离开 Off 后会按需要重新生成首次快照。
- 档位只代表预设资源配置，不是设备性能检测或帧率承诺。必须在目标手机分别实测运行时间、帧率、发热和耗电后，才能决定正式产品默认档位。
- 本轮跳过 CI、不生成 APK；档位解析单测已添加但未执行，Android UI / Gradle 编译也待验证。


 
## 11. 早期实施记录（历史快照，2026-11-06 起）

本节保留当时的玻璃主壳 / 数学内核实施记录和阶段快照。这里的“当前阶段判断”“下一小步”以及旧构建结论均仅对各自记录日期有效；不得作为当前任务来源。实际状态以 `IMPLEMENTATION_STATUS.md` 为准。

### 当时阶段判断（历史快照）

- 原生 App 目前是 Kotlin + Jetpack Compose，只有 `:app` 一个 Gradle 模块。
- 首页四个 Tab 仍是导航占位，不代表计算、AI、工具、历史已迁移。
- 材质设置页已完成浅色分组重设计，液态玻璃组件已接入。
- PR #88 仍未合并，包含滑块连续跟手、开关长按滚动仲裁、按压 / 释放竞态修复、速度采样优化和 120Hz 窗口刷新率偏好。
- 最新仪器测试失败属于云端模拟器 ADB device offline / no compatible devices，不能据此判断手势断言通过，也不能声称真机 120fps 已验证。

### 下一阶段：计算器原生核心

详细计划：[CALCULATOR_CORE_MIGRATION_PLAN.md](./CALCULATOR_CORE_MIGRATION_PLAN.md)。

**第一项任务 C0.1：** 建立旧计算器表达式、方程和不等式黄金样例。只整理样例与测试接口，不写 parser、不做 UI，也不修改旧 calculator 仓库。

完成 C0 后的顺序是：Tokenizer → AST / 递归下降解析器 → 常数表达式求值 → 多项式 / 有理函数 → 方程 → 不等式 → 函数工具 → 单位换算 → 化学工具 → 本地历史 → 原生计算页接入。

### 继续开发前的边界

1. PR #88 的材质 / 120Hz 工作单独收尾，不与计算器算法迁移混成一个 PR。
2. 数学内核先做纯 Kotlin domain，不能依赖 Compose、Android View 或 WebView。
3. 每个 C 小步至少有对应 JUnit；构建通过后再继续下一项。
4. 旧仓库只作为参考和测试基线，不在本阶段修改其生产页面。
5. 先保证计算正确和错误边界，再做按键动效与玻璃层，不用 UI 遮掩计算功能缺失。


### 12. 2026-11-06：一级导航修订

用户已确定一级导航为 **计算 / 知行 AI / 工具 / 我的**。原「历史」不再作为一级 Tab，历史记录和设置统一放进「我的」。导航图标采用圆润、带填色的 Apple 风格面性设计，不再使用默认空心线稿；底部导航背景采用适度模糊的浮动液态玻璃 Dock，允许页面背景透出；进入历史、材质等二级页面时使用淡入、轻微位移和缩放转场。

上述导航与「我的」页面已在主分支落地：MainActivity.kt 接入 MyScreen、历史 / 材质二级页面和 AnimatedContent 转场；导航 Dock 使用 Backdrop 玻璃组件。当前仍需目标真机验收玻璃采样、遮挡、安全区、图标视觉平衡与切页连续性。详细视觉基准见 [CALCULATOR_NATIVE_UI_DESIGN.md](./CALCULATOR_NATIVE_UI_DESIGN.md) 第 9–11 节。


### 11.1 C4.2.3 有理函数求值首步（2026-11-08）

已提交单点求值入口 `RationalFunctionArithmetic.evaluate(function, x)`：先检查全部原始定义域限制，再用 Horner 求值分子与分母，拒绝非有限输入 / 中间值 / 最终商，并保留 `x/x` 在零点的原式定义域空洞。新增测试覆盖普通值、继承限制、零次幂、非有限输入和溢出。该提交仍需 GitHub Actions 验证；CI 只编译 androidTest 源码，不等于启动模拟器或真机验收。

### 11.2 C4.2.3 精确零点判定验收（2026-11-08）

`PolynomialArithmetic.isExactlyZeroAt` 使用 BigInteger 精确处理有限 Double 的二进制有理数，避免 epsilon 误判，也避免 Double Horner 消去误差把非零多项式值错误判为零。Build #379（Run ID `42454420363`）成功，JUnit、androidTest 源码编译、Debug APK 组装与 Artifact 上传均通过；未运行模拟器 / 真机。下一小步是区分分母真实为零与 Double 求值舍入为零。

### 11.3 C4.2.3 分母精度损失分类验收（2026-11-08）

新增 `NUMERIC_PRECISION_LOSS`：分母 Double Horner 结果为零、但 BigInteger 精确二进制求值证明其非零时，返回数值精度错误。测试覆盖 `x²` 在 `1e-200` 处下溢以及高消去多项式。Build #381（Run ID `42454900909`）成功，资源检查、JUnit、androidTest 源码编译、Debug APK 组装和 Artifact 上传全部通过；未运行模拟器 / 真机。C4.2.3 的定义域、精确零点、分子 / 分母精度保护、非有限与溢出边界均已完成 CI 验收（Build #372 / #379 / #381 / #383）；设备端验收仍未执行。C4.3.1 的一次根首步已通过 Build #388（Run ID `42456084109`），下一步处理二次多项式实根。


### 11.4 C4.2.3 分子精度损失保护（2026-11-08）

已在 `RationalFunctionArithmetic.evaluate` 中补充分子数值精度检查：当分子 Double Horner 结果为 `0.0`，但 `PolynomialArithmetic.isExactlyZeroAt` 证明精确二进制值非零时，返回 `NUMERIC_PRECISION_LOSS`；真正精确为零的分子仍返回数值 0。测试覆盖 `x²` 在 `1e-200` 处下溢、高消去多项式以及真正零分子。

代码提交 `924f4958c2132b09ff016938ba4070c099c18a52`。Android Build #383（Run ID `42455402733`）已完整成功：JUnit、androidTest 源码编译、Debug APK 组装与 Artifact 上传通过；Artifact ID `13607311903`，12,421,616 bytes。该步已通过 CI，但未执行模拟器 / 真机测试。C4.2.3 已完成 CI 整体验收；当前进入 C4.3.1 / C4.3.2，设备端测试仍待单独执行。


### 11.5 C4.3.1 零 / 常数 / 一次多项式实根（2026-11-08）

已新增 `PolynomialRootsResult` 根集模型，并在 `PolynomialArithmetic.solveRealRoots` 中支持零多项式（全体实数）、非零常数（无实根）和一次多项式。有限根携带归一化残差；根溢出返回 `NON_FINITE_RESULT`，非零根下溢或残差检查失败返回 `NUMERIC_PRECISION_LOSS`；二次及以上目前返回 `UnsupportedDegree`。

首版提交 `860429b699492d0471cf4ac5deb53e7906b0440c` 在 Build #387 中暴露出新错误码漏加 exhaustive `when` 映射，已在 `c6f59062cd89765d4affa3fa4dd1952ffed8c332` 修复。Build #388（Run ID `42456084109`）完整成功；Artifact ID `13606854310`，12,423,470 bytes。未执行模拟器 / 真机测试。二次多项式实根已由后续 C4.3.2 完成，详见 11.6。

### 11.6 C4.3.2 二次多项式实根（2026-11-09）

已在 `PolynomialArithmetic.solveRealRoots` 中扩展二次实根求解，复用现有 `PolynomialRootsResult` / `PolynomialError` 类型模型。判别式符号由 BigInteger 精确二进制有理数计算，不使用 epsilon；中间值使用二进制缩放表示，正判别式采用稳定 q 公式，根由 `q/a` 与 `c/q` 得到；重根只返回一个根，无实根返回 `NoRealRoots`。每个有限根均检查精确归一化残差；溢出返回 `NON_FINITE_RESULT`，下溢 / 精度不足返回 `NUMERIC_PRECISION_LOSS`。

JUnit 覆盖两个不同实根、`x²-1e16x+1` 稳定小根、重根、无实根、判别式近抵消正负两侧、根溢出 / 下溢和三次输入仍不支持。首版提交 `9a955bd2b3b61fb9fdc4980b14ebf9abd6ceb886` 的 Build #390（Run ID `42544038191`）因重复声明 `ROOT_RESIDUAL_TOLERANCE` / `rootsFailure` 失败；读取日志后在 `9db9d21c9506b401959654bc6ecefc3ec7c043ff` 删除重复定义并复用原有辅助函数。没有删减有效断言。Build #391（Run ID `42544184281`）完整成功，Artifact ID `13642063693`，12,428,103 bytes，SHA-256 `e3708be725e4f8adced35b6c09801c4e150a3ce686dba559111242440510cc3f`。

本步已通过源码提交、CI / JUnit、androidTest 源码编译、Debug APK 组装与 Artifact 上传；未启动模拟器，也未进行真机验收。下一阶段 C5 方程求解，先建立方程结果模型与常数 / 一次方程基础测试。

### 11.7 C5.1 常数 / 一次多项式方程（2026-11-13）

已增加 `PolynomialEquation(left, right)` 与 `EquationSolutionResult`，并实现 `PolynomialEquationSolver.solve`。求解器内部先计算左侧减右侧，再把零多项式映射为恒等式、非零常数映射为无解、一次式复用已验证根引擎；有限解保留归一化残差。当前明确只支持到一次，二次及以上返回 `UnsupportedDegree`；分式方程的原始定义域限制与增根剔除留到 C5.4。

提交 `9fe617a3ad1283341bde78b80d56fb775c2615bf` 的 Build #393（Run ID `43394051873`）完整成功：JUnit、androidTest 源码编译、Debug APK 组装和 Artifact 上传通过。Artifact ID `14022361217`，12,434,313 bytes，SHA-256 `322d8591154a23e71bbb9b62a7d8a6ffd71cd888a503224c81ff5805b6fe3d84`。未执行模拟器 / 真机测试。下一步 C5.2 为二次方程层接入。


### 11.8 C5.2 二次多项式方程（2026-11-13）

已把 `PolynomialEquationSolver` 的支持次数扩展到二次，直接复用 C4.3.2 `PolynomialArithmetic.solveRealRoots`。方程层回归覆盖两个不同实根、重根、无实根、`x²-10¹⁶x+1=0` 的稳定小根、底层数值错误码透传，并确认三次仍返回 `UnsupportedDegree(3)`。

Build #395（Run ID `43394483739`）暴露旧 C5.1 测试仍要求二次不支持；修正提交 `3123bc6cf72c9a93f2933df894dd8dfe1ac7a29e` 把旧断言收窄为三次暂缓。Build #396（Run ID `43394734621`）完整成功，JUnit、androidTest 源码编译、Debug APK 组装和 Artifact 上传通过；Artifact ID `14022780460`，12,434,313 bytes。未执行模拟器 / 真机测试。下一步 C5.3 为三次方程。


### 11.9 C5.3 三次多项式方程与 C5.4 分式方程（2026-11-13）

三次多项式方程已在 `PolynomialArithmetic.solveRealRoots` 与 `PolynomialEquationSolver` 中开放。求根分支以精确二进制判别式分类，缩放 Cardano 处理一个实根，三角函数分支处理三个不同实根，精确系数关系识别二重根 / 三重根；最终结果经过可表示性、根区分与归一化残差检查。方程层当前最高支持三次，四次及以上明确暂缓。

分式方程使用新 `RationalEquation` / `RationalEquationSolver`。左右有理函数相减时继承双方所有原始定义域限制；求出候选根后，逐一使用 BigInteger 精确二进制零点判断排除原式分母为零的点。恒等式不会被误报成无条件的全体实数，而是携带定义域限制返回。

源码提交 `933ba61f47ae4f40a138ff653ba4428f9e0b12f4`；首轮 Build #399 发现的唯一失败是旧测试仍断言三次不支持，修正提交 `e51fd565b8333e06aae8f88215ae9dca1f9bc5cb` 只更新为四次边界。Build #400（Run ID `43397103889`）全部 JUnit、androidTest 源码编译、Debug APK 组装与 Artifact 上传成功；Artifact ID `14022809017`，12,440,699 bytes。未执行模拟器 / 真机仪器测试。

接续顺序：C5.5 绝对值方程、C5.6 根式方程、C5.7 指数 / 对数方程。后续步骤保持小步推进，单测 / 代码检查不强制伴随 APK 构建。


### 11.10 C5.5 线性内部绝对值方程（2026-11-13）

新增 `AbsoluteValueEquation` / `AbsoluteValueEquationSolver`，求解范围限定为 `|ax+b|=c`：内部为常数或一次多项式，右侧为有限常数。负目标直接无解；常数内部表达式分类恒等式 / 矛盾式；一次内部表达式拆分成两条一次方程求解。零目标只计算一支，避免重复根。测试覆盖两根、零目标单根、负目标、常数恒等 / 无解、二次内部式暂缓及 NaN 输入。

提交 `4d26a8d8b2d5e0c37454272bcf8af65cdf980cb1`；Android Build #401（Run ID `43398026099`）完整成功，资源检查、JUnit、androidTest 源码编译、Debug APK 组装和 Artifact 上传均通过；Artifact ID `14023737491`，12,443,101 bytes。未执行模拟器 / 真机仪器测试。变量右侧、多重 / 嵌套绝对值及高次内部式尚未实现。

下一步为 C5.6 根式方程，再处理 C5.7 指数 / 对数方程。


### 11.11 C5.6 平方根方程（2026-11-13）

新增 `RadicalEquation` / `RadicalEquationSolver`，当前支持 `√P(x)=Q(x)`，其中 P 最多二次、Q 最多一次。求解器先平方得到候选多项式 P−Q²，但不会直接把平方后的根作为答案；每个候选根都通过精确二进制有理数符号计算检查被开方式 P 与右侧 Q 均非负，再计算原根式并检查归一化残差。`P−Q²` 为零多项式时，结果会返回 `AllRealNumbersOnDomain` 和非负条件列表，例如 `√(x²)=x` 保留 `x≥0` 条件。

测试覆盖平方增根、负右侧候选、原式代回、受限恒等式、边界根、全体实数恒等式、次数暂缓与平方溢出。提交 `9cc09a1e049ba9bb177aefb429adcd83127e872e`；Build #402（Run ID `43398997674`）完整成功，资源检查、JUnit、androidTest 源码编译、Debug APK 组装和 Artifact 上传均通过；Artifact ID `14023194525`，12,448,771 bytes。未执行模拟器 / 真机仪器测试。立方根、多重 / 嵌套根式和高次结构仍未支持。

下一步为 C5.7 指数 / 对数方程。


### 11.12 C5.7 受限指数与对数方程（2026-11-13）

本步新增 `ExponentialLogarithmicEquation` / `ExponentialLogarithmicEquationSolver`，当前支持四种形式：`a^P(x)=c`、`a^P(x)=b^Q(x)`、`log_a(P(x))=c`、同底 `log_a(P(x))=log_a(Q(x))`。所有变量指数 / 真数均限定为常数或一次多项式；对数底数必须大于零且不等于 1，所有真数必须严格大于零。指数式底数必须大于零，指数式等于常数时右侧必须为正。

求解使用自然对数换底后得到线性候选方程。有限候选根会回代检查原指数 / 对数式；同底对数逐个精确判断两侧真数的符号。常数对数目标的真数若超出 Double 正数范围，或过于接近 1 以至于无法区分，则返回类型化数值精度错误。对数恒等式保留严格正值条件；指数恒等式要求结构上可证明，近似系数相等而无法证明的情况不会直接报告全体实数。

测试覆盖常底指数式、不同底换底、底数小于 / 等于 1、常数指数恒等 / 矛盾、对数等于常数、同底对数、真数零点剔除、严格正值域保留、非法底数、目标真数溢出与近 1 精度边界、高次结构暂缓，共 22 个测试场景。

功能提交 `88a9d18f8603d0388223e2196d0b8189b53e9692`；Build #403（Run ID `43400220986`）完整 success，JUnit、androidTest 源码编译、Debug APK 组装、Artifact 上传和 Actions 清理均通过，Artifact ID `14023699329`，12,465,463 bytes。未执行模拟器 / 真机仪器测试。

下一阶段进入 C6：一至三次多项式不等式、分式不等式、符号区间、端点开闭与原式定义域边界。


### 11.13 C6.1 一至三次多项式不等式（2026-11-13）

新增纯 Kotlin `PolynomialInequality` / `PolynomialInequalitySolver`，把 `P(x)<0`、`P(x)≤0`、`P(x)>0`、`P(x)≥0` 转为实数轴上的符号区间解集，最高支持三次多项式。

求解器复用现有一次至三次实根引擎确定边界；相邻有限根之间取溢出安全的中点，使用 `PolynomialArithmetic.signAt` 精确判断符号；两端无界区间根据首项系数符号和次数奇偶确定。因此不能简单按根的个数轮流变号，二重根等偶数重根两侧仍可保持同号。严格不等式不含零点，非严格不等式含零点；结果按照端点是否闭合决定是否合并相邻区间。若浮点分辨率不足以在根之间找到可靠采样点，返回 `NUMERIC_PRECISION_LOSS`。

JUnit 新增 14 个场景，覆盖一次端点、二次两外区间 / 中间区间、无实根恒正、双根不变号与单点解、三次三个简单根、三次双根 + 单根、三重根、常数 / 零多项式及四次暂缓。实现提交 `f23400eea148776895f7fccfac0c5c262e46ab29`；Android Build #404（Run ID `43401527163`）完整 success：JUnit、androidTest 源码编译、Debug APK 组装、Artifact 上传及 Actions 清理全部通过，Artifact ID `14025750621`，12,472,155 bytes。未执行模拟器 / 真机仪器测试。当前尚未处理分式不等式及原式分母限制。

下一步 C7 函数工具内核：从坐标点集模型、输入校验和一次 / 二次函数拟合开始，之后再扩展三次 / 反比例拟合与图像采样。


### 11.14 C6.2 分式不等式（2026-11-13）

新增纯 Kotlin `RationalFunctionInequality` / `RationalFunctionInequalitySolver`。输入复用已有 `RationalFunction`，不等式为有理式与 0 的 `<`、`≤`、`>`、`≥` 比较。当前分子、分母及所有原式定义域限制的次数均不超过三次；更高次数明确暂缓。

求解器分别收集分子零点、分母零点和 `domainRestrictions` 的全部实根，形成统一实数轴分割。区间内按 `sign(N) * sign(D)` 判断符号，避免构造乘积多项式造成次数增加；无界区间根据次数奇偶与首项符号确定。分子零点仅在非严格比较且原式定义域允许时可取；当前分母零点、所有继承限制零点和除法时引入的限制零点始终排除。即使代数上可约分，空洞也作为开端点保留。

测试覆盖倒数正负半轴、分子零点开闭、分母零点排除、`(x²−1)/(x−1)`、`x/x`、分母二重根、继承定义域限制、除法新增限制、零分子、常数分式、无理公共零点 `±√2`、相邻根精度损失和四次边界，共 18 个测试方法。实现提交 `fd9c6ef1bf9266dd5ac7be3e86a18a1825cde60e`；Build #405（Run ID `43403410088`）完整 success：JUnit、androidTest 源码编译、Debug APK 组装、Artifact 上传和 Actions 清理均通过；Artifact ID `14026112216`，12,478,669 bytes。未执行模拟器 / 真机仪器测试。

C7.1–C7.5 坐标点校验与一次 / 二次 / 三次 / 反比例拟合已完成；下一步 C7.6 统一定义域与安全图像采样。


### 11.15 C7.1 坐标点模型与输入校验（2026-11-13）

C7 函数工具内核已开始。新增纯 Kotlin `CoordinatePoint(x, y)` 和 `CoordinatePointSet`，点集在创建时复制输入，并以不可修改列表暴露，避免调用方在通过校验后更改数据。`CoordinatePointSetValidator` 按确定顺序检查：最少点数参数必须大于零、输入不能为空、所有 x/y 必须为有限 Double、所有点的 x 必须互异、最后检查点数是否达到当前拟合器要求。

重复横坐标按精确 Double 相等判定；`-0.0` 和 `0.0` 视为同一个 x，临近但不相等的 x 不会被误合并。重复 x 必须拒绝，因为本阶段目标是 `y=f(x)` 的函数拟合；多个不同 x 对应相同 y 仍是合法数据。校验结果会指出非有限值位于第几个点及 x/y 轴，或指出重复 x 的首个与重复点索引。最小点数由调用者提供，为下一步一次函数 / 二次函数拟合保留扩展空间。

新增 11 个 JUnit 方法。Android Build #406（Run ID `43404794011`）已完整通过：资源检查、全部 JVM 单元测试、androidTest Kotlin 源码编译、Debug APK 组装、Artifact 上传和 Actions 清理；Artifact ID `14027365163`，12,485,602 bytes。未执行模拟器 / 真机仪器测试，也尚未实现拟合或图像采样。

C7.2 一次函数拟合已完成并通过 Build #409；C7.3 二次函数拟合已通过 Build #412；C7.4 三次函数拟合已通过 Build #414；C7.5 反比例拟合已通过 Build #415。


### 11.16 C7.2 一次函数拟合（2026-11-13）

新增纯 Kotlin `LinearFunction` / `LinearFunctionFitter`。模型以斜率与截距表示 `y=mx+b`。两个横坐标不同的点唯一确定一条插值直线；输入达到三个或更多点时，采用普通最小二乘，使所有点的纵向残差平方和最小。

拟合器先复用 C7.1 点集校验，要求至少两个有限点且横坐标唯一；`fit(List)` 与 `fit(CoordinatePointSet)` 对空输入、点数不足、重复 x 的结果一致。算法将 x、y 分别按最大绝对值缩放到安全范围，再用 Welford 在线中心矩方法累积方差 / 协方差，避免直接累加原始大数。恢复原始尺度时用 `BigDecimal` 中间值，避免仅仅因为先计算比例而产生临时溢出。不同坐标归一化后碰撞、横坐标方差不可分辨、系数下溢返回 `NUMERIC_PRECISION_LOSS`；斜率或截距真正超出 Double 表示范围返回 `NON_FINITE_RESULT`，不把错误系数当成功结果。

新增 13 个 JUnit 方法，覆盖两点插值、多点共线、带噪最小二乘、水平线、零函数、负坐标、乱序输入、空列表 / 空点集、点数不足、重复 x、极端对称坐标、相邻可表示坐标、归一化碰撞与斜率溢出。首次 Build #407 暴露 1 项错误分类断言，按日志区分溢出与精度下溢后 Build #408 完整通过；空点集语义统一后，最终 Build #409（Run ID `43410045585`）完整 success：全部 JUnit、androidTest Kotlin 源码编译、Debug APK 组装、Artifact 上传及 Actions 清理通过。Artifact ID `14029077035`，12,491,526 bytes。未执行模拟器 / 真机仪器测试。

下一步 C7.3：二次函数拟合。先区分三点插值与多点最小二乘，并重点处理 x 分布退化、矩阵条件数与数值精度。


### 11.17 C7.3 二次函数拟合（2026-11-13）

新增纯 Kotlin `QuadraticFunction` / `QuadraticFunctionFitter`，输出 `y=ax²+bx+c`。继续复用 C7.1 坐标点校验，至少需要三个有限点且横坐标互异；三点决定唯一插值函数，四点及以上采用普通最小二乘。

算法将横坐标缩放、中心化到安全范围，纵坐标同步归一化，构造 `[t²,t,1]` 设计矩阵，并用列主元 Householder QR 求解，不构造正规方程。列主元和相对秩阈值识别退化点集；恢复原始 a/b/c 时使用 BigDecimal DECIMAL128，区分精度损失和真正系数溢出。极端 x 尺度下增加精确共线性识别，并用精确截距分子再除以 Δx，避免极大坐标相消丢失低位。

新增 15 个 JUnit 测试方法，覆盖三点插值、多点共线 / 精确二次 / 带噪 OLS、负坐标与乱序输入、零 / 常值函数、输入边界、归一化精度和系数溢出。Build #411 暴露一项极端对称数据截距断言失败，按日志修复后最终提交 `e073b6ef750df72b2831e0cdd24459c17476129f`；Build #412（Run ID `43411748705`）完整成功：资源检查、全部 JUnit、androidTest Kotlin 源码编译、Debug APK 组装、Artifact 上传和 Actions 清理均通过。Artifact ID `14029827428`，12,503,320 bytes。未执行模拟器 / 真机仪器测试，androidTest 仅源码编译。

下一步 C7.4 三次函数拟合，仍先在纯 Kotlin domain 内实现，不接函数图像 UI。


### 11.18 C7.4 三次函数拟合（2026-11-13）

新增纯 Kotlin `CubicFunction` / `CubicFunctionFitter`，拟合 `y=ax³+bx²+cx+d`。四个不同横坐标的点确定唯一插值三次函数；五个及以上的点采用普通最小二乘。复用 C7.1 点集校验，要求至少四个有限点且 x 唯一。

算法将 x 归一化、中心化到安全范围，并构造 `[t³,t²,t,1]` 设计矩阵；使用四列列主元 Householder QR 分解，避免正规方程放大条件数。恢复原始系数时使用 BigDecimal 中间值，分别检查系数溢出和下溢。对于极大 / 极小横坐标，额外以精确 BigDecimal Lagrange 形式检查是否严格属于二次或更低次曲线，避免把精确直线或二次函数拟合成虚假三次项。

新增 17 个 JUnit 方法，覆盖四点插值、多点精确三次、带噪 OLS、线性 / 二次退化、常值 / 零函数、无效坐标、点数不足、重复 x、极端坐标与系数范围。首次 Build #413 只有一项测试期望的坐标轴写错，修正为 y 轴后 Build #414（Run ID `43413083875`）完整成功：全部 JUnit、androidTest Kotlin 源码编译、Debug APK 组装、Artifact 上传和 Actions 清理均通过，Artifact ID `14030506504`，12,510,326 bytes。未执行模拟器 / 真机仪器测试。

下一步 C7.5 反比例函数拟合，继续保持纯 Kotlin domain 与 Compose 页面分离。


### 11.19 C7.5 反比例函数拟合（2026-11-13）

C7.5 新增纯 Kotlin `InverseProportionFunction`、`InverseProportionFunctionFitResult`、`InverseProportionFitInputError` 与 `InverseProportionFunctionFitter`，拟合目标为 `y=k/x`。至少一个有效点即可拟合；单点唯一确定 `k=x·y`，两点及以上按普通最小二乘最小化纵向残差平方和 `Σ(yi-k/xi)²`。

- 点集输入继续复用 C7.1 `CoordinatePointSetValidator`，要求有限坐标与唯一 x；拟合器对 List 和 CoordinatePointSet 两种入口使用一致校验，并在点集入口再次检查快照。
- x=0（含正负零）不属于反比例函数定义域。拟合器返回独立的 `InverseProportionFitInputError.ZeroXCoordinate`，携带点索引与原始 x；没有把这一规则塞进通用 Validator，避免误伤多项式函数拟合。
- 数值算法取最小绝对横坐标作为 x 尺度，最大绝对纵坐标作为 y 尺度，构造有界归一化变量 `u=sX/x`、`v=y/sY`，求解 `q=Σ(uv)/Σ(u²)`，再用 `k=sX·sY·q` 恢复系数。分子与分母使用补偿求和，最终尺度恢复使用 BigDecimal DECIMAL128。
- 若倒数横坐标或纵坐标归一化发生下溢 / 碰撞，返回 `NUMERIC_PRECISION_LOSS`；系数真实超出 Double 范围返回 `NON_FINITE_RESULT`，非零系数下溢则返回精度损失。所有 y 均为零时直接得到合法的零反比例函数，但 x=0 仍先被拒绝。
- 新增 16 个 JUnit 测试方法，覆盖单点定参、负 x 符号、精确多点、带噪 OLS、乱序与正负坐标、零函数、x=0（List / PointSet）、空输入、重复 x、非有限坐标、倒数 / y 归一化下溢、系数溢出 / 下溢和极端但可表示的系数。
- 功能提交：`361e7f3389931acddb775db830dc085b10a85000`。
Android Build #415（Run ID `43414570879`）完整 success：资源检查、全部 JUnit、`:app:compileDebugAndroidTestKotlin`、`:app:assembleDebug`、Artifact 上传及 Actions 清理全部通过。Artifact `zhixingapp-debug`，ID `14031401965`，12,517,040 bytes；Artifact ZIP SHA-256：`81c1712ed567052f0e4fdcbd6145c6ce3a52af7e47e200554e10dbe479102055`。没有执行模拟器 / 真机仪器测试；Instrumentation 测试仅完成 Kotlin 源码编译，不能作为设备端运行验收。

**下一步：** C8 单位换算纯 Kotlin 内核；C7 的函数拟合、定义域与安全采样数据层已完成，但函数表达式解析、Compose 图表和交互缩放仍未开始。


### 11.20 C7.6 统一函数定义域与安全图像采样（2026-11-13）

C7.6 新增 `FittedFunction` 统一封装一次、二次、三次与反比例函数；`FunctionDomainResolver` 将多项式函数定义域统一为全体实数，将反比例函数定义域统一为 `R\\{0}`。`FunctionEvaluator` 先检查 x 是否有限、再检查定义域与系数有限性，使用 Horner 形式计算多项式，并对非有限结果返回类型化错误。

### 安全采样规则

- `FunctionGraphSampler` 接收有限且严格递增的 x 范围，以及每个连续定义域分段的采样数；每段至少 2 点、最多 512 点，最多 16 段、总样本数不超过 2,048。
- 先用统一定义域中的排除点切分 x 范围。每个连续区间输出独立的 `FunctionGraphSegment` 折线点列；反比例函数跨过 x=0 时返回左右两段，绝不将两侧点列合并成一条折线。
- 对开区间端点按该段采样间距留出安全内缩量，不在 x=0 或紧贴渐近线的位置求值；只在 x=0 为范围端点时生成对应的一侧分段。
- x 范围插值采用加权插值 `start·(1-t)+end·t`，不直接计算可能溢出的 `end-start`，因此可安全处理 `[-Double.MAX_VALUE, Double.MAX_VALUE]` 一类有限端点。
- 如果连续采样横坐标因 Double 精度而重复 / 倒退、开端点内缩后无可表示区间，或函数采样值溢出，则返回 `NUMERIC_PRECISION_LOSS` / `NON_FINITE_FUNCTION_VALUE` 等类型化结果；不输出部分错误曲线。
- 本步只交付 domain 模型、求值与采样数据，不接函数表达式解析、Compose 图表、坐标轴绘制、自适应像素采样或交互缩放。

### JUnit 与 CI

- 新增 18 个 JUnit 测试方法：8 个求值测试覆盖四种函数类型、非有限 x、反比例零点、非有限系数与多项式溢出；10 个采样测试覆盖连续多项式分段、x=0 左右断开、范围端点位于零、远离零时不误分段、非法范围、采样数边界、相邻 Double 精度不足、极端异号边界与函数值溢出。
- 功能提交：`668a7e55a2400e46f6bb217d1e389b239bdcec97`。
- Android Build #416（Run ID `43415412088`）完整 success：资源完整性检查、全部 JUnit、`:app:compileDebugAndroidTestKotlin`、`:app:assembleDebug`、Artifact 上传及 Actions 清理全部通过；主 Gradle 步骤 `BUILD SUCCESSFUL in 52s`。
- Artifact：`zhixingapp-debug`，ID `14031292575`，12,528,905 bytes；Artifact ZIP SHA-256：`7a73dcb404d7c9511c842c2b1c0159602432fb9698c354e48f0be06c0d9054f7`。
- 未执行模拟器 / 真机仪器测试；androidTest 仅完成 Kotlin 源码编译。函数图表 UI 与真机视觉 / 性能仍未验收。

**下一步：** C8 单位换算纯 Kotlin 内核，按单位定义、维度校验、换算规则和温度偏移等小步推进。C7 的拟合、定义域和安全采样数据层已完成，但仍未接入 Compose 图表界面。


### 11.21 C8.1 单位类别与物理量纲目录（2026-11-13）

C8.1 新增纯 Kotlin `UnitDimension`、`UnitCategory`、`UnitConversionKind` 与 `UnitCategoryCatalog`，先建立旧版单位换算九类的稳定目录和量纲基础，尚未加入具体单位条目或数值换算。

- 维度采用整数指数向量：长度 L、质量 M、时间 T、热力学温度 Θ、数据量 D、角度 A。面积为 L²、体积为 L³、速度为 L·T⁻¹；数据存储和角度各自有显式维度，避免误与普通数值 / 物理量混用。
- 保留旧版类别 ID 和顺序：`length`、`area`、`volume`、`mass`、`temp`、`speed`、`time`、`data`、`angle`。目录通过不可修改列表暴露，按 ID 查找不做大小写模糊匹配。
- 类别是否可换算由量纲向量相等判断，不以显示名称或类别相近作为依据。
- 温度类别标记为 `AFFINE`，其他八类为 `LINEAR`。这一步只标明转换语义，不实现摄氏 / 华氏 / 开尔文的偏移公式；温度转换将在独立小步实现，不能套用普通比例系数。
- 新增 7 个 JUnit 测试方法，覆盖九类目录顺序、唯一 ID / 名称、旧 ID 查找、基础 / 派生量纲、兼容性、温度仿射标记和目录不可变性。
- 功能提交：`736f308436868e929625ba5428aa6a97abe36dd7`。
- Android Build #417（Run ID `43416648667`）完整 success：资源完整性检查、全部 JUnit、`:app:compileDebugAndroidTestKotlin`、`:app:assembleDebug`、Artifact 上传及 Actions 清理全部通过；主 Gradle 步骤 `BUILD SUCCESSFUL in 1m 6s`。
- Artifact：`zhixingapp-debug`，ID `14031703877`，12,536,513 bytes；Artifact ZIP SHA-256：`d0d92b5af941ef73601fc1d9e98d5474ecf0c91af82e8e1a1e2c290c451c5c1c`。
- 未执行模拟器 / 真机仪器测试；androidTest 仅完成 Kotlin 源码编译。本步没有实现实际单位条目、转换数值、输入解析或 Compose 界面。

**下一步：** C8.2 先实现长度 / 面积 / 体积单位表和线性转换基准；温度仿射转换另立步骤，勿混入统一乘法换算函数。


### 11.22 C8.2 长度、面积与体积单位定义（2026-11-13）

C8.2 已将旧计算器长度、面积、体积的具体单位定义迁入新 App 纯 Kotlin domain 层。三类分别包含 15、11、10 个单位，共 36 项；以 m、m²、m³ 为基准保存线性比例因子，保留旧单位 ID、显示标签、顺序与默认单位选择。

目录校验比例因子必须有限且大于零，拒绝空标识、重复 ID、无效默认单位，并禁止把温度等 `AFFINE` 类别混入纯比例模型。类别及条目列表对外不可修改，查找受类别约束。

新增 9 个 JUnit 测试方法逐项核对全部历史因子及目录不变量。功能提交：`2740027e666dc7725f1850d822d42c13a580adcf`。
- Android Build #418（Run ID `43424886269`）完整 CI success：资源检查、全部 JUnit、`:app:compileDebugAndroidTestKotlin`、`:app:assembleDebug`、Artifact 上传与 Actions 清理全部通过；主 Gradle 步骤 `BUILD SUCCESSFUL in 42s`。Artifact `zhixingapp-debug`，ID `14036736039`，12,540,001 bytes；Artifact ZIP SHA-256：`66f9803e6636dd1c88c2b5d18e4b32567522996f25969705270bffc70f5e08c3`。未执行模拟器 / 真机仪器测试；androidTest 仅完成 Kotlin 源码编译。

**下一步：** C8.3 迁移质量、速度和时间单位定义。


### 11.23 C8.3 质量、速度与时间单位定义（2026-11-13）

在 C8.2 的长度、面积、体积单位表上，C8.3 追加质量 9 项、速度 6 项、时间 9 项，线性目录累计 60 项。基准分别为 kg、m/s、s；保留旧版单位 ID、标签、顺序、比例因子及默认选择（kg / lb、kmh / ms、h / min）。旧版速度因子 `kmh = 1 / 3.6` 和 365 天年 `yr = 31,536,000 s` 保持不变。

回归测试逐项检查 60 个比例因子，并覆盖六类的类别顺序、默认单位、维度与查找隔离。功能提交：`0d268424c554178ce60a5905d85ea7dca8dace95`。Android Build #419（Run ID `43426203477`）完整 CI success：资源检查、全部 JUnit、`:app:compileDebugAndroidTestKotlin`、`:app:assembleDebug`、Artifact 上传与 Actions 清理全部通过；主 Gradle 步骤 `BUILD SUCCESSFUL in 1m 7s`。Artifact `zhixingapp-debug`，ID `14036937441`，12,540,674 bytes；Artifact ZIP SHA-256：`df7ed7b6c3e427e3a16c7ce182c545f594c03800d4011ac692874e5f48837140`。未执行模拟器 / 真机仪器测试；androidTest 仅完成 Kotlin 源码编译。

**下一步：** C8.4 数据存储和角度单位定义；温度转换继续独立处理仿射偏移。


### 11.24 C8.4 数据存储与角度单位定义（2026-11-13）

C8.4 新增数据存储 10 项和角度 6 项，使单位目录达到八类、76 个 LINEAR 单位。数据以字节 B 为基准；KiB / MiB / GiB / TiB 使用 1024 进位，kB / MB / GB / TB 使用 1000 进位，bit 因子为 0.125。角度以 rad 为基准，度、百分度、圈、角分、角秒使用旧版 PI 比例因子。

保留旧版全部 ID、标签、顺序和默认单位（mb / gb、deg / rad）。测试逐项核对全部 76 个比例因子，并验证 DATA_STORAGE / ANGLE 量纲、跨类别隔离和同 ID 不同类别（speed / time 的 ms）不会相互覆盖。C8.2 / C8.3 既有条目未改动。代码提交：`32a288cccfc76211b0ef25a4ee803e98c87cbff6`；测试修正提交：`d93e9278fe5e99ae9a4619daf22bcfb20ef8feca`。Android Build #420（Run ID `43427982663`）完整 CI success：资源检查、全部 JUnit、`:app:compileDebugAndroidTestKotlin`、`:app:assembleDebug`、Artifact 上传与 Actions 清理全部通过；主 Gradle 步骤 `BUILD SUCCESSFUL in 1m 6s`。Artifact `zhixingapp-debug`，ID `14037119258`，12,541,011 bytes；Artifact ZIP SHA-256：`09e44420aef6fb08acfeed47b6a173f20da0c979c49f52147056157019cb71e5`。未执行模拟器 / 真机仪器测试；androidTest 仅完成 Kotlin 源码编译。

**下一步：** C8.5 独立实现温度仿射转换，随后设计统一单位换算入口。


### 11.25 C8.5 温度仿射转换（2026-11-13）

温度已作为独立 AFFINE 模型实现，不复用线性单位比例表。新增仿射单位定义 / 类别集、温度目录和纯 Kotlin `TemperatureConverter`。内部以 Kelvin 为基准，摄氏度 `C + 273.15`、华氏度 `(F + 459.67) × 5/9`，开尔文保持不变；三个单位的绝对零度均精确映射为 0 K。

转换结果采用类型化 Success / Failure，错误包括非有限输入、低于绝对零度、输出溢出、未知源单位和未知目标单位。负温度可正常换算；紧邻绝对零度以下的输入会被严格拒绝。

新增 9 个 JUnit 测试方法覆盖往返换算、边界、溢出、未知单位、只读目录和非法仿射定义。功能提交：`935d59982f5cce2992f2903d536459e6a22d5444`；测试整理提交：`a399d2d2c55dd330f35a3afdde0d7d1b5509a2fd`。Android Build #421（Run ID `43429397488`）完整 CI success：资源检查、全部 JUnit、`:app:compileDebugAndroidTestKotlin`、`:app:assembleDebug`、Artifact 上传与 Actions 清理全部通过；主 Gradle 步骤 `BUILD SUCCESSFUL in 48s`。Artifact `zhixingapp-debug`，ID `14038965866`，12,546,736 bytes；Artifact ZIP SHA-256：`9104003229349ce033b11224b55a08637935b07836b60f46f4ce6be1ef9116c3`。未执行模拟器 / 真机仪器测试；androidTest 仅完成 Kotlin 源码编译。

**下一步：** C8.6 统一单位转换服务，连接八类线性目录和温度仿射路径，加入类别与量纲校验。


### 11.26 C8.6 统一单位转换入口（2026-11-13）

已新增纯 Kotlin `UnitConverter`，将八类线性单位和温度仿射路径统一到一个 API。调用显式传入源 / 目标类别及单位 ID，先检查类别和物理量纲，再执行转换；跨类别配对全部拒绝，同名 `ms` 仍按速度 / 时间类别独立查找。

统一类型化结果覆盖未知类别 / 单位、维度不兼容、非有限输入、中间值非有限、结果溢出、精度下溢和低于绝对零度等错误。线性计算用 `BigDecimal` `DECIMAL128` 中间值保护极端比例；温度仍委托独立仿射 converter。新增 9 个 JUnit 测试方法覆盖九类入口、72 组跨类别配对拒绝、数值边界和温度错误映射。

功能提交：`8a04403c895cf88784d1803032e992c7cef32457`；测试修正：`21f91b43de60f93b83f5ad15c0c808672c214c5e`、`a580ebc688ec1249e38080b6ac42b07f557f8472`。Android Build #422（Run ID `43431479631`）完整 CI success：资源检查、全部 JUnit、`:app:compileDebugAndroidTestKotlin`、`:app:assembleDebug`、Artifact 上传与 Actions 清理全部通过；主 Gradle 步骤 `BUILD SUCCESSFUL in 52s`。Artifact `zhixingapp-debug`，ID `14039917793`，12,553,718 bytes；Artifact ZIP SHA-256：`b5ab3a891a097e621b42d6dfc079d9845f2c68c135b1402d2ea7d69484d4cd91`。未执行模拟器 / 真机仪器测试；androidTest 仅完成 Kotlin 源码编译。

**下一步：** C8.7 已完成旧版兼容性回归；进入原生单位换算页面 / 输入层接入。


### 11.27 C8.7 旧版单位换算兼容回归与迁移验收（2026-11-13）

已完成 C8 单位换算内核的迁移验收。新增 `LegacyUnitConversionCompatibilityTest`，以旧版 `calculator.html` 的 `convertUnit` 行为作为参照：76 个线性单位的 780 组同类别有序配对，每组覆盖五个输入，共 3,900 次结果比对；温度九组源 / 目标单位配对各覆盖五个有效输入，共 45 次比对。九类历史顺序、默认单位，以及速度 / 时间两个 `ms` 的类别隔离均通过。

新增 [单位换算 Domain API 契约](UNIT_CONVERSION_API.md)，为原生页面约定统一调用入口、单位 ID、成功 / 错误结果、格式化边界和同类单位列表接入方式。页面不得重新实现比例 / 仿射转换逻辑；只负责文本解析、状态、结果格式化与交互。

测试与契约提交：`428425641266374898159cdf469e0b145c7e34bc`。Android Build #423（Run ID `43435614443`）完整 success：资源完整性检查、全部 JVM 单测、`:app:compileDebugAndroidTestKotlin`、`:app:assembleDebug`、Debug APK 组装、Artifact 上传与清理全部通过；主 Gradle 步骤 `BUILD SUCCESSFUL in 46s`。Artifact `zhixingapp-debug`，ID `14042138313`，12,553,719 bytes。没有执行模拟器 / 真机 instrumentation tests；仅编译了 androidTest 源码。

**下一步：** C8.8 原生单位换算 Compose 页面和输入层接入；在界面中复用当前 Domain API，不把旧网页 / JavaScript 装入 WebView。


### 11.28 C8.8.1 原生单位换算页面首版（2026-11-13）

在「工具」Tab 增加真实的单位换算入口，并实现原生二级页面。用户可选择长度、面积、体积、质量、温度、速度、时间、数据存储和角度九类；每类默认源 / 目标单位来自目录。页面支持数值输入、源 / 目标单位下拉、交换、即时主结果及同类单位列表。

新增纯 Kotlin `UnitConversionPresenter` 和 `UnitValueFormatter`，负责输入态、目录数据映射、类型化错误与数值格式化。所有换算值（包含同类单位列表）都经过已验收的 `UnitConverter`；页面不复制算法。空输入始终保持空白提示，不会被当作 0。页面通过现有 Backdrop、玻璃面板和二级页转场接入 Android 原生结构。

新增 6 个 JUnit 测试方法。页面 / 导航提交：`c9c0be200bddf9672798b93dac6a0becc328af55`。Android Build #424（Run ID `43436816915`）完整 success：资源检查、全部 JVM 测试、`:app:compileDebugAndroidTestKotlin`、`:app:assembleDebug`、Artifact 上传与 Actions 清理全部通过；主 Gradle 步骤 `BUILD SUCCESSFUL in 46s`。Artifact `zhixingapp-debug`，ID `14043848306`，12,601,245 bytes。

当前只完成 CI 构建与单元测试；没有执行模拟器 / 真机仪器测试，iQOO Neo5 活力版上的视觉、输入法、滚动和触控仍待验收。

**下一步：** C8.8.2 完善复制结果与输入 / 无障碍边界，并进行目标真机验收。


## 交接更新（2026-12-12：F6.2j）

当前任务已推进到 F6.2j：将“输入表达式”提示移入 `BasicTextField.decorationBox`，确保空态输入框占据完整输入行宽度；不增加外层横向滚动。新增页面级 instrumentation 测试源码，检查空态输入框的起点和宽度。

- F6.2h Build #566（Run ID `48953822512`）：完整 success。
- F6.2i Build #569（Run ID `48954040089`）：仍在运行。
- F6.2j Build #571（Run ID `48954297466`）：仍在运行。
- 生产提交：`7cd75cfc0d0a8e3ff41da8991973765c3777c0ab`；测试提交：`83b6b5e3e74b9e6213097bccfbb3a5c32bbcd15b`。
- androidTest 仅编译，未启动模拟器；设备验收仍待长表达式首尾光标 / 可见性、TalkBack、IME、选区手柄、360dp 窄屏和 Dock 避让。
- PR #92 仍 open、未合并；所有改动仅在 `docs/ui-first-calculator-roadmap`。


### F6.2i CI 断言修正补记（2026-12-12）

Build #569（F6.2i）因一项测试将部分选区误断言为完整表达式包裹而失败；已修正测试预期并提交 `7a7790404c4cfb65180a85e71104f0f944879217`，没有为错误断言修改生产代码。Build #571 的触发 head SHA 早于该修正，不能作为修复后的验证。


## 交接更新（2026-12-12：F6.2k）

F6.2i 连续编辑测试的 offset 预期已修正：反向选区包裹后 selection 为 5→2，替换后 caret 为 3，退格后为 2；未修改 reducer。F6.2k 新增页面级 instrumentation 测试源码，输入 20 位长表达式后分别在逻辑开头插入数字、在末尾追加数字，检查文本保留。

- 测试修正提交：`86f7c4d44781efec0aebdb417887cf6d8bc54e32`。
- F6.2k 测试提交：`ed0099644f303116434b386139b75d27ba1b0c2b`。
- Build #577（Run ID `48954883401`）、#578（`48954917749`）、#579（`48954925040`）正在验证相应提交，尚无最终结论。
- Build #576 因 `org.jetbrains.kotlin.plugin.compose:2.4.21` 解析失败，不是代码测试失败。
- CI 仅编译 androidTest 源码；实际长表达式滚动 / caret 可见性、TalkBack、IME、选区手柄、360dp 窄屏与 Dock 避让仍待设备验收。
