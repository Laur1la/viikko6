package com.example.viikko1.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.viikko1.data.model.TaskEntity
import com.example.viikko1.data.repository.TaskRepository
import com.example.viikko1.model.Task
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class TaskViewModel(private val repository: TaskRepository) : ViewModel() {

    private val _selectedTask = MutableStateFlow<Task?>(null)
    val selectedTask: StateFlow<Task?> = _selectedTask

    // Use StateFlows for filters and sorting
    private val _filterDone = MutableStateFlow<Boolean?>(null)
    private val _sortByDate = MutableStateFlow(false)

    // Convert Room entities to UI tasks
    private val tasksFlow: Flow<List<Task>> = repository.allTasks.map { list ->
        list.map { it.toTask() }
    }

    // Combine tasks with filters and sorting
    val tasks: StateFlow<List<Task>> = combine(
        tasksFlow,
        _filterDone,
        _sortByDate
    ) { list, filterDone, sortByDate ->
        var result = list
        filterDone?.let { done -> result = result.filter { it.done == done } }
        if (sortByDate) result = result.sortedBy { it.dueDate }
        result
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    /** CRUD **/
    fun addTask(task: Task) = viewModelScope.launch { repository.addTask(task.toEntity()) }
    fun updateTask(task: Task) = viewModelScope.launch { repository.updateTask(task.toEntity()) }
    fun removeTask(id: Int) = viewModelScope.launch {
        tasks.value.find { it.id == id }?.let { repository.removeTask(it.toEntity()) }
    }
    fun toggleDone(id: Int) = viewModelScope.launch {
        tasks.value.find { it.id == id }?.let {
            repository.updateTask(it.copy(done = !it.done).toEntity())
        }
    }
    fun openTask(id: Int) { _selectedTask.value = tasks.value.find { it.id == id } }
    fun closeTaskDialog() { _selectedTask.value = null }

    /** Filters **/
    fun showAll() { _filterDone.value = null }
    fun filterByDone(done: Boolean) { _filterDone.value = done }
    fun sortByDueDate() { _sortByDate.value = true }

    /** Mapping functions **/
    private fun TaskEntity.toTask(): Task = Task(id, title, description, priority, dueDate, done)
    private fun Task.toEntity(): TaskEntity = TaskEntity(id, title, description, priority, dueDate, done)
}
