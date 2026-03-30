# DailyTrack Release 1.1 - Plan

## UI Modernization & Theme Realignment
- [done] **Align Palette with App Icon:** Update `colors.xml` to match the icon's color scheme (Blue Background, Green Checkmark).
- [done] Migrate `CreateHabitDialog` to `BottomSheetDialogFragment`.
- [done] Migrate `CreateCategoryDialog` to `BottomSheetDialogFragment`.
- [done] Implement "Quick Log" BottomSheet from Habits list.
- [done] Improve Empty State visuals with themed illustrations.

## Code Quality & Reliability (Orchestration Phase)
### Task 1: Robust Input Validation & Sanitization
- [done] [Architect] Design validation rules for Habit/Category names (length, whitespace, unique names) and Log durations.
- [done] [Developer] Finalize validation in `HabitsViewModel` and `CreateHabitDialog`.
- [done] [Developer] Implement validation in `CategoryViewModel` and `CreateCategoryDialog`.
- [done] [Developer] Implement edit-mode validation in `HabitDetailViewModel` and `CategoryDetailViewModel`.
- [done] [Developer] Ensure all validation messages are in `strings.xml`.
- [done] [Developer] Implement validation for `CreateHabitLogDialog` and `QuickLogBottomSheet`.
- [done] [Tester] JUnit tests to verify `Validator.java` edge cases and Service-layer rejection.

### Task 2: Advanced Error Handling (Repository & VM)
- [done] [Architect] Refactor `Repository.Callback<T>` to an interface with `onSuccess(T result)` and `onError(Exception e)`.
- [done] [Developer] Update Repositories to catch `SQLiteConstraintException` (e.g., unique name violations) and propagate via `onError`.
- [done] [Developer] Update ViewModels to expose `LiveData<String>` for error messages/Snackbars.
- [done] [Tester] Verify the app doesn't crash and provides user feedback when a duplicate category is created.
- [done] [Architect] Design `BaseRepository` to centralize threading and error handling logic.
- [done] [Developer] Refactor `HabitRepository`, `CategoryRepository`, and `HabitLogRepository` to inherit from `BaseRepository`.
- [done] [Tester] Verify existing tests still pass after repository refactoring.
- [notStarted] [Architect] Design `ErrorMapper` and `ErrorContext` for centralized technical-to-human error translation.
- [notStarted] [Developer] Implement `ErrorMapper` and refactor all ViewModels to use it for consistent error reporting.
- [notStarted] [Tester] Unit test `ErrorMapper` with various Exception types.

### Task 3: Data Integrity & Business Logic Testing
- [notStarted] [Architect] Define constraints to prevent "Time Travel" (logs in the future) and negative durations.
- [notStarted] [Developer] Implement logic in `HabitService` to reject invalid log entries.
- [notStarted] [Tester] Unit tests for `DateTimeUtils` (ensuring correct period boundaries) and `HabitService` duration aggregations.

### Task 4: Security & Privacy Audit
- [notStarted] [Architect] Identify sensitive data logging (Logcat) and verify `ProGuard/R8` rules for production.
- [notStarted] [Developer] Implement a custom Logger that disables debug logs in release builds.
- [notStarted] [Tester] Audit Logcat output to ensure no habit names or timestamps are leaked.

## Architectural Refactoring (MVVM)
- [done] Enable **View Binding** in `build.gradle.kts`.
- [done] Refactor `MainActivity` and Fragments to use View Binding.
- [done] Create `HabitViewModel` and migrate data loading from `HabitsFragment`.
- [done] Create `CategoryViewModel` for `CategoriesFragment`.
- [done] Maintain **Java Only** implementation.

## Bug Fix Section
- [done] **Habit Stats in Category Detail:** `CategoryFragment` recycler view shows habits, but `item_habit.xml` does not display duration and session count (like it does in `HabitsFragment`).

## Global Rules
- Language: **Java Only** (No Kotlin).
- No `findViewById` (Use **View Binding**).
- Status Prefixes: `[notStarted]`, `[inProgress]`, `[testing]`, `[done]`.
- **ID Naming Pattern (New Layouts/Items):** `<type-prefix>_<fileName>_<ItemType>_<whatDo>`
    - `i` -> item, `f` -> fragment, `d` -> dialog/bottomsheet, `v` -> view.
    - Example: `d_CreateHabit_MaterialButton_save`
