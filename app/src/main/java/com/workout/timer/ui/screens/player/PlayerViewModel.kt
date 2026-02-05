package com.workout.timer.ui.screens.player

import android.app.Application
import android.media.ToneGenerator
import android.media.AudioManager
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.core.content.getSystemService
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.workout.timer.data.database.WorkoutDatabase
import com.workout.timer.data.entities.CompletedWorkout
import com.workout.timer.data.entities.Exercise
import com.workout.timer.data.entities.WorkoutSession
import com.workout.timer.data.preferences.UserPreferences
import com.workout.timer.data.repository.WorkoutRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PlayerUiState(
    val sessionName: String = "",
    val currentExerciseName: String = "",
    val nextExerciseName: String? = null,
    val currentExerciseIndex: Int = 0,
    val totalExercises: Int = 0,
    val remainingSeconds: Int = 0,
    val totalSeconds: Int = 0,
    val isPaused: Boolean = false,
    val isTransition: Boolean = false,
    val isCompleted: Boolean = false
)

class PlayerViewModel(
    private val sessionId: Long,
    private val repository: WorkoutRepository,
    private val application: Application
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    private var exercises: List<Exercise> = emptyList()
    private var session: WorkoutSession? = null
    private var timerJob: Job? = null
    private var currentExerciseIndex = 0
    private var isInTransition = false
    private val toneGenerator = ToneGenerator(AudioManager.STREAM_ALARM, 100)
    private val vibrator = application.getSystemService<Vibrator>()
    private val userPreferences = UserPreferences(application)

    // Cache sound/vibrate settings
    private var cachedSoundType: Int = 0
    private var cachedVibrateEnabled: Boolean = false

    init {
        loadWorkout()
        // Load preferences once
        viewModelScope.launch {
            userPreferences.soundType.collect { cachedSoundType = it }
        }
        viewModelScope.launch {
            userPreferences.vibrateEnabled.collect { cachedVibrateEnabled = it }
        }
    }

    private fun loadWorkout() {
        viewModelScope.launch {
            session = repository.getSessionById(sessionId)
            exercises = repository.getExercisesForSessionOnce(sessionId)

            session?.let { sess ->
                if (exercises.isNotEmpty()) {
                    _uiState.value = _uiState.value.copy(
                        sessionName = sess.name,
                        totalExercises = exercises.size
                    )
                    startExercise(0)
                }
            }
        }
    }

    private fun startExercise(index: Int) {
        if (index >= exercises.size) {
            completeWorkout()
            return
        }

        currentExerciseIndex = index
        isInTransition = false
        val exercise = exercises[index]
        val nextExercise = exercises.getOrNull(index + 1)

        _uiState.value = _uiState.value.copy(
            currentExerciseName = exercise.name,
            nextExerciseName = nextExercise?.name,
            currentExerciseIndex = index,
            remainingSeconds = exercise.duration,
            totalSeconds = exercise.duration,
            isTransition = false
        )

        startTimer(exercise.duration)
    }

    private fun startTransition() {
        session?.let { sess ->
            isInTransition = true
            val nextExercise = exercises.getOrNull(currentExerciseIndex + 1)

            _uiState.value = _uiState.value.copy(
                currentExerciseName = nextExercise?.name ?: "",
                remainingSeconds = sess.transitionDuration,
                totalSeconds = sess.transitionDuration,
                isTransition = true
            )

            startTimer(sess.transitionDuration)
        }
    }

    private fun startTimer(duration: Int) {
        timerJob?.cancel()
        var remaining = duration

        timerJob = viewModelScope.launch {
            while (remaining > 0 && !_uiState.value.isPaused) {
                _uiState.value = _uiState.value.copy(remainingSeconds = remaining)

                // Piepsen vor Ende (nur wenn aktiviert)
                session?.let { sess ->
                    if (sess.warningBeforeEnd > 0 && remaining == sess.warningBeforeEnd && !isInTransition) {
                        playWarningSound()
                    }
                }

                // Piepsen bei Ende
                if (remaining == 1) {
                    playWarningSound()
                }

                delay(1000)
                remaining--
            }

            if (remaining == 0 && !_uiState.value.isPaused) {
                onTimerComplete()
            }
        }
    }

    private fun onTimerComplete() {
        if (isInTransition) {
            startExercise(currentExerciseIndex + 1)
        } else {
            if (currentExerciseIndex < exercises.size - 1) {
                // Skip transition if duration is 0
                session?.let { sess ->
                    if (sess.transitionDuration > 0) {
                        startTransition()
                    } else {
                        startExercise(currentExerciseIndex + 1)
                    }
                }
            } else {
                completeWorkout()
            }
        }
    }

    fun togglePause() {
        val isPaused = !_uiState.value.isPaused
        _uiState.value = _uiState.value.copy(isPaused = isPaused)

        if (!isPaused) {
            startTimer(_uiState.value.remainingSeconds)
        } else {
            timerJob?.cancel()
        }
    }

    fun skipExercise() {
        timerJob?.cancel()
        if (isInTransition) {
            startExercise(currentExerciseIndex + 1)
        } else {
            if (currentExerciseIndex < exercises.size - 1) {
                startTransition()
            } else {
                completeWorkout()
            }
        }
    }

    fun stopWorkout() {
        timerJob?.cancel()
    }

    private fun completeWorkout() {
        _uiState.value = _uiState.value.copy(isCompleted = true)

        viewModelScope.launch {
            session?.let { sess ->
                val completed = CompletedWorkout(
                    sessionId = sess.id,
                    sessionName = sess.name,
                    completedAt = System.currentTimeMillis()
                )
                repository.insertCompleted(completed)
            }
        }
    }

    fun finishWorkout() {
        timerJob?.cancel()
    }

    private fun playWarningSound() {
        // SYNCHRON ausführen - keine Coroutine, keine Delays
        try {
            // Sound SOFORT abspielen
            when (cachedSoundType) {
                0 -> toneGenerator.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 200)
                1 -> toneGenerator.startTone(ToneGenerator.TONE_DTMF_0, 400)
                2 -> toneGenerator.startTone(ToneGenerator.TONE_PROP_BEEP, 500)
                3 -> toneGenerator.startTone(ToneGenerator.TONE_DTMF_S, 200)
                4 -> { }
            }
        } catch (e: Exception) { }

        // Vibration SOFORT danach (kein await, kein launch)
        if (cachedVibrateEnabled) {
            vibrator?.let {
                try {
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                        it.vibrate(VibrationEffect.createOneShot(300, VibrationEffect.DEFAULT_AMPLITUDE))
                    } else {
                        @Suppress("DEPRECATION")
                        it.vibrate(300)
                    }
                } catch (e: Exception) { }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        toneGenerator.release()
    }
}

class PlayerViewModelFactory(
    private val sessionId: Long,
    private val application: Application
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PlayerViewModel::class.java)) {
            val database = WorkoutDatabase.getDatabase(application)
            val repository = WorkoutRepository(
                workoutDao = database.workoutDao(),
                completedWorkoutDao = database.completedWorkoutDao()
            )
            return PlayerViewModel(sessionId, repository, application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
