package com.example.receiver

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.data.RoutineDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        Log.d("AlarmReceiver", "Received broadcast: $action")

        if (action == Intent.ACTION_BOOT_COMPLETED) {
            // Devices just rebooted, let's reschedule all active alarms!
            rescheduleAllAlarms(context)
        } else {
            // Standard alarm trigger
            val routineId = intent.getLongExtra("ROUTINE_ID", -1L)
            val title = intent.getStringExtra("ROUTINE_TITLE") ?: "Routine Reminder"
            val desc = intent.getStringExtra("ROUTINE_DESC") ?: "Time to complete your routine!"

            if (routineId != -1L) {
                showNotification(context, routineId, title, desc)
                // Reschedule for tomorrow
                rescheduleNextOccurrence(context, routineId)
            }
        }
    }

    private fun showNotification(context: Context, routineId: Long, title: String, message: String) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "routine_reminder_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Routine Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Shows reminders for daily schedules"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            routineId.toInt(),
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm) // Safe, always available icon
            .setContentTitle(title)
            .setContentText(message)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .build()

        notificationManager.notify(routineId.toInt(), notification)
    }

    private fun rescheduleNextOccurrence(context: Context, routineId: Long) {
        val scope = CoroutineScope(Dispatchers.IO)
        scope.launch {
            try {
                val db = RoutineDatabase.getDatabase(context)
                val routine = db.routineDao().getRoutineById(routineId)
                if (routine != null && routine.isEnabled && routine.isNotificationEnabled) {
                    val scheduler = RoutineAlarmScheduler(context)
                    scheduler.scheduleAlarm(routine)
                }
            } catch (e: Exception) {
                Log.e("AlarmReceiver", "Error rescheduling alarm for $routineId", e)
            }
        }
    }

    private fun rescheduleAllAlarms(context: Context) {
        val scope = CoroutineScope(Dispatchers.IO)
        scope.launch {
            try {
                val db = RoutineDatabase.getDatabase(context)
                val routines = db.routineDao().getAllRoutines().first()
                val scheduler = RoutineAlarmScheduler(context)
                for (routine in routines) {
                    if (routine.isEnabled && routine.isNotificationEnabled) {
                        scheduler.scheduleAlarm(routine)
                    }
                }
                Log.d("AlarmReceiver", "Rescheduled all ${routines.size} alarms after boot.")
            } catch (e: Exception) {
                Log.e("AlarmReceiver", "Error rescheduling all alarms on boot", e)
            }
        }
    }
}
