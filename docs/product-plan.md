# GymFlow — Product Plan

> **Version:** 3.7 | **Status:** Active Planning Baseline (Target State) | **Last Updated:** April 2026

---

## 1. Executive Summary

GymFlow is a **multi-tenant gym management SaaS platform** for single-location gyms, multi-location owners, and franchise operators in India. It provides core gym operations — member management, billing, scheduling, check-in, dashboards, and communications — with India-first compliance (GST, DPDPA, DLT).

**Core Differentiators:**

- **India-First Compliance Engine** — Built-in GST/TDS/TCS invoicing, DPDPA data handling, RBI e-mandate readiness, append-only audit logs, and DLT-registered messaging patterns.
- **Operator Model Flexibility** — The same product supports a single gym, a multi-location owner, or a franchise network, with one account able to hold multiple roles across locations.
- **OpenAPI-First Foundation** — APIs are contract-defined from the start so frontend, backend, integrations, and later partner access evolve from the same versioned specification.
- **Modern Payments Operations** — Razorpay-led collections, GST invoicing, and standard payment lifecycle statuses that match modern payment-app expectations for staff and members.
- **Phased Expansion Without Overpromising** — Core operations ship first; CRM, POS, public API access, SSO/SAML, native app, and advanced franchise controls arrive in later phases.

---

## 2. Problem Statement

Indian gym owners, multi-location operators, and franchise teams face:

1. **No operational visibility** — Owners lack real-time KPIs across one or more locations.
2. **Manual billing chaos** — GST compliance, commission splits, and reconciliation done manually.
3. **High member churn** — 60–70% annual churn due to lack of engagement.
4. **Membership abuse** — Expired members accessing gyms without detection.
5. **No lead management** — Walk-in leads and trial members tracked on paper, resulting in poor conversion rates.
6. **Fragmented tools** — Separate tools for billing, scheduling, marketing, and communication with no integration.

---

## 3. Target Market

| Segment | Description |
|---------|-------------|
| **Primary** | Single-location gyms and fitness studios in India (50–500 members) |
| **Secondary** | Multi-location gym owners and franchise operators in India |
| **Long-term** | Regional expansion to Southeast Asia after India fit is proven |

---

## 4. Objectives and Scope

### Product Objectives

1. Deliver a revenue-generating MVP for single-gym and multi-location operators covering members, billing, check-in, and dashboards.
2. Achieve product-market fit with 50–100 paying gyms within Year 1.
3. Expand into CRM, POS, gamification, and enterprise features in subsequent phases.
4. Maintain India-first compliance (GST, DPDPA, DLT) as a foundational advantage.
5. Build on an OpenAPI-first, modular architecture that supports phased scaling.

### In Scope by Phase

| Phase | Scope |
|-------|-------|
| **Phase 1a** | Member CRUD, check-in (QR + phone lookup), billing, GST invoicing, commission splits, multi-location dashboard, audit logs, notifications (SMS/Email/WhatsApp), PWA, onboarding wizard |
| **Phase 1b** | Dunning, reports, exports, digital waivers, cancellations, reschedule, payment links, load testing, security scan |
| **Phase 2** | Gamification, CRM/leads, POS, group classes, refunds and disputes, churn scoring, family accounts, staff scheduling, marketing automation, offline check-in fallback |
| **Phase 3** | Multi-currency, white-label, native app, public API access, SSO/SAML, advanced franchise controls, content platform |
| **Phase 4** | Trainer marketplace, wearable integrations, nutrition tracking, AI chatbot, ecommerce |

### Explicitly Out of Scope

- AI/CV/face-recognition features (removed by decision — see Key Decisions Log)
- Offline-first check-in for Phase 1a-1b (online-first in Phase 1; planned for Phase 2 as an operational resilience enhancement)
- Kubernetes orchestration (deferred until post-Phase 4)
- HIPAA compliance (not required for India market)

---

## 5. Stakeholders

### Development Team

| Phase | Team Composition |
|-------|-----------------|
| **Phase 1a–1b** | Solo developer |
| **Phase 2+** | Solo developer + 2–3 additional developers (hiring required by end of Phase 1b) |

### Target Users by Role

| Role | Primary Needs |
|------|--------------|
| **Gym Owner** | Multi-location KPI visibility, revenue oversight, compliance reporting |
| **Manager** | Session accountability, staff coordination, churn prevention |
| **Trainer** | Transparent earnings, schedule management, client tracking |
| **Staff** | Quick check-in, member-facing booking creation, cash payment recording, walk-in lead capture (front desk operations) |
| **Manager** *(accounting functions)* | GST/TDS reports, settlement reconciliation, export capabilities |
| **Member** | Seamless access, auto-renewal, engagement/gamification, self-service |

