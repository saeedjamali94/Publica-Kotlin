# Local setup

> **Last updated:** 2026-05-19

You have two ways to run the app locally: **(A) Gradle + H2 (fastest)** or
**(B) Docker Compose + Postgres (most production-like)**.

## Prerequisites

- **JDK 21** (Temurin recommended). Verify: `java -version`.
- **Gradle wrapper** (`gradlew` / `gradlew.bat`) - committed to the repo. You
  do *not* need a system Gradle install.
- **Docker Desktop 4.30+** if you want to use option B.

> **First-time setup of the Gradle wrapper:** this repo ships the
> `gradle-wrapper.properties` and the `gradle/` folder but the binary
> `gradle-wrapper.jar` and the `gradlew` script are generated on first build.
> If `./gradlew` is missing on your machine, run **one** of:
>
> ```bash
> # If you have any Gradle installed locally:
> gradle wrapper --gradle-version 8.10.2
>
> # Or use the bootstrap helper in the project (see contributing-docs.md).
> ```

## Option A - Gradle + H2 (recommended for development)

```bash
./gradlew bootRun
```

This uses the `dev` profile by default (see `application.yml` ->
`spring.profiles.default: dev`) which points at an in-memory H2 database in
PostgreSQL compatibility mode. Flyway migrations still run on every start.

Open:

- API root: <http://localhost:8080>
- Swagger UI: <http://localhost:8080/swagger-ui.html>
- H2 console: <http://localhost:8080/h2-console>
  (JDBC URL `jdbc:h2:mem:reportage;MODE=PostgreSQL;DB_CLOSE_DELAY=-1`,
  user `sa`, blank password)

## Option B - Docker Compose + Postgres

```bash
docker compose up --build
```

Brings up:

- `postgres` on `localhost:5432` (db `reportage`, user `reportage`, password `reportage`)
- `app` on `localhost:8080`, profile `docker`

To stop and wipe the DB volume:

```bash
docker compose down -v
```

## Running tests

```bash
./gradlew test
```

Tests use the `dev`/H2 stack by default. Add Testcontainers when you need
PostgreSQL-specific behavior.

## Useful env vars

| Variable                  | Default                          | Purpose                              |
| ------------------------- | -------------------------------- | ------------------------------------ |
| `SPRING_PROFILES_ACTIVE`  | `dev` (or `docker` in container) | Picks the right `application-*.yml`  |
| `APP_JWT_SECRET`          | placeholder                      | base64-encoded JWT signing secret    |
| `APP_JWT_EXPIRATION_MS`   | `3600000` (1h)                   | JWT lifetime                         |
| `DB_HOST` / `DB_PORT`     | `postgres` / `5432`              | Used by the `docker` profile         |
| `DB_NAME` / `DB_USER` / `DB_PASSWORD` | `reportage`              | Used by the `docker` profile         |

**Generate a real JWT secret** (64 random bytes, base64):

```bash
# Linux / macOS
openssl rand -base64 64

# Windows PowerShell
[Convert]::ToBase64String([System.Security.Cryptography.RandomNumberGenerator]::GetBytes(64))
```

## Smoke test

```bash
# Register a vendor
curl -X POST http://localhost:8080/api/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"email":"alice@example.com","password":"correcthorse","displayName":"Alice","role":"VENDOR"}'

# Log in (save the token)
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"alice@example.com","password":"correcthorse"}' | jq -r .token)

# Whoami
curl http://localhost:8080/api/auth/me -H "Authorization: Bearer $TOKEN"

# Create a reportage as a vendor
curl -X POST http://localhost:8080/api/reportages \
  -H "Authorization: Bearer $TOKEN" -H 'Content-Type: application/json' \
  -d '{"title":"Investigative Piece #1","summary":"A teaser","body":"Full content","price":4.99,"currency":"USD","categorySlugs":["investigative"]}'
```
