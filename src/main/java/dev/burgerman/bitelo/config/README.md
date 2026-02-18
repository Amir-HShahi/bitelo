Package: config

Purpose
- Central place for Spring configuration beans and cross-cutting application configuration.

Key classes (examples)
- `CloudinaryConfig.java` — Cloudinary client setup for media uploads.
- `RedisConfig.java` — Redis connection and cache configuration.
- `SecurityConfig.java` — Spring Security configuration.
- `JwtRequestFilter.java`, `JWTAuthEntryPoint.java` — JWT-based auth filter and entry point.
- `OpenApiConfig.java` — OpenAPI / Swagger settings.

Usage & extension
- Add Spring `@Configuration` classes to configure new infrastructure (e.g., metrics, mail).
- Keep environment-specific values in `application.yml` and prefer constructor injection for testability.

Notes for contributors
- Avoid logic-heavy code in config classes; use services for complex behavior.
- Document required environment variables in the repository `README.md` or `.env.example`.