---

## 6. Phased Roadmap and Milestones

### Phase 1a: Core Operations MVP

| Attribute | Value |
|-----------|-------|
| **Duration** | ~5–6 months (12 sprints) |
| **Developer** | Solo developer |
| **Features** | ~35 features |
| **Target** | 5–10 beta gyms |
| **Architecture** | Modular monolith (Spring Boot) |
| **Deployment** | Docker Engine + Docker Compose across local, CI, dev, staging, and production |

**Sprint Breakdown:**

| Sprint | Focus | Outcome |
|--------|-------|---------|
| Sprint 1–2 | Platform Foundation | Confirm tenancy, location hierarchy, shared-account rules, role boundaries, operating model |
| Sprint 3–4 | Member Lifecycle | Lock member journey: onboarding, profile, membership status, search, access control, check-in/check-out |
| Sprint 5–6 | Billing & Payments | Finalize revenue flow: plans, invoices, collections, settlements, and tax-compliant billing |
| Sprint 7–8 | Scheduling, Trainers & Notifications | Confirm trainer availability, booking lifecycle, commission rules, member communications |
| Sprint 9–10 | Operations Visibility & Self-Service | Define dashboard, audit trail, onboarding guidance, expiry communication, member self-service |
| Sprint 11–12 | Validation & Beta Readiness | Validate pilot gyms can operate end-to-end, rollout support defined, all MVP workflows ready |

**Timeline Risk:** HIGH — 35 features is ambitious for a solo developer. Priority scope cuts to Phase 1b recommended if slipping past Month 5: M1.2 Bulk Import, M4.4 Commission Splits — defer automated splits to Phase 1b, M7.2 Live KPI Cards — use polling instead of WebSocket in Phase 1a.

### Phase 1b: Revenue Polish

| Attribute | Value |
|-----------|-------|
| **Duration** | ~2–3 months |
| **Features** | ~14-18 features |
| **Target** | 20–50 gyms |

**Key Features:** Failed payment retry/dunning, settlement reports, prorated billing, payment links, basic reports (revenue, members, attendance, bookings), PDF/Excel export + GSTR-1, trainer onboarding workflow, booking cancellation with penalties, reschedule, no-show handling, member session confirmation, digital waivers and contracts, notification templates, membership plan enhancements (freeze policy, promo pricing), load testing (k6), security scan (OWASP ZAP).

### Phase 2: Engagement + CRM + POS

| Attribute | Value |
|-----------|-------|
| **Duration** | ~4–5 months |
| **Features** | ~40-45 features |
| **Target** | 100–200 gyms |
| **Revenue Target** | ₹1.5–2.5 Cr ARR |

**Key Features:** Full gamification (points, badges, leaderboards, challenges, streaks, rewards, referral), lead capture and CRM pipeline, trial passes, marketing automation, POS + inventory, group classes with waitlist, refund and dispute workflow, churn risk scoring, family accounts, staff scheduling and time clock, advanced charts and custom reports, offline check-in fallback.

> ⚠️ **Hiring Dependency:** Phase 2 scope (40+ features + selective service extraction) requires at minimum 2–3 additional developers. Solo developer cannot sustain this pace while supporting Phase 1 customers. Budget for first hire by end of Phase 1b.

### Phase 3: Enterprise & Native App

| Attribute | Value |
|-----------|-------|
| **Duration** | ~4–5 months |
| **Features** | ~25 features |
| **Target** | 300–500 gyms (India + SE Asia) |
| **Revenue Target** | ₹5–8 Cr ARR |

**Key Features:** Stripe integration (international payments), multi-currency support, invoice customization, white-label portal, multi-language support (Hindi, Tamil, Telugu, Kannada), public API access, webhook management, SSO/SAML enterprise auth, Zapier integration, native mobile app (React Native — iOS + Android), workout program builder, video library, virtual classes, corporate wellness dashboard, QuickBooks/Tally accounting integration.

### Phase 4: Marketplace & Wellness

| Attribute | Value |
|-----------|-------|
| **Duration** | ~4–5 months |
| **Features** | ~12+ features |
| **Target** | 1,000+ gyms |
| **Revenue Target** | ₹40–60 Cr ARR |

