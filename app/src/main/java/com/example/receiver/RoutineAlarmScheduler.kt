package com.example.receiver

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.example.data.Routine
import java.util.Calendar

class RoutineAlarmScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun scheduleAlarm(routine: Routine) {
        if (!routine.isEnabled || !routine.isNotificationEnabled) {
            cancelAlarm(routine.id)
            return
        }

        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra("ROUTINE_ID", routine.id)
            putExtra("ROUTINE_TITLE", routine.title)
            putExtra("ROUTINE_DESC", routine.description)
            putExtra("ROUTINE_COLOR", routine.colorHex)
        }

        // We use the routine ID as the requestCode so we can target / cancel it uniquely!
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            routine.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val calendar = Calendar.getInstance().apply {
            timeInMillis = System.currentTimeMillis()
            set(Calendar.HOUR_OF_DAY, routine.timeHour)
            set(Calendar.MINUTE, routine.timeMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        // If the scheduled time is already in the past today, schedule for tomorrow
        if (calendar.timeInMillis <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        calendar.timeInMillis,
                        pendingIntent
                    )
                    Log.d("AlarmScheduler", "Exact alarm scheduled for routine ${routine.id} at ${calendar.time}")
                } else {
                    alarmManager.set(
                        AlarmManager.RTC_WAKEUP,
                        calendar.timeInMillis,
                        pendingIntent
                    )
                    Log.d("AlarmScheduler", "Standard alarm scheduled for routine ${routine.id} at ${calendar.time} due to lack of Exact permissions")
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
                Log.d("AlarmScheduler", "Exact alarm scheduled for routine ${routine.id} at ${calendar.time} on older SDK")
            }
        } catch (e: Exception) {
            // Fallback for security restriction systems or unexpected runtime exceptions
            try {
                alarmManager.set(
                    AlarmManager.RTC_WAKEUP,
                    calendar.timeInMillis,
                    pendingIntent
                )
                Log.e("AlarmScheduler", "Fallback alarm scheduled, error: ${e.message}")
            } catch (ex: Exception) {
                Log.e("AlarmScheduler", "Failed to schedule alarm safely: ${ex.message}")
            }
        }
    }

    fun cancelAlarm(routineId: Long) {
        val intent = Intent(context, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            routineId.toInt(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
            Log.d("AlarmScheduler", "Canceled alarm for routine $routineId")
        }
    }
}
