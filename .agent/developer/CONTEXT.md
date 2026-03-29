# Developer Context (DailyTrack)
- **Environment:** Java (Primary language), Gradle Kotlin DSL (`build.gradle.kts`).
- **Implementation Detail:** Fragments currently use `AppManager.getInstance(requireContext())` and `runOnUiThread` frequently.
- **Immediate Task:** Refactor UI layers to use **View Binding**. Prepare to convert `CreateHabitDialog` and `CreateCategoryDialog` into `BottomSheet` implementations.
- **Data Logic:** Habit logs are tracked by `durationSeconds` and `startTimestamp`.