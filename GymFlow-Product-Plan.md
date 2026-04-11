# GymFlow — Complete Product Plan

Dont refer this file , instead pls refer  [00-index.md](docs/00-index.md) for the full table of contents and document information. This file contains the detailed product plan for GymFlow, including architecture, tech stack, API design, async communication patterns, data lifecycle management, secrets management, backup and recovery strategies, monitoring and alerting setup, and a pre-sprint checklist for development readiness.

## Document Information

| Attribute | Value |
|-----------|-------|
| **Product Name** | GymFlow (Franchise Edition) |
| **Subtitle** | Enterprise Gym Franchise Management & Engagement Platform |
| **Version** | 3.4 (Docker-First Delivery Pivot) |
| **Status** | Final — Docker-First Delivery Confirmed |
| **Author** | Product Team |
| **Date** | April 2026 |
| **Team Size** | Solo Developer (Phase 1), scaling in later phases |

---

# PART 1: EXECUTIVE SUMMARY

## What is GymFlow?

GymFlow is a **multi-tenant gym management SaaS platform** that provides comprehensive gym operations — member management, billing, scheduling, check-in, gamification, CRM, and POS — with **India-first compliance** (GST, DPDPA, DLT). It is designed for boutique gyms, fitness studios, and franchise chains.

## Core Differentiators

1. **India-First Compliance Engine** — Built-in GST/TDS/TCS invoicing, DPDPA data protection, RBI e-mandate compliance, DLT-registered SMS — out of the box.
2. **Franchise Visibility** — Real-time multi-location KPI dashboard with sub-2-second updates via WebSocket, enabling franchise owners to monitor all locations from a single pane.
3. **Automated Commission Splits** — Razorpay Route integration for instant gym/trainer payment splitting with full tax compliance.
4. **Engagement & Gamification** — Points, badges, leaderboards, challenges, and streak tracking to reduce member churn by 30–40%.
5. **Competitive Feature Parity** — CRM/lead pipeline, POS/retail, digital waivers, family accounts, facility scheduling, and marketing automation — matching Mindbody, Glofox, WellnessLiving, and 10+ competitors.

## Problem Statement

Indian gym owners and franchise operators face:

1. **No operational visibility** — Franchise owners lack real-time KPIs across locations
2. **Manual billing chaos** — GST compliance, commission splits, and reconciliation done manually
3. **High member churn** — 60–70% annual churn due to lack of engagement
4. **Membership abuse** — Expired members accessing gyms without detection
5. **No lead management** — Walk-in leads and trial members tracked on paper, resulting in poor conversion rates
6. **Fragmented tools** — Separate tools for billing, scheduling, marketing, and communication with no integration

## Target Market

| Segment | Description |
|---------|-------------|
| **Primary** | Boutique gyms and fitness studios in India (50–500 members) |
| **Secondary** | Gym chains and franchises in Southeast Asia |
| **Long-term** | Global fitness industry (50+ countries) |

## Success Metrics (Phase 1 MVP)

| Metric | Target |
|--------|--------|
| Feature Adoption | 80% of features used by customers |
| Dashboard Latency | < 2 seconds |
| Payment Processing Success | 98%+ |
| API Uptime | 99.9% |
| Monthly Customer Churn | < 5% |
| NPS Score | 50+ |
| Gym Onboarding Time | < 30 minutes to first value |
| Check-in Latency | < 2 seconds |
| Search Response Time | < 200ms |

---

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
| **PWA** | Workbox (service worker) | Offline check-in fallback, push notifications, installable app |
| **Testing** | Vitest + React Testing Library + Playwright (E2E) | Fast unit + component + end-to-end testing |

### Backend

| Layer | Technology | Rationale |
|-------|------------|-----------|
| **Framework** | Spring Boot 4.0+ (Java 25) | Mature, enterprise-grade, massive ecosystem, virtual threads |
| **Architecture** | Modular Monolith (Phase 1) → Microservices (Phase 2+) | Solo dev optimization, clean extraction path |
| **API Style** | REST (OpenAPI 3.1 spec-first) | Standard, well-tooled, universal client compatibility |
| **ORM** | Spring Data JPA + Hibernate 7 | Mature PostgreSQL support, type-safe queries |
| **Migrations** | Flyway | SQL-first schema versioning, rollback support |
| **Validation** | Jakarta Bean Validation + Zod (shared schemas) | Input validation at API boundary |
| **Security** | Spring Security + OAuth2 Resource Server (WorkOS OIDC) | Standard JWT validation, RBAC middleware |
| **Async Events** | Spring Application Events (internal) + Apache Kafka (external/durable) | Internal module events via Spring Events, external events (webhooks, notifications) via Kafka from Day 1. PostgreSQL outbox pattern for reliable publishing |
| **Scheduling** | Spring Scheduler + ShedLock | Cron jobs: expiry checks, churn scoring, report generation. ShedLock prevents duplicate execution on multiple app containers/instances |
| **PDF Generation** | Apache PDFBox | GST invoices, settlement reports, waiver PDFs |
| **Excel/CSV** | Apache POI + OpenCSV | Bulk import/export, report generation |
| **API Documentation** | SpringDoc OpenAPI 3.1 | Auto-generated Swagger UI from annotations |
| **Testing** | JUnit 5 + Mockito + Testcontainers | Unit + integration with real PostgreSQL in containers |

### Infrastructure (Cloud-Agnostic, Docker-First)

| Concern | Technology | Notes |
|---------|-----------|-------|
| **Runtime / Orchestration** | Docker Engine + Docker Compose | Single container runtime model across local, CI, dev, staging, and production for Phases 1–4. Kubernetes is deferred until after all planned phases |
| **Database** | PostgreSQL (Azure Managed — Flexible Server) | Accessed via standard JDBC — portable to any PostgreSQL instance. RLS for multi-tenant, jsonb, full-text search (tsvector + GIN), Flyway migrations |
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
| **Authentication** | WorkOS | Enterprise SSO, SAML, OIDC, RBAC, multi-tenant directory. Free up to 1M MAU |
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
- **Documentation:** OpenAPI 3.1 spec auto-generated from SpringDoc annotations
- **CORS:** Configured for frontend origin only
- **Request Validation:** Jakarta Bean Validation annotations on DTOs
- **Timestamps:** All timestamps stored as `Instant` (UTC) in PostgreSQL (`TIMESTAMP WITH TIME ZONE`). API responses include ISO 8601 with timezone. Client converts to gym's configured timezone for display.
- **Idempotency:** Idempotency-Key header support for payment and mutation endpoints. **Storage:** `idempotency_keys` table (key TEXT UNIQUE, gym_id UUID, request_hash TEXT, response_body JSONB, status_code INT, created_at INSTANT, expires_at INSTANT). TTL: 24 hours. On duplicate key: return stored response. Scope: per-gym (same key in different gyms = different requests).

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
   ┌─────────▼─────────────────────────┐
   │    Nginx Reverse Proxy            │
   │   (Docker host / Linux VM)        │
   └─────────┬─────────────────────────┘
         │
   ┌───────────▼─────────────────────────────┐
   │          Docker Compose Host            │
   │ ┌─────────────────────────────────────┐ │
   │ │ app network                         │ │
   │ │ Frontend Container + Spring Boot    │ │
   │ │ (Member / Trainer / Booking / CRM)  │ │
   │ └─────────────────────────────────────┘ │
   │ ┌─────────────────────────────────────┐ │
   │ │ data network                        │ │
   │ │ Redis + Kafka + MinIO              │ │
   │ └─────────────────────────────────────┘ │
   │ ┌─────────────────────────────────────┐ │
   │ │ platform network                    │ │
   │ │ Vault + Prometheus + Grafana        │ │
   │ │ Loki + Tempo                        │ │
   │ └─────────────────────────────────────┘ │
   └─────────────────────┬───────────────────┘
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
│ Redis pub/sub enables multi-instance fanout │
└──────────────────────────────────────────┘
```

## Multi-Tenant RLS Implementation Guide

PostgreSQL Row-Level Security (RLS) is the foundation of GymFlow's data isolation. Every table containing tenant data MUST have RLS policies. This is a **security-critical implementation** — a misconfigured policy silently returns empty results instead of throwing errors.

### Session Context Setup

```sql
-- Set gym context at the start of every request (Spring filter / interceptor)
SET LOCAL app.current_gym_id = '{gym_uuid}';

-- RLS policy template (applied to every tenant table)
CREATE POLICY tenant_isolation ON {table_name}
    USING (gym_id = current_setting('app.current_gym_id')::UUID);

ALTER TABLE {table_name} ENABLE ROW LEVEL SECURITY;
ALTER TABLE {table_name} FORCE ROW LEVEL SECURITY; -- Applies to table owner too
```

### Spring Boot Integration

```java
// TenantContextFilter — runs on every request
@Component
public class TenantContextFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                     HttpServletResponse response,
                                     FilterChain chain) {
        UUID gymId = extractGymIdFromJwt(request); // From WorkOS JWT claims
        TenantContext.setCurrentGymId(gymId);
        chain.doFilter(request, response);
    }
}

// TenantConnectionInterceptor — sets PostgreSQL session variable
@Component
public class TenantConnectionInterceptor implements StatementInspector {
    @Override
    public String inspect(String sql) {
        // Alternatively, use @PostConstruct or connection pool hook
        // to execute: SET LOCAL app.current_gym_id = ?
        return sql;
    }
}
```

### Super Admin Bypass

Super Admin users need cross-tenant access. Two approaches:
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

Every table with `gym_id` must have RLS enabled. Tables without direct `gym_id` (e.g., `invoice_line_items`, `points_log`) must either:
1. Add `gym_id` column (recommended — simpler RLS, no joins needed), OR
2. Use a join-based RLS policy (complex, slower)

**Decision: All tables get direct `gym_id` column for RLS simplicity.**

---

# PART 3: USER ROLES & PERMISSIONS (RBAC)

| Role | Scope | Permissions |
|------|-------|-------------|
| **Super Admin** | Platform-wide | Full system control, compliance, audit, all gyms, platform settings |
| **Gym Owner** | All owned locations | Settings, billing, reports, staff management across all locations |
| **Manager** | Single location | Member/trainer management, booking, reports, check-in overrides |
| **Trainer** | Own data only | View schedule, earnings, session bookings, ratings, member interactions |
| **Staff** | Single location | Check-in members, record cash payments, manual overrides, front desk ops |
| **Member** | Own data (via PWA) | View profile, bookings, invoices, check-in history, points/badges, book sessions |

**Permission Matrix:**

| Resource | Super Admin | Gym Owner | Manager | Trainer | Staff | Member |
|----------|:-----------:|:---------:|:-------:|:-------:|:-----:|:------:|
| Gym Settings | CRUD | CRUD (own) | R | — | — | — |
| Members | CRUD (all) | CRUD (own gyms) | CRUD | R (assigned) | R + Check-in | R (self) |
| Trainers | CRUD (all) | CRUD (own gyms) | CRUD | R (self) | R | R (public profile) |
| Bookings | CRUD (all) | CRUD (own gyms) | CRUD | RU (own) | R | CRU (own) |
| Payments | CRUD (all) | CRUD (own gyms) | CR | R (own earnings) | C (cash entry) | R (own) |
| Reports | All | Own gyms | Own location | Own stats | — | — |
| Audit Logs | CRUD | R (own gyms) | R (own location) | — | — | — |
| Leads (Phase 2) | CRUD (all) | CRUD (own gyms) | CRUD | — | CR | — |
| POS (Phase 2) | CRUD (all) | CRUD (own gyms) | CRUD | — | CRU | — |

### Identity Model — UserAccount Entity

All authenticated users (Members, Trainers, Staff, Owners, Super Admins) are represented by a single `UserAccount` entity that maps to WorkOS external identities. Role-specific profiles (Member, Trainer) are linked via foreign key.

**Data Model:**
```java
@Entity
@Table(name = "user_accounts")
public class UserAccount {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID gymId;

    @Column(unique = true, nullable = false)
    private String workosUserId; // WorkOS external identity ID

    private String email;
    private String name;
    private String phone;

    @Enumerated(EnumType.STRING)
    private UserRole role; // SUPER_ADMIN, GYM_OWNER, MANAGER, TRAINER, STAFF, MEMBER

    private UUID memberProfileId;  // populated if role = MEMBER
    private UUID trainerProfileId; // populated if role = TRAINER

    private boolean active;
    private Instant lastLoginAt;
    private Instant createdAt;
    private Instant updatedAt;
}
```

**Key Design Decisions:**
- All RBAC checks reference `UserAccount.role`, not individual profile tables
- Audit logs reference `UserAccount.id` as the actor
- A single person can have multiple roles (e.g., a trainer who is also a member) via separate UserAccount records or a role set — **Decision: role set (jsonb) vs. single role TBD**
- WorkOS webhook `user.created` auto-provisions a `UserAccount` record

---

# PART 4: MODULES & FEATURES

---

## MODULE 1: MEMBER LIFECYCLE MANAGEMENT

**Purpose:** Manage the complete lifecycle of gym members — from registration through engagement, renewal, and churn prevention.

### M1.1 Member CRUD Operations (P0)

**What We're Building:**
- Member registration form with validation (name, email, phone, age, gender, membership plan, expiry date, emergency contact, medical info)
- Phone validation (10 digits, India format)
- Profile view, editing, soft delete (archive), and hard delete
- Profile photo upload (5MB limit, auto-resize 500×500). **Security:** MIME type validation (allowlist: JPEG, PNG, WebP only — reject SVG), re-encode image server-side to strip metadata/EXIF and prevent XSS, store in MinIO (S3) with `Content-Disposition: attachment`
- Auto-assign to `gym_id` (multi-tenant scoping via PostgreSQL Row-Level Security)
- Prevent duplicate email/phone within the same gym
- Audit logging for each operation
- QR code token generation for check-in

**Data Model:**
```java
// Member Entity (JPA)
@Entity
@Table(name = "members")
public class Member {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID gymId;

    @Version
    private Long version; // Optimistic locking for concurrent updates

    private String name;
    private String email;
    private String phone;
    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    private Gender gender; // MALE, FEMALE, OTHER

    private UUID membershipPlanId; // ID reference (not @ManyToOne) — keeps module boundaries clean for microservice extraction

    @Enumerated(EnumType.STRING)
    private MembershipStatus membershipStatus; // ACTIVE, EXPIRED, PAUSED, SUSPENDED, CANCELLED

    private LocalDate joinDate;
    private LocalDate expiryDate;
    private Double churnRiskScore;
    private Instant lastVisitDate;
    private String emergencyContactName;
    private String emergencyContactPhone;
    private String medicalConditions;
    private String profilePhotoUrl;
    private String qrCodeSecret; // HMAC secret for generating rotating signed QR tokens (5-min TTL)
    private boolean waiverSigned;
    private String waiverUrl;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<String> tags;

