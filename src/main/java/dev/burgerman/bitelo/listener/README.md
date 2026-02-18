Package: listener

Purpose
- Asynchronous/event-driven components that react to domain events (e.g., deposit confirmations, user creation).

Key classes (examples)
- `DepositConfirmationListener.java` — Handles deposit confirmation events and triggers ledger updates.
- `UserCreationListener.java` — Post-registration processing (welcome messages, initial ledger entries).

Guidelines
- Listeners should be idempotent and resilient to retries.
- Keep long-running work off the event thread (delegate to async executor or queue where appropriate).
- Publish domain events through a well-defined event bus or application events.

Testing
- Unit-test listener logic; simulate events and verify interactions with services/repositories.
- Integration tests can use embedded messaging or application events to verify flows.