**Key Features:** Trainer marketplace (cross-gym trainer discovery), wearable integrations (Garmin, Apple Watch, Fitbit, Mi Band), Wellhub/Gympass/ClassPass marketplace integration, nutrition tracking and meal plan suggestions, merchandise/ecommerce store, AI chatbot for member support, heart-rate monitoring integrations (Spivi, AccuroFit), equipment tracking and maintenance scheduling, plus adjacent wellness expansion such as assessments, partner offers, and subscription commerce.

**Deployment Note:** All roadmap phases remain Docker-first. Kubernetes is intentionally deferred until after Phase 4.

---

## 7. Release Strategy

| Stage | Timeline | Gyms | Approach |
|-------|----------|------|----------|
| **Beta** | Month 1–6 | 5–10 | Free/discounted pilot, focused on single-gym and small multi-location operators |
| **Soft Launch** | Month 7–9 | 20–50 | Starter + Growth tiers, city-focused (Bangalore, Mumbai, Delhi) |
| **Growth** | Month 10–12 | 50–100 | Broader India rollout, referral program, pre-sell Pro/Enterprise roadmap |

**City-Focused Approach:** Launch begins in Tier 1 cities with direct sales targeting gym chains with 3+ locations, supplemented by content marketing (Hindi + English), partner/reseller networks, and industry events.

---

## 8. Success Metrics

### Phase 1 MVP Metrics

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

## 9. Business Model and Revenue

### Pricing Tiers

| Tier | Price | Target | Key Features | Transaction Fee |
|------|-------|--------|-------------|-----------------|
| **Starter** | ₹3,999/mo | 1 gym (up to 300 members) | Member management, billing, check-in, basic dashboard, SMS/Email/WhatsApp | 2% |
| **Growth** | ₹7,999/mo + ₹2K/gym | 2–5 gyms / multi-location owners | + Multi-location dashboard, commission splits, reports/exports, shared-account admin controls | 1.5% |
| **Pro** | ₹19,999/mo + ₹1.5K/gym | 6–20 gyms / regional chains | + CRM, POS, gamification, advanced analytics; custom integrations and native app access in Phase 3 | 1% |
| **Enterprise** | Custom (₹40K+/mo) | 20+ gyms / franchise networks | + White-label, dedicated support, SLA; SSO/SAML, public API access, franchise royalty tracking in Phase 3 | 0.5% |

**Phase mapping:** Starter and Growth are sellable after Phase 1/1b. Pro expands in Phase 2 with native app access in Phase 3. Enterprise capabilities (SSO/SAML, public API, white-label, franchise royalty) land in Phase 3.

### Add-ons

| Add-on | Availability | Price |
|--------|-------------|-------|
| Content Platform | Phase 3 | ₹2,000/mo |
| Marketing Automation | Phase 2 | ₹1,500/mo |
| Zapier/API Premium | Phase 3 | ₹1,000/mo |

### Unit Economics

| Metric | Value | Notes |
|--------|-------|-------|
| CAC (Customer Acquisition Cost) | ₹15,000–25,000 | ₹15K optimistic; ₹25K realistic for India B2B SaaS |
| Monthly Subscription (avg) | ₹6,000 | Weighted average across Starter/Growth tiers |
| Monthly Transaction Fees (avg) | ₹1,500 | Based on ₹3L monthly GMV per gym × 0.5% avg fee |
| Total Monthly Revenue per Gym | ₹7,500 | |
| Annual Revenue per Gym | ₹90,000 | |
| Expected Customer Lifetime | 20 months | At 5% monthly churn |
| **LTV (Lifetime Value)** | **₹1,50,000** | ₹7,500 × 20 months |
| **LTV:CAC Ratio** | **6:1 to 10:1** | Healthy (>3:1 is standard for SaaS) |
| Payback Period | 2–3.3 months | Varies with CAC assumption |

### Revenue Projections

| Year | Paying Gyms | Avg Revenue/Gym | ARR | Gross Margin |
|------|-------------|-----------------|-----|-------------|
| Year 1 | 50–100 | ₹72K | ₹36L–72L | 65% |
| Year 2 | 200–300 | ₹90K | ₹1.8–2.7 Cr | 70% |
| Year 3 | 500–700 | ₹1.1L | ₹5.5–7.7 Cr | 75% |
| Year 5 | 1,500–2,000 | ₹1.3L | ₹19.5–26 Cr | 78% |

