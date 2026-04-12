← [Index](00-index.md) | [Executive Summary](01-executive-summary.md) →

---

# GymFlow — Foundation Planning Sequence

## Document Information

| Attribute | Value |
|-----------|-------|
| **Purpose** | Foundation planning reference for sequencing GymFlow work without prescribing coding or implementation logic |
| **Covers** | Pre-build planning decisions needed before feature delivery begins |
| **Status** | Active planning baseline |
| **References** | [Architecture](02-architecture-tech-stack.md), [Roadmap](12-phased-roadmap.md), [DevOps](16-testing-devops.md) |

---

## 1. Planning Principles

This document is intentionally limited to planning concerns. It should be used to confirm:

1. **Feature coverage** — every core business capability is represented in the plan.
2. **Architecture alignment** — each phase respects the target product architecture and operating model.
3. **Data flow clarity** — the movement of data between users, modules, and external systems is understood before delivery starts.
4. **Dependency awareness** — upstream decisions are made before downstream features depend on them.
5. **Implementation order** — features are sequenced so each phase produces a usable business outcome.

This document must **not** be treated as a coding guide, repository blueprint, or source of implementation logic.

---

## 2. What Must Be Defined Before Building

| Planning Area | Questions to Answer Before Delivery Starts |
|---------------|---------------------------------------------|
| **Business Scope** | Which operator types are in scope first: single gym, multi-location, franchise? |
| **Tenant Model** | How are organizations, gyms, locations, and shared users represented conceptually? |
| **Role Model** | Which roles exist, what can they do, and where do cross-location permissions apply? |
| **Member Lifecycle** | How does a member move from lead/trial to active, expiring, expired, renewed, paused, or churned? |
| **Trainer & Staff Operations** | How are people onboarded, assigned, scheduled, evaluated, and paid? |
| **Booking & Capacity** | How are slots created, confirmed, rescheduled, cancelled, waitlisted, and completed? |
| **Billing & Collections** | How are plans, invoices, payments, settlements, refunds, and dues tracked end to end? |
| **Communication** | Which events must trigger SMS, email, WhatsApp, push, or in-app notifications? |
| **Operational Visibility** | Which KPIs, reports, and audit trails are required to run a gym or franchise effectively? |
| **Compliance & Risk** | Which tax, privacy, access, and audit controls are mandatory from the start? |
| **Delivery Readiness** | What must be true before beta launch, rollout expansion, and later enterprise phases? |

---

## 3. Planning Sequence

The sequence below defines the order in which GymFlow should be planned and then implemented.

### Step 1 — Define the Operating Model

**Goal:** lock the business structure before planning feature behavior.

- Confirm supported business types for the first release.
- Define the hierarchy between organization, gym, and location.
- Clarify whether user accounts can span multiple gyms and roles.
- Document owner, manager, trainer, receptionist, accountant, and member responsibilities.

**Primary data flow to validate:**
Organization setup → gym/location setup → user assignment → role-based access → operational ownership

**Why it comes first:** every downstream module depends on the tenant and access model.

---

### Step 2 — Define Core Member Lifecycle Flows

**Goal:** establish the main customer-facing lifecycle for the product.

- Member onboarding and profile management
- Membership plans and status changes
- Search, access validation, and check-in/check-out
- Expiry, renewal, pause, waiver, and self-service touchpoints

**Primary data flow to validate:**
Lead or signup → member record → membership activation → access/check-in events → renewal or expiry outcomes

**Why it comes second:** members are central to billing, scheduling, engagement, and reporting.

---

### Step 3 — Define Revenue and Payment Flows

**Goal:** ensure the commercial model is completely understood before expanding feature breadth.

- Plan catalog and pricing rules
- Invoice lifecycle
- Payment capture and status tracking
- Offline and cash collections
- Refund, dispute, retry, and settlement expectations
- Tax and invoice compliance requirements

**Primary data flow to validate:**
Membership or service purchase → invoice generation → payment collection → settlement/reconciliation → reporting

**Why it comes third:** revenue operations determine whether the MVP can support live customers.

---

### Step 4 — Define Scheduling and Staff Coordination

**Goal:** align service delivery around trainers, staff, availability, and bookings.

- Trainer profile and availability model
- Session booking lifecycle
- Cancellation, reschedule, no-show, and completion rules
- Staff coordination and schedule visibility

**Primary data flow to validate:**
Trainer availability → booking request → confirmation → reminder → session completion → payout/reporting impact

**Why it comes fourth:** scheduling depends on member, role, and billing foundations already being clear.

---

### Step 5 — Define Communication and Engagement Triggers

**Goal:** map the product events that require communication or engagement actions.

- Booking confirmations and reminders
- Payment receipts and dues reminders
- Expiry alerts and retention prompts
- In-app, push, SMS, email, and WhatsApp channel priorities
- Gamification and loyalty touchpoints in later phases

**Primary data flow to validate:**
Business event → notification decision → channel selection → delivery status → user response

**Why it comes fifth:** communication should follow real business events, not lead them.

---

### Step 6 — Define Operational Visibility and Control

**Goal:** make sure the platform can be run, monitored, and audited by operators.

- Dashboard KPIs for owners and managers
- Audit visibility for critical actions
- Reports for revenue, attendance, trainers, bookings, and churn
- Onboarding progress and configuration readiness

**Primary data flow to validate:**
Operational events → aggregated metrics → dashboards/reports → management decisions

**Why it comes sixth:** visibility becomes useful only after the underlying workflows are defined.

---

### Step 7 — Define Growth Modules

**Goal:** sequence the non-core expansion capabilities after the operational core is stable.

- CRM and lead capture
- Marketing automation and promotions
- POS and inventory
- Content, workout programs, and virtual experiences
- Franchise and enterprise-specific capabilities

**Primary data flow to validate:**
Lead or campaign activity → conversion → service or product sale → retention and upsell workflows

**Why it comes seventh:** these modules amplify growth, but do not replace the need for a stable operational core.

---

### Step 8 — Confirm Platform Readiness Across All Phases

**Goal:** validate cross-cutting foundations that apply to every module.

- Architecture boundaries and deployment model
- Data privacy, auditability, and compliance needs
- Integration touchpoints with payments, messaging, identity, storage, and analytics
- Environment readiness, release governance, backups, monitoring, and recovery expectations

**Primary data flow to validate:**
Product workflow → data storage and movement → external system interaction → observability and control

**Why it comes last in planning:** this step checks that the product-wide foundation supports every earlier decision.

---

## 4. Release Planning Checklist

Before a phase is considered ready for implementation planning, confirm:

- [ ] The features in scope for the phase are explicitly listed.
- [ ] User roles and responsibilities are clear.
- [ ] End-to-end data flow is described for each major workflow.
- [ ] Dependencies on integrations, compliance, reporting, and notifications are recorded.
- [ ] Success criteria and rollout expectations are defined.
- [ ] Any coding or technical design decisions are deferred to the feature-specific implementation stage.

---

## 5. Expected Outcome

If this planning sequence is followed, GymFlow will maintain a documentation set that:

- prioritizes **product clarity over coding instructions**
- helps confirm **complete feature and workflow coverage**
- keeps **architecture and data flow** visible across phases
- supports a **clear order of planning and implementation**
- avoids turning the product plan into an automatic implementation script
