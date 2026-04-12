# GymFlow Project Guidelines

## Working reality first

- Treat the `docs/` folder as the source of truth for product scope, architecture direction, and delivery process, but distinguish **planned structure** from **implemented code**.
- The current runnable application is the Spring Boot app in `backend/apps/api`.
- `frontend/` exists, but there is no `package.json` or runnable frontend app yet. Treat frontend structure in the docs as planned until code is added.
- Do not assume documented paths such as `contracts/`, `infra/`, or `.github/workflows/` exist unless they are present in the workspace or you are explicitly creating them.

## Architecture

- Follow the modular monolith direction described in `docs/architecture.md`.
- Use `backend/apps/api` as the backend composition root.
- Preserve the intended backend dependency rules from `backend/pom.xml` and `docs/architecture.md`:
  - `modules/* -> libs/*` is allowed.
  - `modules/* -> modules/*` is not allowed.
  - `apps/api` is where modules and libs are composed.
- Prefer event-driven coordination over direct cross-module coupling.
- Preserve the multi-tenant model and database-enforced tenant isolation. Do not weaken PostgreSQL Row-Level Security assumptions when adding persistence or authorization logic.

## Build and test

- Backend baseline: Java 25 and Spring Boot 4.0.5.
- On Windows, prefer the Maven wrapper in `backend/apps/api`:
  - `./mvnw.cmd test`
  - `./mvnw.cmd verify`
  - `./mvnw.cmd spring-boot:run`
- Backend tests use Testcontainers and require Docker to be running.
- `backend/pom.xml` documents the intended multi-module structure, but today only `apps/api` is active.
- Treat frontend build/test commands described in the docs as future-state guidance until frontend code is added.

## Conventions

- Prefer planning-first changes: if architecture, scope, or delivery assumptions change, update the relevant document in `docs/`.
- Keep changes aligned with the contract-first API direction in `docs/architecture.md` and `docs/product-plan.md`.
- When adding API behavior, stay consistent with the documented conventions: versioned `/api/v1/...` routes, RFC 7807 error responses, cursor-based pagination, UUID identifiers, and idempotency for mutation flows where applicable.
- Preserve append-only audit expectations and India-first compliance constraints documented in `docs/product-plan.md` and `docs/requirements.md`.
- When code and docs diverge, call out the gap clearly in your summary instead of silently assuming the docs are already implemented.

## Docs to consult

- See `docs/architecture.md` for architecture boundaries, stack, testing strategy, and developer quickstart.
- See `docs/requirements.md` for roles, feature requirements, dependencies, and payment lifecycle rules.
- See `docs/product-plan.md` for roadmap, scope decisions, constraints, and the decision log.
- See `docs/team-and-process.md` for planning order, delivery principles, and readiness checklists.
