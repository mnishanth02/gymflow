← [Booking](06-module-booking-scheduling.md) | [Index](00-index.md) | [Next](08-module-notifications-engagement.md) →

## MODULE 4: BILLING & PAYMENTS

**Purpose:** Handle all financial transactions — membership payments, PT sessions, trainer payables, GST invoicing, refunds, and settlements.

### M4.1 Razorpay Integration (P0)

- OAuth 2.0 connection flow for Razorpay account linking (per gym)
- API key management (AES-256 encrypted, stored in HashiCorp Vault)
- Webhook handling with HMAC-SHA256 signature verification
  - Events: `payment.authorized`, `payment.captured`, `payment.failed`, `refund.processed`, `transfer.completed`, `transfer.failed`
  - **Replay prevention:** Verify `X-Razorpay-Signature` + check event timestamp freshness (reject events > 5 minutes old) + store processed `event_id` in dedup table to prevent reprocessing
- Webhook events published to Apache Kafka for reliable processing
- Connection status visible in gym settings
- Graceful handling of expired tokens (auto-refresh)
- Sandbox mode for testing

---

### M4.2 Membership Plans (P0)

**What We're Building:**
- Plan creation interface (name, description, price, duration, benefits)
- Billing cycles: `MONTHLY`, `QUARTERLY`, `HALF_YEARLY`, `YEARLY`, `CUSTOM`
- Benefits/features list per plan (jsonb)
- Plan visibility toggle (active/hidden)
- Plan comparison view for members (PWA)
- Promotional pricing with start/end dates
- Optional setup fee
- Reorder plans for display priority
- Archive plans (cannot delete if members enrolled)
- Freeze/pause policy per plan (max freeze days, freeze fee)

**Data Model:**
```java
@Entity
@Table(name = "membership_plans")
public class MembershipPlan {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID gymId;

    private String name;
    private String description;

    @Enumerated(EnumType.STRING)
    private BillingCycle billingCycle; // MONTHLY, QUARTERLY, HALF_YEARLY, YEARLY, CUSTOM

    private BigDecimal price;
    private BigDecimal setupFee;
    private BigDecimal taxRate; // 18% GST
    private Integer durationDays;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private List<String> benefits;

    private boolean isActive;
    private Integer displayOrder;
    private BigDecimal promoPrice;
    private LocalDate promoStartDate;
    private LocalDate promoEndDate;
    private Integer maxFreezeDays;
    private BigDecimal freezeFeePerDay;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

---

### M4.3 Payment Collection (P0)

- Payment checkout flow (web + PWA)
- Supported methods: Cards, UPI, Net Banking, Wallets, EMI, Cash, Bank Transfer
- Promo code application with validation
- Final amount with GST breakdown displayed before payment
- Receipt/invoice generation (PDF, auto-emailed)
- Recurring payments (subscriptions) via Razorpay auto-debit mandates
- RBI e-mandate compliance: explicit consent capture + pre-debit notification 24 hours before charge
- Idempotent payment handling (Idempotency-Key header, prevent duplicate charges)

**Data Model:**
```java
@Entity
@Table(name = "payments")
public class Payment {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID gymId;

    private UUID memberId;
    private UUID invoiceId;
    private BigDecimal amount;
    private String currency; // INR, USD, etc.
    private BigDecimal taxAmount;

    @Enumerated(EnumType.STRING)
    private PaymentMethod paymentMethod; // CARD, UPI, NETBANKING, WALLET, EMI, CASH, BANK_TRANSFER

    @Enumerated(EnumType.STRING)
    private PaymentGateway paymentGateway; // RAZORPAY, STRIPE, OFFLINE

    private String gatewayPaymentId;
    private String gatewayOrderId;
    private String idempotencyKey;

    @Enumerated(EnumType.STRING)
    private PaymentStatus status; // PENDING, AUTHORIZED, SUCCEEDED, FAILED, CANCELED, PARTIALLY_REFUNDED, REFUNDED

    private String failureReason;
    private Integer retryCount;
    private Instant nextRetryAt;
    private UUID recordedByUserId; // staff/manager role that recorded an offline payment
    private String referenceNumber; // for offline payments
    private boolean reconciled; // for offline, verified by manager

