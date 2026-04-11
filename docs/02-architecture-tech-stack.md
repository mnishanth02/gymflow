← [Executive Summary](01-executive-summary.md) | [Index](00-index.md) | [Next](03-roles-permissions.md) →

# PART 2: TECH STACK

## Architecture Overview

**Phase 1: Modular Monolith** — A single Spring Boot application with strict module boundaries (packages: `member`, `trainer`, `booking`, `payment`, `notification`, `analytics`, `gym`, `crm`). Each module has its own domain, service, controller, and repository layers. Modules communicate via Spring Application Events.

**Phase 2+: Microservice Extraction** — Extract high-traffic or compliance-critical modules into separate services, replacing Spring Events with Apache Kafka topics. Extraction priority: Payment Service → Notification Service → Analytics Service.

**Rationale for Modular Monolith First:**
- Solo developer cannot operationally manage 8-12 independent services (each needing CI/CD, health checks, logging, error handling)
- Debugging distributed systems is 3-5× harder than a monolith
- Clean module boundaries enable extraction later by replacing Spring Events with Kafka topics and splitting DB schemas
- Gets revenue flowing faster with lower operational overhead

**Cloud-Agnostic Architecture Philosophy:**
- All infrastructure uses portable, open-source tooling (Docker, Docker Compose, Kafka, MinIO, Vault, Prometheus)
- Application code uses standard protocols (JDBC, S3 API, Redis protocol, STOMP WebSocket) — zero vendor SDK lock-in
- Can migrate to any cloud (AWS, GCP, on-prem) by reusing the same Docker images, Compose manifests, and standard protocols — with Kubernetes reserved as a later orchestration upgrade if needed
- Azure is the hosting platform (Linux Docker hosts + managed PostgreSQL), not the application platform
- Kubernetes is explicitly deferred until after all planned product phases are complete and operational scale justifies the move
- This approach mirrors how most enterprise applications are built: cloud-hosted but cloud-agnostic

## Tech Stack Table

### Frontend

| Layer | Technology | Rationale |
|-------|------------|-----------|
| **Framework** | React 19 + Vite 6 (SPA) | Fast DX, static SPA deployment, no SSR overhead (dashboard is auth-protected, no SEO needed) |
| **Language** | TypeScript 5.x | Type safety across codebase |
| **Routing** | TanStack Router | Type-safe routing with search params, loaders, code splitting |
| **Server State** | TanStack Query v5 | Caching, background refresh, optimistic updates, retry logic |
| **Client State** | Zustand | Lightweight, minimal boilerplate for UI state |
| **UI Components** | shadcn/ui + Radix UI | Accessible, customizable, no runtime CSS-in-JS |
| **Styling** | Tailwind CSS v4 | Utility-first, zero runtime, excellent DX |
| **Charts** | Recharts | Composable React charting library |
| **Forms** | React Hook Form + Zod | Performant forms with schema-based validation |
| **Tables** | TanStack Table | Headless, type-safe, sortable/filterable data tables |
| **Real-time** | Spring WebSocket (STOMP over SockJS) | WebSocket for live dashboard KPIs, occupancy counters. No vendor SDK — standard STOMP protocol |
| **PWA** | Workbox (service worker) | Installable app, push notifications, and limited offline caching. Offline check-in remains an optional post-launch enhancement |
| **Testing** | Vitest + React Testing Library + Playwright (E2E) | Fast unit + component + end-to-end testing |

### Backend

| Layer | Technology | Rationale |
|-------|------------|-----------|
| **Framework** | Spring Boot 3.3+ (Java 21) | Mature, enterprise-grade, massive ecosystem, virtual threads |
| **Architecture** | Modular Monolith (Phase 1) → Microservices (Phase 2+) | Solo dev optimization, clean extraction path |
| **API Style** | REST (OpenAPI 3.1 spec-first) | Standard, well-tooled, universal client compatibility |
| **ORM** | Spring Data JPA + Hibernate 6 | Mature PostgreSQL support, type-safe queries |
| **Migrations** | Flyway | SQL-first schema versioning, rollback support |
| **Validation** | Jakarta Bean Validation + Zod (shared schemas) | Input validation at API boundary |
| **Security** | Spring Security + OAuth2 Resource Server (WorkOS OIDC) | Standard JWT validation, RBAC middleware |
| **Async Events** | Spring Application Events (internal) + Apache Kafka (external) | Internal module events via Spring Events, external events (webhooks, notifications) via Kafka from Day 1. PostgreSQL outbox pattern for reliable publishing |
| **Scheduling** | Spring Scheduler + ShedLock | Cron jobs: expiry checks, churn scoring, report generation. ShedLock prevents duplicate execution on multiple app containers/instances |
| **PDF Generation** | Apache PDFBox | GST invoices, settlement reports, waiver PDFs |
| **Excel/CSV** | Apache POI + OpenCSV | Bulk import/export, report generation |
| **API Documentation** | OpenAPI 3.1 contract + SpringDoc | OpenAPI-first contract is the source of truth; SpringDoc serves Swagger UI and validates implementation alignment |
| **Testing** | JUnit 5 + Mockito + Testcontainers | Unit + integration with real PostgreSQL in containers |

