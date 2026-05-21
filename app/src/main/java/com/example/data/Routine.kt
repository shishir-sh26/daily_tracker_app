package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "routines")
data class Routine(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String,
    val daysOfWeek: String, // Comma separated days. Example: "Mon,Tue,Wed,Thu,Fri,Sat,Sun"
    val timeHour: Int,     // 0 - 23
    val timeMinute: Int,   // 0 - 59
    val isEnabled: Boolean = true,
    val isNotificationEnabled: Boolean = true,
    val category: String,  // e.g. "Fitness", "Work", "Wellness", "Mind", "Chores", "Custom"
    val colorHex: String,   // Color in Hex format, e.g. "#FF4081"
    val createdAt: Long = System.currentTimeMillis()
) {
    fun isScheduledForDay(dayStr: String): Boolean {
        if (daysOfWeek.isBlank()) return false
        val cleanDay = dayStr.trim().take(3).lowercase()
        return daysOfWeek.split(",")
            .map { it.trim().take(3).lowercase() }
            .contains(cleanDay)
    }

    val formattedTime: String
        get() {
            val hour = if (timeHour == 0 || timeHour == 12) 12 else timeHour % 12
            val amPm = if (timeHour < 12) "AM" else "PM"
            return String.format("%02d:%02d %s", hour, timeMinute, amPm)
        }
}
