package com.workout.timer.data.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Einzelne Übung innerhalb einer Trainingseinheit
 */
@Entity(
    tableName = "exercises",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutSession::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId")]
)
data class Exercise(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    // Referenz zur WorkoutSession
    val sessionId: Long,
    
    val name: String,
    
    // Dauer der Übung in Sekunden
    val duration: Int,
    
    // Reihenfolge innerhalb der Session
    val orderIndex: Int
)
