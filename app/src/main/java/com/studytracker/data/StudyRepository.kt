package com.studytracker.data

import kotlinx.coroutines.flow.Flow

class StudyRepository(private val dao: StudyDao) {
    val tasks: Flow<List<StudyTask>> = dao.observeTasks()
    val subjects: Flow<List<Subject>> = dao.observeSubjects()

    suspend fun saveTask(task: StudyTask) {
        if (task.id == 0L) dao.insertTask(task) else dao.updateTask(task)
    }

    suspend fun deleteTask(task: StudyTask) = dao.deleteTask(task)

    suspend fun saveSubject(subject: Subject) = dao.insertSubject(subject)

    suspend fun deleteSubject(subject: Subject) = dao.deleteSubject(subject)
}
