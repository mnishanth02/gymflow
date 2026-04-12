# GymFlow — Functional Requirements

## 1. Overview

GymFlow is a multi-tenant gym management platform delivering **130+ features** across **9 core modules**, **platform foundation work**, and a **Phase 4 marketplace and wellness expansion**. This document consolidates all functional requirements from the product planning documentation into a single, phase-wise, module-wise reference.

**Phases:**
- **Phase 1a — Core Operations MVP** (~35 features): Member lifecycle, billing, check-in, dashboard
- **Phase 1b — Revenue Polish** (~14-18 features): Edge cases, reporting, billing stabilization
- **Phase 2 — Engagement + CRM + POS** (~40-45 features): Gamification, CRM, POS, group classes, refunds, churn scoring, offline resilience
- **Phase 3 — Enterprise & Native App** (~25 features): Multi-currency, white-label, native app, public API, SSO
- **Phase 4 — Marketplace & Wellness** (~12+ features): Trainer marketplace, wearables, AI chatbot, wellness expansion

**Priority model:** `P0`, `P1`, and `P2` are **phase-relative** priorities. A `P0` item is required to complete that phase successfully; it is not automatically part of the initial Phase 1a MVP.

**Modules:**
1. Member Lifecycle Management
2. Trainer & Staff Management
3. Booking & Scheduling
4. Billing & Payments
5. Notifications & Engagement
6. Marketing & CRM
7. Operations & Analytics
8. POS & Retail
9. Digital Content & Online Training

### Current Workspace Validation and Module 1 Start Point

