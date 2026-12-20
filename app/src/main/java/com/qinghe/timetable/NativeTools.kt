package com.qinghe.timetable

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** 原生工具箱列表：把工具入口放到原生侧，点开后回到网页执行对应工具。 */
class NativeTools : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Color(0xFF2D6CF6))) {
                ToolsScreen { key ->
                    val data = Intent().putExtra("tool", key)
                    setResult(RESULT_OK, data)
                    finish()
                }
            }
        }
    }
}

data class ToolItem(val key: String, val title: String, val desc: String)

val NATIVE_TOOLS = listOf(
    ToolItem("search", "课程搜索", "按科目、老师、教室找课"),
    ToolItem("stats", "课时统计", "各科每周课时分布"),
    ToolItem("pomodoro", "专注计时", "25 分钟番茄钟"),
    ToolItem("todos", "作业清单", "记下要交的作业"),
    ToolItem("exams", "考试倒计时", "重要日期提醒"),
    ToolItem("weektype", "单双周", "当前是单周还是双周"),
    ToolItem("copytext", "复制课表", "一键复制成文字发给同学"),
    ToolItem("backup", "备份与恢复", "换手机不丢数据"),
    ToolItem("theme", "莫奈取色", "换个配色整个 App 都变"),
    ToolItem("dark", "深色模式", "夜里看不刺眼"),
    ToolItem("guide", "新手引导", "再看一次用法"),
    ToolItem("about", "关于与更新", "版本和更新日志"),
    ToolItem("periods", "节次设置", "加晚自习、改上课时间"),
    ToolItem("subcolors", "科目颜色", "每科配一个颜色"),
    ToolItem("grades", "成绩记录", "记分数、算平均"),
    ToolItem("profiles", "班级切换", "多张课表分开存"),
    ToolItem("teachers", "老师快捷", "选科目自动带出老师"),
    ToolItem("checkin", "学习打卡", "连续打卡天数"),
    ToolItem("trend", "成绩趋势", "看分数怎么走"),
    ToolItem("speak", "朗读课表", "把今天念出来"),
    ToolItem("today-left", "还要上几节", "距离放学还有多久"),
    ToolItem("weather", "天气", "今天穿什么、带不带伞"),
    ToolItem("remind", "上课提醒", "课前几分钟弹通知"),
    ToolItem("progress", "课程进度", "每科讲到哪了"),
    ToolItem("template", "课表模板", "常规周 / 考试周分开存"),
    ToolItem("swap-log", "换课记录", "搬过的课可撤销"),
    ToolItem("share-code", "共享课表", "生成课表码发给同学"),
    ToolItem("report", "成绩单", "汇总并导出"),
    ToolItem("calendar", "学期日历", "考试和假期标记"),
    ToolItem("wallpaper", "课表壁纸", "设成手机壁纸"),
    ToolItem("focus-stats", "学习时长", "专注记录统计"),
    ToolItem("dark-theme", "深色主题", "五套深色配色"),
    ToolItem("check-update", "检查更新", "看看有没有新版本"),
    ToolItem("quick-panel", "快捷编辑", "批量改科目、增删行")
)

@Composable
fun ToolsScreen(onPick: (String) -> Unit) {
    Surface(color = Color(0xFFF8F9FD), modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp, 18.dp, 16.dp, 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Column {
                    Text("工具箱", fontSize = 12.sp, color = Color(0xFF566079))
                    Spacer(Modifier.height(2.dp))
                    Text(NATIVE_TOOLS.size.toString() + " 个工具", fontSize = 24.sp,
                        fontWeight = FontWeight.Bold, color = Color(0xFF17203A))
                    Text("原生列表 · 点击后打开对应工具", fontSize = 12.sp, color = Color(0xFF566079))
                }
            }
            items(NATIVE_TOOLS) { tool ->
                Surface(
                    color = Color(0xFFFDFDFF),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().clickable { onPick(tool.key) }
                ) {
                    Row(
                        Modifier.padding(16.dp, 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(tool.title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF17203A))
                            Text(tool.desc, fontSize = 12.sp, color = Color(0xFF566079))
                        }
                        Text("›", fontSize = 22.sp, color = Color(0xFFA9B2C6))
                    }
                }
            }
        }
    }
}
