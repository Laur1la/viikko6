package com.example.viikko1.data.repository

import com.example.viikko1.data.local.TaskDao
import com.example.viikko1.data.model.TaskEntity
import kotlinx.coroutines.flow.Flow

class TaskRepository(private val dao: TaskDao) {

    val allTasks: Flow<List<TaskEntity>> = dao.getAllTasks()

    suspend fun addTask(task: TaskEntity) = dao.insert(task)
    suspend fun updateTask(task: TaskEntity) = dao.update(task)
    suspend fun removeTask(task: TaskEntity) = dao.delete(task)
}
