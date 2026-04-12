← [Marketing & CRM](09-module-marketing-crm.md) | [Index](00-index.md) | [Next](11-module-pos-content.md) →

## MODULE 7: OPERATIONS & ANALYTICS

**Purpose:** Provide operational visibility, dashboard insight, reporting, auditability, gym configuration, and rollout readiness across single-site, multi-location, and franchise contexts.

## Planning Guardrail

This document defines the operating outcomes GymFlow must support.

It does not define dashboard transport, persistence structure, entity classes, or reporting implementation mechanics.

### M7.1 Multi-Location Dashboard (P0)

- Aggregate and location-level operational visibility within approved scope
- Clear switch between active working location and broader reporting context
- Support for owner and franchise roll-up views where permitted

### M7.2 Live KPI Cards (P0)

- Near-real-time operational visibility for core metrics
- Fast access to drill-down actions for expiring memberships, failed payments, and occupancy-sensitive operations
- Mobile-friendly operator visibility

### M7.3 Basic Reports (P1)

- Revenue, member, trainer, attendance, and booking reports
- Reporting periods suitable for daily operations and management review

### M7.4 Export (P1)

- Standard export capability for operational and compliance-supporting reports
- Scheduled report delivery as a later enhancement within this module

### M7.5 Audit Logs (P0)

- Append-only visibility into sensitive or important actions
- Search and export for authorized users
- Protection of sensitive fields in operator-facing views

### M7.6 Gym Settings (P0)

- Gym profile and business identity settings
- Operational policy settings such as timing, cancellation, notifications, and default commercial rules
- Configuration readiness for live use

### M7.7 Gym Onboarding Wizard (P0)

- Guided operator setup to reach first value quickly
- Clear progress visibility for the go-live journey
- Practical handling of required versus optional setup steps

### M7.8-M7.18 Enhanced Analytics (Phase 2-3)

- **M7.8 Advanced Charts** - Richer visual insight for operations and finance
- **M7.9 Custom Reports** - Flexible report creation for advanced operators
- **M7.10 Scheduled Reports** - Automated report delivery
- **M7.11 Churn Dashboard** - Retention-risk visibility and intervention tracking
- **M7.12 Trainer Performance Dashboard** - Performance oversight and comparison
- **M7.13 Multi-Currency Support** - Reporting expansion for broader markets
- **M7.14 Regional Tax Compliance** - Expanded tax/reporting complexity beyond the Phase 1 baseline
- **M7.15 Franchise Royalty Tracking** - Franchise-specific commercial visibility
- **M7.16 Advanced RBAC** - More granular governance and permission controls
- **M7.17 Audit & Compliance Reports** - Formal evidence and governance reporting
- **M7.18 SLA Dashboard** - Platform health and service-level visibility

## PLATFORM FOUNDATION

These are cross-cutting platform capabilities that enable all business modules.

| ID | Feature | Priority | Phase |
|----|---------|----------|-------|
| P1 | Multi-tenant architecture for organization and location boundaries | P0 | 1 |
| P2 | Authentication and identity foundation | P0 | 1 |
| P3 | Role-based access control | P0 | 1 |
| P4 | Progressive Web App delivery | P0 | 1 |
| P5 | Error handling, monitoring, logging, and tracing | P0 | 1 |
| P6 | Offline check-in fallback | P1 | 2 |
| P7 | White-label portal | P0 | 3 |
| P8 | Multi-language support | P1 | 3 |
| P9 | Public API access | P0 | 3 |
| P10 | Webhook management | P1 | 3 |
| P11 | Enterprise SSO / SAML | P0 | 3 |
| P12 | Automation integrations | P1 | 3 |
| P13 | Native mobile app | P0 | 3 |

## Cross-Module Dependencies

- Every operational module feeds this one through events, transactions, and reporting outcomes
- Security and compliance shapes what can be viewed, retained, and exported
- Roles and permissions define who can see which operational context

## Phase Intent

| Phase | Operations / Analytics Outcome |
|-------|---------------------------------|
| **Phase 1a** | Core dashboard, auditability, settings, and onboarding readiness |
| **Phase 1b** | Better reports and exports for pilot and early-scale operators |
| **Phase 2-3** | More advanced analytical, compliance, franchise, and service-level oversight |

## Open Decisions Deferred To Implementation

- Exact real-time delivery mechanism details
- Reporting storage and aggregation strategy
- Dashboard refresh and drill-down implementation approach
- Internal audit-event capture model

---

**See also:** [Architecture](02-architecture-tech-stack.md) for platform direction, [DevOps](16-testing-devops.md) for operational readiness expectations
