package com.example.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.example.data.local.PlanReminderEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object PlanReminderScheduler {
    fun schedule(context: Context, plan: PlanReminderEntity) {
        if (!plan.notifyEnabled || plan.isDone) {
            cancel(context, plan.id)
            return
        }
        val triggerMillis = computeTriggerMillis(plan.date, plan.hour, plan.minute)
        if (triggerMillis <= System.currentTimeMillis()) return

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, PlanReminderReceiver::class.java).apply {
            putExtra(PlanReminderReceiver.EXTRA_PLAN_ID, plan.id)
            putExtra(PlanReminderReceiver.EXTRA_TITLE, plan.title)
            putExtra(PlanReminderReceiver.EXTRA_NOTES, plan.notes)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            plan.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerMillis,
            pendingIntent
        )
    }

    fun cancel(context: Context, planId: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, PlanReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            planId.toInt(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
        }
    }

    private fun computeTriggerMillis(dateKey: String, hour: Int, minute: Int): Long {
        val cal = Calendar.getInstance()
        try {
            val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(dateKey)
            if (parsed != null) {
                cal.time = parsed
            }
        } catch (_: Exception) {
        }
        cal.set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
        cal.set(Calendar.MINUTE, minute.coerceIn(0, 59))
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }
}
