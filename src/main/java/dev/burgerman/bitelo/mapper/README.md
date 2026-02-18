Package: mapper

Purpose
- Map between domain models and DTOs used by controllers and services.

Key classes (examples)
- `UserMapper.java`, `ChatMapper.java`, `PaymentRequestMapper.java` — mapping helpers.

Guidelines
- Prefer MapStruct or explicit mapping helpers for predictable behavior.
- Keep mappings idempotent and avoid embedding business logic in mappers.

Testing
- Add unit tests for mappers to ensure all fields map correctly and nulls are handled.