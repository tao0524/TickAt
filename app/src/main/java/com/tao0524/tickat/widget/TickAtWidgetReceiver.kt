package com.tao0524.tickat.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.tao0524.tickat.MainActivity
import com.tao0524.tickat.R
import com.tao0524.tickat.ui.screen.settings.displaySettingsDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class TickAtWidgetReceiver : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        try {
            context.startForegroundService(
                Intent(context, WidgetUpdateService::class.java)
            )
        } catch (e: Exception) {
            // HyperOS: バックグラウンドからの起動を無視（onAppWidgetOptionsChangedで再起動される）
            // 時計の仕組みが動いていなければ、押すとアプリが開く画面を出す
            showTapToStart(context, appWidgetIds)
        }
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        try {
            context.startForegroundService(
                Intent(context, WidgetUpdateService::class.java)
            )
        } catch (e: Exception) {
            // HyperOS: バックグラウンドからの起動を無視
        }
    }fun loadWidgetIds(context: Context): List<Int> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_IDS, "") ?: ""
        if (raw.isEmpty()) return emptyList()
        return raw.split(",").mapNotNull { it.trim().toIntOrNull() }
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        context.stopService(
            Intent(context, WidgetUpdateService::class.java)
        )
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: android.os.Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        saveWidgetIds(context, listOf(appWidgetId))
        try {
            context.startForegroundService(
                Intent(context, WidgetUpdateService::class.java).apply {
                    putExtra(WidgetUpdateService.EXTRA_WIDGET_IDS, intArrayOf(appWidgetId))
                }
            )
        } catch (e: Exception) {
            // Android 12 以上では、時計の仕組みが止まっているときに、ここ（裏）からは始められない（ForegroundServiceStartNotAllowedException）。
            // アプリが止まらないように受け止める。番号は上で保存してあるので、アプリを開けば時計が始まる
            // 時計の仕組みが動いていなければ、押すとアプリが開く画面を出す（押してアプリが開くと、時計が始まる）
            showTapToStart(context, intArrayOf(appWidgetId))
        }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        super.onDeleted(context, appWidgetIds)
        removeWidgetIds(context, appWidgetIds.toList())
        val host = android.appwidget.AppWidgetHost(context, 1)
        for (id in appWidgetIds) {
            host.deleteAppWidgetId(id)
        }
    }

    companion object {
        private const val PREFS_NAME = "tickat_widget_ids"
        private const val KEY_IDS = "active_widget_ids"

        fun updateAllWidgets(context: Context) {
            context.startForegroundService(
                Intent(context, WidgetUpdateService::class.java)
            )
        }

        // 時計の仕組み（WidgetUpdateService）が動いていないときだけ、「--:--」と「タップして開始」の画面を送り、押すとアプリが開くようにする。
        // 動いているときは送らない（送ると、時計がいったん消えるため）。画面を送るのは裏からでもできる（仕組みを始める必要はない）
        fun showTapToStart(context: Context, appWidgetIds: IntArray) {
            if (WidgetUpdateService.isRunning || appWidgetIds.isEmpty()) return
            // 押したときの開き方は、時計の画面（TickAtWidget.buildViews）と同じ
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val views = RemoteViews(context.packageName, R.layout.tickat_widget_tap_to_start)
            views.setOnClickPendingIntent(R.id.widget_tap_root, pendingIntent)
            AppWidgetManager.getInstance(context).updateAppWidget(appWidgetIds, views)
        }

        fun saveWidgetIds(context: Context, newIds: List<Int>) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val existing = loadWidgetIds(context).toMutableSet()
            existing.addAll(newIds)
            prefs.edit().putString(KEY_IDS, existing.joinToString(",")).apply()
        }

        fun removeWidgetIds(context: Context, removedIds: List<Int>) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val existing = loadWidgetIds(context).toMutableSet()
            existing.removeAll(removedIds.toSet())
            prefs.edit().putString(KEY_IDS, existing.joinToString(",")).apply()
        }

        fun loadWidgetIds(context: Context): List<Int> {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val raw = prefs.getString(KEY_IDS, "") ?: ""
            if (raw.isEmpty()) return emptyList()
            val savedIds = raw.split(",").mapNotNull { it.trim().toIntOrNull() }
            val manager = AppWidgetManager.getInstance(context)
            val systemIds = manager.getAppWidgetIds(
                ComponentName(context, TickAtWidgetReceiver::class.java)
            ).toSet()
            val validIds = savedIds.filter { it in systemIds }
            if (validIds.size != savedIds.size) {
                prefs.edit().putString(KEY_IDS, validIds.joinToString(",")).apply()
            }
            return validIds
        }
    }
}