package com.qinghe.timetable.ui

import android.content.Context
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
    val preview = remember(cfg) {
        when (data.settings.viewMode) {
            "time" -> Poster.renderTimeTable(cfg)
            "mix" -> Poster.renderMix(cfg)
            else -> Poster.render(cfg)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp, 10.dp, 16.dp, 110.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            val modeName = when (data.settings.viewMode) {
                "time" -> "时刻表"; "mix" -> "混合表"; else -> "课程表"
            }
            QhTopBar("导出与分享", modeName, "9 种风格 · 9 种格式") {
                TextButton(onClick = onOpenSettings) { Text("编辑", fontSize = 14.sp) }
            }
        }
        item {
            Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
                androidx.compose.foundation.Image(
                    bitmap = preview.asImageBitmap(), contentDescription = "课表预览",
                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                    contentScale = ContentScale.Fit
                )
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
        item { QhSection("导出格式") }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QhBtn("PNG 图片", Modifier.weight(1f)) { exportImage(ctx, cfg, data, state, "png") }
                    QhBtn("PDF 文档", Modifier.weight(1f), filled = false) { exportImage(ctx, cfg, data, state, "pdf") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QhBtn("Excel 表格", Modifier.weight(1f), filled = false) { exportText(ctx, data, state, "xlsx") }
                    QhBtn("Word 文档", Modifier.weight(1f), filled = false) { exportText(ctx, data, state, "docx") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QhBtn("网页 HTML", Modifier.weight(1f), filled = false) { exportText(ctx, data, state, "html") }
                    QhBtn("CSV 文本", Modifier.weight(1f), filled = false) { exportText(ctx, data, state, "csv") }
                }
                QhBtn("分享卡 · 带二维码", Modifier.fillMaxWidth(), filled = false) {
                    val bmp = shareCardBitmap(data, state)
                    FileSaver.saveBitmap(ctx, "课程表分享卡.png", bmp)
                    toast(ctx, "已保存到 下载/课程表分享卡.png")
                }
            }
        }
        item { QhSection("数据") }
        item {
            QhBtn("备份与恢复", Modifier.fillMaxWidth(), filled = false) { onBackup() }
        }
    }
}

fun toast(ctx: Context, msg: String) = Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()

fun buildPosterConfig(data: TimetableData, state: TimetableState): PosterConfig {
    val grid = mutableListOf<MutableList<String?>>()
    for (c in 0 until 5) {
        val col = mutableListOf<String?>()
        for (r in 0 until 8) {
            val p = state.periods.getOrNull(r + 1)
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
