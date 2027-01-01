package com.qinghe.timetable.ui

import androidx.compose.animation.togetherWith

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.qinghe.timetable.data.*
import java.util.Calendar

/**
 * 工具弹层总入口。
 * 每个工具都做成独立的小 Composabel，点开哪个就显示哪个，全部原生实现。
 */
@Composable
fun ToolSheet(
    key: String, data: TimetableData, state: TimetableState, actions: TimetableActions,
    version: Int = 0, onDismiss: () -> Unit, onNavigate: (String) -> Unit
) {
    val ctx = LocalContext.current
    when (key) {
        "daily-quote" -> DailyQuoteSheet(data, actions, version, onDismiss)
        "search" -> SearchSheet(data, state, onDismiss, onOpenLesson = { onNavigate("lesson:$it") })
        "stats" -> StatsSheet(data, onDismiss)
        "pomodoro" -> PomodoroSheet(actions, onDismiss)
        "todos" -> TodosSheet(data, actions, onDismiss)
        "exams" -> ExamsSheet(data, actions, onDismiss)
        "weektype" -> SimpleInfoSheet("单双周", "现在是第 ${state.weekNo} 周 · ${if (state.weekType == "odd") "单周" else "双周"}",
            "编辑课程时把「周次」设成仅单周或仅双周，这节只会在对应的周显示，全周网格会自动隐藏。", onDismiss)
        "copytext" -> CopyTextSheet(data, state, onDismiss)
        "backup" -> BackupSheet(data, actions, onDismiss, ctx)
        "theme" -> ThemeSheet(actions, data, onDismiss)
        "dark" -> DarkModeToggleSheet(actions, data, onDismiss)
        "auto-update" -> AutoUpdateSheet(actions, data, onDismiss)
        "font" -> FontSheet(actions, data, onDismiss)
        "guide" -> GuideSheet(onDismiss)
        "about" -> AboutSheet(data, onDismiss)
        "open-source" -> OpenSourceSheet(onDismiss)
        "periods" -> PeriodsSheet(data, actions, onDismiss)
        "subcolors" -> SubjectColorsSheet(data, actions, onDismiss)
        "grades" -> GradesSheet(data, actions, onDismiss)
        "profiles" -> ProfilesSheet(data, actions, onDismiss)
        "teachers" -> TeachersSheet(data, actions, onDismiss)
        "checkin" -> CheckinSheet(data, actions, onDismiss)
        "trend" -> TrendSheet(data, actions, onDismiss)
        "speak" -> SpeakSheet(data, state, onDismiss)
        "today-left" -> TodayLeftSheet(data, state, onDismiss)
        "weather" -> WeatherSheet(data, actions, onDismiss, ctx)
        "remind" -> RemindSheet(actions, onDismiss, ctx)
        "progress" -> ProgressSheet(data, onDismiss)
        "template" -> ProfilesSheet(data, actions, onDismiss)
        "swap-log" -> SwapLogSheet(data, actions, onDismiss)
        "share-code" -> ShareCodeSheet(data, actions, onDismiss, ctx)
        "report" -> ReportSheet(data, state, onDismiss, ctx)
        "calendar" -> CalendarSheet(data, state, onDismiss)
        "wallpaper" -> WallpaperSheet(data, state, onDismiss, ctx)
        "focus-stats" -> FocusStatsSheet(data, onDismiss)
        "dark-theme" -> DarkThemeSheet(actions, data, onDismiss)
        "check-update" -> UpdateSheet(onDismiss, ctx)
        "mirror" -> MirrorDialog(
            source = com.qinghe.timetable.data.MirrorPrefs.source,
            prefix = com.qinghe.timetable.data.MirrorPrefs.prefix,
            onSave = { src, pre ->
                com.qinghe.timetable.data.MirrorPrefs.save(ctx, src, pre)
                onDismiss()
            },
            onDismiss = onDismiss
        )
        "quick-panel" -> PeriodsSheet(data, actions, onDismiss)
        "profile" -> ProfileSheet(data, actions, onDismiss)
        "poster-edit" -> PosterEditSheet(data, actions, state, version, onDismiss)
        else -> SimpleInfoSheet("工具", "这个工具暂时不可用", "", onDismiss)
    }
}

