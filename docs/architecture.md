# GymFlow — Architecture Document

## 1. System Overview

GymFlow is a multi-tenant gym management SaaS platform built for the Indian fitness market. It provides end-to-end operations management — member lifecycle, bookings, payments, notifications, analytics, and CRM — delivered as a cloud-hosted application with tenant-aware data isolation. This document describes the intended target-state architecture and planned workspace structure, not a guarantee that every referenced artifact already exists in the current repository snapshot.

The system follows a **modular monolith** architecture, designed for a solo developer to ship a reliable Phase 1 product while preserving a clean path toward selective service extraction as scale and operational learning justify the move. All environments — local, CI, staging, and production — use a **Docker-first delivery model** for consistency and portability.

Key architectural properties:

- **Multi-tenant by default**: PostgreSQL Row-Level Security enforces data isolation at the database layer.
- **Contract-first API**: OpenAPI 3.1 specifications are the source of truth for all API surfaces.
- **Event-driven internals**: Loose module coupling through Spring Application Events and Kafka for durable external event processing.
- **India-first integrations**: Razorpay for payments, MSG91 for DLT-compliant SMS, WorkOS for identity.
- **Observable from Day 1**: Prometheus, Grafana, Loki, and OpenTelemetry provide metrics, logging, and distributed tracing.

---

## 2. Architecture Strategy

### Phase 1: Modular Monolith

The modular monolith is the starting architecture for all of Phase 1. A single deployable backend application contains clearly separated business modules with enforced boundaries.

**Rationale:**

- Fastest route to a reliable product for a solo developer.
- Operational overhead remains manageable — one deployment, one database, one monitoring surface.
- Strong module boundaries (no direct cross-module dependencies, event-based communication) keep the codebase clean as complexity grows.
- Internal module interactions are event-friendly from the start, making future extraction feasible without a rewrite.

**Benefits:**

- Single deployment unit simplifies CI/CD, debugging, and operational monitoring.
- Shared database with RLS provides strong tenant isolation without distributed transaction complexity.
- Collocated modules enable fast in-process communication where immediate consistency is required.

### Phase 2+: Selective Service Extraction

Extraction is a scale and operating-model decision, not a default starting point. Candidates for future extraction include:

| Candidate | Extraction Trigger |
|---|---|
| **Payment** | High compliance sensitivity, independent scaling needs, provider-specific failure isolation |
| **Notification** | High volume, independent delivery SLAs, multiple channel providers |
| **Analytics** | Heavy read workloads, different scaling profile, potential for separate data store |

Extraction proceeds only after live-product learning justifies the move. The modular monolith's event-based communication model ensures that separating a module into its own service requires changing the transport layer (Spring Events → Kafka topics) rather than redesigning business logic.

---

## 3. Technology Stack

### Backend

| Component | Technology | Rationale |
|---|---|---|
| Runtime | Java 25 | Current platform baseline for modern language features and long-term support |
| Framework | Spring Boot 4.0.x | Standard application foundation with production-ready observability and API versioning |
| Persistence | Spring Data JPA + Hibernate 7 | Mature relational data tooling with strong PostgreSQL support |
| Migrations | Flyway | SQL-first schema management with full control over PostgreSQL-specific features (RLS, tsvector) |
| Security | Spring Security + OIDC/OAuth2 | Standards-based authentication with WorkOS as the identity provider |
| Async (internal) | Spring Application Events | In-process event bus for loose module coupling within the monolith |
| Async (external) | Apache Kafka | Durable event processing for payments, notifications, and integration workflows |
| Scheduling | Spring scheduling + ShedLock | Operational jobs (expiry, retries, reporting) with distributed lock safety |
| API documentation | SpringDoc OpenAPI 2.8.x | Swagger UI generation from OpenAPI 3.1 specifications |
| DTO mapping | MapStruct | Compile-time type-safe entity-to-DTO mapping |
| Rate limiting | Bucket4j | Application-level rate limiting |
| Testing | JUnit 5 + Mockito + Testcontainers | Fast unit coverage with realistic integration verification against real PostgreSQL |

### Frontend

| Component | Technology | Rationale |
|---|---|---|
| Framework | React 19 + Vite 8 | Fast feedback loop, strong ecosystem, good fit for authenticated business software |
| Language | TypeScript 6.x | Type safety across feature and API boundaries |
| Routing | TanStack Router | Type-safe file-based routing with code splitting and search param support |
| Server state | TanStack Query v5 | Cache control, retries, background refetching, and async workflows |
| Client state | Zustand | Lightweight shared UI state where cross-feature coordination is needed |
| UI layer | shadcn/ui + Radix UI | Accessible component foundation with full code ownership, no runtime CSS-in-JS |
| Styling | Tailwind CSS v4 | Utility-first styling with consistent design delivery |
| Forms and validation | React Hook Form + Zod | Practical form handling with schema-based boundary validation |
| HTTP client | Axios | Configured API client with JWT auth interceptor and RFC 7807 error mapping |
| Charts | Recharts | Dashboard data visualization |
| Testing | Vitest + React Testing Library + Playwright | Unit, component, and end-to-end coverage across the user journey |

