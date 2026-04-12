← [Executive Summary](01-executive-summary.md) | [Index](00-index.md) | [Next](03-roles-permissions.md) →

# PART 2: ARCHITECTURE & TECH STACK

## Planning Guardrail

This document defines GymFlow's target architecture, platform choices, and cross-cutting technical direction.

It is intentionally a planning document. It does not prescribe package structure, code patterns, database schema, deployment scripts, or implementation logic.

## Target Architecture

### Phase 1: Modular Monolith

- A single backend application with clearly separated business modules.
- Strong module boundaries are required from the start so the product can scale in complexity without becoming tightly coupled.
- Internal module interactions should remain event-friendly so later extraction stays possible.

### Phase 2+: Selective Service Extraction

- High-change, high-volume, or compliance-sensitive capabilities may be separated later.
- Extraction remains a scale and operating-model decision, not a default starting point.
- Payment, notification, and analytics capabilities are the most likely future extraction candidates, but only after live-product learning justifies the move.

### Why This Direction

- A modular monolith is the fastest route to a reliable Phase 1 product.
- It keeps operational overhead manageable for a small team.
- It preserves a clean future path toward service decomposition without forcing distributed-system complexity too early.

## Platform Baseline

| Area | Baseline | Planning Intent |
|------|----------|-----------------|
| **Backend Runtime** | Java 25 | Use the current platform baseline for long-term support, modern language/runtime capabilities, and future-proofing |
| **Backend Framework** | Spring Boot 4.0.x | Standardize on the current Spring Boot generation for new development |
| **Frontend** | React 19 + Vite 8 + TypeScript 6 | Keep the client modern, fast, and strongly typed |
| **API Contract** | OpenAPI 3.1 | Treat the API contract as a product asset from Phase 1 onward |
| **Database** | PostgreSQL | Primary relational system for tenant-aware business operations |
| **Delivery Model** | Docker-first | Keep environments operationally consistent across local, CI, and hosted stages |

## Spring Boot 4.0.x And Java 25 Direction

GymFlow should explicitly plan around the current platform generation instead of treating version upgrades as an afterthought.

### Capabilities We Intend To Leverage

- Spring Boot 4.0.x as the standard application foundation for new backend work.
- Spring Boot 4.0.x support for API versioning so internal and future partner APIs evolve cleanly.
- Spring Boot 4.0.x HTTP service client support for external provider integrations.
- Spring portfolio null-safety improvements as part of a stronger correctness baseline.
- Spring Boot production-ready capabilities for observability, health, metrics, tracing, and operational insight.
- Java 25 as the default language/runtime target, with modern concurrency and language features considered during implementation when they clearly improve correctness or maintainability.
- AOT and native-image readiness kept as an optimization path to evaluate later, not a Phase 1 commitment.

### Guardrail

The docs should state that GymFlow will use the latest stable platform capabilities where they create clear value, but they should not preselect exact classes, annotations, or coding patterns before implementation begins.

## Tech Stack Direction

### Frontend

| Layer | Technology Direction | Why |
|-------|----------------------|-----|
| **Framework** | React 19 + Vite 8 SPA | Fast feedback loop, strong ecosystem, good fit for authenticated business software |
| **Language** | TypeScript 6.x | Type safety across feature and API boundaries |
| **Routing** | TanStack Router | Strong routing model for a modular dashboard application |
| **Server State** | TanStack Query v5 | Useful for cache control, retries, and async workflows |
| **Client State** | Zustand | Lightweight shared UI state where needed |
| **UI Layer** | shadcn/ui + Radix UI | Accessible component foundation with full ownership of implementation |
| **Styling** | Tailwind CSS v4 | Consistent design delivery without custom CSS overhead |
| **Forms and Validation** | React Hook Form + Zod | Practical form handling and boundary validation |
| **Testing** | Vitest + React Testing Library + Playwright | Unit, component, and end-to-end coverage across the user journey |

### Backend

| Layer | Technology Direction | Why |
|-------|----------------------|-----|
| **Framework** | Spring Boot 4.0.x | Primary backend application framework |
| **Language** | Java 25 | Platform baseline for all new backend work |
| **Architecture** | Modular monolith first | Best balance of speed, maintainability, and operational simplicity |
| **API Style** | REST + OpenAPI 3.1 | Broad compatibility and strong governance |
| **Persistence** | Spring Data JPA + Hibernate 7 | Mature relational data tooling |
| **Migrations** | Flyway | Controlled database change management |
| **Security** | Spring Security + OIDC/OAuth2 resource server model | Strong baseline for authenticated SaaS flows |
| **Async Communication** | Internal module events plus durable external event handling | Loose coupling without overcommitting to service sprawl |
| **Scheduling** | Spring scheduling support | Required for expiry, retries, reporting, and operational jobs |
| **Testing** | JUnit 5 + Mockito + Testcontainers | Fast unit coverage with realistic integration verification |

### Platform And Operations

| Concern | Direction | Planning Intent |
|---------|-----------|-----------------|
| **Database** | PostgreSQL | Tenant-aware operational data and reporting base |
| **Caching** | Redis | Performance, ephemeral state, and operational counters |
| **Messaging** | Apache Kafka | Durable external and integration-driven event handling |
| **File Storage** | S3-compatible object storage | Portable storage for invoices, documents, media, and exports |
| **Secrets** | Vault-based secret management | Centralize secret handling across environments |
| **Reverse Proxy / Edge** | Nginx + Cloudflare | Origin protection, routing, TLS, and edge controls |
| **Monitoring** | Prometheus + Grafana | Metrics and dashboards |
| **Logging** | Loki | Structured log aggregation |
| **Tracing** | OpenTelemetry + Tempo | Cross-system trace visibility |
| **Delivery** | GitHub Actions + Docker Compose | Repeatable, low-ops delivery model for planned phases |

## API Planning Principles

- APIs remain noun-oriented and versioned.
- OpenAPI 3.1 remains the contract source of truth.
- Error handling should follow standard problem details semantics.
- Pagination, idempotency, and auditability should be designed consistently across modules.
- Public API access is a later commercial capability, but governance starts in Phase 1.

## Identity And Tenancy Model

- A single authenticated account can hold multiple roles when business rules allow it.
- Organizations represent the business boundary.
- Gyms or locations represent operational sites.
- Franchise roll-up access is explicit, limited, and auditable.
- Authorization scope and active working context are related but not the same thing.

## Communication Model

| Workflow Type | Planning Direction |
|---------------|--------------------|
| **Within the modular monolith** | Prefer event-friendly module interactions and avoid hidden cross-module coupling |
| **External provider interactions** | Treat as durable, failure-aware workflows |
| **Operational notifications** | Decouple user-facing delivery from the initiating business action |
| **Reporting and analytics propagation** | Favor asynchronous propagation where immediate consistency is not required |

## Non-Functional Direction

- The platform should remain secure, auditable, and tenant-aware from Phase 1.
- Operational visibility is not optional; health, metrics, logs, and tracing should be first-class concerns.
- Performance targets should be defined at the product level and validated continuously.
- The architecture should stay portable and avoid unnecessary vendor lock-in.

## Documentation Rule For Future Updates

Architecture docs may define target direction, platform choices, design constraints, and principles.

They must not become a substitute for implementation design. Code samples, SQL policy templates, framework wiring, and repository structure belong in engineering execution material, not in the main planning docs.

---

> **Note:** `docs/impl-plan/codebase-setup.md` remains the separate engineering setup reference. The main `docs/` set should stay planning-first.

**See also:** [Executive Summary](01-executive-summary.md), [Roles & Permissions](03-roles-permissions.md)