> **Note:** Year 3+ projections assume successful international expansion (SE Asia) and upsell to Growth/Pro tiers. India-only scenario: Year 3 ARR ~₹4–5 Cr. Validate quarterly against actual conversion and upsell rates.

### Revenue Mix

| Stream | Percentage |
|--------|------------|
| Subscription (Base) | 70% |
| Transaction Fees | 20% |
| Professional Services (onboarding, migration) | 5% |
| Premium Support | 3% |
| Add-ons | 2% |

---

## 10. Go-to-Market Strategy

### Channel Breakdown

| Channel | Target % | Approach |
|---------|----------|----------|
| Direct Sales | 35% | Target gym chains with 3+ locations in Tier 1 cities |
| Content Marketing | 30% | Blog, YouTube (Hindi + English), Instagram Reels, WhatsApp community |
| Partner/Reseller Network | 25% | Franchise consultants, gym equipment vendors, POS vendors |
| Industry Events | 10% | India Fitness Expo, Fittech Summit, local gym owner meetups |

**Key Partners:** India Fitness Federation, gym consulting firms, equipment vendors (Technogym, Star Trac distributors).

### Launch Phases

1. **Beta (Month 1–6):** 5–10 gyms, free/discounted pilot, focused on single-gym and small multi-location operators.
2. **Soft Launch (Month 7–9):** 20–50 gyms, Starter + Growth tiers, city-focused (Bangalore, Mumbai, Delhi).
3. **Growth (Month 10–12):** 50–100 gyms, broader India rollout, referral program, pre-sell Pro/Enterprise roadmap where relevant.

---

## 11. Customer Support Strategy

| Tier | Support Channel | Response SLA | Hours |
|------|----------------|-------------|-------|
| **Starter** | WhatsApp group + Knowledge base + Email | < 24 hours | Business hours (IST) |
| **Growth** | WhatsApp group + Email + Priority queue | < 8 hours | Business hours (IST) |
| **Pro** | Dedicated WhatsApp + Email + Screen share | < 4 hours | Extended hours |
| **Enterprise** | Dedicated account manager + Phone + Slack | < 1 hour | 24/7 |

**Additional Support Channels:**

- Self-serve knowledge base with video tutorials (Hindi + English)
- WhatsApp community for peer support (gym owners helping each other)
- In-app contextual help tooltips
- Monthly "office hours" video calls for beta/early customers
- **Phase 2+:** WhatsApp chatbot for FAQ automation, ticketing system (Freshdesk/Intercom)

---

## 12. Risks and Mitigation

### Technical Risks

| Risk | Impact | Probability | Mitigation |
|------|--------|-------------|------------|
| Payment gateway failures | High | Low | Retry logic (4 attempts), webhook dead-letter queue, manual cash entry fallback |
| Data breaches | Critical | Low | AES-256 encryption, Cloudflare WAF, HashiCorp Vault, RLS isolation, Docker network segmentation + host firewall, SOC 2 audit |
| PostgreSQL scaling limits | Medium | Low | Read replicas for analytics, connection pooling (PgBouncer), query optimization |
| Docker/host operations complexity | Medium | Medium | Versioned Docker Compose files, immutable image tags, host hardening baseline, backup/restore runbooks |
| Internet outage at gym | Medium | Medium | Online-first with phone-number lookup/manual override, hotspot backup, outage SOPs |
| Single point of failure (solo dev) | High | Medium | Comprehensive documentation, IaC (reproducible infra), automated CI/CD |
| Kafka operational overhead | Medium | Medium | Compose-managed KRaft brokers, explicit topic creation only, consumer lag monitoring via Prometheus |
| Vault bootstrap/recovery failure | Medium | Low | Raft snapshots, secure recovery key storage, documented restore runbooks |
| Docker host patching/release drift | Medium | Low | Blue/green Compose deploys, regular patch windows, image pinning, host snapshots before major upgrades |

### Market Risks

| Risk | Impact | Probability | Mitigation |
|------|--------|-------------|------------|
| Competitive pressure (Mindbody/Glofox) | Medium | High | India-first pricing, WhatsApp-native, GST compliance, local language support |
| Low adoption by gym owners | High | Medium | Free beta, onboarding in < 30 min, video tutorials, WhatsApp support group |
| Gym closures / economic downturn | Medium | Low | Diversify to sports clubs + yoga studios + CrossFit boxes, flexible pricing |

### Operational Risks