    private Instant createdAt;
    private Instant updatedAt;
    private Instant deletedAt; // soft delete
}
```

**User Stories:**
1. As a gym manager, I can register a new member with validated details so that the member record is accurate.
2. As a gym manager, I can edit or archive a member so that records stay current.
3. As a staff member, I can search members by phone/email so that I can quickly find records at the front desk.

**Acceptance Criteria:**
- [ ] All required fields validated on submit
- [ ] Duplicate email/phone prevented within same gym with clear error message
- [ ] Profile photo uploads and auto-resizes to 500×500
- [ ] Soft delete archives member; hard delete removes permanently (Manager+ only)
- [ ] Every CRUD operation logged in audit trail
- [ ] QR code token auto-generated on member creation
- [ ] Performance: < 500ms for create/update operations

---

### M1.2 Bulk Member Import (P0)

**What We're Building:**
- CSV/XLSX file upload interface
- Template download with required columns: NAME, EMAIL, PHONE, AGE, GENDER, MEMBERSHIP_PLAN, EXPIRY_DATE
- Row-level validation (phone format, email, enums, date)
- **CSV injection protection:** Sanitize cells starting with `=`, `+`, `-`, `@`, `\t`, `\r` by prepending single quote — applies to both import preview and all CSV/XLSX exports
- Deduplication check against existing records within the gym
- Preview before import with error highlights
- Background processing via async job (max 5,000 members per import)
- Import report: success/skip/fail counts
- Failed rows can be exported and retried
- Import history with rollback capability
- Email notification on completion
- Data migration support from other platforms (CSV mapping wizard)

**Acceptance Criteria:**
- [ ] CSV and XLSX formats supported
- [ ] Row-level validation with clear error messages per row
- [ ] Duplicate records skipped (not failed)
- [ ] Transaction rollback on fatal errors
- [ ] Background processing for large imports (Spring @Async)
- [ ] Import report available after completion
- [ ] Downloadable error report for failed rows

---

### M1.3 Member Search & Filtering (P0)

**What We're Building:**
- Real-time search as you type (< 200ms response via PostgreSQL full-text search with tsvector + GIN index)
- Full-text search across name, email, phone, member_id
- Advanced filters: Status, Membership Plan, Join Date Range, Expiry Date Range, Gender, PT Package, Last Visit, Churn Risk Score, Engagement Level, Custom Tags
- Saved filter presets per user
- Sorting: name, join date, expiry date, churn risk, last visit
- Cursor-based pagination (keyset, limit 20–100)
- Quick actions from results (send SMS, export, status change)
- Bulk actions: Send SMS/Email/WhatsApp, Export CSV, Status change, Tag members
- Export results to CSV

---

### M1.4 Membership Status Management (P0)

**What We're Building:**
- Status definitions: `ACTIVE`, `EXPIRED`, `PAUSED`, `SUSPENDED`, `CANCELLED`
- Valid transitions:
  - ACTIVE → EXPIRED / PAUSED / SUSPENDED / CANCELLED
  - EXPIRED → ACTIVE (renewal)
  - PAUSED → ACTIVE (resume)
  - SUSPENDED → ACTIVE (reinstate)
- Automatic status updates based on expiry dates (Spring Scheduler cron job, runs hourly)
- Manual override with required reason
- Status history log with timestamps and changed-by user
- Bulk status update capability
- Multi-channel notifications on status change (SMS + Email + WhatsApp)
- Membership freeze/pause with configurable max days and optional fee

---

### M1.5 Member Check-in / Check-out (P0)

**What We're Building:**
- Multiple check-in methods:
  - **QR code scan** (primary — member shows QR from PWA, staff scans)
  - **Phone number lookup** (manual fallback — staff enters phone at front desk)
  - **Member ID card / RFID** (optional hardware integration, future)
- Check-out logging (optional or auto-timeout after 4 hours)
- Visit duration tracking
- Check-in history view (member and gym-wide)
- Real-time gym occupancy counter (Redis counter + WebSocket STOMP push to dashboard)
- Daily/weekly attendance reports
- Offline check-in fallback (PWA service worker caches member status, syncs when online)

**Acceptance Criteria:**
- [ ] QR code check-in completes in < 2 seconds
- [ ] Phone lookup returns result in < 500ms
- [ ] Occupancy counter updates on dashboard within 2 seconds via WebSocket
- [ ] Offline mode allows check-in with cached member data, sync on reconnect
- [ ] Check-in denied for EXPIRED/PAUSED/SUSPENDED members with clear reason displayed

---

### M1.6 Access Control Enforcement (P0)

**What We're Building:**
- Real-time membership validation on check-in (< 500ms decision)
- Access rules:
  - ACTIVE → Access GRANTED
  - EXPIRED / PAUSED / SUSPENDED / CANCELLED → Access DENIED
  - Outstanding balance → Conditional (configurable per gym)
  - Blacklisted → Access DENIED
- Denial reason displayed on check-in screen
- Staff override capability (requires reason logging + Manager approval for audit)
- All access attempts logged with timestamp, method, decision, staff_id
- Smart door lock integration (optional: HID, ZKTeco via REST API)
- Alerting for security-relevant denials (repeated denied access)

---

### M1.7 Expiry Notifications (P0)

**What We're Building:**
- Automated multi-channel delivery (SMS, Email, WhatsApp, Push):
  - 30 days before → Email (early reminder)
  - 14 days before → Email + SMS
  - 7 days before → Email + SMS + WhatsApp (urgency)
  - 3 days before → SMS + WhatsApp (final reminder)
  - 0 days (expiry day) → SMS notification
  - 7 days after → SMS + WhatsApp win-back offer
- Customizable notification templates per gym
- Notification history tracking per member
- Opt-out management (per channel)
- Renewal link pre-fills member details
- RBI e-mandate: Pre-debit notification 24 hours before auto-renewal charge

---

### M1.8 Self-Service Member Portal — PWA (P0)

**What We're Building:**
- Progressive Web App (installable on mobile home screen)
- Member login via phone OTP or email magic link (WorkOS)
- Features accessible to members:
  - View/update profile information
  - View membership status, plan details, expiry date
  - View check-in history and visit streak
  - View and download invoices (PDF)
  - Update payment method (links to Razorpay saved instruments)
  - Book/cancel/reschedule PT sessions
  - View trainer profiles and availability
  - Show QR code for check-in
  - View points, badges, leaderboard (Phase 2)
  - Submit feedback/complaints
- Push notifications via service worker
- Offline support for profile view and QR code display

**Acceptance Criteria:**
- [ ] PWA scores 90+ on Lighthouse
- [ ] Installable on iOS and Android via browser prompt
- [ ] QR code displays even when offline (cached)
- [ ] Invoice download as PDF
- [ ] Push notification permission request on first login

---

### M1.9 Digital Waivers & Contracts (P1)

**What We're Building:**
- Digital waiver/liability form management
- Template creation by gym owner (rich text editor)
- E-signature capture (touch/mouse signature pad)
- Required before first check-in (configurable per gym)
- Auto-send waiver via email/WhatsApp on member registration
- Signed waiver stored as PDF in MinIO (S3-compatible storage)
- Waiver version tracking (new version requires re-signing)
- Minor consent: Under-18 members require guardian signature
- Bulk waiver status view (signed/unsigned)

---

### M1.10 Churn Risk Scoring (P1 — Phase 2)

**What We're Building:**
- Rule-based churn risk score calculated daily (Spring Scheduler)
- Formula: `score = (daysSinceLastVisit / membershipDurationDays) × 0.4 + (1 - avgWeeklyVisits / historicalAvg) × 0.3 + (1 - engagementScore) × 0.3`
- Risk levels:
  - **HIGH (> 0.7)** → Auto-trigger "We miss you!" message + credit offer
  - **MEDIUM (0.4–0.7)** → Personalized challenge invitation
  - **LOW (< 0.4)** → Upsell premium tier
- Auto-flag high-risk members on dashboard
- Bulk actions on at-risk cohorts (SMS, email, WhatsApp campaigns)
- Track intervention effectiveness (did the member return?)

---

### M1.11–M1.16 Enhanced Member Features (Phase 2)

- **M1.11 Workout Logging** (P1) — Log exercises, sets, reps, weights. Exercise library with categories
- **M1.12 Progress Photos** (P1) — Before/after photo comparison with date stamps
- **M1.13 Body Measurements** (P1) — Track weight, body fat %, chest, waist, arms, thighs over time with charts
- **M1.14 Member Feedback** (P1) — Post-visit feedback forms, complaint management, satisfaction tracking
- **M1.15 Family / Group Accounts** (P1) — Link family members under a single billing account, shared membership discounts, family dashboard
- **M1.16 Online Signup from Website** (P1) — Embeddable signup widget for gym website, plan selection, payment, auto-provisioning

---

## MODULE 2: TRAINER & STAFF MANAGEMENT

**Purpose:** Manage personal trainers and gym staff — profiles, certifications, commissions, scheduling, performance tracking, and payroll basics.

### M2.1 Trainer Profiles (P0)

**What We're Building:**
- Trainer registration form (name, email, phone, specializations, certifications, experience, languages)
- Document upload for certifications (PDF/image, stored in MinIO (S3-compatible storage))
- Bank account / UPI details for settlements (encrypted in DB, decrypted only for payout)
- PAN number for tax compliance
- Trainer public profile (visible to members for booking via PWA)
- Profile photo upload

**Data Model:**
```java
@Entity
@Table(name = "trainers")
public class Trainer {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID gymId;

    private String name;
    private String email;
    private String phone;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<String> specializations; // STRENGTH, CARDIO, CROSSFIT, YOGA, PILATES, BOXING

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<Certification> certifications; // {name, documentUrl, verified}

    private Integer experienceYears;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<String> languages;

    private String bankAccountEncrypted; // AES-256 encrypted JSON {accountNumber, ifscCode, accountName}
    private String upiId;
    private String panNumber;
    private UUID commissionRateId;

    @Enumerated(EnumType.STRING)
    private TrainerStatus status; // PENDING_VERIFICATION, ACTIVE, ON_LEAVE, INACTIVE, SUSPENDED

    @Enumerated(EnumType.STRING)
    private VerificationStatus verificationStatus; // PENDING, VERIFIED, REJECTED

    private boolean onboardingCompleted;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Boolean> onboardingChecklist;

    private String profilePhotoUrl;
    private Instant createdAt;
    private Instant updatedAt;
}
```

---

### M2.2 Trainer Onboarding Workflow (P1)

**Onboarding Checklist:**
1. Personal details completed
2. Profile photo uploaded
3. At least one certification uploaded
4. Bank details / UPI provided
5. Contract/agreement signed (digital signature)
6. Admin verification completed

- Document verification queue for admin/manager
- Approval → Status set to ACTIVE + Welcome email/WhatsApp with login credentials
- Rejection → Reason communicated, can re-submit documents
- Trainer cannot conduct sessions until status = ACTIVE

---

### M2.3 Commission Configuration (P0)

**Configuration Levels (priority order):**
1. **Gym Default:** e.g., 50% gym / 50% trainer (configurable per gym)
2. **Trainer Override:** e.g., Up to 65% for senior trainers
3. **Plan Override:** e.g., 55/45 for premium PT packages

**Data Model:**
```java
@Entity
@Table(name = "commission_rates")
public class CommissionRate {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID gymId;

    private UUID trainerId; // null = gym default
    private UUID membershipPlanId; // null = applies to all plans

    @Column(nullable = false)
    private BigDecimal adminPercentage;

    @Column(nullable = false)
    private BigDecimal trainerPercentage;

    private BigDecimal gstRate;        // 18%
    private BigDecimal tdsPercentage;  // 10%
    private BigDecimal tcsPercentage;  // 1%
    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;
    private Instant createdAt;
}
```

- Admin % + Trainer % must equal 100% (validated)
- Changes apply to future sessions only (no retroactive changes)
- Audit log of all commission changes
- Trainer notified via WhatsApp/email on rate changes

**Commission Calculation Engine (Corrected):**
```
gross_amount     = session_price
admin_share      = gross_amount × (admin_percentage / 100)
trainer_share    = gross_amount × (trainer_percentage / 100)
gst_on_service   = gross_amount × 0.18  (GST charged to member on full service)
tds_withholding  = trainer_share × 0.10  (if trainer turnover > ₹30L or not GST registered)
tcs_withholding  = trainer_share × 0.01  (if annual payment to trainer > ₹5L)
net_to_trainer   = trainer_share - tds_withholding - tcs_withholding
net_to_gym       = admin_share
```

**Example:** Member pays ₹1,180 (₹1,000 + 18% GST)
- Admin share: ₹500 (50% of ₹1,000)
- Trainer share: ₹500 (50% of ₹1,000)
- GST (₹180): Remitted to government by gym
- TDS on trainer: ₹50 (10% of ₹500)
- Net to trainer: ₹450
- Net to gym: ₹500 (before operating costs)

---

### M2.4 Trainer Status Management (P0)

- Statuses: `PENDING_VERIFICATION`, `ACTIVE`, `ON_LEAVE`, `INACTIVE`, `SUSPENDED`
- Leave/vacation tracking with date ranges and type (sick, personal, vacation)
- Automatic status updates based on leave dates (Spring Scheduler)
- Status visible on trainer list, profile, and scheduling calendar

---

### M2.5 Basic Earnings View (P1)

- Earnings dashboard for trainers:
  - Pending → Verified (Awaiting Payout) → Settled
- Session-wise breakdown with commission details
- Monthly and lifetime totals
- Payout history with settlement dates and references
- Real-time earnings update after session completion
- Filter by date range
- Export to PDF/Excel

---

### M2.6 Staff Scheduling (P1 — Phase 2)

- Shift management (morning / evening / full-day / custom)
- Staff coverage calendar (visual grid view)
- Shift swap requests between staff (with manager approval)
- Overtime tracking
- Conflict detection (double-booking staff)

---

### M2.7 Staff Time Clock (P2 — Phase 2)

- Clock in/out for all staff and trainers
- Hours worked tracking per day/week/month
- Late arrival and early departure flagging
- Overtime calculation based on configured rules
- Exportable timesheet for payroll processing

---

### M2.8–M2.12 Enhanced Trainer Features (Phase 2)

- **M2.8 Daily Scorecard** (P0) — Sessions scheduled vs. completed, satisfaction rating, earnings for the day
- **M2.9 Trainer Leaderboard** (P0) — Top trainers by earnings, ratings, sessions completed
- **M2.10 Performance Badges** (P1) — "Top Performer", "Consistency Star", "Most Sessions", "5-Star Rated"
- **M2.11 Member Ratings** (P0) — Post-session satisfaction ratings (1–5 stars) with categories: Punctuality, Quality, Communication, Motivation
- **M2.12 Trainer-Member Chat** (P1) — Direct messaging between trainers and assigned members (in-app)

---

## MODULE 3: BOOKING & SCHEDULING

**Purpose:** Enable members to book personal training sessions, group classes, and facility resources. Manage trainer availability and enforce cancellation policies.

### M3.1 PT Session Booking (P0)

**What We're Building:**
- Booking interface for members (PWA) and staff (admin dashboard)
- Trainer availability calendar view (next 14 days)
- Slot selection and confirmation
- Prevent double-booking (trainer + time validation, pessimistic locking)
- Requires 2 hours advance notice (configurable)
- Confirmation via SMS + Email + WhatsApp to both parties (within 30 seconds)
- Email includes calendar invite (.ics attachment)
- WhatsApp includes quick-reply buttons (Confirm / Cancel)
- Booking reference number generated (format: `BK-{GYM_CODE}-{YYYYMMDD}-{NNNNN}`)

**Data Model:**
```java
@Entity
@Table(name = "bookings")
public class Booking {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID gymId;

    @Version
    private Long version; // Optimistic locking for concurrent booking updates

    private UUID memberId;
    private UUID trainerId;
    private LocalDate bookingDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer durationMinutes;

    @Enumerated(EnumType.STRING)
    private BookingStatus status; // PENDING, CONFIRMED, COMPLETED, CANCELLED, NO_SHOW

    private BigDecimal sessionPrice;

    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus; // UNPAID, PAID, REFUNDED, PARTIALLY_REFUNDED

    private UUID paymentId;
    private String bookingReference;
    private String cancellationReason;
    private UUID cancelledBy;
    private Instant cancelledAt;

    // Member confirmation of session completion
    private Boolean memberConfirmed;
    private Instant memberConfirmedAt;

