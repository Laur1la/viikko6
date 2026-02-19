package com.example.viikko1.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.viikko1.viewmodel.TaskViewModel
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    taskViewModel: TaskViewModel,
    onNavigateCalendar: () -> Unit
) {
    val tasks by taskViewModel.tasks.collectAsState()
    val selectedTask by taskViewModel.selectedTask.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var newTaskTitle by remember { mutableStateOf("") }

    val dateFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tasks") },
                actions = {
                    IconButton(onClick = { showAddDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Add Task")
                    }
                    IconButton(onClick = onNavigateCalendar) {
                        Icon(Icons.Default.CalendarToday, contentDescription = "Calendar")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Button(onClick = { taskViewModel.showAll() }) { Text("All") }
                Button(onClick = { taskViewModel.filterByDone(true) }) { Text("Done") }
                Button(onClick = { taskViewModel.filterByDone(false) }) { Text("Not done") }
                Button(onClick = { taskViewModel.sortByDueDate() }) { Text("Sort by date") }
            }

            Spacer(Modifier.height(16.dp))

            LazyColumn(modifier = Modifier.weight(1f)) {
                items(tasks) { task ->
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
                            Text(task.title, style = MaterialTheme.typography.titleMedium)
                            if (task.description.isNotBlank()) {
                                Text(task.description, style = MaterialTheme.typography.bodyMedium)
                            }
                            Text(
                                "Due: ${task.dueDate.format(dateFormatter)}",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        Button(onClick = { taskViewModel.openTask(task.id) }) {
                            Text("Edit")
                        }
                    }
                    Divider()
                }
            }
        }

        if (showAddDialog) {
            AddTaskDialog(
                onAdd = { newTask ->
                    taskViewModel.addTask(newTask)
                    showAddDialog = false
                },
                onDismiss = { showAddDialog = false }
            )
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
