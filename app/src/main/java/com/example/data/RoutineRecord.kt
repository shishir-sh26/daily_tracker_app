package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "routine_records",
    foreignKeys = [
        ForeignKey(
            entity = Routine::class,
            parentColumns = ["id"],
            childColumns = ["routineId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["routineId"]),
        Index(value = ["dateString"]),
        Index(value = ["routineId", "dateString"], unique = true) // Single status record per routine per day
    ]
)
data class RoutineRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val routineId: Long,
    val dateString: String,      // Format: "yyyy-MM-dd"
    val status: String,          // "COMPLETED" or "SKIPPED"
    val timestamp: Long = System.currentTimeMillis(),
    val notes: String = ""       // Optional notes for that specific run
)
