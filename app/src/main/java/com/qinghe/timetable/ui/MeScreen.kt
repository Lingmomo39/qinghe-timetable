package com.qinghe.timetable.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qinghe.timetable.data.*
import com.kyant.backdrop.Backdrop

@Composable
fun MeScreen(
    data: TimetableData,
    state: TimetableState,
    backdrop: Backdrop,
    onOpenTool: (String) -> Unit
) {
    val s = data.settings
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp, 10.dp, 16.dp, 110.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Column(Modifier.padding(top = 4.dp)) {
                Text("我的", fontSize = 32.sp, fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface)
                Text(s.school, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            IosGroupCard(backdrop = backdrop) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(56.dp).background(
                            Brush.linearGradient(listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.tertiary
                            )), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(s.avatar.ifEmpty { s.nickname.take(1) }, fontSize = 24.sp, fontWeight = FontWeight.SemiBold,
                            color = Color.White)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(s.nickname, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                        Text("${s.klass} · 第 ${state.weekNo} 周", fontSize = 12.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = { onOpenTool("profile") }) { Text("编辑") }
                }
            }
        }
        item { Text("外观", fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 14.dp, start = 6.dp, bottom = 6.dp)) }
        item {
            IosGroupCard(backdrop = backdrop) {
                QhTile("主题配色", "莫奈取色", "◐") { onOpenTool("theme") }
                IosRowDivider()
                QhTile("深色模式", if (s.dark) "深色" else "浅色", "☾") { onOpenTool("dark") }
                IosRowDivider()
                QhTile("新手引导", "重新看一遍用法", "?") { onOpenTool("guide") }
            }
        }
        item { Text("课表", fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 14.dp, start = 6.dp, bottom = 6.dp)) }
        item {
            IosGroupCard(backdrop = backdrop) {
                QhTile("个人资料", "昵称、头像、学校、班级", "✎") { onOpenTool("profile") }
                IosRowDivider()
                QhTile("班级切换", "多张课表分开存", "▦") { onOpenTool("profiles") }
            }
        }
        item { Text("通用", fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 14.dp, start = 6.dp, bottom = 6.dp)) }
        item {
            IosGroupCard(backdrop = backdrop) {
                QhTile("检查更新", "当前 v${com.qinghe.timetable.AppInfo.VERSION}", "⇧") { onOpenTool("check-update") }
                IosRowDivider()
                QhTile("下载镜像源", "加速更新包下载：" + com.qinghe.timetable.platform.GithubMirror.sourceOf(
                    com.qinghe.timetable.data.MirrorPrefs.source).label, "⇩"
                ) { onOpenTool("mirror") }
                IosRowDivider()
                QhSwitchTile("自动检查更新", "每天最多检查一次", s.autoUpdate) { onOpenTool("auto-update") }
            }
        }
        item {
            IosGroupCard(backdrop = backdrop) {
                QhTile("关于与更新日志", "v${com.qinghe.timetable.AppInfo.VERSION}", "i") { onOpenTool("about") }
                IosRowDivider()
                QhTile("开源声明", "本应用使用的开源组件与许可", "©") { onOpenTool("open-source") }
            }
        }
    }
}
