package com.workout.timer.ui.screens.editor

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class SessionEditorViewModelFactory(
    private val application: Application,
    private val sessionId: Long
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SessionEditorViewModel::class.java)) {
            return SessionEditorViewModel(application, sessionId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