### Platform and Infrastructure

| Concern | Technology | Intent |
|---|---|---|
| Database | PostgreSQL 17 | Tenant-aware operational data with RLS, full-text search (tsvector), and trigram similarity |
| Caching | Redis 7 | Performance, ephemeral state, operational counters, and WebSocket fanout via pub/sub |
| Messaging | Apache Kafka (KRaft mode) | Durable external and integration-driven event handling with dead-letter support |
| File storage | MinIO (S3-compatible) | Portable storage for invoices, documents, media, and exports |
| Secrets | HashiCorp Vault | Centralized secret management across all environments |
| Reverse proxy / edge | Nginx + Cloudflare | Origin protection, routing, TLS termination, and edge controls |
| Monitoring | Prometheus + Grafana | Metrics collection and operational dashboards |
| Logging | Loki | Structured log aggregation |
| Tracing | OpenTelemetry + Tempo | Distributed tracing across services and external integrations |
| Delivery | GitHub Actions + Docker Compose | Repeatable, low-ops CI/CD for all planned phases |
| Real-time | Spring WebSocket (STOMP) + Redis pub/sub | Live dashboard updates and occupancy counters with multi-instance fanout |

### Database Migration Sequence

| Migration | Purpose |
|-----------|---------|
| V001 | Create PostgreSQL extensions (uuid-ossp, pgcrypto) |
| V002 | Create organizations table (tenant business boundary) |
| V003 | Create gyms table (operational locations within organizations) |
| V004 | Create user_accounts table (authenticated identities) |
| V005 | Create role_assignments table (RBAC bindings) |
| V006 | Create members table (member profiles and lifecycle) |
| V007 | Create membership_plans table (plan catalog and pricing) |
| V008 | Create audit_logs table (append-only action history) |
| V009 | Create outbox_events table (reliable async event publishing) |
| V010 | Create idempotency_keys table (duplicate request prevention) |

> **Note:** Migrations are sequenced to establish tenant boundaries before operational data. Each migration is an immutable, versioned artifact managed by Flyway.

---

## 4. Components and Responsibilities

### Backend Modules

| Module | Responsibility |
|---|---|
| **gym** | Organization and gym/location management, gym settings, operational configuration |
| **identity** | User accounts, role assignments, authentication context, RBAC enforcement |
| **member** | Member profiles, membership plans, membership lifecycle, member search |
| **trainer** | Trainer profiles, specializations, availability, session tracking |
| **booking** | Class scheduling, slot management, booking lifecycle, waitlists, cancellation policies |
| **payment** | Payment processing (Razorpay), invoicing, recurring billing, GST-aware tax calculation, refunds |
| **notification** | Multi-channel delivery (email, SMS, WhatsApp, push), template management, delivery tracking |
| **analytics** | Operational metrics, reporting, dashboard data aggregation, trend analysis |
| **crm** | Lead management, engagement campaigns, marketing automation, retention workflows |

### Module Internal Structure (DDD Pattern)

Every business module follows a consistent four-layer package structure:

