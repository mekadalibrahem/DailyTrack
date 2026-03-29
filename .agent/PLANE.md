# DailyTrack Release 1.1 - Plan

## UI Modernization & Theme Realignment
- [notStarted] **Align Palette with App Icon:** Update `colors.xml` to match the icon's color scheme (Blue Background, Green Checkmark).
    - Primary: Blue (e.g., `#304097`)
    - Tertiary/Success: Green
- [notStarted] Migrate `CreateHabitDialog` to `BottomSheetDialogFragment`.
- [notStarted] Migrate `CreateCategoryDialog` to `BottomSheetDialogFragment`.
- [notStarted] Implement "Quick Log" BottomSheet from Habits list.
- [notStarted] Improve Empty State visuals with themed illustrations.

## Architectural Refactoring (MVVM)
- [notStarted] Enable **View Binding** in `build.gradle.kts`.
- [notStarted] Refactor `MainActivity` and Fragments to use View Binding.
- [notStarted] Create `HabitViewModel` and migrate data loading from `HabitsFragment`.
- [notStarted] Create `CategoryViewModel` for `CategoriesFragment`.
- [notStarted] Maintain **Java Only** implementation.

## Quality & Testing
- [notStarted] Unit tests for `HabitService` and business logic using JUnit.
- [notStarted] Unit tests for `PeriodCalculator`.
- [notStarted] Database integration tests for Category-Habit relationship (Android Instrumented Tests).
- [notStarted] Basic Espresso UI Tests for critical flows (Create Habit, Complete Habit).

## Global Rules Reminder
- Language: **Java Only** (No Kotlin).
- No `findViewById` (Use **View Binding**).
- Status Prefixes: `[notStarted]`, `[inProgress]`, `[testing]`, `[done]`.
