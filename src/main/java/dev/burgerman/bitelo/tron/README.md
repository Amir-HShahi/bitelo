Package: tron

Purpose
- Clients and DTOs for interacting with the Tron blockchain (on-chain operations, broadcasting transactions, querying balances).

Guidelines
- Keep blockchain interactions isolated behind clear interfaces.
- Provide test doubles or mocks for the Tron client for CI and unit tests.
- Implement rate limiting and retry/backoff for RPC calls.

Testing
- Use contract tests or mocked RPC servers for integration tests; avoid hitting mainnet in CI.
- Validate transaction construction and signing logic with known vectors.