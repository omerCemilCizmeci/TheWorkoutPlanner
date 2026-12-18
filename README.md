# The Workout Planner

A simple Android app for planning weekly workouts. Users create an account, log in, and manage their own list of exercises for each day of the week.

## Features

- **User accounts:** register and log in with a username, password and security answer
- **Workout management (CRUD):** add, view, edit and delete workouts
- **Workout details:** name, muscle group, sets, reps, duration (minutes), day of the week and notes
- **Per-user data:** each user sees only their own workouts
- **Session handling:** stays logged in between launches until the user logs out
- **Light and dark theme** support

## Tech Stack

- Java 11
- Android SDK (min SDK 24, target SDK 36)
- SQLite (`SQLiteOpenHelper`) for local storage
- RecyclerView + CardView for the workout list
- Material Components, ConstraintLayout
- Gradle (Kotlin DSL)

## Project Structure

```
app/src/main/java/com/example/theworkoutplanner/
├── LoginActivity.java          # Login screen
├── RegisterActivity.java       # Sign-up screen
├── MainActivity.java           # Workout list for the logged-in user
├── AddEditWorkoutActivity.java # Create / edit / delete a workout
├── WorkoutAdapter.java         # RecyclerView adapter
├── DatabaseHelper.java         # SQLite tables: users, workouts
├── User.java                   # User model
└── Workout.java                # Workout model
```

## Getting Started

1. Clone the repository:
   ```bash
   git clone https://github.com/omerCemilCizmeci/TheWorkoutPlanner.git
   ```
2. Open the project in Android Studio.
3. Let Gradle sync, then run the app on an emulator or a device (Android 7.0+).

## Note

This is a course project. All data is stored locally on the device and passwords are saved in plain text, so it is not intended for production use.
