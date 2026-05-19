# Domain model

> **Last updated:** 2026-05-19

This document describes the entities, their relationships and the business
rules that the code enforces. **Update this file when you change an entity,
add a new one, or change an invariant.**

## Entities

### User
The base identity for everyone using the system - admins, vendors, and buyers.

| Field          | Type     | Notes                                           |
| -------------- | -------- | ----------------------------------------------- |
| id             | UUID     | PK                                              |
| email          | string   | unique, login identifier                        |
| passwordHash   | string   | BCrypt                                          |
| displayName    | string   | shown publicly                                  |
| role           | enum     | `ADMIN` / `VENDOR` / `BUYER`                    |
| enabled        | bool     | disabled users cannot authenticate              |
| createdAt      | instant  |                                                 |

### Vendor
A user's vendor profile. Created automatically when a user registers with
`role = VENDOR`, or on first vendor-only endpoint access.

| Field         | Type    | Notes                              |
| ------------- | ------- | ---------------------------------- |
| id            | UUID    | PK                                 |
| user          | User    | 1-to-1, unique                     |
| storeName     | string  |                                    |
| storeSlug     | string  | unique, auto-derived from name     |
| bio           | text    |                                    |
| verified      | bool    | admin-flipped trust signal         |
| payoutAccount | string? | opaque ref to the PSP customer     |
| createdAt     | instant |                                    |

### Reportage
The actual product being sold.

| Field        | Type            | Notes                                          |
| ------------ | --------------- | ---------------------------------------------- |
| id           | UUID            | PK                                             |
| vendor       | Vendor          | owner                                          |
| title        | string          |                                                |
| slug         | string          | unique, auto-suffixed on collision             |
| summary      | text            | always public                                  |
| body         | text?           | only returned to buyers who purchased it       |
| contentUrl   | string?         | external content (e.g. S3 PDF)                 |
| price        | decimal(12,2)   | >= 0                                           |
| currency     | ISO-4217 code   | 3 letters                                      |
| status       | enum            | see lifecycle below                            |
| categories   | many-to-many    | tagging                                        |
| publishedAt  | instant?        | set when status -> `PUBLISHED`                 |
| createdAt    | instant         |                                                |
| updatedAt    | instant         |                                                |

**Lifecycle:** `DRAFT -> PENDING_REVIEW -> PUBLISHED -> ARCHIVED`
(or `REJECTED` from review). See `architecture.md` section 5.

### Category
Lightweight taxonomy. Seeded by Flyway migration `V2`.

| Field | Type   | Notes  |
| ----- | ------ | ------ |
| id    | UUID   | PK     |
| name  | string | unique |
| slug  | string | unique |

### Order
A buyer's intent to purchase one or more reportages, lifecycle:
`PENDING -> PAID` (or `CANCELLED`, or later `REFUNDED`).

| Field        | Type          | Notes                          |
| ------------ | ------------- | ------------------------------ |
| id           | UUID          | PK                             |
| buyer        | User          | the purchaser                  |
| status       | enum          | see above                      |
| totalAmount  | decimal(12,2) | sum of `OrderItem.unitPrice`   |
| currency     | string(3)     | all items share one currency   |
| items        | [OrderItem]   |                                |
| createdAt    | instant       |                                |
| paidAt       | instant?      | set when status -> `PAID`      |

### OrderItem
| Field       | Type           | Notes                                |
| ----------- | -------------- | ------------------------------------ |
| id          | UUID           | PK                                   |
| order       | Order          |                                      |
| reportage   | Reportage      |                                      |
| unitPrice   | decimal(12,2)  | **snapshot** of price at order time  |
| currency    | string(3)      |                                      |

### Purchase
The actual *entitlement*. One row per `(buyer, reportage)`. Created when its
parent order transitions to `PAID`. This is the row that grants the buyer
the right to read the reportage `body` / `contentUrl`.

| Field       | Type      | Notes                                       |
| ----------- | --------- | ------------------------------------------- |
| id          | UUID      | PK                                          |
| buyer       | User      |                                             |
| reportage   | Reportage |                                             |
| order       | Order     | the order that paid for it                  |
| grantedAt   | instant   |                                             |
| (buyer_id, reportage_id) | -                 | UNIQUE constraint                          |

## Invariants (enforced in code or DB)

1. `User.email` is globally unique.
2. `Vendor.user_id` is unique - one vendor profile per user.
3. `Reportage.slug` is globally unique. The service auto-appends `-2`, `-3`...
   on collision.
4. A buyer can never end up with two `Purchase` rows for the same reportage
   (unique constraint + service guard).
5. An order may contain items from multiple vendors **but only one currency**
   (checked in `OrderService.createOrder`).
6. Buying an already-purchased reportage is filtered out; trying to buy *only*
   already-purchased items returns `400`.
7. Only `PUBLISHED` reportages may be added to a new order.
8. Reportage `body` / `contentUrl` is returned to a caller **only if** that
   caller is authenticated AND owns a `Purchase` for it (see
   `ReportageController.getBySlug`).

## When to update this file

- Adding / removing a field on any entity above.
- Adding a new entity.
- Adding or removing an invariant (especially one enforced by the DB).
- Changing the lifecycle of `Reportage` or `Order`.

If a change is large enough to be a design decision, also write an ADR in
[`adr/`](./adr/README.md).
