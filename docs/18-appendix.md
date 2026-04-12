← [Risk Analysis](17-risk-competitive-analysis.md) | [Index](00-index.md) | [Back to Start](01-executive-summary.md) →

# PART 14: FEATURE SUMMARY

## Total Feature Count: 130+

| Phase | Feature Count | Key Modules |
|-------|--------------|-------------|
| Phase 1a (MVP) | ~35 | Member CRUD, Check-in (online-first QR + phone), Billing, GST Invoicing, Commission Splits, Multi-location Dashboard, Append-only Audit Logs, Notifications (SMS/Email/WhatsApp), PWA, Onboarding Wizard, OpenAPI-first foundation |
| Phase 1b (Polish) | ~18 | Refunds, Dunning, Reports, Export, Waivers, Cancellations, Reschedule, Payment Links |
| Phase 2 (Engagement) | ~40 | Gamification, CRM/Leads, POS, Group Classes, Churn Scoring, Family Accounts, Staff Scheduling, Marketing Automation |
| Phase 3 (Enterprise) | ~25 | Multi-currency, White-label, Native App, Public API Access, SSO/SAML, Advanced Franchise Controls, Content Platform, Accounting Integration |
| Phase 4 (Marketplace) | ~12 | Marketplace, Wearables, Nutrition, AI Chatbot, Ecommerce |

---

# PART 15: KEY USER STORIES

