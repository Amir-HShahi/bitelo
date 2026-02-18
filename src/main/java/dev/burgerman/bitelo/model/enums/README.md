Package: model.enums

Purpose
- Centralized domain enumerations used across models and services (e.g., transaction types, statuses).

Guidelines
- Prefer explicit `toString()` or mapping helpers when enum values are persisted or exposed via API.
- Avoid adding behavior to enums that depends on external services.

Testing
- Add unit tests for any mapping logic that converts enums to/from external representations.