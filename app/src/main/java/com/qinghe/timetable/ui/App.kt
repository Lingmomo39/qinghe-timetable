package com.qinghe.timetable.ui

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.qinghe.timetable.data.*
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
        qhColorScheme(Monet.scheme(if (s.dark) s.darkSeed else s.seed, s.dark), s.dark)
    }

    var day by remember { mutableIntStateOf(1) }
    var weekOffset by remember { mutableIntStateOf(0) }
    // 启动时定位到今天的星期与本周
    LaunchedEffect(Unit) {
        val st = TimetableState(s)
        day = st.todayDay.takeIf { it in 1..5 } ?: 1
        weekOffset = st.todayOffset()
    }
    val state = remember(s, day, weekOffset, version) { TimetableState(s, day, weekOffset) }

    // 全局弹层状态
    var sheet by remember { mutableStateOf<String?>(null) }
    var detailKey by remember { mutableStateOf<String?>(null) }
    var editKey by remember { mutableStateOf<String?>(null) }
    var confirmClear by remember { mutableStateOf<String?>(null) }
    val backdrop = rememberAppBackdrop()
    Glass.enabled = s.liquidGlass

    MaterialTheme(colorScheme = colorScheme) {
        // 内容层铺满整屏（各页面自己留了底部空间），底部导航浮在内容之上，
        // 这样液态玻璃才能采样到内容层的画面。
        Box(Modifier.fillMaxSize().background(palette.bg)) {
            Box(Modifier.fillMaxSize().captureBackdrop(backdrop)) {
                when (tab) {
                    0 -> TodayScreen(
                        data, state,
                        onOpenLesson = { d, p -> detailKey = "$d-$p" },
                        onEditLesson = { d, p -> editKey = "$d-$p" },
                        onPrevWeek = { weekOffset -= 1 },
                        onNextWeek = { weekOffset += 1 },
                        onSearch = { sheet = "search" },
                        onAdd = { d -> editKey = "$d-${s.periods.firstOrNull()?.id ?: "p1"}" },
                        onPickDay = { day = it }
                    )
                    1 -> WeekScreen(
                        data, state,
                        onPrevWeek = { weekOffset -= 1 },
                        onNextWeek = { weekOffset += 1 },
                        onOpenLesson = { detailKey = it },
                        onEditLesson = { editKey = it },
                        onQuickPanel = { sheet = "quick-panel" },
                        onSetMode = { actions.setViewMode(it) }
                    )
                    2 -> ExportScreen(data, state, onOpenSettings = { sheet = "poster-edit" },
                        onQuickPanel = { sheet = "quick-panel" }, onBackup = { sheet = "backup" },
                        onPickStyle = { actions.setStyle(it) })
                    3 -> ToolsScreen(data) { sheet = it }
                    4 -> MeScreen(data, state, onOpenTool = { sheet = it })
                }
            }
            if (sheet == null && detailKey == null && editKey == null) {
                Box(Modifier.align(Alignment.BottomCenter).navigationBarsPadding()) {
                    BottomBar(tab, onTab, backdrop)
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
            ToolSheet(key, data, state, actions, palette, onDismiss = { sheet = null }, onNavigate = { sheet = it })
        }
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
