package com.qinghe.timetable.ui

import android.content.Context
import android.graphics.Bitmap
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
import androidx.compose.ui.unit.sp
import com.qinghe.timetable.data.*
import com.qinghe.timetable.platform.WidgetUpdater
import com.qinghe.timetable.reminder.TimetableReminder
import java.util.Calendar

/** 应用外壳：主题、底部导航、各页签切换、全局工具弹层 */
@Composable
fun AppShell(store: TimetableStore, actions: TimetableActions, tab: Int, onTab: (Int) -> Unit) {
    // 数据变更通过 store.version 触发重组
    var version by remember { mutableIntStateOf(store.version) }
    DisposableEffect(Unit) {
        val l: () -> Unit = { version = store.version }
        store.addListener(l)
        onDispose { store.removeListener(l) }
    }
    // version 只是用来触发重组，读取一次保证参与重组
    val data = remember(version) { store.data }
    val s = data.settings
    val palette = rememberPalette(s.seed, s.darkSeed, s.dark)
    val colorScheme = remember(s.seed, s.darkSeed, s.dark) {
        iosColorScheme(Monet.scheme(if (s.dark) s.darkSeed else s.seed, s.dark), s.dark)
    }
    val primaryColor = argb(Monet.scheme(if (s.dark) s.darkSeed else s.seed, s.dark).primary)
    val tertiaryColor = argb(Monet.scheme(if (s.dark) s.darkSeed else s.seed, s.dark).tertiary)

    var day by remember { mutableIntStateOf(1) }
    var weekOffset by remember { mutableIntStateOf(0) }
    // 启动时定位到今天的星期与本周
    LaunchedEffect(Unit) {
        val st = TimetableState(s)
        if (st.todayDay in 1..5) {
            day = st.todayDay
            weekOffset = st.todayOffset()
        } else {
            // 周末默认看下周一，而不是已经过去的周一
            day = 1
            weekOffset = st.todayOffset() + 1
        }
    }
    val state = remember(s, day, weekOffset, version) { TimetableState(s, day, weekOffset) }

    // 启动时自动检查更新（autoUpdate 开启且距上次检查超过 24 小时），有新版就弹提示
    val ctx = LocalContext.current
    var dismissedTag by remember {
        mutableStateOf(com.qinghe.timetable.data.MirrorPrefs.dismissedTag(ctx))
    }
    var showGlassDebug by remember { mutableStateOf(false) }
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
                        updateNotice = "发现新版本 v${r.version}，点此更新"
                    }
                }
            }
        } catch (_: Exception) {}
    }

    // 全局弹层状态
    var sheet by remember { mutableStateOf<String?>(null) }
    var detailKey by remember { mutableStateOf<String?>(null) }
    var editKey by remember { mutableStateOf<String?>(null) }
    var confirmClear by remember { mutableStateOf<String?>(null) }
    val backdrop = rememberAppBackdrop(s.dark)
    Glass.mode = s.glassMode
    val glassAmount = rememberGlassAmount(s.glassMode)

    // 数据或设置变化时刷新桌面小组件与上课提醒
    LaunchedEffect(version, data) {
        WidgetUpdater.refresh(ctx, data, state)
        TimetableReminder.reschedule(ctx, data)
    }

    val baseDensity = LocalDensity.current
    val fontDensity = if (s.regularFont) Density(baseDensity.density, 1f) else baseDensity

    MaterialTheme(colorScheme = colorScheme) {
        CompositionLocalProvider(LocalDensity provides fontDensity) {
        CompositionLocalProvider(
            LocalGlassAmount provides glassAmount,
            LocalGlassBackdrop provides backdrop
        ) {
        // 背景光斑单独录进 backdrop；UI 控件作为兄弟层绘制，所有玻璃消费者共享采样且互不递归。
        Box(Modifier.fillMaxSize().background(palette.bg)) {
            Box(Modifier.fillMaxSize().captureBackdrop(backdrop)) {
                AmbientBackdrop(s.dark, primaryColor, Modifier.fillMaxSize(), animate = false)
                BackgroundTint(s.dark, palette.bg)
            }
            Box(Modifier.fillMaxSize().statusBarsPadding()) {
                if (showGlassDebug) {
                    Text(
                        "玻璃：${s.glassMode} · SDK ${android.os.Build.VERSION.SDK_INT} · 底栏 ${if (Glass.enabled) "开" else "关"}",
                        fontSize = 10.sp, color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.align(Alignment.TopStart).padding(start = 12.dp, top = 8.dp)
                            .semantics { contentDescription = "glass-debug" }
                            .clickable { showGlassDebug = false }
                    )
                }
                AnimatedContent(
                    targetState = tab,
                    transitionSpec = {
                        val dir = if (targetState > initialState) 1 else -1
                        (fadeIn(tween(260)) + slideInHorizontally(tween(360)) { dir * it / 9 }) togetherWith
                            (fadeOut(tween(180)) + slideOutHorizontally(tween(300)) { -dir * it / 9 })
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
                Row(
                    Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.glassSurface(
                            shape = RoundedCornerShape(50),
                            opaqueColor = MaterialTheme.colorScheme.primaryContainer,
                            tintColor = Color.Transparent
                        ).clickable { updateNotice = null; sheet = "check-update" }
                    ) {
                        Text(note, Modifier.padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
                            fontSize = 13.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                    Spacer(Modifier.width(6.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.glassSurface(
                            shape = RoundedCornerShape(50),
                            opaqueColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            tintColor = Color.Transparent
                        ).clickable {
                            val tag = com.qinghe.timetable.data.MirrorPrefs.lastTag(ctx)
                            dismissedTag = tag
                            com.qinghe.timetable.data.MirrorPrefs.dismiss(ctx, tag)
                            updateNotice = null
                        }
                    ) {
                        Text("忽略", Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            if (sheet == null && detailKey == null && editKey == null) {
                Box(Modifier.align(Alignment.BottomCenter).navigationBarsPadding()) {
                    BottomBar(tab, onTab, backdrop)
                }
            }
            Box(
                Modifier.align(Alignment.TopStart).statusBarsPadding().size(48.dp)
                    .semantics { contentDescription = "glass-debug-toggle" }
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null
                    ) { showGlassDebug = !showGlassDebug }
            )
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
            ToolSheet(key, data, state, actions, palette,
                onDismiss = { sheet = null },
                onNavigate = {
                    if (it.startsWith("lesson:")) detailKey = it.removePrefix("lesson:")
                    else sheet = it
                })
        }
    }
}


/** 半透明色调，让 Atmosphere 光斑透出来参与玻璃折射，同时保留莫奈主题色倾向 */
@Composable
private fun BackgroundTint(dark: Boolean, tint: Color) {
    val anim by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (dark) 0.18f else 0.22f,
        animationSpec = androidx.compose.animation.core.tween(400),
        label = "bgTint"
    )
    androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
        drawRect(tint.copy(alpha = anim))
    }
}

fun qhColorScheme(scheme: Monet.Scheme, dark: Boolean): ColorScheme = if (dark) {
    darkColorScheme(
        primary = argb(scheme.primary), onPrimary = argb(scheme.onPrimary),
        primaryContainer = argb(scheme.primaryContainer), onPrimaryContainer = argb(scheme.onPrimaryContainer),
        secondary = argb(scheme.secondary), secondaryContainer = argb(scheme.secondaryContainer),
        onSecondaryContainer = argb(scheme.onSecondaryContainer),
        tertiary = argb(scheme.tertiary), tertiaryContainer = argb(scheme.tertiaryContainer),
        surface = argb(scheme.surface), surfaceVariant = argb(scheme.surfaceContainerHigh),
        surfaceContainerLow = argb(scheme.surfaceContainerLow),
        surfaceContainer = argb(scheme.surfaceContainer),
        surfaceContainerHigh = argb(scheme.surfaceContainerHigh),
        onSurface = argb(scheme.onSurface), onSurfaceVariant = argb(scheme.onSurfaceVariant),
        outline = argb(scheme.outline), outlineVariant = argb(scheme.outlineVariant),
        error = argb(scheme.error), onError = argb(scheme.onError)
    )
} else {
    lightColorScheme(
        primary = argb(scheme.primary), onPrimary = argb(scheme.onPrimary),
        primaryContainer = argb(scheme.primaryContainer), onPrimaryContainer = argb(scheme.onPrimaryContainer),
        secondary = argb(scheme.secondary), secondaryContainer = argb(scheme.secondaryContainer),
        onSecondaryContainer = argb(scheme.onSecondaryContainer),
        tertiary = argb(scheme.tertiary), tertiaryContainer = argb(scheme.tertiaryContainer),
        surface = argb(scheme.surface), surfaceVariant = argb(scheme.surfaceContainerHigh),
        surfaceContainerLow = argb(scheme.surfaceContainerLow),
        surfaceContainer = argb(scheme.surfaceContainer),
        surfaceContainerHigh = argb(scheme.surfaceContainerHigh),
        onSurface = argb(scheme.onSurface), onSurfaceVariant = argb(scheme.onSurfaceVariant),
        outline = argb(scheme.outline), outlineVariant = argb(scheme.outlineVariant),
        error = argb(scheme.error), onError = argb(scheme.onError)
    )
}
