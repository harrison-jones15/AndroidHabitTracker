package com.example.mad_coursework_f424566

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.example.mad_coursework_f424566.data.HabitDatabase
import com.example.mad_coursework_f424566.data.HabitRepository
import com.example.mad_coursework_f424566.notifications.NotificationScheduler
import com.example.mad_coursework_f424566.ui.screens.AddHabitScreen
import com.example.mad_coursework_f424566.ui.screens.HabitDetailScreen
import com.example.mad_coursework_f424566.ui.screens.HabitListDetailScreen
import com.example.mad_coursework_f424566.ui.screens.HabitListScreen
import com.example.mad_coursework_f424566.ui.screens.SettingsScreen
import com.example.mad_coursework_f424566.ui.theme.MAD_Coursework_F424566Theme
import com.example.mad_coursework_f424566.viewmodel.HabitViewModel
import com.example.mad_coursework_f424566.viewmodel.HabitViewModelFactory
import com.example.mad_coursework_f424566.viewmodel.SettingsViewModel

class MainActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // build the database and repository once before setcontent to avoid recreating on recomposition
        val db = HabitDatabase.getDatabase(applicationContext)
        val repository = HabitRepository(db.habitDao())

        setContent {
            MAD_Coursework_F424566Theme {

                // measure the window size to decide which layout to show
                val windowSizeClass = calculateWindowSizeClass(this)
                val isExpanded = windowSizeClass.widthSizeClass != WindowWidthSizeClass.Compact

                val navController = rememberNavController()

                val habitViewModel: HabitViewModel = viewModel(
                    factory = HabitViewModelFactory(repository)
                )

                // uses androidviewmodel so no factory is needed
                val settingsViewModel: SettingsViewModel = viewModel()

                // collect the habit list as state so the ui recomposes when data changes
                val habits by habitViewModel.habits.collectAsState()

                // observe the notifications enabled setting so we can respect it when scheduling
                val notificationsEnabled by settingsViewModel.notificationsEnabled.collectAsState()

                if (isExpanded) {
                    // medium and expanded screens show list and detail side by side
                    var selectedHabitId by rememberSaveable { mutableStateOf<Int?>(null) }
                    val selectedHabit = habits.find { it.id == selectedHabitId }

                    NavHost(
                        navController = navController,
                        startDestination = Routes.HabitList.route
                    ) {
                        composable(Routes.HabitList.route) {
                            HabitListDetailScreen(
                                habits = habits,
                                selectedHabit = selectedHabit,
                                habitViewModel = habitViewModel,
                                onHabitSelected = { selectedHabitId = it },
                                onGoToAddHabit = {
                                    navController.navigate(Routes.AddHabit.route)
                                },
                                onGoToSettings = {
                                    navController.navigate(Routes.Settings.route)
                                },
                                onDelete = {
                                    if (selectedHabitId != null) {
                                        NotificationScheduler.cancelHabitReminder(
                                            this@MainActivity, selectedHabitId!!
                                        )
                                    }
                                    habitViewModel.deleteHabit(selectedHabitId)
                                    selectedHabitId = null
                                },
                                onEdit = {
                                    navController.navigate("edit_habit/$selectedHabitId")
                                }
                            )
                        }

                        composable(Routes.AddHabit.route) {
                            AddHabitScreen(
                                habitViewModel = habitViewModel,
                                notificationsEnabled = notificationsEnabled,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Routes.EditHabit.route) { backStackEntry ->
                            val habitId = backStackEntry.arguments?.getString("habitId")?.toIntOrNull()
                            val editHabit = habits.find { it.id == habitId }
                            // reuse the add habit screen for editing by passing the existing habit
                            AddHabitScreen(
                                habitViewModel = habitViewModel,
                                existingHabit = editHabit,
                                notificationsEnabled = notificationsEnabled,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Routes.Settings.route) {
                            SettingsScreen(onBack = { navController.popBackStack() })
                        }
                    }

                } else {
                    // compact screens use standard single screen navigation
                    NavHost(
                        navController = navController,
                        startDestination = Routes.HabitList.route
                    ) {
                        composable(Routes.HabitList.route) {
                            HabitListScreen(
                                habits = habits,
                                onGoToAddHabit = {
                                    navController.navigate(Routes.AddHabit.route) {
                                        launchSingleTop = true
                                    }
                                },
                                onGoToHabitDetail = { habitId ->
                                    navController.navigate("habit_detail/$habitId")
                                },
                                onGoToSettings = {
                                    navController.navigate(Routes.Settings.route)
                                }
                            )
                        }

                        composable(Routes.AddHabit.route) {
                            AddHabitScreen(
                                habitViewModel = habitViewModel,
                                notificationsEnabled = notificationsEnabled,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Routes.HabitDetail.route) { backStackEntry ->
                            val habitId = backStackEntry.arguments?.getString("habitId")?.toIntOrNull()
                            val selectedHabit = habits.find { it.id == habitId }

                            HabitDetailScreen(
                                habit = selectedHabit,
                                onIncrement = { habitViewModel.incrementStreak(habitId) },
                                onEdit = {
                                    navController.navigate("edit_habit/$habitId")
                                },
                                onDelete = {
                                    // cancel any scheduled reminder before deleting the habit
                                    if (habitId != null) {
                                        NotificationScheduler.cancelHabitReminder(this@MainActivity, habitId)
                                    }
                                    habitViewModel.deleteHabit(habitId)
                                    navController.popBackStack()
                                },
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Routes.EditHabit.route) { backStackEntry ->
                            val habitId = backStackEntry.arguments?.getString("habitId")?.toIntOrNull()
                            val selectedHabit = habits.find { it.id == habitId }

                            // reuse the add habit screen for editing by passing the existing habit
                            AddHabitScreen(
                                habitViewModel = habitViewModel,
                                existingHabit = selectedHabit,
                                notificationsEnabled = notificationsEnabled,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Routes.Settings.route) {
                            SettingsScreen(onBack = { navController.popBackStack() })
                        }
                    }
                }
            }
        }
    }
}
