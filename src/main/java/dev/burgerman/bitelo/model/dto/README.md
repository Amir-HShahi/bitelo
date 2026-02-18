Package: model.dto

Purpose
- DTOs used for API requests and responses. These are the data contracts exchanged with clients.

Guidelines
- Keep DTOs stable — changing them is a breaking API change.
- Use validation annotations (`@Valid`, `@NotNull`, `@Size`) on request DTOs.
- Separate internal model classes from public DTOs; avoid exposing sensitive fields.

Testing
- Add serialization tests and controller-level integration tests to ensure compatibility with frontend clients.