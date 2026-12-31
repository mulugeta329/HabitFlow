# HabitFlow – Smart Personal Habit Building and Progress Tracking Application

## About the Project

HabitFlow is an Android application designed to help users build positive habits, maintain consistency, and monitor their personal progress.

The application provides a simple and user-friendly interface where users can register, log in, create habits, track daily completion, and review their habit history.

## Objectives

- Help users develop consistent daily habits.
- Allow users to create and manage personal habits.
- Track daily habit completion.
- Store habit records locally.
- Display personal progress and completion history.
- Encourage consistency through habit streak tracking.

## Features

- User registration and login.
- Password hashing for account security.
- Create and manage personal habits.
- Habit categories and frequency.
- Daily habit completion tracking.
- Local data storage using Room Database.
- Progress tracking screen.
- Habit completion history.
- Habit streak calculation (in development).
- Reminder notifications (planned).
- Settings screen (planned).

## Technologies Used

| Technology | Purpose |
|---|---|
| Kotlin | Main programming language |
| Android Studio | Development environment |
| Jetpack Compose | User interface |
| Room Database | Local data storage |
| Kotlin Coroutines | Asynchronous operations |
| StateFlow | Reactive state management |
| Navigation Compose | Screen navigation |

## Application Structure

```text
HabitFlow/
├── app/
│   └── src/
│       └── main/
│           ├── java/com/example/habitflow/
│           │   ├── data/
│           │   │   ├── dao/
│           │   │   ├── database/
│           │   │   ├── entity/
│           │   │   ├── repository/
│           │   │   └── PasswordHasher.kt
│           │   ├── navigation/
│           │   ├── ui/
│           │   │   ├── screens/
│           │   │   └── theme/
│           │   ├── viewmodel/
│           │   └── MainActivity.kt
│           └── AndroidManifest.xml
└── README.md
```

## Current Development Status

The following features have been implemented:

- Registration and login.
- Local database integration.
- Habit creation and management.
- Habit completion tracking.
- Progress history.
- Initial habit streak calculation.

## Future Improvements

- Habit reminder notifications.
- Enhanced progress statistics.
- Improved streak visualization.
- Settings and profile management.
- Additional UI improvements and testing.

## Installation

1. Clone this repository.
2. Open the project in Android Studio.
3. Allow Gradle to synchronize.
4. Run the application using an Android emulator or compatible Android device.

## Project Information

**Project Name:** HabitFlow

**Project Type:** Android Mobile Application

**Development Language:** Kotlin

**Development Environment:** Android Studio

**Database:** Room Database

## License

This project is developed for educational and academic purposes.
