# Architectural Context (DailyTrack)
- **Current State:** The app uses a `Facade` (via `AppManager`) to centralize database access. Fragments manually trigger background tasks using a `TaskScheduler`.
- **Package:** `org.aristonis.dailytrack`
- **Key Components:** Room Database, Navigation Component, Material 3, Splash Screen API.
- **v1.1 Goal:** Introduce a `ViewModel` layer to decouple UI from business logic and handle configuration changes gracefully. Implement View Binding to replace `findViewById`.