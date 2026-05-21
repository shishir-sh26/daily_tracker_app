package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RoutineDao {
    @Query("SELECT * FROM routines ORDER BY timeHour ASC, timeMinute ASC")
    fun getAllRoutines(): Flow<List<Routine>>

    @Query("SELECT * FROM routines WHERE id = :id")
    suspend fun getRoutineById(id: Long): Routine?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(routine: Routine): Long

    @Update
    suspend fun updateRoutine(routine: Routine)

    @Delete
    suspend fun deleteRoutine(routine: Routine)

    @Query("SELECT * FROM routine_records")
    fun getAllRecords(): Flow<List<RoutineRecord>>

    @Query("SELECT * FROM routine_records WHERE dateString = :dateString")
    fun getRecordsForDateFlow(dateString: String): Flow<List<RoutineRecord>>

    @Query("SELECT * FROM routine_records WHERE dateString = :dateString")
    suspend fun getRecordsForDate(dateString: String): List<RoutineRecord>

    @Query("SELECT * FROM routine_records WHERE routineId = :routineId")
    fun getRecordsForRoutine(routineId: Long): Flow<List<RoutineRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: RoutineRecord): Long

    @Query("DELETE FROM routine_records WHERE routineId = :routineId AND dateString = :dateString")
    suspend fun deleteRecord(routineId: Long, dateString: String)
}