- **domain/** — JPA entities, enums, value objects, and domain exceptions. Contains zero Spring framework dependencies; uses only pure Java and JPA annotations. This layer represents the core business model.
- **application/** — Service classes implementing use cases and business orchestration. Publishes domain events, coordinates domain logic, and never exposes HTTP-layer details. Event listeners that respond to cross-module events also live here.
- **api/** — REST controllers handling HTTP request/response mapping. Contains request/response DTOs, validation annotations, OpenAPI annotations, and MapStruct mappers. DTOs are always separate from domain entities.
- **infra/** — Spring Data JPA repository interfaces and external service adapters (S3, email, payment providers). Infrastructure concerns are isolated here to keep domain and application layers clean.

### Frontend Structure

The frontend uses a feature-based folder structure where each feature is self-contained:

| Directory | Responsibility |
|---|---|
| **features/{name}/api/** | TanStack Query hooks and API call functions for the feature |
| **features/{name}/hooks/** | Custom React hooks specific to the feature |
| **features/{name}/components/** | React components scoped to the feature |
| **features/{name}/schemas/** | Zod validation schemas for form and API data |
| **features/{name}/stores/** | Zustand stores (only when feature-specific client state is needed) |
| **shared/api/** | Configured Axios instance, centralized query key factory |
| **shared/components/ui/** | shadcn/ui components (copy-paste with full ownership) |
| **shared/hooks/** | Reusable hooks (debounce, media query) |
| **shared/lib/** | Utility functions (class name merging, date/currency formatters) |
| **shared/types/** | Shared TypeScript types (pagination, API errors) |
| **routes/** | TanStack Router file-based route definitions and layout wrappers |
| **app/** | Application shell, providers (QueryClient, Router, Theme, Auth), and router configuration |

Features import from `shared/` but never from other features. Cross-feature coordination uses the router (navigation) or shared stores.

### Contracts

- OpenAPI 3.1 specifications are planned to live in `contracts/openapi/gymflow-v1.yaml` and serve as the single source of truth for all API endpoints.
- Contract files are planned to be validated on every pull request via the `ci-contracts.yml` pipeline using Spectral linting.
- Schemas define request/response shapes, error formats (RFC 7807), and pagination conventions.

---

## 5. Data Flow Diagrams (Textual)

### Member Check-In Flow

1. Member presents QR code or member code at the gym entrance.
2. Front-desk staff scans or enters the code in the frontend application.
3. Frontend sends a check-in request to the backend API (`POST /api/v1/check-ins`).
4. Backend validates the member's identity and resolves the membership status.
5. Backend verifies the membership is active, not expired, and not frozen.
6. Backend records the check-in event with a timestamp.
7. Backend publishes a `member.checked-in` domain event.
8. Notification module (via event listener) optionally sends a welcome notification.
9. Analytics module (via event listener) updates the gym occupancy counter.
10. Frontend receives confirmation and displays the check-in result to the staff.

### Payment Collection Flow

1. Member selects a membership plan or service in the frontend.
2. Frontend initiates a payment request to the backend with an `Idempotency-Key` header.
3. Backend creates a payment order with Razorpay (UPI, card, net banking, wallet, or EMI).
4. Backend returns the Razorpay order ID and payment link to the frontend.
5. Member completes payment through the Razorpay checkout flow.
6. Razorpay sends a webhook callback to the backend (`payment.captured` event).
7. Backend writes the webhook event to the outbox table within the business transaction.
8. Outbox poller picks up the event and publishes it to the Kafka `payment-events` topic.
9. Payment module consumer verifies the signature and updates the internal payment status to `SUCCEEDED` after processing the provider's `payment.captured` event.
10. Backend generates a GST-compliant invoice and stores it in MinIO.
11. Notification module consumer sends a payment receipt via email/WhatsApp/SMS.
12. Analytics module consumer updates revenue metrics and dashboard data.

### Booking Flow

1. Member or authorized staff browses available class slots in the frontend.
2. Frontend fetches available slots from the backend (`GET /api/v1/bookings/available`).
3. Member or authorized staff selects a slot and submits a booking request.
4. Backend validates slot availability, checks capacity limits, verifies membership status, and confirms the actor has booking permission for the target gym scope.
5. Backend creates the booking record and decrements the available slot count.
6. Backend publishes a `booking.confirmed` domain event.
7. Notification module sends a booking confirmation via the member's preferred channel.
8. If the slot is full, the member is offered a waitlist position.
9. On cancellation by another member, the next waitlisted member is automatically promoted and notified.

### Async Event Flow

1. A business transaction executes (e.g., payment captured, member created, booking confirmed).
2. Within the same database transaction, the service writes an event record to the `outbox_events` table with status `PENDING`.
3. A scheduled outbox poller queries for `PENDING` events ordered by creation time.
4. The poller publishes each event to the appropriate Kafka topic.
5. On successful Kafka acknowledgment, the poller updates the outbox record status to `PUBLISHED`.
6. If publishing fails, the poller increments the retry count and sets a `next_retry_at` timestamp with exponential backoff.
7. Consumer modules subscribed to the Kafka topic receive and process the event.
8. Events that exceed the maximum retry count are moved to a dead-letter topic for manual investigation.

### Event Routing Strategy

| Event Category | Transport | Rationale |
|---------------|-----------|-----------|
| Internal module coordination (e.g., member.created → update analytics) | Spring Application Events | Low-latency, in-process; no durability needed for same-transaction side effects |
| Payment events (payment.captured, payment.failed, refund.processed) | Kafka (via outbox pattern) | Durability critical; payment state must survive crashes; multiple consumers |
| Notification requests (notification.requested) | Kafka (via outbox pattern) | Decoupled delivery; retry on channel failures; multi-channel fan-out |
| External webhook events (Razorpay callbacks) | Kafka (ingested via webhook handler) | Buffering, replay, and ordered processing of external events |
| Audit-significant events | Kafka (via outbox pattern) | Compliance; durable, append-only event stream for forensic review |

> **Note:** The outbox pattern ensures reliable event publishing: business transactions write to the outbox_events table within the same database transaction, and a scheduled poller publishes events to Kafka topics. This prevents the dual-write problem and guarantees at-least-once delivery.

---

## 6. Multi-Tenancy Architecture

### Identity and Tenancy Model

GymFlow's tenancy model has three organizational levels:

| Level | Purpose | Example |
|---|---|---|
| **Organization** | Business boundary — represents the owning business entity | "FitLife India Pvt. Ltd." |
| **Gym / Location** | Operational boundary — represents a physical gym site | "FitLife Koramangala", "FitLife Indiranagar" |
| **User Account** | A single authenticated identity that can hold multiple roles | One person can be a gym owner at the org level and a trainer at a specific gym |

A single authenticated account can hold multiple roles across organizations and gyms when business rules allow it. Franchise roll-up access is explicit, limited, and auditable. Authorization scope (what you are allowed to access) and active working context (what you are currently viewing) are related but distinct concepts.

### Row-Level Security

GymFlow enforces tenant data isolation at the PostgreSQL layer using Row-Level Security (RLS):

1. **Tenant context extraction**: When an authenticated request arrives, the `TenantInterceptor` extracts the user's authorized organization IDs and gym IDs from the JWT claims plus the currently selected working context.
2. **Session variable injection**: The `RlsSessionCustomizer` executes `SET LOCAL app.allowed_organization_ids = '...'`, `SET LOCAL app.allowed_gym_ids = '...'`, `SET LOCAL app.current_organization_id = '...'`, and `SET LOCAL app.current_gym_id = '...'` on every database connection obtained for the request. `SET LOCAL` scopes the variables to the current transaction.
3. **RLS policy enforcement**: Every tenant-aware table has an RLS policy that first ensures the row belongs to one of the authorized organization or gym scopes, then optionally narrows results to the active working context where the resource is location-bound. PostgreSQL automatically filters rows that don't match the current tenant context.
4. **Universal enforcement**: RLS policies are applied with `FORCE ROW LEVEL SECURITY`, ensuring that even the table owner cannot bypass isolation. This eliminates the risk of ORM query filter leaks.

### Tenant Isolation Guarantees

- **Non-negotiable isolation**: No tenant can access another tenant's data under any circumstances. This is enforced at the database layer, not the application layer.
- **Append-only audit trail**: All significant actions are recorded in an audit log scoped to the tenant, with no in-place mutation of history.
- **Scope model**: Authorized scope is the union of the user's role assignments. The active working context narrows the current view within that authorized scope and never grants access beyond it. A gym owner may be authorized for all gyms in their organization but work in one active location at a time; a front-desk staff member sees only their assigned gym scope.

### Request-Level Tenant Resolution

1. Every authenticated request carries tenant authorization context in the JWT token (organization IDs and gym IDs the user is allowed to access).
2. A request interceptor extracts these claims, resolves the requested active organization or gym context, and stores both authorized scope and active context in a thread-local `TenantContext`.
3. Before any database query executes, an RLS session customizer sets PostgreSQL session variables for both authorized scope (`app.allowed_*`) and active context (`app.current_*`) using `SET LOCAL`.
4. PostgreSQL Row-Level Security policies on every tenant-scoped table automatically filter rows to the caller's authorized tenant scope, with location-bound resources additionally filtered to the active working context.
5. This ensures tenant isolation is enforced at the database level, not just the application level — even a bug in application code cannot leak cross-tenant data.

---

## 7. API Architecture

### Design Principles

| Principle | Description |
|---|---|
| **RESTful, noun-based** | URLs follow `/api/v1/{resource}` convention. Actions are expressed through HTTP methods, not verb-based endpoints. |
| **Contract-first (OpenAPI 3.1)** | The OpenAPI specification is the source of truth. Backend and frontend development starts from the contract. |
| **Problem Details for errors** | All error responses follow RFC 7807 (`application/problem+json`) for consistent, machine-readable error handling. |
| **Cursor-based pagination** | List endpoints use `?cursor=xxx&limit=20` for stable, scalable pagination. |
| **Idempotency** | Mutation endpoints accept an `Idempotency-Key` header. Repeated requests with the same key return the cached response. Keys are stored in the `idempotency_keys` table with a 24-hour TTL. |
| **Versioning** | APIs are versioned in the URL path (`/api/v1/`). Spring Boot 4.0.x API versioning support enables clean evolution for internal and future partner APIs. |
| **Timestamps** | All timestamps use ISO 8601 format with timezone (UTC storage, local display). |
| **Identifiers** | All entity IDs are UUID v4. |

### Authentication and Authorization

- **Authentication**: JWT tokens issued by WorkOS via OIDC/OAuth2. The backend validates tokens as an OAuth2 resource server using Spring Security.
- **Authorization**: Role-based access control (RBAC) with six roles — `SUPER_ADMIN`, `GYM_OWNER`, `MANAGER`, `TRAINER`, `STAFF`, `MEMBER`. Each role is scoped to an organization and/or gym.
- **Scope enforcement**: The `RbacService` validates that the current user has the required role at the correct scope before any business operation proceeds.
- **Token flow**: Frontend obtains tokens from WorkOS, attaches them as `Bearer` tokens in the `Authorization` header, and the backend validates and extracts claims on every request.

### Rate Limiting

- **Edge layer**: Nginx and Cloudflare provide coarse-grained rate limiting and DDoS protection at the network edge.
- **Application layer**: Bucket4j provides fine-grained, endpoint-specific rate limiting within the backend application, allowing different limits for different API tiers and operations.

---

## 8. Integration Architecture

### Phase 1 Integrations

| Category | Provider | Purpose |
|---|---|---|
| API contracts | OpenAPI 3.1 | Contract-first development, versioned specs, future partner API foundation |
| Authentication | WorkOS | OIDC login and identity management with multi-role support |
| Payments (India) | Razorpay | UPI, cards, net banking, wallets, EMI, Route for splits, mandates |
| Email | SendGrid | Transactional and marketing emails with templates |
| SMS | MSG91 | DLT-compliant SMS for India with delivery tracking |
| WhatsApp | MSG91 / Gupshup (WhatsApp Business API) | Rich notifications, booking confirmations, payment receipts |
| Push notifications | Firebase Cloud Messaging | PWA web push notifications |
| Real-time | Spring WebSocket (STOMP) + Redis pub/sub | Live dashboard updates, occupancy counter with multi-instance fanout |
| File storage | MinIO (S3-compatible) | Invoices, photos, waivers, exports — portable to any S3/Blob provider |
| Monitoring | Prometheus + Grafana + Loki + Tempo | Metrics, dashboards, log aggregation, distributed tracing |
| Access control | HID, ZKTeco (REST API) | Smart door lock integration for check-in (optional) |

### Phase 2 Integrations

| Category | Provider | Purpose |
|---|---|---|
| Calendar sync | Google Calendar / Outlook | Bidirectional booking synchronization |

### Phase 3 Integrations

| Category | Provider | Purpose |
|---|---|---|
| Enterprise SSO | WorkOS | SSO, SAML, directory sync for large chains and franchise groups |
| Accounting | QuickBooks / Tally | Accounting integration and transaction synchronization |
| Public API access | OAuth2 + API keys | Partner integrations, controlled customer API access, developer portal |
| Automation | Zapier | No-code integrations with 5,000+ apps |
| Payments (international) | Stripe | International payment support for post-India expansion |
| Video | Zoom SDK | Virtual and live class streaming |

### Phase 4 Integrations

| Category | Provider | Purpose |
|---|---|---|
| Marketplace | Wellhub / Gympass / ClassPass | Aggregator marketplace listings |
| Wearables | Garmin, Apple Watch, Fitbit, Mi Band | Health data synchronization |
| Heart rate | Spivi, AccuroFit | Real-time heart-rate display for group classes |

### Design Principles

- **Cloud-agnostic protocols**: All integrations use standard protocols (REST, OIDC, SMTP, S3) rather than proprietary vendor APIs where possible.
- **Provider-swappable**: Integration adapters are isolated in the `infra/` layer of each module. Switching providers (e.g., Razorpay → Stripe) requires changing the adapter, not the business logic.
- **India-first choices**: Phase 1 prioritizes Indian market providers (Razorpay, MSG91, DLT compliance) while maintaining a clean path to international providers in later phases.
- **Failure-aware external workflows**: All external provider interactions are treated as durable, failure-aware workflows with retry logic and dead-letter handling via the outbox pattern and Kafka.

---

## 9. Security Architecture

### Data Privacy

- **Encryption at rest and in transit** are mandatory platform requirements for all environments.
- **Sensitive field protection**: Financial and identity-related fields (PAN, GST numbers, payment details) require stronger protection than routine operational data. Sensitive values are masked or excluded from routine operator-facing audit views.
- **No biometric data**: GymFlow explicitly does not collect or process biometric identity data (including Aadhaar).
- **Consent management**: Member data handling supports explicit consent for marketing communications, auditable consent change history, prompt withdrawal processing, and operator visibility into consent status without the ability to rewrite history.
- **Data minimization**: Only data necessary for the stated business purpose is collected and retained.

### Compliance Baseline

| Requirement | Status | Direction |
|---|---|---|
| **DPDPA 2023** | Planned | Consent, minimization, portability, controlled erasure, operator accountability |
| **PCI DSS** | Via payment providers | No local storage of card data; Razorpay/Stripe handle PCI compliance |
| **RBI e-mandate** | Planned | Explicit consent and pre-debit communication for recurring payments |
| **GST compliance** | Phase 1 | Tax-aware invoicing with configurable rates, thresholds, and jurisdictional rules |
| **DLT registration** | Phase 1 | Required for all Indian SMS operations via MSG91 |
| **SOC 2 readiness** | Evidence starts early | Security and audit discipline built from Phase 1 before formal audit |
| **Minor consent** | Phase 1 | Guardian consent workflow where legally required |
| **Aadhaar / biometrics** | Not used | Explicit exclusion from product scope |

### Access Control

- **Standards-based authentication**: Externally federated via WorkOS OIDC/OAuth2; no custom authentication implementation.
- **Role-based authorization**: Six roles (`SUPER_ADMIN`, `GYM_OWNER`, `MANAGER`, `TRAINER`, `STAFF`, `MEMBER`) with scope-aware permission checks.
- **Multi-tenant isolation**: Non-negotiable platform requirement enforced at the PostgreSQL RLS layer.
- **Append-only audit logs**: All significant actions are recorded with actor, action, entity, timestamp, and change details. No in-place mutation of audit history. Corrections are represented through new events or linked records.
- **Minimal public exposure**: Internal systems are not directly internet-accessible. Secrets are centrally managed via Vault. Container, dependency, and image hygiene are part of the security baseline.

### Data Retention and Erasure

| Data Category | Retention Direction |
|---|---|
| **Member operational profile** | Retained while the membership relationship is active and for up to 24 months after inactivity unless erasure is approved earlier |
| **Financial and tax records** | Retained for 8 financial years or longer where statutory obligations require |
| **Audit logs** | Retained for 7 years minimum; immutable during the retention period |
| **Notification logs** | Retained for 12 months for operational support and dispute handling |
| **Consent history** | Retained for 7 years as compliance evidence; never deleted |

Member erasure is implemented as a controlled minimization workflow, not a routine hard delete. Requests are initiated by the member or an authorized operator, reviewed for legal hold or statutory retention conflicts, approved by a designated privacy owner, and then executed by removing or anonymizing non-required personal data while preserving the minimum legally required references.

### Incident Response

GymFlow maintains a lightweight but operational incident response process:

1. **Detection** — Monitoring and alerting identify suspicious technical or data events through Prometheus alerts, log pattern matching, and anomaly detection.
2. **Triage** — Ownership is assigned and severity is classified to determine response urgency.
3. **Containment** — Credential rotation readiness and affected system isolation limit the blast radius.
4. **Investigation** — Scope assessment determines the extent of the incident and affected tenants.
5. **Notification** — Timely internal and external communication where required by regulation or business impact.
6. **Review** — Post-incident analysis identifies root cause, documents lessons learned, and implements preventive measures.

---

## 10. Deployment Topology

### Local Development

The local development environment runs infrastructure services in Docker Compose while the backend and frontend run natively on the host machine for fast hot-reload and native debugging:

- **Docker Compose services**: PostgreSQL, Redis, Kafka (KRaft), MinIO, Vault, and optional dev tools (Kafka UI, Mailpit for email testing).
- **Host processes**: Backend via `./mvnw spring-boot:run` (port 8080), frontend via `npm run dev` (port 5173).
- **No container rebuild cycle** for application code changes — only infrastructure services run in containers.

### Environment Strategy

| Environment | Purpose | Direction |
|---|---|---|
| **Local** | Developer workflow | Fast iteration with Docker-first supporting services; apps run on host |
| **Dev** | Integration validation | Shared environment for feature verification and deployment checks |
| **Staging** | Pre-production validation | Production-like quality gate for release readiness |
| **Production** | Live operations | Hardened environment with rollback readiness and full observability |

### Docker-First Delivery

- All phases use Docker-based delivery for operational consistency across environments.
- Kubernetes is explicitly deferred beyond Phase 4 unless scale justifies the operational complexity.
- Release promotion is repeatable and low-friction, with CI validating contracts, tests, and build health before promotion.
- Rollback readiness is part of the deployment design — blue/green releases enable instant rollback on failure detection.
- Multi-stage Dockerfiles are used for both backend (Java 25 JRE-alpine) and frontend (Nginx-alpine serving built static assets).

### CI/CD Pipelines

| Pipeline | Triggers | Validates |
|---|---|---|
| **ci-backend.yml** | Changes to `backend/**` on PR or push to main | Maven build, unit tests, integration tests (with Testcontainers PostgreSQL), Docker image build on main |
| **ci-frontend.yml** | Changes to `frontend/**` on PR or push to main | npm install, ESLint, TypeScript type checking, Vitest tests, production build |
| **ci-contracts.yml** | Changes to `contracts/**` on PR | OpenAPI specification linting via Spectral for breaking change detection |

---

## 11. Scalability and Performance

### Database Scalability

- **Read replicas**: PostgreSQL read replicas can be added for reporting and analytics queries without impacting transactional performance.
- **Connection pooling**: HikariCP manages connection pools with a configurable maximum pool size (default 20) and 5-second connection timeout.
- **Query optimization**: Full-text search (tsvector with weighted ranking) and trigram similarity (pg_trgm) are used for member search. Targeted indexes on frequently queried columns (status, foreign keys, search vectors) support fast lookups.
- **Partitioning**: Audit logs and high-volume tables can be partitioned by month for long-term performance.

### Caching Strategy

- **Redis** provides performance caching for frequently accessed data, ephemeral state for session and rate-limit counters, and operational counters for occupancy tracking.
- Cache invalidation follows a write-through pattern — cache entries are invalidated when the underlying data changes.
- Redis pub/sub enables WebSocket message fanout across multiple backend instances.

### Async Processing

- **Kafka** handles durable event processing for payment webhooks, notification delivery, and analytics propagation. KRaft mode eliminates ZooKeeper dependency.
- **Outbox pattern** guarantees at-least-once delivery by writing events to the database within the business transaction, then publishing to Kafka asynchronously. This eliminates the dual-write problem.
- **Dead-letter topics** capture events that exceed retry limits for manual investigation and reprocessing.

### Performance Targets

| Metric | Target |
|---|---|
| Dashboard page load | < 2 seconds |
| Member check-in response | < 2 seconds |
| Member search response | < 200 milliseconds |
| Payment success rate | ≥ 98% |
| Platform uptime | ≥ 99.9% |

---

## 12. Observability

### Monitoring

- **Prometheus** scrapes metrics from the Spring Boot Actuator `/metrics/prometheus` endpoint, collecting application-level (request latency, error rates, JVM stats) and business-level (check-ins, payments, active members) metrics.
- **Grafana** provides operational dashboards for release confidence and day-to-day incident response.

### Logging

- **Loki** aggregates structured logs from all services. Logs are correlated with trace IDs for end-to-end request tracing.
- Log output follows structured JSON format with consistent fields: timestamp, level, service, trace ID, tenant context, and message.

### Tracing

- **OpenTelemetry** instrumentation provides distributed tracing across the backend, external API calls, and database queries.
- **Tempo** stores and queries trace data, enabling visualization of request flows through the system.
- Trace IDs propagate through Kafka messages to maintain visibility across async processing boundaries.

### Alerting

Alerting focuses on user-impacting conditions:

| Category | Examples |
|---|---|
| **User-impacting failures** | Elevated error rates, degraded response times, service unavailability |
| **Payment issues** | Failed payment webhooks, Razorpay API errors, reconciliation mismatches |
| **Data risks** | RLS policy violations, unusual data access patterns, backup failures |
| **Infrastructure instability** | High memory/CPU usage, database connection pool exhaustion, Kafka consumer lag |

---

## 13. Testing Strategy

### Testing Layers

| Layer | Direction | Scope |
|---|---|---|
| **Unit (backend)** | Fast business-rule validation | Services, validators, core domain behavior |
| **Integration (backend)** | Real infrastructure verification | Persistence, tenancy isolation, and provider-facing workflows using Testcontainers |
| **Contract** | OpenAPI-first governance | Internal APIs and important external-provider contracts checked from Phase 1 |
| **Unit (frontend)** | Component and interaction confidence | UI behavior, hooks, validation logic, and state behavior via Vitest |
| **E2E** | Critical business journey verification | Core operator and member flows via Playwright |
| **Load** | Scale-readiness checks | Priority APIs and operational bottlenecks (Phase 1b) |
| **Security** | Recurring verification | Auth, injection, access control, and common web risks (Phase 1b) |
| **Accessibility** | Baseline usability checks | Member and operator interfaces |

### Quality Principles

- Critical business flows (member registration, check-in, payment, booking) must be tested end to end before live rollout.
- Tenant isolation and authorization are verified continuously through integration tests, not assumed correct.
- Contract checks are part of the delivery baseline from Phase 1 — every PR touching API contracts is validated.
- Testing supports both development speed (fast unit tests) and release confidence (integration and E2E coverage).

---

## 14. Monorepo and Workspace Structure

```
gymflow/
├── .github/
│   └── workflows/
│       ├── ci-backend.yml            CI: Maven build, tests, Docker image
│       ├── ci-frontend.yml           CI: lint, type-check, test, build
│       └── ci-contracts.yml          CI: OpenAPI spec linting
├── backend/
│   ├── pom.xml                       Parent POM (dependency + plugin management)
│   ├── apps/
│   │   └── api/                      Main Spring Boot application (aggregates all modules + libs)
│   ├── libs/
│   │   ├── common/                   Shared exceptions, base entities, DTOs, utilities
│   │   ├── security/                 RBAC, current user extraction, role definitions
│   │   ├── tenancy/                  RLS session context, tenant interceptor
│   │   ├── events/                   Domain event base class, outbox, event publisher
│   │   └── testing/                  Testcontainers config, test data factories
│   └── modules/
│       ├── gym/                      Organization + Gym + GymSettings
│       ├── identity/                 UserAccount + RoleAssignment
│       ├── member/                   Member + MembershipPlan + Membership
│       ├── trainer/                  Trainer profiles and sessions
│       ├── booking/                  Scheduling and booking lifecycle
│       ├── payment/                  Payment processing and invoicing
│       ├── notification/             Multi-channel delivery
│       ├── analytics/                Metrics and reporting
│       └── crm/                      Leads and engagement
├── frontend/
│   └── src/
│       ├── app/                      Application shell, providers, router config
│       ├── routes/                   TanStack Router file-based route definitions
│       ├── features/                 Feature modules (auth, dashboard, members, settings)
│       └── shared/                   Shared API client, UI components, hooks, types
├── contracts/
│   └── openapi/
│       └── gymflow-v1.yaml           OpenAPI 3.1 spec (source of truth)
├── infra/
│   ├── compose/
│   │   └── docker-compose.yml        Local dev stack (PostgreSQL, Redis, Kafka, MinIO, Vault)
│   ├── docker/
│   │   ├── backend.Dockerfile        Multi-stage Java 25 build
│   │   └── frontend.Dockerfile       Multi-stage React build + Nginx
│   └── env/
│       └── *.env.example             Environment variable templates
├── docs/                             Planning and architecture documentation
├── .gitignore
├── .editorconfig
└── README.md
```

### Package Boundaries

- **Modules depend on libs, never on other modules**: `modules/*` → `libs/*` is allowed; `modules/*` → `modules/*` is prohibited.
- **Libs can depend on common**: `libs/*` → `libs/common` is allowed; cross-lib dependencies follow a clear hierarchy.
- **API app aggregates everything**: `apps/api` → `modules/*` + `libs/*` is the only place where all modules are composed.
- **Cross-module communication**: Modules communicate exclusively through Spring Application Events (in-process, Phase 1) or Kafka topics (durable, for payment/notification from Day 1). No direct method calls across module boundaries.
- **No circular dependencies**: The Maven multi-module structure enforces a strict dependency DAG at build time.

### Build, Test, and Lint Pipelines

| Pipeline | What It Does |
|---|---|
| **ci-backend.yml** | Checks out code → sets up JDK 25 with Maven caching → runs `mvn verify` with Testcontainers PostgreSQL → uploads test results → builds Docker image on main branch merges |
| **ci-frontend.yml** | Checks out code → sets up Node 22 → installs dependencies (`npm ci`) → runs ESLint → runs TypeScript type checking → runs Vitest tests → builds production bundle |
| **ci-contracts.yml** | Checks out code → runs Spectral linting against all OpenAPI specs in `contracts/openapi/` → fails on breaking changes or invalid specs |

---

## 15. Backup and Recovery

- **Production data must be restorable** within practical business targets. Recovery planning covers operational data, compliance evidence (audit logs, consent records, financial records), and user-impacting assets (invoices, documents).
- **Recovery objectives**: Production recovery target is RPO <= 15 minutes for PostgreSQL and RTO <= 4 hours for full operational recovery. Lower environments prioritize reproducibility over aggressive restore targets.
- **Compliance evidence preservation**: Financial and tax records, audit logs, and consent history are backed up with retention periods aligned to statutory requirements.
- **Periodic recovery validation**: Backup existence alone is not sufficient. Scheduled recovery drills verify that backups are complete, uncorrupted, and restorable within the defined recovery time objectives.
- **Database backup strategy**: PostgreSQL backups cover both the primary database and any read replicas. Point-in-time recovery capability is planned for production environments.
- **File storage durability**: MinIO objects (invoices, documents, media) are backed up independently of the database to ensure complete data recoverability.

---

## 16. Developer Quickstart

### Prerequisites

| Tool | Version | Purpose |
|------|---------|---------|
| Docker | 28+ | Infrastructure services (PostgreSQL, Redis, Kafka, MinIO, Vault) |
| Java JDK | 25 | Backend (Spring Boot) |
| Maven | 3.9+ | Backend build (or use the included `./mvnw` wrapper) |
| Node.js | 22.12+ | Frontend (React + Vite) |
| npm | 10+ | Frontend package manager |
| Git | 2.40+ | Source control |

### First-Time Setup

1. **Clone the repository** — `git clone <repo-url> gymflow && cd gymflow`
2. **Start infrastructure** — `docker compose -f infra/compose/docker-compose.yml up -d` and wait for health checks to pass (~30 seconds)
3. **Start the backend** — From `backend/`, run `./mvnw spring-boot:run -pl apps/api -Dspring-boot.run.profiles=local` (Flyway migrations run automatically on first boot)
4. **Start the frontend** — In a separate terminal, from `frontend/`, run `npm install && npm run dev`
5. **Verify** — Open the frontend and hit the Swagger UI to confirm end-to-end connectivity

### Key Local Endpoints

| Service | URL |
|---------|-----|
| Frontend (Vite dev server) | `http://localhost:5173` |
| Backend API / Swagger UI | `http://localhost:8080/api/swagger-ui` |
| Kafka UI (with `--profile tools`) | `http://localhost:8090` |
| MinIO Console | `http://localhost:9001` |
| Mailpit (with `--profile tools`) | `http://localhost:8025` |

> This quickstart describes the intended target-state repository layout and local workflow. If supporting artifacts such as `impl-plan/codebase-setup.md`, `contracts/`, `frontend/`, or `infra/` are not yet present in the current repo snapshot, treat those paths as planned deliverables rather than missing runtime requirements.
