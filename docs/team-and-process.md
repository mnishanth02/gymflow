# GymFlow — Team, Process, and Operations

## 1. Team Structure and Scaling Plan

This document describes the intended target-state planning and operating model for GymFlow. Referenced repositories, pipelines, and artifacts may be planned deliverables rather than files that already exist in the current workspace snapshot.

### Phase 1: Solo Developer

One developer owns all development, testing, DevOps, and initial customer support. The product architecture (Spring Boot modular monolith, Docker-first delivery) is chosen specifically to support this constraint.

| Responsibility | Scope |
|----------------|-------|
| Backend + Frontend development | Spring Boot API, React SPA, PostgreSQL |
| DevOps and infrastructure | Docker Compose, CI/CD, Vault, monitoring |
| Testing | Unit, integration, contract, E2E |
| Customer support | WhatsApp groups, knowledge base, onboarding |
| Product and business | Roadmap prioritization, GTM execution |

### Phase 2: Team Expansion

**Hiring dependency:** 2–3 additional developers are required before Phase 2 delivery can begin. Phase 2 introduces CRM, POS, gamification, group classes, marketing automation, and churn scoring — scope that exceeds solo capacity.

| Role | Focus |
|------|-------|
| Backend developer | CRM, POS, advanced billing, staff scheduling |
| Frontend developer | Engagement UI, gamification, advanced dashboards |
| QA / DevOps (shared) | Load testing, security hardening, release automation |

### Phase 3+: Scaling Team

Expected growth to support enterprise features (SSO/SAML, white-label, public API), native mobile app, multi-currency, and multi-region expansion into Southeast Asia.

| Role | Focus |
|------|-------|
| Mobile developer | Native iOS/Android app |
| Platform engineer | Kubernetes migration, multi-region infrastructure |
| Customer success | Dedicated account management for Enterprise tier |
| Product manager | Roadmap governance across expanding feature surface |

---

## 2. Planning Process

### Planning Principles

All planning must confirm the following before delivery begins:

| Principle | Purpose |
|-----------|---------|
| Feature coverage | Every core business capability is represented in the plan |
| Architecture alignment | Each phase respects the target product architecture and operating model |
| Data flow clarity | Data movement between users, modules, and external systems is understood |
| Dependency awareness | Upstream decisions are made before downstream features depend on them |
| Implementation order | Features are sequenced so each phase produces a usable business outcome |

### Pre-Build Planning Areas

Before delivery starts, the following 11 areas must have documented answers:

| # | Planning Area | Key Question |
|---|---------------|--------------|
| 1 | Business Scope | Which operator types are in scope first? |
| 2 | Tenant Model | How are organizations, gyms, locations, and shared users represented? |
| 3 | Role Model | Which roles exist, and where do cross-location permissions apply? |
| 4 | Member Lifecycle | How does a member move from lead to active to churned? |
| 5 | Trainer and Staff Operations | How are people onboarded, assigned, scheduled, and paid? |
| 6 | Booking and Capacity | How are slots created, confirmed, cancelled, waitlisted, and completed? |
| 7 | Billing and Collections | How are plans, invoices, payments, settlements, and refunds tracked? |
| 8 | Communication | Which events trigger SMS, email, WhatsApp, push, or in-app notifications? |
| 9 | Operational Visibility | Which KPIs, reports, and audit trails are required? |
| 10 | Compliance and Risk | Which tax, privacy, access, and audit controls are mandatory from launch? |
| 11 | Delivery Readiness | What must be true before beta launch and later expansion phases? |

### Planning Sequence

The eight-step sequence defines the order in which GymFlow should be planned and implemented.

| Step | Name | Goal |
|------|------|------|
| 1 | Define the Operating Model | Lock the business structure (tenant hierarchy, roles, access model) before planning feature behaviour. Every downstream module depends on this. |
| 2 | Define Core Member Lifecycle | Establish the main customer-facing lifecycle — onboarding, membership activation, check-in, renewal, and expiry. Members are central to billing, scheduling, and reporting. |
| 3 | Define Revenue and Payment Flows | Ensure the commercial model is fully understood — plan catalogue, invoicing, payment capture, refunds, settlements, and tax compliance. Revenue operations determine MVP viability. |
| 4 | Define Scheduling and Staff Coordination | Align service delivery around trainer availability, booking lifecycle, cancellations, no-shows, and staff coordination. Depends on member, role, and billing foundations. |
| 5 | Define Communication and Engagement | Map product events that require notifications or engagement actions across WhatsApp, SMS, email, push, and in-app channels. Communication follows real business events. |
| 6 | Define Operational Visibility | Ensure the platform can be monitored and audited — dashboards, KPIs, reports, and onboarding progress tracking. Useful only after underlying workflows are defined. |
| 7 | Define Growth Modules | Sequence non-core expansion capabilities (CRM, POS, gamification, content platform, franchise controls) after the operational core is stable. |
| 8 | Confirm Platform Readiness | Validate cross-cutting foundations — architecture boundaries, data privacy, integration touchpoints, environment readiness, and recovery expectations across all phases. |

