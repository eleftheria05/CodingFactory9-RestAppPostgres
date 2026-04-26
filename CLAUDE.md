# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Commands

```bash
# Build & Run
./gradlew clean build       # Full build with tests
./gradlew bootRun           # Run with active profile (default: dev)
./gradlew bootJar           # Create executable JAR at build/libs/eduapp-postgres.jar

# Testing
./gradlew test              # Run all tests (uses H2 in-memory DB)
./gradlew test --tests "gr.aueb.cf.eduapp.SomeTest"  # Run a single test class

# On Windows use gradlew.bat instead of ./gradlew
```

## Architecture

Spring Boot 3.5.11 / Java 21 REST API for an educational registry (Coding Factory). Manages teachers, users, authentication, and geographic regions.

**Tech stack:** Spring Data JPA + Hibernate, MySQL 8.x (H2 for tests), Flyway migrations, JWT auth (jjwt 0.11.5), Springdoc OpenAPI, Spring Security RBAC, Spring AOP + Retry, Spring Async.

**Package root:** `gr.aueb.cf.eduapp`

### Layered structure

```
api/          → REST controllers (thin layer, delegate to services)
service/      → Business logic (interface + impl pattern, e.g. ITeacherService + TeacherServiceImpl)
repository/   → Spring Data JPA repositories
model/        → JPA entities (all extend AbstractEntity)
dto/          → Request/response DTOs (separate Insert/Update/ReadOnly variants)
mapper/       → DTO ↔ Entity via Mapper.java
specification/ → JPA Criteria for dynamic filtering (TeacherSpecification)
validator/    → Business rule validators (TeacherInsertValidator, TeacherEditValidator)
core/         → Infrastructure: ErrorHandler (@RestControllerAdvice), OpenApiConfig, exceptions/, filters/
authentication/ → JwtService, AuthenticationService, CustomUserDetailsService
security/     → SecurityConfiguration, JwtAuthenticationFilter, custom 401/403 handlers
runner/       → ApplicationRunners for background jobs
```

### Key design patterns
- **Soft deletes:** `AbstractEntity` has `deleted` + `deletedAt` fields; use `PATCH /{uuid}` to soft-delete
- **Async jobs:** `EligibleService` uses `@Async`; clients poll `GET /api/v1/eligible/report/{jobId}`
- **Exception hierarchy:** All domain exceptions extend `AppGenericException`; `ErrorHandler` maps them to HTTP responses
- **Dynamic queries:** `TeacherSpecification` uses JPA Criteria API for filter/search combinations

### Database
- Schema managed by Flyway: `V1__initial_schema.sql`, `V2__insert_regions.sql`, `V3__insert_roles_capabilites.sql`
- DDL auto: `validate` (Flyway owns schema, Hibernate only validates)
- Connection via env vars: `MYSQL_HOST`, `MYSQL_PORT`, `MYSQL_DB`, `MYSQL_USER`, `MYSQL_PASSWORD`

### Security
- JWT Bearer tokens, expiry 3h (`app.security.jwt-expiration=10800000`)
- BCrypt strength 12 for passwords
- RBAC via `@PreAuthorize`; roles and granular capabilities seeded by V3 migration
- CORS configured via `allowed.origins` property (comma-separated)
- Session policy: `STATELESS`

### Profiles
- `dev` (default) — MySQL, debug logging
- `staging` / `prod` — separate property files
- Tests run with H2 (no profile needed)

### API
- Base path: `/api/v1/`
- Auth endpoint: `POST /api/auth/authenticate` → returns JWT
- File upload: `POST /api/v1/teachers/{uuid}/amka-file` (multipart), stored at `file.upload.dir` (default: `uploads/`)
- Swagger UI: `GET /swagger-ui/index.html`
- OpenAPI spec: `GET /v3/api-docs`
