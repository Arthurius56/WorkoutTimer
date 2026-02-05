package com.workout.timer.ui.screens.reminder

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.*
import com.workout.timer.data.preferences.ReminderPreferences
import com.workout.timer.data.preferences.ReminderTime
import com.workout.timer.workers.ReminderWorker
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.util.concurrent.TimeUnit

data class ReminderUiState(
    val isEnabled: Boolean = false,
    val monday: Boolean = true,
    val tuesday: Boolean = true,
    val wednesday: Boolean = true,
    val thursday: Boolean = true,
    val friday: Boolean = true,
    val saturday: Boolean = true,
    val sunday: Boolean = false,
    val times: List<ReminderTime> = emptyList()
)

class ReminderViewModel(application: Application) : AndroidViewModel(application) {
    
    private val reminderPreferences = ReminderPreferences(application)
    private val workManager = WorkManager.getInstance(application)
    
    val uiState: StateFlow<ReminderUiState> = combine(
        reminderPreferences.isEnabled,
        reminderPreferences.monday,
        reminderPreferences.tuesday,
        reminderPreferences.wednesday,
        reminderPreferences.thursday,
        reminderPreferences.friday,
        reminderPreferences.saturday,
        reminderPreferences.sunday,
        reminderPreferences.times
    ) { flows ->
        ReminderUiState(
            isEnabled = flows[0] as Boolean,
            monday = flows[1] as Boolean,
            tuesday = flows[2] as Boolean,
            wednesday = flows[3] as Boolean,
            thursday = flows[4] as Boolean,
            friday = flows[5] as Boolean,
            saturday = flows[6] as Boolean,
            sunday = flows[7] as Boolean,
            times = flows[8] as List<ReminderTime>
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        ReminderUiState()
    )
    
    fun toggleEnabled() {
        viewModelScope.launch {
            val newState = !uiState.value.isEnabled
            reminderPreferences.setEnabled(newState)
            if (newState) {
                scheduleReminders()
            } else {
                cancelReminders()
            }
        }
    }
    
    fun toggleDay(day: String) {
        viewModelScope.launch {
            val currentValue = when (day) {
                "monday" -> uiState.value.monday
                "tuesday" -> uiState.value.tuesday
                "wednesday" -> uiState.value.wednesday
                "thursday" -> uiState.value.thursday
                "friday" -> uiState.value.friday
                "saturday" -> uiState.value.saturday
                "sunday" -> uiState.value.sunday
                else -> false
            }
            reminderPreferences.setDay(day, !currentValue)
            if (uiState.value.isEnabled) {
                scheduleReminders()
            }
        }
    }
    
    fun addTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            val currentTimes = uiState.value.times.toMutableList()
            currentTimes.add(ReminderTime(hour, minute))
            reminderPreferences.setTimes(currentTimes)
            if (uiState.value.isEnabled) {
                scheduleReminders()
            }
        }
    }
    
    fun removeTime(time: ReminderTime) {
        viewModelScope.launch {
            val currentTimes = uiState.value.times.toMutableList()
            currentTimes.remove(time)
            reminderPreferences.setTimes(currentTimes)
            if (uiState.value.isEnabled) {
                scheduleReminders()
            }
        }
    }
    
    private fun scheduleReminders() {
        cancelReminders()
        
        val state = uiState.value
        if (!state.isEnabled || state.times.isEmpty()) return
        
        val enabledDays = mutableListOf<DayOfWeek>()
        if (state.monday) enabledDays.add(DayOfWeek.MONDAY)
        if (state.tuesday) enabledDays.add(DayOfWeek.TUESDAY)
        if (state.wednesday) enabledDays.add(DayOfWeek.WEDNESDAY)
        if (state.thursday) enabledDays.add(DayOfWeek.THURSDAY)
        if (state.friday) enabledDays.add(DayOfWeek.FRIDAY)
        if (state.saturday) enabledDays.add(DayOfWeek.SATURDAY)
        if (state.sunday) enabledDays.add(DayOfWeek.SUNDAY)
        
        state.times.forEach { reminderTime ->
            enabledDays.forEach { dayOfWeek ->
                scheduleReminderForDayAndTime(dayOfWeek, reminderTime)
            }
        }
    }
    
    private fun scheduleReminderForDayAndTime(dayOfWeek: DayOfWeek, reminderTime: ReminderTime) {
        val now = LocalDate.now()
        val targetTime = LocalTime.of(reminderTime.hour, reminderTime.minute)
        var targetDate = now.with(dayOfWeek)
        
        if (targetDate.isBefore(now) || (targetDate.isEqual(now) && targetTime.isBefore(LocalTime.now()))) {
            targetDate = targetDate.plusWeeks(1)
        }
        
        val targetDateTime = targetDate.atTime(targetTime)
        val nowDateTime = LocalDate.now().atTime(LocalTime.now())
        val delayInMinutes = java.time.Duration.between(nowDateTime, targetDateTime).toMinutes()
        
        val workRequest = PeriodicWorkRequestBuilder<ReminderWorker>(7, TimeUnit.DAYS)
            .setInitialDelay(delayInMinutes, TimeUnit.MINUTES)
            .addTag("reminder_${dayOfWeek}_${reminderTime.hour}_${reminderTime.minute}")
            .build()
        
        workManager.enqueue(workRequest)
    }
    
    private fun cancelReminders() {
        val enabledDays = listOf("MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY")
        enabledDays.forEach { day ->
            workManager.cancelAllWorkByTag("reminder_$day")
        }
    }
}