| Risk | Impact | Probability | Mitigation |
|------|--------|-------------|------------|
| Solo dev burnout / availability | High | Medium | Modular monolith (simpler ops), automated CI/CD, docs for onboarding new devs |
| Support scaling | Medium | Medium | Self-serve knowledge base, WhatsApp FAQ bot, video tutorials |
| Complex onboarding | Medium | Low | 30-min onboarding wizard, skip-and-return-later, contextual help |
| GST/compliance changes | Low | Low | Quarterly compliance review, configurable tax engine, tax consultant on retainer |
| Deletion/retention policy drift | High | Low | Append-only audit logs, documented anonymization rules, minimum audit/compliance/financial data retention, periodic compliance reviews |

---

## 13. Competitive Analysis

### Competitors Overview

**Global:** Mindbody, Glofox (ABC Fitness), GymMaster, Zen Planner, PushPress, Wodify, EZFacility, Vagaro, WellnessLiving, Gymdesk, Perfect Gym, Trainerize (ABC), Exercise.com

**India-Specific:** FitnessForce, FitBudd

> **India Note:** FitnessForce is an established Indian gym management platform with GST support. GymFlow differentiates via WhatsApp-native engagement, real-time commission splits (Razorpay Route), gamification engine, and modern tech stack (SPA + PWA vs. legacy architecture). FitBudd focuses on personal trainer branding/app building — not direct gym management competition.

### GymFlow Competitive Advantages

1. **India-first GST/TDS/TCS compliance** — No competitor offers built-in Indian tax compliance at this depth.
2. **WhatsApp-native notifications** — Primary engagement channel, not an afterthought.
3. **Automated commission splits** (Razorpay Route) — Real-time settlement, not end-of-month.
4. **Member session confirmation** — Lightweight fraud prevention via member confirmation flow.
5. **Lower price point for India market** — ₹3,999/mo vs. $100+/mo for Mindbody.

### Feature Parity (Planned)

| Feature | Phase | Matches |
|---------|-------|---------|
| CRM / Lead Pipeline | Phase 2 | Glofox, Wodify, WellnessLiving |
| POS / Retail | Phase 2 | GymMaster, EZFacility |
| Gamification | Phase 2 | WellnessLiving, Trainerize |
| Group Classes + Waitlist | Phase 2 | All competitors |
| Digital Waivers | Phase 1b | Wodify, EZFacility |
| Native Mobile App | Phase 3 | 10+ competitors |
| Public API + SSO/SAML | Phase 3 | Enterprise expectations |
| Workout Program Builder | Phase 3 | Trainerize, Exercise.com |

### Competitive Gaps to Monitor

| Gap | Competitor | Evaluate In |
|-----|-----------|-------------|
| Reserve with Google | WellnessLiving | Phase 3 |
| AI front desk receptionist | WellnessLiving (CAASI) | Phase 4 |
| Book-a-Spot studio layout | WellnessLiving | Phase 3 |
| Workout marketplace | Wodify | Phase 4 |
| HIPAA compliance | WellnessLiving | Not required for India market |

---

## 14. Key Decisions Log

