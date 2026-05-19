# reportage-market

A multivendor REST API for selling **reportages** (articles, news reports,
investigative pieces). Vendors publish, admins moderate, buyers purchase
per-item access.

Built with **Kotlin + Spring Boot 3** on **JDK 21**, persisted in
**PostgreSQL**, shipped as a Docker image, documented live with
**Swagger UI** and in markdown under [`/docs`](./docs/README.md).

## Quick start

```bash
# Option A - fastest, in-memory H2
./gradlew bootRun

# Option B - production-like, PostgreSQL in Docker
docker compose up --build
```

Then open:

- API root: <http://localhost:8080>
- Swagger UI (live API reference): <http://localhost:8080/swagger-ui.html>
- Health: <http://localhost:8080/actuator/health>

Full setup walkthrough: [`docs/setup.md`](./docs/setup.md).

## Documentation

All technical docs live in [`/docs`](./docs/README.md) and are versioned in
this repo. **The "how to keep docs up to date" rules are in
[`docs/contributing-docs.md`](./docs/contributing-docs.md)** - please read it
before opening your first PR.

Highlights:

- [Architecture](./docs/architecture.md) - request flow, modules, lifecycles.
- [Domain model](./docs/domain-model.md) - entities, relationships, invariants.
- [API reference](./docs/api.md) - curated endpoint overview.
- [Deployment](./docs/deployment.md) - env vars, container, migrations.
- [ADRs](./docs/adr/README.md) - architecture decisions and their reasoning.

## Project layout

```
reportage-market/
├── build.gradle.kts              # Gradle build (Kotlin DSL)
├── settings.gradle.kts
├── Dockerfile                    # multi-stage JDK build -> JRE runtime
├── docker-compose.yml            # app + Postgres
├── docs/                         # technical docs (this is where you read)
│   └── adr/                      # architecture decision records
├── .github/workflows/ci.yml      # GitHub Actions CI
└── src/
    ├── main/
    │   ├── kotlin/com/reportagemarket/
    │   │   ├── ReportageMarketApplication.kt
    │   │   ├── config/           # OpenAPI + Spring Security wiring
    │   │   ├── security/         # JWT filter, service, UserDetails
    │   │   ├── common/           # ApiError, global exception handler
    │   │   ├── user/             # auth + user entity
    │   │   ├── vendor/           # vendor profile
    │   │   ├── reportage/        # core domain - reportages, categories
    │   │   └── order/            # orders, items, purchases
    │   └── resources/
    │       ├── application.yml
    │       ├── application-dev.yml
    │       ├── application-docker.yml
    │       └── db/migration/     # Flyway migrations
    └── test/
        └── kotlin/com/reportagemarket/
```

## License

Proprietary. Replace this section when you decide on a license.
