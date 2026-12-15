package com.siva.autopilot

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

class TaskReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getStringExtra("task_id") ?: return
        val task = TaskStore.all(context).firstOrNull { it.id == id } ?: return
        if (!task.enabled) return

        when (task.action) {
            "OPEN_URL" -> {
                val url = task.payload.trim()
                if (url.isNotEmpty()) {
                    val normalized = if (url.startsWith("http://") || url.startsWith("https://")) url else "https://$url"
                    val open = Intent(Intent.ACTION_VIEW, Uri.parse(normalized)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    runCatching { context.startActivity(open) }
                }
            }
            "OPEN_APP" -> {
                val launch = context.packageManager.getLaunchIntentForPackage(task.payload.trim())
                if (launch != null) {
                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    runCatching { context.startActivity(launch) }
                } else {
                    notify(context, task.name, "App not found. Check its package name.")
                }
            }
            "COPY_PROMPT" -> notify(context, task.name, "Tap to open AutoPilot and copy your continuation prompt.", task.payload)
            else -> notify(context, task.name, task.payload.ifBlank { "Your scheduled automation is due." })
        }

        TaskStore.log(context, "Executed: ${task.name} (${task.action})")
        if (task.repeatDaily) TaskScheduler.scheduleTomorrow(context, task)
        else {
            val updated = TaskStore.all(context).map { if (it.id == id) it.copy(enabled = false) else it }
            TaskStore.save(context, updated)
        }
    }

    private fun notify(context: Context, title: String, message: String, copyText: String = message) {
        val channelId = "autopilot_tasks"
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(NotificationChannel(channelId, "Automation alerts", NotificationManager.IMPORTANCE_DEFAULT))
        }
        val open = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("copy_prompt", copyText)
        }
        val pi = PendingIntent.getActivity(context, title.hashCode(), open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title).setContentText(message).setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setContentIntent(pi).setAutoCancel(true).build()
        runCatching { NotificationManagerCompat.from(context).notify(title.hashCode(), notification) }
    }
}