| # | Decision | Rationale |
|---|----------|-----------|
| 1 | Remove all AI/CV/face-recognition features | Removes biometric compliance burden, simplifies scope |
| 2 | Spring Boot modular monolith first, microservices later | Solo developer cannot manage 10+ services; clean modules enable extraction at scale |
| 3 | Cloud-agnostic, Docker-first hosting | Portable open-source tooling (Docker, Kafka, Vault, MinIO, Prometheus) across all phases; Azure provides Linux hosts and managed PostgreSQL only |
| 4 | React SPA (not SSR/Next.js) | Dashboard is auth-protected, no SEO needed; Spring Boot owns API; simpler architecture |
| 5 | PostgreSQL over Convex | No vendor lock-in, SQL querying power, RLS for multi-tenant, full-text search, JSONB flexibility |
| 6 | WhatsApp as P0 notification channel | India market requires it — 500M+ users; primary engagement and transaction channel |
| 7 | PWA before native app | Faster to ship, works on all devices, supports installable self-service plus push notifications; native app in Phase 3 |
| 8 | Member session confirmation (vs. AI verification) | Lightweight fraud prevention; member confirms session via WhatsApp tap |
| 9 | CRM/POS in Phase 2, not Phase 1 | Phase 1 focuses on core ops + revenue; CRM/POS adds complexity before product-market fit |
| 10 | Commission default: 50% gym / 50% trainer | Standardized; configurable per gym, per trainer, and per plan |
| 11 | Flyway for migrations | SQL-first, simpler than Liquibase, widely adopted with Spring Boot |
| 12 | Cursor-based pagination | Consistent performance at scale vs. offset pagination |
| 13 | Apache Kafka for external events from Day 1 | Payment webhooks and notifications need reliable processing with DLTs and replay; PostgreSQL outbox pattern prevents dual-write |
| 14 | Docker Compose for environment orchestration | Same container model across local, CI, dev, staging, and production with minimal ops overhead |
| 15 | HashiCorp Vault for secrets management | Enterprise standard; dynamic secrets, audit logging, fine-grained policies; runs as Docker service |
| 16 | MinIO for object storage | S3-compatible API; can swap to Azure Blob, AWS S3, or GCS with zero code change |
| 17 | Prometheus + Grafana + Loki + Tempo for observability | Full CNCF observability stack via Docker Compose; OpenTelemetry SDK in Spring Boot |
| 18 | Nginx reverse proxy + Cloudflare for edge | Nginx handles container routing; Cloudflare adds WAF, DDoS protection, CDN, and edge caching |
| 19 | Defer Kubernetes until post-roadmap scale-up | Docker Compose is sufficient for Phases 1–4 |
| 20 | Spring WebSocket (STOMP) over managed realtime services | Built into Spring Boot, no external dependency; Redis pub/sub for multi-instance fanout |
| 21 | PostgreSQL Outbox Pattern for event reliability | Prevents dual-write problem; events written to outbox table in same transaction, then polled to Kafka |
| 22 | One account with multiple roles | Single user identity holds different roles across gyms/locations; reduces duplicate accounts |
| 23 | One product supports single-gym, multi-location, and franchise operators | Keeps GTM focused on India; advanced franchise economics arrive later |
| 24 | Audit logs are append-only | Preserves forensic integrity; corrections use compensating events rather than edits |
| 25 | Member deletion retains only minimum audit/compliance/financial details | Reduces privacy risk while preserving legally required records |
| 26 | OpenAPI-first from Phase 1 | Internal APIs, frontend contracts, and future partner APIs evolve from one versioned specification |
| 27 | Payment statuses follow modern payment-app conventions | Shared enum with standard statuses; disputes tracked separately |
| 28 | Java 25 is the backend runtime baseline | Current platform baseline with modern JVM capabilities |
| 29 | Spring Boot 4.0.x is the backend framework baseline | Current Spring Boot generation with API versioning and HTTP service client support |

---

## 15. Key User Stories

**US1: Gym Owner — Multi-Location Visibility**
As a gym owner operating one or more locations, I want to see all my locations' KPIs in one dashboard, so that I can make data-driven decisions quickly.
- Dashboard loads within 2 seconds; real-time KPI updates; location switcher with aggregate view; export functionality.

**US2: Manager — Session Accountability**
As a gym manager, I want members to confirm their PT sessions actually happened, so that I can ensure commission payments are accurate.
- WhatsApp/push notification after session; one-tap confirmation; "No" flags for review; full audit trail.

**US3: Trainer — Transparent Earnings**
As a personal trainer, I want to see my earnings in real-time with exact commission breakdown, so that I trust the payment system.
- Daily earnings dashboard; gross/net breakdown with GST, TDS, TCS; settlement within T+1 via Razorpay Route.

**US4: Member — Engaging Experience**
As a gym member, I want to earn points for workouts and compete with friends, so that I stay motivated.
- Points awarded after check-in; badges at milestones; leaderboard in PWA; rewards redeemable for credits/sessions.

**US5: Member — Seamless Access**
As a gym member, I want to check in quickly using my phone, so that I have a frictionless entry experience.
- QR code in PWA; check-in confirmed within 2 seconds; expired membership denied with clear message; staff override available.

**US6: Member — Auto-Renewal**
As a gym member, I want to automatically renew my membership, so that I don't lose access.
- RBI-compliant auto-debit mandate; pre-debit WhatsApp notification 24 hours before; retry on failure; GST-compliant invoice.

**US7: Super Admin — Tax Compliance**
As a super admin, I want to ensure GST/TDS compliance for all transactions, so that clients avoid tax audits.
- GSTR-1 reports auto-generated monthly; TDS/TCS calculated automatically; compliance report exportable for CA.

**US8: Manager — Churn Prevention**
As a location manager, I want to identify at-risk members and take action, so that I reduce churn.
- Daily churn risk score (rule-based); high-risk auto-flagged on dashboard; bulk WhatsApp/SMS campaigns; track intervention effectiveness.

