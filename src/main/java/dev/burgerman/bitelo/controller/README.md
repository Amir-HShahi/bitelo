Package: controller

Purpose
- REST API controllers exposing application functionality to the frontend/mobile clients.

Key controllers (examples)
- `AuthController.java` — Authentication endpoints (login, refresh token).
- `PaymentController.java` — Create/accept payment requests.
- `ProfileController.java` — User profile endpoints (upload avatars, update profile).
- `WalletController.java` — Wallet management endpoints (balances, sweeps).
- `ChatController.java` — WebSocket/REST chat endpoints.

Guidelines
- Controllers should be thin: validate input, call service layer, return DTOs.
- Use `@RestController` and map to clear route paths. Prefer `ResponseEntity<T>` for status control.
- Centralize exception handling in `GlobalExceptionHandler` (in `config`).

Testing
- Use `MockMvc` or WebTestClient for controller integration tests.
- Mock service layer dependencies to unit-test controller behavior.