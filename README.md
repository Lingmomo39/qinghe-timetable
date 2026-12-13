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
app/src/main/java/.../MainActivity.java   WebView 壳 + 保存文件的 Android 桥
app/src/main/assets/www/
  index.html      页面骨架 + 启动页 + 底部导航
  app.css         Material 3 样式与动效
  app.js          全部业务逻辑（视图、弹层、工具、导出）
  monet.js        莫奈取色（OKLCH 色调板）
  poster.js       海报 Canvas 绘制 + PDF / Word / Excel / HTML 生成
app/src/main/res/ 图标、主题、应用名
tools/make-icons.js   重新生成桌面图标
```

## 想改内容

- **示例课表**：`app/src/main/assets/www/app.js` 顶部的 `SEED`
- **节次时间**：同文件里的 `PERIODS`
- **海报画风**：`poster.js` 里的 `THEMES`
- **界面色板预设**：`monet.js` 里的 `PRESETS`
- 改完 push，Actions 会自动重新打包并发布新版本到 Releases

## 版本

- v2.0 工具箱版 · applicationId `com.qinghe.timetable`
- minSdk 23（Android 6.0+），targetSdk 34
