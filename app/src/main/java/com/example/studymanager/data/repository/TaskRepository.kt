// data/repository/TaskRepository.kt
package com.example.studymanager.data.repository

import com.example.studymanager.data.local.dao.TaskDao
import com.example.studymanager.data.local.entity.Task
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class TaskRepository @Inject constructor(
    private val taskDao: TaskDao
) {
    fun getAllTasks(): Flow<List<Task>> = taskDao.getAllTasks()

    fun getUpcomingTasks(): Flow<List<Task>> = taskDao.getUpcomingTasks()

    fun getTasksByCourse(courseId: Int): Flow<List<Task>> = taskDao.getTasksByCourse(courseId)

    suspend fun getTaskById(id: Int): Task? = taskDao.getTaskById(id)

    suspend fun insertTask(task: Task) = taskDao.insertTask(task)

    suspend fun updateTask(task: Task) = taskDao.updateTask(task)

    suspend fun deleteTask(task: Task) = taskDao.deleteTask(task)
}