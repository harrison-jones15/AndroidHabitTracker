# Habit Tracker

An Android habit-tracking app built with Kotlin and Jetpack Compose. Create habits, track daily completion streaks, and set reminders to help maintain a routine.

## Features

- Create, edit, and delete habits with a name, description, category, and reminder time.
- Mark a habit complete once per day and track its current streak.
- Browse habit details, share streak progress, or add a habit to your calendar.
- Schedule daily habit reminders and manage the app's notification preference in Settings.
- Adapt the layout for compact and larger screens.
- Store habits locally with Room and save preferences with DataStore.

## Tech stack

- Kotlin and Jetpack Compose with Material 3
- AndroidX Navigation Compose
- Room for local habit storage
- Preferences DataStore for settings
- Gradle Kotlin DSL

## Requirements

- Android Studio with Android SDK Platform 36 installed
- JDK 17
- An Android device or emulator running Android 7.0 (API 24) or later

The app's minimum SDK is API 24 and its target SDK is API 36. On Android 13 (API 33) and later, Android also requires notification permission before reminders can display.

## Build and run

Open the project directory in Android Studio, allow Gradle sync to finish, then run the `app` configuration on a device or emulator.

You can also build from a terminal using the Gradle wrapper:

**Windows**

```powershell
.\gradlew.bat assembleDebug
```

**macOS / Linux**

```bash
./gradlew assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Tests

Run local unit tests with:

```text
gradlew test
```

Run Android instrumented tests on a connected device or emulator with:

```text
gradlew connectedAndroidTest
```

On Windows, use `.\gradlew.bat` instead of `gradlew`; on macOS and Linux, prefix the command with `./`.

## Project structure

```text
app/src/main/java/com/example/mad_coursework_f424566/
├── data/           Habit model, Room database, DAO, repository, and preferences
├── notifications/  Daily reminder scheduling and receiver
├── provider/       Habit ContentProvider and contract
├── ui/screens/     Habit list, detail, add/edit, and settings screens
├── ui/theme/       Compose theme, colors, and typography
└── viewmodel/      Habit and settings state
```
