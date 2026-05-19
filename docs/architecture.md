# Architecture

> **Last updated:** 2026-05-19 - keep this header current.

## 1. Purpose

Reportage Market is a multivendor REST API where **vendors** publish paid
*reportages* (articles / news reports / investigative pieces) and **buyers**
purchase per-item access. **Admins** moderate vendor submissions before they
go live.

## 2. Stack at a glance

| Concern         | Choice                                          |
| --------------- | ----------------------------------------------- |
| Language        | Kotlin 1.9 on JDK 21                            |
| Framework       | Spring Boot 3.3                                 |
| Persistence     | Spring Data JPA + Hibernate                     |
| Database        | PostgreSQL 16 (prod), H2 (local dev only)       |
| Migrations      | Flyway                                          |
| Auth            | Spring Security + JWT (stateless)               |
| API docs (live) | springdoc-openapi -> Swagger UI                 |
| Build           | Gradle (Kotlin DSL)                             |
| Container       | Multi-stage Dockerfile + docker-compose         |
| CI              | GitHub Actions                                  |

See the matching ADRs in [`adr/`](./adr/README.md) for the reasoning behind
each major choice.

## 3. Module layout

The codebase is organized by **bounded context**, not by technical layer:

```
com.reportagemarket
├── ReportageMarketApplication.kt   // entry point
├── config/                          // OpenAPI, Spring Security wiring
├── security/                        // JwtService, JwtAuthenticationFilter, UserDetails
├── common/                          // ApiError, GlobalExceptionHandler, PageResponse
├── user/                            // User entity + auth (register/login/me)
├── vendor/                          // Vendor store profile
├── reportage/                       // Reportages, categories, publish workflow
└── order/                           // Order, OrderItem, Purchase, payment hook
```

Each package contains its **entity, repository, DTOs, service, and controller**.
This keeps related logic close together and makes it easy to extract a context
into its own module later if needed.

## 4. Request flow (typical purchase)

```
Buyer (HTTP/JSON)
   │
   ▼
JwtAuthenticationFilter  ──► resolves user from Bearer token
   │
   ▼
Spring Security FilterChain
   │     (role / endpoint authorization)
   ▼
@RestController (e.g. OrderController)
   │
   ▼
@Service (OrderService) ──► transactional business logic
   │
   ▼
Spring Data JPA repository ──► PostgreSQL
   │
   ▼
DTO mapper ──► JSON response
```

Errors anywhere in the stack are caught by `GlobalExceptionHandler` and
returned as a uniform `ApiError` JSON body.

## 5. Reportage lifecycle (state machine)

```
        ┌──────────┐  vendor submits  ┌────────────────┐  admin publishes  ┌────────────┐
        │  DRAFT   │ ───────────────► │ PENDING_REVIEW │ ───────────────►  │ PUBLISHED  │
        └──────────┘                  └────────────────┘                   └─────┬──────┘
             ▲                                │                                  │
             │              admin rejects     │                                  │ vendor/admin
             │   ◄────────────────────────────┘                                  │ archives
             │                                                                   ▼
             │                                                              ┌────────────┐
             └──────────────────── archive ─────────────────────────────►   │  ARCHIVED  │
                                                                            └────────────┘
```

Buyers can only purchase reportages whose status is `PUBLISHED`.

## 6. Auth & roles

- **Stateless JWT** carried in the `Authorization: Bearer <token>` header.
- Three roles: `ADMIN`, `VENDOR`, `BUYER`. The role lives on the `User` row and
  is encoded into the JWT claim `role`.
- Public endpoints (no auth required):
  - `POST /api/auth/register`, `POST /api/auth/login`
  - `GET /api/reportages/**`, `GET /api/vendors/**`
  - `/v3/api-docs/**`, `/swagger-ui/**`, `/actuator/health`, `/actuator/info`
- Method-level checks via `@PreAuthorize("hasRole('VENDOR')")` etc.

## 7. Data ownership

```
User 1───1 Vendor
              │ 1
              │
              ▼ *
          Reportage *───* Category
              ▲
              │ *
          OrderItem *───1 Order *───1 User (as buyer)
                                       ▲
                                       │
                          Purchase *───┘   (granted access to a Reportage)
```

Key invariants enforced in the services and at the DB level:

- `vendors.user_id` is unique - a user has at most one vendor profile.
- `reportages.slug` is globally unique (auto-suffixed if needed).
- `purchases (buyer_id, reportage_id)` is unique - a buyer never owns the same
  reportage twice.
- An order moves through statuses only via the service methods (`PENDING ->
  PAID`, `PENDING -> CANCELLED`, etc.) - never via direct repository writes.

## 8. What is intentionally *not* here yet

These are out of scope for the initial scaffold; track them as follow-up work:

- Real payment gateway integration (Stripe / Paddle / local PSP). The current
  `POST /api/orders/{id}/pay` is a placeholder.
- Email verification, password reset, refresh tokens.
- File upload for reportage media (we only store a `contentUrl`).
- Vendor payouts / commission accounting.
- Search (full-text). Listing currently uses simple JPA pagination.
- Rate limiting / abuse protection.

Each of these is a candidate for its own ADR + implementation PR.
