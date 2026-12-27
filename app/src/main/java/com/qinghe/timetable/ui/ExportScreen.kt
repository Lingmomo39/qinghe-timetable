package com.qinghe.timetable.ui

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Poster.STYLES.forEach { (k, style) ->
                    FilterChip(
                        selected = data.settings.posterStyle == k,
                        onClick = { onPickStyle(k) },
                        label = { Text(style.name, fontSize = 13.sp) }
                    )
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
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QhBtn("PNG 图片", Modifier.weight(1f)) { asyncExport(ctx, cfg, data, state, "png") }
                    QhBtn("PDF 文档", Modifier.weight(1f), filled = false) { asyncExport(ctx, cfg, data, state, "pdf") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QhBtn("Excel 表格", Modifier.weight(1f), filled = false) { asyncExport(ctx, cfg, data, state, "xlsx") }
                    QhBtn("Word 文档", Modifier.weight(1f), filled = false) { asyncExport(ctx, cfg, data, state, "docx") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QhBtn("网页 HTML", Modifier.weight(1f), filled = false) { asyncExport(ctx, cfg, data, state, "html") }
                    QhBtn("CSV 文本", Modifier.weight(1f), filled = false) { asyncExport(ctx, cfg, data, state, "csv") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QhBtn("Word .doc", Modifier.weight(1f), filled = false) { asyncExport(ctx, cfg, data, state, "doc") }
                    QhBtn("分享卡 · 二维码", Modifier.weight(1f), filled = false) {
                        asyncExport(ctx, cfg, data, state, "share")
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QhBtn("系统打印", Modifier.weight(1f), filled = false) { printPoster(ctx, cfg, data) }
                    QhBtn("备份导出", Modifier.weight(1f), filled = false) { exportBackup(ctx, data) }
                }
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
    ctx: Context, cfg: PosterConfig, data: TimetableData, state: TimetableState, kind: String
) {
    val appCtx = ctx.applicationContext
    toast(appCtx, "正在生成…")
    CoroutineScope(Dispatchers.Default).launch {
        try {
            when (kind) {
                "png", "pdf" -> exportImage(appCtx, cfg, data, state, kind)
                "share" -> {
                    val bmp = shareCardBitmap(data, state)
                    FileSaver.saveBitmap(appCtx, "课程表分享卡.png", bmp)
                    toast(appCtx, "已保存到 下载/课程表分享卡.png")
                }
                else -> {
                    exportText(appCtx, data, state, kind)
                    toast(appCtx, "已保存到 下载/${exportFileName(data, state, kind)}")
                }
            }
        } catch (t: Throwable) {
            toast(appCtx, "导出失败：" + (t.message ?: "请重试"))
        }
    }
}

private fun exportFileName(data: TimetableData, state: TimetableState, kind: String): String =
    "课程表-${state.weekNo}周.$kind"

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

fun exportImage(ctx: Context, cfg: PosterConfig, data: TimetableData, state: TimetableState, kind: String) {
    val bmp = when (data.settings.viewMode) {
        "time" -> Poster.renderTimeTable(cfg)
        "mix" -> Poster.renderMix(cfg)
        else -> Poster.render(cfg)
    }
    if (kind == "png") {
        FileSaver.saveBitmap(ctx, "课程表-${state.weekNo}周.png", bmp)
        toast(ctx, "已保存到 下载/课程表-${state.weekNo}周.png")
    } else {
        val pdf = com.qinghe.timetable.export.Exporter.pdfFromBitmap(bmp)
        FileSaver.saveBytes(ctx, "课程表-${state.weekNo}周.pdf", "application/pdf", pdf)
        toast(ctx, "已保存到 下载/课程表-${state.weekNo}周.pdf")
    }
}

fun exportText(ctx: Context, data: TimetableData, state: TimetableState, kind: String) {
    val cfg = buildPosterConfig(data, state)
    val style = Poster.STYLES[data.settings.posterStyle] ?: Poster.STYLES["sakura"]!!
    val th = Poster.THEMES[style.palette] ?: Poster.THEMES["sakura"]!!
    val week = state.weekNo
    when (kind) {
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
    }
    toast(ctx, "已保存到 下载/课程表-${week}周.$kind")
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
    FileSaver.saveBytes(ctx, "课程表备份.json", "application/json", json.toByteArray(Charsets.UTF_8))
    toast(ctx, "已保存到 下载/课程表备份.json（导入请到工具 → 备份与恢复）")
}
