Package: services

Purpose
- Business logic and orchestration layer. Services implement domain rules, coordinate repositories, and call external clients.

Key services (examples)
- `AuthService.java`, `AccountBalanceService.java`, `CentralWalletService.java`, `ChatService.java`.

Guidelines
- Keep services transactional where multiple DB operations must be atomic (`@Transactional`).
- Prefer small, focused services; avoid a single god-service.
- External integrations (Tron RPC, Cloudinary) should be wrapped in client classes with retry/backoff policies.

Testing
- Unit-test service logic with mocked repositories and external clients.
- Add integration tests for critical flows (deposit processing, sweep execution) using TestContainers where appropriate.