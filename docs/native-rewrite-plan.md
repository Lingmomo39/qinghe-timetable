# 青禾课程表 · 纯原生重构计划（WebView → Kotlin / Compose）

> 版本：v6.0 规划文档
> 状态：待确认后开始实施
> 原则：**功能不丢、数据不丢、每个阶段可独立构建可回滚**

---

## 0. 目标与边界

**目标**
- 去掉 WebView 与 `assets/www` 的全部网页代码（约 4800 行 JS/CSS），业务逻辑、界面、导出全部改用 **Kotlin + Jetpack Compose（Material 3）** 原生实现。
- 现有的 5 个页签（今日 / 全周 / 导出 / 工具 / 我的）、34 个工具、14 种导出格式、单双周、多班级、桌面小组件、上课提醒、应用内更新全部保留。
- 老版本用户升级后，**课表、作业、成绩、设置原样保留**（从 WebView 的 localStorage 自动迁移一次）。

**不做的事**
- 不改 `applicationId`（`com.qinghe.timetable`），不改签名，保证能覆盖安装。
- 不引入网络后端，仍然是纯本地 App（只有天气 / 检查更新 / 下载更新会联网）。
- 不改数据语义：`lessons` 仍以 `"星期-p节次id"`（如 `1-p1`）为键；`week` 取值 `'' / 'odd' / 'even'` 等保持原样，方便备份文件互通。

**重构方式**
- 采用**演进式**而非一次性推倒：新原生页面先与旧的混合壳并存，每完成一块就把那一块的 WebView 入口切到原生；全部完成后再删 WebView 和 `assets/www`。
- 每个阶段单独提交、单独过 GitHub Actions、单独发一个版本号，出问题可回退到上一提交。

---

## 1. 现状盘点（重构前的基线，v5.4）

| 模块 | 文件 | 行数 | 处理方式 |
| --- | --- | --- | --- |
| 原生壳 / 导航 / 桥 | `MainActivity.kt` | 669 | 改写为纯 Compose 壳，删桥 |
| 今日页 | `NativeToday.kt` | 182 | 补全功能后保留并重构 |
| 全周页 | `NativeWeek.kt` | 142 | 补全功能后保留并重构 |
| 工具页 | `NativeTools.kt` | 184 | 保留列表，工具本身改原生页 |
| 导出 / 我的 | 网页 `vExport / vMe` | — | 全部原生重写 |
| 全部业务逻辑 | `app.js` | 2539 | 逐块迁移到 Kotlin，随后删除 |
| 海报 / 导出 | `poster.js` | 1346 | 用原生 Canvas + PdfDocument + Zip 重写 |
| 主题取色 | `monet.js` | 110 | 移植 OKLCH 算法到 Kotlin |
| 二维码 | `qr.js` | 264 | 改用 ZXing core，或移植 |
| 离线缓存 | `sw.js` | 37 | 直接删除（原生无此概念） |
| 样式 | `app.css` | 507 | 由 Material 3 主题体系替代 |
| 小组件 / 提醒 / 更新 | `TimetableWidget.java` 等 | 377 | 基本保留，数据来源改为原生仓库 |

**网页 → 原生的桥（重构后全部消失）**：`updateToday / updateWeek / updateTheme / updateWidget / saveFile / showToolOverlay / hideToolOverlay / showToast / httpGet / scheduleReminders / requestNotifications / downloadUpdate / cancelUpdate / canInstall / requestInstallPermission / retryInstall / openUrl / openNativeToday / openNativeTools / crashLog / clearCrashLog / platform`。

**现有网页数据模型（必须 1:1 迁移）**

```
qh-timetable-v3 (localStorage JSON)
├─ settings：seed/dark/darkSeed/haptic/school/klass/nickname/avatar/weekNo/baseMonday/
│           posterTheme/posterTitle/posterDecor/posterStyle/customStyle/
│           viewMode/periods[]/subColors{}/city/weather/remindOn/remindMin/
│           autoUpdate/lastTag/lastCheck/quote/guided
├─ lessons：{ "1-p1": {subject, teacher, room, note, week, progress} }
├─ profiles：[{ name, lessons }] + activeProfile
├─ todos[]、exams[]、grades[]、checkins[]、focusLog[]、swapLog[]
├─ teacherMap{}、holidays{}
└─ templates / 其它扩充字段
```

---

## 2. 目标架构

```
app/src/main/java/com/qinghe/timetable/
├─ data/           规则与存储（模型、JSON 持久化、迁移、仓库）
├─ domain/         业务逻辑（周次计算、单双周过滤、统计、备份码）
├─ ui/             Compose 界面
│   ├─ theme/      莫奈取色 + Material 3 主题
│   ├─ shell/      底部导航与页面切换
│   ├─ today/  week/  export/  tools/  me/
│   └─ components/ 通用卡片、弹层、按钮、日期条
├─ export/         海报绘制、PDF、xlsx、docx、html、csv
├─ platform/       小组件、提醒、通知、下载更新、文件保存
└─ MainActivity.kt
```

