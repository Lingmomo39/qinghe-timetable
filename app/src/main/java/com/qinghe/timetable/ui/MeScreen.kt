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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qinghe.timetable.data.*

@Composable
fun MeScreen(
    data: TimetableData,
    state: TimetableState,
    onOpenTool: (String) -> Unit
) {
    val s = data.settings
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp, 10.dp, 16.dp, 110.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            QhTopBar("个人中心", "我的", s.school)
        }
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(56.dp).background(MaterialTheme.colorScheme.primary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(s.avatar.ifEmpty { s.nickname.take(1) }, fontSize = 22.sp, fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimary)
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
        item { QhSection("设置") }
        item { QhTile("个人资料", "昵称、头像、学校、班级", "✎") { onOpenTool("profile") } }
        item { QhTile("主题配色", "莫奈取色", "◐") { onOpenTool("theme") } }
        item { QhTile("深色模式", if (s.dark) "已开启" else "跟随浅色", "☾") { onOpenTool("dark") } }
        item { QhTile("新手引导", "重新看一遍用法", "?") { onOpenTool("guide") } }
        item { QhTile("关于与更新日志", "v${com.qinghe.timetable.AppInfo.VERSION}", "i") { onOpenTool("about") } }
        item { QhTile("检查更新", "当前 v${com.qinghe.timetable.AppInfo.VERSION} · 点击检查新版本", "⇧") { onOpenTool("check-update") } }
        item {
            QhTile("下载镜像源", "加速更新包下载：" + com.qinghe.timetable.platform.GithubMirror.sourceOf(
                com.qinghe.timetable.data.MirrorPrefs.source).label, "⇩"
            ) { onOpenTool("mirror") }
        }
        item { QhTile("开源声明", "本应用使用的开源组件与许可", "©") { onOpenTool("open-source") } }
    }
}
