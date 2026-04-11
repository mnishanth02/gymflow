← [Marketing & CRM](09-module-marketing-crm.md) | [Index](00-index.md) | [Next](11-module-pos-content.md) →

## MODULE 7: OPERATIONS & ANALYTICS

**Purpose:** Centralized dashboard for multi-location gym operations, real-time monitoring, reporting, gym configuration, and onboarding.

### M7.1 Multi-Location Dashboard (P0)

- Location selector dropdown with "All Locations" aggregate view across permitted scope
- Location-specific drill-down
- Active location context sets default filters without narrowing the caller's underlying authorization scope
- Side-by-side location comparison (optional)
- Role-based location access (managers see assigned location(s), owners see controlled locations, franchisor/franchisee roll-ups stay within approved hierarchy)

---

### M7.2 Live KPI Cards (P0)

**Real-time KPIs (< 2 sec refresh via Spring WebSocket STOMP):**

| KPI | Details |
|-----|---------|
| Active Members | Count + MoM % change (trend arrow) |
| Today's Revenue | Amount + MoM % change |
| Today's Check-ins | Count + vs. same day last week |
| PT Sessions Today | Completed count + vs. yesterday |
| Current Gym Occupancy | Live count (Redis counter) |
| Expiring Memberships | 7-day and 30-day outlook with [Send Reminder] action |
| Pending Renewals | Members due for renewal this week |
| Failed Payments | Count with [View All] link |

- Trend indicators (up/down arrows with % change)
- Click each card to drill down into detail views
- Mobile-responsive card layout
- Auto-refresh via WebSocket STOMP (no polling)

---

### M7.3 Basic Reports (P1)

- Revenue reports (daily/weekly/monthly/custom range)
  - Breakdown by: plan type, payment method, new vs. renewal
- Member reports (new, active, churned, expired, paused per period)
- Trainer reports (sessions completed, earnings, average rating)
- Attendance reports (daily check-ins, peak hours, average visit duration)
- Booking reports (bookings, cancellations, no-shows, utilization rate)

---

### M7.4 Export (P1)

- Export to PDF and Excel (.xlsx)
- Scheduled exports (daily/weekly/monthly email to managers/owners)
- Custom date range selection
- GSTR-1 export format for GST portal

---

### M7.5 Audit Logs (P0)

- Every action logged: user_id, timestamp, IP address, action type, resource type, resource_id, before/after values (jsonb diff)
- Audit log is append-only and immutable in the application layer (no edit/delete actions)
- Searchable and filterable (by user, action, resource, date range)
- Retention: 1 year minimum (configurable)
- Compliance-ready format
- Export capability (CSV/Excel) for authorized read-only roles
- Sensitive fields masked in log display (bank details, PAN)

---

### M7.6 Gym Settings (P0)

- Gym profile: name, slug, address, city, state, pincode, country, phone, email, website
- Business details: GSTIN, PAN, business type
- Tenancy settings: organization type (single-site, multi-location owner, franchisor, franchisee), parent organization / franchise linkage where applicable
- Timezone and operating hours (per day of week)
- Default commission rates
- Notification preferences (which channels enabled, quiet hours)
- Branding: logo upload, primary/secondary colors
- Cancellation policy configuration
- Freeze/pause policy configuration
- Check-in method configuration (QR, phone, RFID)
- Default dashboard scope / active location preferences for owner and franchise views
- Auto-renewal settings
- Payment gateway connection status

**Data Model:**
```java
@Entity
@Table(name = "gyms")
public class Gym {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID organizationId;

    private UUID franchiseGroupId; // null for non-franchise tenants

    @Column(unique = true, nullable = false)
    private String slug;

    private String name;
    private String address;
    private String city;
    private String state;
    private String pincode;
    private String country;
    private String timezone;
    private String phone;
    private String email;
    private String website;
    private String gstin;
    private String pan;
    private String businessType;
    private String logoUrl;
    private String primaryColor;
    private String secondaryColor;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, BusinessHours> businessHours; // day -> {open, close}

    private BigDecimal defaultCommissionAdminPct;
    private BigDecimal defaultCommissionTrainerPct;

    @Enumerated(EnumType.STRING)
    private SubscriptionPlan subscriptionPlan; // STARTER, GROWTH, PRO, ENTERPRISE

    @Enumerated(EnumType.STRING)
    private SubscriptionStatus subscriptionStatus; // ACTIVE, TRIAL, EXPIRED, CANCELLED

    private boolean onboardingCompleted;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Boolean> onboardingChecklist;

    private UUID ownerAccountId;
    private Instant createdAt;
    private Instant updatedAt;
    private Instant deletedAt;
}
```

