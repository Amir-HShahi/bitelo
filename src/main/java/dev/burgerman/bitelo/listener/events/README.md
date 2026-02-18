Package: listener.events

Purpose
- Event model types and definitions for inter-component communication (domain events used by listeners).

Guidelines
- Keep event DTOs small and serializable.
- Include enough metadata for idempotency and auditing (e.g., eventId, timestamp).

Testing
- Validate serialization and deserialization for any persisted/transported events.
- Use small fixtures to drive listener unit tests.