### Infrastructure (Cloud-Agnostic, Docker-First)

| Concern | Technology | Notes |
|---------|-----------|-------|
| **Runtime / Orchestration** | Docker Engine + Docker Compose | Single container runtime model across local, CI, dev, staging, and production for Phases 1–4. Kubernetes is deferred until after all planned phases |
| **Database** | PostgreSQL (Azure Managed — Flexible Server) | Accessed via standard JDBC — portable to any PostgreSQL instance. RLS for organization/location multi-tenancy, jsonb, full-text search (tsvector + GIN), Flyway migrations |
| **Caching** | Redis (Docker Compose service) | Standard Redis protocol — session cache, rate limiting, real-time occupancy counters, WebSocket pub/sub for multi-instance fanout |
| **Messaging** | Apache Kafka (Docker Compose, KRaft mode) | Event streaming for payment webhooks, notifications, commission calculations. Topics with consumer groups for fanout. Schema Registry for event evolution |
| **Real-time** | Spring WebSocket (STOMP) + Redis pub/sub | Live dashboard updates, gym occupancy push, real-time check-in feed. Redis pub/sub enables multi-instance WebSocket fanout |
| **File Storage** | MinIO (S3-compatible, Docker container) | Invoices (PDF), profile photos, certification docs, export files, waiver PDFs. S3 API = portable to Azure Blob, AWS S3, or GCS with zero code change |
| **Reverse Proxy / TLS** | Nginx + Cloudflare | Nginx routes traffic to frontend/backend containers. Cloudflare provides WAF, TLS, caching, and edge protection. Origin uses Cloudflare Origin Certificates or Let's Encrypt |
| **WAF / CDN** | Cloudflare (Free/Pro tier) | DDoS protection, TLS termination, geographic routing, edge caching. Sits in front of the Docker host reverse proxy |
| **Secrets** | HashiCorp Vault (Docker container) | Dev mode locally, Raft-backed mode in hosted environments. Spring Cloud Vault connects directly for property injection |
| **Container Registry** | GitHub Container Registry (ghcr.io) | Docker image storage. Free for public repos. Integrated with GitHub Actions CI/CD |
| **Monitoring** | Prometheus + Grafana (metrics) | APM, custom metrics, dashboards, alerts. Runs as part of the Docker Compose observability stack |
| **Logging** | Grafana Loki (log aggregation) | Structured log aggregation from containers. Promtail for log shipping. Grafana for querying |
| **Tracing** | Grafana Tempo + OpenTelemetry | Distributed tracing via OpenTelemetry SDK in Spring Boot. Tempo for trace storage, Grafana for visualization |
| **Deployment Automation** | GitHub Actions + Docker Compose | Versioned Docker images and Compose files promote changes across dev, staging, and production. Kubernetes manifests are intentionally deferred |

**Local Development Stack (Docker Compose):**
All infrastructure services run locally via Docker Compose for instant development setup:
- PostgreSQL 16 + Redis 7 + Kafka (KRaft single-node) + MinIO + Vault (dev mode)
- Same ports and APIs as hosted Docker Compose environments — code runs identically in local, CI, and deployed stacks
- `docker compose up -d` → full stack running in < 60 seconds

### External Services

| Concern | Service | Notes |
|---------|---------|-------|
| **Authentication** | WorkOS | Phase 1 OIDC login and identity; Phase 3 adds SSO, SAML, and directory sync. App-owned role assignments and tenancy scope remain the source of truth. Free up to 1M MAU |
| **Payments (India)** | Razorpay | UPI, cards, net banking, wallets, EMI, auto-debit mandates, Route for splits, GST invoicing |
| **Payments (International)** | Stripe (Phase 3) | Cards, ACH, SEPA. Stripe Connect for franchise splits |
| **Email** | SendGrid | Transactional + marketing emails, delivery tracking |
| **SMS** | MSG91 | India DLT-compliant SMS, delivery tracking, templates |
| **WhatsApp** | WhatsApp Business API (via MSG91 / Gupshup) | Rich messages, booking confirmations, payment receipts, CTAs |
| **Push Notifications** | Firebase Cloud Messaging | PWA web push, topic-based subscriptions |
| **Analytics** | PostHog | Product analytics, feature flags, session replay |

