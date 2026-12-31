package com.qinghe.timetable.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import com.qinghe.timetable.data.*
import com.qinghe.timetable.export.Poster
import com.qinghe.timetable.export.PosterConfig
import com.qinghe.timetable.platform.FileSaver
import com.qinghe.timetable.platform.ExportPrefs
import java.util.Calendar

@Composable
fun ExportScreen(
    data: TimetableData,
    state: TimetableState,
    onOpenSettings: () -> Unit,
    onQuickPanel: () -> Unit,
    onBackup: () -> Unit,
    onPickStyle: (String) -> Unit
) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val cfg = remember(data, state.weekNo, state.weekType, data.settings.posterStyle, data.settings.viewMode) {
        buildPosterConfig(data, state)
    }
    // 点格式只切换选中项，点「确认导出」才真正生成并保存
    var kind by rememberSaveable { mutableStateOf("png") }
    var saveLabel by rememberSaveable { mutableStateOf(ExportPrefs.label(ctx).ifEmpty { "下载" }) }
    var saveCustom by rememberSaveable { mutableStateOf(ExportPrefs.treeUri(ctx) != null) }
    val dirPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            try {
                try {
                    ctx.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                    )
                } catch (_: Throwable) {
                    ctx.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                val label = FileSaver.treeLabel(ctx, uri)
                ExportPrefs.set(ctx, uri, label)
                saveLabel = label
                saveCustom = true
                toast(ctx, "保存位置已改为「$label」")
            } catch (t: Throwable) {
                toast(ctx, "无法使用该文件夹：" + (t.message ?: "请换一个"))
            }
        }
    }
    // 预览在后台线程生成，避免进导出页卡住主线程
    var preview by remember(cfg) { mutableStateOf<android.graphics.Bitmap?>(null) }
        LaunchedEffect(cfg) {
            preview = null
            val bmp = withContext(Dispatchers.Default) {
                when (data.settings.viewMode) {
                    "time" -> Poster.renderTimeTable(cfg)
                    "mix" -> Poster.renderMix(cfg)
                    else -> Poster.render(cfg)
                }
            }
            preview = bmp
        }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp, 10.dp, 16.dp, 150.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            val modeName = when (data.settings.viewMode) {
                "time" -> "时刻表"; "mix" -> "混合表"; else -> "课程表"
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("导出与分享", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(modeName, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    Text("9 种风格 · 9 种格式", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                TextButton(onClick = onOpenSettings) { Text("编辑", fontSize = 14.sp) }
            }
        }
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.glassSurface(
                    shape = RoundedCornerShape(14.dp),
                    opaqueColor = MaterialTheme.colorScheme.surfaceContainer,
                    interactive = false
                )
            ) {
                val bmp = preview
                if (bmp != null) {
                    androidx.compose.foundation.Image(
                        bitmap = bmp.asImageBitmap(), contentDescription = "课表预览",
                        modifier = Modifier.fillMaxWidth().padding(10.dp),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                        androidx.compose.material3.CircularProgressIndicator()
                    }
                }
            }
        }
        item { QhSection("海报风格") }
        item {
            // 风格选项加一层浅色玻璃底板 + 明确的选中/未选中配色，避免和页面背景混在一起
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth().glassSurface(
                    shape = RoundedCornerShape(18.dp),
                    opaqueColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    interactive = false
                )
            ) {
                Row(
                    Modifier.horizontalScroll(rememberScrollState()).padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Poster.STYLES.forEach { (k, style) ->
                        val on = data.settings.posterStyle == k
                        val interaction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                        Box(
                            Modifier
                                .pressSpring(true, 0.94f, interaction)
                                .background(
                                    if (on) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceContainerLow,
                                    RoundedCornerShape(50)
                                )
                                .border(
                                    1.dp,
                                    if (on) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outlineVariant,
                                    RoundedCornerShape(50)
                                )
                                .clickable(
                                    interactionSource = interaction,
                                    indication = null
                                ) { onPickStyle(k) }
                                .padding(horizontal = 14.dp, vertical = 9.dp)
                        ) {
                            Text(
                                style.name, fontSize = 13.sp,
                                fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (on) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
        item {
            val cur = Poster.STYLES[data.settings.posterStyle] ?: Poster.STYLES["sakura"]!!
            Text(
                "当前：「${cur.name}」 · " + when (cur.layout) {
                    "table" -> "简洁网格，适合打印"
                    "minimal" -> "极简留白，黑白表格"
                    "elegant" -> "深色衬线，适合当壁纸"
                    else -> "彩纸卡片 + 装饰，手绘感"
                },
                fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item { QhSection("导出格式") }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val formats = listOf(
                    "png" to "PNG 图片", "pdf" to "PDF 文档",
                    "xlsx" to "Excel 表格", "docx" to "Word 文档",
                    "html" to "网页 HTML", "csv" to "CSV 文本",
                    "doc" to "Word .doc", "share" to "分享卡"
                )
                formats.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { (k, label) ->
                            QhBtn(label, Modifier.weight(1f), filled = kind == k) { kind = k }
                        }
                        if (row.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
                val curName = formats.firstOrNull { it.first == kind }?.second ?: "PNG 图片"
                Text(
                    "已选：$curName · 保存到：$saveLabel",
                    fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                QhBtn("确认导出", Modifier.fillMaxWidth()) {
                    asyncExport(ctx, cfg, data, state, kind, saveLabel)
                }
            }
        }
        item { QhSection("保存位置") }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    if (saveCustom) "自定义：$saveLabel" else "默认：手机「下载」文件夹",
                    fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QhBtn("选择文件夹", Modifier.weight(1f), filled = false) {
                        dirPicker.launch(null)
                    }
                    QhBtn("恢复默认", Modifier.weight(1f), filled = false, enabled = saveCustom) {
                        ExportPrefs.clear(ctx)
                        saveLabel = "下载"
                        saveCustom = false
                        toast(ctx, "已恢复保存到「下载」")
                    }
                }
            }
        }
        item { QhSection("其他") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QhBtn("系统打印", Modifier.weight(1f), filled = false) { printPoster(ctx, cfg, data) }
                QhBtn("备份导出", Modifier.weight(1f), filled = false) { exportBackup(ctx, data) }
            }
        }
        item { QhSection("数据") }
        item {
            QhBtn("备份与恢复", Modifier.fillMaxWidth(), filled = false) { onBackup() }
        }
    }
}

/** Toast 必须在主线程弹出；导出在后台线程，统一 post 到主线程，避免后台线程直接 Toast 闪退 */
fun toast(ctx: Context, msg: String) {
    val appCtx = ctx.applicationContext
    android.os.Handler(android.os.Looper.getMainLooper()).post {
        Toast.makeText(appCtx, msg, Toast.LENGTH_SHORT).show()
    }
}

/** 所有导出都在后台线程执行，避免 1600×1200 海报渲染卡住主线程 */
private fun asyncExport(
    ctx: Context, cfg: PosterConfig, data: TimetableData, state: TimetableState, kind: String, saveLabel: String
) {
    val appCtx = ctx.applicationContext
    toast(appCtx, "正在生成…")
    CoroutineScope(Dispatchers.Default).launch {
        try {
            val result = when (kind) {
                "png", "pdf" -> exportImage(appCtx, cfg, data, state, kind)
                "share" -> FileSaver.saveBitmap(appCtx, "课程表分享卡.png", shareCardBitmap(data, state))
                else -> exportText(appCtx, data, state, kind)
            }
            if (result != null) toast(appCtx, "已保存到 $result") else toast(appCtx, "导出失败：无法写入「$saveLabel」")
        } catch (t: Throwable) {
            toast(appCtx, "导出失败：" + (t.message ?: "请重试"))
        }
    }
}

fun buildPosterConfig(data: TimetableData, state: TimetableState): PosterConfig {
    val grid = mutableListOf<MutableList<String?>>()
    for (c in 0 until 5) {
        val col = mutableListOf<String?>()
        val rows = state.periods.size.coerceAtMost(12)
        for (r in 0 until rows) {
            val p = state.periods.getOrNull(r)
            if (p == null) { col.add(null); continue }
            val l = data.lessons["${c + 1}-${p.id}"]
            col.add(if (l != null && state.visible(l)) subjectShort(l.subject) else null)
        }
        grid.add(col)
    }
    val style = Poster.STYLES[data.settings.posterStyle] ?: Poster.STYLES["sakura"]!!
    val theme = Poster.THEMES[style.palette] ?: Poster.THEMES["sakura"]!!
    return PosterConfig(
        title = data.settings.posterTitle.ifEmpty { "课 程 表" },
        footer = "${data.settings.school} · ${data.settings.klass} · 第 ${state.weekNo} 周",
        theme = style.palette,
        decor = style.decor && data.settings.posterDecor,
        week = state.weekNo,
        grid = grid,
        periods = state.periods,
        style = data.settings.posterStyle,
        custom = data.settings.customStyle
    )
}

fun exportImage(ctx: Context, cfg: PosterConfig, data: TimetableData, state: TimetableState, kind: String): String? {
    val bmp = when (data.settings.viewMode) {
        "time" -> Poster.renderTimeTable(cfg)
        "mix" -> Poster.renderMix(cfg)
        else -> Poster.render(cfg)
    }
    return if (kind == "png") {
        FileSaver.saveBitmap(ctx, "课程表-${state.weekNo}周.png", bmp)
    } else {
        val pdf = com.qinghe.timetable.export.Exporter.pdfFromBitmap(bmp)
        FileSaver.saveBytes(ctx, "课程表-${state.weekNo}周.pdf", "application/pdf", pdf)
    }
}

fun exportText(ctx: Context, data: TimetableData, state: TimetableState, kind: String): String? {
    val cfg = buildPosterConfig(data, state)
    val style = Poster.STYLES[data.settings.posterStyle] ?: Poster.STYLES["sakura"]!!
    val th = Poster.THEMES[style.palette] ?: Poster.THEMES["sakura"]!!
    val week = state.weekNo
    return when (kind) {
        "xlsx" -> FileSaver.saveBytes(ctx, "课程表-${week}周.xlsx",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            com.qinghe.timetable.export.Exporter.xlsx(cfg))
        "docx" -> FileSaver.saveBytes(ctx, "课程表-${week}周.docx",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            com.qinghe.timetable.export.Exporter.docx(cfg))
        "html" -> FileSaver.saveBytes(ctx, "课程表-${week}周.html", "text/html",
            com.qinghe.timetable.export.Exporter.html(cfg, th))
        "csv" -> FileSaver.saveBytes(ctx, "课程表-${week}周.csv", "text/csv",
            com.qinghe.timetable.export.Exporter.csv(cfg))
        "doc" -> FileSaver.saveBytes(ctx, "课程表-${week}周.doc", "application/msword",
            com.qinghe.timetable.export.Exporter.doc(cfg, th))
        else -> null
    }
}

fun shareCardBitmap(data: TimetableData, state: TimetableState): android.graphics.Bitmap {
    val cfg = buildPosterConfig(data, state)
    val rows = mutableListOf<Pair<String, String>>()
    val times = mutableListOf<String>()
    for (p in state.periods) {
        val l = data.lessons["${state.day}-${p.id}"] ?: continue
        if (!state.visible(l)) continue
        rows.add(p.label to subjectName(l.subject))
        times.add(p.start)
    }
    val text = buildString {
        append(data.settings.klass).append(DAY_NAMES[state.day]).append("：")
        val list = mutableListOf<String>()
        for (i in 1 until state.periods.size) {
            val l = data.lessons["${state.day}-${state.periods[i].id}"] ?: continue
            if (state.visible(l)) list.add(subjectShort(l.subject))
        }
        append(list.joinToString("/"))
    }.take(40)
    val qr = runCatching { com.qinghe.timetable.Qr.matrixFor(text) }.getOrNull()
    return Poster.renderShareCard(cfg, state.day, rows, times, qr)
}


/** 系统打印：把当前海报/课表交给 Android PrintManager */
fun printPoster(ctx: Context, cfg: PosterConfig, data: TimetableData) {
    try {
        val pm = ctx.getSystemService(Context.PRINT_SERVICE) as android.print.PrintManager
        val adapter = object : android.print.PrintDocumentAdapter() {
            private lateinit var job: android.print.PrintDocumentInfo
            override fun onLayout(old: android.print.PrintAttributes?, new: android.print.PrintAttributes?,
                                  cancellationSignal: android.os.CancellationSignal?, callback: LayoutResultCallback, extras: android.os.Bundle?) {
                job = android.print.PrintDocumentInfo.Builder("青禾课表")
                    .setContentType(android.print.PrintDocumentInfo.CONTENT_TYPE_DOCUMENT).build()
                callback.onLayoutFinished(job, true)
            }
            override fun onWrite(pages: Array<out android.print.PageRange>?, destination: android.os.ParcelFileDescriptor,
                                 cancellationSignal: android.os.CancellationSignal?, callback: WriteResultCallback) {
                try {
                    val bmp = com.qinghe.timetable.export.Poster.render(cfg)
                    val pdf = com.qinghe.timetable.export.Exporter.pdfFromBitmap(bmp)
                    android.os.ParcelFileDescriptor.AutoCloseOutputStream(destination).use { it.write(pdf) }
                    callback.onWriteFinished(arrayOf(android.print.PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.message)
                }
            }
        }
        pm.print("青禾课表", adapter, android.print.PrintAttributes.Builder()
            .setMediaSize(android.print.PrintAttributes.MediaSize.ISO_A4).build())
    } catch (e: Exception) {
        toast(ctx, "打印失败：" + (e.message ?: "系统不支持"))
    }
}

fun exportBackup(ctx: Context, data: TimetableData) {
    val json = data.toJson().toString(2)
    val appCtx = ctx.applicationContext
    CoroutineScope(Dispatchers.Default).launch {
        try {
            val saved = FileSaver.saveBytes(appCtx, "课程表备份.json", "application/json", json.toByteArray(Charsets.UTF_8))
            if (saved != null) toast(appCtx, "已保存到 $saved（导入请到工具 → 备份与恢复）")
            else toast(appCtx, "备份导出失败：无法写入保存位置")
        } catch (t: Throwable) {
            toast(appCtx, "备份导出失败：" + (t.message ?: "请重试"))
        }
    }
}
