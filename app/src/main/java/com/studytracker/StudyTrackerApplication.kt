package com.studytracker

import android.app.Application
import androidx.room.Room
import com.studytracker.data.StudyDatabase
import com.studytracker.data.StudyPreferences
import com.studytracker.data.StudyRepository

class StudyTrackerApplication : Application() {
    val container: AppContainer by lazy {
        val database = Room.databaseBuilder(
            applicationContext,
            StudyDatabase::class.java,
            "study-planner.db",
        ).build()
        AppContainer(
            repository = StudyRepository(database.studyDao()),
            preferences = StudyPreferences(applicationContext),
        )
    }
}

data class AppContainer(
    val repository: StudyRepository,
    val preferences: StudyPreferences,
)
