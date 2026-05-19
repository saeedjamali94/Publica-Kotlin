# 0005. Use springdoc-openapi for live API docs

- **Status:** Accepted
- **Date:** 2026-05-19

## Context

API documentation that is maintained by hand goes stale within weeks. We
want a reference that is **mechanically derived from the code** and can be
explored interactively by integrators.

## Decision

Use **springdoc-openapi** to generate an OpenAPI 3 spec from controller
annotations and serve **Swagger UI** at `/swagger-ui.html`. The
`OpenApiConfig` bean wires in API metadata and the Bearer-JWT security
scheme.

## Consequences

- Positive: the spec at `/v3/api-docs` is always in lockstep with the code.
- Positive: integrators can try endpoints from the browser.
- Negative: very low - one extra dependency, a few annotations on
  controllers.

We keep a hand-written `docs/api.md` as a curated quick-reference, because
a raw OpenAPI dump is unfriendly as a first-read.

## Alternatives considered

- **Spring REST Docs + AsciiDoc** - excellent (and contract-tested via real
  tests), but heavier ceremony than this small marketplace needs day one.
  Reconsider when the API gets serious external consumers.
- **Hand-maintained OpenAPI YAML** - drifts from the code; rejected.
