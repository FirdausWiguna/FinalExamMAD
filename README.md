# FinalExamMAD

Final exam project for Mobile Application Development.
It is a simple Android app for student subject enrollment, made with Java and SQLite.

## What the app does

- Register and login with Student ID and password
- Choose subjects from a list
- Total credits cannot be more than 24
- Save the chosen subjects and see the summary
- Logout

## Tech

- Java, Android Studio
- SQLite (local database, no internet needed)
- minSdk 24, targetSdk 37

## Pages

- `LoginActivity` - login page (first page)
- `RegisterActivity` - make a new account
- `MenuActivity` - main menu
- `SubjectActivity` - select subjects
- `SummaryActivity` - list of enrolled subjects and total credits

Database logic is in `DatabaseHelper.java`. It has 3 tables: `students`, `subjects`, and `enrollments`. The subject data (IS101 - IS112) is added automatically the first time the app runs.

## How to run

1. Clone this repo
2. Open it in Android Studio
3. Sync Gradle, then run on an emulator or phone
4. Register a new student first, then login

## Author

Firdaus Wiguna
