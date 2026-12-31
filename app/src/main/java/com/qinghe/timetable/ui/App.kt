package com.qinghe.timetable.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.qinghe.timetable.data.*
import com.qinghe.timetable.platform.WidgetUpdater
import com.qinghe.timetable.reminder.TimetableReminder

/** 应用外壳：主题、底部导航、各页签切换、全局工具弹层 */
@Composable
fun AppShell(store: TimetableStore, actions: TimetableActions, tab: Int, onTab: (Int) -> Unit) {
    var version by remember { mutableIntStateOf(store.version) }
    DisposableEffect(Unit) {
        val l: () -> Unit = { version = store.version }
        store.addListener(l)
        onDispose { store.removeListener(l) }
    }
    val data = remember(version) { store.data }
    val s = data.settings
    val scheme = Monet.scheme(if (s.dark) s.darkSeed else s.seed, s.dark)
    val colorScheme = remember(s.seed, s.darkSeed, s.dark) { iosColorScheme(scheme, s.dark) }

    var day by remember { mutableIntStateOf(1) }
    var weekOffset by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        val st = TimetableState(s)
        if (st.todayDay in 1..5) {
            day = st.todayDay
            weekOffset = st.todayOffset()
        } else {
            day = 1
            weekOffset = st.todayOffset() + 1
        }
    }
    val state = remember(s, day, weekOffset, version) { TimetableState(s, day, weekOffset) }

    val ctx = LocalContext.current
    var dismissedTag by remember {
        mutableStateOf(com.qinghe.timetable.data.MirrorPrefs.dismissedTag(ctx))
    }
    var updateNotice by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        try {
            com.qinghe.timetable.data.MirrorPrefs.init(ctx)
            if (s.autoUpdate && System.currentTimeMillis() - com.qinghe.timetable.data.MirrorPrefs.lastCheck(ctx) > 24 * 3600 * 1000L
                && com.qinghe.timetable.data.MirrorPrefs.lastTag(ctx) != dismissedTag) {
                val r = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    com.qinghe.timetable.platform.UpdateChecker.fetchLatest(
                        com.qinghe.timetable.data.MirrorPrefs.source,
                        com.qinghe.timetable.data.MirrorPrefs.prefix
                    )
                }
                if (r != null) {
                    com.qinghe.timetable.data.MirrorPrefs.remember(ctx, r.tag)
                    if (com.qinghe.timetable.platform.UpdateChecker.compare(r.version, com.qinghe.timetable.AppInfo.VERSION) > 0) {
                        updateNotice = "发现新版本 v${r.version}"
                    }
                }
            }
        } catch (_: Exception) {}
    }

    var sheet by remember { mutableStateOf<String?>(null) }
    var detailKey by remember { mutableStateOf<String?>(null) }
    var editKey by remember { mutableStateOf<String?>(null) }
    var confirmClear by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(version, data) {
        WidgetUpdater.refresh(ctx, data, state)
        TimetableReminder.reschedule(ctx, data)
    }

    val baseDensity = LocalDensity.current
    val fontDensity = if (s.regularFont) Density(baseDensity.density, 1f) else baseDensity

    MaterialTheme(colorScheme = colorScheme, typography = QhTypography, shapes = QhShapes) {
        CompositionLocalProvider(LocalDensity provides fontDensity) {
            Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
                Box(Modifier.fillMaxSize().statusBarsPadding()) {
                    AnimatedContent(
                        targetState = tab,
                        transitionSpec = {
                            val dir = if (targetState > initialState) 1 else -1
                            (fadeIn(tween(220)) + slideInHorizontally(tween(300)) { dir * it / 12 }) togetherWith
                                (fadeOut(tween(160)) + slideOutHorizontally(tween(240)) { -dir * it / 12 })
                        },
                        label = "tabContent",
                        modifier = Modifier.fillMaxSize()
                    ) { current -> when (current) {
                        0 -> TodayScreen(
                            data, state,
                            onOpenLesson = { d, p -> detailKey = "$d-$p" },
                            onEditLesson = { d, p -> editKey = "$d-$p" },
                            onPrevWeek = { weekOffset -= 1 },
                            onNextWeek = { weekOffset += 1 },
                            onSearch = { sheet = "search" },
                            onAdd = { d -> editKey = "$d-${s.periods.firstOrNull()?.id ?: "p1"}" },
                            onPickDay = { day = it },
                            onOpenExam = { sheet = "exams" },
                            onOpenDailyQuote = { sheet = "daily-quote" }
                        )
                        1 -> WeekScreen(
                            data, state,
                            onPrevWeek = { weekOffset -= 1 },
                            onNextWeek = { weekOffset += 1 },
                            onOpenLesson = { detailKey = it },
                            onEditLesson = { editKey = it },
                            onQuickPanel = { sheet = "periods" },
                            onSetMode = { actions.setViewMode(it) }
                        )
                        2 -> ExportScreen(data, state, onOpenSettings = { sheet = "poster-edit" },
                            onQuickPanel = { sheet = "periods" }, onBackup = { sheet = "backup" },
                            onPickStyle = { actions.setStyle(it) })
                        3 -> ToolsScreen(data) { sheet = it }
                        4 -> MeScreen(data, state, onOpenTool = { sheet = it })
                    } }
                }
                updateNotice?.let { note ->
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                            .padding(top = 8.dp, start = 16.dp, end = 16.dp)
                            .clickable { updateNotice = null; sheet = "check-update" }
                    ) {
                        Row(Modifier.padding(start = 14.dp, end = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                note, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            TextButton(onClick = {
                                val tag = com.qinghe.timetable.data.MirrorPrefs.lastTag(ctx)
                                dismissedTag = tag
                                com.qinghe.timetable.data.MirrorPrefs.dismiss(ctx, tag)
                                updateNotice = null
                            }) { Text("忽略") }
                        }
                    }
                }
                if (sheet == null && detailKey == null && editKey == null) {
                    Box(Modifier.align(Alignment.BottomCenter).navigationBarsPadding()) {
                        BottomBar(tab, onTab)
                    }
                }
            }
        }
    }

    detailKey?.let { key ->
        LessonDetailSheet(key, data, state, onDismiss = { detailKey = null },
            onEdit = { detailKey = null; editKey = key },
            onClear = { confirmClear = key },
            onProgress = { actions.setProgress(key, it) },
            onMove = { pair ->
                val (from, to) = pair.split("->")
                actions.swapLessons(from, to)
                detailKey = null
            })
    }
    editKey?.let { key ->
        LessonEditSheet(
            key, data, state, actions,
            onDismiss = { editKey = null }
        )
    }
    confirmClear?.let { key ->
        QhConfirm("清空这节课？", "清空后这一格会变成空课，可以重新添加。",
            onOk = { actions.clearLesson(key); confirmClear = null; detailKey = null },
            onCancel = { confirmClear = null })
    }
    sheet?.let { key ->
        ToolSheet(key, data, state, actions,
            onDismiss = { sheet = null },
            onNavigate = {
                if (it.startsWith("lesson:")) detailKey = it.removePrefix("lesson:")
                else sheet = it
            })
    }
}
