package com.example.habitflow.navigation

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.habitflow.notifications.ReminderScheduler
import com.example.habitflow.ui.screens.*
import com.example.habitflow.viewmodel.HabitViewModel

@Composable
fun HabitNavigation(viewModel: HabitViewModel) {

    val navController = rememberNavController()
    val context = LocalContext.current

    val habits by viewModel.habits.collectAsState()
    val progressRecords by viewModel.progressRecords.collectAsState()
    val reminders by viewModel.reminders.collectAsState()

    var currentUserId by remember { mutableIntStateOf(0) }
    var currentUserName by remember { mutableStateOf("") }
    var currentUserEmail by remember { mutableStateOf("") }
    var loginError by remember { mutableStateOf("") }

    LaunchedEffect(currentUserId) {
        if (currentUserId != 0) {
            viewModel.loadHabits(currentUserId)
            viewModel.loadProgress(currentUserId)
            viewModel.loadReminders(currentUserId)
        }
    }

    NavHost(
        navController = navController,
        startDestination = "login"
    ) {

        // LOGIN
        composable("login") {
            LoginScreen(
                errorMessage = loginError,
                onLoginClick = { email, password ->
                    if (email.isBlank() || password.isBlank()) {
                        loginError = "Please enter email and password."
                    } else {
                        viewModel.loginUser(email, password) { user ->
                            if (user != null) {
                                currentUserId = user.userId
                                currentUserName = user.fullName
                                currentUserEmail = user.email
                                loginError = ""

                                navController.navigate("dashboard") {
                                    popUpTo("login") {
                                        inclusive = true
                                    }
                                }
                            } else {
                                loginError = "Invalid email or password."
                            }
                        }
                    }
                },
                onRegisterClick = {
                    loginError = ""
                    navController.navigate("register")
                }
            )
        }

        // REGISTER
        composable("register") {
            RegisterScreen(
                onRegisterClick = { fullName, email, password ->
                    if (
                        fullName.isNotBlank() &&
                        email.isNotBlank() &&
                        password.isNotBlank()
                    ) {
                        viewModel.registerUser(
                            fullName,
                            email,
                            password
                        ) { registeredId ->

                            if (registeredId != null) {
                                currentUserId = registeredId.toInt()
                                currentUserName = fullName
                                currentUserEmail = email

                                navController.navigate("dashboard") {
                                    popUpTo("login") {
                                        inclusive = true
                                    }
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

        // DASHBOARD
        composable("dashboard") {
            DashboardScreen(
                userName = currentUserName,
                habits = habits,

                onAddHabitClick = {
                    navController.navigate("add_habit")
                },

                onHabitClick = { habit ->
                    navController.navigate(
                        "habit_details/${habit.habitId}"
                    )
                },

                onProgressClick = {
                    navController.navigate("progress")
                },

                onRemindersClick = {
                    navController.navigate("reminders")
                },

                getHabitStreak = { habitId ->
                    viewModel.getHabitStreak(habitId)
                },

                onSettingsClick = {
                    navController.navigate("settings")
                }
            )
        }

        // ADD HABIT
        composable("add_habit") {
            AddHabitScreen(
                userId = currentUserId,
                onSaveClick = { habit ->
                    viewModel.addHabit(habit)
                    navController.popBackStack()
                },
                onCancelClick = {
                    navController.popBackStack()
                }
            )
        }

        // HABIT DETAILS
        composable(
            route = "habit_details/{habitId}",
            arguments = listOf(
                navArgument("habitId") {
                    type = NavType.IntType
                }
            )
        ) { entry ->

            val habitId =
                entry.arguments?.getInt("habitId") ?: 0

            val selectedHabit =
                habits.firstOrNull { it.habitId == habitId }

            var isCompleted by remember(habitId) {
                mutableStateOf(false)
            }

            LaunchedEffect(habitId) {
                viewModel.checkHabitCompletion(habitId) {
                    isCompleted = it
                }
            }

            if (selectedHabit != null) {
                HabitDetailsScreen(
                    habit = selectedHabit,
                    isCompleted = isCompleted,

                    onCompleteClick = {
                        if (!isCompleted) {
                            viewModel.completeHabit(habitId)
                            isCompleted = true
                        }
                    },

                    onDeleteClick = {
                        viewModel.deleteHabit(selectedHabit)
                        navController.popBackStack()
                    },

                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }
        }

        // PROGRESS
        composable("progress") {
            ProgressScreen(
                records = progressRecords
            )
        }

        // REMINDERS
        composable("reminders") {
            ReminderScreen(
                reminders = reminders,

                onAddReminderClick = {
                    navController.navigate("add_reminder")
                },

                onToggleReminder = { reminder ->

                    val updatedReminder = reminder.copy(
                        isEnabled = !reminder.isEnabled
                    )

                    viewModel.updateReminder(updatedReminder)

                    if (updatedReminder.isEnabled) {
                        val habit = habits.firstOrNull {
                            it.habitId == reminder.habitId
                        }

                        if (habit != null) {
                            ReminderScheduler.scheduleDaily(
                                context = context,
                                reminder = updatedReminder,
                                habitTitle = habit.title
                            )
                        }
                    } else {
                        ReminderScheduler.cancel(
                            context = context,
                            reminderId = reminder.reminderId
                        )
                    }
                },

                onDeleteReminder = { reminder ->

                    ReminderScheduler.cancel(
                        context = context,
                        reminderId = reminder.reminderId
                    )

                    viewModel.deleteReminder(reminder)
                }
            )
        }

        // ADD REMINDER
        composable("add_reminder") {
            AddReminderScreen(
                habits = habits,

                onSaveReminder = { reminder ->

                    viewModel.addReminder(reminder) { savedReminder ->

                        if (savedReminder != null) {

                            if (savedReminder.isEnabled) {
                                val habit = habits.firstOrNull {
                                    it.habitId == savedReminder.habitId
                                }

                                if (habit != null) {
                                    ReminderScheduler.scheduleDaily(
                                        context = context,
                                        reminder = savedReminder,
                                        habitTitle = habit.title
                                    )
                                }
                            }

                            navController.popBackStack()
                        }
                    }
                },

                onCancel = {
                    navController.popBackStack()
                }
            )
        }

        // SETTINGS
        composable("settings") {
            SettingsScreen(
                userName = currentUserName,
                userEmail = currentUserEmail,

                onLogoutClick = {
                    currentUserId = 0
                    currentUserName = ""
                    currentUserEmail = ""
                    loginError = ""

                    navController.navigate("login") {
                        popUpTo("dashboard") {
                            inclusive = true
                        }
                    }
                }
            )
        }
    }
}