**技术选型（建议，需确认）**

| 项 | 选择 | 理由 |
| --- | --- | --- |
| 存储 | 单文件 JSON（`filesDir/timetable.json`）+ 原子写入 | 直接兼容现有备份文件格式，迁移最简单；规模只有几十 KB，不需要 Room |
| 序列化 | `kotlinx.serialization`（或保留手写 `JSONObject`） | 类型安全；若想少加依赖也可用 `org.json` |
| PDF | 系统 `android.graphics.pdf.PdfDocument` | 无需三方库 |
| xlsx / docx | `java.util.zip.ZipOutputStream` 原生拼装 | 现有 JS 也是手写 zip，逻辑可照搬 |
| 二维码 | `com.google.zxing:core` | 成熟、体积小 |
| 图片保存 | MediaStore（Android 10+）/ 旧路径（<10） | 现成逻辑沿用 |
| 提醒 | `AlarmManager` + 开机广播重排 | 现有 `ReminderScheduler` 升级 |
| 更新 | 保留 `UpdateDownloader`，检查逻辑改 Kotlin + `HttpURLConnection` | 现有逻辑可复用 |

**依赖变动**：移除 `androidx.webkit`（迁移完成后）；新增 `kotlinx-serialization-json`、`zxing-core`、可选 `material-icons-extended`（图标）。

---

## 3. 分阶段计划（每一步都可交付）

### 阶段 A · 安全网与基线（0.5 天）
1. 在 `main` 打 tag `v5.4-native-baseline`，保证随时可回退。
2. 新建分支 `feat/native-rewrite`，后续所有阶段在这个分支上做完再合并。
3. 固定 CI：每次推送都编译 Debug APK 并跑现有工作流（已具备）。
4. 建立验收清单 `docs/native-rewrite-checklist.md`：把 34 个工具、14 种导出、设置项逐条列出，每迁一个打勾。
5. 准备一台真机（用户手机）+ 一份旧版备份 JSON 作为回归样本。

**验收**：分支能构建出与 v5.4 行为一致的 APK。

### 阶段 B · 数据层与迁移（2 天）
1. 定义 `TimetableData`、`Settings`、`Lesson`、`Period`、`Profile`、`Todo`、`Exam`、`Grade`、`Checkin`、`FocusLog`、`SwapLog`、`Template` 等模型，字段名与现有 JSON 完全一致（未知字段通过 `JsonObject` 透传，防止丢数据）。
2. `DataStore`：读取 / 写入 `filesDir/timetable.json`，写入用「临时文件 + rename」原子替换，异常时保留旧文件。
3. **一次性迁移**：应用启动时若 `timetable.json` 不存在，则用一个不可见的 WebView 打开本地 `index.html`，通过 `evaluateJavascript` 读出 `localStorage['qh-timetable-v3']`，回传原生写入 `timetable.json`；迁移成功后记录标志位，再也不会打开 WebView。
   - 兜底：若迁移失败，保留旧 WebView 入口并提示用户，不能静默丢数据。
4. `Repository`：对课表增删改、周次、单双周、班级切换、备份导入导出提供统一 API（`StateFlow`）。
5. 移植周次算法：`mondayOf / baseMonday / todayOffset / weekNo / weekType / dayDate / isReal / periodNow / nextPeriod`，补单元测试（JVM 测试即可）。
6. 补齐「设置页」可读写全部 settings 字段。

**验收**：全新安装得到示例数据；旧版升级后课表、作业、成绩、设置逐项一致；JVM 单测通过。

### 阶段 C · 设计系统（主题 + 通用组件）（2 天）
1. 把 `monet.js` 的 OKLCH → 色调板算法移植为 `ui/theme/Monet.kt`，输出 `ColorScheme` 与自定义容器色；用 JVM 测试对比 JS 输出（挑 5 个种子色、深浅两套）。
2. 主题管理：种子色 / 深色 / 深色种子色 / 自定义海报风格保持与原设置一致。
3. 通用组件：`QhCard`、`QhButton`（filled/tonal/outlined/text）、`QhSheet`（替代网页弹层，支持底部导航自动隐藏）、`QhTopBar`、`QhTextField`、`QhSegmented`、`QhChip`、`QhSwitchRow`、`QhToast`、`QhDialog`、`QhEmpty`、`QhStatRow`。
4. 暗色模式与系统栏颜色适配。
5. 应用图标、启动画面沿用现有资源。

**验收**：明暗两套主题视觉与现版一致，常用组件可复用。

