← [Roles & Permissions](03-roles-permissions.md) | [Index](00-index.md) | [Next](05-module-trainer-staff.md) →

# PART 4: MODULES & FEATURES

> This part covers all 9 GymFlow modules. Each module is in its own file:
> [Module 1 (this file)](04-module-member-lifecycle.md) · [Module 2](05-module-trainer-staff.md) · [Module 3](06-module-booking-scheduling.md) · [Module 4](07-module-billing-payments.md) · [Module 5](08-module-notifications-engagement.md) · [Module 6](09-module-marketing-crm.md) · [Module 7](10-module-operations-analytics.md) · [Modules 8-9](11-module-pos-content.md)

---

## MODULE 1: MEMBER LIFECYCLE MANAGEMENT

**Purpose:** Manage the complete lifecycle of gym members — from registration through engagement, renewal, and churn prevention.

### M1.1 Member CRUD Operations (P0)

**What We're Building:**
- Member registration form with validation (name, email, phone, age, gender, membership plan, expiry date, emergency contact, medical info)
- Phone validation (10 digits, India format)
- Profile view, editing, archive, and compliance-driven deletion/anonymization workflow
- Profile photo upload (5MB limit, auto-resize 500×500). **Security:** MIME type validation (allowlist: JPEG, PNG, WebP only — reject SVG), re-encode image server-side to strip metadata/EXIF and prevent XSS, store in MinIO (S3) with `Content-Disposition: attachment`
- Auto-assign to `organization_id` and `gym_id` (organization + location scoping via PostgreSQL Row-Level Security)
- Prevent duplicate email/phone within the same location
- Append-only audit logging for each operation
- QR code token generation for check-in

**Data Model:**
```java
// Member Entity (JPA)
@Entity
@Table(name = "members")
public class Member {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID organizationId;

    @Column(nullable = false)
    private UUID gymId; // physical location/site

    @Version
    private Long version; // Optimistic locking for concurrent updates

    private String name;
    private String email;
    private String phone;
    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    private Gender gender; // MALE, FEMALE, OTHER

    private UUID membershipPlanId; // ID reference (not @ManyToOne) — keeps module boundaries clean for microservice extraction

    @Enumerated(EnumType.STRING)
    private MembershipStatus membershipStatus; // ACTIVE, EXPIRED, PAUSED, SUSPENDED, CANCELLED

    private LocalDate joinDate;
    private LocalDate expiryDate;
    private Double churnRiskScore;
    private Instant lastVisitDate;
    private String emergencyContactName;
    private String emergencyContactPhone;
    private String medicalConditions;
    private String profilePhotoUrl;
    private String qrCodeSecret; // HMAC secret for generating rotating signed QR tokens (5-min TTL)
    private boolean waiverSigned;
    private String waiverUrl;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<String> tags;

    private Instant createdAt;
    private Instant updatedAt;
    private Instant archivedAt;
    private Instant deletionRequestedAt;
    private Instant anonymizedAt;
}
```

**User Stories:**
1. As a gym manager, I can register a new member with validated details so that the member record is accurate.
2. As a gym manager, I can edit or archive a member so that records stay current.
3. As a staff member, I can search members by phone/email so that I can quickly find records at the front desk.

**Acceptance Criteria:**
- [ ] All required fields validated on submit
- [ ] Duplicate email/phone prevented within same location with clear error message
- [ ] Profile photo uploads and auto-resizes to 500×500
- [ ] Archive is reversible; deletion request follows the retention/minimization workflow instead of routine hard delete
- [ ] Every create/update/archive/delete-request operation logged in append-only audit trail
- [ ] QR code token auto-generated on member creation
- [ ] Performance: < 500ms for create/update operations

**Deletion & Retention Rule:**

Member deletion is a controlled compliance workflow, not a normal destructive admin action. After the retention/minimization process completes, the system keeps only the minimum data required for audit, compliance, and finance:

| Minimum Retained Data | Why It Stays |
|-----------------------|--------------|
| `member_id`, `organization_id`, `gym_id` | Referential integrity for retained records |
| Invoice/payment/tax document IDs, dates, amounts, statuses | Statutory financial retention |
| Consent / waiver evidence IDs, versions, timestamps | Compliance and legal defense |
| Deletion request + processed timestamps, reason code, actor IDs | Auditability |

