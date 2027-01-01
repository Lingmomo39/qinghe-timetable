# 青禾课程表 · 浏览器单文件版

整个 App 打进一个 HTML 文件：`dist/qinghe-timetable-6.6.0.html`（约 340 KB）。
双击即可在浏览器离线打开，不需要安装任何东西。

## 功能

与 v6.6.0 原生 App 对齐：

- 五个页签：今日 / 全周 / 导出 / 工具 / 我的
- 37 个工具（每日一句、课程搜索、番茄钟、作业清单、成绩记录、班级切换、备份恢复……）
- 标准 / 液态玻璃两套界面风格，在「我的 → 外观」切换并保存
- 莫奈取色、深色模式、单双周、海报 9 种画风
- 导出 PNG / PDF / xlsx / docx / doc / html / csv / 分享卡，系统打印
- 海报图上点格子改科目（支持 5×8 全部画风网格）
- 每日一句（今日页卡片与弹层同源，「换一句」同步）
- 数据存浏览器 localStorage；备份 JSON 与手机 App 互导

## 与手机 App 的差异

浏览器沙箱里没有的能力，对应工具里会给出说明：

| App 能力 | 网页版 |
| --- | --- |
| 上课提醒（系统通知） | 不支持，提示装 App |
| 桌面小组件 | 不支持 |
| 应用内下载安装 APK | 检查更新后跳转 Release 页面手动下载 |
| 自动设为壁纸 | 生成 1080×2400 PNG 供手动设置 |
| 天气 | open-meteo，点「获取」才联网 |

其余功能全部离线可用。

## 打开方式

1. 把 `dist/qinghe-timetable-6.6.0.html` 发到手机或电脑；
2. 用浏览器打开（微信「用浏览器打开」、Chrome、Safari 均可）；
3. 数据保存在浏览器本地，清除浏览器数据会丢失，重要数据用「备份与恢复」导出 JSON。

## 重新打包

```bash
cd web
npm install        # 只装 jsdom 用于测试
node build.mjs     # 生成 dist/qinghe-timetable-6.6.0.html
npm test           # 12 项 jsdom 冒烟测试
```

源码在 `src/`：`index.html`（骨架）、`app.css`（两套外观样式）、`app.js`（主逻辑）、
`poster.js`（海报绘制与导出）、`qr.js`（二维码）、`monet.js`（OKLCH 取色）、
`fonts/`（Geist / Newsreader woff2 子集，SIL OFL 许可）。

`build.mjs` 把全部 CSS / JS / 字体 / 图标内联成单文件，并校验没有任何外部资源引用。

## 来源

- 基于 v5.4 历史网页版代码（提交 `b0f6e09` 的 `assets/www/`）恢复并升级到 v6.6.0 功能；
- 海报网格几何与原生 `Poster.gridGeometry` 一致；
- 每日一句清单与原生 `ToolSheets.kt` 的 `DAILY_QUOTES` 逐条一致；
- 不修改 Kotlin / Compose 原生代码，不影响 APK 构建。
