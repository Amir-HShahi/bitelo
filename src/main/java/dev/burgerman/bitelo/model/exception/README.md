Package: model.exception

Purpose
- Custom exceptions related to domain logic and validation.

Guidelines
- Define clear exception types (e.g., `InsufficientFundsException`, `PaymentNotFoundException`) and map them to HTTP responses in `GlobalExceptionHandler`.
- Keep exceptions lightweight; include helpful messages and debugging info where appropriate.

Testing
- Unit-test services to ensure expected exceptions are thrown for invalid states.
- Verify `GlobalExceptionHandler` maps exceptions to correct HTTP statuses.