    private Instant createdAt;
    private Instant updatedAt;
}
```

---

### M4.4 Commission Splits (P0)

**What We're Building:**
- Razorpay Route integration for automatic payout creation when the trainer payout destination is configured and verified
- Payout creation triggered after payment is `SUCCEEDED` (via Kafka event)
- If the trainer payout destination is not ready, the trainer share remains an internal payable and no external split is attempted
- Failed split retry with exponential backoff + manager notification
- Settlement tracking: `PENDING` → `IN_TRANSIT` → `SETTLED` | `FAILED`
- Trainer receives payout next business day (T+1) after payment success, verification, and applicable hold checks
- Commission clawback for refunds is recorded as an adjustment on the next payout

---

### M4.5 GST Invoicing (P0)

- GSTR-1 compliant invoice generation
- Invoice numbering: `{GYM_CODE}/{FY}/NNNNN` (sequential, gap-free). **Concurrency strategy:** Per-gym counter table with `SELECT ... FOR UPDATE` row lock per fiscal year. Guarantees gap-free numbering under concurrent requests without application-level locking.
- GST breakup: CGST + SGST (intra-state) or IGST (inter-state), determined by gym and member addresses
- HSN/SAC code: 999723 (gym/fitness services)
- PDF invoice auto-emailed + WhatsApp on payment
- B2B invoice option with customer GSTIN
- B2C invoices with optional GSTIN
- Monthly GSTR-1 export for GST portal upload
- Credit notes for refunds

**Data Model:**
```java
@Entity
@Table(name = "invoices")
public class Invoice {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID gymId;

    private UUID memberId;

    @Column(unique = true, nullable = false)
    private String invoiceNumber; // {GYM_CODE}/{FY}/NNNNN

    private LocalDate invoiceDate;
    private LocalDate dueDate;
    private BigDecimal subtotal;
    private BigDecimal taxAmount;
    private BigDecimal totalAmount;
    private BigDecimal cgstAmount;
    private BigDecimal sgstAmount;
    private BigDecimal igstAmount;
    private String hsnCode; // 999723

    @Enumerated(EnumType.STRING)
    private InvoiceStatus status; // DRAFT, SENT, PAID, OVERDUE, CANCELLED, CREDIT_NOTE

    private UUID paymentId;
    private String pdfUrl; // MinIO S3 URL (portable to any S3-compatible storage)
    private String customerGstin;
    private Instant createdAt;
}

@Entity
@Table(name = "invoice_line_items")
public class InvoiceLineItem {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID invoiceId;
    private UUID gymId; // Required for RLS multi-tenant isolation
    private String description;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal taxRate;
    private BigDecimal taxAmount;
    private BigDecimal lineTotal;