**US9: Staff — Quick Front Desk Operations**
As front desk staff, I want to check in members, record cash payments, and handle walk-in leads quickly.
- Phone number check-in in < 3 keystrokes; cash payment with receipt; walk-in lead capture in 30 seconds; today's schedule at a glance.

**US10: Gym Owner — Fast Onboarding**
As a new gym owner, I want to set up GymFlow and be operational within 30 minutes.
- Guided 7-step onboarding wizard; CSV import for existing members; Razorpay connect in 2 clicks; first check-in within 30 minutes of signup.

**US11: Staff — Fast Booking Support**
As front desk staff, I want to create bookings for members at the desk or over the phone, so that members can secure sessions even when they need operator assistance.
- Staff creates bookings within assigned gym scope; availability and conflict rules are enforced; confirmation reaches both trainer and member; all staff-created bookings are auditable.

---

## 16. Dependencies

### External Dependencies

| Dependency | Purpose | Phase |
|-----------|---------|-------|
| **Razorpay** | Payment gateway, Route (commission splits), e-mandate | Phase 1a |
| **Stripe** | International payments | Phase 3 |
| **WhatsApp Business API** | Primary notification channel | Phase 1a |
| **SMS Provider (DLT-registered)** | Transactional SMS | Phase 1a |
| **Email Provider** | Transactional email | Phase 1a |
| **Auth Provider** | Identity and authentication | Phase 1a |
| **Cloudflare** | WAF, DDoS protection, CDN, edge caching | Phase 1a |
| **Zapier** | Third-party integration platform | Phase 3 |
| **QuickBooks/Tally** | Accounting integration | Phase 3 |

### Internal Dependencies

| Dependency | Details |
|-----------|---------|
| **Hiring for Phase 2** | Minimum 2–3 additional developers required; budget for first hire by end of Phase 1b |
| **Certification Timeline** | GitHub Actions/Docker fluency (Month 3), Vault Associate (Month 5), Prometheus Certified Associate (Month 7), Confluent Kafka Developer (Month 9) |

### Pre-Sprint Readiness

Before major delivery starts, confirm:

- [ ] Payment provider readiness (Razorpay sandbox and production accounts)
- [ ] WhatsApp and SMS compliance onboarding (DLT registration)
- [ ] Identity provider readiness
- [ ] Hosted environment availability
- [ ] Domain and DNS readiness
- [ ] Repository and CI baseline availability
- [ ] Legal and business prerequisites for live payments or regulated messaging

---

## 17. Planning Principles

GymFlow follows a planning-first approach: the operating model (tenancy, roles, hierarchy) is locked before feature behavior is designed, core lifecycle flows (member, billing, scheduling, communication) are established next, and growth modules (CRM, POS, gamification, enterprise) are sequenced only after the operational core is stable. Every phase must have its scope, data flows, dependencies, and success criteria documented before implementation begins.

