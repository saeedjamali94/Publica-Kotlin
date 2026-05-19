# API reference

> **Last updated:** 2026-05-19
>
> The **authoritative, always-current** API reference is the live Swagger UI:
> [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
> (and the raw OpenAPI JSON at `/v3/api-docs`).
>
> The table below is a hand-maintained quick reference. **Update it when you
> add, remove, or rename an endpoint.**

## Base URL

`/api`

## Authentication

All non-public endpoints require:

```
Authorization: Bearer <jwt>
```

Get a token from `POST /api/auth/login`. The token's `role` claim drives
authorization.

## Endpoints

### Auth (`/api/auth`) - public

| Method | Path             | Description                          |
| ------ | ---------------- | ------------------------------------ |
| POST   | `/register`      | Create a buyer or vendor account     |
| POST   | `/login`         | Exchange credentials for a JWT       |
| GET    | `/me`            | Returns the current user (auth)      |

### Vendors (`/api/vendors`)

| Method | Path        | Auth      | Description                       |
| ------ | ----------- | --------- | --------------------------------- |
| GET    | `/`         | public    | Paginated list of vendor stores   |
| GET    | `/{slug}`   | public    | One vendor profile by slug        |
| PUT    | `/me`       | `VENDOR`  | Update the caller's own profile   |

### Reportages (`/api/reportages`)

| Method | Path                | Auth                | Description                                       |
| ------ | ------------------- | ------------------- | ------------------------------------------------- |
| GET    | `/`                 | public              | List published reportages (paginated)             |
| GET    | `/{slug}`           | public / buyer      | Detail. `body` returned only to buyers who bought |
| POST   | `/`                 | `VENDOR`            | Create a new DRAFT                                |
| PATCH  | `/{id}`             | `VENDOR` (owner)    | Update own reportage                              |
| POST   | `/{id}/submit`      | `VENDOR` (owner)    | DRAFT -> PENDING_REVIEW                           |
| POST   | `/{id}/publish`     | `ADMIN`             | PENDING_REVIEW -> PUBLISHED                       |
| POST   | `/{id}/archive`     | `VENDOR` / `ADMIN`  | -> ARCHIVED                                       |

### Orders (`/api/orders`)

| Method | Path                  | Auth          | Description                                |
| ------ | --------------------- | ------------- | ------------------------------------------ |
| POST   | `/`                   | authenticated | Create a PENDING order                     |
| GET    | `/`                   | authenticated | List caller's orders (paginated)           |
| GET    | `/{id}`               | owner         | One order                                  |
| POST   | `/{id}/pay`           | owner         | **Placeholder.** Mark PAID, grant Purchases |
| POST   | `/{id}/cancel`        | owner         | Cancel a PENDING order                     |
| GET    | `/me/purchases`       | authenticated | List caller's owned reportages             |

## Error format

All errors share one body shape:

```json
{
  "timestamp": "2026-05-19T10:35:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/reportages",
  "details": {
    "title": "must not be blank"
  }
}
```

`details` is present only for validation errors.

## Pagination

List endpoints use Spring `Pageable`. Common query params:

| Param   | Example          | Notes                                  |
| ------- | ---------------- | -------------------------------------- |
| `page`  | `?page=0`        | Zero-based                             |
| `size`  | `?size=20`       | Default 20                             |
| `sort`  | `?sort=createdAt,desc` | Repeatable                       |

Response shape:

```json
{
  "content": [ ... ],
  "page": 0,
  "size": 20,
  "totalElements": 137,
  "totalPages": 7,
  "last": false
}
```

## When to update this file

- New endpoint added or removed.
- Auth requirements changed (e.g. an endpoint moves from public to private).
- Response shape changes.

Swagger UI auto-updates from the code annotations, but this hand-written
overview is what new developers and integrators read **first** - keep it
honest.
