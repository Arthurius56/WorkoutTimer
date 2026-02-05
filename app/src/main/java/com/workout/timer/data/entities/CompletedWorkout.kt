package com.workout.timer.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Absolvierte Trainingseinheit für Kalender-Tracking
 */
@Entity(tableName = "completed_workouts")
data class CompletedWorkout(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    // Referenz zum Template (kann gelöscht sein, daher keine ForeignKey)
    val sessionId: Long,
    
    // Name zwischenspeichern falls Template gelöscht wird
    val sessionName: String,
    
    // Timestamp wann absolviert (für Kalender und Sortierung)
    val completedAt: Long = System.currentTimeMillis()
)
