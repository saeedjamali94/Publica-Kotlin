# Keeping the docs up to date

> The docs live next to the code on purpose. They are part of the product.

## The golden rule

> **If your PR changes behavior, design, or how the system is run, update
> the matching doc in the same PR.**

If you find yourself thinking "I'll update the docs later" - stop. Either do
it now or open a follow-up ticket *before* the PR merges.

## Which file should I touch?

| Change                                                          | Update                              |
| --------------------------------------------------------------- | ----------------------------------- |
| Added / removed an endpoint, or changed its auth                | `docs/api.md`                       |
| Added / removed a field on an entity, or a DB invariant         | `docs/domain-model.md`              |
| Added a new module or changed how the request flow works        | `docs/architecture.md`              |
| New required env var, new deploy step                           | `docs/deployment.md`                |
| New local-dev step (e.g. extra service to run)                  | `docs/setup.md`                     |
| A design decision worth remembering (a "why we did X not Y")    | new file in `docs/adr/`             |

## Every doc has a "Last updated" line

The header of each `.md` in this folder ends with:

```
> **Last updated:** YYYY-MM-DD
```

Bump that date whenever you touch the file. It's a cheap, honest signal of
staleness when someone opens the file six months later.

## Architecture Decision Records (ADRs)

For *decisions* (not procedures), add an ADR instead of stuffing prose into
`architecture.md`. See [`adr/README.md`](./adr/README.md) for the template
and numbering scheme. Examples of things that deserve an ADR:

- Picking a payment gateway.
- Switching from JWT to opaque tokens with a server-side session store.
- Choosing a search engine.
- Replacing PostgreSQL with something else.

ADRs are **append-only**. Wrong, outdated decisions get **superseded** by a
new ADR that points back at them - they are never deleted.

## Auto-generated bits

Two things are derived from code and **must not be hand-written**:

1. **OpenAPI spec** at `/v3/api-docs` and Swagger UI at `/swagger-ui.html` -
   generated from controller annotations by springdoc.
2. **Database schema** - the current schema is whatever the union of the
   Flyway migrations produces. Don't maintain a "current schema" SQL file by
   hand.

`docs/api.md` is a *curated overview* of the API, not a generated reference.
It exists because integrators read overviews before they read a 500-line
OpenAPI dump. Update it when you change endpoints.

## PR checklist (copy into your PR description)

```
- [ ] Code changes
- [ ] Tests
- [ ] Docs updated:
      - [ ] docs/api.md (if endpoints changed)
      - [ ] docs/domain-model.md (if entities / invariants changed)
      - [ ] docs/architecture.md (if request flow / modules changed)
      - [ ] docs/setup.md (if dev setup changed)
      - [ ] docs/deployment.md (if env / deploy steps changed)
      - [ ] new ADR in docs/adr/ (if a decision was made)
- [ ] "Last updated" dates bumped on touched docs
```