---

### M7.7 Gym Onboarding Wizard (P0)

**Target: Operational in < 30 minutes.**

**Step-by-step guided setup:**
1. **Create Gym Profile** — Name, address, timezone, logo
2. **Configure Business** — GSTIN, PAN, business hours, commission rates
3. **Set Up Plans** — Create at least one membership plan with pricing
4. **Connect Payments** — Razorpay OAuth connect (or enable cash-only mode)
5. **Import Members** — CSV import or manual entry (skip option for new gyms)
6. **Invite Staff** — Send email invitations to managers/trainers
7. **Go Live** — Checklist review, enable check-in, start accepting payments

- Progress bar with step completion tracking
- Can skip optional steps and return later
- Contextual help tooltips at each step
- Video tutorial links for complex steps
- "Quick Setup" mode (minimal required fields) vs. "Complete Setup"

---

### M7.8–M7.18 Enhanced Analytics (Phase 2–3)

- **M7.8 Advanced Charts** (P0 — Phase 2) — Revenue trends (line), member acquisition funnel (funnel), session analytics (heatmap), peak hours (bar)
- **M7.9 Custom Reports** (P1 — Phase 2) — Drag-and-drop report builder with saved queries
- **M7.10 Scheduled Reports** (P1 — Phase 2) — Auto-email reports on configurable schedule
- **M7.11 Churn Dashboard** (P0 — Phase 2) — At-risk member cohorts, intervention tracking, churn rate trends
- **M7.12 Trainer Performance Dashboard** (P0 — Phase 2) — Rankings, satisfaction scores, session efficiency, earnings trends
- **M7.13 Multi-Currency Support** (P0 — Phase 3)
- **M7.14 Regional Tax Compliance** (P0 — Phase 3) — Multi-state GST, international tax
- **M7.15 Franchise Royalty Tracking** (P1 — Phase 3) — Revenue sharing between franchisor and franchisee
- **M7.16 Advanced RBAC** (P0 — Phase 3) — Custom roles, fine-grained resource-level permissions
- **M7.17 Audit & Compliance Reports** (P0 — Phase 3) — SOC 2 evidence, data access logs
- **M7.18 SLA Dashboard** (P1 — Phase 3) — Uptime, response time, incident tracking

---

## PLATFORM FOUNDATION

These cross-cutting features support all modules.

| ID | Feature | Priority | Phase |
|----|---------|----------|-------|
| P1 | Multi-Tenant Architecture (organization + location hierarchy with PostgreSQL RLS) | P0 | 1 |
| P2 | Authentication via WorkOS (OAuth2/OIDC identity + session management) | P0 | 1 |
| P3 | Role-Based Access Control (6 roles including Member, permission matrix) | P0 | 1 |
| P4 | Progressive Web App (installable, limited offline caching, push notifications) | P0 | 1 |
| P5 | Error Handling & Monitoring (Prometheus + Grafana + Loki, structured logging via OpenTelemetry) | P0 | 1 |
| P6 | Offline Check-in Fallback (queued sync, cached member data) | P1 | 2 |
| P7 | White-Label Portal (custom branding, logo, colors per gym) | P0 | 3 |
| P8 | Multi-Language Support (Hindi, Tamil, Telugu, Kannada + English) | P1 | 3 |
| P9 | Public API Access (RESTful, rate-limited, API key auth, developer portal) | P0 | 3 |
| P10 | Webhook Management (outbound event notifications to external systems) | P1 | 3 |
| P11 | SSO/SAML Enterprise Auth (Okta, Microsoft Entra ID via WorkOS) | P0 | 3 |
| P12 | Zapier Integration (no-code automation with 5000+ apps) | P1 | 3 |
| P13 | Native Mobile App (React Native — iOS + Android, branded per gym) | P0 | 3 |

---

**See also:** [Architecture](02-architecture-tech-stack.md) for infrastructure details, [DevOps](16-testing-devops.md) for monitoring setup
