# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.1] - 2024-05-22

### Added
- **MVVM Architecture:** Introduced ViewModels and LiveData to handle UI logic and data persistence, replacing the monolithic Facade pattern.
- **Material 3 Integration:** Migrated UI components to M3, including `BottomSheetDialogFragment` for habit creation and logging.
- **View Binding:** Implemented View Binding across all Activities, Fragments, and Custom Views to eliminate `findViewById`.
- **Custom Logging:** Added `DailyLog` utility to wrap `android.util.Log`, ensuring logs are stripped in release builds.
- **Empty State Management:** Added `EmptyStateView` for standardized handling of empty lists and error states.
- **Enhanced Persistence:** Updated Room DAOs to support LiveData observers for real-time UI updates.

### Changed
- **Coding Standards:** Enforced strict ID naming conventions (e.g., `d_HabitEditor_MaterialButton_save`).
- **Build System:** Migrated build logic to Gradle Kotlin DSL (`.gradle.kts`).
- **Resource Management:** Standardized string extraction to `strings.xml` to prevent build-time linking errors.

### Fixed
- Resolved "resource not found" errors in `dialog_quick_log.xml` and `item_habit.xml`.
- Fixed View Binding symbol errors in `EmptyStateView.java`.

---
## [1.0.0] - 2025-05-18

### Added

#### Habit Categories
- Create, update, and delete habit categories.
- View a structured list of all categories.
- Filter habits by their assigned categories.

#### Habit Management
- Full CRUD (Create, Read, Update, Delete) operations for habits.
- Comprehensive habit list view.
- Detailed habit information page displaying all associated logs.

#### Habit Logging
- Track habit execution with log entries.
- Calculate and display total time spent on specific habits.
- Periodic progress tracking (Daily, Weekly, Monthly views).
- Option to remove individual habit log items.

#### Architecture & Stability
- **Data Integrity**: Enforced cascade deletes (Category → Habit → HabitLog) and foreign key constraints.
- **UI UX**: Integrated `EmptyStateView` across all list fragments for better user feedback.
- **State Management**: Fragments preserve state during configuration changes like screen rotation.
- **Modern Foundation**: Uses Android Splashscreen API and Material Design 3 components.
