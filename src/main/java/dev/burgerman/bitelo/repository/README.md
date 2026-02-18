Package: repository

Purpose
- Spring Data repositories for persisting domain entities.

Key repos (examples)
- `UserRepo.java`, `TransactionRepo.java`, `CentralWalletRepo.java`, `PaymentRequestRepo.java`, `DepositWalletRepo.java`.

Guidelines
- Keep repository interfaces focused on queries; complex queries can be moved to custom repository implementations.
- Use projections or DTO-based queries to avoid loading large entities unnecessarily.

Testing
- Integration test repositories against an embedded PostgreSQL or TestContainers.
- Verify indexes and query performance for critical paths (ledger queries, balance lookups).