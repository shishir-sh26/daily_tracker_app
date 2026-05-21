package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Routine
import com.example.data.RoutineDatabase
import com.example.data.RoutineRecord
import com.example.data.RoutineRepository
import com.example.receiver.RoutineAlarmScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class RoutineViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: RoutineRepository
    private val alarmScheduler = RoutineAlarmScheduler(application)
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    // UI state flows
    val routines: StateFlow<List<Routine>>
    val records: StateFlow<List<RoutineRecord>>

    private val _selectedDate = MutableStateFlow(getTodayDateString())
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    init {
        val database = RoutineDatabase.getDatabase(application)
        val dao = database.routineDao()
        repository = RoutineRepository(dao)

        routines = repository.allRoutines.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        records = repository.allRecords.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        viewModelScope.launch(Dispatchers.IO) {
            // First prepopulate defaults if the routine table is empty
            repository.prepopulateIfEmpty()
            // Make sure all current active alarms are scheduled
            syncAllAlarms()
        }
    }

    fun getTodayDateString(): String {
        return dateFormat.format(Date())
    }

    fun setSelectedDate(dateString: String) {
        _selectedDate.value = dateString
    }

    // Filtered records for the selected calendar date
    val selectedDateRecords: StateFlow<List<RoutineRecord>> = combine(records, selectedDate) { allRecords, date ->
        allRecords.filter { it.dateString == date }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Add general routine
    fun addRoutine(
        title: String,
        description: String,
        daysOfWeek: List<String>,
        timeHour: Int,
        timeMinute: Int,
        category: String,
        colorHex: String,
        isNotificationEnabled: Boolean
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val daysStr = daysOfWeek.joinToString(",")
            val routine = Routine(
                title = title,
                description = description,
                daysOfWeek = daysStr,
                timeHour = timeHour,
                timeMinute = timeMinute,
                category = category,
                colorHex = colorHex,
                isNotificationEnabled = isNotificationEnabled,
                isEnabled = true
            )
            val routineId = repository.insertRoutine(routine)
            val createdRoutine = routine.copy(id = routineId)
            
            // Register matching alarm
            if (isNotificationEnabled) {
                alarmScheduler.scheduleAlarm(createdRoutine)
            }
        }
    }

    // Update routine
    fun updateRoutine(routine: Routine) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateRoutine(routine)
            // Sync alarm with system matching states
            if (routine.isEnabled && routine.isNotificationEnabled) {
                alarmScheduler.scheduleAlarm(routine)
            } else {
                alarmScheduler.cancelAlarm(routine.id)
            }
        }
    }

    // Toggle notification
    fun toggleNotification(routine: Routine, isEnabled: Boolean) {
        val updated = routine.copy(isNotificationEnabled = isEnabled)
        updateRoutine(updated)
    }

    // Toggle active state
    fun toggleRoutineEnabled(routine: Routine, isEnabled: Boolean) {
        val updated = routine.copy(isEnabled = isEnabled)
        updateRoutine(updated)
    }

    // Delete routine
    fun deleteRoutine(routine: Routine) {
        viewModelScope.launch(Dispatchers.IO) {
            alarmScheduler.cancelAlarm(routine.id)
            repository.deleteRoutine(routine)
        }
    }

    // Toggle record completion for the selected date
    fun toggleCompletion(routineId: Long, dateString: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val dateRecords = repository.getRecordsForDate(dateString)
            val existing = dateRecords.find { it.routineId == routineId }

            if (existing != null) {
                if (existing.status == "COMPLETED") {
                    // Update to SKIPPED
                    repository.recordCompletion(routineId, dateString, "SKIPPED", existing.notes)
                } else {
                    // Delete entirely (uncheck)
                    repository.deleteCompletion(routineId, dateString)
                }
            } else {
                // New COMPLETED log
                repository.recordCompletion(routineId, dateString, "COMPLETED")
            }
        }
    }

    // Toggle record skipped for the selected date
    fun toggleSkipped(routineId: Long, dateString: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val dateRecords = repository.getRecordsForDate(dateString)
            val existing = dateRecords.find { it.routineId == routineId }

            if (existing != null) {
                if (existing.status == "SKIPPED") {
                    // Delete entirely (uncheck)
                    repository.deleteCompletion(routineId, dateString)
                } else {
                    // Update to SKIPPED
                    repository.recordCompletion(routineId, dateString, "SKIPPED", existing.notes)
                }
            } else {
                // New SKIPPED log
                repository.recordCompletion(routineId, dateString, "SKIPPED")
            }
        }
    }

    // Save customized routine notes
    fun saveRecordNotes(routineId: Long, dateString: String, notes: String, currentStatus: String = "COMPLETED") {
        viewModelScope.launch(Dispatchers.IO) {
            repository.recordCompletion(routineId, dateString, currentStatus, notes)
        }
    }

    // Clean alarm rescheduling synchronization
    private suspend fun syncAllAlarms() {
        routines.collect { list ->
            for (routine in list) {
                if (routine.isEnabled && routine.isNotificationEnabled) {
                    alarmScheduler.scheduleAlarm(routine)
                } else {
                    alarmScheduler.cancelAlarm(routine.id)
                }
            }
        }
    }

    // Generate simulated statistical logs for the last 14 days
    fun generateMockHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            val list = routines.value
            if (list.isEmpty()) return@launch

            val cal = Calendar.getInstance()
            val todayStr = getTodayDateString()
            
            // For the last 14 days
            for (i in 1..14) {
                cal.time = Date()
                cal.add(Calendar.DAY_OF_YEAR, -i)
                val dateStr = dateFormat.format(cal.time)
                val dayOfWeekStr = SimpleDateFormat("EEE", Locale.US).format(cal.time) // Mon, Tue...

                for (routine in list) {
                    // Only generate logs for days the routine actually schedules!
                    if (routine.isScheduledForDay(dayOfWeekStr)) {
                        // 75% chance of being recorded, 80% of recorded being COMPLETED
                        val rand = Math.random()
                        if (rand < 0.75) {
                            val status = if (Math.random() < 0.8) "COMPLETED" else "SKIPPED"
                            val mockRecordNotes = if (status == "COMPLETED") {
                                listOf("Done on time!", "Feelin' great", "Smooth routine!", "Energy 10/10").random()
                            } else {
                                listOf("Too busy today", "Felt tired", "Skipped", "Postponed").random()
                            }
                            repository.recordCompletion(routine.id, dateStr, status, mockRecordNotes)
                        }
                    }
                }
            }
        }
    }
}
