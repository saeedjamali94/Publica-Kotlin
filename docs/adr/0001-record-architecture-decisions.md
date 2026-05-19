# 0001. Record architecture decisions

- **Status:** Accepted
- **Date:** 2026-05-19
- **Deciders:** founding team

## Context

We need to remember *why* we picked the technologies and patterns that we
did. Code reveals the *what*; ADRs reveal the *why*. Without them, every new
engineer re-litigates settled questions.

## Decision

Maintain Architecture Decision Records in `docs/adr/`. One file per decision,
numbered sequentially, append-only. Status transitions go through new ADRs
that *Supersede* old ones.

## Consequences

- Positive: durable, searchable history of choices.
- Positive: PRs that change a core decision are forced to articulate the
  trade-off (the ADR itself).
- Negative: small process overhead. Acceptable.

## Alternatives considered

- **Confluence / external wiki** - drifts from the code, dies first.
- **Code comments only** - decisions get lost in `git blame` archaeology.