### Release Planning Checklist

Before any phase moves to implementation planning, confirm:

- [ ] Features in scope for the phase are explicitly listed
- [ ] User roles and responsibilities are clear
- [ ] End-to-end data flow is described for each major workflow
- [ ] Dependencies on integrations, compliance, reporting, and notifications are recorded
- [ ] Success criteria and rollout expectations are defined
- [ ] Coding and technical design decisions are deferred to the feature-specific implementation stage

---

## 3. Development Process

### Sprint Structure

Phase 1a is planned across **12 two-week sprints** (~6 months), producing the MVP with member management, billing, check-in, notifications, multi-location dashboard, and onboarding wizard. Subsequent phases follow the same cadence with scope adjusted for team size.

| Phase | Sprints | Duration | Team Size |
|-------|---------|----------|-----------|
| Phase 1a (MVP) | 12 | ~6 months | 1 developer |
| Phase 1b (Polish) | 4–6 | ~3 months | 1 developer |
| Phase 2 (Engagement) | 8–10 | ~5 months | 3–4 developers |
| Phase 3 (Enterprise) | 8–10 | ~5 months | 4–5 developers |

### Environment Strategy

| Environment | Purpose | Direction |
|-------------|---------|-----------|
| **Local** | Developer workflow | Fast iteration with Docker-first supporting services |
| **Dev** | Integration validation | Shared environment for feature verification and deployment checks |
| **Staging** | Pre-production validation | Production-like quality gate for release readiness |
| **Production** | Live operations | Hardened environment with rollback and observability expectations |

### Delivery Principles

| Principle | Description |
|-----------|-------------|
| Docker-first | All delivery uses Docker and Docker Compose across local, CI, dev, staging, and production |
| CI validation | Contracts, tests, and build health are validated before release promotion |
| Repeatable promotion | Release promotion is low-friction and reproducible across environments |
| Rollback readiness | Rollback capability is a mandatory part of every deployment design |

### Secrets and Configuration Management

| Concern | Direction |
|---------|-----------|
| Centralized secrets | Secrets must not live in source-controlled runtime configuration; managed via HashiCorp Vault |
| Environment externalization | Environment differences are externalized and manageable outside application code |
| Least-privilege access | Access to secrets follows least-privilege principles with audit logging |

### Data and Change Control

| Concern | Direction |
|---------|-----------|
| Versioned migrations | Database changes are versioned (Flyway) and reviewable before deployment |
| Immutable artifacts | Deployed migrations are treated as immutable historical artifacts |
| Audit and retention alignment | Audit and retention rules stay aligned with security and compliance requirements |

---

## 4. Quality and Testing

### Testing Layers