Delete or anonymize everything else: name, email, phone, date of birth, gender, profile photo, emergency contacts, medical data, tags, QR secret, notes, and routine check-in history.

---

### M1.2 Bulk Member Import (P0)

**What We're Building:**
- CSV/XLSX file upload interface
- Template download with required columns: NAME, EMAIL, PHONE, AGE, GENDER, MEMBERSHIP_PLAN, EXPIRY_DATE
- Row-level validation (phone format, email, enums, date)
- **CSV injection protection:** Sanitize cells starting with `=`, `+`, `-`, `@`, `\t`, `\r` by prepending single quote — applies to both import preview and all CSV/XLSX exports
- Deduplication check against existing records within the gym
- Preview before import with error highlights
- Background processing via async job (max 5,000 members per import)
- Import report: success/skip/fail counts
- Failed rows can be exported and retried
- Import history with rollback capability
- Email notification on completion
- Data migration support from other platforms (CSV mapping wizard)

**Acceptance Criteria:**
- [ ] CSV and XLSX formats supported
- [ ] Row-level validation with clear error messages per row
- [ ] Duplicate records skipped (not failed)
- [ ] Transaction rollback on fatal errors
- [ ] Background processing for large imports (Spring @Async)
- [ ] Import report available after completion
- [ ] Downloadable error report for failed rows

---

### M1.3 Member Search & Filtering (P0)

**What We're Building:**
- Real-time search as you type (< 200ms response via PostgreSQL full-text search with tsvector + GIN index)
- Full-text search across name, email, phone, member_id
- Advanced filters: Status, Membership Plan, Join Date Range, Expiry Date Range, Gender, PT Package, Last Visit, Churn Risk Score, Engagement Level, Custom Tags
- Saved filter presets per user
- Sorting: name, join date, expiry date, churn risk, last visit
- Cursor-based pagination (keyset, limit 20–100)
- Quick actions from results (send SMS, export, status change)
- Bulk actions: Send SMS/Email/WhatsApp, Export CSV, Status change, Tag members
- Export results to CSV

---

### M1.4 Membership Status Management (P0)

**What We're Building:**
- Status definitions: `ACTIVE`, `EXPIRED`, `PAUSED`, `SUSPENDED`, `CANCELLED`
- Valid transitions:
  - ACTIVE → EXPIRED / PAUSED / SUSPENDED / CANCELLED
  - EXPIRED → ACTIVE (renewal)
  - PAUSED → ACTIVE (resume)
  - SUSPENDED → ACTIVE (reinstate)
- Automatic status updates based on expiry dates (Spring Scheduler cron job, runs hourly)
- Manual override with required reason
- Status history log with timestamps and changed-by user
- Bulk status update capability
- Multi-channel notifications on status change (SMS + Email + WhatsApp)
- Membership freeze/pause with configurable max days and optional fee

---

### M1.5 Member Check-in / Check-out (P0)

**What We're Building:**
- Multiple check-in methods:
  - **QR code scan** (primary — member shows QR from PWA, staff scans)
  - **Phone number lookup** (manual fallback — staff enters phone at front desk)
  - **Member ID card / RFID** (optional hardware integration, future)
- Check-out logging (optional or auto-timeout after 4 hours)
- Visit duration tracking
- Check-in history view (member and gym-wide)
- Real-time gym occupancy counter (Redis counter + WebSocket STOMP push to dashboard)
- Daily/weekly attendance reports
- Offline check-in fallback (optional enhancement after Phase 1, if justified by pilot demand)

**Acceptance Criteria:**
- [ ] QR code check-in completes in < 2 seconds
- [ ] Phone lookup returns result in < 500ms
- [ ] Occupancy counter updates on dashboard within 2 seconds via WebSocket
- [ ] Online QR and phone check-in flows fully cover Phase 1 launch scope; offline queueing can ship later
- [ ] Check-in denied for EXPIRED/PAUSED/SUSPENDED members with clear reason displayed

---

### M1.6 Access Control Enforcement (P0)

**What We're Building:**
- Real-time membership validation on check-in (< 500ms decision)
- Access rules:
  - ACTIVE → Access GRANTED
  - EXPIRED / PAUSED / SUSPENDED / CANCELLED → Access DENIED
  - Outstanding balance → Conditional (configurable per gym)
  - Blacklisted → Access DENIED