### US1: Gym Owner — Multi-Location Visibility
**As a** gym owner operating one or more locations, **I want to** see all my gym locations' KPIs in one dashboard, **so that** I can make data-driven decisions quickly.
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
- QR code displays in the PWA during normal online use
- Check-in confirmed within 2 seconds
- Expired membership denies access with clear message
- Staff override or phone lookup available for edge cases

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
| 7 | PWA before native app | Faster to ship, works on all devices, and supports installable self-service plus push notifications. Native app lands in Phase 3; offline check-in is not required in Phase 1 |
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
| 22 | One account with multiple roles | A single user identity can hold different roles across gyms/locations, reducing duplicate accounts and matching real operator workflows |
| 23 | One product supports single-gym, multi-location, and franchise operators | Keeps GTM focused on India while allowing advanced franchise economics and white-label controls to arrive later |
| 24 | Audit logs are append-only | Preserves forensic integrity and simplifies compliance reviews. Corrections use compensating events rather than edits |
| 25 | Member deletion retains only minimum audit/compliance/financial details | Reduces privacy risk while preserving legally required records for disputes, taxes, and audits |
| 26 | OpenAPI-first from Phase 1 | Internal APIs, frontend contracts, and future partner APIs all evolve from one versioned specification; public API access is commercialized in Phase 3 |
| 27 | Payment statuses follow modern payment-app conventions | Use one shared enum with pending, authorized, succeeded, failed, canceled, partially_refunded, and refunded; track disputes separately so Phase 1 flows stay aligned across booking, billing, and POS |
| 28 | Java 25 is the backend runtime baseline | Keeps backend development aligned with the current platform baseline and modern JVM capabilities |
| 29 | Spring Boot 4.0.x is the backend framework baseline | Standardizes the product on the current Spring Boot generation, including API versioning, HTTP service client support, and the latest production-ready platform capabilities |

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
| 3.1 | **Multi-model review (5 AI models: Opus 4.6, Sonnet 4.6, GPT Codex 5.3, GPT 5.4, Haiku 4.5).** 22 critical issues fixed: (1) All timestamps → Instant/UTC, (2) `age` → `dateOfBirth`, (3) Added UserAccount identity entity, (4) Added `@Version` optimistic locking, (5) Fixed module boundary (Member→MembershipPlan), (6) Added direct tenant scope columns for RLS (`organizationId` + `gymId` on operational tables, optional `franchiseGroupId` on approved roll-ups), (7) Rotating QR tokens (HMAC, 5-min TTL), (8) Added ShedLock for ACA replicas, (9) Corrected revenue projections (Phase 2: ₹1.5-2.5 Cr, Phase 3: ₹5-8 Cr), (10) Fixed LTV formula for churn, (11) Extended Phase 1a to 5-6 months. **New sections:** RLS Implementation Guide, UserAccount Identity Model, Tax Rules Configuration Engine, Security Architecture (VNet, consent ledger, incident response, erasure strategy, container security, audit PII protection), Pre-Sprint 1 Checklist (12 items), Customer Support Strategy. **Additional fixes:** Gap-free invoice locking strategy, idempotency storage design, webhook replay prevention, CSV injection protection, photo upload security, cash payment fraud controls, SOC 2 evidence from Phase 1, FitnessForce competitive analysis, Phase 2 hiring dependency warning. | Apr 2026 — Multi-model review addressing architecture, business, data, security, and scope findings |
| 3.2 | **Cloud-Agnostic Architecture Pivot.** Replaced all Azure-native managed services with enterprise-standard open-source tooling for Solution Architect learning. Changes: (1) Azure Container Apps → Kubernetes (AKS), (2) Azure Service Bus → Apache Kafka (KRaft + Strimzi), (3) Azure SignalR → Spring WebSocket (STOMP) + Redis pub/sub, (4) Azure Blob Storage → MinIO (S3-compatible), (5) Azure API Management + Front Door → Nginx Ingress + cert-manager + Cloudflare WAF/CDN, (6) Azure Key Vault → HashiCorp Vault (auto-unseal via Azure KV), (7) Azure Monitor + App Insights → Prometheus + Grafana + Loki + Tempo + OpenTelemetry, (8) Bicep → Terraform, (9) Azure Container Registry → GitHub Container Registry. **New sections:** SA Learning Path with certification timeline, K8s namespace strategy, Docker Compose local dev stack, PostgreSQL outbox pattern for Kafka publishing, Vault auto-unseal strategy, Cloudflare WAF integration. **Philosophy:** Cloud-agnostic = portable protocols (JDBC, S3 API, Redis protocol, STOMP) + standard tooling. Azure provides AKS hosting, not application platform. | Apr 2026 — Architecture pivot for SA learning: cloud-agnostic enterprise patterns over Azure-native managed services |
| 3.3 | **Direction alignment update.** Clarified product positioning around single-gym, multi-location, and franchise operators in India; made OpenAPI-first explicit from Phase 1; moved SSO/SAML and public API access to Phase 3 positioning; corrected Phase 1a sprint breakdown to 12 sprints; made audit logs append-only; clarified member deletion retention; removed Phase 1 offline check-in assumption; aligned package and integration positioning with phased delivery. | Apr 2026 — Consistency pass across roadmap, pricing, integrations, risks, and appendix |
| 3.4 | **Docker-First Delivery Pivot.** Replaced Kubernetes-first delivery planning with Docker Engine + Docker Compose across local, CI, dev, staging, and production for Phases 1–4. Changes: (1) AKS/Nginx Ingress/cert-manager assumptions removed from delivery docs, (2) GitHub Actions updated to build/test/deploy with Docker Compose, (3) Security architecture rewritten around Docker network segmentation + host firewalling, (4) Roadmap updated to defer Kubernetes until after all planned phases, (5) Platform learning path updated to focus on Docker-first release engineering before any future Kubernetes migration. | Apr 2026 — Delivery simplification for faster execution and lower solo-developer operational overhead |
| 3.5 | **Planning-first documentation cleanup.** Removed implementation logic from the main planning docs, replaced code/entity/schema sections with module and phase plans, refreshed the platform baseline to Java 25 and Spring Boot 4.0.x, and aligned the product documentation set so `docs/` remains plan-focused while `docs/impl-plan/` continues as the separate engineering execution reference. | Apr 2026 — Documentation governance and current-platform alignment pass |

---

**Document Version:** 3.5 (Planning-First Cleanup + Platform Baseline Refresh)
**Previous Version:** 3.4 (Docker-First Delivery Pivot)

See also: [Executive Summary](01-executive-summary.md), [Phased Roadmap](12-phased-roadmap.md)