    private Instant createdAt;
    private Instant updatedAt;
}
```

---

### M3.2 Trainer Availability (P0)

- Weekly recurring schedule setup (Mon–Sun with time slots per day)
- One-off availability exceptions (type: AVAILABLE or UNAVAILABLE)
- Blocked times for personal appointments
- Minimum slot duration: 30 minutes (configurable)
- Changes apply to future bookings only
- Leave dates visible on scheduling calendar
- Trainer can manage own availability via mobile/PWA

---

### M3.3 Booking Confirmation (P0)

- SMS + Email + WhatsApp confirmation within 30 seconds of booking
- Email includes .ics calendar invite attachment
- WhatsApp rich message with booking details + action buttons
- Booking reference number
- Content: full session details, cancellation policy, gym address/contact
- Retry failed notifications up to 3 times (exponential backoff)

---

### M3.4 Booking Cancellation (P1)

**Cancellation Policy (configurable per gym):**
- \> 24 hours: No penalty, full refund/credit
- 12–24 hours: 50% penalty
- < 12 hours: 100% penalty (no refund)
- No-show: 100% penalty + flag on record

- Penalty amount shown before confirmation
- Cancellation reason required
- Both parties notified via all channels
- Freed slot becomes available immediately
- Refund processed per refund workflow (M4.10)

---

### M3.5 Booking Reschedule (P1)

- New slot selection from available alternatives
- Both parties notified of the new time
- Original slot freed up
- Same cancellation policy applies if within penalty window
- Maximum 2 reschedules per booking (configurable)

---

### M3.6 No-Show Handling (P1)

- Mark as no-show by staff (manual, within 1 hour after scheduled start)
- Can be marked up to 1 hour after scheduled start
- Member no-show: Full penalty applied, member notified
- Trainer no-show: Full refund to member, trainer flagged, manager alerted
- Track no-show history per member and trainer
- Auto-flag members/trainers with 3+ no-shows in 30 days

---

### M3.7 Member Session Confirmation (P1)

**Lightweight anti-fraud measure (replaces AI verification):**
- After a booked session's end time, member receives push notification + WhatsApp: "Did your session with {trainer_name} happen?"
- Member taps: ✅ Yes / ❌ No / ⏭️ Skip
- **Yes** → Session marked COMPLETED, commission processed
- **No** → Session flagged for manager review, payment held
- **Skip / No response in 24 hours** → Auto-mark as COMPLETED (configurable: auto-complete or auto-flag)
- Manager can override either direction with reason
- Audit trail of all confirmations and overrides

---

### M3.8–M3.14 Enhanced Booking Features (Phase 2)

- **M3.8 Group Class Scheduling** (P0) — Create recurring group fitness classes (Yoga, HIIT, Zumba) with capacity limits, instructor assignment, room assignment
- **M3.9 Class Booking** (P0) — Members book spots in group classes via PWA, real-time spot counter
- **M3.10 Waitlist Management** (P1) — Auto-notify via WhatsApp/push when spot opens up, configurable waitlist size
- **M3.11 Recurring Bookings** (P1) — Book same trainer/time weekly, auto-create future bookings
- **M3.12 Facility / Room Scheduling** (P1) — Reserve rooms, equipment, courts. Visual studio layout (Phase 3)
- **M3.13 Events & Workshops** (P1) — One-time events with registration, capacity, pricing
- **M3.14 Google / Outlook Calendar Sync** (P1) — Bidirectional sync of bookings to personal calendar via CalDAV/Google Calendar API

---

## MODULE 4: BILLING & PAYMENTS

**Purpose:** Handle all financial transactions — membership payments, PT sessions, commission splits, GST invoicing, refunds, and settlements.

### M4.1 Razorpay Integration (P0)

- OAuth 2.0 connection flow for Razorpay account linking (per gym)
- API key management (AES-256 encrypted, stored in HashiCorp Vault)
- Webhook handling with HMAC-SHA256 signature verification
  - Events: `payment.authorized`, `payment.captured`, `payment.failed`, `refund.processed`, `transfer.completed`, `transfer.failed`
  - **Replay prevention:** Verify `X-Razorpay-Signature` + check event timestamp freshness (reject events > 5 minutes old) + store processed `event_id` in dedup table to prevent reprocessing
- Webhook events published to Apache Kafka for reliable processing
- Connection status visible in gym settings
- Graceful handling of expired tokens (auto-refresh)
- Sandbox mode for testing

---

### M4.2 Membership Plans (P0)

**What We're Building:**
- Plan creation interface (name, description, price, duration, benefits)
- Billing cycles: `MONTHLY`, `QUARTERLY`, `HALF_YEARLY`, `YEARLY`, `CUSTOM`
- Benefits/features list per plan (jsonb)
- Plan visibility toggle (active/hidden)
- Plan comparison view for members (PWA)
- Promotional pricing with start/end dates
- Optional setup fee
- Reorder plans for display priority
- Archive plans (cannot delete if members enrolled)
- Freeze/pause policy per plan (max freeze days, freeze fee)

**Data Model:**
```java
@Entity
@Table(name = "membership_plans")
public class MembershipPlan {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID gymId;

    private String name;
    private String description;

    @Enumerated(EnumType.STRING)
    private BillingCycle billingCycle; // MONTHLY, QUARTERLY, HALF_YEARLY, YEARLY, CUSTOM

    private BigDecimal price;
    private BigDecimal setupFee;
    private BigDecimal taxRate; // 18% GST
    private Integer durationDays;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<String> benefits;

