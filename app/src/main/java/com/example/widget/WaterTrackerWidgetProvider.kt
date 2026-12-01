package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.WaterTrackerCalculator
import com.example.data.local.DateUtils
import com.example.data.local.LifeDatabase
import com.example.data.local.PointEventEntity
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.WaterLogEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class WaterTrackerWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                updateWidgets(context, appWidgetManager, appWidgetIds)
            } finally {
                pendingResult.finish()
            }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val deltaSign = when (intent.action) {
            ACTION_ADD_GLASS -> 1
            ACTION_SUB_GLASS -> -1
            else -> 0
        }
        if (deltaSign != 0) {
            val pendingResult = goAsync()
            CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                try {
                    val prefs = UserPreferencesRepository(context).preferencesFlow.first()
                    val glassSize = prefs.waterGlassSizeMl.coerceIn(100, 1000)
                    val db = LifeDatabase.getInstance(context)
                    val today = DateUtils.todayKey()
                    val current = db.waterDao().getWaterForDate(today)?.amountMl ?: 0
                    val next = (current + deltaSign * glassSize).coerceIn(
                        WaterTrackerCalculator.MIN_WATER_ML,
                        WaterTrackerCalculator.MAX_WATER_ML
                    )
                    db.waterDao().upsertWaterLog(WaterLogEntity(date = today, amountMl = next))
                    if (current < prefs.dailyWaterGoalMl && next >= prefs.dailyWaterGoalMl) {
                        db.pointsDao().insertPointEvent(
                            PointEventEntity(
                                title = "Reached daily water goal!",
                                pointsDelta = 20,
                                category = "Nutrition",
                                date = today
                            )
                        )
                    }

                    val manager = AppWidgetManager.getInstance(context)
                    val ids = manager.getAppWidgetIds(
                        ComponentName(context, WaterTrackerWidgetProvider::class.java)
                    )
                    updateWidgets(context, manager, ids)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }

    companion object {
        const val ACTION_ADD_GLASS = "com.example.widget.ACTION_ADD_WATER_GLASS"
        const val ACTION_SUB_GLASS = "com.example.widget.ACTION_SUB_WATER_GLASS"

        fun requestUpdate(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, WaterTrackerWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isEmpty()) return
            CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                updateWidgets(context, manager, ids)
            }
        }

        private suspend fun updateWidgets(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetIds: IntArray
        ) {
            if (appWidgetIds.isEmpty()) return
            val prefs = UserPreferencesRepository(context).preferencesFlow.first()
            val db = LifeDatabase.getInstance(context)
            val today = DateUtils.todayKey()
            val waterMl = db.waterDao().getWaterForDate(today)?.amountMl ?: 0
            val goalMl = prefs.dailyWaterGoalMl.coerceAtLeast(250)
            val glassSize = prefs.waterGlassSizeMl.coerceIn(100, 1000)

            val glassesDone = WaterTrackerCalculator.glassesConsumed(waterMl, glassSize)
            val glassesGoal = WaterTrackerCalculator.goalGlasses(goalMl, glassSize)
            val pct = WaterTrackerCalculator.progressPercent(waterMl, goalMl)

            val openAppIntent = PendingIntent.getActivity(
                context,
                1001,
                Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val addIntent = PendingIntent.getBroadcast(
                context,
                1002,
                Intent(context, WaterTrackerWidgetProvider::class.java).apply {
                    action = ACTION_ADD_GLASS
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val subIntent = PendingIntent.getBroadcast(
                context,
                1003,
                Intent(context, WaterTrackerWidgetProvider::class.java).apply {
                    action = ACTION_SUB_GLASS
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            appWidgetIds.forEach { appWidgetId ->
                val views = RemoteViews(context.packageName, R.layout.widget_water_tracker).apply {
                    setTextViewText(R.id.widget_water_glasses_badge, "$glassesDone / $glassesGoal glasses")
                    setTextViewText(R.id.widget_water_ml_summary, "$waterMl / $goalMl ml • $pct%")
                    setTextViewText(R.id.widget_btn_add, "+1 Glass (${glassSize}ml)")
                    setProgressBar(R.id.widget_water_progress, 100, pct, false)
                    setOnClickPendingIntent(R.id.widget_water_root, openAppIntent)
                    setOnClickPendingIntent(R.id.widget_btn_add, addIntent)
                    setOnClickPendingIntent(R.id.widget_btn_sub, subIntent)
                }
                appWidgetManager.updateAppWidget(appWidgetId, views)
            }
        }
    }
}
