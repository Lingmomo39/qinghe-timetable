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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Print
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
    onPickStyle: (String) -> Unit,
    version: Int = 0
) {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    // version：数据是同一个可变对象，改课 / 改标题 / 改画风后要靠它触发重算与重绘
    val cfg = remember(version, data, state.weekNo, state.weekType, data.settings.posterStyle,
        data.settings.viewMode, data.settings.posterTitle, data.settings.posterDecor) {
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
            val bmp = withContext(Dispatchers.Default) { renderPosterBitmap(data, cfg) }
            preview = bmp
        }

    val listState = rememberLazyListState()
    LazyColumn(
        modifier = Modifier.fillMaxSize().qhScrollbar(listState),
        state = listState,
        contentPadding = QhPagePadding,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            QhScreenTitle(
                title = when (data.settings.viewMode) {
                    "time" -> "时刻表"; "mix" -> "混合表"; else -> "课程表"
                },
                subtitle = "点预览图可改格子，选好风格与格式后导出"
            ) {
                TextButton(onClick = onOpenSettings) { Text("编辑海报") }
            }
        }
        item {
            QhCard(Modifier.fillMaxWidth(), onClick = onOpenSettings) {
                val bmp = preview
                if (bmp != null) {
                    androidx.compose.foundation.Image(
                        bitmap = bmp.asImageBitmap(), contentDescription = "课表预览",
                        modifier = Modifier.fillMaxWidth().padding(8.dp),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }
        }
        item { QhSection("海报风格") }
        item {
            QhCard(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.horizontalScroll(rememberScrollState()).padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Poster.STYLES.forEach { (k, style) ->
                        QhChoiceChip(style.name, selected = data.settings.posterStyle == k) { onPickStyle(k) }
                    }
                }
            }
        }
        item {
            val cur = Poster.STYLES[data.settings.posterStyle] ?: Poster.STYLES["sakura"]!!
            Text(
                "当前选择：${cur.name}。风格会用于导出的海报与打印预览。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp)
            )
        }
        item { QhSection("导出格式") }
        item {
            val formats = listOf(
                "png" to "PNG 图片", "pdf" to "PDF 文档",
                "xlsx" to "Excel 表格", "docx" to "Word 文档",
                "html" to "网页 HTML", "csv" to "CSV 文本",
                "doc" to "Word .doc", "share" to "分享卡"
            )
            QhCard(Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(4.dp)) {
                    formats.chunked(2).forEach { row ->
                        Row(Modifier.fillMaxWidth()) {
                            row.forEach { (k, label) ->
                                val on = kind == k
                                Row(
                                    Modifier
                                        .weight(1f)
                                        .clickable { kind = k }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(selected = on, onClick = { kind = k })
                                    Text(label, style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                            if (row.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
        item {
            val curName = mapOf(
                "png" to "PNG 图片", "pdf" to "PDF 文档", "xlsx" to "Excel 表格",
                "docx" to "Word 文档", "html" to "网页 HTML", "csv" to "CSV 文本",
                "doc" to "Word .doc", "share" to "分享卡"
            )[kind] ?: "PNG 图片"
            Text(
                "将导出：$curName · 保存到 $saveLabel",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp)
            )
        }
        item {
            QhBtn("确认导出", Modifier.fillMaxWidth()) {
                asyncExport(ctx, cfg, data, state, kind, saveLabel)
            }
        }
        item { QhSection("保存位置") }
        item {
            QhCard(Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(14.dp)) {
                    Text(
                        if (saveCustom) saveLabel else "下载文件夹",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        if (saveCustom) "导出文件保存到这个文件夹" else "手机「下载」文件夹，系统默认位置",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                    Row(
                        Modifier.fillMaxWidth().padding(top = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QhBtn("选择保存文件夹", Modifier.weight(1f), filled = false) {
                            dirPicker.launch(null)
                        }
                        QhBtn("恢复默认下载位置", Modifier.weight(1f), filled = false, enabled = saveCustom) {
                            ExportPrefs.clear(ctx)
                            saveLabel = "下载"
                            saveCustom = false
                            toast(ctx, "已恢复保存到下载文件夹")
                        }
                    }
                }
            }
        }
        item { QhSection("其他") }
        item {
            QhCard(Modifier.fillMaxWidth()) {
                QhTile("系统打印", "交给系统打印服务", Icons.Outlined.Print) { printPoster(ctx, cfg, data) }
                QhRowDivider()
                QhTile("备份导出", "保存一份 JSON 备份", Icons.Outlined.Backup) { exportBackup(ctx, data) }
                QhRowDivider()
                QhTile("备份与恢复", "导入或导出完整数据", Icons.Outlined.FolderOpen) { onBackup() }
            }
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
    // 海报固定 8 行，对应节次列表里的第 1~8 节（索引 1..8，跳过 p0 早读），与旧网页版一致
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

fun exportImage(ctx: Context, cfg: PosterConfig, data: TimetableData, state: TimetableState, kind: String): String? {
    val bmp = renderPosterBitmap(data, cfg)
    return if (kind == "png") {
        FileSaver.saveBitmap(ctx, "课程表-${state.weekNo}周.png", bmp)
    } else {
        val pdf = com.qinghe.timetable.export.Exporter.pdfFromBitmap(bmp)
        FileSaver.saveBytes(ctx, "课程表-${state.weekNo}周.pdf", "application/pdf", pdf)
    }
}

/** 按当前视图模式渲染海报位图：课程表 / 时刻表 / 混合表 */
fun renderPosterBitmap(data: TimetableData, cfg: PosterConfig): android.graphics.Bitmap =
    when (data.settings.viewMode) {
        "time" -> Poster.renderTimeTable(cfg)
        "mix" -> Poster.renderMix(cfg)
        else -> Poster.render(cfg)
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
