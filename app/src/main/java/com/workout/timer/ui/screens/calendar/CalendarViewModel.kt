package com.workout.timer.ui.screens.calendar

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
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

data class CalendarUiState(
    val currentMonth: YearMonth = YearMonth.now(),
    val completedDates: Set<LocalDate> = emptySet(),
    val workoutsOnSelectedDate: List<CompletedWorkout> = emptyList(),
    val completedThisMonth: Int = 0
)

class CalendarViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository: WorkoutRepository
    
    init {
        val database = WorkoutDatabase.getDatabase(application)
        repository = WorkoutRepository(
            workoutDao = database.workoutDao(),
            completedWorkoutDao = database.completedWorkoutDao()
        )
    }
    
    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()
    
    private val _selectedDate = MutableStateFlow<LocalDate?>(null)
    val selectedDate: StateFlow<LocalDate?> = _selectedDate.asStateFlow()
    
    private val _workoutToDelete = MutableStateFlow<CompletedWorkout?>(null)
    val workoutToDelete: StateFlow<CompletedWorkout?> = _workoutToDelete.asStateFlow()
    
    init {
        loadMonthData()
    }
    
    fun previousMonth() {
        _uiState.value = _uiState.value.copy(currentMonth = _uiState.value.currentMonth.minusMonths(1))
        _selectedDate.value = null
        loadMonthData()
    }
    
    fun nextMonth() {
        _uiState.value = _uiState.value.copy(currentMonth = _uiState.value.currentMonth.plusMonths(1))
        _selectedDate.value = null
        loadMonthData()
    }
    
    fun selectDate(date: LocalDate) {
        _selectedDate.value = date
        loadWorkoutsForDate(date)
    }
    
    fun showDeleteDialog(workout: CompletedWorkout) {
        _workoutToDelete.value = workout
    }
    
    fun cancelDelete() {
        _workoutToDelete.value = null
    }
    
    fun confirmDelete() {
        viewModelScope.launch {
            _workoutToDelete.value?.let { workout ->
                repository.deleteCompleted(workout)
                _workoutToDelete.value = null
                // Reload data
                _selectedDate.value?.let { date ->
                    loadWorkoutsForDate(date)
                }
                loadMonthData()
            }
        }
    }

    fun refresh() {
        loadMonthData()
        _selectedDate.value?.let { date ->
            loadWorkoutsForDate(date)
        }
    }
    
    private fun loadMonthData() {
        viewModelScope.launch {
            val currentMonth = _uiState.value.currentMonth
            val startOfMonth = currentMonth.atDay(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
            val endOfMonth = currentMonth.atEndOfMonth().atTime(23, 59, 59).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            
            val completed = repository.getCompletedInRange(startOfMonth, endOfMonth)
            
            val completedDates = completed.map { workout ->
                val instant = java.time.Instant.ofEpochMilli(workout.completedAt)
                instant.atZone(ZoneId.systemDefault()).toLocalDate()
            }.toSet()
            
            _uiState.value = _uiState.value.copy(
                completedDates = completedDates,
                completedThisMonth = completed.size
            )
        }
    }
    
    private fun loadWorkoutsForDate(date: LocalDate) {
        viewModelScope.launch {
            val startOfDay = date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
            val endOfDay = date.atTime(23, 59, 59).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            
            val workouts = repository.getCompletedInRange(startOfDay, endOfDay)
            _uiState.value = _uiState.value.copy(workoutsOnSelectedDate = workouts)
        }
    }
}
