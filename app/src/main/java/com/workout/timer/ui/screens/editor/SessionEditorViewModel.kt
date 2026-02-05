package com.workout.timer.ui.screens.editor

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.workout.timer.data.database.WorkoutDatabase
import com.workout.timer.data.entities.Exercise
import com.workout.timer.data.entities.WorkoutSession
import com.workout.timer.data.repository.WorkoutRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ExerciseItem(
    val name: String = "",
    val duration: Int = 30
)

data class EditorUiState(
    val name: String = "",
    val notes: String = "",
    val transitionDuration: Int = 10,
    val warningBeforeEnd: Int = 3,
    val exercises: List<ExerciseItem> = emptyList()
)

class SessionEditorViewModel(
    application: Application,
    private val sessionId: Long
) : AndroidViewModel(application) {

    private val repository: WorkoutRepository

    init {
        val database = WorkoutDatabase.getDatabase(application)
        repository = WorkoutRepository(
            workoutDao = database.workoutDao(),
            completedWorkoutDao = database.completedWorkoutDao()
        )

        if (sessionId != 0L) {
            loadSession()
        }
    }

    private val _uiState = MutableStateFlow(EditorUiState())
    val uiState: StateFlow<EditorUiState> = _uiState.asStateFlow()

    private fun loadSession() {
        viewModelScope.launch {
            val session = repository.getSessionById(sessionId)
            val exercises = repository.getExercisesForSessionOnce(sessionId)

            session?.let {
                _uiState.value = EditorUiState(
                    name = it.name,
                    notes = it.notes,
                    transitionDuration = it.transitionDuration,
                    warningBeforeEnd = it.warningBeforeEnd,
                    exercises = exercises.map { ex ->
                        ExerciseItem(
                            name = ex.name,
                            duration = ex.duration
                        )
                    }
                )
            }
        }
    }

    fun updateName(name: String) {
        _uiState.value = _uiState.value.copy(name = name)
    }

    fun updateNotes(notes: String) {
        _uiState.value = _uiState.value.copy(notes = notes)
    }

    fun updateTransitionDuration(duration: Int) {
        _uiState.value = _uiState.value.copy(transitionDuration = duration.coerceAtLeast(0))
    }

    fun updateWarningBeforeEnd(warning: Int) {
        _uiState.value = _uiState.value.copy(warningBeforeEnd = warning.coerceAtLeast(0))
    }

    fun addExercise() {
        val exercises = _uiState.value.exercises.toMutableList()
        exercises.add(ExerciseItem(name = "Übung ${exercises.size + 1}", duration = 30))
        _uiState.value = _uiState.value.copy(exercises = exercises)
    }

    fun updateExerciseName(index: Int, name: String) {
        val exercises = _uiState.value.exercises.toMutableList()
        exercises[index] = exercises[index].copy(name = name)
        _uiState.value = _uiState.value.copy(exercises = exercises)
    }

    fun updateExerciseDuration(index: Int, duration: Int) {
        val exercises = _uiState.value.exercises.toMutableList()
        exercises[index] = exercises[index].copy(duration = duration.coerceAtLeast(1))
        _uiState.value = _uiState.value.copy(exercises = exercises)
    }

    fun deleteExercise(index: Int) {
        val exercises = _uiState.value.exercises.toMutableList()
        exercises.removeAt(index)
        _uiState.value = _uiState.value.copy(exercises = exercises)
    }

    fun moveExerciseUp(index: Int) {
        if (index > 0) {
            val exercises = _uiState.value.exercises.toMutableList()
            val temp = exercises[index]
            exercises[index] = exercises[index - 1]
            exercises[index - 1] = temp
            _uiState.value = _uiState.value.copy(exercises = exercises)
        }
    }

    fun moveExerciseDown(index: Int) {
        val exercises = _uiState.value.exercises
        if (index < exercises.size - 1) {
            val mutableExercises = exercises.toMutableList()
            val temp = mutableExercises[index]
            mutableExercises[index] = mutableExercises[index + 1]
            mutableExercises[index + 1] = temp
            _uiState.value = _uiState.value.copy(exercises = mutableExercises)
        }
    }

    fun saveSession() {
        viewModelScope.launch {
            val state = _uiState.value

            // Bei Update: isFavorite beibehalten
            val existingSession = if (sessionId != 0L) repository.getSessionById(sessionId) else null

            val session = WorkoutSession(
                id = sessionId,
                name = state.name,
                notes = state.notes,
                transitionDuration = state.transitionDuration,
                warningBeforeEnd = state.warningBeforeEnd,
                createdAt = existingSession?.createdAt ?: System.currentTimeMillis(),
                isFavorite = existingSession?.isFavorite ?: false
            )

            val savedSessionId = if (sessionId == 0L) {
                repository.insertSession(session)
            } else {
                repository.updateSession(session)
                repository.deleteExercisesForSession(sessionId)
                sessionId
            }

            state.exercises.forEachIndexed { index, item ->
                val exercise = Exercise(
                    sessionId = savedSessionId,
                    name = item.name,
                    duration = item.duration,
                    orderIndex = index
                )
                repository.insertExercise(exercise)
            }
        }
    }

    fun isValid(): Boolean {
        val state = _uiState.value
        return state.name.isNotBlank() && state.exercises.isNotEmpty()
    }
}
