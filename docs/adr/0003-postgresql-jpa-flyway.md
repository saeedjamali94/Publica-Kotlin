# 0003. Use PostgreSQL with Spring Data JPA and Flyway

- **Status:** Accepted
- **Date:** 2026-05-19

## Context

The domain (users, vendors, reportages, orders, purchases) is **highly
relational with strong invariants** (unique constraints, foreign keys,
transactional state transitions). We need first-class transactions and
declarative integrity.

## Decision

- **PostgreSQL 16** as the primary store.
- **Spring Data JPA** (Hibernate) for the data layer.
- **Flyway** for schema migrations.
- **H2 (PostgreSQL mode)** only as a local-dev convenience.

## Consequences

- Positive: invariants like `UNIQUE (buyer_id, reportage_id)` for purchases
  are enforced at the DB level, not just in code.
- Positive: Flyway gives us a deterministic, versioned schema history.
- Negative: Hibernate has sharp edges (N+1 queries, fetch types). We mitigate
  by setting `spring.jpa.open-in-view=false` and keeping entities small.
- Follow-up: add Testcontainers for tests that need real PostgreSQL
  behavior (full-text, JSON, advisory locks).

## Alternatives considered

- **MongoDB** - the data is not document-shaped; we'd rebuild relational
  features (joins, FK checks) in app code.
- **JOOQ** - excellent for SQL-heavy services; overkill here, and forfeits
  Spring Data's repository abstraction.
- **Run migrations manually** - error-prone; rejected. Flyway runs on boot.