### 阶段 D · 原生壳与导航（1 天）
1. `MainActivity` 改成纯 Compose：`Scaffold + NavHost`，底部 5 个页签（今日 / 全周 / 导出 / 工具 / 我的），保留页面切换动画与返回键行为（回今日 → 退出）。
2. 删除 `showToolOverlay / hideToolOverlay`、`native-shell`、`__qhSetView` 等过渡逻辑。
3. Toast / 弹层全部改为 Material 3 `SnackbarHost` / `ModalBottomSheet`；WebView 的 `alert/confirm/prompt` 原生对话框随 WebView 一起移除。
4. 崩溃记录器保留，崩溃页继续可查。

**验收**：5 个页签任意切换无白屏、无退出；返回键行为正确。

### 阶段 E · 今日 / 全周课表核心（3 天）
1. 今日页：周一到周五切换、上一周/下一周、上一节/下一节/进行中提示条与剩余分钟、节次时间、科目颜色、老师/教室/备注/作业角标、单双周标记、空课「＋ 添加课程」、周末空态、搜索入口。
2. 全周页：三种模式（课程表 / 时刻表 / 混合）、行=节次、列=周一~周五、单双周隐藏为「—」、课间/午休分隔线、当前课高亮、切周。
3. 课程编辑：星期/节次/科目/周次（每周·单周·双周）/老师（含老师快捷选项）/教室/内容备注/记住老师 → 保存到仓库。
4. 课程详情：老师、教室、内容、周次、进度、作业数、编辑、搬到别的格子、记进度、清空。
5. 快捷编辑面板：按天改每科科目、改节次名称与起止时间、增删节次行、清空单科、切换三种模式。
6. 节次设置：新增/删除/修改节次（含早读、晚自习），同步清理对应课程。
7. 动效坚持轻量：不做逐项入场动画，列表用 LazyColumn 稳定 key（避免 v5.4 那种 key 冲突）。

**验收**：对照验收清单「课表」部分逐条通过；改课、切周、单双周显示正确。

### 阶段 F · 工具页与 34 个工具（5 天，分批）
先把 `NativeTools` 的 34 项列表保留，逐批把 `openTool` 里的弹层换成原生页面（工具子路由/全屏 BottomSheet）：

- **F1 查看类（1 天）**：课程搜索、课时统计、单双周说明、还要上几节、朗读课表（Android `TextToSpeech`）、天气（vvhan 优先 + open-meteo 回退，原生 HTTP）。
- **F2 学习类（1.5 天）**：番茄钟（前台 Service 或计时状态 + 通知）、作业清单、考试倒计时、成绩记录、成绩趋势、学习打卡、学习时长统计、课程进度。
- **F3 课表辅助（1 天）**：科目颜色、老师快捷（teacherMap）、课程进度、课表模板（模板切换）、换课记录（可撤销）。
- **F4 数据与分享（1 天）**：备份与恢复（导出 JSON、粘贴导入、字段校验）、复制课表、共享课表码（生成/导入）、成绩单、学期日历。
- **F5 外观与关于（0.5 天）**：莫奈取色、深色模式、深色主题、新手引导、关于与更新日志、检查更新、应用内更新、个人资料、班级切换。
- 每个工具完成即在其入口切换为原生，旧 JS 入口不再可达。

**验收**：34 个工具逐个点开，功能与原版一致；开关多班级后数据隔离正确。

### 阶段 G · 导出与海报（4 天，工作量最大）
1. 用 `android.graphics.Canvas` 重写海报绘制：
   - 风格：手绘（默认 sakura 等 9 种 STYLES）、表格、极简、高级、自定义、时刻表、混合；
   - 装饰：云朵、铅笔、小狗、仙人掌、书本、星星、爱心、花朵、时钟、标题排字；
   - 画布尺寸与 JSON 导出内容保持现有比例（1600×1200）与 1080×2400 壁纸、成绩单、日历、分享卡。
2. 导出格式：
   - PNG → `Bitmap.compress` → MediaStore；
   - PDF → `PdfDocument`（横向 A4 842×595 或与现版一致）；
   - xlsx / docx → `ZipOutputStream` 重建 OOXML（可逐行对照 `poster.js` 的 `buildXlsx / buildDocx` 移植）；
   - `.doc` / `.html` / `.csv` → 字符串模板；
   - 分享卡 + 二维码 → 原生 Canvas 画 + ZXing 生成 QR；
   - 系统打印 → 用 Android `PrintManager`（或 `PrintDocumentAdapter`），做不了则保留「导出 PDF 后打印」提示；
   - 壁纸保存到相册。
3. 导出页 UI：模式切换条、风格选择、快捷编辑入口、9+ 种格式按钮、备份导入导出入口、预览画布。
4. 导出后统一走 MediaStore 保存到「下载」，返回 toast 提示文件名。
5. 保留旧版「备份 JSON」格式，确保新版导出的备份能在老版本导入。

