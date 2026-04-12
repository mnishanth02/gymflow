# GymFlow — Architecture Blueprint

Updated: 2026-04-12

## 1. Purpose and Reading Guide

This blueprint is the single architectural reference for GymFlow.

It serves two purposes:

1. Describe the architecture that is actually implemented in the repository today.
2. Define the target-state architecture the product is intentionally evolving toward.

This document is explicit about the difference between:

- **Current implementation**: what exists in the checked-in repository and is relevant for immediate engineering work.
- **Target architecture**: what the planning documents intend for the broader product scope.

When the code and the plan diverge, use this rule:

- Treat the checked-in code as the source of truth for implementation reality.
- Treat the planning docs as the source of truth for architectural direction.

This is intentionally a living document. It should be updated whenever the backend structure, dependency rules, tenancy model, event delivery approach, or deployment topology changes.

## 2. System Overview

GymFlow is a multi-tenant gym management SaaS platform for the Indian fitness market. It is being built as a backend-first system for member lifecycle, gym operations, bookings, payments, notifications, analytics, and CRM.

The architecture follows a **modular monolith** approach designed to let a solo or small team ship quickly without losing long-term architectural discipline.

### 2.1 What exists today

The current repository contains a real backend foundation with these characteristics:

- One Spring Boot deployable application in `backend/apps/api`
- Shared cross-cutting libraries in `backend/libs/*`
- Business modules in `backend/modules/*`
- PostgreSQL-backed persistence managed by Flyway
- Tenant context extraction at the HTTP boundary
- Tenant propagation into persistence via tenant-aware base entities and entity listeners
- Shared outbox persistence abstraction for future durable event publication
- Spring Security baseline and observability starter wiring in the app shell

The business layer is still intentionally skeletal. The architecture has front-loaded the hardest platform concerns first:

- build structure
- module boundaries
- tenant awareness
- security baseline
- audited entity foundations
- outbox/event foundation
- local infrastructure and CI

### 2.2 What the system is evolving toward

The target-state product expands the current foundation into a broader platform including:

- member management
- trainer operations
- booking and scheduling
- payments and invoicing
- notifications
- analytics and dashboards
- CRM workflows
- future POS and digital content capabilities

### 2.3 Core architectural properties

- **Modular monolith first**: one deployable backend application with strict internal boundaries
- **Contract-first API direction**: OpenAPI 3.1 contracts drive external interface consistency
- **Event-driven internals**: Spring events in-process, Kafka for durable external workflows
- **Multi-tenant by design**: target state uses PostgreSQL RLS; current implementation uses request-scoped tenant context and tenant-aware persistence primitives
- **India-first integrations**: Razorpay, MSG91, WorkOS, GST-aware workflows, and DLT-aware messaging strategy
- **Observability from day 1**: current baseline uses Actuator and Prometheus registry; target state adds structured logging, OpenTelemetry, Grafana, Loki, and Tempo

## 3. Architecture Strategy

### 3.1 Phase 1: Modular Monolith

GymFlow starts as a modular monolith. A single deployable backend application contains clearly separated business modules with enforced boundaries.

#### Rationale

- fastest route to a reliable product for a solo developer
- one deployment, one database, one operational monitoring surface
- strong boundaries keep the codebase clean as features grow
- internal event-friendly communication preserves an extraction path later

#### Benefits

- simpler CI/CD, debugging, and operational support
- immediate consistency is easy where business workflows need it
- shared database keeps complexity low while the system is still evolving

### 3.2 Phase 2+: Selective Service Extraction

Service extraction is a scale and operating-model decision, not the starting point.

| Candidate | Extraction trigger |
| --- | --- |
| **Payment** | High compliance sensitivity, independent scaling needs, provider-specific failure isolation |
| **Notification** | High volume, independent delivery SLAs, multiple channel providers |
| **Analytics** | Heavy read workloads, different scaling profile, potential for a different storage model |

If extraction happens, the design goal is to change the transport layer rather than redesign business logic.

- Spring Application Events can evolve into Kafka topics
- adapters can move outward while module boundaries stay conceptually intact

### 3.3 Architectural principles

The implemented and intended architecture are guided by these principles:

1. **One deployable application first**
2. **Strict module boundaries before feature growth**
3. **Shared platform concerns belong in libs, not duplicated in modules**
4. **Tenant-awareness is foundational, not a retrofit**
5. **Auditability and reliable event publication are part of the domain foundation**
6. **Future extraction should be possible without rewriting business logic**
7. **Build-time structure should prevent architectural drift where practical**

## 4. Current vs Target State

### 4.1 Current implementation state

Currently implemented backend modules:

- `apps/api`
- `libs/common`
- `libs/security`
- `libs/tenancy`
- `libs/events`
- `libs/testing`
- `modules/gym`
- `modules/identity`

Currently implemented business functionality is intentionally minimal:

- one sample `GymController`
- basic `Gym` and `UserAccount` entities
- security filter chain
- tenant request filter
- tenant-aware mapped superclasses
- outbox event persistence abstraction
- smoke-test boot verification

### 4.2 Current implementation gaps

Important gaps between the current codebase and the target architecture include:

- PostgreSQL RLS is planned but not implemented yet
- role and permission enforcement is incomplete
- outbox dispatch and Kafka publication workers are not implemented yet
- global RFC 7807 exception handling is not fully implemented
- most business modules are planned but not implemented
- the frontend structure is planned, but there is no runnable frontend application in this repository snapshot yet

### 4.3 Target state

The planning docs define a broader target platform including:

- gym
- identity
- member
- trainer
- booking
- payment
- notification
- analytics
- crm
- future POS and digital content capabilities

The current repository structure is designed to support this expansion without changing the architectural style.

## 5. Technology Stack

### 5.1 Backend

