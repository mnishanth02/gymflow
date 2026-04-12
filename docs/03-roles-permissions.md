← [Architecture](02-architecture-tech-stack.md) | [Index](00-index.md) | [Next](04-module-member-lifecycle.md) →

# PART 3: USER ROLES & PERMISSIONS (RBAC)

## Planning Guardrail

This document defines the access model, role scope, and authorization intent for GymFlow.

It does not define entity classes, database tables, claim mapping code, or framework-level enforcement details.

## Core Role Model

| Role | Scope | Permissions |
|------|-------|-------------|
| **Super Admin** | Platform-wide | Full system control, compliance, audit, all gyms, platform settings |
| **Gym Owner** | Controlled organization / locations | Settings, billing, reports, staff management across single-site, chain, or franchisee-operated locations |
| **Manager** | Assigned location(s) | Member and trainer operations, booking oversight, reports, controlled overrides |
| **Trainer** | Own work scope | Schedule, earnings, assigned bookings, ratings, approved member interactions |
| **Staff** | Assigned location(s) | Front desk operations, check-in, basic payment recording, guided operational actions |
| **Member** | Self scope | Profile, bookings, invoices, membership details, self-service features |

## Permission Matrix

| Resource | Super Admin | Gym Owner | Manager | Trainer | Staff | Member |
|----------|:-----------:|:---------:|:-------:|:-------:|:-----:|:------:|
| Gym Settings | CRUD | CRUD (controlled scope) | R | — | — | — |
| Members | CRUD (all) | CRUD (controlled scope) | CRUD | R (assigned) | R + operational actions | R (self) |
| Trainers | CRUD (all) | CRUD (controlled scope) | CRUD | R (self) | R | R (public profile only) |
| Bookings | CRUD (all) | CRUD (controlled scope) | CRUD | RU (own) | R | CRU (own) |
| Payments | CRUD (all) | CRUD (controlled scope) | CR | R (earnings context only) | C (guided cash entry) | R (own) |
| Reports | All | Controlled scope | Assigned locations | Own stats | — | — |
| Audit Logs | R + Export | R (controlled scope) | R (assigned locations) | — | — | — |
| Leads (Phase 2) | CRUD (all) | CRUD (controlled scope) | CRUD | — | CR | — |
| POS (Phase 2) | CRUD (all) | CRUD (controlled scope) | CRUD | — | CRU | — |

## Identity Planning Principles

- One human should map to one authenticated account.
- The same account may hold multiple active roles if business rules allow it.
- Effective permissions are the union of active scoped assignments.
- Authorization scope is explicit and auditable.
- No application role can edit or delete audit log history.

## Scope Model

- `organization` is the business boundary.
- `gym` or `location` is the operational boundary.
- Franchise reporting relationships are explicit and limited.
- Active location context changes the user's working view, not their underlying authorization rights.

## Authorization Rules By Design

### Super Admin

- Reserved for platform governance, platform support, compliance, and controlled tenant-wide operations.
- Should not be used as a shortcut for normal gym workflows.

### Gym Owner

- Operates within the organizations and locations they control.
- May review cross-location activity within approved scope.

### Manager

- Handles day-to-day operational workflows at assigned locations.
- Can perform controlled overrides where the product explicitly allows them.

### Trainer

- Access is intentionally narrower than manager access.
- Trainer views should focus on bookings, schedule, earnings, and approved member interactions.

### Staff

- Staff permissions should stay task-focused and operational.
- Sensitive actions should be bounded by approval, audit, or both.

### Member

- Member access is self-service only.
- Member-facing functionality should never expose operator-only controls.

## Planning Constraints

- Role sprawl should be avoided in Phase 1.
- Custom roles are a later-phase capability.
- Cross-location visibility must always stay within an approved business relationship.
- Shared-account behavior must remain understandable to operators and auditable by the platform.

## Phase Direction

| Phase | Access Focus |
|-------|--------------|
| **Phase 1** | Fixed core roles, scoped assignments, clear operator/member separation |
| **Phase 2** | Wider operational flows such as CRM and POS under the same scope model |
| **Phase 3** | More advanced RBAC, enterprise auth, and broader governance capabilities |

## Open Decisions Deferred To Implementation

- Exact token claim mapping and identity synchronization approach
- Internal authorization model structure and persistence design
- Enforcement mechanics at API, service, and data access layers
- Admin tooling for assignment review and audit support

---

**See also:** [Architecture & Tech Stack](02-architecture-tech-stack.md), [Executive Summary](01-executive-summary.md)