Testing covers eight layers: unit (backend and frontend), integration, contract, E2E, load, security, and accessibility. For the complete testing layer strategy, tooling, and coverage targets, see [architecture.md](architecture.md#13-testing-strategy).

### Quality Principles

- Critical business flows must be tested end to end before live rollout.
- Tenant isolation and authorization must be verified continuously, not assumed.
- Contract checks should be part of the delivery baseline from Phase 1.
- Testing must support both speed for development and confidence for release decisions.

### Pre-Sprint Readiness Checklist

Before major delivery begins, confirm readiness across all external dependencies:

| Dependency | What Must Be Ready |
|------------|--------------------|
| Payment provider | Razorpay account active, test/sandbox credentials available |
| WhatsApp and SMS compliance | Provider onboarding complete, templates approved |
| Identity provider | Auth provider configured, test users created |
| Hosted environment | Dev/staging infrastructure provisioned and accessible |
| Domain and DNS | Domain registered, DNS records configured |
| Repository and CI | Repository created, CI pipeline baseline operational |
| Legal and business | Prerequisites that block live payments or regulated messaging are resolved |

---

## 5. Monitoring and Operations

### Observability Stack

| Layer | Tooling | Purpose |
|-------|---------|---------|
| **Metrics** | Prometheus + Grafana | Custom metrics, PromQL dashboards, recording rules, SLO/SLI tracking |
| **Logging** | Loki | Centralized log aggregation with Grafana integration |
| **Tracing** | OpenTelemetry + Tempo | Distributed tracing across Spring Boot services |
| **Alerting** | Alertmanager | Rule-based alerting routed to appropriate channels |

### Alerting Focus

Alerting priorities target user-impacting and business-critical events:

| Category | Examples |
|----------|----------|
| User-impacting failures | API errors, auth failures, check-in system outages |
| Payment issues | Failed transactions, webhook processing failures, settlement delays |
| Data risks | Backup failures, replication lag, migration errors |
| Infrastructure instability | Container health failures, resource exhaustion, network issues |

### Backup and Recovery

| Concern | Direction |
|---------|-----------|
| Restorable production data | Production data must be restorable within practical business targets |
| Compliance evidence | Recovery planning covers operational data, compliance evidence, and user-impacting assets |
| Periodic recovery validation | Backup existence alone is insufficient; periodic restore drills are required |

---

## 6. Go-to-Market Execution

GTM follows a three-phase rollout — Beta (5–10 gyms), Soft Launch (20–50 gyms), and Growth (50–100 gyms) — across four acquisition channels: direct sales, content marketing, partner/reseller network, and industry events. For complete GTM strategy, channel breakdown, and launch phases, see [product-plan.md](product-plan.md#10-go-to-market-strategy).

---

## 7. Customer Support

Support is structured in four tiers (Starter, Growth, Pro, Enterprise) with escalating SLAs from < 24 hours to < 1 hour, using WhatsApp-first communication aligned with the Indian market. For complete support tiers, SLAs, and support tools, see [product-plan.md](product-plan.md#11-customer-support-strategy).

---

## 8. Learning Path and Professional Development

### Technology Competency Map

| Technology | Competency Area | Key Skills |
|------------|-----------------|------------|
| **Docker + Docker Compose** | Container delivery | Multi-stage builds, Compose networking, health checks, image tagging, release promotion |
| **Apache Kafka** | Event-driven architecture | Topics, partitions, consumer groups, exactly-once semantics, Schema Registry, outbox pattern |
| **HashiCorp Vault** | Secrets management | Dynamic secrets, policies, auth methods, transit encryption, audit logging |
| **Prometheus + Grafana** | Observability | PromQL, recording rules, alerting rules, Alertmanager, dashboards, SLOs/SLIs |
| **PostgreSQL + RLS** | Database architecture | Row-Level Security, connection pooling, query optimization, indexing, PITR, Flyway migrations |
| **Spring Boot** | Enterprise application architecture | Modular monolith, DDD boundaries, event-driven design, security, caching, testing strategies |
| **MinIO (S3)** | Storage architecture | Object storage patterns, S3 API, bucket policies, lifecycle rules, pre-signed URLs |
| **Nginx + Cloudflare** | Networking and edge delivery | Reverse proxy routing, TLS, caching, WAF layering, rate limiting, origin protection |
| **GitHub Actions** | CI/CD and DevOps | Pipeline design, matrix builds, caching, secrets management, Docker build/test/deploy workflows |

### Certification Timeline

| Target Month | Certification / Milestone | Preparation Strategy |
|-------------|---------------------------|----------------------|
| Month 3 | GitHub Actions / Docker delivery fluency | Built and shipped through Docker-first CI/CD repeatedly |
| Month 5 | HashiCorp Vault Associate | Solid Vault experience from secret management throughout development |
| Month 7 | Prometheus Certified Associate (PCA) | Built metrics, dashboards, and alerting into the production stack |
| Month 9 | Confluent Kafka Developer | Kafka-based payment and notification flows operational |
| Post-Phase 4 | CKAD / CKA (optional) | Begin only when the Kubernetes migration programme starts |

---

## 9. Document History

| Version | Key Changes |
|---------|-------------|
| **v1.0** | Initial documents created (December 2025) — multiple separate documents |
| **v2.0** | Consolidated from 5 source documents into a single product plan (April 2026) |
| **v3.0** | Complete replan — removed all AI/CV features, new tech stack (React + Vite SPA, Spring Boot, Azure), added 25+ competitor features, 7 missing data models, revised solo-developer roadmap, added DPDPA compliance, testing strategy, and DevOps |
| **v3.1** | Multi-model review (5 AI models) — 22 critical issues fixed including UTC timestamps, identity model, RLS tenant scoping, rotating QR tokens, corrected revenue projections, extended Phase 1a timeline, added security architecture and pre-sprint checklist |
| **v3.2** | Cloud-agnostic architecture pivot — replaced Azure-native services with enterprise open-source tooling (Kafka, Vault, MinIO, Prometheus stack), added SA learning path with certification timeline |
| **v3.3** | Direction alignment — clarified operator positioning, made OpenAPI-first explicit from Phase 1, corrected Phase 1a to 12 sprints, made audit logs append-only |
| **v3.4** | Docker-first delivery pivot — replaced Kubernetes-first planning with Docker Compose across all environments for Phases 1–4, deferred Kubernetes until post-roadmap |
| **v3.5** | Planning-first documentation cleanup — removed implementation logic from planning docs, refreshed platform baseline to Java 25 and Spring Boot 4.0.x |
| **v3.6** | Documentation consolidation — consolidated planning artifacts into the current `/docs` structure |
| **v3.7** | Final review alignment — clarified target-state intent, aligned phase placement for refunds/churn/offline fallback, expanded Phase 4 requirements, and resolved staff booking/RBAC wording inconsistencies |
