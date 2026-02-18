Package: util

Purpose
- Utility classes and helpers used across the codebase (formatters, validators, helper converters).

Guidelines
- Keep utilities generic and well-documented.
- Avoid putting business logic in `util` — prefer services for domain behavior.

Testing
- Unit-test utilities thoroughly as they are widely reused across the codebase.