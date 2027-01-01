package com.qinghe.timetable.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.qinghe.timetable.data.*

@Composable
fun MeScreen(
    data: TimetableData,
    state: TimetableState,
    onOpenTool: (String) -> Unit,
    onSetGlassUi: (Boolean) -> Unit = {}
) {
    val s = data.settings
    val listState = rememberLazyListState()
    LazyColumn(
        modifier = Modifier.fillMaxSize().qhScrollbar(listState),
        state = listState,
        contentPadding = QhPagePadding,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item { QhScreenTitle(title = "我的", subtitle = s.school) }
        item {
            QhCard(Modifier.fillMaxWidth(), onClick = { onOpenTool("profile") }) {
                Row(
                    Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(48.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(24.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            s.avatar.ifEmpty { s.nickname.take(1) },
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(s.nickname, style = MaterialTheme.typography.titleLarge)
                        Text(
                            "${s.klass} · 第 ${state.weekNo} 周",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                    Icon(Icons.Outlined.ChevronRight, contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                }
            }
        }
        item { QhSection("外观") }
        item {
            QhCard(Modifier.fillMaxWidth()) {
                QhTile("主题配色", "选一个种子色", Icons.Outlined.Palette) { onOpenTool("theme") }
                QhRowDivider()
                QhTile("深色模式", if (s.dark) "深色" else "浅色", Icons.Outlined.DarkMode) { onOpenTool("dark") }
                QhRowDivider()
                QhTile("字体大小", if (s.regularFont) "常规字体" else "跟随系统", Icons.Outlined.FormatSize) { onOpenTool("font") }
                QhRowDivider()
                QhSwitchTile(
                    "液态玻璃界面",
                    if (s.glassUi) "开：光斑背景、模糊与折射的玻璃卡片和底栏"
                    else "关：暖中性实色界面，无光斑与渐变",
                    Icons.Outlined.BlurOn, s.glassUi
                ) { onSetGlassUi(!s.glassUi) }
                QhRowDivider()
                QhTile("新手引导", "重新看一遍用法", Icons.Outlined.HelpOutline) { onOpenTool("guide") }
            }
        }
        item { QhSection("课表") }
        item {
            QhCard(Modifier.fillMaxWidth()) {
                QhTile("个人资料", "昵称、头像、学校、班级", Icons.Outlined.Person) { onOpenTool("profile") }
                QhRowDivider()
                QhTile("班级切换", "多张课表分开存", Icons.Outlined.People) { onOpenTool("profiles") }
            }
        }
        item { QhSection("通用") }
        item {
            QhCard(Modifier.fillMaxWidth()) {
                QhTile(
                    "检查更新",
                    "当前 v${com.qinghe.timetable.AppInfo.VERSION}",
                    Icons.Outlined.SystemUpdate
                ) { onOpenTool("check-update") }
                QhRowDivider()
                QhTile(
                    "下载镜像源",
                    "当前：" + com.qinghe.timetable.platform.GithubMirror.sourceOf(
                        com.qinghe.timetable.data.MirrorPrefs.source
                    ).label,
                    Icons.Outlined.Download
                ) { onOpenTool("mirror") }
                QhRowDivider()
                QhSwitchTile(
                    "自动检查更新", "每天最多检查一次",
                    Icons.Outlined.Update, s.autoUpdate
                ) { onOpenTool("auto-update") }
            }
        }
        item {
            QhCard(Modifier.fillMaxWidth()) {
                QhTile(
                    "关于与更新日志", "v${com.qinghe.timetable.AppInfo.VERSION}",
                    Icons.Outlined.Info
                ) { onOpenTool("about") }
                QhRowDivider()
                QhTile("开源声明", "本应用使用的开源组件与许可", Icons.Outlined.Lock) { onOpenTool("open-source") }
            }
        }
    }
}
