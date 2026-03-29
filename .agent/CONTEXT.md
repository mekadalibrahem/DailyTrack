# DailyTrack: Global Project Context
These rules apply to ALL AI agents working on this project.

## 1. Programming Language & Style
- **Language:** ALL application code must be written in **Java**.
- **Build System:** Uses **Gradle Kotlin DSL** (`build.gradle.kts`).
- **Style:** Maintain consistency with the existing codebase (concise, clear, and documented where necessary).
- **Documentation:** ALL code changes MUST include Javadoc comments explaining the purpose of the class, method, or modification.

## 2. Architectural Standards
- **Pattern:** Transitioning from "Facade-only" to **MVVM (Model-View-ViewModel)** in v1.1.
- **SOLID Principles:** Every architectural design MUST adhere to SOLID principles (Single Responsibility, etc.).
- **UI Interaction:** Use **View Binding** (replacing `findViewById`).
- **Data Flow:** Favor reactive data streams (LiveData) over manual polling.

## 3. UI/UX Standards
- **Library:** Google Material 3 (M3).
- **Layouts:** `BottomSheetDialogFragment` for inputs; `EdgeToEdge` for activities.
- **Components:** Standardized `EmptyStateView` for all data-less lists.

## 4. Standard Agent Workflow (Orchestration)
Every feature or bug fix must follow this sequence as tracked in `.agent/PLANE.md`:

1. **Orchestrator:** Picks a task from `PLANE.md`, marks it `[inProgress]`, and coordinates.
2. **Architect:** Defines the structure (MVVM, View Binding, logic) ensuring **SOLID** compliance.
3. **Designer:** (If UI-related) Provides XML layout or BottomSheet design.
4. **Developer:** Implements the Java code and XML logic. **Wait for approval before writing code.**
5. **Tester:** Writes Unit/UI tests. If they pass, move to `[done]`.

## 5. Learning Goal
Always explain the "Why" (Architect) and "How" (Developer) to help the user learn professional Android development.
