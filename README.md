# 青禾课程表 · Android App

中学课程表 App：今日课表、全周网格、改课、周次切换，数据存在手机本地，完全离线。
界面用网页实现，外面套一个原生 WebView 壳，代码量小、改起来快。

## 怎么拿到 APK（手机上也能操作）

1. 打开这个仓库的 **Actions** 标签页。
2. 点最新一次成功的 **Build APK** 运行记录。
3. 页面底部 **Artifacts** 区域，点 **timetable-debug-apk** 下载。
4. 下载得到的是 zip，用文件管理器解压，里面有 `app-debug.apk`。
5. 点 APK 安装；第一次会提示「允许安装未知应用」，允许你的浏览器/文件管理器即可。

> `debug` 版由 Android 自动签名，可以直接装，不需要额外配置。想上架或长期分发，
> 再把 release 签名放进仓库 Secrets，加一个 release 构建任务即可。

## 仓库结构

```
.github/workflows/build-apk.yml   # 自动打包：push 或手动触发
app/src/main/java/.../MainActivity.java   # WebView 壳
app/src/main/assets/www/          # 网页本体（index.html / app.js）
app/src/main/res/                 # 图标、主题、应用名
tools/make-icons.js               # 重新生成桌面图标
```

## 想改内容

- **改示例课表**：编辑 `app/src/main/assets/www/app.js` 顶部的 `SEED` 对象（按天给科目、老师、教室、备注）。
- **改节次时间**：同一个文件里的 `PERIODS`。
- **改颜色/字体**：`app/src/main/assets/www/index.html` 里的 `:root` CSS 变量。
- 改完 push，Actions 会自动重新打包。

App 里也能直接改课（点一节课 → 编辑这几天），那些改动存在手机上，不会随新版本覆盖。

## 版本

- applicationId `com.qinghe.timetable`
- minSdk 23（Android 6.0+），targetSdk 34
