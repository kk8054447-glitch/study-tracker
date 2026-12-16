# Study Planner

A small, native Android study planner built with Kotlin, Jetpack Compose, and Material 3. Tasks, subjects, and the reminder preference are stored locally on the device; there are no accounts or external services.

## Features

- **Today dashboard** with today's completion progress and the next few study sessions.
- **Study tasks** with create, edit, delete, completion status, subject, date, duration, and low/medium/high priority.
- **Subjects** with add, rename, and delete. Deleting a subject keeps its tasks and clears their subject assignment.
- **Weekly view** with a Monday-to-Sunday calendar strip and a task list for the selected date.
- **Settings** with a locally saved study-reminder preference. This MVP saves the preference but does not schedule or deliver notifications.
- **Offline-first storage** using Room for planner data and Preferences DataStore for settings.

## Requirements

- Android Studio with Android SDK Platform 35 installed.
- JDK 17.
- Gradle 8.9 (provided by the included wrapper; Android Gradle Plugin 8.7.3).
- Android device or emulator running Android 8.0 (API 26) or newer.

## Run the app

1. Open this repository in Android Studio and allow Gradle to sync.
2. Select the `app` run configuration and an API 26+ device or emulator.
3. Run the app. No API keys, sign-in, or backend setup are required.

From a terminal with JDK 17 and the Android SDK configured, build a debug APK with:

```shell
./gradlew :app:assembleDebug
```

On Windows, run `gradlew.bat :app:assembleDebug`.

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Project structure

```text
app/src/main/java/com/studytracker/
  data/                 Room entities, DAO, database, repository, preferences
  MainActivity.kt       Compose navigation, screens, and task/subject editors
  PlannerViewModel.kt   UI state and planner actions
  StudyTrackerApplication.kt  App-level dependency container
```

The UI observes `Flow` state from the ViewModel. The repository abstracts Room access, and a small application-scoped container wires the database and settings store without an additional dependency-injection framework.
