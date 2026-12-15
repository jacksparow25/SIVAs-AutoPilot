package com.siva.autopilot

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.util.Calendar

object TaskScheduler {
    fun schedule(context: Context, task: AutomationTask) {
        if (!task.enabled) { cancel(context, task.id); return }
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, task.hour)
            set(Calendar.MINUTE, task.minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            val targetMinutes = task.hour * 60 + task.minute
            val nowMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
            if (targetMinutes <= nowMinutes) add(Calendar.DAY_OF_YEAR, 1)
        }
        alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, target.timeInMillis, pendingIntent(context, task.id))
    }

    fun scheduleTomorrow(context: Context, task: AutomationTask) {
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val target = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, task.hour); set(Calendar.MINUTE, task.minute)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }
        alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, target.timeInMillis, pendingIntent(context, task.id))
    }

    fun cancel(context: Context, id: String) {
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarm.cancel(pendingIntent(context, id))
    }

    private fun pendingIntent(context: Context, id: String): PendingIntent {
        val intent = Intent(context, TaskReceiver::class.java).putExtra("task_id", id)
        return PendingIntent.getBroadcast(context, id.hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    fun restore(context: Context) {
        TaskStore.all(context).filter { it.enabled }.forEach { schedule(context, it) }
    }
}