| Component | Technology | Rationale |
| --- | --- | --- |
| Runtime | Java 25 | Modern Java baseline for language features and long-term maintainability |
| Framework | Spring Boot 4.0.x | Production-ready application foundation with observability and API support |
| Persistence | Spring Data JPA + Hibernate 7 | Mature relational persistence with strong PostgreSQL support |
| Migrations | Flyway | SQL-first schema management with full database control |
| Security | Spring Security + OIDC/OAuth2 Resource Server | Standards-based authentication and authorization foundation |
| Async (internal) | Spring Application Events | In-process loose coupling within the monolith |
| Async (external) | Apache Kafka | Durable external and integration-driven workflows |
| Scheduling | Spring scheduling + ShedLock | Safe operational jobs and retries |
| API documentation | SpringDoc OpenAPI 2.8.x | OpenAPI and Swagger UI support |
| DTO mapping | MapStruct | Compile-time type-safe mapping |
| Rate limiting | Bucket4j | Fine-grained application-level throttling |
| Testing | JUnit 5 + Mockito + Testcontainers | Fast unit tests plus realistic integration verification |

### 5.2 Frontend target stack

| Component | Technology | Rationale |
| --- | --- | --- |
| Framework | React 19 + Vite 8 | Fast feedback loop and strong ecosystem for internal business software |
| Language | TypeScript 6.x | Type safety across UI and API boundaries |
| Routing | TanStack Router | Type-safe file-based routing |
| Server state | TanStack Query v5 | Caching, retries, refetching, and async workflow support |
| Client state | Zustand | Lightweight shared UI state |
| UI layer | shadcn/ui + Radix UI | Accessible component foundation with code ownership |
| Styling | Tailwind CSS v4 | Consistent utility-first styling |
| Forms and validation | React Hook Form + Zod | Practical form handling and schema validation |
| HTTP client | Axios | Configured API client with auth and error interceptors |
| Charts | Recharts | Dashboard visualization |
| Testing | Vitest + React Testing Library + Playwright | Unit, component, and end-to-end coverage |

### 5.3 Platform and infrastructure

| Concern | Technology | Intent |
| --- | --- | --- |
| Database | PostgreSQL 17 | Tenant-aware operational data, full-text search, and relational integrity |
| Caching | Redis 7 | Caching, ephemeral state, counters, and WebSocket fanout |
| Messaging | Apache Kafka (KRaft mode) | Durable asynchronous processing with retry and DLQ support |
| File storage | MinIO (S3-compatible) | Portable storage for invoices, documents, media, and exports |
| Secrets | HashiCorp Vault | Centralized secret management |
| Reverse proxy / edge | Nginx + Cloudflare | Routing, origin protection, TLS, and edge controls |
| Monitoring | Prometheus + Grafana | Metrics and dashboards |
| Logging | Loki | Structured log aggregation |
| Tracing | OpenTelemetry + Tempo | Distributed tracing |
| Delivery | GitHub Actions + Docker Compose | Repeatable CI/CD and local environment setup |
| Real-time | Spring WebSocket (STOMP) + Redis pub/sub | Live dashboard updates and occupancy counters |

## 6. Repository Topology

### 6.1 Actual repository structure today

```text
smartgym project/
├── backend/
├── contracts/
├── docs/
├── frontend/
├── infra/
└── .github/
```

### 6.2 Backend structure today

```text
backend/
├── pom.xml
├── mvnw
├── mvnw.cmd
├── apps/
│   └── api/
├── libs/
│   ├── common/
│   ├── events/
│   ├── security/
│   ├── tenancy/
│   └── testing/
└── modules/
    ├── analytics/
    ├── booking/
    ├── crm/
    ├── gym/
    ├── identity/
    ├── member/
    ├── notification/
    ├── payment/
    └── trainer/
```

### 6.3 Target-state workspace structure

```text
gymflow/
├── .github/
│   └── workflows/
│       ├── ci-backend.yml
│       ├── ci-frontend.yml
│       └── ci-contracts.yml
├── backend/
│   ├── pom.xml
│   ├── apps/
│   │   └── api/
│   ├── libs/
│   │   ├── common/
│   │   ├── security/
│   │   ├── tenancy/
│   │   ├── events/
│   │   └── testing/
│   └── modules/
│       ├── gym/
│       ├── identity/
│       ├── member/
│       ├── trainer/
│       ├── booking/
│       ├── payment/
│       ├── notification/
│       ├── analytics/
│       └── crm/
├── frontend/
│   └── src/
│       ├── app/
│       ├── routes/
│       ├── features/
│       └── shared/
├── contracts/
│   └── openapi/
│       └── gymflow-v1.yaml
├── infra/
│   ├── compose/
│   │   └── docker-compose.yml
│   ├── docker/
│   │   ├── backend.Dockerfile
│   │   └── frontend.Dockerfile
│   └── env/
│       └── *.env.example
└── docs/
```

### 6.4 Dependency direction

The dependency shape that must be preserved is:

```text
apps/api -> libs/*
apps/api -> modules/*
modules/* -> libs/*
libs/* -> libs/common (and selective cross-lib dependencies)
modules/* -X-> modules/*
```

This is one of the most important architecture rules in the repository.

## 7. High-Level Architecture Diagrams

### 7.1 C4-style system view

```text
+--------------------------------------------------------------+
|                       GymFlow Backend                        |
|                    Spring Boot Application                   |
|                      backend/apps/api                        |
+---------------------------+----------------------------------+
                            |
                            v
+--------------------------------------------------------------+
|                    Shared Platform Libraries                 |
|  common | security | tenancy | events | testing             |
+---------------------------+----------------------------------+
                            |
                            v
+--------------------------------------------------------------+
|                     Business Modules                         |
|            gym | identity | member | booking | future        |
+---------------------------+----------------------------------+
                            |
                            v
+--------------------------------------------------------------+
|                   Infrastructure Boundaries                  |
| PostgreSQL | Flyway | Kafka | OpenAPI | Actuator | Docker    |
+--------------------------------------------------------------+
```

