# EduApp REST API

A Spring Boot 3 RESTful web service for managing the Coding Factory educational registry. It provides endpoints to manage teachers, users, and utility operations, uses JWT-based authentication/authorization, MySQL with Flyway migrations (H2 for tests), and exposes interactive API documentation via Swagger UI.


## Tech Stack
- Language: Java 21 (AWS Corretto toolchain configured in Gradle)
- Frameworks/Libraries:
  - Spring Boot 3.5.x (Web, Data JPA, Validation, Security, AOP, Retry)
  - JWT (io.jsonwebtoken jjwt-api/impl/jackson)
  - Springdoc OpenAPI (Swagger UI)
  - Flyway (Core + MySQL)
  - Lombok
  - Apache Tika (file type detection)
  - Apache Commons Lang
- Database:
  - MySQL (dev/prod) via Spring Data JPA
  - H2 (runtime-only for testing)
- Build/Package Manager: Gradle (with Gradle Wrapper)
- Logging: Spring Boot logging + Logback configuration


## Requirements
- Java 21 (JDK 21)
- Gradle Wrapper (included) — no need to install Gradle
- MySQL 8.x (for dev/prod profiles)

Optional (for convenience):
- cURL or HTTP client (HTTPie, Postman, IntelliJ HTTP client) for testing endpoints


## Entry Point
- Main class: `gr.aueb.cf.eduapp.EduAppApplication`
- Spring Boot fat JAR name: `eduapp.jar` (configured in `build.gradle`)

Run modes are controlled by Spring profiles: `dev` (default), `staging`, `prod`.


## Configuration and Environment Variables
Spring Boot profiles and properties are defined under `src/main/resources`.

Common (application.properties):
- `spring.profiles.active` — default active profile (default: `dev`)
- `spring.application.name=eduapp`
- `server.port=8080`
- `security.bcrypt.strength=12`

Dev profile (application-dev.properties):
- Database (MySQL) — can be overridden via environment variables:
  - `MYSQL_HOST` (default: `localhost`)
  - `MYSQL_PORT` (default: `3306`)
  - `MYSQL_DB`   (default: `school9csrdev`)
  - `MYSQL_USER` (default: `user9`)
  - `MYSQL_PASSWORD` (default: `12345`)
- JPA / Hibernate
  - `spring.jpa.hibernate.ddl-auto=validate`
  - `spring.jpa.open-in-view=false`
- Flyway
  - `spring.flyway.enabled=true`
  - `spring.flyway.locations=classpath:db/migration`
  - `spring.flyway.baseline-on-migrate=true`
- Security (JWT)
  - `app.security.secret-key` (a long random key; override in prod)
  - `app.security.jwt-expiration` (milliseconds; default: `10800000` = 3h)
- CORS
  - `allowed.origins` (comma-separated list)
- File upload
  - `file.upload.dir=uploads/`
  - `spring.servlet.multipart.max-file-size=5MB`
  - `spring.servlet.multipart.max-request-size=5MB`

Staging/Prod profiles: see `application-staging.properties` and `application-prod.properties` to set the respective DB and security values.

How to pass variables:
- Environment variables (preferred)
- JVM/System properties, e.g. `-DMYSQL_HOST=db` or `--spring.profiles.active=prod`


## Setup
1. Ensure MySQL is running and an empty database exists (matching `MYSQL_DB`).
2. Set environment variables for DB credentials if you need different values than the defaults.
3. Build the project with the Gradle wrapper.

On Windows (PowerShell):
- `./gradlew.bat clean build`

On macOS/Linux:
- `./gradlew clean build`

Flyway migrations run automatically on application startup (when `spring.flyway.enabled=true`).


## Running the Application
Using Gradle (recommended during development):
- Windows: `./gradlew.bat bootRun`
- macOS/Linux: `./gradlew bootRun`

Using the packaged JAR:
1. Build: `./gradlew bootJar`
2. Run:
   - Default (dev): `java -jar build/libs/eduapp.jar`
   - With profile: `java -jar build/libs/eduapp.jar --spring.profiles.active=prod`

Server will start at `http://localhost:8080` by default.


## API Documentation (Swagger UI)
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- OpenAPI YAML: `http://localhost:8080/v3/api-docs.yaml`

The UI supports JWT Bearer authorization via the “Authorize” button.


## Authentication
- Obtain a JWT by calling: `POST /api/auth/authenticate` with valid credentials
- Supply the token in requests as: `Authorization: Bearer <token>`

