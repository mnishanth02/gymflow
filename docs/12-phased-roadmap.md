← [POS & Content](11-module-pos-content.md) | [Index](00-index.md) | [Next](13-integrations.md) →

---

# PART 5: PHASED ROADMAP

## Phase 1a: Core Operations MVP (~5–6 months, 12 sprints)

| Attribute | Value |
|-----------|-------|
| **Developer** | Solo developer |
| **Target** | 5–10 beta gyms |
| **Goal** | Revenue-generating product for single-gym and multi-location operators: members, billing, check-in, dashboard |
| **Architecture** | Modular monolith (Spring Boot) |
| **Deployment** | Docker Engine + Docker Compose across local, CI, dev, staging, and production |
| **Features** | ~35 features |
| **Timeline Risk** | HIGH — 35 features is ambitious for solo dev. Scope cuts to Phase 1b recommended if slipping past Month 5. Priority cuts: M1.2 Bulk Import, M4.4 Auto Splits, M7.2 WebSocket→Polling |

**Phase 1a Planning & Delivery Sequence:**

| Sprint | Focus | Planning Outcome |
|--------|-------|------------------|
| **Sprint 1–2** | Platform Foundation | Confirm tenancy, location hierarchy, shared-account rules, role boundaries, product operating model, and environment expectations for the MVP |
| **Sprint 3–4** | Member Lifecycle | Lock the member journey across onboarding, profile management, membership status, search, access control, check-in/check-out, and location-level ownership |
| **Sprint 5–6** | Billing & Payments | Finalize the end-to-end revenue flow for plans, invoices, collections, settlements, refunds, disputes, offline payments, and tax-compliant billing |
| **Sprint 7–8** | Scheduling, Trainers & Notifications | Confirm how trainer availability, booking lifecycle, session delivery, commission rules, and member communications work together |
| **Sprint 9–10** | Operations Visibility & Self-Service | Define the dashboard, audit trail, onboarding guidance, expiry communication, member self-service expectations, and operator controls |
| **Sprint 11–12** | Validation & Beta Readiness | Validate that pilot gyms can operate end to end, rollout support is defined, and all MVP workflows are ready for live use |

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
- Operator admin refinements for shared accounts and cross-location role assignments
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
- **Architecture evolution review:** decide when payment and notification capabilities should move into separate deployable services based on customer load, team capacity, and operational complexity

**⚠️ Hiring Dependency:** Phase 2 scope (40+ features + microservice extraction + full Kafka consumer migration) requires at minimum 2–3 additional developers. Solo developer cannot sustain this pace while also supporting Phase 1 customers. Budget for first hire by end of Phase 1b.

**Deployment Note:** All roadmap phases remain Docker-first. Kubernetes is intentionally deferred until after Phase 4, once product scope is stable and operational scale clearly requires container orchestration.

---

## Phase 3: Enterprise & Native App (~4–5 months)

| Attribute | Value |
|-----------|-------|
| **Target** | 300–500 gyms (India + SE Asia) |
| **Revenue** | ₹5–8 Cr ARR |
| **Key Additions** | Multi-currency, white-label, native app, public API access, SSO/SAML, advanced franchise controls, content platform |

**Features:**
- M4.14 Stripe Integration (international payments)
- Multi-currency support
- M4.15–M4.17 Invoice Customization, Bulk Invoicing, Chargeback Management
- P7 White-Label Portal (custom branding per gym)
- P8 Multi-Language Support (Hindi, Tamil, Telugu, Kannada)
- P9 Public API Access (external partner access, governance, onboarding, and control model)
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

**See also:** [Feature Summary](18-appendix.md) for feature counts per phase
