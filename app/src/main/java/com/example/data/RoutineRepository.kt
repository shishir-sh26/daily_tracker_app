package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class RoutineRepository(private val routineDao: RoutineDao) {

    val allRoutines: Flow<List<Routine>> = routineDao.getAllRoutines()
    val allRecords: Flow<List<RoutineRecord>> = routineDao.getAllRecords()

    suspend fun getRoutineById(id: Long): Routine? {
        return routineDao.getRoutineById(id)
    }

    suspend fun insertRoutine(routine: Routine): Long {
        return routineDao.insertRoutine(routine)
    }

    suspend fun updateRoutine(routine: Routine) {
        routineDao.updateRoutine(routine)
    }

    suspend fun deleteRoutine(routine: Routine) {
        routineDao.deleteRoutine(routine)
    }

    fun getRecordsForDateFlow(dateString: String): Flow<List<RoutineRecord>> {
        return routineDao.getRecordsForDateFlow(dateString)
    }

    suspend fun getRecordsForDate(dateString: String): List<RoutineRecord> {
        return routineDao.getRecordsForDate(dateString)
    }

    fun getRecordsForRoutine(routineId: Long): Flow<List<RoutineRecord>> {
        return routineDao.getRecordsForRoutine(routineId)
    }

    suspend fun recordCompletion(routineId: Long, dateString: String, status: String, notes: String = "") {
        val record = RoutineRecord(
            routineId = routineId,
            dateString = dateString,
            status = status,
            notes = notes
        )
        routineDao.insertRecord(record)
    }

    suspend fun deleteCompletion(routineId: Long, dateString: String) {
        routineDao.deleteRecord(routineId, dateString)
    }

    // Help pre-populate initial items if the user has no routines
    suspend fun prepopulateIfEmpty() {
        val current = allRoutines.first()
        if (current.isEmpty()) {
            val defaults = listOf(
                Routine(
                    title = "Morning Water Intake",
                    description = "Drink 500ml of fresh water right after waking up to activate organs.",
                    daysOfWeek = "Mon,Tue,Wed,Thu,Fri,Sat,Sun",
                    timeHour = 7,
                    timeMinute = 30,
                    category = "Wellness",
                    colorHex = "#2196F3" // Blue
                ),
                Routine(
                    title = "Daily Focus Planning",
                    description = "List top 3 priorities for the day before diving into emails.",
                    daysOfWeek = "Mon,Tue,Wed,Thu,Fri",
                    timeHour = 9,
                    timeMinute = 0,
                    category = "Work",
                    colorHex = "#9C27B0" // Purple
                ),
                Routine(
                    title = "Strength & Stretch workout",
                    description = "Perform a quick 15-minute bodyweight routine to stay energized.",
                    daysOfWeek = "Mon,Wed,Fri",
                    timeHour = 18,
                    timeMinute = 15,
                    category = "Fitness",
                    colorHex = "#FF5722" // Orange
                ),
                Routine(
                    title = "Habit Reflection Journal",
                    description = "Reflect on today's triggers, routines, achievements, and lessons.",
                    daysOfWeek = "Mon,Tue,Wed,Thu,Fri,Sat,Sun",
                    timeHour = 21,
                    timeMinute = 45,
                    category = "Wellness",
                    colorHex = "#4CAF50" // Green
                ),
                Routine(
                    title = "Evening Digital Detox",
                    description = "Shut down all laptop and mobile screens to prepare for high-quality sleep.",
                    daysOfWeek = "Mon,Tue,Wed,Thu,Fri,Sat,Sun",
                    timeHour = 22,
                    timeMinute = 30,
                    category = "Wellness",
                    colorHex = "#E91E63" // Pink
                )
            )
            for (routine in defaults) {
                routineDao.insertRoutine(routine)
            }
        }
    }
}
