← [Roles & Permissions](03-roles-permissions.md) | [Index](00-index.md) | [Next](05-module-trainer-staff.md) →

# PART 4: MODULES & FEATURES

> This part covers all 9 GymFlow modules. Each module is in its own file:
> [Module 1 (this file)](04-module-member-lifecycle.md) · [Module 2](05-module-trainer-staff.md) · [Module 3](06-module-booking-scheduling.md) · [Module 4](07-module-billing-payments.md) · [Module 5](08-module-notifications-engagement.md) · [Module 6](09-module-marketing-crm.md) · [Module 7](10-module-operations-analytics.md) · [Modules 8-9](11-module-pos-content.md)

---

## MODULE 1: MEMBER LIFECYCLE MANAGEMENT

**Purpose:** Manage the full member journey from onboarding through access, renewal, retention, and controlled exit workflows.

## Planning Guardrail

This document defines member-module scope, workflows, rules, and phased delivery only.

It does not define entities, fields, storage structure, asynchronous job implementation, or specific framework wiring.

### M1.1 Member Registration And Profile Management (P0)

**What We Are Planning:**
- Member onboarding and profile capture
- Profile review, updates, archive handling, and controlled deletion/anonymization workflow
- Photo, waiver, and core compliance touchpoints as business requirements
- Duplicate prevention within the correct tenant scope
- Auditability for significant profile changes
- Check-in identity support such as QR-based member recognition

**Business Outcomes:**
- Accurate member records
- Clear ownership by organization and location
- Safer front-desk operations
- Compliance-aware handling of personal data

### M1.2 Bulk Member Import (P0)

**What We Are Planning:**
- Structured member import for gym onboarding and migration
- Validation before commit
- Clear handling of duplicates, failures, and retries
- Import history and operator visibility
- A practical path for moving data from earlier systems

**Planning Constraints:**
- Bulk import must be operationally safe
- Large imports must not block day-to-day workflows
- Operators need clear feedback on accepted, skipped, and failed rows

### M1.3 Member Search And Filtering (P0)

**What We Are Planning:**
- Fast search across core member identifiers
- Filtering by membership state, dates, engagement, and tags
- Saved views or presets for repeat operational use
- Bulk operational actions from filtered lists

### M1.4 Membership Status Management (P0)

**What We Are Planning:**
- Clear member lifecycle states
- Controlled state transitions such as active, paused, expired, suspended, and cancelled
- Automatic status updates where the business rules require them
- Manual override with reason capture and audit visibility

**Planning Rule:**
Member status is a business control, not just a display value. It affects access, billing, communication, and reporting.

### M1.5 Member Check-In / Check-Out (P0)

**What We Are Planning:**
- Primary online check-in flows for launch
- Phone lookup and staff-assisted fallback paths
- Visit tracking and occupancy visibility
- Daily and weekly attendance visibility for operators
- Optional offline fallback remains deferred unless pilot demand proves it necessary

### M1.6 Access Control Enforcement (P0)

**What We Are Planning:**
- Real-time access decision at check-in
- Clear allow and deny outcomes based on membership and business rules
- Denial reason visibility for staff
- Controlled override path with audit trail
- Optional smart-access integration only where justified by customer demand

### M1.7 Expiry And Renewal Communications (P0)

**What We Are Planning:**
- Renewal reminders before expiry
- Day-of-expiry communication
- Post-expiry win-back sequence
- Gym-level control over templates, timing, and channel mix

**Planning Rule:**
Communication timing should support retention and collections without becoming noisy or non-compliant.

### M1.8 Self-Service Member Portal / PWA (P0)

**What We Are Planning:**
- Member self-service access to profile, membership, bookings, invoices, and check-in identity
- Installation-friendly mobile experience through the PWA approach
- Push notifications for relevant lifecycle events
- Limited offline convenience where it improves usability, without making offline parity a Phase 1 exit condition

### M1.9 Digital Waivers And Contracts (P1)

**What We Are Planning:**
- Gym-managed waiver and consent flows
- Digital acceptance and version tracking
- Visibility into signed versus unsigned members
- Minor-consent handling where required

### M1.10 Churn Risk Scoring (P1 - Phase 2)

**What We Are Planning:**
- Member-retention risk visibility
- At-risk cohort identification
- Triggered retention actions and intervention tracking
- A measurable feedback loop on whether retention efforts work

### M1.11-M1.16 Enhanced Member Features (Phase 2)

- **M1.11 Workout Logging** - Track member workout activity and progress inputs
- **M1.12 Progress Photos** - Progress documentation over time
- **M1.13 Body Measurements** - Structured measurement tracking and trend visibility
- **M1.14 Member Feedback** - Feedback and complaint capture
- **M1.15 Family / Group Accounts** - Shared-account relationships for grouped billing or household workflows
- **M1.16 Online Signup From Website** - Website-originated conversion into operational membership flows

## Cross-Module Dependencies

- Billing and payments for membership activation, renewal, and collections
- Notifications for reminders, receipts, and lifecycle messaging
- Operations and analytics for reporting, dashboards, and audit visibility
- Roles and permissions for front-desk, manager, and member self-service boundaries

## Phase Intent

| Phase | Member Module Outcome |
|-------|------------------------|
| **Phase 1a** | Core member operations, status handling, check-in, access validation, renewal readiness |
| **Phase 1b** | Waivers, stronger retention support, and operational polish |
| **Phase 2** | Deeper engagement, progress tracking, churn intelligence, and online acquisition |

## Open Decisions Deferred To Implementation

- Exact member data structure and storage model
- Search implementation approach
- Media handling and file-processing mechanics
- Automation and job execution model
- Specific QR or identity token approach

---

See also: [Roles & Permissions](03-roles-permissions.md) for access control, [Billing](07-module-billing-payments.md) for membership plans
