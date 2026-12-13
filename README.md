# FlashcardApp

FlashcardApp is an offline-first Android app for studying with flashcards and spaced repetition. It is built with Kotlin and Jetpack Compose.

The app runs entirely offline. Profiles, study sets, cards, and review history live in a local Room database. The active profile selection is stored in Preferences DataStore. The app requests no internet or shared-storage permissions, disables Android backups, and excludes Room and DataStore from backup and device transfer.

## Features

- **Local profiles.** Create, rename, select, and delete profiles. Deletion requires confirmation. Duplicate names are rejected after trimming and case-insensitive comparison, including names with Unicode characters. Preferences DataStore restores the selected profile across restarts. Switching profiles clears the previous profile's navigation stack and shows only the new profile's library.
- **Study sets and two-sided text flashcards.** Create, edit, and delete sets and cards. Set screens show live totals and ready-to-study counts. Editing set details or card text preserves review history and schedules. Unsaved editor drafts survive configuration changes and failed saves.
- **Scheduled study (`Start study`).** A session freezes a queue of due and overdue cards (`dueDay <= today`), followed by new cards (`dueDay == null`). Tap a card to flip it and reveal the answer before rating it **Remembered** or **Forgot**. A Room transaction writes the `ReviewLog` and updates the schedule together. A failed save can be retried, and Exit and Back are blocked while a grade is being saved.
- **Read-only review (`Start review`).** Review every card in a set in creation order, including cards scheduled for a future day. Ratings count toward the session summary without changing stored schedules or review logs.
- **Review summary.** Both modes show reviewed, remembered, and forgot counts. Recall is the percentage of rated cards marked Remembered, rounded to a whole number. The percentage is omitted when zero cards were rated.

## Screenshots

<table>
  <tr>
    <td align="center"><img src="presentation/assets/screenshots/01_profiles.png" alt="Local profiles and profile management actions" width="220"><br>Profiles</td>
    <td align="center"><img src="presentation/assets/screenshots/02_set_list.png" alt="Study set list with card counts" width="220"><br>Study sets</td>
    <td align="center"><img src="presentation/assets/screenshots/03_set_detail.png" alt="Set details with Study and Review actions" width="220"><br>Set details</td>
  </tr>
  <tr>
    <td align="center"><img src="presentation/assets/screenshots/05_study_front.png" alt="Front of a flashcard before the answer is revealed" width="220"><br>Card front</td>
    <td align="center"><img src="presentation/assets/screenshots/06_study_back.png" alt="Revealed flashcard with Remembered and Forgot actions" width="220"><br>Card back</td>
    <td align="center"><img src="presentation/assets/screenshots/07_review_summary.png" alt="Review summary with counts and recall percentage" width="220"><br>Review summary</td>
  </tr>
</table>

## Spaced Repetition Schedule

New cards start at stage 0 with no due date. The next due date is calculated from the local calendar date of the rating. The library uses the current local day when it resumes, and `Start study` rechecks eligibility before opening a session. [ReviewRules.kt](app/src/main/java/com/example/flashcardapp/domain/ReviewRules.kt)

| Rating | Current stage | Next stage | Due in |
| --- | ---: | ---: | ---: |
| Remembered | 0 | 1 | 1 day |
| Remembered | 1 | 2 | 3 days |
| Remembered | 2 | 3 | 7 days |
| Remembered | 3 | 4 | 14 days |
| Remembered | 4 | 5 | 30 days |
| Remembered | 5 or 6 | 6 | 60 days |
| Forgot | Any | 0 | 1 day |

## Tech Stack & Architecture

The single `:app` module uses MVVM, unidirectional data flow, repositories, and manual dependency injection. Compose sends user actions to ViewModels and renders observable UI state. Repositories provide access to Room and DataStore. `AppContainer` wires the repositories, and `AppViewModelFactory` supplies them to ViewModels. The project follows patterns from [Android Basics with Compose](https://developer.android.com/courses/android-basics-compose/course).

| Component | Configuration |
| --- | --- |
| UI | Kotlin 2.2.10, Jetpack Compose BOM 2026.02.01, Material 3 dark theme |
| Navigation and state | Navigation Compose 2.10.2, Lifecycle/ViewModel 2.11.0, Kotlin Coroutines 1.10.2 |
| Local storage | Room 2.8.5 with KSP 2.3.14 and exported schema v1, Preferences DataStore 1.3.0 |
| Android SDK | `minSdk 24`, `compileSdk 37`, `targetSdk 37` |
| Java compatibility | Java 11 source and target compatibility, with core library desugaring for `java.time` on API 24+ |
| Build tools | Android Gradle Plugin 9.3.3, Gradle wrapper 9.5.0 |

## Project Structure

```text
app/src/main/java/com/example/flashcardapp/
├── AppContainer.kt           # Wires repositories to local storage
├── AppViewModelFactory.kt    # Creates ViewModels with dependencies and route arguments
├── FlashcardApplication.kt   # Owns the application-scoped container
├── MainActivity.kt           # Hosts the Compose app
├── data/                    # Profile, library, and review repositories
│   └── local/               # Room database, entities, and DAOs
├── domain/                  # Input validation, scheduling, and recall calculation
└── ui/
    ├── profile/             # Profile selection and management
    ├── library/             # Set list, set details, and editors
    ├── study/               # Study, review, and session summary
    ├── navigation/          # Navigation graph and profile-scoped back stack
    └── theme/               # Material 3 colors and typography
```

## Getting Started (Build & Test)

Open the repository in an Android Studio version that supports AGP 9.3. Install Android SDK Platform 37 and configure Gradle to use JDK 17 or later. Use an Android device or emulator running API 24 or newer to run the app and instrumented tests. [AGP 9.3 compatibility](https://developer.android.com/build/releases/agp-9-3-0-release-notes)

From the repository root, build the debug APK, run JVM tests, and run instrumented tests with a device or emulator connected.

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
./gradlew connectedDebugAndroidTest
```

- [`app/src/test`](app/src/test) covers domain validation, spaced-repetition rules, and ViewModel behavior.
- [`app/src/androidTest`](app/src/androidTest) covers Room and DataStore integration, grade transactions, and Compose navigation.
