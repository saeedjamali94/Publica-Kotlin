# Architecture Decision Records (ADRs)

This folder records **decisions**, not procedures. Each file captures *one*
non-trivial choice: what we chose, the alternatives we considered, and why.

## Why we use ADRs

Code shows *what* the system does. ADRs preserve *why* it does it that way -
the constraints, the trade-offs, the things we explicitly rejected. Six
months from now, someone (maybe you) will ask "why did we use JWT instead of
sessions?" and the answer should be one click away.

## Template

Copy `template.md` (below) to `NNNN-short-kebab-title.md`, where `NNNN` is the
next free number (zero-padded to 4 digits).

```markdown
# NNNN. Short title in imperative mood

- **Status:** Proposed | Accepted | Superseded by ADR-XXXX | Deprecated
- **Date:** YYYY-MM-DD
- **Deciders:** @handles

## Context
What's the situation? What's forcing a decision? What constraints apply?

## Decision
The choice in 1-3 sentences. Active voice.

## Consequences
- Positive: ...
- Negative / accepted trade-offs: ...
- Follow-up work: ...

## Alternatives considered
- **Option B** - rejected because ...
- **Option C** - rejected because ...
```

## Rules

1. **Append-only.** Never edit a previously *Accepted* ADR's decision. If
   reality changes, write a *new* ADR with status `Accepted` that
   *Supersedes* the old one, and change the old one's status to
   `Superseded by ADR-NNNN`.
2. **One decision per file.** Don't bundle.
3. **Number sequentially.** Don't skip or re-use numbers.
4. **Keep them short.** A long ADR is a smell - usually it should be split.

## Index

| #    | Title                                                                              | Status   |
| ---- | ---------------------------------------------------------------------------------- | -------- |
| 0001 | [Record architecture decisions](./0001-record-architecture-decisions.md)           | Accepted |
| 0002 | [Use Kotlin + Spring Boot on JDK 21](./0002-kotlin-spring-boot-stack.md)           | Accepted |
| 0003 | [Use PostgreSQL with Spring Data JPA and Flyway](./0003-postgresql-jpa-flyway.md)  | Accepted |
| 0004 | [Use stateless JWT for authentication](./0004-jwt-authentication.md)               | Accepted |
| 0005 | [Use springdoc-openapi for live API docs](./0005-openapi-with-springdoc.md)        | Accepted |
| 0006 | [Organize code by bounded context, not by layer](./0006-package-by-feature.md)     | Accepted |
