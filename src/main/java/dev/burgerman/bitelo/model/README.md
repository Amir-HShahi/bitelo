Package: model

Purpose
- Domain model objects representing core entities (users, transactions, wallets, ledger entries).

Key entities (examples)
- `User.java`, `Transaction.java`, `DepositWallet.java`, `CentralWallet.java`, `LedgerEntry.java`, `PaymentRequest.java`.

Structure
- Subpackages:
  - `annotation` — custom model annotations
  - `dto` — request/response DTOs
  - `enums` — domain enums
  - `exception` — model-related exceptions

Guidelines
- Models should be persistence-friendly (JPA annotations) and include basic validation where appropriate.
- Keep business logic in services; models may include convenience methods only.

Testing
- Validate JPA mappings with integration tests against an embedded DB.
- Add serialization tests for DTOs used by the API.