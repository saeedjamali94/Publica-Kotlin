# Deployment

> **Last updated:** 2026-05-19

This document covers how to deploy the API to a real environment. The
scaffold deliberately stays vendor-neutral - choose the bits you need.

## 1. Build the artifact

```bash
./gradlew clean bootJar
```

Produces `build/libs/reportage-market-<version>.jar`. The jar is fully
self-contained except for the JVM (use JDK 21).

## 2. Build the container image

```bash
docker build -t your-registry/reportage-market:<version> .
```

The Dockerfile is multi-stage:

1. `eclipse-temurin:21-jdk` - runs `./gradlew bootJar`.
2. `eclipse-temurin:21-jre` - copies the jar, runs as the non-root user
   `spring`, exposes port 8080.

It has a built-in `HEALTHCHECK` hitting `/actuator/health`.

## 3. Configuration

The runtime is configured via **environment variables** (not edits to
`application.yml`). Required in any non-dev environment:

| Variable                              | Required | Notes                                |
| ------------------------------------- | -------- | ------------------------------------ |
| `SPRING_PROFILES_ACTIVE`              | yes      | Typically `docker` or a custom one   |
| `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` | yes | PostgreSQL connection            |
| `APP_JWT_SECRET`                      | **yes**  | base64, 64+ random bytes             |
| `APP_JWT_EXPIRATION_MS`               | no       | Default 3600000 (1h)                 |
| `JAVA_OPTS`                           | no       | e.g. `-XX:MaxRAMPercentage=75.0`     |

> **Never** ship the placeholder JWT secret to production. Rotate it at the
> first sign of compromise; rotation will invalidate all outstanding tokens.

## 4. Database

- Run **PostgreSQL 16** (or compatible). Provision the database and a role
  that owns it.
- Flyway runs **automatically on app startup**. Migrations live in
  `src/main/resources/db/migration` and are versioned `V1__init.sql`,
  `V2__seed_categories.sql`, ...
- To add a migration: create `V<N>__<short_description>.sql` with the next
  integer. **Never edit a migration that has already been applied** in any
  environment - add a new one instead.

## 5. Health, metrics, and observability

- Liveness/readiness: `/actuator/health` (public).
- Metrics: `/actuator/metrics` (auth-restricted).
- Logs go to stdout; ship them with your usual log aggregator.

Add OpenTelemetry / Micrometer Prometheus when you need it - they slot in
behind the existing actuator setup.

## 6. Suggested deploy targets

The image runs anywhere that runs OCI containers. Common picks:

- **Docker Compose** on a single VM (mirrors local setup).
- **Kubernetes** - one `Deployment` for `app`, a managed Postgres
  (CloudSQL / RDS / Aiven) for the DB.
- **Fly.io / Railway / Render** - point at the Dockerfile, set the env vars,
  attach a Postgres add-on.

## 7. CI/CD hook

GitHub Actions runs build + test + docker-image smoke build on every PR
(`.github/workflows/ci.yml`). To publish images, extend that workflow with a
`docker/login-action` step and a `docker/build-push-action` step gated on
`refs/tags/v*`.

## When to update this file

- New required environment variable.
- New deployment target adopted by the team.
- Migration policy changes.
