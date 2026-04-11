← [Architecture](02-architecture-tech-stack.md) | [Index](00-index.md) | [Next](04-module-member-lifecycle.md) →

# PART 3: USER ROLES & PERMISSIONS (RBAC)

| Role | Scope | Permissions |
|------|-------|-------------|
| **Super Admin** | Platform-wide | Full system control, compliance, audit, all gyms, platform settings |
| **Gym Owner** | Controlled organization / locations | Settings, billing, reports, staff management across single-site, chain, or franchisee-operated locations |
| **Manager** | Assigned location(s) | Member/trainer management, booking, reports, check-in overrides |
| **Trainer** | Own data only | View schedule, earnings, session bookings, ratings, member interactions |
| **Staff** | Assigned location(s) | Check-in members, record cash payments, manual overrides, front desk ops |
| **Member** | Own data (via PWA) | View profile, bookings, invoices, check-in history, points/badges, book sessions |

**Permission Matrix:**

| Resource | Super Admin | Gym Owner | Manager | Trainer | Staff | Member |
|----------|:-----------:|:---------:|:-------:|:-------:|:-----:|:------:|
| Gym Settings | CRUD | CRUD (controlled scope) | R | — | — | — |
| Members | CRUD (all) | CRUD (controlled scope) | CRUD | R (assigned) | R + Check-in | R (self) |
| Trainers | CRUD (all) | CRUD (controlled scope) | CRUD | R (self) | R | R (public profile) |
| Bookings | CRUD (all) | CRUD (controlled scope) | CRUD | RU (own) | R | CRU (own) |
| Payments | CRUD (all) | CRUD (controlled scope) | CR | R (own earnings) | C (cash entry) | R (own) |
| Reports | All | Controlled scope | Assigned locations | Own stats | — | — |
| Audit Logs | R + Export | R (controlled scope) | R (assigned locations) | — | — | — |
| Leads (Phase 2) | CRUD (all) | CRUD (controlled scope) | CRUD | — | CR | — |
| POS (Phase 2) | CRUD (all) | CRUD (controlled scope) | CRUD | — | CRU | — |

A single `UserAccount` can hold multiple roles from this matrix at the same time; effective permissions are the union of active scoped assignments. No application role can edit or delete audit log entries.

### Identity Model — UserAccount Entity

All authenticated users (Members, Trainers, Staff, Owners, Super Admins) are represented by a single `UserAccount` entity that maps to WorkOS external identities. The same account can hold multiple roles across different scopes. Role-specific profiles (Member, Trainer) are linked once per person.

**Data Model:**
```java
@Entity
@Table(name = "user_accounts")
public class UserAccount {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(unique = true, nullable = false)
    private String workosUserId; // WorkOS external identity ID

    private String email;
    private String name;
    private String phone;

    private UUID defaultOrganizationId;
    private UUID defaultGymId; // active location default for UI

    private UUID memberProfileId;  // populated if the user is also a member
    private UUID trainerProfileId; // populated if the user is also a trainer

    private boolean active;
    private Instant lastLoginAt;
    private Instant createdAt;
    private Instant updatedAt;
}

@Entity
@Table(name = "user_scope_assignments")
public class UserScopeAssignment {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID userAccountId;

    @Column(nullable = false)
    private UUID organizationId;

    private UUID gymId; // null = organization-wide assignment
    private UUID franchiseGroupId; // populated only for approved franchise roll-ups

    @Enumerated(EnumType.STRING)
    private UserRole role; // SUPER_ADMIN, GYM_OWNER, MANAGER, TRAINER, STAFF, MEMBER

    private boolean active;
}
```

**Key Design Decisions:**
- All RBAC checks resolve effective permissions from active `UserScopeAssignment` rows, not duplicate accounts
- One human = one `UserAccount`; multiple roles/scopes live in assignments
- Audit logs reference `UserAccount.id` as the actor and remain append-only / read-only in the application
- WorkOS webhook `user.created` auto-provisions a `UserAccount` record; the app remains the source of truth for roles and tenancy scope

### Tenancy Hierarchy

- `organization_id` = business entity. This supports single-site gyms, multi-location owners, franchisors, and franchisees.
- `gym_id` = physical location/site used for day-to-day operations.
- `franchise_group_id` = optional reporting relationship used for permitted franchisor ↔ franchisee roll-ups.
- Active location context changes the user's working view, not their underlying authorization scope.

---

**See also:** [Architecture & Tech Stack](02-architecture-tech-stack.md), [Executive Summary](01-executive-summary.md)
