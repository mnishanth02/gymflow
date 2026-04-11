← [Member Lifecycle](04-module-member-lifecycle.md) | [Index](00-index.md) | [Next](06-module-booking-scheduling.md) →

## MODULE 2: TRAINER & STAFF MANAGEMENT

**Purpose:** Manage personal trainers and gym staff — role-linked profiles, certifications, commissions, scheduling, performance tracking, and payroll basics.

### M2.1 Trainer Profiles (P0)

**What We're Building:**
- Trainer profile linked to a single user account; the same account can also carry staff/manager roles
- Trainer registration form (name, email, phone, specializations, certifications, experience, languages)
- Document upload for certifications (PDF/image, stored in MinIO (S3-compatible storage))
- Bank account / UPI details for trainer payouts when enabled (encrypted in DB, decrypted only for payout execution)
- PAN number for tax compliance
- Trainer public profile (visible to members for booking via PWA)
- Profile photo upload

**Data Model:**
```java
@Entity
@Table(name = "trainers")
public class Trainer {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID gymId;

    private UUID userId; // single account can hold trainer + staff/manager roles

    private String name;
    private String email;
    private String phone;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<String> specializations; // STRENGTH, CARDIO, CROSSFIT, YOGA, PILATES, BOXING

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<Certification> certifications; // {name, documentUrl, verified}

    private Integer experienceYears;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<String> languages;

    private String bankAccountEncrypted; // AES-256 encrypted JSON {accountNumber, ifscCode, accountName}
    private String upiId;
    private String panNumber;
    private UUID commissionRateId;

    @Enumerated(EnumType.STRING)
    private TrainerStatus status; // PENDING_VERIFICATION, ACTIVE, ON_LEAVE, INACTIVE, SUSPENDED

    @Enumerated(EnumType.STRING)
    private VerificationStatus verificationStatus; // PENDING, VERIFIED, REJECTED

    private boolean onboardingCompleted;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Boolean> onboardingChecklist;

    private String profilePhotoUrl;
    private Instant createdAt;
    private Instant updatedAt;
}
```

---

### M2.2 Trainer Onboarding Workflow (P1)

**Onboarding Checklist:**
1. Personal details completed
2. Profile photo uploaded
3. At least one certification uploaded
4. Bank details / UPI provided (required only when trainer payouts are enabled)
5. Contract/agreement signed (digital signature)
6. Admin verification completed

- Document verification queue for admin/manager
- Approval → Status set to ACTIVE + access enabled on the linked user account (or invite sent if no account exists yet)
- Rejection → Reason communicated, can re-submit documents
- Trainer cannot conduct sessions until status = ACTIVE

---

### M2.3 Commission Configuration (P0)

**Configuration Levels (priority order):**
1. **Gym Default:** e.g., 50% gym / 50% trainer (configurable per gym)
2. **Trainer Override:** e.g., Up to 65% for senior trainers
3. **Plan Override:** e.g., 55/45 for premium PT packages

**Data Model:**
```java
@Entity
@Table(name = "commission_rates")
public class CommissionRate {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID gymId;

    private UUID trainerId; // null = gym default
    private UUID membershipPlanId; // null = applies to all plans

    @Column(nullable = false)
    private BigDecimal adminPercentage;

    @Column(nullable = false)
    private BigDecimal trainerPercentage;

    private BigDecimal gstRate;        // 18%
    private BigDecimal tdsPercentage;  // 10%
    private BigDecimal tcsPercentage;  // 1%
    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;
    private Instant createdAt;
}
```

- Admin % + Trainer % must equal 100% (validated)
- Changes apply to future sessions only (no retroactive changes)
- Append-only audit log of all commission changes
- Trainer notified via WhatsApp/email on rate changes

**Commission Calculation Engine (Corrected):**
```
gross_amount     = session_price
admin_share      = gross_amount × (admin_percentage / 100)
trainer_share    = gross_amount × (trainer_percentage / 100)
gst_on_service   = gross_amount × 0.18  (GST charged to member on full service)
tds_withholding  = trainer_share × 0.10  (if trainer turnover > ₹30L or not GST registered)
tcs_withholding  = trainer_share × 0.01  (if annual payment to trainer > ₹5L)
net_to_trainer   = trainer_share - tds_withholding - tcs_withholding
net_to_gym       = admin_share
```

**Example:** Member pays ₹1,180 (₹1,000 + 18% GST)
- Admin share: ₹500 (50% of ₹1,000)
- Trainer share: ₹500 (50% of ₹1,000)
- GST (₹180): Remitted to government by gym
- TDS on trainer: ₹50 (10% of ₹500)
- Net to trainer: ₹450
- Net to gym: ₹500 (before operating costs)

---

### M2.4 Trainer Status Management (P0)

- Statuses: `PENDING_VERIFICATION`, `ACTIVE`, `ON_LEAVE`, `INACTIVE`, `SUSPENDED`
- Leave/vacation tracking with date ranges and type (sick, personal, vacation)
- Automatic status updates based on leave dates (Spring Scheduler)
- Status visible on trainer list, profile, and scheduling calendar

---

### M2.5 Basic Earnings View (P1)

- Earnings dashboard for trainers:
  - Payout status: `PENDING` → `IN_TRANSIT` → `SETTLED` | `FAILED`
  - Session-wise breakdown with commission details
  - Monthly and lifetime totals
  - Payout history with settlement dates and references
  - Real-time earnings update after session completion
  - Trainer share remains `PENDING` until a payout destination is verified, when external payouts are enabled
  - Filter by date range
  - Export to PDF/Excel

---

### M2.6 Staff Scheduling (P1 — Phase 2)

- Shift management (morning / evening / full-day / custom)
- Staff coverage calendar (visual grid view)
- Shift swap requests between staff (with manager approval)
- Overtime tracking
- Conflict detection (double-booking staff)

---

### M2.7 Staff Time Clock (P2 — Phase 2)

- Clock in/out for all staff and trainers
- Hours worked tracking per day/week/month
- Late arrival and early departure flagging
- Overtime calculation based on configured rules
- Exportable timesheet for payroll processing
- Operational time clock remains a Phase 2 feature and is not required for Phase 1 session validation

---

### M2.8–M2.12 Enhanced Trainer Features (Phase 2)

- **M2.8 Daily Scorecard** (P0) — Sessions scheduled vs. completed, satisfaction rating, earnings for the day
- **M2.9 Trainer Leaderboard** (P0) — Top trainers by earnings, ratings, sessions completed
- **M2.10 Performance Badges** (P1) — "Top Performer", "Consistency Star", "Most Sessions", "5-Star Rated"
- **M2.11 Member Ratings** (P0) — Post-session satisfaction ratings (1–5 stars) with categories: Punctuality, Quality, Communication, Motivation
- **M2.12 Trainer-Member Chat** (P1) — Direct messaging between trainers and assigned members (in-app)

---

See also: [Booking](06-module-booking-scheduling.md) for session management, [Billing](07-module-billing-payments.md) for commission configuration
