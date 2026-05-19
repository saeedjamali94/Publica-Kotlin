# 0006. Organize code by bounded context, not by layer

- **Status:** Accepted
- **Date:** 2026-05-19

## Context

A classic Spring layout puts every entity in `model/`, every repo in
`repository/`, every controller in `controller/`. This optimizes for
"finding all entities" but pessimizes for "understanding the user domain"
- the thing you actually want to do when you change behavior.

## Decision

Group code by **bounded context** (`user`, `vendor`, `reportage`, `order`).
Each context contains its entity, repository, DTOs, service, and
controller. Cross-cutting code lives in `common/`, `security/`, `config/`.

## Consequences

- Positive: a feature is one folder. Reading a feature does not require
  jumping across the source tree.
- Positive: makes future extraction into a microservice trivial - the
  package is already the boundary.
- Negative: developers used to "controller/service/repo" layout need a
  brief orientation. Covered in `docs/architecture.md` section 3.

## Alternatives considered

- **Package-by-layer (`controller/`, `service/`, `repository/`)** -
  conventional, but encourages cross-feature coupling at every layer.
