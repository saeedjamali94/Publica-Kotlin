# 0004. Use stateless JWT for authentication

- **Status:** Accepted
- **Date:** 2026-05-19

## Context

The API will be consumed by web frontends, possibly a mobile client, and
maybe third-party integrators. We want horizontally scalable auth that
does not require a shared server-side session store on day one.

## Decision

Authenticate with **stateless JWTs** signed with HMAC-SHA256 (HS256) issued
by `/api/auth/login` and `/api/auth/register`. Carry them in
`Authorization: Bearer <token>`. Role is encoded as a claim and mirrored
into Spring Security's `GrantedAuthority`.

## Consequences

- Positive: no session table, no Redis dependency for auth.
- Positive: trivially horizontally scalable.
- Negative: **revocation is hard**. A leaked token is valid until it
  expires. We mitigate with short expiry (default 1h).
- Negative: payload size; we keep claims minimal (`sub`, `role`, `uid`).
- Follow-up: add a refresh-token endpoint backed by a `refresh_tokens`
  table so we can support sliding sessions and explicit revocation. That
  will be its own ADR.

## Alternatives considered

- **Server-side sessions** - requires a sticky session store; revocation
  is easier but ops cost is higher early.
- **OAuth2 / OIDC via an external IdP (e.g. Keycloak)** - the right answer
  once we have third-party integrators or social login; over-engineered
  for the initial scaffold.