@Composable
fun SheetTitle(title: String, sub: String? = null) {
    Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
    if (!sub.isNullOrEmpty()) {
        Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
fun SimpleInfoSheet(title: String, sub: String, body: String, onDismiss: () -> Unit) {
    QhSheet(onDismiss) {
        SheetTitle(title, sub)
        if (body.isNotEmpty()) Text(body, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 12.dp))
        Spacer(Modifier.height(16.dp))
        QhBtn("知道了", Modifier.fillMaxWidth()) { onDismiss() }
    }
}

@Composable
fun SimpleActionSheet(title: String, body: String, onDismiss: () -> Unit) {
    SimpleInfoSheet(title, body, "", onDismiss)
}

@Composable
fun AutoUpdateSheet(actions: TimetableActions, data: TimetableData, onDismiss: () -> Unit) {
    QhSheet(onDismiss) {
        SheetTitle("自动检查更新", "开启后每天最多联网检查一次")
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth().clickable { actions.setAutoUpdate(!data.settings.autoUpdate) }
            .padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("启动时自动检查新版本", Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
            Switch(checked = data.settings.autoUpdate, onCheckedChange = { actions.setAutoUpdate(it) })
        }
        Spacer(Modifier.height(12.dp))
        QhBtn("完成", Modifier.fillMaxWidth(), filled = false) { onDismiss() }
    }
}

/** 字体大小：使用固定字号，不受系统「字体大小」影响，避免大字体撑破布局 */
@Composable
fun FontSheet(actions: TimetableActions, data: TimetableData, onDismiss: () -> Unit) {
    QhSheet(onDismiss) {
        SheetTitle("字体大小", "界面文字大小")
        Text(
            "「常规字体」不跟随系统字体放大，避免卡片和底栏被撑破。",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp, bottom = 10.dp)
        )
        Row(Modifier.fillMaxWidth().clickable { actions.setRegularFont(!data.settings.regularFont) }
            .padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("常规字体（不跟随系统字体放大）", Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
            Switch(checked = data.settings.regularFont, onCheckedChange = { actions.setRegularFont(it) })
        }
        Spacer(Modifier.height(12.dp))
        QhBtn("完成", Modifier.fillMaxWidth(), filled = false) { onDismiss() }
    }
}

@Composable
fun GuideSheet(onDismiss: () -> Unit) {
    QhSheet(onDismiss) {
        SheetTitle("新手引导", "三步上手")
        Text("1. 今日页看今天的课，左右箭头切周次。\n2. 点课程看详情、改信息；空格子点一下就能加课。\n3. 在全周页右上角点「编辑」，批量改时间、节次和科目。",
            style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 12.dp))
        Spacer(Modifier.height(16.dp))
        QhBtn("开始使用", Modifier.fillMaxWidth()) { onDismiss() }
    }
}

/** 课程搜索 */
@Composable
fun SearchSheet(data: TimetableData, state: TimetableState, onDismiss: () -> Unit, onOpenLesson: (String) -> Unit) {
    var q by remember { mutableStateOf("") }
    val hits = remember(q, data.lessons) {
        val s = q.trim()
        if (s.isEmpty()) emptyList()
        else data.lessons.entries.filter { e ->
            val l = e.value
            listOf(subjectName(l.subject), l.teacher, l.room, l.note).any { it.contains(s) }
        }.take(30)
    }
    QhSheet(onDismiss) {
        SheetTitle("搜索课程", "按科目、老师、教室找课")
        OutlinedTextField(q, { q = it }, singleLine = true,
            placeholder = { Text("科目 / 老师 / 教室") }, modifier = Modifier.fillMaxWidth().padding(top = 10.dp))
        if (q.isNotBlank() && hits.isEmpty()) QhEmpty("没有找到「$q」相关的课")
        Column(Modifier.padding(top = 8.dp).verticalScroll(rememberScrollState())) {
            hits.forEach { (key, l) ->
                val parts = key.split("-")
                val d = parts.getOrNull(0)?.toIntOrNull() ?: 1
                val p = state.periods.firstOrNull { it.id == parts.getOrNull(1) }
                QhTile("${subjectName(l.subject)} · ${DAY_NAMES.getOrElse(d) { "" }} ${p?.label ?: ""}",
                    "${l.teacher} ${l.room}".trim(), Icons.Outlined.Search) {
                    onDismiss()
                    onOpenLesson(key)
                }
            }
        }
    }
}

