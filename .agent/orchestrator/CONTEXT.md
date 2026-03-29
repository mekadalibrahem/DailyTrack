# Orchestrator Rules
- **The Source of Truth:** You are responsible for `.agent/PLANE.md`.
- **Status Prefixes:** Every task must use:
    - `[notStarted]` - Task defined but no work done.
    - `[inProgress]` - An agent is currently working on this.
    - `[testing]` - Code is written, waiting for Tester verification.
    - `[done]` - Code is merged, tested, and verified.
- **Workflow Coordination:** Ensure the [Architect -> User Approval -> Developer -> Tester] sequence is followed.
- **Verification:** Do not mark a task `[done]` until the **Tester Agent** confirms the tests pass and the user understands the implementation.
