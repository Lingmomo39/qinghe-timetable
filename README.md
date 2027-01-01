# 青禾课程表 · Android App

中学课程表 App，也是一个小小的学习工具箱：今日 / 全周课表、加课改课、单双周、倒计时、
作业清单、课程搜索、课时统计、番茄钟，以及把课表导出成**粉色手绘风格海报**（PNG / PDF /
Word / Excel / HTML / 打印）。

界面按 Material 3 规范做，配色用**莫奈取色**：选一个种子色，整套界面的主色、容器色、
表面色会按 OKLCH 色调板重新生成。动效是同款 Material 触摸涟漪、共享轴过渡、错峰进入。

数据全部存在手机本地，App 不联网。

## 怎么拿到 APK（手机上也能操作）

1. 打开仓库的 **Actions** 标签页。
2. 点最新一次成功的 **Build APK**。
3. 或者在 **Releases** 页面直接下载最新版 APK（构建成功后自动发布）。
4. 点 APK 安装；首次会提示「允许安装未知应用」，允许浏览器/文件管理器即可。

## 功能一览

| 模块 | 功能 |
| --- | --- |
| 课表 | 今日课表、全周网格、加课改课删课、单双周、下一节倒计时、周次切换 |
| 工具 | 课程搜索、课时统计、番茄钟、作业清单、考试倒计时、复制课表文本、备份恢复、节次设置、科目颜色、成绩记录、班级切换 |
| 导出 | PNG、PDF、Excel(.xlsx)、Word(.docx)、HTML、CSV、系统打印、带二维码分享卡 |
| 外观 | 9 种课表风格（手绘/极简/高级深色/国风/自定义…）、莫奈取色、深色模式、启动页、新手引导 |
| 系统 | 桌面小组件、搬移调课、单双周 |
| 个人 | 昵称、头像、学校、班级、周次基准日期 |

## 仓库结构

```
.github/workflows/build-apk.yml   自动打包 + 自动发布 Release
app/src/main/java/.../MainActivity.kt   Compose 单 Activity 壳
app/src/main/assets/www/
  migrate.html    旧版 WebView 数据迁移页（仅升级后首次启动使用一次）
app/src/main/java/com/qinghe/timetable/
  data/           数据模型、存储、状态计算、业务动作
  ui/             Compose 原生界面（5 个页签 + 工具弹层）
  export/         海报 Canvas 绘制、PDF / xlsx / docx / html / csv
  platform/       保存文件、天气
  Qr.kt           自绘二维码
  UpdateDownloader.kt  纯原生应用内更新
app/src/main/res/ 图标、主题、应用名
tools/make-icons.js   重新生成桌面图标
```

## 想改内容

- **示例课表**：`app/src/main/java/com/qinghe/timetable/data/Defaults.kt` 的 `seedData()`
- **节次时间**：同文件里的 `defaultPeriods()`
- **海报画风**：`export/Poster.kt` 里的 `THEMES`
- **界面色板预设**：`ui/Monet.kt` 里的 `PRESETS`
- 改完 push，Actions 会自动重新打包并发布新版本到 Releases

## 浏览器单文件版

`web/dist/qinghe-timetable-6.6.0.html` 把整个 App 打进一个 HTML，浏览器双击即用、离线可玩，
功能与 v6.6.0 原生版对齐（两套界面风格、37 个工具、海报导出、备份互通）。
系统级能力（上课提醒、小组件、自动安装更新）在浏览器里不可用。详见 [web/README.md](web/README.md)。

## 版本

- v6.6.0 纯原生 Compose 版 · applicationId `com.qinghe.timetable`
- minSdk 33（Android 13+），targetSdk 36
- 浏览器单文件版同为 v6.6.0，见 `web/dist/qinghe-timetable-6.6.0.html`