/** 课时统计 */
@Composable
fun StatsSheet(data: TimetableData, onDismiss: () -> Unit) {
    val counts = data.lessons.values.groupingBy { it.subject }.eachCount().toList().sortedByDescending { it.second }
    val total = data.lessons.size
    QhSheet(onDismiss) {
        SheetTitle("课时统计", "本周共 $total 节，${counts.size} 个科目")
        Column(Modifier.padding(top = 12.dp).verticalScroll(rememberScrollState())) {
            counts.forEach { (sub, n) ->
                Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(subjectName(sub), Modifier.width(76.dp), style = MaterialTheme.typography.bodyMedium)
                    LinearProgressIndicator(
                        progress = if (total > 0) n.toFloat() / total else 0f,
                        modifier = Modifier.weight(1f), trackColor = MaterialTheme.colorScheme.surfaceContainer
                    )
                    Text("$n 节", Modifier.width(48.dp), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        QhBtn("关闭", Modifier.fillMaxWidth(), filled = false) { onDismiss() }
    }
}

/** 番茄钟 */
@Composable
fun PomodoroSheet(actions: TimetableActions, onDismiss: () -> Unit) {
    var left by remember { mutableIntStateOf(25 * 60) }
    var running by remember { mutableStateOf(false) }
    LaunchedEffect(running) {
        while (running && left > 0) {
            kotlinx.coroutines.delay(1000)
            left -= 1
        }
        if (left == 0 && running) {
            running = false
            actions.addFocus(25)
        }
    }
    QhSheet(onDismiss) {
        SheetTitle("专注计时", "25 分钟专注，结束后记入学习时长")
        Text(String.format("%02d:%02d", left / 60, left % 60), style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QhBtn(if (running) "暂停" else "开始", Modifier.weight(1f)) { running = !running }
            QhBtn("重置", Modifier.weight(1f), filled = false) { running = false; left = 25 * 60 }
        }
        Spacer(Modifier.height(10.dp))
        QhBtn("关闭", Modifier.fillMaxWidth(), filled = false) { onDismiss() }
    }
}

/** 作业清单 */
@Composable
fun TodosSheet(data: TimetableData, actions: TimetableActions, onDismiss: () -> Unit) {
    var text by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("chinese") }
    QhSheet(onDismiss) {
        SheetTitle("作业清单", "${data.todos.count { !it.done }} 项未完成")
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(text, { text = it }, placeholder = { Text("例如 数学练习册 P48") },
                singleLine = true, modifier = Modifier.weight(1f))
            QhBtn("添加") { actions.addTodo(text, subject); text = "" }
        }
        Column(Modifier.padding(top = 8.dp)) {
            data.todos.forEachIndexed { i, t ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(t.done, { actions.toggleTodo(i) })
                    Text(t.text, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium,
                        textDecoration = if (t.done) androidx.compose.ui.text.style.TextDecoration.LineThrough else null)
                    TextButton(onClick = { actions.removeTodo(i) }) { Text("删除") }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        QhBtn("关闭", Modifier.fillMaxWidth(), filled = false) { onDismiss() }
    }
}

/** 考试倒计时 */
@Composable
fun ExamsSheet(data: TimetableData, actions: TimetableActions, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    QhSheet(onDismiss) {
        SheetTitle("考试倒计时", "记下重要日期，打开就能看到还有多少天")
        val today = Calendar.getInstance()
        data.exams.sortedBy { it.date }.forEachIndexed { i, e ->
            val days = Dates.daysBetween(today, Dates.parse(e.date))
            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(e.name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    Text(e.date, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(if (days >= 0) "$days 天" else "已过", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                TextButton(onClick = { actions.removeExam(i) }) { Text("删除") }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(name, { name = it }, placeholder = { Text("考试名称") }, singleLine = true, modifier = Modifier.weight(1f))
            OutlinedTextField(date, { date = it }, placeholder = { Text("2026-12-30") }, singleLine = true, modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        QhBtn("添加日期", Modifier.fillMaxWidth()) { actions.addExam(name, date); name = ""; date = "" }
        Spacer(Modifier.height(8.dp))
        QhBtn("关闭", Modifier.fillMaxWidth(), filled = false) { onDismiss() }
    }
}

/** 复制课表 */
@Composable
fun CopyTextSheet(data: TimetableData, state: TimetableState, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val text = remember(data.lessons, state.weekNo) {
        buildString {
            append("【${data.settings.klass}】第 ${state.weekNo} 周")
            for (d in 1..5) {
                append("\n\n${DAY_NAMES[d]}：")
                state.periods.forEach { p ->
                    val l = data.lessons["$d-${p.id}"]
                    if (l != null && state.visible(l)) {
                        append("\n  ${p.label} ${p.start} ${subjectName(l.subject)}")
                        if (l.teacher.isNotEmpty()) append("（${l.teacher}）")
                    }
                }
            }
        }
    }
    QhSheet(onDismiss) {
        SheetTitle("复制课表", "纯文本，直接发微信或备忘录")
        Text(text, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 10.dp))
        QhBtn("复制", Modifier.fillMaxWidth()) {
            val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("timetable", text))
            toast(ctx, "已复制")
        }
        Spacer(Modifier.height(8.dp))
        QhBtn("关闭", Modifier.fillMaxWidth(), filled = false) { onDismiss() }
    }
}


/** 朗读课表：用系统 TextToSpeech 念出今天（选中这天）的课程 */
@Composable
fun SpeakSheet(data: TimetableData, state: TimetableState, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    var tts by remember { mutableStateOf<android.speech.tts.TextToSpeech?>(null) }
    val text = remember(data.lessons, state.day, state.weekNo) { buildSpeakText(data, state) }
    DisposableEffect(Unit) {
        tts = android.speech.tts.TextToSpeech(ctx) { }
        onDispose {
            try { tts?.stop(); tts?.shutdown() } catch (_: Exception) {}
            tts = null
        }
    }
    QhSheet(onDismiss) {
        SheetTitle("朗读课表", "把今天的课表念出来")
        Text(text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 10.dp))
        QhBtn("开始朗读", Modifier.fillMaxWidth()) {
            val t = tts
            if (t == null) { toast(ctx, "语音引擎未就绪"); return@QhBtn }
            t.language = java.util.Locale.SIMPLIFIED_CHINESE
            t.speak(text, android.speech.tts.TextToSpeech.QUEUE_FLUSH, null, "timetable")
        }
        Spacer(Modifier.height(8.dp))
        QhBtn("停止", Modifier.fillMaxWidth(), filled = false) { try { tts?.stop() } catch (_: Exception) {} }
        Spacer(Modifier.height(8.dp))
        QhBtn("关闭", Modifier.fillMaxWidth(), filled = false) { onDismiss() }
    }
}

private fun buildSpeakText(data: TimetableData, state: TimetableState): String {
    val sb = StringBuilder()
    sb.append("第 ").append(state.weekNo).append(" 周，").append(DAY_NAMES.getOrElse(state.day) { "" }).append("。")
    var count = 0
    for (p in state.periods) {
        val l = data.lessons["${state.day}-${p.id}"] ?: continue
        if (!state.visible(l)) continue
        count++
        sb.append(p.label).append("，").append(subjectName(l.subject)).append("，").append(p.start).append("。")
    }
    if (count == 0) sb.append("今天没有课。")
    return sb.toString()
}

/** 每日一句：按当天日期稳定选一句，点「换一句」可临时换下一条，支持复制 */
val DAILY_QUOTES = listOf(
    "今天多学一点，明天就少慌一点。",
    "把日子过成自己喜欢的节奏，慢一点也没关系。",
    "别急着赶路，先看清脚下的每一步。",
    "专注当下这一节课，就是最好的规划。",
    "休息不是偷懒，是为了走更远。",
    "风起时，正好把风筝放高一点。",
    "你写的每一道题，都在悄悄铺路。",
    "允许自己偶尔慢下来，但别停下。",
    "把小目标做完，大目标自然就近了。",
    "阳光会照进认真生活的每一个角落。",
    "心静一点，题就顺一点。",
    "不必和别人比，和昨天的自己比就好。",
    "今天的坚持，会在某天替你说话。",
    "书页翻过去，底气留下来。",
    "把复杂的事拆小，一步一步来。",
    "生活不只有课表，还有课间的风和晚霞。",
    "认真听一节课，比焦虑一整天有用。",
    "做得到的事，今天先做完。",
    "每一次提笔，都是向前的一小步。",
    "慢慢来，比较快。",
    "给自己一点掌声，哪怕只是按时起床。",
    "焦虑源于想太多，踏实来自做一点。",
    "保持好奇，日子每天都有新解法。",
    "把今天过好，就是对未来最好的交代。",
    "不用完美，完成就很棒。",
    "累了就歇会儿，歇完继续走。",
    "真正的进步，常常安静得不声不响。",
    "和目标之间，只差一个开始。",
    "好好吃饭，好好上课，好好长大。",
    "愿你合上书本时，心里是踏实的。",
    "不必光芒万丈，但始终温暖有光。",
    "把注意力放回自己，世界会清爽很多。"
)

/**
 * 当前该显示哪一句：按「一年中的第几天 + 累计偏移」选。
 * 今日页的引文卡片与每日一句弹层都调用这里，保证两边永远同源。
 */
fun dailyQuoteOf(offset: Int): String {
    val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
    return DAILY_QUOTES[Math.floorMod(dayOfYear + offset, DAILY_QUOTES.size)]
}

@Composable
fun DailyQuoteSheet(
    data: TimetableData, actions: TimetableActions, version: Int, onDismiss: () -> Unit
) {
    val ctx = LocalContext.current
    // 用 version 当 key：settings 是同一个可变对象，不跟着 version 重算的话「换一句」后弹层不会刷新
    val quote = remember(version) { dailyQuoteOf(data.settings.dailyQuoteOffset) }
    QhSheet(onDismiss) {
        SheetTitle("每日一句", "按日期更新，也可以手动换一句")
        Spacer(Modifier.height(14.dp))
        Box(
            Modifier.fillMaxWidth()
                .background(
                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    RoundedCornerShape(20.dp)
                )
                .padding(horizontal = 20.dp, vertical = 28.dp)
        ) {
            androidx.compose.animation.AnimatedContent(
                targetState = quote,
                transitionSpec = {
                    (androidx.compose.animation.fadeIn(androidx.compose.animation.core.tween(220)) +
                        androidx.compose.animation.slideInVertically(androidx.compose.animation.core.tween(280)) { it / 6 }) togetherWith
                        (androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(160)) +
                            androidx.compose.animation.slideOutVertically(androidx.compose.animation.core.tween(220)) { -it / 6 })
                },
                label = "dailyQuote"
            ) { q ->
                Text(
                    "“$q”",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            QhBtn("换一句", Modifier.weight(1f), filled = true) { actions.nextDailyQuote() }
            QhBtn("复制", Modifier.weight(1f), filled = false) {
                val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("每日一句", quote))
                toast(ctx, "已复制")
            }
        }
        Spacer(Modifier.height(8.dp))
        QhBtn("完成", Modifier.fillMaxWidth(), filled = false) { onDismiss() }
    }
}


/** 深色模式开关：工具栏入口直接切换 */
@Composable
fun DarkModeToggleSheet(actions: TimetableActions, data: TimetableData, onDismiss: () -> Unit) {
    QhSheet(onDismiss) {
        SheetTitle("深色模式", "夜里看不刺眼")
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth().clickable { actions.setDark(!data.settings.dark) }
            .padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("深色模式", Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
            Switch(checked = data.settings.dark, onCheckedChange = { actions.setDark(it) })
        }
        Text("深色下的主色可在「我的 → 主题配色」里再单独调整。",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))
        QhBtn("完成", Modifier.fillMaxWidth(), filled = false) { onDismiss() }
    }
}
