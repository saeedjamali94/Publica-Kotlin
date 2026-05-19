# 0002. Use Kotlin + Spring Boot on JDK 21

- **Status:** Accepted
- **Date:** 2026-05-19

## Context

We need a backend stack that is productive, hires well, and has a mature
ecosystem for the kind of CRUD + workflow + auth code this marketplace
needs.

## Decision

Use **Kotlin 1.9** on **JDK 21** with **Spring Boot 3.3**. Build with
**Gradle (Kotlin DSL)**.

## Consequences

- Positive: Kotlin removes most JVM boilerplate while staying 100%
  interoperable with the enormous Spring/Java ecosystem.
- Positive: JDK 21 is the current LTS - virtual threads, modern GCs.
- Positive: Spring Boot has first-class starters for everything we need
  (web, security, data, validation, actuator, OpenAPI).
- Negative: JPA + Kotlin requires the `kotlin-jpa` and `kotlin-allopen`
  plugins (configured in `build.gradle.kts`).

## Alternatives considered

- **Node.js / NestJS** - fine for I/O-heavy work but weaker for the
  transactional / domain-modeled core of a marketplace.
- **Go** - excellent for tiny services; loses developer velocity once we
  need rich domain modeling, validation, and integrations.
- **Plain Java + Spring Boot** - same framework, more boilerplate. Kotlin
  is the better default in 2026 for new green-field Spring projects.
