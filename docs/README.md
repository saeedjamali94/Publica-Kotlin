# Reportage Market - Technical Documentation

Welcome. This folder is the **source of truth** for how the system is built
and why. It lives in the same repo as the code so it can be **reviewed in PRs**
and **updated alongside the code that it describes**.

## Map

| Document                                            | Purpose                                                            |
| --------------------------------------------------- | ------------------------------------------------------------------ |
| [`architecture.md`](./architecture.md)              | High-level architecture, modules, request flow.                    |
| [`domain-model.md`](./domain-model.md)              | Entities, relationships, key invariants.                           |
| [`api.md`](./api.md)                                | REST endpoint reference + how to use Swagger UI.                   |
| [`setup.md`](./setup.md)                            | How to run the project locally (Gradle and Docker).                |
| [`deployment.md`](./deployment.md)                  | How to ship to a server / cloud environment.                       |
| [`contributing-docs.md`](./contributing-docs.md)    | **Read this before editing docs** - rules to keep them up to date. |
| [`adr/`](./adr/README.md)                           | Architecture Decision Records (one file per decision).             |

## Update workflow (in one line)

> If your PR changes behavior, design, or how the system is run -
> **update the doc in the same PR**. See
> [`contributing-docs.md`](./contributing-docs.md).
