← [Member Lifecycle](04-module-member-lifecycle.md) | [Index](00-index.md) | [Next](06-module-booking-scheduling.md) →

## MODULE 2: TRAINER & STAFF MANAGEMENT

**Purpose:** Manage trainers and staff as operational roles with onboarding, status, scheduling context, performance visibility, and compensation support.

## Planning Guardrail

This document describes module scope, role expectations, and phased outcomes.

It does not define entities, payout logic implementation, storage structure, or technical workflow design.

### M2.1 Trainer Profiles (P0)

**What We Are Planning:**
- Trainer profile management linked to the platform identity model
- Qualification, specialization, and profile visibility needs
- Public-facing information needed for member booking
- Controlled handling of payout-related and tax-related information

### M2.2 Trainer Onboarding Workflow (P1)

**What We Are Planning:**
- A guided onboarding flow from invite or registration through operational readiness
- Approval or verification steps where required
- A clear distinction between profile creation and trainer activation

### M2.3 Commission Configuration (P0)

**What We Are Planning:**
- Configurable commission rules at the right business scopes
- Clear precedence between default and override rules
- Change visibility and auditability
- Alignment between session completion, payable creation, and later payout workflows

**Planning Rule:**
The docs should define commission policy direction, not hard-code formulas, tax computations, or ledger mechanics.

### M2.4 Trainer Status Management (P0)

**What We Are Planning:**
- Operational trainer states such as active, unavailable, inactive, or suspended
- Leave and availability-impacting status changes
- Visibility of status in scheduling and oversight views

### M2.5 Basic Earnings View (P1)

**What We Are Planning:**
- Trainer-facing visibility into earnings, payable status, and history
- Session-level transparency where needed
- Export and reporting support for operators and trainers

### M2.6 Staff Scheduling (P1 - Phase 2)

- Shift and coverage planning
- Conflict visibility
- Manager oversight of staffing coverage

### M2.7 Staff Time Clock (P2 - Phase 2)

- Time tracking and attendance visibility for staff operations
- Payroll-supporting operational records where needed

### M2.8-M2.12 Enhanced Trainer Features (Phase 2)

- **M2.8 Daily Scorecard** - Daily operational and earnings snapshot
- **M2.9 Trainer Leaderboard** - Comparative performance visibility
- **M2.10 Performance Badges** - Recognition mechanics tied to engagement/performance
- **M2.11 Member Ratings** - Member feedback loop for trainer service quality
- **M2.12 Trainer-Member Chat** - Controlled in-app communication for assigned relationships

## Cross-Module Dependencies

- Booking and scheduling for availability and session execution
- Billing and payments for commissions, payables, and settlements
- Notifications for onboarding, scheduling, and payout communications
- Roles and permissions for operator and trainer access boundaries

## Phase Intent

| Phase | Trainer/Staff Module Outcome |
|-------|-------------------------------|
| **Phase 1a** | Trainer profiles, status, and baseline commission policy |
| **Phase 1b** | Better onboarding and earnings visibility |
| **Phase 2** | Staff scheduling, performance visibility, and broader workforce workflows |

## Open Decisions Deferred To Implementation

- Exact payout data handling approach
- Verification workflow mechanics
- Detailed tax handling design
- Messaging and chat implementation model

---

See also: [Booking](06-module-booking-scheduling.md) for session management, [Billing](07-module-billing-payments.md) for commission configuration