| Area | Current workspace state | Start implication |
|------|-------------------------|-------------------|
| Backend foundation | `backend\` multi-module build passes `.\mvnw.cmd verify`; gym, member, tenancy, audit, and outbox foundations already exist | Backend-first Module 1 work can continue now |
| Member lifecycle | Member schema, tests, OpenAPI contract, and `POST/GET /api/v1/members` endpoints already exist | Module 1 is already started; treat the next slice as expansion, not greenfield setup |
| Identity / access | `user_accounts` and security wiring exist, but login, refresh, and endpoint-level RBAC enforcement are not complete yet | Full operator/member access control is still a blocker for sensitive Module 1 workflows |
| Billing / notifications | Membership plans, payments, and notification delivery infrastructure are not implemented yet | Automated lifecycle rules and renewal messaging cannot be completed yet |
| Frontend / PWA | `frontend\` is currently empty | M1.8 and push-led member flows cannot begin until the frontend foundation exists |

**Start recommendation:** Start Module 1 now as a **backend-first continuation**, not as a greenfield module. The current workspace is ready for `M1.1`, `M1.3`, and a manual first release of `M1.4`. It is **not** yet ready to claim end-to-end completion of `M1.5`-`M1.8`.

**Recommended build sequence from the current workspace:**
1. Keep the backend foundation green (`.\mvnw.cmd verify` from `backend\`).
2. Complete the operator-side member backend slice: registration hardening, richer search/filtering, manual status transitions, and contract/test coverage.
3. Implement authentication and RBAC enforcement for member operations.
4. Add gym settings and membership-plan foundations required for automated lifecycle logic.
5. Build check-in and access-control workflows on top of status rules and gym context.
6. Add notifications and the member-facing frontend/PWA after the backend flows exist.

---

## 2. Roles and Access Model

### Core Roles

| Role | Scope | Key Permissions |
|------|-------|-----------------|
| **Super Admin** | Platform-wide | Full system control, compliance, audit, all gyms, platform settings |
| **Gym Owner** | Controlled organization/locations | Settings, billing, reports, staff management across owned locations |
| **Manager** | Assigned location(s) | Member and trainer operations, booking oversight, reports, controlled overrides |
| **Trainer** | Own work scope | Schedule, earnings, assigned bookings, ratings, approved member interactions |
| **Staff** | Assigned location(s) | Front desk operations, member-facing booking creation, check-in, basic payment recording, guided operational actions |
| **Member** | Self scope | Profile, bookings, invoices, membership details, self-service features |

### Permission Matrix

| Resource | Super Admin | Gym Owner | Manager | Trainer | Staff | Member |
|----------|:-----------:|:---------:|:-------:|:-------:|:-----:|:------:|
| Gym Settings | CRUD | CRUD (scoped) | R | — | — | — |
| Members | CRUD (all) | CRUD (scoped) | CRUD | R (assigned) | R + ops | R (self) |
| Trainers | CRUD (all) | CRUD (scoped) | CRUD | R (self) | R | R (public) |
| Bookings | CRUD (all) | CRUD (scoped) | CRUD | RU (own) | CRU (guided) | CRU (own) |
| Payments | CRUD (all) | CRUD (scoped) | CR | R (earnings) | C (guided) | R (own) |
| Reports | All | Scoped | Assigned locations | Own stats | — | — |
| Audit Logs | R + Export | R (scoped) | R (assigned) | — | — | — |
| Leads (Phase 2) | CRUD (all) | CRUD (scoped) | CRUD | — | CR | — |
| POS (Phase 2) | CRUD (all) | CRUD (scoped) | CRUD | — | CRU | — |

### Identity Principles

- One account = one authenticated identity
- Multiple role assignments per account allowed
- Effective permissions = union of all scoped assignments
- Authorization scope is explicit and auditable
- No application role can edit or delete audit log history

### Scope Model

- **Organization** = business boundary
- **Gym / Location** = operational boundary
- Franchise reporting relationships are explicit and limited
- Active location context changes the working view, not underlying authorization rights

### Phase Direction for RBAC

| Phase | Access Focus |
|-------|--------------|
| **Phase 1** | Fixed core roles, scoped assignments, clear operator/member separation |
| **Phase 2** | Wider operational flows (CRM, POS) under the same scope model |
| **Phase 3** | Advanced RBAC, enterprise auth, broader governance capabilities |

---

## 3. Phase 1a — Core Operations MVP (~35 Features)

### 3.1 Module 1: Member Lifecycle

**Execution note from the current workspace:** build Module 1 in this order: `M1.1 -> M1.3 -> M1.4 (manual states first) -> P2/P3 -> M4.2 + M7.6 -> M1.6 -> M1.5 -> M1.7 -> P4 + M5.5 -> M1.8`. `M1.2` can be delivered once the core member model and duplicate rules are stable.

| ID | Feature | Priority | Description | Acceptance Criteria | Dependencies |
|----|---------|----------|-------------|---------------------|--------------|
| M1.1 | Member Registration & Profile | P0 | Member onboarding, profile capture, photo/waiver touchpoints, duplicate prevention, QR-based identity, and audit trail for profile changes. | • Member registers with required fields and photo<br>• Duplicate detection prevents re-registration within tenant scope<br>• Profile changes produce audit entries<br>• QR code generated for check-in identity | Roles & Permissions |
| M1.2 | Bulk Member Import | P0 | Structured CSV/file import for gym onboarding and migration with validation, duplicate handling, and clear operator feedback. | • Import accepts structured file with validation before commit<br>• Duplicates, failures, and skipped rows clearly reported<br>• Large imports do not block day-to-day workflows<br>• Import history visible to operators | M1.1 |
| M1.3 | Member Search & Filtering | P0 | Fast search across member identifiers with filters for status, dates, engagement, and tags. Supports saved views and bulk actions. | • Search returns results across name, phone, email, and member ID<br>• Filters by membership state, date range, and tags<br>• Saved filter presets can be created and reused<br>• Bulk actions executable from filtered results | M1.1 |
| M1.4 | Membership Status Management | P0 | Clear lifecycle states (active, paused, expired, suspended, cancelled) with automatic transitions and manual override capability. Phase this in with manual transitions first, then automate renewal/expiry changes once plans and billing are live. | • Status transitions follow defined business rules<br>• Automatic status updates trigger on expiry and payment events once membership plans and billing are live<br>• Manual overrides require reason capture and produce audit entries<br>• Status affects access, billing, communication, and reporting | M1.1; M4.2 for automated plan-linked transitions |
| M1.5 | Member Check-In / Check-Out | P0 | Online check-in flows with phone lookup fallback, visit tracking, occupancy visibility, and attendance reporting. | • Member checks in via QR code or phone lookup<br>• Visit recorded with timestamp and location<br>• Real-time occupancy count visible to operators<br>• Daily and weekly attendance reports available | M1.4, M1.6, M7.6 |
| M1.6 | Access Control Enforcement | P0 | Real-time access decision at check-in with clear allow/deny outcomes, denial reason visibility, and controlled override with audit trail. Start with policy-driven member-status rules, then extend with plan-linked enforcement after billing is live. | • Access granted or denied based on membership status and business rules<br>• Staff sees denial reason for blocked members and the governing rule<br>• Override path available with mandatory audit trail<br>• Suspended/expired members denied by default | M1.4, P3, M7.6; M4.2 for plan-linked enforcement |
| M1.7 | Expiry & Renewal Communications | P0 | Automated renewal reminders before expiry, day-of notifications, and post-expiry win-back sequences with gym-level template control. | • Pre-expiry reminders sent at configurable intervals<br>• Day-of-expiry notification delivered<br>• Post-expiry win-back sequence triggered automatically<br>• Gym controls template content, timing, and channel mix | M1.4, M5.1–M5.5 |
| M1.8 | Self-Service Member Portal / PWA | P0 | Member-facing PWA for profile, membership, bookings, invoices, check-in identity, and push notifications. | • Member views and edits own profile<br>• Membership status, bookings, and invoices accessible<br>• Push notifications delivered for lifecycle events<br>• PWA installable on mobile devices | P4, M1.1, M5.5 |

### 3.2 Module 2: Trainer & Staff

**Sequencing note:** `M2.2` is intentionally deferred to Phase 1b. Phase 1a booking assumes trainers are created and activated internally by operators; the guided onboarding workflow is not required for the first booking release.

| ID | Feature | Priority | Description | Acceptance Criteria | Dependencies |
|----|---------|----------|-------------|---------------------|--------------|
| M2.1 | Trainer Profiles | P0 | Trainer profile management with qualifications, specializations, public-facing info for booking, and controlled payout/tax data handling. | • Trainer creates profile with qualifications and specializations<br>• Public profile visible to members for booking decisions<br>• Payout and tax information stored with restricted access<br>• Profile linked to platform identity model | Roles & Permissions |
| M2.3 | Commission Configuration | P0 | Configurable commission rules at gym/trainer scope with clear precedence, change auditability, and alignment to session-completion workflows. | • Default and override commission rules configurable per gym and trainer<br>• Precedence between default and override rules is deterministic<br>• Commission changes produce audit entries<br>• Rules align with session completion and payable creation | M2.1, M4.4 |
| M2.4 | Trainer Status Management | P0 | Operational trainer states (active, unavailable, inactive, suspended) with leave handling and visibility in scheduling views. | • Trainer status transitions managed by authorized roles<br>• Leave and unavailability reflected in scheduling views<br>• Inactive/suspended trainers excluded from booking availability<br>• Status changes auditable | M2.1 |

### 3.3 Module 3: Booking & Scheduling

| ID | Feature | Priority | Description | Acceptance Criteria | Dependencies |
|----|---------|----------|-------------|---------------------|--------------|
| M3.1 | PT Session Booking | P0 | Booking creation for member and staff-initiated flows with availability-driven slot selection, double-booking prevention, and confirmation. | • Member or staff creates booking by selecting available slot<br>• Double-booking prevented at the system level<br>• Booking reference generated for traceability<br>• Confirmation sent to both trainer and member | M2.1, M3.2, M5.1–M5.5 |
| M3.2 | Trainer Availability | P0 | Recurring and exception-based availability management with leave/blocked-time visibility and trainer self-management. | • Trainer sets recurring weekly availability<br>• Exceptions and blocked times override recurring schedule<br>• Leave periods visible in scheduling views<br>• Trainers self-manage availability within role permissions | M2.1, M2.4 |
| M3.3 | Booking Confirmation | P0 | Immediate confirmation after successful booking with clear session details delivered to both parties. | • Confirmation sent immediately upon successful booking<br>• Session details (date, time, trainer, location) included<br>• Confirmation delivered via configured notification channels<br>• Booking visible in member and trainer dashboards | M3.1, M5.1–M5.5 |

### 3.4 Module 4: Billing & Payments

| ID | Feature | Priority | Description | Acceptance Criteria | Dependencies |
|----|---------|----------|-------------|---------------------|--------------|
| M4.1 | Payment Provider Integration | P0 | Gym-level payment provider connection supporting online and offline collection modes for the India-first launch with status visibility. | • Gym connects payment provider via guided setup<br>• Online and offline (UPI, cash) collection modes supported<br>• Connection status visible to operators<br>• Payment failures handled with clear lifecycle states | M7.6 |
| M4.2 | Membership Plans | P0 | Plan catalog with pricing, duration, benefits, promotional periods, visibility controls, and pause/freeze policy support. | • Operator creates and manages membership plans<br>• Plan includes price, duration, benefits, and visibility settings<br>• Pause/freeze policies configurable per plan<br>• Only actively sold plans visible to members | M7.6 |
| M4.3 | Payment Collection | P0 | Member-facing and staff-assisted payment flows with amount/tax/discount visibility, receipt/invoice generation, and recurring readiness. | • Member completes payment with clear amount, tax, and discount breakdown<br>• Staff can collect payments on behalf of members<br>• Receipt and invoice generated automatically on success<br>• Supports recurring payment setup where applicable | M4.1, M4.2 |
| M4.4 | Commission Splits | P0 | Separation of gym revenue and trainer payables with automatic or internal payout handling and exception visibility. | • System calculates commission split per completed session<br>• Gym revenue and trainer payable amounts clearly separated<br>• Manager sees exceptions and failed payout situations<br>• Supports automatic and manual payout modes | M2.3, M3.1 |
| M4.5 | Tax-Compliant Invoicing | P0 | Invoice generation aligned with India-first compliance (GST), tax breakup, credit notes, and export readiness. | • Invoices include tax breakup and required business identifiers<br>• Credit notes generated for refund-linked invoice adjustments<br>• Invoices exportable for compliance workflows<br>• GST-compliant format for India operations | M4.3 |
| M4.6 | Payment Status Tracking | P0 | Shared payment lifecycle across billing, booking, and POS with operator/member visibility and reporting alignment. | • All payments follow unified status lifecycle (see §9)<br>• Payment status visible to operators and members<br>• Status changes drive notifications and reporting<br>• Consistent across membership, booking, and POS flows | M4.1 |
| M4.8 | Cash / Offline Payment Entry | P0 | Staff-assisted offline collection with verification, reconciliation path, and fraud-aware approval for high-risk entries. | • Staff records cash/offline payment with amount and reason<br>• Verification workflow for offline entries<br>• High-value entries require manager approval<br>• Reconciliation report available for operators | Roles & Permissions, M7.6 |

### 3.5 Module 5: Notifications & Engagement

| ID | Feature | Priority | Description | Acceptance Criteria | Dependencies |
|----|---------|----------|-------------|---------------------|--------------|
| M5.1 | SMS Notifications | P0 | India-focused transactional SMS with delivery visibility, compliance-aware templates, and rate controls. | • Transactional SMS delivered for key events (booking, payment, expiry)<br>• Delivery status tracked and visible<br>• Templates comply with India DLT regulations<br>• Rate limits applied for non-transactional messages | — |
| M5.2 | Email Notifications | P0 | Transactional and operational email with responsive templates for confirmations, invoices, and reminders. | • Emails sent for confirmations, invoices, and reminders<br>• Responsive templates render correctly on mobile and desktop<br>• Delivery and complaint metrics tracked<br>• Unsubscribe mechanism available for non-transactional emails | — |
| M5.3 | WhatsApp Notifications | P0 | WhatsApp as primary India-market channel for confirmations, receipts, reminders, payment links, and follow-ups with consent management. | • WhatsApp messages sent for key business events<br>• Explicit consent collected before sending<br>• Template governance aligned with WhatsApp Business API<br>• SMS fallback for undeliverable WhatsApp messages | M5.1 |
| M5.4 | In-App Notifications | P0 | Real-time notifications inside the product with role-aware relevance, read/unread state, and notification history. | • Notifications appear in real-time within the application<br>• Content filtered by user role (manager, trainer, staff, member)<br>• Read/unread state tracked per notification<br>• Short-term notification history accessible | — |
| M5.5 | Push Notifications / PWA | P0 | PWA-based push for reminders and timely prompts with user preference controls by notification category. | • Push notifications delivered to PWA-installed devices<br>• User controls notification preferences by category<br>• Reminders for upcoming bookings and expiry delivered via push<br>• Graceful degradation when push is not available | P4 |

**External rollout prerequisites:** production use of `M5.1`-`M5.3` requires SMS DLT registration, WhatsApp Business approval, and verified email-domain setup. These integrations should be treated as rollout gates, not day-one assumptions.

### 3.6 Module 7: Operations & Analytics

| ID | Feature | Priority | Description | Acceptance Criteria | Dependencies |
|----|---------|----------|-------------|---------------------|--------------|
| M7.1 | Multi-Location Dashboard | P0 | Aggregate and location-level operational visibility with location switching and franchise roll-up views. | • Dashboard shows aggregate metrics across authorized locations<br>• Operator switches between locations without re-authentication<br>• Owner/franchise roll-up views available within permitted scope<br>• Data scoped to user's authorized locations only | Roles & Permissions |
| M7.2 | Live KPI Cards | P0 | Near-real-time operational metrics with drill-down actions for expiring memberships, failed payments, and occupancy. | • KPI cards display current values for key operational metrics<br>• Cards link to drill-down views for actionable items<br>• Mobile-friendly layout for operator access on any device<br>• Metrics update with near-real-time frequency | All Modules |
| M7.5 | Audit Logs | P0 | Append-only audit trail for sensitive actions with search, export, and field-level protection in operator views. | • All sensitive actions produce immutable audit entries<br>• Authorized users search and export audit logs<br>• Sensitive fields masked in operator-facing views<br>• No application role can edit or delete audit history | Roles & Permissions |
| M7.6 | Gym Settings | P0 | Gym profile, business identity, and operational policy configuration (timing, cancellation, notifications, commercial rules). | • Operator configures gym profile and business identity<br>• Operational policies (hours, cancellation, notification preferences) editable<br>• Settings validated before save<br>• Configuration ready for live use after onboarding | Roles & Permissions |
| M7.7 | Gym Onboarding Wizard | P0 | Guided setup flow to reach first value quickly with progress visibility and practical required/optional step handling. | • Step-by-step wizard guides operator through initial setup<br>• Progress indicator shows completion status<br>• Required steps enforced; optional steps skippable<br>• Gym operational after completing required setup | M7.6 |

### 3.7 Platform Foundation

| ID | Feature | Priority | Description | Acceptance Criteria | Dependencies |
|----|---------|----------|-------------|---------------------|--------------|
| P1 | Multi-Tenant Architecture | P0 | Organization and location boundaries for data isolation and operational scoping | • Tenant context resolved on every request<br>• Row-Level Security enforces data isolation at DB layer<br>• Cross-tenant data access prevented by default | — |
| P2 | Authentication & Identity | P0 | Authentication foundation supporting the core role model | • JWT-based authentication with refresh token rotation<br>• Password hashing with bcrypt<br>• Account lockout after configurable failed attempts | P1 |
| P3 | Role-Based Access Control | P0 | RBAC enforcement aligned with the defined permission matrix | • Roles assigned per user per organization/location<br>• Permission checks enforced on every API endpoint<br>• Role changes audited in append-only log | P1, P2 |
| P4 | Progressive Web App Delivery | P0 | PWA shell for member and operator experiences | • App installable on mobile and desktop<br>• Service worker caches static assets for fast load<br>• Push notification permission flow implemented | P2 |
| P5 | Error Handling, Monitoring, Logging & Tracing | P0 | Observability foundation for production readiness | • Structured JSON logging with correlation IDs<br>• Health check endpoints for all services<br>• OpenTelemetry traces exported to Tempo | P1 |

---

## 4. Phase 1b — Revenue Polish (~14-18 Features)

### 4.1 Module 1: Member Lifecycle

| ID | Feature | Priority | Description | Acceptance Criteria | Dependencies |
|----|---------|----------|-------------|---------------------|--------------|
| M1.9 | Digital Waivers & Contracts | P1 | Gym-managed waiver and consent flows with digital acceptance, version tracking, and minor-consent handling. | • Gym creates and manages waiver templates with versioning<br>• Members accept waivers digitally during onboarding or renewal<br>• Signed vs. unsigned members visible to operators<br>• Minor-consent workflow supported where required | M1.1 |

### 4.2 Module 2: Trainer & Staff

| ID | Feature | Priority | Description | Acceptance Criteria | Dependencies |
|----|---------|----------|-------------|---------------------|--------------|
| M2.2 | Trainer Onboarding Workflow | P1 | Guided flow from invite/registration through operational readiness with approval/verification steps. | • Trainer receives invite and follows guided onboarding steps<br>• Approval or verification gates enforced where configured<br>• Clear distinction between profile creation and activation<br>• Trainer marked as bookable only after onboarding completes | M2.1 |
| M2.5 | Basic Earnings View | P1 | Trainer-facing earnings visibility with payable status, session-level detail, history, and export support. | • Trainer views earnings summary and payable status<br>• Session-level breakdown available for transparency<br>• Historical earnings accessible with date range filters<br>• Export to CSV/PDF available for trainers and operators | M2.3, M4.4 |

### 4.3 Module 3: Booking & Scheduling

| ID | Feature | Priority | Description | Acceptance Criteria | Dependencies |
|----|---------|----------|-------------|---------------------|--------------|
| M3.4 | Booking Cancellation | P1 | Configurable cancellation policy with penalty visibility before confirmation, capacity release, and refund/notification alignment. Phase 2 extends this with the full dispute/refund workflow in `M4.10`. | • Cancellation policy configurable per gym<br>• Penalty amount displayed before member confirms cancellation<br>• Cancelled slot released back to availability pool<br>• Refund and notification workflows triggered on cancellation | M3.1, M4.3, M5.1–M5.5 |
| M3.5 | Booking Reschedule | P1 | Rescheduling through available alternative slots with controlled reschedule limits and consistent communication. | • Member reschedules to an available alternative slot<br>• Reschedule count limits enforced per policy<br>• Updated booking details communicated to both parties<br>• Original slot released back to availability | M3.1, M3.2 |
| M3.6 | No-Show Handling | P1 | Member and trainer no-show outcome handling with escalation rules for repeated no-shows and links to refund/performance flows. Phase 2 extends this with the full dispute/refund workflow in `M4.10`. | • No-show recorded after configurable grace period<br>• Repeated no-shows trigger escalation or flagging<br>• No-show linked to refund workflow where applicable<br>• No-show data feeds trainer performance metrics | M3.1, M4.3 |
| M3.7 | Member Session Confirmation | P1 | Post-session confirmation for trust and dispute reduction with manager review path and payout/reporting linkage. | • Member confirms session completion after delivery<br>• Disputed sessions routed to manager for review<br>• Confirmed completion triggers payout and reporting updates<br>• Unconfirmed sessions flagged after configurable timeout | M3.1, M4.4 |

### 4.4 Module 4: Billing & Payments

| ID | Feature | Priority | Description | Acceptance Criteria | Dependencies |
|----|---------|----------|-------------|---------------------|--------------|
| M4.7 | Failed Payment Retry / Dunning | P1 | Configurable retry and reminder sequence with escalation toward suspension and operator visibility into collection risk. | • Failed payments automatically retried per configurable schedule<br>• Reminder sequence sent to member via configured channels<br>• Escalation to suspension or cancellation after defined attempts<br>• Operator dashboard shows collection risk overview | M4.3, M5.1–M5.5 |
| M4.9 | Settlement Reports | P1 | Operator-facing settlement visibility with breakdown by business line, payable obligations, and reconciliation support. | • Settlement report shows revenue breakdown by business line<br>• Trainer payable obligations visible per settlement period<br>• Reconciliation across payment and payout outcomes supported<br>• Report exportable in standard formats | M4.3, M4.4 |
| M4.11 | Prorated Billing | P1 | Upgrade/downgrade adjustments within active billing period with transparent prorated outcomes before confirmation. | • Prorated amount calculated for mid-cycle plan changes<br>• Member sees prorated adjustment before confirming change<br>• Credit or charge applied accurately to billing record<br>• Invoice reflects prorated adjustment details | M4.2, M4.3 |
| M4.12 | Payment Links | P1 | Shareable collection flows for renewals and dues with expiry tracking and conversion visibility for operators. | • Payment link generated for specific member and amount<br>• Link shareable via WhatsApp, SMS, or email<br>• Link expires after configurable period<br>• Operator sees link status (sent, opened, paid, expired) | M4.1, M5.1–M5.3 |

### 4.5 Module 5: Notifications

| ID | Feature | Priority | Description | Acceptance Criteria | Dependencies |
|----|---------|----------|-------------|---------------------|--------------|
| M5.6 | Notification Templates | P1 | Editable operator-facing templates with variable-driven content, preview, validation, and version awareness. | • Operators edit notification templates for supported events<br>• Templates support variable placeholders (member name, amount, date)<br>• Preview available before saving changes<br>• Template versions tracked for audit purposes | M5.1–M5.5 |

### 4.6 Module 7: Operations & Analytics

| ID | Feature | Priority | Description | Acceptance Criteria | Dependencies |
|----|---------|----------|-------------|---------------------|--------------|
| M7.3 | Basic Reports | P1 | Revenue, member, trainer, attendance, and booking reports with configurable reporting periods. | • Reports available for revenue, members, attendance, and bookings<br>• Reporting periods configurable (daily, weekly, monthly, custom)<br>• Reports filterable by location<br>• Data accurate and consistent with source records | All Phase 1a modules |
| M7.4 | Export | P1 | Standard export for operational and compliance reports in PDF/Excel formats with GSTR-1 support. | • Reports exportable in PDF and Excel formats<br>• GSTR-1 export format supported for India tax compliance<br>• Export initiated from report view with one click<br>• Scheduled report delivery planned as future enhancement | M7.3 |

---

## 5. Phase 2 — Engagement + CRM + POS (~40-45 Features)

### 5.1 Module 1: Member Lifecycle (Enhanced)

| ID | Feature | Priority | Description | Acceptance Criteria | Dependencies |
|----|---------|----------|-------------|---------------------|--------------|
| M1.10 | Churn Risk Scoring | P1 | Member-retention risk visibility with at-risk cohort identification, triggered retention actions, and effectiveness tracking. | • Members assigned risk score based on engagement signals<br>• At-risk cohorts identifiable via dashboard or report<br>• Retention actions triggered automatically for high-risk members<br>• Feedback loop measures whether interventions reduce churn | M1.1, M7.2 |
| M1.11 | Workout Logging | P2 | Track member workout activity and progress inputs within the platform. | • Member logs workouts with exercises, sets, reps, and weights<br>• Workout history viewable with date filters<br>• Progress trends visible over time | M1.1, M1.8 |
| M1.12 | Progress Photos | P2 | Progress documentation over time with photo capture and comparison views. | • Member uploads progress photos with date stamps<br>• Side-by-side comparison view available<br>• Photos stored securely with member-only access by default | M1.1, M1.8 |
| M1.13 | Body Measurements | P2 | Structured measurement tracking (weight, body fat, circumferences) with trend visibility. | • Member or trainer records body measurements<br>• Trend charts show progress over time<br>• Measurement history exportable | M1.1 |
| M1.14 | Member Feedback | P2 | Feedback and complaint capture from members with routing and resolution tracking. | • Member submits feedback or complaint via portal<br>• Feedback routed to appropriate staff for resolution<br>• Resolution status tracked and visible to member | M1.1, M1.8 |
| M1.15 | Family / Group Accounts | P2 | Shared-account relationships for grouped billing or household workflows. | • Family/group accounts link multiple members under one billing entity<br>• Shared payment and invoice views available<br>• Individual member profiles maintained within the group | M1.1, M4.3 |
| M1.16 | Online Signup from Website | P2 | Website-originated conversion into operational membership flows. | • Prospect signs up via embeddable website form<br>• Signup data flows into member registration pipeline<br>• Conversion tracked from lead source to active member | M1.1, M6.1 |

### 5.2 Module 2: Trainer & Staff (Enhanced)

| ID | Feature | Priority | Description | Acceptance Criteria | Dependencies |
|----|---------|----------|-------------|---------------------|--------------|
| M2.6 | Staff Scheduling | P1 | Shift and coverage planning with conflict visibility and manager oversight. | • Manager creates and assigns staff shifts<br>• Scheduling conflicts flagged automatically<br>• Coverage gaps visible in manager dashboard | M2.1 |
| M2.7 | Staff Time Clock | P2 | Time tracking and attendance for staff with payroll-supporting records. | • Staff clocks in and out via the platform<br>• Time records available for payroll export<br>• Manager reviews and approves timesheets | M2.6 |
| M2.8 | Daily Scorecard | P2 | Daily operational and earnings snapshot for trainers. | • Trainer views daily summary of sessions and earnings<br>• Key metrics highlighted (sessions completed, revenue generated) | M2.1, M2.5 |
| M2.9 | Trainer Leaderboard | P2 | Comparative performance visibility across trainers. | • Leaderboard ranks trainers by configurable metrics<br>• Privacy controls allow opt-in/opt-out<br>• Manager configures ranking criteria | M2.1 |
| M2.10 | Performance Badges | P2 | Recognition mechanics tied to engagement and performance milestones. | • Badges awarded automatically on milestone achievement<br>• Badge history visible on trainer profile | M2.1 |
| M2.11 | Member Ratings | P2 | Member feedback loop for trainer service quality. | • Members rate trainers after completed sessions<br>• Aggregate ratings visible on trainer profile<br>• Low ratings trigger manager alerts | M2.1, M3.7 |
| M2.12 | Trainer-Member Chat | P2 | Controlled in-app communication for assigned trainer-member relationships. | • Trainer and assigned member communicate via in-app chat<br>• Chat restricted to assigned relationships only<br>• Message history retained for audit purposes | M2.1, M1.1 |

### 5.3 Module 3: Booking & Scheduling (Enhanced)

| ID | Feature | Priority | Description | Acceptance Criteria | Dependencies |
|----|---------|----------|-------------|---------------------|--------------|
| M3.8 | Group Class Scheduling | P2 | Group session scheduling with capacity planning. | • Operator creates group classes with capacity limits<br>• Schedule published and visible to members<br>• Instructor assigned per class | M3.2, M2.1 |
| M3.9 | Class Booking | P2 | Member booking into group class activities. | • Member books into available group class<br>• Booking respects capacity limits<br>• Confirmation sent to member | M3.8, M5.1–M5.5 |
| M3.10 | Waitlist Management | P2 | Automatic waitlist to fill released capacity efficiently. | • Member joins waitlist when class is full<br>• Automatic promotion when spot opens<br>• Notification sent on waitlist promotion | M3.9, M5.1–M5.5 |
| M3.11 | Recurring Bookings | P2 | Repeated session planning for stable member routines. | • Member or staff creates recurring booking series<br>• Individual occurrences editable or cancellable<br>• Conflicts detected across the series | M3.1, M3.2 |
| M3.12 | Facility / Room Scheduling | P2 | Shared-resource reservation for rooms and equipment. | • Operator defines bookable facilities and rooms<br>• Facility availability checked during booking<br>• Double-booking of facilities prevented | M7.6 |
| M3.13 | Events & Workshops | P2 | Event-style booking and registration flows for special activities. | • Operator creates events with date, capacity, and pricing<br>• Members register and pay for events<br>• Attendance tracked for each event | M3.1, M4.3 |
| M3.14 | Calendar Sync | P2 | External calendar coordination for convenience. | • Bookings exportable to Google Calendar / iCal<br>• Sync updates reflect booking changes<br>• Available for both members and trainers | M3.1 |

### 5.4 Module 4: Billing & Payments (Enhanced)

| ID | Feature | Priority | Description | Acceptance Criteria | Dependencies |
|----|---------|----------|-------------|---------------------|--------------|
| M4.10 | Refund & Dispute Workflow | P0 | Full refund lifecycle (request → review → approval → processing) with partial/full support, credit notes, and dispute tracking. | • Refund request initiated by member or staff<br>• Approval workflow with manager review<br>• Partial and full refunds supported<br>• Credit notes and dispute resolution notes tracked | M4.3, M4.5 |
| M4.13 | Package / Class Pack Sales | P0 | Multi-session or packaged sales beyond standard memberships with balance tracking. | • Operator creates class packs with session count and pricing<br>• Member purchases pack and sees remaining balance<br>• Sessions deducted from pack on booking completion<br>• Pack expiry enforced where configured | M4.1, M3.1 |

### 5.5 Module 5: Notifications & Engagement (Gamification)

| ID | Feature | Priority | Description | Acceptance Criteria | Dependencies |
|----|---------|----------|-------------|---------------------|--------------|
| M5.7 | Points System | P0 | Reward layer tied to member activity with immediate recognition and configurable operator policy. | • Points awarded for qualifying actions (check-in, booking, purchase)<br>• Points balance visible to member in real-time<br>• Points history accessible with action details<br>• Operator configures point values per action type | M1.5, M3.1 |
| M5.8 | Badges & Achievements | P0 | Milestone-driven recognition reinforcing retention and habit formation. | • Badges awarded on milestone achievement (e.g., 50 check-ins)<br>• Achievement history visible on member profile<br>• New badge earned triggers notification | M5.7, M5.4 |
| M5.9 | Leaderboards | P0 | Competitive or community-oriented ranking views with privacy controls. | • Members ranked by configurable engagement metrics<br>• Privacy controls allow member opt-in/opt-out<br>• Leaderboard scoped to gym location | M5.7 |
| M5.10 | Challenges | P0 | Operator-created and system-defined engagement challenges with progress tracking. | • Operator creates challenges with goals, duration, and rewards<br>• Member progress tracked and displayed<br>• Challenge completion triggers reward issuance<br>• Optional group participation supported | M5.7, M5.8 |
| M5.11 | Streak Tracking | P0 | Consistency-focused engagement mechanic tied to attendance or activity. | • Streaks tracked based on consecutive check-ins or activity<br>• Warning notification sent when streak is at risk<br>• Streak milestones trigger badge or point awards | M1.5, M5.7 |
| M5.12 | Rewards Redemption | P1 | Configurable reward catalog redeemable via points or engagement outcomes. | • Operator configures reward catalog with point costs<br>• Member redeems rewards from available catalog<br>• High-value redemptions require approval<br>• Redemption history tracked | M5.7 |
| M5.13 | Referral Program | P1 | Referral-driven acquisition tied to member rewards or credits. | • Member generates referral link or code<br>• Referred prospect tracked through signup<br>• Referrer receives reward upon successful conversion<br>• Referral conversion metrics visible to operators | M5.7, M1.1 |
| M5.14 | Social Sharing | P2 | Shareable member achievements for social media. | • Member shares achievements to social platforms<br>• Shared content includes gym branding<br>• Share actions tracked for engagement analytics | M5.8 |

### 5.6 Module 6: Marketing & CRM (NEW)

| ID | Feature | Priority | Description | Acceptance Criteria | Dependencies |
|----|---------|----------|-------------|---------------------|--------------|
| M6.1 | Lead Capture | P0 | Website, walk-in, and staff-entered lead capture with source attribution and duplicate handling. | • Leads captured from website forms, walk-ins, and staff entry<br>• Lead source attributed and tracked<br>• Duplicate leads detected and merged<br>• Leads assigned to appropriate operator role | M5.1–M5.5 |
| M6.2 | Lead Pipeline / CRM | P0 | Pipeline-stage visibility from new lead to conversion or loss with follow-up reminders and activity history. | • Pipeline stages visible (new → contacted → trial → converted/lost)<br>• Follow-up reminders triggered at configurable intervals<br>• Activity history tracked per lead<br>• Conversion rate visible by source and assignee | M6.1 |
| M6.3 | Trial / Guest Pass Management | P0 | Short-term trial access and guest workflows with trial-to-paid conversion tracking. | • Operator issues trial or guest pass with expiry date<br>• Trial member has limited access per policy<br>• Trial-to-paid conversion tracked and reported<br>• Follow-up communication sent after trial usage/expiry | M6.1, M1.1, M5.1–M5.5 |
| M6.4 | Marketing Automation | P1 | Triggered campaigns for lifecycle and re-engagement with audience segmentation and performance visibility. | • Campaigns triggered by lifecycle events (expiry, inactivity, milestone)<br>• Audience segmented by business-relevant criteria<br>• Campaign performance metrics (open rate, conversion) tracked<br>• Campaign sends respect member communication preferences | M5.1–M5.5, M6.2 |
| M6.5 | Promotion Management | P1 | Time-bound offers and promo codes with eligibility rules and revenue/usage visibility. | • Operator creates promotions with validity period and discount rules<br>• Eligibility rules control who can use the promotion<br>• Promo code validated at checkout<br>• Revenue impact and usage counts visible to operators | M4.2, M4.3 |

### 5.7 Module 7: Operations & Analytics (Enhanced)

| ID | Feature | Priority | Description | Acceptance Criteria | Dependencies |
|----|---------|----------|-------------|---------------------|--------------|
| M7.8 | Advanced Charts | P2 | Richer visual insight for operations and finance. | • Interactive charts for revenue trends, member growth, and utilization<br>• Drill-down from chart to underlying data<br>• Date range and location filters on all charts | M7.3 |
| M7.9 | Custom Reports | P2 | Flexible report creation for advanced operators. | • Operator selects dimensions and metrics for custom report<br>• Reports saved and reusable<br>• Custom reports respect role-based data access | M7.3 |
| M7.10 | Scheduled Reports | P2 | Automated report delivery on recurring cadence. | • Operator schedules reports for daily, weekly, or monthly delivery<br>• Reports delivered via email in configured format<br>• Schedule editable and cancellable | M7.3, M7.4, M5.2 |
| M7.11 | Churn Dashboard | P2 | Retention-risk visibility and intervention tracking. | • Dashboard displays members at risk of churning<br>• Risk factors and engagement signals visible per member<br>• Intervention actions tracked with outcome metrics | M1.10, M7.2 |
| M7.12 | Trainer Performance Dashboard | P2 | Performance oversight and comparison across trainers. | • Dashboard shows trainer metrics (sessions, ratings, revenue, no-shows)<br>• Comparison view across trainers within location<br>• Date range and metric filters available | M2.1, M3.1, M2.11 |

### 5.8 Module 8: POS & Retail (NEW)

| ID | Feature | Priority | Description | Acceptance Criteria | Dependencies |
|----|---------|----------|-------------|---------------------|--------------|
| M8.1 | Point of Sale | P0 | Product catalog, quick sale interface, barcode scanning, multiple payment methods, receipts, member discounts, and daily POS reports. | • Product catalog managed with name, SKU, price, category, tax rate<br>• Quick sale interface optimized for speed with large touch targets<br>• Multiple payment methods supported (cash, card, UPI)<br>• POS uses shared payment lifecycle; receipts generated per sale | M4.1, M4.6 |
| M8.2 | Inventory Management | P1 | Stock levels, low-stock alerts, adjustments with reason tracking, reorder notifications, and supplier tracking. | • Stock levels tracked per product<br>• Low-stock alerts trigger at configurable threshold<br>• Stock adjustments require reason (damaged, lost, restocked)<br>• Append-only stock history maintained for audit | M8.1, M5.2 |

### 5.9 Platform Foundation (Enhanced)

| ID | Feature | Priority | Description | Acceptance Criteria | Dependencies |
|----|---------|----------|-------------|---------------------|--------------|
| P6 | Offline Check-in Fallback | P1 | Local check-in capability when connectivity is interrupted, with sync on reconnection | • Check-in records queued locally when offline detected<br>• Queued check-ins sync automatically on reconnection<br>• Conflict resolution handles duplicate or stale entries | P4, M1.4 |

---

## 6. Phase 3 — Enterprise & Native App (~25 Features)

### 6.1 Module 4: Billing (Enterprise)

| ID | Feature | Priority | Description | Acceptance Criteria | Dependencies |
|----|---------|----------|-------------|---------------------|--------------|
| M4.14 | International Payments | P0 | Payment coverage beyond India via Stripe integration for international markets. | • Stripe integration supports international card and payment methods<br>• Multi-currency checkout available<br>• Currency conversion handled transparently | M4.1 |
| M4.15 | Invoice Customization | P1 | Branded finance outputs per operator with custom logo, colors, and fields. | • Operator customizes invoice layout with branding<br>• Custom fields added to invoice template<br>• Preview available before applying changes | M4.5 |
| M4.16 | Bulk Invoicing | P1 | Scale billing support for larger operators with batch invoice generation. | • Batch invoices generated for member cohorts<br>• Bulk operation progress visible to operator<br>• Failed invoices reported with retry option | M4.5 |
| M4.17 | Chargeback Management | P2 | Mature dispute handling with evidence workflows and resolution tracking. | • Chargeback notifications captured from payment provider<br>• Evidence collection workflow for dispute response<br>• Chargeback outcomes tracked and reported<br>• Impact on member status handled per policy | M4.1, M4.10 |

### 6.2 Module 5: Notifications (Advanced)

| ID | Feature | Priority | Description | Acceptance Criteria | Dependencies |
|----|---------|----------|-------------|---------------------|--------------|
| M5.15 | Unified Inbox | P2 | Cross-channel message visibility in a single view. | • All sent and received messages visible in one inbox<br>• Messages filterable by channel, status, and member<br>• Reply capability from unified view where channel supports it | M5.1–M5.5 |
| M5.16 | Corporate Wellness Dashboard | P2 | Employer-level engagement visibility for corporate wellness programs. | • Corporate account views aggregate employee engagement metrics<br>• Participation rates and activity trends displayed<br>• Reports exportable for corporate stakeholders | M1.1, M7.1 |
| M5.17 | Corporate Bulk Memberships | P2 | Bulk membership administration for corporate use cases. | • Corporate accounts purchase memberships in bulk<br>• Individual members activated under corporate umbrella<br>• Billing consolidated at corporate level<br>• Member list managed by corporate admin or gym operator | M4.2, M1.1 |

### 6.3 Module 7: Operations (Enterprise)

| ID | Feature | Priority | Description | Acceptance Criteria | Dependencies |
|----|---------|----------|-------------|---------------------|--------------|
| M7.13 | Multi-Currency Support | P2 | Reporting expansion for international markets. | • Reports display values in local currency<br>• Currency conversion applied at transaction or reporting level<br>• Multi-currency totals reconcilable | M4.14, M7.3 |
| M7.14 | Regional Tax Compliance | P2 | Expanded tax and reporting complexity beyond India baseline. | • Tax rules configurable per region<br>• Tax reports generated for multiple jurisdictions<br>• Compliance exports available per regional requirement | M4.5, M7.4 |
| M7.15 | Franchise Royalty Tracking | P2 | Franchise-specific commercial visibility and royalty calculation. | • Royalty rules configurable per franchise agreement<br>• Royalty reports generated per period<br>• Franchise-level revenue breakdown available | M7.1 |
| M7.16 | Advanced RBAC | P0 | Granular governance with custom roles and fine-grained permission controls. | • Custom roles created with selected permissions<br>• Permissions assignable at granular resource level<br>• Role changes audited and effective immediately | Roles & Permissions |
| M7.17 | Audit & Compliance Reports | P1 | Formal evidence and governance reporting for enterprise requirements. | • Compliance reports generated for audit periods<br>• Reports include access logs, data changes, and policy adherence<br>• Export in formats suitable for external auditors | M7.5 |
| M7.18 | SLA Dashboard | P1 | Platform health and service-level visibility. | • Dashboard displays uptime, response times, and error rates<br>• SLA thresholds configurable with alerting<br>• Historical SLA compliance trend visible | P5 |

### 6.4 Module 9: Digital Content (NEW)

| ID | Feature | Priority | Description | Acceptance Criteria | Dependencies |
|----|---------|----------|-------------|---------------------|--------------|
| M9.1 | Workout Program Builder | P0 | Trainers create structured workout programs (weeks → days → exercises) with exercise library and member assignment. | • Trainer builds programs with week/day/exercise structure<br>• Exercise library with 100+ pre-built entries available<br>• Programs assignable to individual members<br>• Member tracks completion in PWA | M2.1, M1.8 |
| M9.2 | Video Library | P1 | Upload, categorize, and stream workout/instructional videos with engagement tracking. | • Trainer uploads videos categorized by type, difficulty, and duration<br>• Members stream videos via PWA<br>• Videos linkable to exercises in workout programs<br>• View count and engagement tracked | M9.1, M1.8 |
| M9.3 | Virtual / Live Classes | P1 | Live class streaming with scheduling, RSVPs, attendance tracking, recording, and hybrid mode. | • Live classes scheduled with virtual room links<br>• Members RSVP and join via streaming integration<br>• Session recordings available for on-demand replay<br>• Hybrid mode supports in-person and virtual attendees | M3.8, M9.2 |

### 6.5 Platform Foundation (Enterprise)

| ID | Feature | Priority | Description | Acceptance Criteria | Dependencies |
|----|---------|----------|-------------|---------------------|--------------|
| P7 | White-Label Portal | P0 | Custom branding per gym (logo, colors, domain) | • Operator configures logo, color scheme, and custom domain<br>• Branding applied across PWA and email templates<br>• Preview available before publishing | P1, P4 |
| P8 | Multi-Language Support | P1 | Localization for Hindi, Tamil, Telugu, Kannada, and additional languages | • Language selectable per user or per organization<br>• All UI strings served from translation files<br>• Fallback to English for untranslated keys | P4 |
| P9 | Public API Access | P0 | External partner access with governance, onboarding, and rate-limiting | • API keys issued via developer portal with scoped permissions<br>• Rate limiting enforced per API key<br>• OpenAPI spec published and versioned | P1, P3 |
| P10 | Webhook Management | P1 | Outbound event delivery for external system integration | • Operator registers webhook endpoints with event filters<br>• Webhook payloads signed for verification<br>• Failed deliveries retried with exponential backoff | P1, P5 |
| P11 | Enterprise SSO / SAML | P0 | Single sign-on for enterprise and corporate accounts | • SAML 2.0 identity provider integration supported<br>• SSO login bypasses local credential flow<br>• User provisioning via SAML attributes on first login | P2 |
| P12 | Automation Integrations | P1 | Zapier and similar automation platform connectivity | • Trigger events published for key business actions<br>• Zapier-compatible webhook format supported<br>• Action endpoints available for common operations | P9, P10 |
| P13 | Native Mobile App | P0 | iOS and Android native app via React Native | • Feature parity with PWA for member-facing flows<br>• Push notifications via native channels (APNs/FCM)<br>• App published to App Store and Google Play | P4, P2 |

---

## 7. Phase 4 — Marketplace & Wellness (~12+ Features)

Phase 4 extends GymFlow into marketplace, wellness, and ecosystem expansion for 1,000+ gym scale.

| ID | Feature | Priority | Description | Acceptance Criteria | Dependencies |
|----|---------|----------|-------------|---------------------|--------------|
| M10.1 | Trainer Marketplace | P1 | Cross-gym trainer discovery and booking with marketplace visibility, governed availability, and cross-organization commercial controls. | • Members discover eligible trainers across participating gyms<br>• Marketplace bookings respect trainer availability and marketplace rules<br>• Cross-gym commercial split and settlement visibility available to operators<br>• Marketplace participation is opt-in per organization or gym | M2.1, M3.1, M4.4 |
| M10.2 | Wearable Integrations | P2 | Member-authorized sync of wearable activity and wellness data into progress and engagement workflows. | • Member connects supported wearable provider with explicit consent<br>• Steps, workouts, or activity summaries sync into member timeline<br>• Sync failures and stale connections are visible to member and support staff<br>• Disconnected providers stop future imports immediately | M1.8, M5.7 |
| M10.3 | Marketplace Aggregators | P1 | Distribution to external fitness marketplaces with booking, attendance, and settlement reconciliation. | • Participating gyms publish eligible inventory to supported aggregators<br>• External bookings reconcile into GymFlow booking and attendance records<br>• Cancellation and no-show outcomes sync back to aggregator workflows where supported<br>• Settlement differences are visible to operators for reconciliation | M3.8, M4.9 |
| M10.4 | Nutrition Tracking | P2 | Member nutrition journaling and meal-plan guidance aligned with wellness goals and trainer support workflows. | • Member logs meals and nutrition summaries in the self-service experience<br>• Trainers or nutrition staff can publish structured meal plans where enabled<br>• Nutrition history and adherence trends are visible over time<br>• Nutrition data follows the same consent and privacy controls as other wellness data | M1.8, M9.1 |
| M10.5 | Merchandise / E-commerce | P1 | Online merchandise catalog and checkout integrated with retail operations, payments, and fulfillment status. | • Members browse and purchase merchandise online
<br>• Inventory stays aligned with POS stock where products are shared
<br>• Orders show payment, fulfillment, and cancellation state to operators and members
<br>• Receipts and tax handling follow the shared billing rules | M8.1, M8.2, M4.6 |
| M10.6 | AI Chatbot | P2 | AI-assisted member support for FAQs, policy answers, booking guidance, and complaint routing with human escalation controls. | • Chatbot answers only from approved knowledge and policy sources
<br>• Booking or complaint intents route into supported operational workflows instead of bypassing them
<br>• Human escalation path is available for unresolved or sensitive conversations
<br>• Conversations are logged with clear disclosure that AI assistance is in use | M5.15, M6.2 |
| M10.7 | Heart-Rate Monitoring | P2 | Live heart-rate display and class-session telemetry for participating members during supported group sessions. | • Supported devices stream heart-rate data into live class views
<br>• Members opt in before live telemetry is displayed
<br>• Instructors can view session-level heart-rate zones for active participants
<br>• Session summaries are stored only for approved retention windows | M3.8, M10.2 |
| M10.8 | Equipment Maintenance | P1 | Equipment registry, maintenance schedules, issue reporting, and downtime visibility for operational safety and planning. | • Operators register equipment with location, type, and service intervals
<br>• Preventive maintenance schedules and service history are tracked
<br>• Equipment issues can be reported, assigned, and resolved with audit history
<br>• Out-of-service equipment is visible in affected booking or facility views where relevant | M3.12, M7.3 |

---

## 8. Cross-Module Dependency Map

| Source Module | Depends On | Key Integration Points |
|---------------|------------|------------------------|
| **M1: Member Lifecycle** | M4: Billing | Membership activation, renewal, pause, expiry linked to payment outcomes |
| **M1: Member Lifecycle** | M5: Notifications | Renewal reminders, expiry alerts, lifecycle messaging |
| **M1: Member Lifecycle** | M7: Operations | Reporting, dashboards, audit visibility |
| **M2: Trainer & Staff** | M3: Booking | Availability and session execution |
| **M2: Trainer & Staff** | M4: Billing | Commissions, payables, settlements |
| **M2: Trainer & Staff** | M5: Notifications | Onboarding, scheduling, and payout communications |
| **M3: Booking** | M2: Trainer | Availability and assignment context |
| **M3: Booking** | M4: Billing | Session charges, penalties, refunds |
| **M3: Booking** | M5: Notifications | Confirmations, reminders, changes, follow-ups |
| **M4: Billing** | M1: Member Lifecycle | Activation, renewal, pause, and expiry consequences |
| **M4: Billing** | M3: Booking | Session-linked charges and refund consequences |
| **M4: Billing** | M2: Trainer | Commissions and payables |
| **M4: Billing** | M5: Notifications | Receipts, reminders, refund updates, payment links |
| **M5: Notifications** | M1, M3, M4 | Triggered by lifecycle, booking, and billing events |
| **M5: Notifications** | M6: CRM | Campaign and follow-up delivery (Phase 2) |
| **M6: Marketing & CRM** | M1: Member Lifecycle | Lead conversion into active members |
| **M6: Marketing & CRM** | M4: Billing | Promotional pricing and conversion-linked payments |
| **M6: Marketing & CRM** | M5: Notifications | Campaign delivery channels |
| **M7: Operations** | All Modules | Aggregates events, transactions, and reporting outcomes |
| **M8: POS** | M4: Billing | Shared payment lifecycle for POS transactions |
| **M9: Content** | M2: Trainer | Program creation and assignment |
| **M9: Content** | M3: Booking | Virtual class scheduling |

---

## 9. Payment Status Lifecycle

All payment-related transactions (membership, booking, POS) follow a shared status lifecycle:

```
                    ┌──────────────┐
                    │   PENDING    │
                    └──────┬───────┘
                           │
                    ┌──────▼───────┐
                    │  AUTHORIZED  │
                    └──────┬───────┘
                           │
                ┌──────────┴──────────┐
                │                     │
         ┌──────▼───────┐     ┌──────▼───────┐
         │  SUCCEEDED   │     │    FAILED    │
         └──────┬───────┘     └──────────────┘
                │
        ┌───────┴────────┐
        │                │
