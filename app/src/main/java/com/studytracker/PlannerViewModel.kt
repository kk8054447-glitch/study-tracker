package com.studytracker

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.studytracker.data.StudyTask
import com.studytracker.data.Subject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PlannerViewModel(application: Application) : AndroidViewModel(application) {
    private val container = (application as StudyTrackerApplication).container

    val tasks = container.repository.tasks.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList(),
    )
    val subjects = container.repository.subjects.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        emptyList(),
    )
    val notificationsEnabled = container.preferences.notificationsEnabled.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        false,
    )

    fun saveTask(task: StudyTask) {
        viewModelScope.launch { container.repository.saveTask(task) }
    }

    fun deleteTask(task: StudyTask) {
        viewModelScope.launch { container.repository.deleteTask(task) }
    }

    fun toggleTask(task: StudyTask) {
        saveTask(task.copy(isCompleted = !task.isCompleted))
    }

    fun saveSubject(subject: Subject) {
        viewModelScope.launch { container.repository.saveSubject(subject) }
    }

    fun deleteSubject(subject: Subject) {
        viewModelScope.launch { container.repository.deleteSubject(subject) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { container.preferences.setNotificationsEnabled(enabled) }
    }
}