For the complete planning sequence, pre-build requirements, and release checklist, see [team-and-process.md](team-and-process.md#2-planning-process).

---

## 18. Document History

| Version | Change Summary |
|---------|---------------|
| 1.0 | Initial documentation created |
| 2.0 | Consolidated from 5 sources into unified plan |
| 3.0 | Major replan — removed AI/CV features, new tech stack, added 25+ competitor features, 7 missing data models, revised roadmap |
| 3.1 | Multi-model review (5 AI models) — 22 critical issues fixed, added RLS, UserAccount model, tax handling, security hardening, pre-sprint checklist |
| 3.2 | Cloud-agnostic architecture pivot — replaced Azure-native with enterprise open-source stack (Kafka, Vault, MinIO, Prometheus) |
| 3.3 | Direction alignment — clarified positioning, made OpenAPI-first explicit, repositioned SSO/API to Phase 3 |
| 3.4 | Docker-first delivery pivot — replaced Kubernetes-first with Docker Compose for Phases 1–4, deferred Kubernetes to post-Phase 4 |
| 3.5 | Planning-first cleanup — removed implementation logic from planning docs, aligned to Java 25 and Spring Boot 4.0.x baseline |
| 3.6 | Documentation consolidation — consolidated 22 source docs into 4 organized files, added model comparison review |
| 3.7 | Final review alignment — clarified docs as target-state planning baseline, moved refunds/churn/offline fallback to canonical Phase 2 placement, expanded Phase 4 requirements, and aligned RBAC wording for staff-assisted bookings |

## 19. Model Comparison Review

This section evaluates three AI models for their fit across GymFlow's development lifecycle — from daily coding to milestone architecture reviews. The goal is to establish a clear model policy so the solo developer (and future team) can pick the right tool for each task type.

### 19.1 Claude Opus 4.6

Anthropic's most capable reasoning model.

**Capabilities affecting the plan:**
Excellent at complex multi-step reasoning, code generation, and architecture design. Can handle large context windows for reviewing entire codebase sections. Strong at identifying edge cases and security vulnerabilities. Excellent for OpenAPI spec generation and validation.

**Recommended usage:**
Architecture reviews, security audits, complex refactoring, API design validation, compliance analysis (DPDPA, GST rules), database schema reviews, and generating comprehensive test scenarios.

**Potential risks/limitations:**
Higher latency and cost per request. May over-engineer solutions for simple tasks. Extended thinking can slow iteration cycles. Token costs for large codebase analysis add up.

**Milestone/scope impact:**
Well-suited for Phase 1a architecture decisions where getting foundations right is critical. Can accelerate security and compliance reviews. May slow down rapid prototyping if used for every task.

### 19.2 Claude Sonnet 4.6

Anthropic's balanced model optimized for daily coding work.

**Capabilities affecting the plan:**
Fast, reliable code generation and review. Good at routine CRUD operations, test writing, and refactoring. Strong TypeScript/Java support. Excellent for daily development tasks and PR reviews.

**Recommended usage:**
Primary development assistant for feature implementation, bug fixing, code reviews, test generation, documentation updates, and routine development tasks across all phases.

**Potential risks/limitations:**
May miss subtle architectural issues that Opus would catch. Less thorough on complex security analysis. May not fully reason through multi-step compliance requirements.

**Milestone/scope impact:**
Ideal for sustaining development velocity across all phases. Keeps iteration speed high. Pair with Opus reviews at key milestones (end of each sprint pair) for architecture validation.

### 19.3 GPT 5.4

OpenAI's latest model.

**Capabilities affecting the plan:**
Strong general-purpose coding and reasoning. Good at generating boilerplate and standard patterns. Competitive on common framework tasks (Spring Boot, React). Strong at natural language documentation.

**Recommended usage:**
Alternative perspective on architecture decisions, documentation generation, brainstorming business logic, generating marketing/support content, and as a second opinion on complex design choices.

**Potential risks/limitations:**
Different coding style conventions may cause inconsistency if mixed with Claude-generated code. May suggest different patterns/libraries than the established tech stack. Context window management differs.

**Milestone/scope impact:**
Valuable as a cross-check during Phase 1a foundation decisions. Can provide diversity of thought on architecture choices. Should not be the primary coding assistant to maintain codebase consistency.

### 19.4 Recommended Model Strategy

| Use Case | Recommended Model | Rationale |
|----------|------------------|-----------|
| Daily feature development | Sonnet 4.6 | Speed + quality balance for routine work |
| Architecture reviews | Opus 4.6 | Deep reasoning for foundational decisions |
| Security/compliance audit | Opus 4.6 | Thorough analysis of DPDPA, GST, RBI rules |
| OpenAPI spec generation | Opus 4.6 or Sonnet 4.6 | Contract accuracy is critical |
| Test generation | Sonnet 4.6 | Fast, reliable test code |
| Code review (PRs) | Sonnet 4.6 | Quick turnaround for daily PRs |
| Documentation writing | Any model | All capable at doc generation |
| Second opinion / cross-check | GPT 5.4 | Diversity of perspective |
| Complex debugging | Opus 4.6 | Multi-step reasoning through issues |
| Rapid prototyping | Sonnet 4.6 | Fast iteration, good enough quality |

### 19.5 Key Risks Across All Models

- Over-reliance on AI-generated code without manual review
- Consistency drift if switching between models mid-feature
- Security-sensitive code (auth, payments, tenant isolation) should always get human review regardless of model
- AI models may not have up-to-date knowledge of Java 25 / Spring Boot 4.0.x specific APIs
- Indian compliance rules (DPDPA, GST amendments, DLT) may not be fully current in any model's training data

### 19.6 Recommended Mitigations

- Establish a "model policy" per task type (see strategy table in §19.4)
- Always use Opus 4.6 for milestone architecture reviews
- Human review mandatory for security, payments, and multi-tenant isolation code
- Maintain a compliance checklist updated from official sources (not model knowledge)
- Use contract tests and CI validation to catch model-generated errors early