┌───────▼────────┐ ┌─────▼──────────────┐
│    REFUNDED    │ │ PARTIALLY_REFUNDED │
└────────────────┘ └────────────────────┘

         ┌────────────────┐
         │    CANCELED    │ (can occur from PENDING or AUTHORIZED)
         └────────────────┘
```

**States:**

| Status | Description |
|--------|-------------|
| PENDING | Payment initiated, awaiting provider response |
| AUTHORIZED | Payment authorized by provider, awaiting capture |
| SUCCEEDED | Payment captured and confirmed |
| FAILED | Payment attempt failed at provider or business-rule level |
| PARTIALLY_REFUNDED | Partial refund processed against a succeeded payment |
| REFUNDED | Full refund processed against a succeeded payment |
| CANCELED | Payment canceled before completion (from PENDING or AUTHORIZED) |

**Rules:**
- All modules (Billing, Booking, POS) share this lifecycle — no module-specific payment states
- Status transitions drive notifications, reporting, and downstream business logic
- Refund states link to credit notes and dispute resolution workflows

---

## 10. Feature Summary by Phase

| Phase | Feature Count | Key Modules | Target |
|-------|:------------:|-------------|--------|
| **Phase 1a — Core Operations MVP** | ~35 | M1 (8), M2 (3), M3 (3), M4 (7), M5 (5), M7 (5), Platform (5) | 5–10 beta gyms |
| **Phase 1b — Revenue Polish** | ~14-18 | M1 (1), M2 (2), M3 (4), M4 (3), M5 (1), M7 (2) | 20–50 gyms |
| **Phase 2 — Engagement + CRM + POS** | ~40-45 | M1 (7), M2 (7), M3 (7), M4 (2), M5 (8), M6 (5), M7 (5), M8 (2), Platform (1) | 100–200 gyms |
| **Phase 3 — Enterprise & Native App** | ~25 | M4 (4), M5 (3), M7 (6), M9 (3), Platform (7) | 300–500 gyms |
| **Phase 4 — Marketplace & Wellness** | ~12+ | M10 marketplace and wellness expansion | 1,000+ gyms |
| **Total** | **~130+** | 9 modules + platform foundation + Phase 4 expansion | — |