### API Design

- **Style:** RESTful — `/api/v1/{resource}` (noun-based)
- **Auth:** JWT via WorkOS (OAuth2 / OIDC). Spring Security Resource Server validates tokens
- **Rate Limiting:** Nginx reverse-proxy limits + Spring Boot Bucket4j — 1000 req/min per API key
- **Versioning:** URL path versioning (`/api/v1/`, `/api/v2/`)
- **Pagination:** Cursor-based (keyset pagination) for consistent performance
- **Error Format:** RFC 7807 Problem Details (`application/problem+json`)
- **Documentation:** OpenAPI 3.1 is the source-of-truth contract; SpringDoc/Swagger UI is generated from that contract or checked for conformance against it
- **CORS:** Configured for frontend origin only
- **Request Validation:** Jakarta Bean Validation annotations on DTOs
- **Timestamps:** All timestamps stored as `Instant` (UTC) in PostgreSQL (`TIMESTAMP WITH TIME ZONE`). API responses include ISO 8601 with timezone. Client converts to gym's configured timezone for display.
- **Idempotency:** Idempotency-Key header support for payment and mutation endpoints. **Storage:** `idempotency_keys` table (key TEXT UNIQUE, gym_id UUID, request_hash TEXT, response_body JSONB, status_code INT, created_at INSTANT, expires_at INSTANT). TTL: 24 hours. On duplicate key: return stored response. Scope: per-gym (same key in different gyms = different requests).

### Identity & Tenancy Model

- `UserAccount` is the single authenticated identity for every person in the system.
- Roles are granted through scoped assignments, so one account can simultaneously be Owner + Trainer + Member if business rules allow it.
- `organization_id` represents the business entity and supports:
  - single-site gym (one organization, one location)
  - multi-location owner (one organization, many locations)
  - franchise model (franchisor organization linked to one or more franchisee organizations)
- `gym_id` remains the physical location/site used for operational workflows such as check-in, staffing, and local reporting.
- Tenant-scoped operational tables should store both `organization_id` and `gym_id`; franchise roll-up tables may also store `franchise_group_id` where aggregate reporting is explicitly permitted.

## Async Communication Design

Even in Phase 1 (modular monolith), modules communicate via events for loose coupling. Internal events use Spring Application Events (in-process). External/durable events use Apache Kafka from Day 1:

| Event | Producer | Consumer(s) | Phase 1 Channel | Phase 2+ Channel |
|-------|----------|-------------|-----------------|-------------------|
| `member.created` | Member Module | Notification, Analytics | Spring Event | Kafka Topic |
| `member.checked-in` | Member Module | Dashboard (WebSocket), Analytics | Spring Event | Kafka Topic |
| `membership.expiring` | Scheduler (cron) | Notification Module | Spring Event | Kafka Topic |
| `membership.expired` | Scheduler (cron) | Member Module, Notification | Spring Event | Kafka Topic |
| `booking.created` | Booking Module | Notification, Trainer Module | Spring Event | Kafka Topic |
| `booking.cancelled` | Booking Module | Payment (refund), Notification | Spring Event | Kafka Topic |
| `payment.captured` | Payment Module (Razorpay webhook) | Commission Calc, Notification, Analytics | **Kafka from Day 1** | Kafka Topic |
| `payment.failed` | Payment Module (Razorpay webhook) | Retry Handler, Notification | **Kafka from Day 1** | Kafka Topic |
| `session.completed` | Booking Module | Commission Calc, Analytics | Spring Event | Kafka Topic |
| `notification.requested` | Any Module | Notification Module (SMS/Email/WhatsApp/Push) | **Kafka from Day 1** | Kafka Topic |
| `commission.calculated` | Payment Module | Settlement Tracking, Trainer Notification | Spring Event | Kafka Topic |

**Note:** Payment and notification events use Apache Kafka from Day 1 because:
1. Razorpay webhooks are external HTTP calls that need reliable processing with dead-letter topics and retry logic
2. Notifications are fire-and-forget — they shouldn't block the request thread
3. **Outbox Pattern:** Events are first written to a PostgreSQL `outbox_events` table within the same transaction as the business data, then a Kafka Connect (Debezium) or scheduled poller publishes them to Kafka topics. This prevents the dual-write problem (business data committed but event lost).

