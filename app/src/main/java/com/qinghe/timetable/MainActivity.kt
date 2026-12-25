package com.qinghe.timetable

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.OnBackPressedCallback
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import com.qinghe.timetable.data.TimetableActions
import com.qinghe.timetable.data.TimetableStore
import com.qinghe.timetable.platform.WidgetUpdater
import com.qinghe.timetable.reminder.TimetableReminder
import com.qinghe.timetable.ui.AppShell
import org.json.JSONObject

class MainActivity : ComponentActivity() {

    private var tab by mutableIntStateOf(0)
    private lateinit var store: TimetableStore
    private lateinit var actions: TimetableActions
    private var uiStarted = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CrashRecorder.install(this)
        store = TimetableStore.get(this)
        actions = TimetableActions(store)
        com.qinghe.timetable.data.MirrorPrefs.init(this)

        if (Build.VERSION.SDK_INT < 29
            && checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), 1001)
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (tab != 0) tab = 0 else finish()
            }
        })

        if (store.isMigrated()) {
            store.load()
            startUi()
        } else {
            // 旧版 WebView 数据迁移：只在升级后第一次启动做一次，失败则使用示例数据
            LegacyMigration.read(this) { legacy ->
                runOnUiThread {
                    if (legacy != null) {
                        try { store.replace(JSONObject(legacy)) } catch (_: Exception) {}
                    }
                    store.markMigrated()
                    store.load()
                    startUi()
                }
            }
        }
    }

    private fun startUi() {
        if (uiStarted) return
        uiStarted = true
        if (android.os.Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 1002)
        }
        TimetableReminder.reschedule(this, store.data)
        WidgetUpdater.refresh(this, store.data, com.qinghe.timetable.data.TimetableState(store.data.settings))
        setContent { AppShell(store, actions, tab) { tab = it } }
    }

    override fun onResume() {
        super.onResume()
        // 从系统设置授权「安装未知应用」返回后继续安装已下载的更新包
        UpdateDownloader.resumePending(this)
    }

    override fun onPause() {
        super.onPause()
        if (::store.isInitialized) store.save(notify = false)
    }
}
