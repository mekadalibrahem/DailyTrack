# DailyTrack Release 1.1 - Plan

## UI Modernization & Theme Realignment
- [done] **Align Palette with App Icon:** Update `colors.xml` to match the icon's color scheme (Blue Background, Green Checkmark).
- [inProgress] Migrate `CreateHabitDialog` to `BottomSheetDialogFragment`.
    - Update Layout `dialog_create_habit.xml` with BottomSheet style and action buttons.
    - Update `CreateHabitDialog.java` to extend `BottomSheetDialogFragment`.
- [notStarted] Migrate `CreateCategoryDialog` to `BottomSheetDialogFragment`.
- [notStarted] Implement "Quick Log" BottomSheet from Habits list.
- [notStarted] Improve Empty State visuals with themed illustrations.

## Architectural Refactoring (MVVM)
- [notStarted] Enable **View Binding** in `build.gradle.kts`.
- [notStarted] Refactor `MainActivity` and Fragments to use View Binding.
- [notStarted] Create `HabitViewModel` and migrate data loading from `HabitsFragment`.
- [notStarted] Create `CategoryViewModel` for `CategoriesFragment`.
- [notStarted] Maintain **Java Only** implementation.

## Global Rules
- Language: **Java Only** (No Kotlin).
- No `findViewById` (Use **View Binding**).
- Status Prefixes: `[notStarted]`, `[inProgress]`, `[testing]`, `[done]`.
- **ID Naming Pattern (New Layouts/Items):** `<type-prefix>_<fileName>_<ItemType>_<whatDo>`
    - `i` -> item, `f` -> fragment, `d` -> dialog/bottomsheet, `v` -> view.
    - Example: `d_CreateHabit_MaterialButton_save`