## Architecture Diagram

```
┌──────────────────────────────────────────┐
│          Cloudflare WAF + CDN            │
│       (DDoS, TLS, Edge Caching)          │
└──────────────┬───────────────────────────┘
               │
     ┌──────────┴──────────┐
     │                     │
┌───▼──────────┐  ┌───────▼──────────────────┐
│ Cloudflare   │  │ Nginx Ingress Controller  │
│ Pages / CDN  │  │ + cert-manager (Let's     │
│ (React SPA)  │  │  Encrypt TLS)             │
└──────────────┘  └───────┬──────────────────┘
                          │
              ┌───────────▼───────────────────┐
              │     AKS Kubernetes Cluster     │
              │ ┌───────────────────────────┐  │
              │ │    app namespace           │  │
              │ │ ┌──────────────────────┐   │  │
              │ │ │ Spring Boot App      │   │  │
              │ │ │ ┌────────┐ ┌───────┐ │   │  │
              │ │ │ │Member  │ │Trainer│ │   │  │
              │ │ │ │Module  │ │Module │ │   │  │
              │ │ │ ├────────┤ ├───────┤ │   │  │
              │ │ │ │Booking │ │Payment│ │   │  │
              │ │ │ │Module  │ │Module │ │   │  │
              │ │ │ ├────────┤ ├───────┤ │   │  │
              │ │ │ │Notif.  │ │Analyt.│ │   │  │
              │ │ │ │Module  │ │Module │ │   │  │
              │ │ │ ├────────┤ ├───────┤ │   │  │
              │ │ │ │Gym     │ │CRM    │ │   │  │
              │ │ │ │Module  │ │Module │ │   │  │
              │ │ │ └────────┘ └───────┘ │   │  │
              │ │ └──────────────────────┘   │  │
              │ └───────────────────────────┘  │
              │                                │
              │ ┌───────────────────────────┐  │
              │ │    data namespace          │  │
              │ │ ┌──────┐ ┌──────┐ ┌─────┐ │  │
              │ │ │Redis │ │Kafka │ │MinIO│ │  │
              │ │ │(cache│ │(Stri-│ │(S3  │ │  │
              │ │ │ +pub/│ │ mzi) │ │stor)│ │  │
              │ │ │ sub) │ │      │ │     │ │  │
              │ │ └──────┘ └──────┘ └─────┘ │  │
              │ └───────────────────────────┘  │
              │                                │
              │ ┌───────────────────────────┐  │
              │ │    platform namespace      │  │
              │ │ ┌──────────┐ ┌──────────┐ │  │
              │ │ │Prometheus│ │ Grafana  │ │  │
              │ │ │+ Loki +  │ │(Dash-    │ │  │
              │ │ │  Tempo   │ │ boards)  │ │  │
              │ │ ├──────────┤ ├──────────┤ │  │
              │ │ │  Vault   │ │ Schema   │ │  │
              │ │ │(Secrets) │ │ Registry │ │  │
              │ │ └──────────┘ └──────────┘ │  │
              │ └───────────────────────────┘  │
              └───────────────┬───────────────┘
                              │
                    ┌─────────▼─────────┐
                    │ Azure Managed      │
                    │ PostgreSQL         │
                    │ (Flexible Server)  │
                    │ (RLS, jsonb, PITR) │
                    └────────────────────┘

External Services:
┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐
│ WorkOS   │ │ Razorpay │ │ SendGrid │ │ MSG91    │
│ (Auth)   │ │ (Pay)    │ │ (Email)  │ │(SMS/WA)  │
└──────────┘ └──────────┘ └──────────┘ └──────────┘

Real-time (WebSocket):
┌──────────────────────────────────────────┐
│ Spring WebSocket (STOMP over SockJS)     │
│ ←── Spring Boot pushes KPIs             │
│ ──► React SPA receives live updates      │
│ Redis pub/sub enables multi-pod fanout   │
└──────────────────────────────────────────┘
```

## Multi-Tenant RLS Implementation Guide

PostgreSQL Row-Level Security (RLS) is the foundation of GymFlow's data isolation. Every table containing tenant data MUST have RLS policies. This is a **security-critical implementation** — a misconfigured policy silently returns empty results instead of throwing errors.

### Session Context Setup

