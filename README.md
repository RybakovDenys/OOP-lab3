# Sudoku (Android)

Sudoku game for Android written in Java. Generates puzzles with a unique solution, validates input and checks the final solution.

- Difficulty levels: easy, medium, hard
- Live highlighting of conflicting cells, "Check" and "Hint" actions
- i18n: English (default) and Ukrainian, switchable in the app menu (per-app locale)
- Logging through `AppLog` (wrapper over `android.util.Log`, verbose output only in debug builds)

## Build

Open the project in Android Studio (Hedgehog or newer) and run the `app` configuration,
or from the command line with a Gradle 8.7+ installation:

    gradle wrapper --gradle-version 8.7
    ./gradlew assembleDebug
    ./gradlew test

Requirements: JDK 17, Android SDK 34, minSdk 24.

## Structure

- `model/` - pure Java game logic (solver, generator, game state), covered by unit tests
- `GameViewModel` - state holder, background puzzle generation, logging of user actions
- `BoardView` - custom view that draws the board
- `MainActivity` - UI wiring, difficulty and language dialogs
