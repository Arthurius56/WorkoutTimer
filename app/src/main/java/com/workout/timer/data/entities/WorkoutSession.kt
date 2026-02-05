package com.workout.timer.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Trainingseinheit Template
 * Enthält Name und globale Einstellungen für eine Trainingsreihe
 */
@Entity(tableName = "workout_sessions")
data class WorkoutSession(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val name: String,

    // Pause zwischen Übungen in Sekunden
    val transitionDuration: Int = 10,

    // Wann soll vor Ende gepiepst werden (in Sekunden)
    val warningBeforeEnd: Int = 5,

    // Timestamp für Sortierung
    val createdAt: Long = System.currentTimeMillis(),

    // Favorit-Flag
    val isFavorite: Boolean = false,

    // Optionale Notiz
    val notes: String = ""
)