### 7.2 Request flow

```text
HTTP Request
  -> Spring MVC
  -> SecurityFilterChain
  -> TenantContextFilter
  -> Module Controller
  -> Application / Domain / Persistence
  -> Optional OutboxEvent persistence
  -> HTTP Response
```

## 8. Core Architectural Components

### 8.1 `backend/apps/api`

#### Purpose

- composition root for the entire backend
- single deployable Spring Boot application
- aggregates all shared libraries and business modules

#### Responsibilities

- application bootstrap
- dependency composition
- runtime integration of shared concerns
- app-level configuration and packaging

#### Current implementation

- `in.gymflow.ApiApplication`
- `application.yaml`
- Flyway migration scripts
- smoke tests and Testcontainers wiring

#### Important rule

`ApiApplication` must remain in the root package `in.gymflow` so component scanning includes all modules and shared libs.

### 8.2 `backend/libs/common`

#### Common library purpose

- lowest-level shared backend foundation

#### Common library responsibilities

- audited base entity support
- shared problem and error primitives

#### Common library key abstractions

- `BaseEntity`
- `AuditableEntityListener`
- `ProblemType`

#### Evolution guidance

Good fits:

- base domain abstractions
- shared exceptions
- value-object helpers
- low-level utilities and serializers

Bad fits:

- business workflows
- module-specific DTOs
- feature-specific policies

### 8.3 `backend/libs/security`

#### Security library purpose

- shared security baseline for the whole application

#### Security library responsibilities

- stateless Spring Security filter chain
- optional auth toggle by configuration
- JWT resource server baseline
- current-user extraction

#### Security library key abstractions

- `SecurityConfiguration`
- `GymflowSecurityProperties`
- `CurrentUserProvider`

#### Implementation note

Authentication can be disabled for local skeleton work, but the target architecture assumes authentication is enabled.

### 8.4 `backend/libs/tenancy`

#### Tenancy library purpose

- shared tenant context and tenant-scoped persistence support

#### Tenancy library responsibilities

- request header extraction
- request-thread tenant context storage
- tenant propagation into JPA entity persistence

#### Tenancy library key abstractions

- `TenantContext`
- `TenantContextHolder`
- `TenantContextFilter`
- `TenancyProperties`
- `OrganizationScopedEntity`
- `GymTenantScopedEntity`
- `TenantEntityListener`

#### Implementation reality

The current code uses request headers and persistence listeners, not PostgreSQL RLS yet. The target architecture moves tenancy enforcement down to the database layer.

### 8.5 `backend/libs/events`

#### Events library purpose

- shared domain-event and outbox abstraction

#### Events library responsibilities

- represent domain events
- persist outbox events transactionally
- standardize event publication abstraction

#### Events library key abstractions

- `DomainEvent`
- `DomainEventPublisher`
- `OutboxDomainEventPublisher`
- `OutboxEvent`
- `OutboxEventRepository`
- `OutboxEventStatus`

#### Events library current state

This is an outbox persistence foundation, not yet a complete event delivery pipeline. There is no dispatcher job or Kafka publishing worker yet.

### 8.6 `backend/libs/testing`

#### Testing library purpose

- shared backend testing support

#### Testing library responsibilities

- dependency carrier for Testcontainers-related backend tests

#### Current state

Minimal today, but intended to grow into:

- test fixtures
- integration test utilities
- test data builders
- module test harnesses

### 8.7 `backend/modules/gym`

#### Gym module purpose

- gym and organization-location domain foundation

#### Gym module current responsibilities

- sample gym API entrypoint
- tenant-aware gym entity

#### Current structure

- `api/`
- `domain/`

#### Target structure

- `api/`
- `application/`
- `domain/`
- `infra/`

### 8.8 `backend/modules/identity`

#### Identity module purpose

- authenticated user and role-assignment domain foundation

#### Identity module current responsibilities

- `UserAccount` entity only

#### Identity module current structure

- `domain/`

#### Identity module target structure

- `api/`
- `application/`
- `domain/`
- `infra/`

## 9. Components and Responsibilities

### 9.1 Backend modules

| Module | Responsibility |
| --- | --- |
| **gym** | Organization and gym/location management, settings, and operational configuration |
| **identity** | User accounts, role assignments, authentication context, and RBAC enforcement |
| **member** | Member profiles, membership plans, lifecycle, and search |
| **trainer** | Trainer profiles, specializations, availability, and session tracking |
| **booking** | Class scheduling, slot management, waitlists, and cancellation policies |
| **payment** | Payment processing, invoicing, billing, GST-aware tax calculation, and refunds |
| **notification** | Multi-channel delivery, templates, and delivery tracking |
| **analytics** | Operational metrics, reporting, and dashboard aggregation |
| **crm** | Lead management, campaigns, and retention workflows |

### 9.2 Module internal structure

Every business module should follow a consistent four-layer package structure:

- **domain/** — JPA entities, enums, value objects, and domain exceptions
- **application/** — use-case orchestration, business workflows, and event listeners
- **api/** — controllers, request/response DTOs, validation, OpenAPI annotations, and mappers
- **infra/** — repository interfaces and external adapters

### 9.3 Frontend target structure

| Directory | Responsibility |
| --- | --- |
| `features/{name}/api/` | Query hooks and API call functions |
| `features/{name}/hooks/` | Feature-specific hooks |
| `features/{name}/components/` | Feature-specific UI components |
| `features/{name}/schemas/` | Zod validation schemas |
| `features/{name}/stores/` | Feature-local state where needed |
| `shared/api/` | Configured Axios client and query key factory |
| `shared/components/ui/` | Shared UI primitives |
| `shared/hooks/` | Reusable hooks |
| `shared/lib/` | Utilities |
| `shared/types/` | Shared TypeScript types |
| `routes/` | Route definitions and layouts |
| `app/` | App shell and provider composition |

### 9.4 Contracts

- OpenAPI 3.1 specifications live in `contracts/openapi/gymflow-v1.yaml`
- API contracts are intended to be the source of truth for request and response shapes
- RFC 7807 error models and pagination conventions belong in the contract layer

## 10. Layer Model and Dependency Rules

### 10.1 Layer map

```text
HTTP / API Layer
  - controllers in modules/*/api

