← [Architecture](02-architecture-tech-stack.md) | [Index](00-index.md) | [Next](04-module-member-lifecycle.md) →

# PART 3: USER ROLES & PERMISSIONS (RBAC)

| Role | Scope | Permissions |
|------|-------|-------------|
| **Super Admin** | Platform-wide | Full system control, compliance, audit, all gyms, platform settings |
| **Gym Owner** | All owned locations | Settings, billing, reports, staff management across all locations |
| **Manager** | Single location | Member/trainer management, booking, reports, check-in overrides |
| **Trainer** | Own data only | View schedule, earnings, session bookings, ratings, member interactions |
| **Staff** | Single location | Check-in members, record cash payments, manual overrides, front desk ops |
| **Member** | Own data (via PWA) | View profile, bookings, invoices, check-in history, points/badges, book sessions |

**Permission Matrix:**

| Resource | Super Admin | Gym Owner | Manager | Trainer | Staff | Member |
|----------|:-----------:|:---------:|:-------:|:-------:|:-----:|:------:|
| Gym Settings | CRUD | CRUD (own) | R | — | — | — |
| Members | CRUD (all) | CRUD (own gyms) | CRUD | R (assigned) | R + Check-in | R (self) |
| Trainers | CRUD (all) | CRUD (own gyms) | CRUD | R (self) | R | R (public profile) |
| Bookings | CRUD (all) | CRUD (own gyms) | CRUD | RU (own) | R | CRU (own) |
| Payments | CRUD (all) | CRUD (own gyms) | CR | R (own earnings) | C (cash entry) | R (own) |
| Reports | All | Own gyms | Own location | Own stats | — | — |
| Audit Logs | CRUD | R (own gyms) | R (own location) | — | — | — |
| Leads (Phase 2) | CRUD (all) | CRUD (own gyms) | CRUD | — | CR | — |
| POS (Phase 2) | CRUD (all) | CRUD (own gyms) | CRUD | — | CRU | — |

### Identity Model — UserAccount Entity

All authenticated users (Members, Trainers, Staff, Owners, Super Admins) are represented by a single `UserAccount` entity that maps to WorkOS external identities. Role-specific profiles (Member, Trainer) are linked via foreign key.

**Data Model:**
```java
@Entity
@Table(name = "user_accounts")
public class UserAccount {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID gymId;

    @Column(unique = true, nullable = false)
    private String workosUserId; // WorkOS external identity ID

    private String email;
    private String name;
    private String phone;

    @Enumerated(EnumType.STRING)
    private UserRole role; // SUPER_ADMIN, GYM_OWNER, MANAGER, TRAINER, STAFF, MEMBER

    private UUID memberProfileId;  // populated if role = MEMBER
    private UUID trainerProfileId; // populated if role = TRAINER

    private boolean active;
    private Instant lastLoginAt;
    private Instant createdAt;
    private Instant updatedAt;
}
```

**Key Design Decisions:**
- All RBAC checks reference `UserAccount.role`, not individual profile tables
- Audit logs reference `UserAccount.id` as the actor
- A single person can have multiple roles (e.g., a trainer who is also a member) via separate UserAccount records or a role set — **Decision: role set (jsonb) vs. single role TBD**
- WorkOS webhook `user.created` auto-provisions a `UserAccount` record

---

**See also:** [Architecture & Tech Stack](02-architecture-tech-stack.md), [Executive Summary](01-executive-summary.md)
