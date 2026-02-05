package com.workout.timer.ui.screens.sessionlist

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.workout.timer.data.database.WorkoutDatabase
import com.workout.timer.data.entities.Exercise
import com.workout.timer.data.entities.WorkoutSession
import com.workout.timer.data.repository.WorkoutRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class SortOrder {
    RECENT,        // Zuletzt erstellt (createdAt DESC)
    ALPHABETICAL,  // Alphabetisch (name ASC)
    FAVORITES      // Favoriten zuerst, dann recent
}

class SessionListViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: WorkoutRepository

    init {
        val database = WorkoutDatabase.getDatabase(application)
        repository = WorkoutRepository(
            workoutDao = database.workoutDao(),
            completedWorkoutDao = database.completedWorkoutDao()
        )
    }

    private val _sortOrder = MutableStateFlow(SortOrder.RECENT)
    val sortOrder: StateFlow<SortOrder> = _sortOrder.asStateFlow()

    // Sessions mit dynamischer Sortierung
    val sessions: StateFlow<List<WorkoutSession>> = repository.getAllSessions()
        .combine(_sortOrder) { sessionList, order ->
            when (order) {
                SortOrder.RECENT -> sessionList // DAO liefert bereits DESC
                SortOrder.ALPHABETICAL -> sessionList.sortedBy { it.name.lowercase() }
                SortOrder.FAVORITES -> sessionList.sortedWith(
                    compareByDescending<WorkoutSession> { it.isFavorite }
                        .thenByDescending { it.createdAt }
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _sessionToDelete = MutableStateFlow<WorkoutSession?>(null)
    val sessionToDelete: StateFlow<WorkoutSession?> = _sessionToDelete.asStateFlow()

    fun setSortOrder(order: SortOrder) {
        _sortOrder.value = order
    }

    fun toggleFavorite(session: WorkoutSession) {
        viewModelScope.launch {
            repository.updateSession(session.copy(isFavorite = !session.isFavorite))
        }
    }

    fun duplicateSession(session: WorkoutSession) {
        viewModelScope.launch {
            // Neue Session mit "(Kopie)" im Namen
            val newSession = session.copy(
                id = 0,
                name = "${session.name} (Kopie)",
                createdAt = System.currentTimeMillis(),
                isFavorite = false
            )
            val newSessionId = repository.insertSession(newSession)

            // Alle Übungen kopieren
            val exercises = repository.getExercisesForSessionOnce(session.id)
            exercises.forEach { exercise ->
                repository.insertExercise(
                    exercise.copy(
                        id = 0,
                        sessionId = newSessionId
                    )
                )
            }
        }
    }

    fun showDeleteDialog(session: WorkoutSession) {
        _sessionToDelete.value = session
    }

    fun cancelDelete() {
        _sessionToDelete.value = null
    }

    fun confirmDelete() {
        viewModelScope.launch {
            _sessionToDelete.value?.let { session ->
                repository.deleteSession(session)
                _sessionToDelete.value = null
            }
        }
    }
}
