← [Billing & Payments](07-module-billing-payments.md) | [Index](00-index.md) | [Next](09-module-marketing-crm.md) →

## MODULE 5: NOTIFICATIONS & ENGAGEMENT

**Purpose:** Drive member engagement, reduce churn (target: 30–40% reduction), and keep all user accounts informed through timely multi-channel notifications.

### M5.1 SMS Notifications (P0)

- SMS gateway: MSG91 (primary for India)
- DLT registration for Indian SMS (mandatory compliance) — sender ID, template registration
- Types: Booking Confirmation, Reminders (2hr before session), Payment Succeeded, Refund Update, Expiry Reminders, Win-back
- Delivery status tracking (sent, delivered, failed, DND)
- Rate limiting (max 3 SMS/day per member for non-transactional)
- Opt-out handling (STOP keyword)
- Cost tracking per gym

---

### M5.2 Email Notifications (P0)

- Email service: SendGrid
- HTML email templates with responsive design (MJML-based)
- Calendar invites (.ics attachment) for bookings
- Types: Welcome, Booking Confirmation, Payment Receipt, Refund Update, Expiry Reminder, Invoice, Payout Settlement Summary
- PDF invoice attachment for payment emails
- Unsubscribe link in marketing emails (CAN-SPAM/GDPR compliant)
- Bounce and complaint tracking

---

### M5.3 WhatsApp Notifications (P0)

**WhatsApp Business API integration via MSG91 or Gupshup.**

This is a **P0 channel for India** — WhatsApp has 500M+ users in India and is the primary digital communication channel.

- **Message Types:**
  - Booking confirmation with action buttons (Confirm / Cancel)
  - Payment receipt with invoice link
  - Refund update with expected turnaround / completion status
  - Expiry reminders (30/14/7/3/0/+7 day schedule)
  - Session reminder (2 hours before PT session)
  - Win-back messages for churned members
  - Session confirmation request (post-session: "Did your session happen?")
  - Payment link delivery
- Rich message templates with CTAs (WhatsApp-approved)
- Template registration and approval workflow with WhatsApp
- Opt-in management (DPDPA compliant — explicit consent during registration)
- Delivery status tracking (sent, delivered, read, failed)
- Fallback to SMS if WhatsApp delivery fails

---

### M5.4 In-App Notifications (P0)

- Real-time via Spring WebSocket (STOMP push)
- Notification bell with unread count badge
- Notifications target one user account; the same account can receive different role-context views when it acts as member, trainer, staff, or manager.
- Notification types by role:
  - **Manager:** New member registered, payment succeeded, session flagged, trainer no-show, system alerts, expiring memberships
  - **Trainer:** New booking, session completed, payout in transit, payout settled, member rating received
  - **Member:** Booking confirmed/cancelled, points earned, badge unlocked, streak reminder, payment receipt, refund update
- Click to navigate to relevant page
- Persist for 30 days
- Mark-as-read (individual or all)

---

### M5.5 Push Notifications — PWA (P0)

- Web push via service worker (Workbox + FCM)
- Permission request on first PWA login
- Types: Booking reminders, payment receipts, expiry alerts, streak warnings, session confirmations
- User preference controls (opt-in/out per category)
- Scheduled delivery (e.g., morning motivation messages)

---

### M5.6 Notification Templates (P1)

- Template editor with variable support (WYSIWYG for email, plain text for SMS/WhatsApp)
- Variables: `{{member_name}}`, `{{trainer_name}}`, `{{gym_name}}`, `{{date}}`, `{{time}}`, `{{amount}}`, `{{expiry_date}}`, `{{booking_id}}`, `{{payment_link}}`, `{{qr_code_url}}`
- Preview before save (renders with sample data)
- Default templates pre-loaded per gym (with reset option)
- Variable validation (prevent undefined variables)
- Template versioning

**Data Model:**
```java
@Entity
@Table(name = "notifications")
public class Notification {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID gymId;

    private UUID recipientUserId;

    @Enumerated(EnumType.STRING)
    private RecipientRoleContext recipientRoleContext; // MEMBER, TRAINER, STAFF, MANAGER

    @Enumerated(EnumType.STRING)
    private NotificationChannel channel; // SMS, EMAIL, WHATSAPP, PUSH, IN_APP

    private UUID templateId;
    private String subject;
    private String body;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, String> variables;

    @Enumerated(EnumType.STRING)
    private NotificationStatus status; // QUEUED, SENT, DELIVERED, FAILED, BOUNCED, READ

    private String externalId; // gateway reference ID
    private Instant sentAt;
    private Instant deliveredAt;
    private Instant failedAt;
    private String failureReason;
    private Instant createdAt;
}
```

---

### M5.7 Points System (P0 — Phase 2)

| Action | Points |
|--------|--------|
| Every workout visit | 10 pts |
| 5 workouts in a week | 50 bonus pts |
| Group class attendance | 15 pts |
| PT session completed | 25 pts |
| 7-day streak | 100 pts |
| 14-day streak | 200 pts |
| 30-day streak | 500 pts |
| Referral (friend joins) | 200 pts |
| Profile completion | 50 pts |
| First feedback submitted | 25 pts |

