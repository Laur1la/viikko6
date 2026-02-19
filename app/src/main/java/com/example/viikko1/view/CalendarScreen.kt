package com.example.viikko1.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.viikko1.viewmodel.TaskViewModel
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    taskViewModel: TaskViewModel,
    onNavigateHome: () -> Unit
) {
    val tasks by taskViewModel.tasks.collectAsState()
    val selectedTask by taskViewModel.selectedTask.collectAsState()
    val dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

    // Group tasks by due date
    val tasksByDate = tasks.groupBy { it.dueDate }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Calendar") },
                navigationIcon = {
                    IconButton(onClick = onNavigateHome) {
                        Icon(Icons.Default.List, contentDescription = "Back to List")
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            tasksByDate.forEach { (date, tasksForDay) ->
                item {
                    Text(
                        text = date.format(dateFormatter),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }
                items(tasksForDay) { task ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Checkbox(
                            checked = task.done,
                            onCheckedChange = { taskViewModel.toggleDone(task.id) }
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(task.title, style = MaterialTheme.typography.bodyLarge)
                            if (task.description.isNotBlank()) {
                                Text(task.description, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        Button(onClick = { taskViewModel.openTask(task.id) }) {
                            Text("Edit")
                        }
                    }
                    Divider()
                }
            }
        }

        selectedTask?.let { task ->
            DetailDialog(
                task = task,
                onDismiss = { taskViewModel.closeTaskDialog() },
                onSave = { updated -> taskViewModel.updateTask(updated) },
                onDelete = {
                    taskViewModel.removeTask(task.id)
                    taskViewModel.closeTaskDialog()
                }
            )
        }
    }
}