Application / Orchestration Layer
  - services and event listeners in modules/*/application

Domain Layer
  - entities and domain primitives in modules/*/domain and libs/common

Infrastructure Layer
  - Spring Data, Kafka, external adapters, Flyway, configuration
```

### 10.2 Dependency rules

1. Controllers should depend on application services, not directly on infrastructure.
2. Domain entities should not depend on web concerns.
3. Cross-cutting concerns belong in `libs/*`, not duplicated inside modules.
4. Modules must not call other modules directly.
5. `apps/api` is the only composition root.
6. No circular dependencies should be introduced.

### 10.3 Package boundaries

- `modules/* -> libs/*` is allowed
- `modules/* -> modules/*` is prohibited
- `libs/* -> libs/common` is allowed
- `apps/api -> libs/* + modules/*` is the only place where all modules are composed

### 10.4 Current gaps

The module skeleton is not fully layered yet. Most modules are still at the entity or controller stage. New work should follow the target layering even where older code is still sparse.

## 11. Data Architecture

### 11.1 Database style

- single PostgreSQL database
- Flyway-managed schema history
- tenant-aware schema design
- UUID identifiers
- audited base entity fields

### 11.2 Current entity foundations

- `BaseEntity` for `id`, `createdAt`, and `updatedAt`
- `OrganizationScopedEntity` for organization-scoped data
- `GymTenantScopedEntity` for gym-scoped data

### 11.3 Current domain entities

- `Gym`
- `UserAccount`
- `OutboxEvent`

### 11.4 Database migration sequence

| Migration | Purpose |
| --- | --- |
| V001 | Create PostgreSQL extensions (`uuid-ossp`, `pgcrypto`) |
| V002 | Create organizations table |
| V003 | Create gyms table |
| V004 | Create user accounts table |
| V005 | Create role assignments table |
| V006 | Create members table |
| V007 | Create membership plans table |
| V008 | Create audit logs table |
| V009 | Create outbox events table |
| V010 | Create idempotency keys table |

### 11.5 Data access pattern

Current repository usage exists mainly for outbox persistence:

- `OutboxEventRepository`

The repository foundation exists, but most business-module repositories are still to be implemented.

### 11.6 Validation pattern

Current validation is framework-level and future-ready:

- Spring Validation dependencies are present
- DTO/schema-level validation is not yet broadly implemented

Target validation distribution:

- request validation in the API layer
- business rule validation in the application or domain layer
- database integrity as the final safety layer

## 12. Multi-Tenancy Architecture

### 12.1 Identity and tenancy model

GymFlow has three organizational levels:

| Level | Purpose | Example |
| --- | --- | --- |
| **Organization** | Business boundary representing the owning company | `FitLife India Pvt. Ltd.` |
| **Gym / Location** | Operational boundary representing a physical site | `FitLife Koramangala` |
| **User Account** | A single authenticated identity that may hold multiple roles | A user can be a gym owner in one scope and a trainer in another |

Authorized scope and active working context are related but distinct.

- authorized scope = everything the user is allowed to access
- active context = the organization or gym the user is currently operating within

### 12.2 Target-state row-level security

The target architecture enforces tenant isolation at the PostgreSQL layer using RLS:

1. A request interceptor extracts authorized organization and gym IDs from JWT claims.
2. A database session customizer sets `SET LOCAL app.allowed_*` and `app.current_*` variables.
3. RLS policies filter every tenant-aware table using authorized scope and, where relevant, active context.
4. `FORCE ROW LEVEL SECURITY` ensures isolation cannot be bypassed by table ownership.

### 12.3 Current implementation reality

The current codebase is not yet at full RLS enforcement.

Implemented now:

- request header-based tenant extraction
- thread-local tenant context
- entity listener propagation for tenant-scoped entities

Not fully implemented yet:

- DB-session-level tenant enforcement
- PostgreSQL RLS
- tenant-aware query filters
- active-context-aware authorization coupling

### 12.4 Tenant isolation guarantees

Target-state guarantees:

- no tenant can access another tenant's data
- audit history is append-only
- authorized scope is the union of role assignments
- active context narrows the current view but never expands permissions

## 13. API Architecture

### 13.1 Design principles

| Principle | Description |
| --- | --- |
| **RESTful, noun-based** | URLs follow `/api/v1/{resource}` conventions |
| **Contract-first** | OpenAPI 3.1 is the intended source of truth for API surfaces |
| **Problem Details** | Error responses should follow RFC 7807 |
| **Cursor-based pagination** | List endpoints use stable cursor-based pagination |
| **Idempotency** | Mutation endpoints accept `Idempotency-Key` headers |
| **Versioning** | APIs are versioned in the URL path |
| **Timestamps** | ISO 8601 with timezone |
| **Identifiers** | UUID v4 identifiers |

### 13.2 Authentication and authorization

- authentication via JWT tokens issued through WorkOS/OIDC in the target state
- Spring Security resource server validation in the backend
- role-based access control with six roles: `SUPER_ADMIN`, `GYM_OWNER`, `MANAGER`, `TRAINER`, `STAFF`, `MEMBER`
- scope-aware enforcement for organization and gym boundaries

### 13.3 Rate limiting

- edge-layer throttling through Nginx and Cloudflare
- application-layer throttling through Bucket4j

## 14. Data Flow Diagrams

### 14.1 Member check-in flow

1. Member presents QR code or member code at the gym entrance.
2. Front-desk staff scans or enters the code in the frontend.
3. Frontend sends `POST /api/v1/check-ins`.
4. Backend validates identity and membership status.
5. Backend records the check-in event.
6. Backend publishes `member.checked-in`.
7. Notification listeners may send a welcome message.
8. Analytics listeners update occupancy counters.

### 14.2 Payment collection flow

1. Member selects a plan or service.
2. Frontend sends a payment request with an `Idempotency-Key`.
3. Backend creates a Razorpay order.
4. Frontend launches provider checkout.
5. Razorpay calls back with `payment.captured`.
6. Backend records the event in the outbox.
7. An outbox poller publishes to Kafka.
8. Payment consumers verify signatures and finalize internal payment state.
9. Invoice generation and notification delivery follow.
10. Analytics consumers update revenue metrics.

### 14.3 Booking flow

1. User browses available class slots.
2. Frontend requests `GET /api/v1/bookings/available`.
3. User submits a booking request.
4. Backend validates availability, capacity, membership status, and authorization.
5. Backend creates the booking and decrements capacity.
6. Backend publishes `booking.confirmed`.
7. Notifications are sent.
8. If full, the member is waitlisted.
9. Cancellations can promote the next waitlisted member.

### 14.4 Async event flow

1. A business transaction executes.
2. The service writes a `PENDING` event record to `outbox_events` in the same transaction.
3. A scheduled poller reads pending events in creation order.
4. The poller publishes each event to Kafka.
5. On success, status is updated to `PUBLISHED`.
6. On failure, retries use exponential backoff.
7. Events that exhaust retries move to dead-letter handling.

### 14.5 Event routing strategy

| Event category | Transport | Rationale |
| --- | --- | --- |
| Internal module coordination | Spring Application Events | Low latency and no durability needed for same-process coordination |
| Payment events | Kafka via outbox | High durability and multiple consumers |
| Notification requests | Kafka via outbox | Decoupled delivery and retry handling |
| External webhook events | Kafka | Buffering, replay, and ordered processing |
| Audit-significant events | Kafka via outbox | Durable forensic and compliance trail |

## 15. Service Communication Patterns

### 15.1 Current state

Communication is still mostly synchronous and in-process because business logic is minimal.

### 15.2 Implemented patterns

- HTTP -> controller
- controller -> direct return values in placeholder flows
- application -> outbox persistence through shared publisher abstraction

### 15.3 Planned patterns

- in-process communication through Spring Application Events
- durable inter-module and external integration workflows via Kafka and outbox dispatch

### 15.4 Guidance

- use direct service orchestration inside the same module for immediate consistency
- use `DomainEventPublisher` for durable side effects
- do not call another business module directly across package boundaries

## 16. Integration Architecture

### 16.1 Phase 1 integrations

| Category | Provider | Purpose |
| --- | --- | --- |
| API contracts | OpenAPI 3.1 | Contract-first development and versioned API governance |
| Authentication | WorkOS | OIDC login and identity management |
| Payments (India) | Razorpay | UPI, cards, net banking, wallets, and mandates |
| Email | SendGrid | Transactional and marketing email |
| SMS | MSG91 | DLT-compliant SMS delivery |
| WhatsApp | MSG91 / Gupshup | Rich notifications and receipts |
| Push notifications | Firebase Cloud Messaging | Web push notifications |
| Real-time | Spring WebSocket + Redis pub/sub | Live updates and counters |
| File storage | MinIO | Invoices, waivers, media, and exports |
| Monitoring | Prometheus + Grafana + Loki + Tempo | Metrics, logs, dashboards, and traces |
| Access control | HID, ZKTeco | Optional smart lock integration |

### 16.2 Phase 2 integrations

| Category | Provider | Purpose |
| --- | --- | --- |
| Calendar sync | Google Calendar / Outlook | Bidirectional booking synchronization |

### 16.3 Phase 3 integrations

| Category | Provider | Purpose |
| --- | --- | --- |
| Enterprise SSO | WorkOS | SSO, SAML, and directory sync |
| Accounting | QuickBooks / Tally | Accounting synchronization |
| Public API access | OAuth2 + API keys | Partner integrations and developer access |
| Automation | Zapier | No-code automation |
| Payments (international) | Stripe | International expansion |
| Video | Zoom SDK | Virtual and live class delivery |

### 16.4 Phase 4 integrations

| Category | Provider | Purpose |
| --- | --- | --- |
| Marketplace | Wellhub / Gympass / ClassPass | Aggregator listings |
| Wearables | Garmin, Apple Watch, Fitbit, Mi Band | Health data synchronization |
| Heart rate | Spivi, AccuroFit | Live group-class heart-rate displays |

### 16.5 Design principles

- use cloud-agnostic protocols where possible
- isolate providers behind infra-layer adapters
- prefer India-first providers for phase 1 while preserving a path to international expansion
- treat external workflows as durable, failure-aware processes

## 17. Security Architecture

### 17.1 Data privacy

- encryption at rest and in transit is mandatory
- sensitive identity and financial fields need stronger protection than routine operational data
- GymFlow explicitly does not process biometric identity data, including Aadhaar-based biometric usage
- member communication consent must be explicit, auditable, and revocable
- data collection should be minimized to business need

### 17.2 Compliance baseline

| Requirement | Status | Direction |
| --- | --- | --- |
| DPDPA 2023 | Planned | Consent, minimization, portability, controlled erasure |
| PCI DSS | Via providers | No local card storage |
| RBI e-mandate | Planned | Consent and pre-debit communication |
| GST compliance | Phase 1 | Tax-aware invoicing |
| DLT registration | Phase 1 | Required for Indian SMS delivery |
| SOC 2 readiness | Early evidence | Operational discipline starts in phase 1 |
| Minor consent | Phase 1 | Guardian workflows where legally required |
| Aadhaar / biometrics | Excluded | Explicitly out of scope |

### 17.3 Access control

- standards-based authentication only
- scope-aware RBAC across organization and gym boundaries
- non-negotiable tenant isolation
- append-only audit logs for significant actions
- secrets should be centrally managed in target state

### 17.4 Data retention and erasure

| Data category | Retention direction |
| --- | --- |
| Member operational profile | Active relationship + up to 24 months after inactivity unless earlier approved erasure applies |
| Financial and tax records | 8 financial years or longer if required |
| Audit logs | Minimum 7 years, immutable during retention |
| Notification logs | 12 months |
| Consent history | 7 years minimum and never rewritten |

Erasure should be handled as controlled minimization, not routine hard deletion.

### 17.5 Incident response

1. detect suspicious technical or data events
2. triage severity and ownership
3. contain blast radius
4. investigate scope and tenant impact
5. notify as required
6. review root cause and preventive actions

## 18. Cross-Cutting Concerns Status

### 18.1 Authentication and authorization

#### Authentication implemented now

- `SecurityFilterChain`
- stateless session policy
- optional JWT resource server mode
- method security enabled

#### Authentication not fully implemented yet

- role model enforcement
- permission model
- organization/gym-scoped authorization rules
- full WorkOS integration

### 18.2 Tenancy

#### Tenancy implemented now

- request header-based tenant extraction
- thread-local tenant context
- `@PrePersist` tenant propagation

#### Tenancy not fully implemented yet

- DB-session-level tenant enforcement
- PostgreSQL RLS
- tenant-aware query filters
- active-scope authorization coupling

### 18.3 Error handling and resilience

#### Error handling implemented now

- minimal shared `ProblemType`

#### Not implemented yet

- global RFC 7807 exception mapping
- retry policies across external workflows
- dead-letter handling
- graceful fallback strategies

### 18.4 Logging and monitoring

#### Logging implemented now

- Actuator
- Prometheus registry
- console logging baseline

#### Logging not fully implemented yet

- structured JSON logging
- trace correlation end to end
- OpenTelemetry exporters
- business metrics dashboards

### 18.5 Configuration management

#### Implemented now

- `application.yaml`
- environment-variable-driven settings
- infra env examples
- CI workflow configuration

#### Target direction

- environment-specific configuration profiles
- secret manager integration
- feature flags where warranted

## 19. Scalability and Performance

### 19.1 Database scalability

- PostgreSQL read replicas can support reporting and analytics workloads
- HikariCP manages connection pooling
- full-text search and trigram similarity support scalable member search
- audit logs and other high-volume tables can be partitioned over time

### 19.2 Caching strategy

- Redis is the planned cache and ephemeral-state layer
- cache invalidation follows underlying data changes
- Redis pub/sub supports WebSocket fanout across instances

### 19.3 Async processing

- Kafka handles durable payment, notification, and analytics event processing
- the outbox pattern eliminates dual-write risks
- dead-letter topics capture terminal failures for investigation

### 19.4 Performance targets

| Metric | Target |
| --- | --- |
| Dashboard page load | < 2 seconds |
| Member check-in response | < 2 seconds |
| Member search response | < 200 milliseconds |
| Payment success rate | >= 98% |
| Platform uptime | >= 99.9% |

## 20. Observability

### 20.1 Monitoring

- Prometheus scrapes Spring Boot Actuator metrics
- Grafana provides operational dashboards

### 20.2 Logging

- Loki is the target aggregation layer for structured logs
- target log format includes timestamp, level, service, trace ID, tenant context, and message

### 20.3 Tracing

- OpenTelemetry provides distributed tracing across services, external calls, and database operations
- Tempo stores and visualizes traces
- trace IDs should propagate through Kafka messages

### 20.4 Alerting

| Category | Examples |
| --- | --- |
| User-impacting failures | Elevated error rates, degraded latency, service unavailability |
| Payment issues | Failed webhooks, provider API errors, reconciliation mismatches |
| Data risks | RLS violations, unusual access patterns, backup failures |
| Infrastructure instability | High CPU or memory, pool exhaustion, Kafka lag |

## 21. Testing Architecture

### 21.1 Current testing strategy

- root-level backend build verification with `mvn verify`
- `@SpringBootTest` smoke test for application startup
- optional Testcontainers support for future integration tests
- Docker-independent smoke test defaults through `application-test.yaml`

### 21.2 Testing layers

| Layer | Direction | Scope |
| --- | --- | --- |
| Unit (backend) | Fast business-rule validation | Services, validators, and core domain behavior |
| Integration (backend) | Real infrastructure verification | Persistence, tenancy isolation, and provider-facing workflows |
| Contract | OpenAPI-first governance | Internal APIs and important external-provider contracts |
| Unit (frontend) | Component confidence | UI behavior, hooks, validation, and state |
| E2E | Critical journey verification | Core operator and member flows |
| Load | Scale readiness | Priority APIs and bottlenecks |
| Security | Recurring verification | Auth, injection, access control, and common web risks |
| Accessibility | Baseline usability checks | Member and operator interfaces |

### 21.3 Current test boundaries

- no real unit suite yet for most business logic
- one application context smoke test
- integration scaffolding exists but is not broadly exercised by default

### 21.4 Recommended pattern for new work

1. unit test application services
2. integration test repositories and persistence boundaries
3. add focused Spring Boot slice tests where useful
4. keep one app-context smoke test to protect the composition root

## 22. Deployment Architecture

### 22.1 Local development

Implemented now:

- Docker Compose file in `infra/compose/docker-compose.yml`
- environment example in `infra/env/backend.env.example`
- backend Maven wrapper in `backend/`

Target local workflow:

- Docker services for PostgreSQL, Redis, Kafka, MinIO, and Vault
- backend runs natively on the host for fast reload
- frontend runs natively on the host when it exists

### 22.2 Environment strategy

| Environment | Purpose | Direction |
| --- | --- | --- |
| Local | Developer workflow | Fast iteration with Docker-backed infrastructure |
| Dev | Integration validation | Shared environment for feature verification |
| Staging | Pre-production validation | Production-like quality gate |
| Production | Live operations | Hardened environment with rollback readiness |

### 22.3 Docker-first delivery

- Docker-based delivery is the baseline across environments
- Kubernetes is intentionally deferred until scale justifies it
- multi-stage Dockerfiles are part of the target delivery design
- rollback readiness is part of deployment design

### 22.4 CI/CD pipelines

| Pipeline | Triggers | Validates |
| --- | --- | --- |
| `ci-backend.yml` | Changes to `backend/**` on PR or main | Maven build, tests, and Docker image build on main |
| `ci-frontend.yml` | Changes to `frontend/**` on PR or main | Install, lint, type-check, tests, and production build |
| `ci-contracts.yml` | Changes to `contracts/**` | OpenAPI linting and breaking-change detection |

### 22.5 Runtime topology

Current topology:

- Spring Boot app
- PostgreSQL
- Kafka

Planned additions:

- Redis
- MinIO
- Vault
- full observability stack

## 23. Backup and Recovery

- production data must be restorable within practical business targets
- target recovery objectives are RPO <= 15 minutes and RTO <= 4 hours for production
- compliance evidence must be preserved according to retention obligations
- backup validity must be tested through periodic recovery drills
- MinIO object storage must be backed up independently of PostgreSQL

## 24. Java and Spring Architectural Patterns

### 24.1 Bootstrap pattern

- Spring Boot single application bootstrap in `apps/api`
- root package scanning from `in.gymflow`

### 24.2 Dependency injection pattern

- constructor injection for Spring-managed beans
- shared lib `@Configuration` classes expose cross-cutting services

### 24.3 Persistence pattern

- JPA entities in modules and libs
- shared mapped superclasses for audit and tenancy
- repository interfaces as persistence gateways

### 24.4 Transaction pattern

- transactional event publication currently happens in `OutboxDomainEventPublisher`
- broader application-service transaction boundaries should be introduced as modules mature

### 24.5 Build pattern

- parent Maven POM manages versions and plugins
- app module packages the executable artifact
- libs and modules compile as standard jars

## 25. Implementation Patterns and Templates

### 25.1 New business module template

```text
backend/modules/<module-name>/
├── pom.xml
└── src/main/java/in/gymflow/modules/<module-name>/
    ├── api/
    ├── application/
    ├── domain/
    └── infra/
```

### 25.2 Controller pattern

Controllers should:

- live in `modules/<module>/api`
- expose `/api/v1/...` routes
- accept request DTOs
- return response DTOs
- avoid exposing entities directly
- delegate to application services

Example:

```java
@RestController
@RequestMapping("/api/v1/gyms")
public class GymController {

    @GetMapping
    public List<String> listGyms() {
        return List.of();
    }
}
```

### 25.3 Entity pattern

Use one of these base types:

- `BaseEntity` for non-tenant entities
- `OrganizationScopedEntity` for organization-scoped entities
- `GymTenantScopedEntity` for gym-scoped entities

Rules:

- choose the narrowest valid tenant scope
- do not duplicate audit fields in feature entities
- do not manually add tenant fields already provided by the base type

### 25.4 Outbox event pattern

For workflows that must reliably trigger asynchronous processing:

1. perform the business state change inside a transaction
2. construct a `DomainEvent`
3. publish through `DomainEventPublisher`
4. persist to the outbox in the same transaction

Example:

```java
DomainEvent event = new DomainEvent(
    "Member",
    memberId,
    "member.created",
    Map.of("memberId", memberId),
    Instant.now()
);

domainEventPublisher.publish(event);
```

### 25.5 Tenancy pattern

If a new entity belongs to an organization or gym:

- make it extend the correct tenant-scoped base class
- let `TenantEntityListener` populate scope on persist
- do not bypass tenant propagation with manual null tenant values unless explicitly intended

## 26. Blueprint for New Development

### 26.1 Development workflow

For a new feature:

1. identify the owning module
2. decide whether it is business-specific or cross-cutting
3. add or extend domain entities in `domain/`
4. add orchestration in `application/`
5. add repositories or adapters in `infra/`
6. add DTOs and controllers in `api/`
7. add Flyway migrations if persistence changes
8. add tests at the appropriate layer
9. publish a `DomainEvent` if durable side effects are required

### 26.2 File placement rules

#### Put code here

- shared audit, tenancy, security, and event primitives -> `backend/libs/*`
- business-specific controllers -> `backend/modules/<module>/api`
- business-specific orchestration -> `backend/modules/<module>/application`
- business entities and rules -> `backend/modules/<module>/domain`
- repositories and external adapters -> `backend/modules/<module>/infra`

#### Do not put code here

- business logic in `apps/api`
- cross-module orchestration inside controllers
- feature-specific code in `libs/common`
- direct module-to-module calls

### 26.3 Additional implementation templates

#### New entity

```java
@Entity
@Table(name = "members")
public class Member extends OrganizationScopedEntity {

    @Column(nullable = false)
    private String fullName;
}
```

#### New application service

```java
@Service
public class CreateMemberService {

    private final MemberRepository memberRepository;
    private final DomainEventPublisher domainEventPublisher;

    public CreateMemberService(MemberRepository memberRepository, DomainEventPublisher domainEventPublisher) {
        this.memberRepository = memberRepository;
        this.domainEventPublisher = domainEventPublisher;
    }

    @Transactional
    public MemberResponse handle(CreateMemberCommand command) {
        // validate, create, persist, publish event
    }
}
```

#### New repository

```java
public interface MemberRepository extends JpaRepository<Member, UUID> {
}
```

#### New controller

```java
@RestController
@RequestMapping("/api/v1/members")
public class MemberController {

    private final CreateMemberService createMemberService;

    @PostMapping
    public ResponseEntity<MemberResponse> create(@Valid @RequestBody CreateMemberRequest request) {
        return ResponseEntity.ok(this.createMemberService.handle(request.toCommand()));
    }
}
```

## 27. Common Pitfalls

1. putting business logic in `apps/api`
2. letting modules grow without `application/` and `infra/` layers
3. calling one module directly from another
4. manually adding tenant fields instead of using tenant-scoped base classes
5. moving `ApiApplication` out of `in.gymflow`
6. using entities directly as API payloads
7. introducing async workflows without the outbox abstraction
8. assuming target-state RLS is already implemented when it is not

## 28. Architectural Decision Records

### ADR-001: Start as a modular monolith

#### ADR-001 decision

Use a modular monolith instead of microservices.

#### ADR-001 context

- small-team delivery needs fast iteration
- requirements already span many business domains
- operational overhead of microservices would be premature

#### ADR-001 consequences

- simpler deployment and debugging now
- requires discipline to keep modules separated
- service extraction remains possible later if event boundaries stay clean

### ADR-002: Put cross-cutting concerns in shared libraries

#### ADR-002 decision

Use `libs/common`, `libs/security`, `libs/tenancy`, `libs/events`, and `libs/testing`.

#### ADR-002 context

- tenancy, security, audit, and events are platform concerns
- these concerns should not be reimplemented inside every feature module

#### ADR-002 consequences

- better consistency
- lower duplication
- risk of libs becoming dumping grounds if governance is weak

### ADR-003: Keep root-package bootstrap

#### ADR-003 decision

Keep the Spring Boot application class in `in.gymflow`.

#### ADR-003 context

- component scanning must include all modules and shared libs

#### ADR-003 consequences

- simple scanning model
- moving bootstrap into a narrower package would silently break composition

### ADR-004: Introduce outbox before real event consumers

#### ADR-004 decision

Implement outbox persistence abstraction before Kafka dispatchers.

#### ADR-004 context

- payment, notification, and audit workflows need durable side effects later
- event publication shape should stabilize early

#### ADR-004 consequences

- business logic can start publishing events now
- dispatcher implementation can be added later without changing callers

### ADR-005: Establish tenant context before PostgreSQL RLS

#### ADR-005 decision

Implement tenant context and tenant-aware entities before full DB-level RLS.

#### ADR-005 context

- the product requires tenant isolation
- RLS design takes longer and builds on a consistent tenant model

#### ADR-005 consequences

- fast progress on the domain model
- current tenant enforcement is weaker than the target architecture and must be treated as such

## 29. Architecture Governance

### 29.1 What currently enforces consistency

- Maven module boundaries
- explicit composition root
- shared cross-cutting libs
- JDK 25 build verification in CI
- Flyway-managed schema history
- architecture documentation in `docs/architecture.md`

### 29.2 What is missing

- architectural tests for forbidden module dependencies
- Spring Modulith verification or equivalent
- package-level boundary tests
- explicit ADR repository process
- linting for architecture and contract drift across all planned artifacts

### 29.3 Recommended governance improvements

1. add Spring Modulith and module verification tests
2. add ArchUnit-style dependency rules if needed
3. update this blueprint whenever modules or shared libs change
4. require every new backend module to follow the four-package structure

## 30. Developer Quickstart

### 30.1 Prerequisites

| Tool | Version | Purpose |
| --- | --- | --- |
| Docker | 28+ | Infrastructure services |
| Java JDK | 25 | Backend runtime |
| Maven | 3.9+ | Backend build, or use the wrapper |
| Node.js | 22.12+ | Frontend target runtime |
| npm | 10+ | Frontend package management |
| Git | 2.40+ | Source control |

### 30.2 First-time setup

1. clone the repository
2. start infrastructure with `docker compose -f infra/compose/docker-compose.yml up -d`
3. start the backend from `backend/` using the Maven wrapper
4. start the frontend when a runnable frontend app exists in the repository
5. verify backend and Swagger UI connectivity

### 30.3 Key local endpoints

| Service | URL |
| --- | --- |
| Frontend (planned Vite dev server) | `http://localhost:5173` |
| Backend API / Swagger UI | `http://localhost:8080/api/swagger-ui` |
| Kafka UI (tools profile) | `http://localhost:8090` |
| MinIO Console | `http://localhost:9001` |
| Mailpit (tools profile) | `http://localhost:8025` |

### 30.4 Important note

This quickstart describes the intended direction as well as the current backend reality. If parts of the frontend or broader infra stack are not yet implemented in the current snapshot, treat them as planned deliverables rather than missing runtime requirements.

## 31. Recommended Next Steps

Based on the current repository state, the most valuable next architecture steps are:

1. implement the full four-layer structure inside `modules/gym` and `modules/identity`
2. add Spring Modulith or equivalent boundary verification
3. introduce the first real repositories and application services in business modules
4. add an outbox dispatcher job to publish persisted events to Kafka
5. add DB-session-level tenancy enforcement and move toward PostgreSQL RLS
6. add global RFC 7807 exception handling
7. add stronger OpenAPI governance as the contract expands

## 32. Maintenance Guidance

Update this blueprint whenever any of the following changes:

- a new backend module is added
- a new shared lib is added
- dependency rules change
- tenant enforcement strategy changes
- outbox and event delivery strategy changes
- deployment topology changes

This blueprint should be treated as a living architectural reference, not a one-time document.