    private boolean isActive;
    private Integer displayOrder;
    private BigDecimal promoPrice;
    private LocalDate promoStartDate;
    private LocalDate promoEndDate;
    private Integer maxFreezeDays;
    private BigDecimal freezeFeePerDay;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

---

### M4.3 Payment Collection (P0)

- Payment checkout flow (web + PWA)
- Supported methods: Cards, UPI, Net Banking, Wallets, EMI, Cash, Bank Transfer
- Promo code application with validation
- Final amount with GST breakdown displayed before payment
- Receipt/invoice generation (PDF, auto-emailed)
- Recurring payments (subscriptions) via Razorpay auto-debit mandates
- RBI e-mandate compliance: explicit consent capture + pre-debit notification 24 hours before charge
- Idempotent payment handling (Idempotency-Key header, prevent duplicate charges)

**Data Model:**
```java
@Entity
@Table(name = "payments")
public class Payment {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID gymId;

    private UUID memberId;
    private UUID invoiceId;
    private BigDecimal amount;
    private String currency; // INR, USD, etc.
    private BigDecimal taxAmount;

    @Enumerated(EnumType.STRING)
    private PaymentMethod paymentMethod; // CARD, UPI, NETBANKING, WALLET, EMI, CASH, BANK_TRANSFER

    @Enumerated(EnumType.STRING)
    private PaymentGateway paymentGateway; // RAZORPAY, STRIPE, OFFLINE

    private String gatewayPaymentId;
    private String gatewayOrderId;
    private String idempotencyKey;

    @Enumerated(EnumType.STRING)
    private PaymentStatus status; // INITIATED, PENDING, SUCCESS, FAILED, REFUNDED, PARTIALLY_REFUNDED

    private String failureReason;
    private Integer retryCount;
    private Instant nextRetryAt;
    private UUID recordedByStaffId; // for offline payments
    private String referenceNumber; // for offline payments
    private boolean reconciled; // for offline, verified by manager

    private Instant createdAt;
    private Instant updatedAt;
}
```

---

### M4.4 Commission Splits (P0)

**What We're Building:**
- Razorpay Route integration for automatic payment splitting
- Split triggered after payment capture (via Kafka event)
- Trainer must have linked Razorpay account (verified during onboarding)
- Failed split retry with exponential backoff + manager notification
- Settlement tracking: `PENDING` → `PROCESSED` → `SETTLED` | `FAILED`
- Trainer receives settlement next business day (T+1)
- Commission clawback handling for refunds (deduct from next payout)

---

### M4.5 GST Invoicing (P0)

- GSTR-1 compliant invoice generation
- Invoice numbering: `{GYM_CODE}/{FY}/NNNNN` (sequential, gap-free). **Concurrency strategy:** Per-gym counter table with `SELECT ... FOR UPDATE` row lock per fiscal year. Guarantees gap-free numbering under concurrent requests without application-level locking.
- GST breakup: CGST + SGST (intra-state) or IGST (inter-state), determined by gym and member addresses
- HSN/SAC code: 999723 (gym/fitness services)
- PDF invoice auto-emailed + WhatsApp on payment
- B2B invoice option with customer GSTIN
- B2C invoices with optional GSTIN
- Monthly GSTR-1 export for GST portal upload
- Credit notes for refunds

**Data Model:**
```java
@Entity
@Table(name = "invoices")
public class Invoice {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID gymId;

    private UUID memberId;

    @Column(unique = true, nullable = false)
    private String invoiceNumber; // {GYM_CODE}/{FY}/NNNNN

    private LocalDate invoiceDate;
    private LocalDate dueDate;
    private BigDecimal subtotal;
    private BigDecimal taxAmount;
    private BigDecimal totalAmount;
    private BigDecimal cgstAmount;
    private BigDecimal sgstAmount;
    private BigDecimal igstAmount;
    private String hsnCode; // 999723

    @Enumerated(EnumType.STRING)
    private InvoiceStatus status; // DRAFT, SENT, PAID, OVERDUE, CANCELLED, CREDIT_NOTE

    private UUID paymentId;
    private String pdfUrl; // MinIO S3 URL (portable to any S3-compatible storage)
    private String customerGstin;
    private Instant createdAt;
}

@Entity
@Table(name = "invoice_line_items")
public class InvoiceLineItem {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID invoiceId;
    private UUID gymId; // Required for RLS multi-tenant isolation
    private String description;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal taxRate;
    private BigDecimal taxAmount;
    private BigDecimal lineTotal;

    @Enumerated(EnumType.STRING)
    private ItemType itemType; // MEMBERSHIP, PT_SESSION, PRODUCT, CLASS_PACK, OTHER
}
```

---

### M4.6 Payment Status Tracking (P0)

- Payment states: `INITIATED` → `PENDING` → `SUCCESS` | `FAILED` → `REFUNDED` | `PARTIALLY_REFUNDED`
- Real-time webhook status updates (via Kafka + WebSocket)
- Payment history with filters (date range, status, member, method, amount range)
- Failed payment notifications to member (SMS + WhatsApp)

---

### M4.7 Failed Payment Retry / Dunning (P1)

**Retry Schedule (configurable per gym):**
1. Attempt 1: Immediately on failure
2. Attempt 2: +24 hours + SMS notification
3. Attempt 3: +48 hours + Email + WhatsApp notification
4. Attempt 4: +72 hours + Suspension warning (all channels)
5. After all retries: +96 hours → Auto-suspend membership

- Configurable retry schedule and max attempts
- Member notified at each step with payment link
- Manager dashboard shows all failed payment members
- Dunning emails with personalized messaging

---

### M4.8 Cash / Offline Payment Entry (P0)

- Manual entry form for Cash, Bank Transfer, Cheque
- Reference number entry (mandatory for non-cash)
- Staff attribution (who recorded the payment, auto-captured)
- Receipt generation for offline payments (PDF)
- Mark as "reconciled" when verified by manager
- Offline payments appear in settlement reports as separate category
- **Fraud controls:** Sequential receipt numbering (gap detection), daily cash drawer reconciliation report, configurable approval threshold (e.g., cash entries > ₹10K require manager approval), immutable reversal trail (no delete — only void with reason), maker-checker: staff records → manager reconciles

---

### M4.9 Settlement Reports (P1)

- Daily / weekly / monthly settlement reports
- Breakdown: Memberships vs. PT Sessions vs. Products (Phase 2)
- PT splits: Gym share vs. Trainer payouts
- Trainer-wise earnings breakdown
- Pending settlements highlighted
- Export to Excel/PDF
- Reconciliation with Razorpay dashboard data

---

### M4.10 Refund & Dispute Workflow (P0)

**What We're Building:**
- Refund request initiation (by member via PWA, or by manager)
- Approval workflow: Request → Manager Review → Approved/Rejected → Processed
- Refund policy: Max refund window of 30 days from payment date (configurable)
- Partial refund support
- Handle refunds after commission split: clawback from trainer's next payout
- Credit note generation (GST-compliant)
- Razorpay refund API integration
- Refund status tracking: `REQUESTED` → `APPROVED` → `PROCESSED` | `REJECTED`
- Both parties notified at each step
- Dispute tracking with resolution notes

**Data Model:**
```java
@Entity
@Table(name = "refunds")
public class Refund {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID paymentId;
    private UUID gymId;
    private UUID memberId;
    private BigDecimal amount;
    private String reason;

    @Enumerated(EnumType.STRING)
    private RefundStatus status; // REQUESTED, APPROVED, PROCESSED, REJECTED

    private UUID requestedBy;
    private UUID approvedBy;
    private String gatewayRefundId;
    private BigDecimal commissionClawbackAmount;
    private UUID trainerId; // for PT session refunds
    private String rejectionReason;
    private Instant createdAt;
    private Instant processedAt;
}
```

---

### M4.11 Prorated Billing (P1)

- Pro-rate charges when member upgrades/downgrades plan mid-cycle
- Calculate remaining days on current plan → credit toward new plan
- Show prorated amount to member before confirmation
- Handle both upgrade (charge difference) and downgrade (credit or refund)

---

### M4.12 Payment Links (P1)

- Generate shareable payment collection links (unique URL)
- Delivery via WhatsApp, SMS, Email
- Pre-filled with member details and amount
- Expiry time configurable (default 48 hours)
- Track link opens and conversions
- Useful for renewal reminders and balance collection

---

### M4.13 Package / Class Pack Sales (P0 — Phase 2)

- Sell packs of N sessions (e.g., "10 PT Sessions", "20 Group Classes")
- Track remaining sessions per member
- Auto-deduct on booking completion
- Expiry date on packs (configurable)
- Transferable packs (family accounts, Phase 2)
- Pack usage reports

---

### M4.14–M4.17 Enterprise Billing (Phase 3)

- **M4.14 Stripe Integration** (P0) — International payments, Stripe Connect for franchise splits, cards, ACH, SEPA
- **M4.15 Invoice Customization** (P1) — Custom logo, branding, fields, footer text per gym
- **M4.16 Bulk Invoicing** (P1) — Generate invoices for all members at once (month-end batch)
- **M4.17 Chargeback Management** (P1) — Dispute tracking with Razorpay/Stripe, resolution workflow, evidence upload

---

## MODULE 5: NOTIFICATIONS & ENGAGEMENT

**Purpose:** Drive member engagement, reduce churn (target: 30–40% reduction), and keep all users informed through timely multi-channel notifications.

### M5.1 SMS Notifications (P0)

- SMS gateway: MSG91 (primary for India)
- DLT registration for Indian SMS (mandatory compliance) — sender ID, template registration
- Types: Booking Confirmation, Reminders (2hr before session), Payment Success, Expiry Reminders, Win-back
- Delivery status tracking (sent, delivered, failed, DND)
- Rate limiting (max 3 SMS/day per member for non-transactional)
- Opt-out handling (STOP keyword)
- Cost tracking per gym

---

### M5.2 Email Notifications (P0)

- Email service: SendGrid
- HTML email templates with responsive design (MJML-based)
- Calendar invites (.ics attachment) for bookings
- Types: Welcome, Booking Confirmation, Payment Receipt, Expiry Reminder, Invoice, Settlement Summary
- PDF invoice attachment for payment emails
- Unsubscribe link in marketing emails (CAN-SPAM/GDPR compliant)
- Bounce and complaint tracking

---

### M5.3 WhatsApp Notifications (P0)

**WhatsApp Business API integration via MSG91 or Gupshup.**

This is a **P0 channel for India** — WhatsApp has 500M+ users in India and is the primary digital communication channel.

- **Message Types:**
  - Booking confirmation with action buttons (Confirm / Cancel)
  - Payment receipt with invoice link
  - Expiry reminders (30/14/7/3/0/+7 day schedule)
  - Session reminder (2 hours before PT session)
  - Win-back messages for churned members
  - Session confirmation request (post-session: "Did your session happen?")
  - Payment link delivery
- Rich message templates with CTAs (WhatsApp-approved)
- Template registration and approval workflow with WhatsApp
- Opt-in management (DPDPA compliant — explicit consent during registration)
- Delivery status tracking (sent, delivered, read, failed)
- Fallback to SMS if WhatsApp delivery fails

---

### M5.4 In-App Notifications (P0)

- Real-time via Spring WebSocket (STOMP push)
- Notification bell with unread count badge
- Notification types by role:
  - **Manager:** New member registered, payment received, session flagged, trainer no-show, system alerts, expiring memberships
  - **Trainer:** New booking, session completed, earnings settled, member rating received
  - **Member:** Booking confirmed/cancelled, points earned, badge unlocked, streak reminder, payment receipt
- Click to navigate to relevant page
- Persist for 30 days
- Mark-as-read (individual or all)

---

### M5.5 Push Notifications — PWA (P0)

- Web push via service worker (Workbox + FCM)
- Permission request on first PWA login
- Types: Booking reminders, payment receipts, expiry alerts, streak warnings, session confirmations
- User preference controls (opt-in/out per category)
- Scheduled delivery (e.g., morning motivation messages)

---

### M5.6 Notification Templates (P1)

- Template editor with variable support (WYSIWYG for email, plain text for SMS/WhatsApp)
- Variables: `{{member_name}}`, `{{trainer_name}}`, `{{gym_name}}`, `{{date}}`, `{{time}}`, `{{amount}}`, `{{expiry_date}}`, `{{booking_id}}`, `{{payment_link}}`, `{{qr_code_url}}`
- Preview before save (renders with sample data)
- Default templates pre-loaded per gym (with reset option)
- Variable validation (prevent undefined variables)
- Template versioning

**Data Model:**
```java
@Entity
@Table(name = "notifications")
public class Notification {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID gymId;

    private UUID recipientId;

    @Enumerated(EnumType.STRING)
    private RecipientType recipientType; // MEMBER, TRAINER, STAFF

    @Enumerated(EnumType.STRING)
    private NotificationChannel channel; // SMS, EMAIL, WHATSAPP, PUSH, IN_APP

    private UUID templateId;
    private String subject;
    private String body;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, String> variables;

    @Enumerated(EnumType.STRING)
    private NotificationStatus status; // QUEUED, SENT, DELIVERED, FAILED, BOUNCED, READ

    private String externalId; // gateway reference ID
    private Instant sentAt;
    private Instant deliveredAt;
    private Instant failedAt;
    private String failureReason;
    private Instant createdAt;
}
```

---

### M5.7 Points System (P0 — Phase 2)

| Action | Points |
|--------|--------|
| Every workout check-in | 10 pts |
| 5 workouts in a week | 50 bonus pts |
| Group class attendance | 15 pts |
| PT session completed | 25 pts |
| 7-day streak | 100 pts |
| 14-day streak | 200 pts |
| 30-day streak | 500 pts |
| Referral (friend joins) | 200 pts |
| Profile completion | 50 pts |
| First feedback submitted | 25 pts |

- Points awarded immediately after action (event-driven)
- Points history log with reasons and references
- No point expiry (configurable per gym)

**Data Model:**
```java
@Entity
@Table(name = "member_gamification")
public class MemberGamification {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID memberId;
    private UUID gymId; // Required for RLS multi-tenant isolation
    private Integer totalPoints;

    @Enumerated(EnumType.STRING)
    private GamificationTier currentTier; // BRONZE, SILVER, GOLD, PLATINUM

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<String> badgesEarned;

    private Integer currentStreakDays;
    private Integer longestStreakDays;
    private Integer totalWorkouts;
    private LocalDate lastActivityDate;
    private Instant createdAt;
}

@Entity
@Table(name = "points_log")
public class PointsLog {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID memberId;
    private UUID gymId; // Required for RLS multi-tenant isolation
    private Integer pointsEarned;

    @Enumerated(EnumType.STRING)
    private PointsReason reason; // CHECKIN, WORKOUT, STREAK, PT_SESSION, CLASS, CHALLENGE, REFERRAL, PROFILE

    private UUID referenceId;
    private Instant transactionDate;
}
```

---

### M5.8 Badges & Achievements (P0 — Phase 2)

**Tier System:**

| Tier | Points Range | Example Badges |
|------|-------------|----------------|
| 🥉 Bronze | 0–500 | First Workout, Week Warrior, Trainer's Choice, Early Bird |
| 🥈 Silver | 500–1,500 | Consistency Champion, Strength Seeker, Community Star, 30-Day Streak |
| 🥇 Gold | 1,500–5,000 | Transformation Master, Century Club (100 visits), Iron Will |
| 💎 Platinum | 5,000+ | Lifetime Achievement, Hall of Fame, Gym Legend |

- Badges unlock automatically at milestones
- Visual badge display on member profile (PWA)
- Push notification + WhatsApp on badge unlock
- Shareable badge cards (social media)

---

### M5.9 Leaderboards (P0 — Phase 2)

- Weekly, Monthly, All-Time rankings
- Gym-wide leaderboard
- Friend-based leaderboard (social circle)
- Gender-based leaderboard
- Top members by: points, streaks, sessions, check-ins
- Updated hourly (Spring Scheduler)
- Privacy controls (opt-out of public leaderboard)

---

### M5.10 Challenges (P0 — Phase 2)

- System challenges: "30-Day Transformation" (₹500 reward), "Cardio King" (free smoothie), "New Year New Me" (January special)
- Custom challenges created by gym managers
- Friend challenges (private 1v1 or group competitions)
- Progress tracking with visual indicators (progress bars)
- Auto-reward on completion (points, credits, free sessions)
- Leaderboard per challenge

**Data Model:**
```java
@Entity
@Table(name = "challenges")
public class Challenge {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID gymId;
    private String challengeName;

    @Enumerated(EnumType.STRING)
    private ChallengeType challengeType; // SYSTEM, CUSTOM, FRIEND

    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private String targetMetric; // e.g., "check-ins", "hours", "sessions"
    private Integer targetValue;
    private Integer rewardPoints;
    private String rewardDescription;
    private Integer maxParticipants;
    private Instant createdAt;
}
```

---

### M5.11 Streak Tracking (P0 — Phase 2)

- Track consecutive gym visit days
- Smart streak: allows 1 rest day per week without breaking streak (configurable)
- Push notification + WhatsApp warnings when streak at risk ("Don't break your 14-day streak! Visit today 💪")
- Streak milestones with bonus points (7, 14, 30, 60, 90, 180, 365 days)
- Streak recovery: spend points to restore a broken streak (optional, gamification)

---

### M5.12 Rewards Redemption (P1 — Phase 2)

| Points | Reward |
|--------|--------|
| 100 pts | ₹100 gym credit |
| 250 pts | Free PT session |
| 500 pts | 1 month membership extension |
| 1,000 pts | ₹1,000 merchandise credit |
| 1,500 pts | Premium coaching consultation |

- Configurable reward catalog per gym
- Points deducted on redemption
- Redemption history
- Manager approval for high-value redemptions

---

### M5.13 Referral Program (P1 — Phase 2)

- Referral link/code generation per member
- Refer a friend → Both get reward (e.g., 200 points each, or free PT session)
- Track referral chain: who referred whom
- Referral conversion tracking (signed up → paid → retained)
- Configurable rewards and limits (max referrals per month)

---

### M5.14–M5.17 Advanced Engagement (Phase 2–3)

- **M5.14 Social Sharing** (P1) — Share achievements, badges, streaks on WhatsApp, Instagram, Facebook
- **M5.15 Unified Inbox** (P1 — Phase 2) — Centralized message center showing all notifications across channels (SMS + Email + WhatsApp + In-App + Push) with status
- **M5.16 Corporate Wellness Dashboard** (P1 — Phase 3) — Company-level view of employee gym usage
- **M5.17 Corporate Bulk Memberships** (P1 — Phase 3) — Bulk enrollment, company billing, employee engagement reports

---

## MODULE 6: MARKETING & CRM (Phase 2)

**Purpose:** Capture leads, manage the sales pipeline, run promotional campaigns, and convert prospects into paying members. Based on competitive analysis — 5+ competitors (Glofox, Wodify, GymMaster, WellnessLiving, Mindbody) offer CRM functionality.

### M6.1 Lead Capture (P0 — Phase 2)

- Website lead capture forms (embeddable widget, iframe or JavaScript snippet)
- Walk-in lead entry (staff enters at front desk)
- Lead source tracking: Website, Walk-in, Referral, Social Media, Event, Phone, WhatsApp
- Auto-assign leads to staff based on rules (round-robin or territory)
- Duplicate lead detection

**Data Model:**
```java
@Entity
@Table(name = "leads")
public class Lead {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID gymId;

    private String name;
    private String email;
    private String phone;

    @Enumerated(EnumType.STRING)
    private LeadSource source; // WEBSITE, WALK_IN, REFERRAL, SOCIAL, EVENT, PHONE, WHATSAPP

    @Enumerated(EnumType.STRING)
    private LeadStatus status; // NEW, CONTACTED, TRIAL, NEGOTIATION, WON, LOST

    private UUID assignedToStaffId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<LeadNote> notes;

    private LocalDate followUpDate;
    private UUID convertedMemberId; // populated when lead converts
    private String lostReason;
    private Instant createdAt;
    private Instant updatedAt;
}
```

---

### M6.2 Lead Pipeline / CRM (P0 — Phase 2)

- Visual Kanban pipeline: New → Contacted → Trial → Negotiation → Won / Lost
- Drag-and-drop status changes
- Follow-up reminders (in-app + push)
- Lead activity timeline (calls, emails, visits)
- Conversion rate metrics per source, per staff
- Pipeline value forecasting

---

### M6.3 Trial / Guest Pass Management (P0 — Phase 2)

- Issue day passes or trial memberships (1, 3, 7 day configurable)
- Guest registration (minimal info: name, phone)
- QR code for trial member check-in
- Conversion tracking: trial → paid membership
- Auto-follow-up after trial expiry (WhatsApp + SMS)
- Trial member access restrictions (configurable: which areas, which classes)

---

### M6.4 Marketing Automation (P1 — Phase 2)

- Drip email/WhatsApp campaigns (triggered sequences)
- Triggers: Lead created, trial started, trial expired, membership expired, birthday, no visit for 14 days
- Audience segmentation: by plan, status, join date, visit frequency, churn risk, tags
- Campaign performance tracking: open rate, click rate, conversion rate
- A/B testing for subject lines and content

---

### M6.5 Promotion Management (P1 — Phase 2)

- Create time-limited offers (e.g., "Summer Sale: 30% off Annual Plan")
- Promo code generation (single-use or multi-use)
- Discount types: percentage, flat amount, free sessions
- Applicable to: specific plans, new members only, renewals, referrals
- Usage limits and expiry dates
- Promotion analytics (revenue generated, codes used)

---

## MODULE 7: OPERATIONS & ANALYTICS

**Purpose:** Centralized dashboard for multi-location gym operations, real-time monitoring, reporting, gym configuration, and onboarding.

### M7.1 Multi-Location Dashboard (P0)

- Location selector dropdown with "All Locations" aggregate view
- Location-specific drill-down
- Side-by-side location comparison (optional)
- Role-based location access (managers see only their gym, owners see all)

---

### M7.2 Live KPI Cards (P0)

**Real-time KPIs (< 2 sec refresh via Spring WebSocket STOMP):**

| KPI | Details |
|-----|---------|
| Active Members | Count + MoM % change (trend arrow) |
| Today's Revenue | Amount + MoM % change |
| Today's Check-ins | Count + vs. same day last week |
| PT Sessions Today | Completed count + vs. yesterday |
| Current Gym Occupancy | Live count (Redis counter) |
| Expiring Memberships | 7-day and 30-day outlook with [Send Reminder] action |
| Pending Renewals | Members due for renewal this week |
| Failed Payments | Count with [View All] link |

- Trend indicators (up/down arrows with % change)
- Click each card to drill down into detail views
- Mobile-responsive card layout
- Auto-refresh via WebSocket STOMP (no polling)

---

### M7.3 Basic Reports (P1)

- Revenue reports (daily/weekly/monthly/custom range)
  - Breakdown by: plan type, payment method, new vs. renewal
- Member reports (new, active, churned, expired, paused per period)
- Trainer reports (sessions completed, earnings, average rating)
- Attendance reports (daily check-ins, peak hours, average visit duration)
- Booking reports (bookings, cancellations, no-shows, utilization rate)

---

### M7.4 Export (P1)

- Export to PDF and Excel (.xlsx)
- Scheduled exports (daily/weekly/monthly email to managers/owners)
- Custom date range selection
- GSTR-1 export format for GST portal

---

### M7.5 Audit Logs (P0)

- Every action logged: user_id, timestamp, IP address, action type, resource type, resource_id, before/after values (jsonb diff)
- Searchable and filterable (by user, action, resource, date range)
- Retention: 1 year minimum (configurable)
- Compliance-ready format
- Export capability (CSV/Excel)
- Sensitive fields masked in log display (bank details, PAN)

---

### M7.6 Gym Settings (P0)

- Gym profile: name, slug, address, city, state, pincode, country, phone, email, website
- Business details: GSTIN, PAN, business type
- Timezone and operating hours (per day of week)
- Default commission rates
- Notification preferences (which channels enabled, quiet hours)
- Branding: logo upload, primary/secondary colors
- Cancellation policy configuration
- Freeze/pause policy configuration
- Check-in method configuration (QR, phone, RFID)
- Auto-renewal settings
- Payment gateway connection status

**Data Model:**
```java
@Entity
@Table(name = "gyms")
public class Gym {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(unique = true, nullable = false)
    private String slug;

    private String name;
    private String address;
    private String city;
    private String state;
    private String pincode;
    private String country;
    private String timezone;
    private String phone;
    private String email;
    private String website;
    private String gstin;
    private String pan;
    private String businessType;
    private String logoUrl;
    private String primaryColor;
    private String secondaryColor;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, BusinessHours> businessHours; // day -> {open, close}

    private BigDecimal defaultCommissionAdminPct;
    private BigDecimal defaultCommissionTrainerPct;

    @Enumerated(EnumType.STRING)
    private SubscriptionPlan subscriptionPlan; // STARTER, GROWTH, PRO, ENTERPRISE

    @Enumerated(EnumType.STRING)
    private SubscriptionStatus subscriptionStatus; // ACTIVE, TRIAL, EXPIRED, CANCELLED

    private boolean onboardingCompleted;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Boolean> onboardingChecklist;

    private UUID ownerId;
    private Instant createdAt;
    private Instant updatedAt;
    private Instant deletedAt;
}
```

---

### M7.7 Gym Onboarding Wizard (P0)

**Target: Operational in < 30 minutes.**

**Step-by-step guided setup:**
1. **Create Gym Profile** — Name, address, timezone, logo
2. **Configure Business** — GSTIN, PAN, business hours, commission rates
3. **Set Up Plans** — Create at least one membership plan with pricing
4. **Connect Payments** — Razorpay OAuth connect (or enable cash-only mode)
5. **Import Members** — CSV import or manual entry (skip option for new gyms)
6. **Invite Staff** — Send email invitations to managers/trainers
7. **Go Live** — Checklist review, enable check-in, start accepting payments

- Progress bar with step completion tracking
- Can skip optional steps and return later
- Contextual help tooltips at each step
- Video tutorial links for complex steps
- "Quick Setup" mode (minimal required fields) vs. "Complete Setup"

---

### M7.8–M7.18 Enhanced Analytics (Phase 2–3)

- **M7.8 Advanced Charts** (P0 — Phase 2) — Revenue trends (line), member acquisition funnel (funnel), session analytics (heatmap), peak hours (bar)
- **M7.9 Custom Reports** (P1 — Phase 2) — Drag-and-drop report builder with saved queries
- **M7.10 Scheduled Reports** (P1 — Phase 2) — Auto-email reports on configurable schedule
- **M7.11 Churn Dashboard** (P0 — Phase 2) — At-risk member cohorts, intervention tracking, churn rate trends
- **M7.12 Trainer Performance Dashboard** (P0 — Phase 2) — Rankings, satisfaction scores, session efficiency, earnings trends
- **M7.13 Multi-Currency Support** (P0 — Phase 3)
- **M7.14 Regional Tax Compliance** (P0 — Phase 3) — Multi-state GST, international tax
- **M7.15 Franchise Royalty Tracking** (P1 — Phase 3) — Revenue sharing between franchisor and franchisee
- **M7.16 Advanced RBAC** (P0 — Phase 3) — Custom roles, fine-grained resource-level permissions
- **M7.17 Audit & Compliance Reports** (P0 — Phase 3) — SOC 2 evidence, data access logs
- **M7.18 SLA Dashboard** (P1 — Phase 3) — Uptime, response time, incident tracking

---

## MODULE 8: POS & RETAIL (Phase 2)

**Purpose:** Sell supplements, merchandise, beverages, and other retail products. Based on competitive analysis — 4+ competitors (GymMaster, EZFacility, WellnessLiving, Wodify) offer POS.

### M8.1 Point of Sale (P0 — Phase 2)

- Product catalog management (name, SKU, price, category, image, tax rate)
- Quick sale interface (optimized for speed, large touch targets)
- Barcode scanning (optional, via device camera)
- Multiple payment methods (cash, card, UPI via Razorpay)
- Sale receipt generation (PDF, email, WhatsApp)
- Apply member discount (plan-based)
- Daily POS report (sales, cash collected, top products)
- Returns/exchanges with reason tracking

---

### M8.2 Inventory Management (P1 — Phase 2)

- Stock levels per product
- Low stock alerts (configurable threshold per product)
- Stock adjustments with reason (damaged, lost, restocked)
- Reorder notifications (email to manager when below threshold)
- Stock history / audit trail
- Basic supplier tracking (name, contact)

---

## MODULE 9: DIGITAL CONTENT & ONLINE TRAINING (Phase 3)

**Purpose:** Enable trainers to deliver workout programs and educational content digitally. Based on competitive analysis — Trainerize, Exercise.com, FitBudd, WellnessLiving all offer this.

### M9.1 Workout Program Builder (P0 — Phase 3)

- Trainers create structured workout programs
- Exercise library with name, description, muscle group, instruction text, demo image/GIF
- Pre-built exercise database (100+ common exercises)
- Program structure: Weeks → Days → Exercises (sets × reps × weight)
- Assign programs to individual members
- Member views program in PWA with progress tracking
- Completion tracking (member marks sets as done)

---

### M9.2 Video Library (P1 — Phase 3)

- Upload workout/instructional videos (MinIO S3 + CDN)
- Categorize by type (cardio, strength, flexibility), difficulty, duration
- Member access via PWA (streaming via Cloudflare CDN)
- Trainer can link videos to exercises in programs
- View count and engagement tracking

---

### M9.3 Virtual / Live Classes (P1 — Phase 3)

- Live class streaming integration (Zoom SDK or custom WebRTC)
- Class scheduling with virtual room links
- Member RSVPs and attendance tracking
- Session recording and replay (on-demand library)
- Hybrid mode: in-person + virtual attendees for same class

---

## PLATFORM FOUNDATION

These cross-cutting features support all modules.

| ID | Feature | Priority | Phase |
|----|---------|----------|-------|
| P1 | Multi-Tenant Architecture (gym_id scoping via PostgreSQL RLS, data isolation) | P0 | 1 |
| P2 | Authentication via WorkOS (OAuth2/OIDC, SSO, session management) | P0 | 1 |
| P3 | Role-Based Access Control (6 roles including Member, permission matrix) | P0 | 1 |
| P4 | Progressive Web App (installable, offline-capable, push notifications) | P0 | 1 |
| P5 | Error Handling & Monitoring (Prometheus + Grafana + Loki, structured logging via OpenTelemetry) | P0 | 1 |
| P6 | Offline Check-in Fallback (PWA service worker, cached member data) | P1 | 1 |
| P7 | White-Label Portal (custom branding, logo, colors per gym) | P0 | 3 |
| P8 | Multi-Language Support (Hindi, Tamil, Telugu, Kannada + English) | P1 | 3 |
| P9 | Public API Access (RESTful, rate-limited, API key auth, developer portal) | P0 | 3 |
| P10 | Webhook Management (outbound event notifications to external systems) | P1 | 3 |
| P11 | SSO/SAML Enterprise Auth (Okta, Microsoft Entra ID via WorkOS) | P0 | 3 |
| P12 | Zapier Integration (no-code automation with 5000+ apps) | P1 | 3 |
| P13 | Native Mobile App (React Native — iOS + Android, branded per gym) | P0 | 3 |

---

# PART 5: PHASED ROADMAP

## Phase 1a: Core Operations MVP (~5–6 months, 12 sprints)

| Attribute | Value |
|-----------|-------|
| **Developer** | Solo developer |
| **Target** | 5–10 beta gyms |
| **Goal** | Revenue-generating product: members, billing, check-in, dashboard |
| **Architecture** | Modular monolith (Spring Boot) |
| **Deployment** | Docker Engine + Docker Compose across local, CI, dev, staging, and production |
| **Features** | ~35 features |
| **Timeline Risk** | HIGH — 35 features is ambitious for solo dev. Scope cuts to Phase 1b recommended if slipping past Month 5. Priority cuts: M1.2 Bulk Import, M4.4 Auto Splits, M7.2 WebSocket→Polling |

**Sprint Breakdown:**

| Sprint | Focus | Deliverables |
|--------|-------|-------------|
| **Sprint 1–2** | Foundation & Auth | Maven multi-module monorepo setup, Spring Boot app with module packages, PostgreSQL schema + Flyway migrations + RLS, WorkOS OAuth2/OIDC integration, RBAC middleware (6 roles), React + Vite project with TanStack Router, basic layout (sidebar, header, auth flow), Dockerfiles + Docker Compose stack for app/support services, Nginx reverse proxy, GitHub Actions CI/CD pipeline |
| **Sprint 3–4** | Member Management | M1.1 Member CRUD + validation, M1.2 Bulk Import (CSV/XLSX), M1.3 Search & Filtering (PG FTS + GIN), M1.4 Status Management + auto-expiry scheduler, M1.5 Check-in/Check-out (QR + phone), M1.6 Access Control, MembershipPlan CRUD, Gym entity + M7.6 Gym Settings |
| **Sprint 5–6** | Billing & Payments | M4.1 Razorpay Integration (OAuth + webhooks + Kafka), M4.3 Payment Collection, M4.4 Commission Splits (Razorpay Route), M4.5 GST Invoicing (PDF gen + email), M4.6 Payment Status Tracking, M4.8 Cash/Offline Entry, Payment + Invoice + InvoiceLineItem entities |
| **Sprint 7–8** | Booking + Trainers + Notifications | M2.1 Trainer Profiles, M2.3 Commission Config, M2.4 Trainer Status, M3.1 PT Session Booking, M3.2 Trainer Availability, M3.3 Booking Confirmation (SMS + Email + WhatsApp), M5.1 SMS (MSG91), M5.2 Email (SendGrid), M5.3 WhatsApp (MSG91/Gupshup), Notification entity |
| **Sprint 9–10** | Dashboard + PWA + Launch | M7.1 Multi-Location Dashboard, M7.2 Live KPI Cards (Redis + WebSocket), M7.5 Audit Logs, M7.7 Gym Onboarding Wizard, M1.7 Expiry Notifications (scheduler), M1.8 Self-Service Member Portal (PWA), M5.4 In-App Notifications, M5.5 Push Notifications (PWA), performance tuning, **Beta launch: 5–10 gyms** |

---

## Phase 1b: Revenue Polish (~2–3 months)

| Attribute | Value |
|-----------|-------|
| **Target** | 20–50 gyms |
| **Goal** | Handle edge cases, add reporting, stabilize billing |

**Features:**
- M4.7 Failed Payment Retry / Dunning
- M4.9 Settlement Reports
- M4.10 Refund & Dispute Workflow
- M4.11 Prorated Billing
- M4.12 Payment Links
- M7.3 Basic Reports (Revenue, Members, Attendance, Bookings)
- M7.4 Export (PDF/Excel + GSTR-1)
- M2.2 Trainer Onboarding Workflow
- M2.5 Basic Earnings View
- M3.4 Booking Cancellation + penalties
- M3.5 Booking Reschedule
- M3.6 No-Show Handling
- M3.7 Member Session Confirmation (post-session confirmation flow)
- M1.9 Digital Waivers & Contracts
- M5.6 Notification Templates
- M4.2 Membership Plans enhancements (freeze policy, promo pricing)
- Bug fixes from beta feedback
- Load testing (k6)
- Security scan (OWASP ZAP)

---

## Phase 2: Engagement + CRM + POS (~4–5 months)

| Attribute | Value |
|-----------|-------|
| **Target** | 100–200 gyms |
| **Revenue** | ₹1.5–2.5 Cr ARR |
| **Key Additions** | Full gamification, CRM/leads, POS, group classes, staff management, churn scoring |

**Features:**
- M5.7–M5.13 Full Gamification (Points, Badges, Leaderboards, Challenges, Streaks, Rewards, Referral)
- M6.1–M6.5 Lead Capture, CRM Pipeline, Trial Passes, Marketing Automation, Promotions
- M8.1–M8.2 POS + Inventory
- M3.8–M3.11 Group Classes, Class Booking, Waitlist, Recurring Bookings
- M3.12–M3.14 Facility Scheduling, Events & Workshops, Calendar Sync
- M1.10 Churn Risk Scoring
- M1.11–M1.16 Workout Logging, Progress Photos, Body Measurements, Feedback, Family Accounts, Online Signup
- M2.6–M2.12 Staff Scheduling, Time Clock, Daily Scorecard, Leaderboard, Badges, Ratings, Trainer Chat
- M4.13 Package / Class Pack Sales
- M5.14–M5.15 Social Sharing, Unified Inbox
- M7.8–M7.12 Advanced Charts, Custom Reports, Scheduled Reports, Churn Dashboard, Trainer Dashboard
- **Begin microservice extraction:** Payment Service → Notification Service (Kafka topics already in place from Phase 1 — extraction is primarily about separating deployment units)

**⚠️ Hiring Dependency:** Phase 2 scope (40+ features + microservice extraction + full Kafka consumer migration) requires at minimum 2–3 additional developers. Solo developer cannot sustain this pace while also supporting Phase 1 customers. Budget for first hire by end of Phase 1b.

**Deployment Note:** All roadmap phases remain Docker-first. Kubernetes is intentionally deferred until after Phase 4, once product scope is stable and operational scale clearly requires container orchestration.

---

## Phase 3: Enterprise & Native App (~4–5 months)

| Attribute | Value |
|-----------|-------|
| **Target** | 300–500 gyms (India + SE Asia) |
| **Revenue** | ₹5–8 Cr ARR |
| **Key Additions** | Multi-currency, white-label, native app, public API, SSO, content platform |

**Features:**
- M4.14 Stripe Integration (international payments)
- Multi-currency support
- M4.15–M4.17 Invoice Customization, Bulk Invoicing, Chargeback Management
- P7 White-Label Portal (custom branding per gym)
- P8 Multi-Language Support (Hindi, Tamil, Telugu, Kannada)
- P9 Public API (RESTful, documented, developer portal)
- P10 Webhook Management (outbound events)
- P11 SSO/SAML Enterprise Auth
- P12 Zapier Integration
- P13 Native Mobile App (React Native — iOS + Android)
- M9.1–M9.3 Workout Program Builder, Video Library, Virtual Classes
- M7.13–M7.18 Multi-Currency, Tax Compliance, Franchise Royalty, Advanced RBAC, Audit Reports, SLA Dashboard
- M5.16–M5.17 Corporate Wellness Dashboard, Corporate Bulk Memberships
- QuickBooks/Tally accounting integration

---

## Phase 4: Marketplace & Wellness (~4–5 months)

| Attribute | Value |
|-----------|-------|
| **Target** | 1,000+ gyms |
| **Revenue** | ₹40–60 Cr ARR |

**Features:**
- Trainer marketplace (members discover trainers across gyms)
- Wearable integrations (Garmin, Apple Watch, Fitbit, Mi Band)
- Wellhub / Gympass / ClassPass marketplace integration
- Nutrition tracking and meal plan suggestions
- Merchandise / ecommerce store
- AI chatbot for member support (FAQ, booking, complaints)
- Heart-rate monitoring integrations (Spivi, AccuroFit)
- Equipment tracking and maintenance scheduling

---

# PART 6: INTEGRATIONS

| Category | Provider | Purpose | Phase |
|----------|----------|---------|-------|
| **Auth** | WorkOS | SSO, SAML, OIDC, RBAC, multi-tenant directory | 1 |
| **Payments (India)** | Razorpay | UPI, cards, net banking, wallets, EMI, Route for splits, mandates | 1 |
| **Email** | SendGrid | Transactional + marketing emails, templates | 1 |
| **SMS** | MSG91 | DLT-compliant SMS for India, delivery tracking | 1 |
| **WhatsApp** | MSG91 / Gupshup (WhatsApp Business API) | Rich notifications, booking confirmations, payment receipts | 1 |
| **Push** | Firebase Cloud Messaging | PWA web push notifications | 1 |
| **Real-time** | Spring WebSocket (STOMP) + Redis pub/sub | Live dashboard updates, occupancy counter. Multi-instance fanout via Redis | 1 |
| **Storage** | MinIO (S3-compatible) | Invoices, photos, waivers, exports. Portable to any S3/Blob provider | 1 |
| **Monitoring** | Prometheus + Grafana + Loki + Tempo | Metrics, dashboards, log aggregation, distributed tracing via OpenTelemetry | 1 |
| **Door Locks** | HID, ZKTeco (REST API) | Smart access control for check-in (optional) | 1 |
| **Accounting** | QuickBooks / Tally | Accounting integration, transaction sync | 3 |
| **Automation** | Zapier | No-code integrations with 5000+ apps | 3 |
| **Calendar** | Google Calendar / Outlook | Bidirectional booking sync | 2 |
| **Payments (Intl)** | Stripe | International payments, Connect for franchise splits | 3 |
| **Video** | Zoom SDK | Virtual/live class streaming | 3 |
| **Marketplace** | Wellhub / Gympass / ClassPass | Aggregator marketplace listings | 4 |
| **Wearables** | Garmin, Apple Watch, Fitbit, Mi Band | Health data sync | 4 |
| **Heart Rate** | Spivi, AccuroFit | Real-time heart-rate display for group classes | 4 |

---

# PART 7: PRICING & BUSINESS MODEL

## Pricing Tiers

| Tier | Price | Target | Key Features | Transaction Fee |
|------|-------|--------|-------------|-----------------|
| **Starter** | ₹3,999/mo | 1 gym (up to 300 members) | Member mgmt, billing, check-in, basic dashboard, SMS/Email/WhatsApp | 2% |
| **Growth** | ₹7,999/mo + ₹2K/gym | 2–5 gyms | + Gamification, CRM, POS, commission splits, reports | 1.5% |
| **Pro** | ₹19,999/mo + ₹1.5K/gym | 6–20 gyms | + Custom integrations, API access, advanced analytics, native app | 1% |
| **Enterprise** | Custom (₹40K+/mo) | 20+ gyms | + White-label, SSO/SAML, dedicated support, SLA, franchise royalty tracking | 0.5% |

**Add-ons:**
- Content Platform (video library + workout builder): ₹2,000/mo
- Marketing Automation: ₹1,500/mo
- Zapier/API Premium: ₹1,000/mo

## Revenue Model Mix

| Stream | Percentage |
|--------|------------|
| Subscription (Base) | 70% |
| Transaction Fees | 20% |
| Professional Services (onboarding, migration) | 5% |
| Premium Support | 3% |
| Add-ons | 2% |

## Unit Economics

| Metric | Value | Notes |
|--------|-------|-------|
| CAC (Customer Acquisition Cost) | ₹15,000–25,000 | ₹15K optimistic; ₹25K realistic for India B2B SaaS with direct sales |
| Monthly Subscription (avg) | ₹6,000 | Weighted average across Starter/Growth tiers |
| Monthly Transaction Fees (avg) | ₹1,500 | Based on ₹3L monthly GMV per gym × 0.5% avg fee |
| Total Monthly Revenue per Gym | ₹7,500 | |
| Annual Revenue per Gym | ₹90,000 | |
| Expected Customer Lifetime | 20 months | At 5% monthly churn |
| **LTV (Lifetime Value)** | **₹1,50,000** | ₹7,500 × 20 months |
| **LTV:CAC Ratio** | **6:1 to 10:1** | ✅ Healthy (>3:1 is good for SaaS) |
| Payback Period | 2–3.3 months | Varies with CAC assumption |

## Revenue Projections

| Year | Paying Gyms | Avg Revenue/Gym | ARR | Gross Margin |
|------|-------------|-----------------|-----|-------------|
| Year 1 | 50–100 | ₹72K | ₹36L–72L | 65% |
| Year 2 | 200–300 | ₹90K | ₹1.8–2.7 Cr | 70% |
| Year 3 | 500–700 | ₹1.1L | ₹5.5–7.7 Cr | 75% |
| Year 5 | 1,500–2,000 | ₹1.3L | ₹19.5–26 Cr | 78% |

**Note:** Year 3+ projections assume successful international expansion (SE Asia) and upsell to Growth/Pro tiers. India-only scenario: Year 3 ARR ~₹4–5 Cr. Revenue projections should be validated quarterly against actual conversion and upsell rates.

---

# PART 8: GO-TO-MARKET STRATEGY

| Channel | Target % | Approach |
|---------|----------|----------|
| Direct Sales | 35% | Target gym chains with 3+ locations in Tier 1 cities |
| Content Marketing | 30% | Blog, YouTube (Hindi + English), Instagram Reels, WhatsApp community |
| Partner/Reseller Network | 25% | Franchise consultants, gym equipment vendors, POS vendors |
| Industry Events | 10% | India Fitness Expo, Fittech Summit, local gym owner meetups |

**Key Partners:** India Fitness Federation, gym consulting firms, equipment vendors (Technogym, Star Trac distributors)

**Launch Strategy:**
1. **Beta (Month 1–5):** 5–10 gyms, free usage, feedback loop
2. **Soft Launch (Month 6–8):** 20–50 gyms, Starter tier, city-focused (Bangalore, Mumbai, Delhi)
3. **Growth (Month 9–12):** 50–100 gyms, all tiers, referral program, content engine

**Customer Support Strategy:**

| Tier | Support Channel | Response SLA | Hours |
|------|----------------|-------------|-------|
| **Starter** | WhatsApp group + Knowledge base + Email | < 24 hours | Business hours (IST) |
| **Growth** | WhatsApp group + Email + Priority queue | < 8 hours | Business hours (IST) |
| **Pro** | Dedicated WhatsApp + Email + Screen share | < 4 hours | Extended hours |
| **Enterprise** | Dedicated account manager + Phone + Slack | < 1 hour | 24/7 |

- Self-serve knowledge base with video tutorials (Hindi + English)
- WhatsApp community for peer support (gym owners helping each other)
- In-app contextual help tooltips
- Monthly "office hours" video calls for beta/early customers
- **Phase 2+:** WhatsApp chatbot for FAQ automation, ticketing system (Freshdesk/Intercom)

---

# PART 9: SECURITY & COMPLIANCE

## Data Privacy

- **Encryption at Rest:** AES-256 (PostgreSQL TDE + MinIO server-side encryption + Vault transit engine for application-level encryption)
- **Encryption in Transit:** TLS 1.3
- **Sensitive Fields:** Bank details, PAN encrypted at application level (AES-256 via HashiCorp Vault Transit secrets engine)
- **No Biometric Data:** GymFlow does NOT collect, store, or process any biometric data (face, fingerprint, iris). GymFlow does NOT use Aadhaar biometrics.
- **DPDPA 2023 Compliance (India):**
  - Explicit consent capture during member registration
  - Purpose limitation (data used only for stated gym management purposes)
  - Data localization (production Docker hosts and managed data stores deployed in Azure India regions: Central India, South India)
  - Right to erasure (member data deletion on request within 30 days)
  - Right to data portability (export member data in standard format)
  - Data Processing Agreement (DPA) for each gym
  - Grievance officer designation
- **GDPR Compliance:** For international members — consent, portability, erasure, DPO
- **Data Retention:**
  - Audit logs: 1 year
  - Financial records: 8 years (Indian statutory requirement)
  - Member data: Until deletion requested + 30-day grace period
  - Notification logs: 90 days

## Access Control

- **Authentication:** JWT via WorkOS (OAuth2/OIDC tokens)
- **Authorization:** RBAC (6 roles) enforced at API layer via Spring Security
- **Session Management:** 1-hour token expiry, refresh token rotation
- **Multi-tenant Isolation:** PostgreSQL Row-Level Security (every query scoped to gym_id)
- **Audit Logging:** Every mutation logged with user_id, timestamp, IP, before/after

## Compliance

| Requirement | Status | Details |
|-------------|--------|---------|
| **DPDPA 2023** | ✅ Planned | Consent, localization, erasure, portability |
| **PCI DSS** | ✅ Via Razorpay/Stripe | No card data stored locally |
| **RBI e-mandate** | ✅ Planned | Pre-debit notification, explicit recurring consent |
| **GST Compliance** | ✅ Phase 1 | GSTR-1 invoicing, TDS/TCS withholding, credit notes |
| **DLT Registration** | ✅ Phase 1 | Mandatory for Indian SMS (MSG91 handles) |
| **SOC 2 Type II** | 📋 Phase 1 evidence, Phase 2 audit | Evidence collection (access logs, change management, encryption) starts Phase 1. Formal assessment Phase 2 |
| **Minor Consent** | ✅ Phase 1 | Under-18 members require guardian consent and signature |
| **Aadhaar** | ❌ Not used | Explicitly stated: no Aadhaar integration |

## Tax Rules Configuration Engine

Indian tax compliance (GST, TDS, TCS) involves thresholds that change with government policy. These MUST NOT be hardcoded.

### Tax Rules Data Model

```java
@Entity
@Table(name = "tax_rules")
public class TaxRule {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    private TaxType taxType; // GST, TDS, TCS, CGST, SGST, IGST

    private String description;
    private BigDecimal rate;              // e.g., 18.00 for GST, 10.00 for TDS
    private BigDecimal thresholdAmount;   // e.g., 3000000 for TDS (₹30L annual)
    private String applicableCondition;   // e.g., "trainer_annual_turnover > threshold"
    private String hsnSacCode;            // e.g., "999723" for gym services
    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;        // null = currently active
    private String jurisdiction;          // "IN" for India, state codes for SGST
    private boolean active;
    private Instant createdAt;
}
```

### GST Place-of-Supply Logic

| Scenario | Gym Location | Member Location | GST Type |
|----------|-------------|-----------------|----------|
| In-person session | Maharashtra | Maharashtra | CGST + SGST (intra-state) |
| In-person session | Maharashtra | Karnataka | IGST (inter-state) |
| Online/virtual session | Maharashtra | Karnataka | IGST (location of recipient) |
| B2B with GSTIN | Maharashtra | Karnataka | IGST (reverse charge may apply) |

**Implementation:** Determine place of supply based on gym's registered state vs. member's billing state. For virtual sessions (Phase 3), use member's state as place of supply per GST Act Section 12.

### TDS/TCS Tracking

```java
@Entity
@Table(name = "trainer_tax_tracking")
public class TrainerTaxTracking {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID trainerId;
    private UUID gymId;
    private String financialYear;         // "2026-27"
    private BigDecimal totalPayments;     // Running total for the FY
    private BigDecimal tdsDeducted;       // Running total TDS deducted
    private BigDecimal tcsCollected;      // Running total TCS collected
    private boolean isGstRegistered;      // Trainer's GST registration status
    private String trainerGstin;
    private Instant lastUpdatedAt;
}
```

**Rules:**
- TDS (Section 194J): 10% on professional services if annual payment to trainer > ₹30,000 (not ₹30L — verify current threshold)
- TCS (Section 206C): 1% if annual payment to single payee > ₹50L (verify current threshold)
- Thresholds are checked per financial year (April–March), tracked dynamically
- Rate changes picked up from `tax_rules` table without code deployment

## Performance Targets

| Operation | Target |
|-----------|--------|
| Page Load (SPA) | < 2 seconds |
| API Response (95th percentile) | < 500ms |
| Search Results (full-text) | < 200ms |
| Check-in Decision | < 2 seconds |
| Dashboard Real-time Update | < 2 seconds (WebSocket STOMP) |
| Bulk Import (5000 rows) | < 60 seconds |
| Invoice PDF Generation | < 3 seconds |
| Database Query (95th) | < 100ms |

## Security Architecture

### Network Topology

All services run on Docker hosts with isolated Docker networks and host-level firewall rules enforcing separation. No internal service is directly internet-accessible. Only the Nginx reverse proxy receives external traffic (via Cloudflare).

```
┌─────────────────────────────────────────────────────┐
│                Docker Compose Host                   │
│                                                      │
│  ┌──────────────────┐  ┌──────────────────────────┐ │
│  │   app network     │  │   data network            │ │
│  │  (Spring Boot,    │──│  (Redis, Kafka,           │ │
│  │   Frontend)       │  │   MinIO)                  │ │
│  └──────────────────┘  └──────────────────────────┘ │
│                                                      │
│  ┌──────────────────┐  ┌──────────────────────────┐ │
│  │ platform network  │  │ edge network              │ │
│  │ (Vault,           │  │ (Nginx Reverse Proxy)     │ │
│  │  Prometheus,      │  │ Only public listener)     │ │
│  │  Grafana, Loki)   │  │                            │ │
│  └──────────────────┘  └────────────┬─────────────┘ │
└─────────────────────────────────────┼───────────────┘
                                      │ Only public entry point
                        ┌─────────────┴─────────────┐
                        │ Cloudflare WAF + CDN       │
                        │ (DDoS, TLS, Edge Caching)  │
                        └───────────────────────────┘
                                      │
                        ┌─────────────▼─────────────┐
                        │ Azure Managed PostgreSQL   │
                        │ (Private networking /      │
                        │  allowlisted host access)  │
                        └───────────────────────────┘
```

**Docker Network Segmentation & Host Firewall Rules:**
- **edge network → app network:** Allowed (Nginx routes traffic to frontend and Spring Boot containers)
- **app network → data/platform networks:** Allowed (application reaches Redis, Kafka, MinIO, Vault, Prometheus endpoints as needed)
- **data/platform networks → public internet:** Denied by default unless explicitly required
- **No published ports for internal services:** Redis, Kafka, MinIO admin endpoints, Vault, Prometheus, Loki, and Tempo stay private to Docker networks
- **PostgreSQL:** Private networking or host-IP allowlisting only — no public internet access
- **Vault:** Internal-only service, reachable from the app network with environment-scoped Vault policies
- **Kafka:** Internal listeners only; producers/consumers run from application containers
- **MinIO:** Internal admin/API exposure only; public access uses pre-signed URLs or controlled reverse-proxy paths

### Consent Ledger (DPDPA/GDPR Compliance)

```java
@Entity
@Table(name = "consent_records")
public class ConsentRecord {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID gymId;

    @Column(nullable = false)
    private UUID userAccountId;

    @Enumerated(EnumType.STRING)
    private ConsentPurpose purpose; // MEMBERSHIP_MANAGEMENT, MARKETING_EMAIL, MARKETING_SMS,
                                    // MARKETING_WHATSAPP, PUSH_NOTIFICATIONS, DATA_SHARING,
                                    // ANALYTICS, THIRD_PARTY_INTEGRATION

    @Column(nullable = false)
    private boolean granted;

    private String noticeVersion;    // Version of privacy notice shown at consent time
    private String ipAddress;
    private String userAgent;
    private UUID capturedByStaffId;  // If consent captured by staff on behalf of member

    @Column(nullable = false)
    private Instant grantedAt;

    private Instant withdrawnAt;
    private String withdrawalMethod; // SELF_SERVICE, STAFF_REQUEST, DSAR, AUTO_EXPIRY
}
```

**Rules:**
- Consent is never deleted — only withdrawn (new record with `granted = false`)
- Every consent change is immutable (append-only log)
- DSAR (Data Subject Access Request) must export full consent history
- Marketing consent (SMS, Email, WhatsApp) must be explicitly opted-in (not pre-checked)
- Withdrawal of consent stops processing within 48 hours

### Data Erasure vs. Retention Strategy

Indian law requires 8-year financial record retention, but DPDPA grants right to erasure. Resolution:

| Data Category | Retention | On Erasure Request |
|--------------|-----------|-------------------|
| **Member profile** (name, email, phone, photo) | Until erasure requested | **Delete** — replace with pseudonymized placeholder |
| **Financial records** (invoices, payments, tax) | 8 years (statutory) | **Retain** — anonymize member reference (replace name/email with hash) |
| **Audit logs** | 1 year | **Retain** — anonymize user reference |
| **Check-in history** | 1 year | **Delete** after anonymizing |
| **Notification logs** | 90 days | **Delete** |
| **Consent records** | Indefinite | **Retain** (legal basis: compliance) |

**Implementation:** Erasure is a multi-step process:
1. Verify identity of requester
2. Pseudonymize member profile (replace PII with `DELETED-{hash}`)
3. Anonymize financial records (retain amounts, remove PII)
4. Delete non-retained data
5. Log erasure event in audit trail
6. Confirm to requester within 30 days

### Incident Response Plan

| Step | Action | Owner | SLA |
|------|--------|-------|-----|
| 1. Detection | Prometheus/Grafana alert / user report / security scan | Automated + Dev | — |
| 2. Triage | Assess severity (P0–P3), identify affected data/users | Dev / Founder | < 1 hour |
| 3. Containment | Rotate compromised credentials, block attack vector, enable WAF rules | Dev | < 2 hours |
| 4. Investigation | Root cause analysis, determine data exposure scope | Dev | < 24 hours |
| 5. Notification | Notify affected users (DPDPA: 72 hours), notify DPA if required | Founder | < 72 hours |
| 6. Remediation | Fix vulnerability, deploy patch, verify fix | Dev | < 48 hours |
| 7. Post-mortem | Document timeline, root cause, and preventive measures | Dev / Founder | < 1 week |

**Breach notification:** Under DPDPA 2023, significant data breaches must be reported to the Data Protection Board of India within 72 hours. Maintain pre-drafted notification templates.

### Container Security Requirements

- **Base images:** Use distroless or Alpine-based images, no full OS
- **Non-root:** All containers run as non-root user
- **Image scanning:** Trivy vulnerability scanning in CI pipeline on every push + GitHub Container Registry (ghcr.io) for storage
- **SBOM:** Generate Software Bill of Materials for each release
- **Dependency scanning:** OWASP dependency-check in CI pipeline (already planned)
- **Egress control:** Host firewall rules and Docker network isolation — whitelist outbound destinations (Razorpay, SendGrid, MSG91, WorkOS, Cloudflare)
- **Secrets:** Never bake secrets into images — fetch from HashiCorp Vault at application startup or mount environment-specific secrets generated outside source control

### Audit Log PII Protection

**Fields EXCLUDED from audit log before/after payloads:**
- Bank account details (`bankAccountEncrypted`)
- PAN number (`panNumber`)
- UPI ID (`upiId`)
- Password hashes (if any)
- Full phone numbers (log last 4 digits only)
- Medical conditions (`medicalConditions`)
- Emergency contact details

**Implementation:** Use `@AuditExclude` custom annotation on sensitive entity fields. The audit interceptor checks for this annotation before serializing before/after values.

---

# PART 10: TESTING STRATEGY

| Layer | Tool | Scope | Coverage Target |
|-------|------|-------|----------------|
| **Unit (Backend)** | JUnit 5 + Mockito | Service layer, business logic, validators, commission calculation | 80%+ |
| **Integration (Backend)** | Testcontainers + Spring Boot Test | Repository layer with real PostgreSQL, RLS verification | 70%+ |
| **Contract** | Spring Cloud Contract / WireMock | Razorpay webhook contracts, WorkOS OIDC contracts | All external APIs |
| **Unit (Frontend)** | Vitest + React Testing Library | Components, hooks, form validation, TanStack Query mocks | 60%+ |
| **E2E** | Playwright | Critical user flows: registration → payment → check-in → booking → dashboard | Top 10 flows |
| **Load** | k6 | API endpoints under concurrent load (100, 500, 1000 users) | All P0 endpoints |
| **Security** | OWASP ZAP (automated) | XSS, CSRF, injection, auth bypass | Every release |
| **Accessibility** | axe-core (Playwright plugin) | WCAG 2.1 AA compliance for all pages | All pages |

**CI Pipeline Integration:**
- Unit + Integration tests run on every PR
- E2E tests run on merge to main
- Security scan runs weekly + before release
- Load tests run before Phase 1a launch and after major changes

---

# PART 11: DEVOPS & DEPLOYMENT

## Environment Strategy

| Environment | Purpose | Database | Deployment Model | URL |
|-------------|---------|----------|------------------|-----|
| **local** | Developer machine | Docker Compose (PostgreSQL + Redis + Kafka + MinIO + Vault dev mode) | Docker Compose on localhost | localhost:3000 (FE), localhost:8080 (BE) |
| **dev** | Integration testing | Azure Managed PostgreSQL (Burstable B1ms) | Single Linux VM with Docker Compose, Nginx reverse proxy, GHCR image pulls | dev.gymflow.in |
| **staging** | QA, pre-production | Azure Managed PostgreSQL (Burstable B2ms) | Single Linux VM with Docker Compose and production-like configuration | staging.gymflow.in |
| **production** | Live traffic | Azure Managed PostgreSQL (GP D2ds_v5, HA) | Hardened Linux Docker host(s) with Docker Compose, Nginx reverse proxy, and standby rollback path | app.gymflow.in |

## CI/CD Pipeline (GitHub Actions + Docker Compose)

```
PR opened/updated:
  → Lint (ESLint + Checkstyle)
  → Unit Tests (JUnit 5 + Vitest)
  → Integration Tests (Testcontainers)
  → Build frontend + backend Docker images (test only)
  → Run Docker Compose smoke stack
  → Security scan (OWASP dependency-check)

Merge to main:
  → All above +
  → Docker Build → Trivy scan → Push versioned images to GitHub Container Registry (ghcr.io)
  → Auto-deploy to dev via SSH (`docker compose pull && docker compose up -d`)
  → Post-deploy smoke tests
  → Run E2E tests (Playwright against dev)

Release tag (v*):
  → Deploy to staging
  → Run full E2E + load tests
  → Manual approval gate
  → Blue/Green Docker Compose deploy to production (standby compose project / alternate upstream)
  → Switch Nginx upstream after smoke tests pass
  → Post-deploy smoke tests
  → Rollback by restoring previous image tag + upstream if smoke tests fail
```

## Database Migrations

- **Tool:** Flyway
- **Location:** `/src/main/resources/db/migration/`
- **Naming:** `V{version}__{description}.sql` (e.g., `V001__create_gyms_table.sql`)
- **Rollback:** Every migration has a corresponding `U{version}__{description}.sql` undo script
- **Policy:** Never modify a deployed migration. Create a new migration for changes.
- **RLS:** All tables include `gym_id` column with Row-Level Security policies applied via migration

## Secrets Management

- **HashiCorp Vault** for all secrets (DB credentials, API keys, payment secrets, encryption keys)
- **Spring Cloud Vault** auto-loads Vault secrets as application properties at startup over the private Docker network
- **Hosted mode:** Vault runs as a Docker service with Raft storage; local development uses Vault dev mode
- **Zero secrets in code, config files, or committed Compose manifests** — all externalized to Vault
- **Secret rotation:** API keys rotated quarterly via Vault dynamic secrets, DB passwords rotated monthly (Vault database secrets engine)
- **Vault policies:** Least-privilege — each environment/service gets a dedicated Vault policy granting access only to required secret paths

## Backup & Recovery

- **PostgreSQL:** Azure managed automated backups, 35-day retention, Point-in-Time Restore (PITR)
- **MinIO:** Bucket versioning enabled for invoices, erasure coding for durability, lifecycle policies for cleanup
- **Kafka:** Topic retention = 7 days for replay. Consumer offsets in Kafka. Critical events also persisted in PostgreSQL outbox table
- **Vault:** Raft integrated storage with scheduled snapshots and secure recovery key storage
- **Docker Hosts:** OS snapshots + encrypted backups of Docker volumes and environment configuration; Compose files versioned in Git
- **Disaster Recovery:** PostgreSQL geo-redundant backups. MinIO data replicated across availability zones. Docker hosts can be rebuilt, images re-pulled from GHCR, and services restored via Docker Compose
- **RTO:** < 2 hours (provision replacement host, install Docker, restore DB/MinIO/Vault, run Docker Compose)
- **RPO:** < 5 minutes (PostgreSQL continuous backup), < 1 hour (MinIO, Kafka topic retention)

## Monitoring & Alerting

| Metric | Alert Threshold | Channel |
|--------|-----------------|---------|
| API error rate | > 1% for 5 min | Email + Slack |
| API latency (p95) | > 2 seconds for 5 min | Email |
| Payment webhook failures | > 3 in 10 min | Email + SMS (critical) |
| DB CPU utilization | > 80% for 15 min | Email |
| Container restarts / unhealthy services | > 2 in 10 min | Email + Slack (via Alertmanager) |
| Disk usage | > 85% | Email |
| SSL certificate expiry | < 30 days | Email |

# PART 11b: PRE-SPRINT 1 CHECKLIST

These tasks must be completed BEFORE Sprint 1 begins. They involve external dependencies with multi-week lead times.

| # | Task | Lead Time | Owner | Status |
|---|------|-----------|-------|--------|
| 1 | **WhatsApp Business Account** — Apply for WhatsApp Business API access via MSG91 or Gupshup. Requires business verification, Facebook Business Manager setup. | 2–4 weeks | Founder | ⬜ Not Started |
| 2 | **WhatsApp Template Registration** — Submit message templates for approval (booking confirmation, payment receipt, expiry reminder, session confirmation). Each template takes 1–3 business days. | 1–2 weeks (after #1) | Founder | ⬜ Not Started |
| 3 | **DLT Registration** — Register sender ID and SMS templates on TRAI DLT platform. Required for all Indian SMS. MSG91 can assist. | 1–2 weeks | Founder | ⬜ Not Started |
| 4 | **Razorpay Account** — Create Razorpay account, complete KYC verification, enable Route (for commission splits), get test API keys. | 1–2 weeks | Founder | ⬜ Not Started |
| 5 | **Azure Subscription + Docker Hosts** — Set up Azure subscription, configure billing alerts, provision dev/staging Linux VMs, install Docker Engine, Docker Compose, and Nginx. | 1–3 days | Dev | ⬜ Not Started |
| 6 | **Infrastructure (Docker Compose Stack)** — Provision dev environment: Managed PostgreSQL, Docker Compose services for Redis, Kafka, MinIO, Vault, Prometheus/Grafana/Loki/Tempo stack, and GHCR authentication. | Sprint 1 deliverable | Dev | ⬜ Not Started |
| 7 | **WorkOS Account** — Create WorkOS account, configure OIDC application, set up test organization and roles. | 1–2 days | Dev | ⬜ Not Started |
| 8 | **SendGrid Account** — Create account directly, verify sender domain, set up API key. | 1 day | Dev | ⬜ Not Started |
| 9 | **MSG91 Account** — Create account, configure DLT sender ID, get API credentials. | 1–2 days | Dev | ⬜ Not Started |
| 10 | **Domain & DNS** — Register gymflow.in, configure DNS for dev/staging/prod subdomains, set up SSL certificates. | 1–2 days | Dev | ⬜ Not Started |
| 11 | **GitHub Repository** — Create monorepo, configure branch protection, set up GitHub Actions CI/CD skeleton for Docker build/test/deploy. | 1 day | Dev | ⬜ Not Started |
| 12 | **Legal Entity** — Establish business entity (LLP or Pvt Ltd) for Razorpay merchant account and GST registration. | 2–4 weeks | Founder | ⬜ Not Started |

**Critical Path Items:** #1, #2, #3, #4, and #12 have external dependencies and should be started **immediately** (2–4 weeks before Sprint 1).

---

# PART 12: RISK ANALYSIS

## Technical Risks

| Risk | Impact | Probability | Mitigation |
|------|--------|-------------|------------|
| Payment gateway failures | High | Low | Retry logic (4 attempts), webhook dead-letter queue, manual cash entry fallback |
| Data breaches | Critical | Low | AES-256 encryption, Cloudflare WAF, HashiCorp Vault, RLS isolation, Docker network segmentation + host firewall, SOC 2 audit |
| PostgreSQL scaling limits | Medium | Low | Read replicas for analytics, connection pooling (PgBouncer), query optimization |
| Docker/host operations complexity | Medium | Medium | Versioned Docker Compose files, immutable image tags, host hardening baseline, backup/restore runbooks |
| Internet outage at gym | Medium | Medium | PWA offline mode for check-in, cached member data, sync on reconnect |
| Single point of failure (solo dev) | High | Medium | Comprehensive documentation, IaC (reproducible infra), automated CI/CD |
| Kafka operational overhead | Medium | Medium | Compose-managed KRaft brokers, topic auto-creation disabled (explicit only), consumer lag monitoring via Prometheus |
| Vault bootstrap / recovery failure | Medium | Low | Raft snapshots, secure recovery key storage, documented restore runbooks, optional cloud auto-unseal later if needed |
| Docker host patching / release drift | Medium | Low | Blue/green Compose deploys, regular patch windows, image pinning, host snapshots before major upgrades |

## Market Risks

| Risk | Impact | Probability | Mitigation |
|------|--------|-------------|------------|
| Competitive pressure (Mindbody/Glofox) | Medium | High | India-first pricing, WhatsApp-native, GST compliance, local language support |
| Low adoption by gym owners | High | Medium | Free beta, onboarding in < 30 min, video tutorials, WhatsApp support group |
| Gym closures / economic downturn | Medium | Low | Diversify to sports clubs + yoga studios + CrossFit boxes, flexible pricing |

## Operational Risks

| Risk | Impact | Probability | Mitigation |
|------|--------|-------------|------------|
| Solo dev burnout / availability | High | Medium | Modular monolith (simpler ops), automated CI/CD, docs for onboarding new devs |
| Support scaling | Medium | Medium | Self-serve knowledge base, WhatsApp FAQ bot, video tutorials |
| Complex onboarding | Medium | Low | 30-min onboarding wizard, skip-and-return-later, contextual help |
| GST/compliance changes | Low | Low | Quarterly compliance review, configurable tax engine, tax consultant on retainer |

---

# PART 13: COMPETITIVE ANALYSIS

## Competitors Researched

Mindbody, Glofox (ABC Fitness), GymMaster, Zen Planner, PushPress, Wodify, EZFacility, Vagaro, WellnessLiving, Gymdesk, Perfect Gym, Trainerize (ABC), Exercise.com, FitBudd (India), FitnessForce (India)

**India-Specific Competitor Note:** FitnessForce is an established Indian gym management platform with GST support. Key differentiators vs. FitnessForce: GymFlow offers WhatsApp-native engagement, real-time commission splits via Razorpay Route, gamification engine, and modern tech stack (SPA + PWA vs. legacy architecture). FitBudd focuses on personal trainer branding/app building — not direct gym management competition.

## GymFlow Competitive Position

### Features Where GymFlow Leads
- ✅ **India-first GST/TDS/TCS compliance** — No competitor offers built-in Indian tax compliance
- ✅ **WhatsApp-native notifications** — Primary channel, not an afterthought
- ✅ **Automated commission splits** (Razorpay Route) — Real-time, not end-of-month
- ✅ **Member session confirmation** — Lightweight fraud prevention via member confirmation flow
- ✅ **Lower price point** for India market (₹3,999 vs. $100+/mo for Mindbody)

### Features at Parity (Planned)
- ✅ CRM / Lead Pipeline (Phase 2) — matches Glofox, Wodify, WellnessLiving
- ✅ POS / Retail (Phase 2) — matches GymMaster, EZFacility
- ✅ Gamification (Phase 2) — matches WellnessLiving, Trainerize
- ✅ Group Classes + Waitlist (Phase 2) — matches all competitors
- ✅ Digital Waivers (Phase 1b) — matches Wodify, EZFacility
- ✅ Native Mobile App (Phase 3) — matches 10+ competitors
- ✅ Workout Program Builder (Phase 3) — matches Trainerize, Exercise.com

### Competitive Gaps to Monitor
- ❌ Reserve with Google (WellnessLiving) — evaluate in Phase 3
- ❌ AI front desk receptionist (WellnessLiving CAASI) — evaluate in Phase 4
- ❌ Book-a-Spot studio layout (WellnessLiving) — evaluate in Phase 3
- ❌ Workout marketplace (Wodify) — evaluate in Phase 4
- ❌ HIPAA compliance (WellnessLiving) — not required for India market currently

---

# PART 14: FEATURE SUMMARY

## Total Feature Count: 130+

| Phase | Feature Count | Key Modules |
|-------|--------------|-------------|
| Phase 1a (MVP) | ~35 | Member CRUD, Check-in (QR), Billing, GST Invoicing, Commission Splits, Dashboard, Booking, Notifications (SMS/Email/WhatsApp), PWA, Onboarding Wizard |
| Phase 1b (Polish) | ~18 | Refunds, Dunning, Reports, Export, Waivers, Cancellations, Reschedule, Payment Links |
| Phase 2 (Engagement) | ~40 | Gamification, CRM/Leads, POS, Group Classes, Churn Scoring, Family Accounts, Staff Scheduling, Marketing Automation |
| Phase 3 (Enterprise) | ~25 | Multi-currency, White-label, Native App, Public API, SSO, Content Platform, Accounting Integration |
| Phase 4 (Marketplace) | ~12 | Marketplace, Wearables, Nutrition, AI Chatbot, Ecommerce |

---

# PART 15: KEY USER STORIES

### US1: Gym Owner — Multi-Location Visibility
**As a** gym franchise owner, **I want to** see all my gym locations' KPIs in one dashboard, **so that** I can make data-driven decisions quickly.
- Dashboard loads within 2 seconds
- Real-time KPI updates via WebSocket STOMP
- Location switcher with "All Locations" aggregate view
- Export functionality for reports

### US2: Manager — Session Accountability
**As a** gym manager, **I want to** have members confirm their PT sessions actually happened, **so that** I can ensure commission payments are accurate.
- Member receives WhatsApp/push notification after session end time
- One-tap confirmation (Yes / No)
- "No" flags session for manager review
- Complete audit trail of all confirmations and overrides

### US3: Trainer — Transparent Earnings
**As a** personal trainer, **I want to** see my earnings in real-time with exact commission breakdown, **so that** I trust the payment system.
- Daily earnings dashboard, updated after each session
- Gross/net breakdown with GST, TDS, TCS deductions shown
- Settlement within T+1 business day via Razorpay Route
- Dispute resolution workflow accessible

### US4: Member — Engaging Experience
**As a** gym member, **I want to** earn points for workouts and compete with friends, **so that** I stay motivated.
- Points awarded immediately after check-in
- Badges unlock automatically at milestones
- Leaderboard visible in PWA
- Rewards redeemable for credits, sessions, merchandise

### US5: Member — Seamless Access
**As a** gym member, **I want to** check in quickly using my phone, **so that** I have a frictionless entry experience.
- QR code displays on PWA even offline
- Check-in confirmed within 2 seconds
- Expired membership denies access with clear message
- Staff override available for edge cases

### US6: Member — Auto-Renewal
**As a** gym member, **I want to** automatically renew my membership, **so that** I don't lose access.
- RBI-compliant auto-debit mandate setup during registration
- Pre-debit notification via WhatsApp 24 hours before charge
- Renewal charges saved payment method
- Failure triggers SMS + WhatsApp + retry after 24 hours
- GST-compliant invoice emailed + WhatsApp

### US7: Super Admin — Tax Compliance
**As a** super admin, **I want to** ensure GST/TDS compliance for all transactions, **so that** clients avoid tax audits.
- GSTR-1 reports auto-generated monthly
- TDS/TCS withholding calculated automatically per Indian tax law
- Monthly compliance report exportable for CA
- Credit notes auto-generated for refunds

### US8: Manager — Churn Prevention
**As a** location manager, **I want to** identify at-risk members and take action, **so that** I reduce churn.
- Churn risk score calculated daily (rule-based)
- High-risk members auto-flagged on dashboard
- Bulk WhatsApp/SMS campaigns to at-risk cohorts
- Track intervention effectiveness (return rate after outreach)

### US9: Staff — Quick Front Desk Operations
**As a** front desk staff, **I want to** check in members, record cash payments, and handle walk-in leads quickly, **so that** I provide efficient service.
- Phone number check-in in < 3 keystrokes (auto-complete)
- Cash payment entry with receipt generation
- Walk-in lead capture form (name + phone, 30 seconds)
- View today's bookings and schedule at a glance

### US10: Gym Owner — Fast Onboarding
**As a** new gym owner, **I want to** set up GymFlow and be operational within 30 minutes, **so that** I can start managing my gym immediately.
- Guided onboarding wizard (7 steps)
- CSV import for existing members
- Razorpay connect in 2 clicks
- First check-in possible within 30 minutes of signup

---

# PART 16: KEY DECISIONS LOG

| # | Decision | Rationale |
|---|----------|-----------|
| 1 | Remove ALL AI/CV/face-recognition features | User directive. Removes biometric compliance burden, simplifies scope massively |
| 2 | Spring Boot modular monolith first, microservices later | Solo developer cannot manage 10+ services. Clean modules enable extraction at scale |
| 3 | Cloud-agnostic, Docker-first hosting | Solo-developer friendly runtime model. Use portable open-source tooling (Docker, Docker Compose, Kafka, Vault, MinIO, Prometheus) across all planned phases. Azure provides Linux hosts and managed PostgreSQL only. No Azure-specific SDKs in application code |
| 4 | React SPA (not SSR/Next.js) | Dashboard is auth-protected, no SEO needed. Spring Boot owns API. Simpler architecture |
| 5 | PostgreSQL over Convex | No vendor lock-in, SQL querying power, RLS for multi-tenant, full-text search, jsonb flexibility |
| 6 | WhatsApp as P0 notification channel | India market requires it — 500M+ users. Primary engagement and transaction channel |
| 7 | PWA before native app | Faster to ship, works on all devices, push notifications, offline support. Native in Phase 3 |
| 8 | Member session confirmation (vs. AI verification) | Lightweight fraud prevention. Member confirms session happened via WhatsApp tap |
| 9 | CRM / POS in Phase 2, not Phase 1 | Phase 1 focuses on core ops + revenue. CRM/POS add complexity before product-market fit |
| 10 | Commission default: 50% gym / 50% trainer | Standardized. Configurable per gym, per trainer, and per plan |
| 11 | Flyway for migrations | SQL-first, simpler than Liquibase, widely adopted with Spring Boot |
| 12 | Cursor-based pagination | Consistent performance at scale vs. offset pagination |
| 13 | Apache Kafka for external events from Day 1 | Payment webhooks, notifications need reliable processing with DLTs and replay. Kafka provides durable event log, Schema Registry for evolution, consumer groups for fanout. PostgreSQL outbox pattern prevents dual-write |
| 14 | Docker Compose for environment orchestration | Same container model across local, CI, dev, staging, and production with minimal ops overhead. Clean migration path to Kubernetes later if scale demands it |
| 15 | HashiCorp Vault for secrets management | Enterprise standard. Runs as a Docker service in hosted environments and in dev mode locally. Dynamic secrets, audit logging, fine-grained policies |
| 16 | MinIO for object storage | S3-compatible API. Application code uses AWS S3 SDK — can swap to Azure Blob, AWS S3, or GCS with zero code change. Runs as a Docker service |
| 17 | Prometheus + Grafana + Loki + Tempo for observability | Full CNCF observability stack, initially deployed via Docker Compose. OpenTelemetry SDK in Spring Boot |
| 18 | Nginx reverse proxy + Cloudflare for edge | Nginx handles container routing and origin traffic. Cloudflare adds WAF, DDoS protection, CDN, and edge caching |
| 19 | Defer Kubernetes until post-roadmap scale-up | Docker Compose is sufficient for Phases 1–4. Kubernetes is introduced only after all planned phases are complete and scale/operations clearly require it |
| 20 | Spring WebSocket (STOMP) over managed realtime services | Built into Spring Boot, no external service dependency. Redis pub/sub handles multi-instance fanout. Standard STOMP protocol — any WebSocket client works |
| 21 | PostgreSQL Outbox Pattern for event reliability | Prevents dual-write problem (DB commit + Kafka publish). Events written to outbox table in same transaction, then polled/streamed to Kafka. Guarantees at-least-once delivery |

---

# PART 17: PLATFORM & DELIVERY LEARNING PATH

This project is intentionally built as a practical platform-learning exercise. The focus for Phases 1–4 is Docker-first delivery, release engineering, secure operations, and portable infrastructure basics. Kubernetes becomes a later upgrade once the product roadmap is complete.

## Technology → SA Competency Matrix

| Technology | Competency Area | What You'll Learn | Certification / Outcome |
|------------|-----------------|-------------------|-------------------------|
| **Docker + Docker Compose** | Containerization & Delivery | Multi-stage builds, Compose networking, health checks, image tagging, release promotion, service dependency management | Strong container delivery fundamentals |
| **Apache Kafka** | Event-Driven Architecture & Messaging | Topics, partitions, consumer groups, exactly-once semantics, Schema Registry, outbox pattern, DLT, replay, back-pressure | Confluent Certified Developer for Apache Kafka |
| **HashiCorp Vault** | Secrets Management & Security | Dynamic secrets, policies, auth methods, transit encryption, audit logging, container integration | HashiCorp Certified: Vault Associate |
| **Prometheus + Grafana** | Observability & Monitoring | PromQL, recording rules, alerting rules, Alertmanager, Grafana dashboards, SLOs/SLIs, log aggregation, distributed tracing | Prometheus Certified Associate (PCA) |
| **PostgreSQL + RLS** | Database Architecture | Row-Level Security, connection pooling, query optimization, indexing strategies, PITR, replication, Flyway migrations | — |
| **Spring Boot** | Enterprise Application Architecture | Modular monolith, DDD boundaries, event-driven design, security, caching, async processing, testing strategies | Spring Professional Certification |
| **MinIO (S3)** | Storage Architecture | Object storage patterns, S3 API, bucket policies, lifecycle rules, CDN integration, pre-signed URLs | AWS Certified Solutions Architect (S3 knowledge transfers) |
| **Nginx + Cloudflare** | Networking & Edge Delivery | Reverse proxy routing, TLS, caching, WAF layering, rate limiting, origin protection | Strong edge/networking operations skills |
| **GitHub Actions** | CI/CD & DevOps | Pipeline design, matrix builds, caching, secrets management, Docker build/test/deploy workflows, artifact management | GitHub Actions Certification |
| **Kubernetes (Post-Phase 4)** | Future Orchestration Upgrade | Migration planning from Compose to Kubernetes, workload decomposition, manifests, scaling, and operational tradeoffs | CKAD / CKA later, when migration begins |

## Learning Phases Aligned with Development

| Sprint | Platform Skills Learned | Key Milestones |
|--------|-------------------------|---------------|
| **Sprint 1 (Infra Foundation)** | Docker Compose environment design, Nginx reverse proxy, Vault setup + Spring integration, Docker multi-stage builds, GitHub Actions basics | Local stack running, first hosted Docker environment deployed, CI/CD pipeline operational |
| **Sprint 2 (App Foundation)** | Compose-based app deployment, PostgreSQL RLS, Spring Security + RBAC | Spring Boot app running via Docker Compose, auth working, database with RLS |
| **Sprint 3–4 (Features)** | Prometheus custom metrics, Grafana dashboards, MinIO file handling, health checks | Member management live, first custom Grafana dashboard |
| **Sprint 5–6 (Payments)** | Kafka producers/consumers, Outbox pattern, Schema Registry, Vault secret rotation | Payment webhooks flowing through Kafka, secrets managed via Vault |
| **Sprint 7–8 (Notifications)** | Kafka consumer groups (fanout), WebSocket (STOMP), Redis pub/sub, Loki log aggregation | Multi-channel notifications via Kafka, live dashboard via WebSocket |
| **Sprint 9–10 (Polish)** | Tempo distributed tracing, backup/restore drills, host hardening, blue/green Docker releases | Full observability, production-grade release workflow, disaster recovery tested |

## Recommended Certification Timeline

| Month | Certification / Milestone | Prep Strategy |
|-------|---------------------------|---------------|
| Month 3 | **GitHub Actions / Docker delivery fluency** | By then you'll have built and shipped the app through Docker-first CI/CD repeatedly |
| Month 5 | **Vault Associate** | Solid Vault experience from secret management throughout development |
| Month 7 | **Prometheus Certified Associate** | Good timing after building metrics, dashboards, and alerting into the stack |
| Month 9 | **Confluent Kafka Developer** | By then Kafka-based payment and notification flows should be second nature |
| Post-Phase 4 | **CKAD / CKA (optional)** | Start only when the Kubernetes migration program begins |

---

# CHANGE LOG

| Version | Changes | Notes |
|---------|---------|-------|
| 1.0 | Initial documents created | Dec 2025 — Multiple separate documents |
| 2.0 | Consolidated from 5 source documents into single product plan | Apr 2026 — Unified all modules, features, data models, business logic |
| 3.0 | **Complete replan:** Removed ALL AI/CV features. New tech stack (React+Vite SPA, Spring Boot, Azure). Added 25+ competitor features. Added 7 missing data models. Revised roadmap for solo developer. Added DPDPA compliance. Added testing strategy, DevOps, competitive analysis. Fixed consistency issues. | Apr 2026 — Major rewrite based on competitive research + architecture redesign |
| 3.1 | **Multi-model review (5 AI models: Opus 4.6, Sonnet 4.6, GPT Codex 5.3, GPT 5.4, Haiku 4.5).** 22 critical issues fixed: (1) All timestamps → Instant/UTC, (2) `age` → `dateOfBirth`, (3) Added UserAccount identity entity, (4) Added `@Version` optimistic locking, (5) Fixed module boundary (Member→MembershipPlan), (6) Added `gymId` to all tables for RLS, (7) Rotating QR tokens (HMAC, 5-min TTL), (8) Added ShedLock for ACA replicas, (9) Corrected revenue projections (Phase 2: ₹1.5-2.5 Cr, Phase 3: ₹5-8 Cr), (10) Fixed LTV formula for churn, (11) Extended Phase 1a to 5-6 months. **New sections:** RLS Implementation Guide, UserAccount Identity Model, Tax Rules Configuration Engine, Security Architecture (VNet, consent ledger, incident response, erasure strategy, container security, audit PII protection), Pre-Sprint 1 Checklist (12 items), Customer Support Strategy. **Additional fixes:** Gap-free invoice locking strategy, idempotency storage design, webhook replay prevention, CSV injection protection, photo upload security, cash payment fraud controls, SOC 2 evidence from Phase 1, FitnessForce competitive analysis, Phase 2 hiring dependency warning. | Apr 2026 — Multi-model review addressing architecture, business, data, security, and scope findings |
| 3.2 | **Cloud-Agnostic Architecture Pivot.** Replaced all Azure-native managed services with enterprise-standard open-source tooling for Solution Architect learning. Changes: (1) Azure Container Apps → Kubernetes (AKS), (2) Azure Service Bus → Apache Kafka (KRaft + Strimzi), (3) Azure SignalR → Spring WebSocket (STOMP) + Redis pub/sub, (4) Azure Blob Storage → MinIO (S3-compatible), (5) Azure API Management + Front Door → Nginx Ingress + cert-manager + Cloudflare WAF/CDN, (6) Azure Key Vault → HashiCorp Vault (auto-unseal via Azure KV), (7) Azure Monitor + App Insights → Prometheus + Grafana + Loki + Tempo + OpenTelemetry, (8) Bicep → Terraform, (9) Azure Container Registry → GitHub Container Registry. **New sections:** SA Learning Path with certification timeline, K8s namespace strategy, Docker Compose local dev stack, PostgreSQL outbox pattern for Kafka publishing, Vault auto-unseal strategy, Cloudflare WAF integration. **Philosophy:** Cloud-agnostic = portable protocols (JDBC, S3 API, Redis protocol, STOMP) + standard tooling. Azure provides AKS hosting, not application platform. | Apr 2026 — Architecture pivot for SA learning: cloud-agnostic enterprise patterns over Azure-native managed services |
| 3.4 | **Docker-First Delivery Pivot.** Replaced Kubernetes-first delivery planning with Docker Engine + Docker Compose across local, CI, dev, staging, and production for Phases 1–4. Changes: (1) AKS/Nginx Ingress/cert-manager assumptions removed from delivery docs, (2) GitHub Actions updated to build/test/deploy with Docker Compose, (3) Security architecture rewritten around Docker network segmentation + host firewalling, (4) Roadmap updated to defer Kubernetes until after all planned phases, (5) Platform learning path updated to focus on Docker-first release engineering before any future Kubernetes migration. | Apr 2026 — Delivery simplification for faster execution and lower solo-developer operational overhead |

---

**Document Version:** 3.4 (Docker-First Delivery Pivot)
**Previous Version:** 3.2 (Cloud-Agnostic Architecture Pivot)