- Points awarded immediately after action (event-driven)
- Points history log with reasons and references
- No point expiry (configurable per gym)
- Visit-based rewards remain a Phase 2 engagement feature; Phase 1 booking and attendance flows do not depend on offline check-in

**Data Model:**
```java
@Entity
@Table(name = "member_gamification")
public class MemberGamification {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID memberId;
    private UUID gymId; // Required for RLS multi-tenant isolation
    private Integer totalPoints;

    @Enumerated(EnumType.STRING)
    private GamificationTier currentTier; // BRONZE, SILVER, GOLD, PLATINUM

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<String> badgesEarned;

    private Integer currentStreakDays;
    private Integer longestStreakDays;
    private Integer totalWorkouts;
    private LocalDate lastActivityDate;
    private Instant createdAt;
}

@Entity
@Table(name = "points_log")
public class PointsLog {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID memberId;
    private UUID gymId; // Required for RLS multi-tenant isolation
    private Integer pointsEarned;

    @Enumerated(EnumType.STRING)
    private PointsReason reason; // CHECKIN, WORKOUT, STREAK, PT_SESSION, CLASS, CHALLENGE, REFERRAL, PROFILE

    private UUID referenceId;
    private Instant transactionDate;
}
```

---

### M5.8 Badges & Achievements (P0 — Phase 2)

**Tier System:**

| Tier | Points Range | Example Badges |
|------|-------------|----------------|
| 🥉 Bronze | 0–500 | First Workout, Week Warrior, Trainer's Choice, Early Bird |
| 🥈 Silver | 500–1,500 | Consistency Champion, Strength Seeker, Community Star, 30-Day Streak |
| 🥇 Gold | 1,500–5,000 | Transformation Master, Century Club (100 visits), Iron Will |
| 💎 Platinum | 5,000+ | Lifetime Achievement, Hall of Fame, Gym Legend |

- Badges unlock automatically at milestones
- Visual badge display on member profile (PWA)
- Push notification + WhatsApp on badge unlock
- Shareable badge cards (social media)

---

### M5.9 Leaderboards (P0 — Phase 2)

- Weekly, Monthly, All-Time rankings
- Gym-wide leaderboard
- Friend-based leaderboard (social circle)
- Gender-based leaderboard
- Top members by: points, streaks, sessions, visits
- Updated hourly (Spring Scheduler)
- Privacy controls (opt-out of public leaderboard)

---

### M5.10 Challenges (P0 — Phase 2)

- System challenges: "30-Day Transformation" (₹500 reward), "Cardio King" (free smoothie), "New Year New Me" (January special)
- Custom challenges created by gym managers
- Friend challenges (private 1v1 or group competitions)
- Progress tracking with visual indicators (progress bars)
- Auto-reward on completion (points, credits, free sessions)
- Leaderboard per challenge

**Data Model:**
```java
@Entity
@Table(name = "challenges")
public class Challenge {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID gymId;
    private String challengeName;

    @Enumerated(EnumType.STRING)
    private ChallengeType challengeType; // SYSTEM, CUSTOM, FRIEND

    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private String targetMetric; // e.g., "visits", "hours", "sessions"
    private Integer targetValue;
    private Integer rewardPoints;
    private String rewardDescription;
    private Integer maxParticipants;
    private Instant createdAt;
}
```

---

### M5.11 Streak Tracking (P0 — Phase 2)

- Track consecutive gym visit days
- Smart streak: allows 1 rest day per week without breaking streak (configurable)
- Push notification + WhatsApp warnings when streak at risk ("Don't break your 14-day streak! Visit today 💪")
- Streak milestones with bonus points (7, 14, 30, 60, 90, 180, 365 days)
- Streak recovery: spend points to restore a broken streak (optional, gamification)

---

### M5.12 Rewards Redemption (P1 — Phase 2)

| Points | Reward |
|--------|--------|
| 100 pts | ₹100 gym credit |
| 250 pts | Free PT session |
| 500 pts | 1 month membership extension |
| 1,000 pts | ₹1,000 merchandise credit |
| 1,500 pts | Premium coaching consultation |

- Configurable reward catalog per gym
- Points deducted on redemption
- Redemption history
- Manager approval for high-value redemptions

---

### M5.13 Referral Program (P1 — Phase 2)

- Referral link/code generation per member
- Refer a friend → Both get reward (e.g., 200 points each, or free PT session)
- Track referral chain: who referred whom
- Referral conversion tracking (signed up → paid → retained)
- Configurable rewards and limits (max referrals per month)

---

### M5.14–M5.17 Advanced Engagement (Phase 2–3)

- **M5.14 Social Sharing** (P1) — Share achievements, badges, streaks on WhatsApp, Instagram, Facebook
- **M5.15 Unified Inbox** (P1 — Phase 2) — Centralized message center showing all notifications across channels (SMS + Email + WhatsApp + In-App + Push) with status
- **M5.16 Corporate Wellness Dashboard** (P1 — Phase 3) — Company-level view of employee gym usage
- **M5.17 Corporate Bulk Memberships** (P1 — Phase 3) — Bulk enrollment, company billing, employee engagement reports

---

**See also:** [Integrations](13-integrations.md) for SMS/Email/WhatsApp providers