- Denial reason displayed on check-in screen
- Staff override capability (requires reason logging + Manager approval for audit)
- All access attempts logged with timestamp, method, decision, staff_id
- Smart door lock integration (optional: HID, ZKTeco via REST API)
- Alerting for security-relevant denials (repeated denied access)

---

### M1.7 Expiry Notifications (P0)

**What We're Building:**
- Automated multi-channel delivery (SMS, Email, WhatsApp, Push):
  - 30 days before → Email (early reminder)
  - 14 days before → Email + SMS
  - 7 days before → Email + SMS + WhatsApp (urgency)
  - 3 days before → SMS + WhatsApp (final reminder)
  - 0 days (expiry day) → SMS notification
  - 7 days after → SMS + WhatsApp win-back offer
- Customizable notification templates per gym
- Notification history tracking per member
- Opt-out management (per channel)
- Renewal link pre-fills member details
- RBI e-mandate: Pre-debit notification 24 hours before auto-renewal charge

---

### M1.8 Self-Service Member Portal — PWA (P0)

**What We're Building:**
- Progressive Web App (installable on mobile home screen)
- Member login via phone OTP or email magic link (WorkOS)
- Features accessible to members:
  - View/update profile information
  - View membership status, plan details, expiry date
  - View check-in history and visit streak
  - View and download invoices (PDF)
  - Update payment method (links to Razorpay saved instruments)
  - Book/cancel/reschedule PT sessions
  - View trainer profiles and availability
  - Show QR code for check-in
  - View points, badges, leaderboard (Phase 2)
  - Submit feedback/complaints
- Push notifications via service worker
- Basic offline shell caching for profile view; offline QR display is a nice-to-have and not a Phase 1 exit criterion

**Acceptance Criteria:**
- [ ] PWA scores 90+ on Lighthouse
- [ ] Installable on iOS and Android via browser prompt
- [ ] QR code displays reliably online; offline display may ship after Phase 1
- [ ] Invoice download as PDF
- [ ] Push notification permission request on first login

---

### M1.9 Digital Waivers & Contracts (P1)

**What We're Building:**
- Digital waiver/liability form management
- Template creation by gym owner (rich text editor)
- E-signature capture (touch/mouse signature pad)
- Required before first check-in (configurable per gym)
- Auto-send waiver via email/WhatsApp on member registration
- Signed waiver stored as PDF in MinIO (S3-compatible storage)
- Waiver version tracking (new version requires re-signing)
- Minor consent: Under-18 members require guardian signature
- Bulk waiver status view (signed/unsigned)

---

### M1.10 Churn Risk Scoring (P1 — Phase 2)

**What We're Building:**
- Rule-based churn risk score calculated daily (Spring Scheduler)
- Formula: `score = (daysSinceLastVisit / membershipDurationDays) × 0.4 + (1 - avgWeeklyVisits / historicalAvg) × 0.3 + (1 - engagementScore) × 0.3`
- Risk levels:
  - **HIGH (> 0.7)** → Auto-trigger "We miss you!" message + credit offer
  - **MEDIUM (0.4–0.7)** → Personalized challenge invitation
  - **LOW (< 0.4)** → Upsell premium tier
- Auto-flag high-risk members on dashboard
- Bulk actions on at-risk cohorts (SMS, email, WhatsApp campaigns)
- Track intervention effectiveness (did the member return?)

---

### M1.11–M1.16 Enhanced Member Features (Phase 2)

- **M1.11 Workout Logging** (P1) — Log exercises, sets, reps, weights. Exercise library with categories
- **M1.12 Progress Photos** (P1) — Before/after photo comparison with date stamps
- **M1.13 Body Measurements** (P1) — Track weight, body fat %, chest, waist, arms, thighs over time with charts
- **M1.14 Member Feedback** (P1) — Post-visit feedback forms, complaint management, satisfaction tracking
- **M1.15 Family / Group Accounts** (P1) — Link family members under a single billing account, shared membership discounts, family dashboard
- **M1.16 Online Signup from Website** (P1) — Embeddable signup widget for gym website, plan selection, payment, auto-provisioning

---

See also: [Roles & Permissions](03-roles-permissions.md) for access control, [Billing](07-module-billing-payments.md) for membership plans
