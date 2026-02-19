package com.example.viikko1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.room.Room
import com.example.viikko1.data.local.AppDatabase
import com.example.viikko1.data.repository.TaskRepository
import com.example.viikko1.navigation.Routes
import com.example.viikko1.view.CalendarScreen
import com.example.viikko1.view.HomeScreen
import com.example.viikko1.viewmodel.TaskViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ✅ Initialize Room
        val db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "tasks-db"
        ).build()

        // ✅ Repository
        val repository = TaskRepository(db.taskDao())

        // ✅ ViewModel
        val taskViewModel = TaskViewModel(repository)

        setContent {
            MaterialTheme {
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = Routes.ROUTE_HOME
                ) {
                    composable(Routes.ROUTE_HOME) {
                        HomeScreen(
                            taskViewModel = taskViewModel,
                            onNavigateCalendar = { navController.navigate(Routes.ROUTE_CALENDAR) }
                        )
                    }
                    composable(Routes.ROUTE_CALENDAR) {
                        CalendarScreen(
                            taskViewModel = taskViewModel,
                            onNavigateHome = { navController.navigate(Routes.ROUTE_HOME) }
                        )
                    }
                }
            }
        }
    }
}
