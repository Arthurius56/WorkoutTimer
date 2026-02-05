package com.workout.timer.ui.screens.statistics

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.workout.timer.data.database.WorkoutDatabase
import com.workout.timer.data.entities.CompletedWorkout
import com.workout.timer.data.repository.WorkoutRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.*
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.time.temporal.WeekFields
import java.util.*

data class DayStats(
    val date: LocalDate,
    val label: String,
    val exerciseCount: Int
)

data class StatisticsUiState(
    val weekStats: List<DayStats> = emptyList(),
    val monthStats: List<DayStats> = emptyList(),
    val weekTotal: Int = 0,
    val monthTotal: Int = 0,
    val weekTotalMinutes: Int = 0,
    val monthTotalMinutes: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val showWeekView: Boolean = true
)

class StatisticsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: WorkoutRepository

    init {
        val database = WorkoutDatabase.getDatabase(application)
        repository = WorkoutRepository(
            workoutDao = database.workoutDao(),
            completedWorkoutDao = database.completedWorkoutDao()
        )
        loadStatistics()
    }

    private val _uiState = MutableStateFlow(StatisticsUiState())
    val uiState: StateFlow<StatisticsUiState> = _uiState.asStateFlow()

    fun toggleView() {
        _uiState.value = _uiState.value.copy(
            showWeekView = !_uiState.value.showWeekView
        )
    }

    private fun loadStatistics() {
        viewModelScope.launch {
            loadWeekStatistics()
            loadMonthStatistics()
            loadStreaks()
        }
    }

    private suspend fun loadWeekStatistics() {
        val today = LocalDate.now()
        val weekFields = WeekFields.of(Locale.GERMAN)
        val startOfWeek = today.with(weekFields.dayOfWeek(), 1)

        val weekStats = mutableListOf<DayStats>()
        var weekTotal = 0
        var weekMinutes = 0

        for (i in 0..6) {
            val date = startOfWeek.plusDays(i.toLong())
            val dayStart = date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
            val dayEnd = date.atTime(23, 59, 59).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

            val workouts = repository.getCompletedInRange(dayStart, dayEnd)
            val exerciseCount = workouts.sumOf { getExerciseCount(it) }

            weekStats.add(DayStats(
                date = date,
                label = date.format(DateTimeFormatter.ofPattern("EEE", Locale.GERMAN)),
                exerciseCount = exerciseCount
            ))
            weekTotal += exerciseCount
            weekMinutes += exerciseCount * 3  // ~3 min pro Übung geschätzt
        }

        _uiState.value = _uiState.value.copy(
            weekStats = weekStats,
            weekTotal = weekTotal,
            weekTotalMinutes = weekMinutes
        )
    }

    private suspend fun loadMonthStatistics() {
        val today = LocalDate.now()
        val startOfMonth = today.withDayOfMonth(1)
        val daysInMonth = today.lengthOfMonth()

        val monthStats = mutableListOf<DayStats>()
        var monthTotal = 0
        var monthMinutes = 0

        for (day in 1..daysInMonth) {
            val date = startOfMonth.withDayOfMonth(day)
            val dayStart = date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
            val dayEnd = date.atTime(23, 59, 59).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

            val workouts = repository.getCompletedInRange(dayStart, dayEnd)
            val exerciseCount = workouts.sumOf { getExerciseCount(it) }

            monthStats.add(DayStats(
                date = date,
                label = day.toString(),
                exerciseCount = exerciseCount
            ))
            monthTotal += exerciseCount
            monthMinutes += exerciseCount * 3
        }

        _uiState.value = _uiState.value.copy(
            monthStats = monthStats,
            monthTotal = monthTotal,
            monthTotalMinutes = monthMinutes
        )
    }

    private suspend fun loadStreaks() {
        val allCompleted = repository.getAllCompleted()
        if (allCompleted.isEmpty()) {
            _uiState.value = _uiState.value.copy(currentStreak = 0, longestStreak = 0)
            return
        }

        // Einzigartiger Trainingstage, absteigend sortiert (heute zuerst)
        val trainedDays = allCompleted
            .map { Instant.ofEpochMilli(it.completedAt).atZone(ZoneId.systemDefault()).toLocalDate() }
            .distinct()
            .sortedDescending()

        if (trainedDays.isEmpty()) {
            _uiState.value = _uiState.value.copy(currentStreak = 0, longestStreak = 0)
            return
        }

        val today = LocalDate.now()

        // Aktueller Streak: nur wenn heute oder gestern trainiert wurde
        var currentStreak = 0
        var checkDate: LocalDate? = when {
            trainedDays[0] == today            -> today
            trainedDays[0] == today.minusDays(1) -> today.minusDays(1)
            else                               -> null
        }
        while (checkDate != null && trainedDays.contains(checkDate)) {
            currentStreak++
            checkDate = checkDate!!.minusDays(1)
        }

        // Längster Streak über alle Tage
        var longestStreak = 1
        var running = 1
        for (i in 1 until trainedDays.size) {
            val diff = ChronoUnit.DAYS.between(trainedDays[i], trainedDays[i - 1])
            if (diff == 1L) {
                running++
                if (running > longestStreak) longestStreak = running
            } else {
                running = 1
            }
        }
        if (currentStreak > longestStreak) longestStreak = currentStreak

        _uiState.value = _uiState.value.copy(
            currentStreak = currentStreak,
            longestStreak = longestStreak
        )
    }

    private suspend fun getExerciseCount(workout: CompletedWorkout): Int {
        val exercises = repository.getExercisesForSessionOnce(workout.sessionId)
        return exercises.size
    }

    fun refresh() {
        loadStatistics()
    }
}