```sql
-- Set scope at the start of every request (Spring filter / interceptor)
SET LOCAL app.allowed_organization_ids = '{org_uuid_1,org_uuid_2}';
SET LOCAL app.allowed_gym_ids = '{gym_uuid_1,gym_uuid_2}';
SET LOCAL app.current_gym_id = '{gym_uuid}'; -- nullable when UI is in "All Locations"
SET LOCAL app.active_scope = 'location';     -- location | organization | franchise_rollup

-- Location-scoped RLS policy template
CREATE POLICY tenant_isolation ON {table_name}
    USING (gym_id = ANY (current_setting('app.allowed_gym_ids')::UUID[]));

ALTER TABLE {table_name} ENABLE ROW LEVEL SECURITY;
ALTER TABLE {table_name} FORCE ROW LEVEL SECURITY; -- Applies to table owner too
```

- `allowed_*` session variables define the caller's authorized scope.
- `current_gym_id` is the operator's active location context for default screens and drill-downs; it MUST NOT be the only RLS key or aggregate owner/franchise dashboards will break.
- Aggregate owner and franchise views stay inside the same authorized scope by omitting the location filter or querying pre-aggregated organization/franchise reporting views.

### Spring Boot Integration

```java
// TenantContextFilter — runs on every request
@Component
public class TenantContextFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                     HttpServletResponse response,
                                     FilterChain chain) {
        TenantScope scope = extractScopeFromJwt(request); // From WorkOS identity + app role assignments
        TenantContext.setAllowedOrganizationIds(scope.organizationIds());
        TenantContext.setAllowedGymIds(scope.gymIds());
        TenantContext.setCurrentGymId(extractActiveGymFromRequest(request).orElse(null));
        chain.doFilter(request, response);
    }
}

// TenantConnectionInterceptor — sets PostgreSQL session variable
@Component
public class TenantConnectionInterceptor implements StatementInspector {
    @Override
    public String inspect(String sql) {
        // Alternatively, use @PostConstruct or connection pool hook
        // to execute: SET LOCAL app.allowed_organization_ids / app.allowed_gym_ids / app.current_gym_id
        return sql;
    }
}
```

### Super Admin Bypass

Super Admin users need platform-wide cross-tenant access. Gym Owners and franchisor/franchisee operators do **not** bypass RLS; they receive bounded `allowed_organization_ids` / `allowed_gym_ids` derived from their assignments. Two approaches:
1. **Preferred:** Use a separate PostgreSQL role (`gymflow_admin`) that bypasses RLS via `BYPASSRLS` attribute
2. **Alternative:** Set a special `app.is_super_admin = 'true'` session variable and add `OR current_setting('app.is_super_admin', true) = 'true'` to RLS policies

### Connection Pool Considerations

- **HikariCP** must reset session variables on connection return (`connectionInitSql` or `SET LOCAL` which auto-resets on transaction end)
- **PgBouncer** (if used for read replicas): Use `SET LOCAL` (transaction-scoped) instead of `SET` (session-scoped) to avoid context leaking between requests
- Always use `SET LOCAL` — it automatically resets when the transaction completes

### RLS Testing Framework (Sprint 1 Deliverable)

```java
// Every integration test MUST verify tenant isolation
@Test
void shouldNotReturnMembersFromOtherGym() {
    // Given: Member in Gym A
    createMember(gymA, "Alice");
    // When: Querying as Gym B
    setTenantContext(gymB);
    List<Member> members = memberRepository.findAll();
    // Then: No results (not an error — this is the silent failure mode)
    assertThat(members).isEmpty();
}

@Test
void shouldReturnMembersFromOwnGym() {
    createMember(gymA, "Alice");
    setTenantContext(gymA);
    List<Member> members = memberRepository.findAll();
    assertThat(members).hasSize(1);
}
```

### Tables Requiring RLS

Every operational table should carry direct tenant scope columns. Prefer:
1. `organization_id` + `gym_id` on location-scoped tables
2. `organization_id` on organization-scoped tables
3. `franchise_group_id` only on explicit roll-up/reporting tables where franchise aggregation is allowed

Tables without a direct scope key (e.g., `invoice_line_items`, `points_log`) should inherit the relevant scope column instead of relying on join-heavy RLS.

**Decision: Operational tables store direct `organization_id` + `gym_id`; reporting tables store the narrowest direct scope key needed for simple, auditable RLS.**

---

> **Note:** The External Services table above lists key architectural dependencies. For the complete integration matrix with phase assignments, see [Integrations](13-integrations.md).

**See also:** [Executive Summary](01-executive-summary.md), [Roles & Permissions](03-roles-permissions.md)