    @Enumerated(EnumType.STRING)
    private ItemType itemType; // MEMBERSHIP, PT_SESSION, PRODUCT, CLASS_PACK, OTHER
}
```

---

### M4.6 Payment Status Tracking (P0)

- **OpenAPI-first source of truth:** one shared payment enum is reused by booking, billing, notifications, and POS APIs.
- Payment lifecycle:
  - `PENDING` — payment record created; awaiting member action, capture, or manager verification
  - `AUTHORIZED` — gateway authorization received; capture still pending (online only)
  - `SUCCEEDED` — funds captured/received; use this for reconciled offline payments too
  - `FAILED` — attempt failed and no money was collected
  - `CANCELED` — abandoned, expired, or canceled before capture
  - `PARTIALLY_REFUNDED` — partial refund completed after a successful payment
  - `REFUNDED` — full refund completed after a successful payment
- Chargebacks / disputes are tracked as linked dispute events or flags on the payment record, not as a separate Phase 1 payment enum value.
- Revenue and settlement reports count only `SUCCEEDED`, `PARTIALLY_REFUNDED`, and `REFUNDED` payments as collected payments
- Real-time webhook status updates (via Kafka + WebSocket)
- Payment history with filters (date range, status, member, method, amount range)
- Status-driven notifications to members on `SUCCEEDED`, `FAILED`, `PARTIALLY_REFUNDED`, and `REFUNDED`

---

### M4.7 Failed Payment Retry / Dunning (P1)

**Retry Schedule (configurable per gym):**
1. Attempt 1: Immediately on failure
2. Attempt 2: +24 hours + SMS notification
3. Attempt 3: +48 hours + Email + WhatsApp notification
4. Attempt 4: +72 hours + Suspension warning (all channels)
5. After all retries: +96 hours → Auto-suspend membership

- Configurable retry schedule and max attempts
- Member notified at each step with payment link
- Manager dashboard shows all failed payment members
- Dunning emails with personalized messaging

---

### M4.8 Cash / Offline Payment Entry (P0)

- Manual entry form for Cash, Bank Transfer, Cheque
- Reference number entry (mandatory for non-cash)
- User attribution (staff/manager role that recorded the payment, auto-captured)
- Receipt generation for offline payments (PDF)
- Offline entries remain `PENDING` until verified per gym policy; once reconciled they move to `SUCCEEDED`
- Mark as "reconciled" when verified by manager
- Offline payments appear in settlement reports as separate category
- **Fraud controls:** Sequential receipt numbering (gap detection), daily cash drawer reconciliation report, configurable approval threshold (e.g., cash entries > ₹10K require manager approval), immutable reversal trail (no delete — only void with reason), maker-checker: staff records → manager reconciles

---

### M4.9 Settlement Reports (P1)

- Daily / weekly / monthly settlement reports
- Breakdown: Memberships vs. PT Sessions vs. Products (Phase 2)
- PT splits: Gym share vs. Trainer payouts
- Trainer-wise earnings breakdown
- Pending settlements highlighted
- Export to Excel/PDF
- Reconciliation with Razorpay dashboard data

---

### M4.10 Refund & Dispute Workflow (P0)

**What We're Building:**
- Refund request initiation (by member via PWA, or by manager)
- Approval workflow: Request → Manager Review → Approved/Rejected → Processing outcome
- Refund policy: Max refund window of 30 days from payment date (configurable)
- Partial refund support
- Handle refunds after commission split: clawback from trainer's next payout
- Credit note generation (GST-compliant)
- Razorpay refund API integration
- Refund status tracking: `REQUESTED` → `APPROVED` → `PROCESSING` → `SUCCEEDED` | `FAILED` | `REJECTED`
- A successful refund updates the linked payment to `PARTIALLY_REFUNDED` or `REFUNDED`
- Both parties notified at each step
- Dispute tracking with resolution notes

**Data Model:**
```java
@Entity
@Table(name = "refunds")
public class Refund {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID paymentId;
    private UUID gymId;
    private UUID memberId;
    private BigDecimal amount;
    private String reason;

    @Enumerated(EnumType.STRING)
    private RefundStatus status; // REQUESTED, APPROVED, PROCESSING, SUCCEEDED, FAILED, REJECTED

    private UUID requestedBy;
    private UUID approvedBy;
    private String gatewayRefundId;
    private BigDecimal commissionClawbackAmount;
    private UUID trainerId; // for PT session refunds
    private String rejectionReason;
    private Instant createdAt;
    private Instant processedAt;
}
```

---

### M4.11 Prorated Billing (P1)

- Pro-rate charges when member upgrades/downgrades plan mid-cycle
- Calculate remaining days on current plan → credit toward new plan
- Show prorated amount to member before confirmation
- Handle both upgrade (charge difference) and downgrade (credit or refund)

---

### M4.12 Payment Links (P1)

- Generate shareable payment collection links (unique URL)
- Delivery via WhatsApp, SMS, Email
- Pre-filled with member details and amount
- Expiry time configurable (default 48 hours)
- Track link opens and conversions
- Useful for renewal reminders and balance collection

---

### M4.13 Package / Class Pack Sales (P0 — Phase 2)

- Sell packs of N sessions (e.g., "10 PT Sessions", "20 Group Classes")
- Track remaining sessions per member
- Auto-deduct on booking completion
- Expiry date on packs (configurable)
- Transferable packs (family accounts, Phase 2)
- Pack usage reports

---

### M4.14–M4.17 Enterprise Billing (Phase 3)

- **M4.14 Stripe Integration** (P0) — International payments, Stripe Connect for franchise splits, cards, ACH, SEPA
- **M4.15 Invoice Customization** (P1) — Custom logo, branding, fields, footer text per gym
- **M4.16 Bulk Invoicing** (P1) — Generate invoices for all members at once (month-end batch)
- **M4.17 Chargeback Management** (P1) — Dispute tracking with Razorpay/Stripe, resolution workflow, evidence upload

---

See also: [Security & Compliance](15-security-compliance.md) for GST/tax rules, [Integrations](13-integrations.md) for Razorpay details
