# DailyTrack

DailyTrack is a modern Android application designed to help users track their daily habits and monitor their progress over time. Built with a focus on simplicity and data integrity, it provides a comprehensive suite of features for habit management.

## 🚀 Features

- **Habit Categories**: Organize your habits into custom categories for better management and filtering.
- **Habit Management**: Create, update, and delete habits with ease.
- **Detailed Tracking**: Log your habit execution and view a complete history of your logs.
- **Progress Insights**: Visualize your progress with total time spent on habits across daily, weekly, and monthly views.
- **Data Integrity**: Robust database architecture using Room with enforced foreign key constraints and cascade deletions.
- **Modern UI**: Clean and responsive interface built with Material Design 3 components, including support for dark mode and handled empty states.

## 🛠️ Tech Stack

- **Language**: Java
- **Minimum SDK**: 29 (Android 10)
- **Target SDK**: 36 (Android 15)
- **Database**: [Room Persistence Library](https://developer.android.com/training/data-storage/room)
- **UI Components**: [Material Design 3](https://m3.material.io/), [RecyclerView](https://developer.android.com/guide/topics/ui/layout/recyclerview), [ConstraintLayout](https://developer.android.com/training/constraint-layout)
- **Navigation**: [Jetpack Navigation Component](https://developer.android.com/guide/navigation)
- **Other**: [Android Splashscreen API](https://developer.android.com/develop/ui/views/launch/splash-screen), [Vector Drawables](https://developer.android.com/develop/ui/views/graphics/vector-drawable-resources)
- **Reactive:** LiveData for lifecycle-aware data streaming
- **Logging:** Custom `DailyLog` wrapper for security

## 🏗️ Architecture

The project follows a structured approach for data management and separation of concerns:
- **Repositories**: Handle data operations between the Room database and the rest of the application.
- **Services**: Contain business logic for habits and categories.
- **Facade**: A `DatabaseFacade` provides a simplified interface to the UI layer for accessing underlying services.
- **AppManager**: A singleton managing the lifecycle of the database and shared components.

## 📂 Project Structure

- `app/src/main/java/.../database`: Contains Room entities, DAOs, and database configuration.
- `app/src/main/java/.../database/repositories`: Data access layer.
- `app/src/main/java/.../database/services`: Data Business logic layer.
- `app/src/main/java/.../adapters`: UI adapters for lists.

### ID Naming Convention

Format: `<type-prefix>_<fileName>_<ItemType>_<whatDo>`
- `a_`: Activity
- `f_`: Fragment
- `d_`: Dialog / BottomSheet
- `i_`: List Item
- `v_`: Custom View

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details (if available).
