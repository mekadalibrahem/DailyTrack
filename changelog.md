# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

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