Some endpoints are permitted to all as configured in `SecurityConfiguration` (e.g., teacher POST, certain GETs, eligible report endpoints, Swagger UI), while others require appropriate roles/authorities.


## Notable Endpoints
- Teachers: `/api/v1/teachers` (create, get by UUID/VAT/AMKA, pagination/filters, upload AMKA file)
  - Upload AMKA file: `POST /api/v1/teachers/{uuid}/amka-file` (multipart/form-data, field: `amkaFile`)
- Users: `/api/v1/users` (admin-restricted operations; see security config)
- Eligible (async report demo):
  - Start: `POST /api/v1/eligible/report` → returns `jobId`
  - Poll: `GET /api/v1/eligible/report/{jobId}` → returns job status/result

Consult Swagger UI for the full list and schemas.


## Scripts and Common Gradle Tasks
- `clean` — clean build outputs
- `build` — compile, test, and package
- `bootRun` — run the application in the current profile
- `bootJar` — build the executable fat JAR (`build/libs/eduapp.jar`)
- `test` — run unit/integration tests

Examples:
- Windows: `./gradlew.bat test`
- macOS/Linux: `./gradlew test`


## Tests
- Framework: JUnit 5 (JUnit Platform)
- Run tests:
  - Windows: `./gradlew.bat test`
  - macOS/Linux: `./gradlew test`
- H2 is available as a runtime-only dependency to support repository/service tests independent of MySQL.


## Project Structure
High-level layout:
```
edu9-rest-app/
├─ build.gradle
├─ settings.gradle
├─ gradlew / gradlew.bat / gradle/
├─ src/
│  ├─ main/
│  │  ├─ java/gr/aueb/cf/eduapp/
│  │  │  ├─ EduAppApplication.java              # Entry point
│  │  │  ├─ api/                                # REST controllers (Teacher, User, Eligible)
│  │  │  ├─ authentication/                     # JWT services and user details
│  │  │  ├─ core/                               # Error handling, OpenAPI config
│  │  │  ├─ dto/                                # Data transfer objects
│  │  │  ├─ mapper/                             # Entity ↔ DTO mappers
│  │  │  ├─ model/                              # JPA entities and static data
│  │  │  ├─ repository/                         # Spring Data repositories
│  │  │  ├─ security/                           # Security configuration and filters
│  │  │  ├─ service/                            # Service layer implementations
│  │  │  ├─ specification/                      # JPA Specifications
│  │  │  └─ validator/                          # Input validators
│  │  └─ resources/
│  │     ├─ application.properties              # Base config
│  │     ├─ application-dev.properties          # Dev profile
│  │     ├─ application-staging.properties      # Staging profile
│  │     ├─ application-prod.properties         # Prod profile
│  │     ├─ db/migration/                       # Flyway migrations (V1__, V2__, V3__)
│  │     ├─ db/queries/                         # SQL queries used in services
│  │     └─ logback-spring.xml                  # Logging config
│  └─ test/java/gr/aueb/cf/eduapp/              # Tests
├─ HELP.md
└─ uploads/                                     # Runtime uploaded files (git-tracked here for sample)
```


## Database and Migrations
- Uses Flyway to manage schema and seed data.
- Migration scripts live in `src/main/resources/db/migration`:
  - `V1__initial_schema.sql`
  - `V2__insert_regions.sql`
  - `V3__insert_roles_capabilites.sql`
- On startup (with Flyway enabled), pending migrations are applied automatically.


## File Uploads
- Uploaded files are stored under the directory configured by `file.upload.dir` (default: `uploads/`).
- Multipart limits can be configured via Spring properties.
- The application uses Apache Tika to validate file content types.


## Running With Different Profiles
- Dev (default): `./gradlew bootRun`
- Staging: `./gradlew bootRun --args='--spring.profiles.active=staging'`
- Prod: `java -jar build/libs/eduapp.jar --spring.profiles.active=prod`

Override DB/JWT settings using environment variables or `--key=value` arguments as needed.


## Logging
- Logback configuration is at `src/main/resources/logback-spring.xml`.
- Sample logs are stored under the `logs/` directory.


## License
- OpenAPI metadata references the license "CC0 1.0 Universal" for the API documentation.
- If this is intended to be the project license as well, add a LICENSE file with CC0-1.0 terms. Otherwise, replace this section with your chosen license and a corresponding LICENSE file.


## Notes
- CORS allowed origins are configured via `allowed.origins` and enforced via Spring Security CORS configuration.
- Some endpoints are deliberately permitted to ease local development/testing; tighten them for production.
