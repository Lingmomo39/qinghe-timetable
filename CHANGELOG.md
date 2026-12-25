## v6.1.0 · 接入液态玻璃 + 真正的自动更新（2026-12-25）
- 接入开源液态玻璃库 AndroidLiquidGlass / Backdrop（io.github.kyant0:backdrop:1.0.1）：底部导航改为玻璃胶囊（模糊 + 透镜折射 + 高光投影），Android 12+ 为真实渲染，低版本自动退化为半透明玻璃渐变
- 「莫奈取色」设置里新增「液态玻璃效果」开关，可随时关闭
- 修复自动更新点不动：原来「检查更新」只是占位弹层，现在完整实现：检查 GitHub Release → 显示新版本与更新日志 → 下载（带进度条）→ 申请「安装未知应用」权限 → 拉起安装，授权返回后自动续装
- 升级工具链：Kotlin 2.2.21 + Compose 编译器插件、Compose BOM 2025.12.01（Compose 1.10 / Material3 1.4）、AGP 8.13.2、Gradle 8.14.3、compileSdk/targetSdk 36
- 开源声明补上 AndroidLiquidGlass (Kyant Backdrop) 与 Material Icons Extended
- 版本 6.1.0 / versionCode 36