**验收**：同一张课表导出 14 种格式均可打开、内容正确；分享卡二维码可被扫码识别；壁纸尺寸正确。

### 阶段 H · 系统集成（2 天）
1. 桌面小组件：数据来源改为原生仓库；点击打开 App；自动刷新（30 分钟 / 课程变化时）。
2. 上课提醒：AlarmManager 精确闹钟（Android 12+ 用 `setExactAndAllowWhileIdle`，必要时申请 `SCHEDULE_EXACT_ALARM`），开机广播重排，设置变化重排，提醒时间取当前天课程与节次。
3. 通知权限（Android 13+）、安装未知应用权限、保存文件权限（Android 10 以下）。
4. 应用内更新：保留现有 `UpdateDownloader`，检查更新、权限申请、下载进度、安装全部原生；版本来源用 GitHub Release。
5. 崩溃记录、启动自愈等保护逻辑保留（但不再需要「渲染进程」相关逻辑）。

**验收**：小组件显示今日/下一节；提醒到点弹出；更新从检查到安装可完成。

### 阶段 I · 移除网页层与发布（1.5 天）
1. 删除 `app/src/main/assets/www/` 全部文件（`index.html`、`app.js`、`app.css`、`poster.js`、`monet.js`、`qr.js`、`sw.js`、图标等，确认不再被引用）。
2. 删除 `MainActivity` 中 WebView / `WebViewAssetLoader` / `Bridge` / `webkit` 依赖 / `assets` 相关代码。
3. 全量回归：对照 `docs/native-rewrite-checklist.md` 逐条过一遍真机；测试升级覆盖安装后数据迁移。
4. 版本号 **6.0（versionCode 34）**，更新 CHANGELOG 与 README（工程结构、依赖、构建说明）。
5. 合并到 `main`，打 tag `v6.0`，GitHub Actions 发版。

**验收**：仓库里不再有任何 WebView 业务代码；安装包明显变小；所有功能可用。

---

## 4. 风险与应对

| 风险 | 影响 | 应对 |
| --- | --- | --- |
| **老用户数据迁移失败** | 最高：课表丢失 | 迁移前先备份原 JSON 字符串到文件；迁移失败自动回退旧入口并提示；新增「导入备份」作为人工兜底；多台设备真机验证 |
| 导出画布效果与原版不一致 | 中 | 先做 PNG 对比（像素级），再做 PDF / Office；逐风格验收 |
| Compose 性能 / 列表闪退 | 中 | 统一 LazyColumn 稳定 key；避免嵌套滚动；大画布只离屏绘制不常驻 |
| Android 13/14/15 权限变化（通知、精确闹钟、安装未知应用） | 中 | 按官方推荐方式申请并在无权限时给引导文案 |
| 代码量很大（约 5000 行 JS 对应至少 6000+ 行 Kotlin） | 高 | 按阶段小步提交，每阶段都构建/发测试版，不一次性堆砌 |
| 本机无 Android SDK/JDK | 中 | 以 GitHub Actions 构建为准（已验证可行）；每次推送都看编译结果，不把失败留到最后 |

---

## 5. 时间估算与里程碑

| 阶段 | 内容 | 预估 |
| --- | --- | --- |
| A | 安全网与基线 | 0.5 天 |
| B | 数据层与迁移 | 2 天 |
| C | 设计系统 | 2 天 |
| D | 原生壳导航 | 1 天 |
| E | 今日/全周核心 | 3 天 |
| F | 工具（34 个） | 5 天 |
| G | 导出与海报 | 4 天 |
| H | 系统集成 | 2 天 |
| I | 清理发布 | 1.5 天 |
| 合计 | | 约 21 个工作日 |

里程碑版本建议：B 完成 → `6.0.0-data`；E 完成 → `6.0.0-core`；G 完成 → `6.0.0-export`；I 完成 → `v6.0`。

---

## 6. 需要你确认的事项

1. **数据存储**：接受「单文件 JSON + 原子写入」吗？（推荐；不会引入 Room 的迁移复杂度）
2. **导出实现**：xlsx / docx 用原生 Zip 手写、不引第三方库，可以吗？
3. **阶段顺序**：按 A→I 顺序推进，还是先做你最在意的部分（例如先迁课表与导出，工具最后）？
4. **发布节奏**：每个阶段是否都合并到 `main` 并发一版测试 APK（版本号递增），还是等全部完成再发一次 6.0？
5. **旧版 WebView 是否在第一阶段就停用**，还是等到阶段 I 全部完成后再删？（建议阶段 I 再删，期间保留兜底）

---

## 7. 本计划的产出物

- 本文件：`docs/native-rewrite-plan.md`
- 验收清单（阶段 A 建立）：`docs/native-rewrite-checklist.md`
- 每个阶段一个 commit、一次 GitHub Actions 构建、一个版本 APK。
