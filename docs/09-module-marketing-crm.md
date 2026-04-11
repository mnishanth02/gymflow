← [Notifications](08-module-notifications-engagement.md) | [Index](00-index.md) | [Next](10-module-operations-analytics.md) →

## MODULE 6: MARKETING & CRM (Phase 2)

**Purpose:** Capture leads, manage the sales pipeline, run promotional campaigns, and convert prospects into paying members. Based on competitive analysis — 5+ competitors (Glofox, Wodify, GymMaster, WellnessLiving, Mindbody) offer CRM functionality.

### M6.1 Lead Capture (P0 — Phase 2)

- Website lead capture forms (embeddable widget, iframe or JavaScript snippet)
- Walk-in lead entry (staff/manager enters at front desk)
- Lead source tracking: Website, Walk-in, Referral, Social Media, Event, Phone, WhatsApp
- Auto-assign leads to staff/manager users based on rules (round-robin or territory)
- Duplicate lead detection

**Data Model:**
```java
@Entity
@Table(name = "leads")
public class Lead {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID gymId;

    private String name;
    private String email;
    private String phone;

    @Enumerated(EnumType.STRING)
    private LeadSource source; // WEBSITE, WALK_IN, REFERRAL, SOCIAL, EVENT, PHONE, WHATSAPP

    @Enumerated(EnumType.STRING)
    private LeadStatus status; // NEW, CONTACTED, TRIAL, NEGOTIATION, WON, LOST

    private UUID assignedToUserId; // user account with staff/manager role context

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<LeadNote> notes;

    private LocalDate followUpDate;
    private UUID convertedMemberId; // populated when lead converts
    private String lostReason;
    private Instant createdAt;
    private Instant updatedAt;
}
```

---

### M6.2 Lead Pipeline / CRM (P0 — Phase 2)

- Visual Kanban pipeline: New → Contacted → Trial → Negotiation → Won / Lost
- Drag-and-drop status changes
- Follow-up reminders (in-app + push)
- Lead activity timeline (calls, emails, visits)
- Conversion rate metrics per source, per assigned user
- Pipeline value forecasting

---

### M6.3 Trial / Guest Pass Management (P0 — Phase 2)

- Issue day passes or trial memberships (1, 3, 7 day configurable)
- Guest registration (minimal info: name, phone)
- QR code or front-desk validation for trial visit logging (Phase 2; not a Phase 1 dependency)
- Conversion tracking: trial → paid membership
- Auto-follow-up after trial expiry (WhatsApp + SMS)
- Trial member access restrictions (configurable: which areas, which classes)

---

### M6.4 Marketing Automation (P1 — Phase 2)

- Drip email/WhatsApp campaigns (triggered sequences)
- Triggers: Lead created, trial started, trial expired, membership expired, birthday, no visit for 14 days
- Audience segmentation: by plan, status, join date, visit frequency, churn risk, tags
- Campaign performance tracking: open rate, click rate, conversion rate
- A/B testing for subject lines and content

---

### M6.5 Promotion Management (P1 — Phase 2)

- Create time-limited offers (e.g., "Summer Sale: 30% off Annual Plan")
- Promo code generation (single-use or multi-use)
- Discount types: percentage, flat amount, free sessions
- Applicable to: specific plans, new members only, renewals, referrals
- Usage limits and expiry dates
- Promotion analytics (revenue generated, codes used)

---

**See also:** [Notifications](08-module-notifications-engagement.md) for marketing automation channels
