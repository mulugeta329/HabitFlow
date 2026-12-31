
package com.example.habitflow.navigation

import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.habitflow.data.entity.HabitEntity
import com.example.habitflow.data.repository.HabitRepository
import com.example.habitflow.ui.screens.*
import com.example.habitflow.viewmodel.HabitViewModel
import com.example.habitflow.viewmodel.HabitViewModelFactory

@Composable
fun HabitNavigation(repository: HabitRepository) {

    val navController = rememberNavController()

    val habitViewModel: HabitViewModel = viewModel(
        factory = HabitViewModelFactory(repository)
    )

    val habits by habitViewModel.habits.collectAsState()
    val progressRecords by habitViewModel.progressRecords.collectAsState()

    var currentUserId by remember { mutableIntStateOf(0) }
    var currentUserName by remember { mutableStateOf("") }
    var loginError by remember { mutableStateOf("") }

    var selectedHabit by remember {
        mutableStateOf<HabitEntity?>(null)
    }

    var isHabitCompleted by remember {
        mutableStateOf(false)
    }

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {

        composable("login") {
            LoginScreen(
                errorMessage = loginError,
                onLoginClick = { email, password ->
                    loginError = "Checking your account..."

                    habitViewModel.loginUser(email, password) { user ->
                        if (user != null) {
                            currentUserId = user.userId
                            currentUserName = user.fullName

                            habitViewModel.loadHabits(user.userId)
                            habitViewModel.loadProgress(user.userId)

                            loginError = ""

                            navController.navigate("dashboard") {
                                popUpTo("login") {
                                    inclusive = true
                                }
                            }
                        } else {
                            loginError =
                                "Incorrect email or password. Please try again."
                        }
                    }
                },
                onRegisterClick = {
                    loginError = ""
                    navController.navigate("register")
                }
            )
        }

        composable("register") {
            RegisterScreen(
                onRegisterClick = { fullName, email, password ->
                    habitViewModel.registerUser(
                        fullName,
                        email,
                        password
                    ) { userId ->
                        if (userId != null) {
                            currentUserId = userId.toInt()
                            currentUserName = fullName

                            habitViewModel.loadHabits(userId.toInt())
                            habitViewModel.loadProgress(userId.toInt())

                            navController.navigate("dashboard") {
                                popUpTo("login") {
                                    inclusive = true
                                }
                            }
                        }
                    }
                },
                onLoginClick = {
                    navController.popBackStack()
                }
            )
        }

        composable("dashboard") {
            DashboardScreen(
                userName = currentUserName,
                habits = habits,
                onAddHabitClick = {
                    navController.navigate("addHabit")
                },
                onHabitClick = { habit ->
                    selectedHabit = habit
                    isHabitCompleted = false

                    habitViewModel.checkHabitCompletion(
                        habit.habitId
                    ) { completed ->
                        isHabitCompleted = completed
                    }

                    navController.navigate("habitDetails")
                },
                onProgressClick = {
                    navController.navigate("progress")
                },
                getHabitStreak = { habitId ->
                    habitViewModel.getHabitStreak(habitId)
                }
            )
        }

        composable("addHabit") {
            AddHabitScreen(
                userId = currentUserId,
                onSaveClick = { habit ->
                    habitViewModel.addHabit(habit)
                    navController.popBackStack()
                },
                onCancelClick = {
                    navController.popBackStack()
                }
            )
        }

        composable("habitDetails") {
            val habit = selectedHabit

            if (habit != null) {
                HabitDetailsScreen(
                    habit = habit,
                    isCompleted = isHabitCompleted,
                    onCompleteClick = {
                        habitViewModel.completeHabit(habit.habitId)
                        isHabitCompleted = true
                    },
                    onDeleteClick = {
                        habitViewModel.deleteHabit(habit)
                        selectedHabit = null
                        navController.popBackStack()
                    },
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            } else {
                Text("Habit not found.")
            }
        }

        composable("progress") {
            ProgressScreen(
                records = progressRecords
            )
        }
    }
}
