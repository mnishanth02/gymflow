← [Trainer & Staff](05-module-trainer-staff.md) | [Index](00-index.md) | [Next](07-module-billing-payments.md) →

## MODULE 3: BOOKING & SCHEDULING

**Purpose:** Enable members and authorized staff roles to book personal training sessions, group classes, and facility resources. Manage trainer availability and enforce cancellation policies.

### M3.1 PT Session Booking (P0)

**What We're Building:**
- Booking interface for members (PWA) and staff (admin dashboard)
- Trainer availability calendar view (next 14 days)
- Slot selection and confirmation
- Prevent double-booking (trainer + time validation, pessimistic locking)
- Requires 2 hours advance notice (configurable)
- Confirmation via SMS + Email + WhatsApp to both parties (within 30 seconds)
- Email includes calendar invite (.ics attachment)
- WhatsApp includes quick-reply buttons (Confirm / Cancel)
- Booking reference number generated (format: `BK-{GYM_CODE}-{YYYYMMDD}-{NNNNN}`)

**Data Model:**
```java
@Entity
@Table(name = "bookings")
public class Booking {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID gymId;

    @Version
    private Long version; // Optimistic locking for concurrent booking updates

    private UUID memberId;
    private UUID trainerId;
    private LocalDate bookingDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private Integer durationMinutes;

    @Enumerated(EnumType.STRING)
    private BookingStatus status; // PENDING, CONFIRMED, COMPLETED, CANCELLED, NO_SHOW

    private BigDecimal sessionPrice;

    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus; // PENDING, AUTHORIZED, SUCCEEDED, FAILED, CANCELED, PARTIALLY_REFUNDED, REFUNDED

    private UUID paymentId;
    private String bookingReference;
    private String cancellationReason;
    private UUID cancelledBy;
    private Instant cancelledAt;

    // Member confirmation of session completion
    private Boolean memberConfirmed;
    private Instant memberConfirmedAt;

    private Instant createdAt;
    private Instant updatedAt;
}
```

- `paymentStatus` reuses the shared OpenAPI payment enum from Module 4 so booking, billing, notifications, and POS flows stay aligned.

---

### M3.2 Trainer Availability (P0)

- Weekly recurring schedule setup (Mon–Sun with time slots per day)
- One-off availability exceptions (type: AVAILABLE or UNAVAILABLE)
- Blocked times for personal appointments
- Minimum slot duration: 30 minutes (configurable)
- Changes apply to future bookings only
- Leave dates visible on scheduling calendar
- Trainer can manage own availability via mobile/PWA using the same user account with trainer permissions

---

### M3.3 Booking Confirmation (P0)

- SMS + Email + WhatsApp confirmation within 30 seconds of booking
- Email includes .ics calendar invite attachment
- WhatsApp rich message with booking details + action buttons
- Booking reference number
- Content: full session details, cancellation policy, gym address/contact
- Retry failed notifications up to 3 times (exponential backoff)

---

### M3.4 Booking Cancellation (P1)

**Cancellation Policy (configurable per gym):**
- \> 24 hours: No penalty, full refund/credit
- 12–24 hours: 50% penalty
- < 12 hours: 100% penalty (no refund)
- No-show: 100% penalty + flag on record

- Penalty amount shown before confirmation
- Cancellation reason required
- Both parties notified via all channels
- Freed slot becomes available immediately
- Refund processed per refund workflow (M4.10); successful refunds move the linked payment to `PARTIALLY_REFUNDED` or `REFUNDED`

---

### M3.5 Booking Reschedule (P1)

- New slot selection from available alternatives
- Both parties notified of the new time
- Original slot freed up
- Same cancellation policy applies if within penalty window
- Maximum 2 reschedules per booking (configurable)

---

### M3.6 No-Show Handling (P1)

- Mark as no-show by staff (manual, within 1 hour after scheduled start)
- Can be marked up to 1 hour after scheduled start
- Member no-show: Full penalty applied, member notified
- Trainer no-show: Full refund initiated for the member, trainer flagged, manager alerted
- Track no-show history per member and trainer
- Auto-flag members/trainers with 3+ no-shows in 30 days

---

### M3.7 Member Session Confirmation (P1)

**Lightweight anti-fraud measure (replaces AI verification):**
- Phase 1 does **not** require QR or offline check-in for PT sessions; completion is confirmed through this lightweight post-session flow.
- After a booked session's end time, member receives push notification + WhatsApp: "Did your session with {trainer_name} happen?"
- Member taps: ✅ Yes / ❌ No / ⏭️ Skip
- **Yes** → Session marked COMPLETED, commission processed
- **No** → Session flagged for manager review, and any trainer payout remains on hold pending review
- **Skip / No response in 24 hours** → Auto-mark as COMPLETED (configurable: auto-complete or auto-flag)
- Manager can override either direction with reason
- Append-only audit trail of all confirmations and overrides

---

### M3.8–M3.14 Enhanced Booking Features (Phase 2)

- **M3.8 Group Class Scheduling** (P0) — Create recurring group fitness classes (Yoga, HIIT, Zumba) with capacity limits, instructor assignment, room assignment
- **M3.9 Class Booking** (P0) — Members book spots in group classes via PWA, real-time spot counter
- **M3.10 Waitlist Management** (P1) — Auto-notify via WhatsApp/push when spot opens up, configurable waitlist size
- **M3.11 Recurring Bookings** (P1) — Book same trainer/time weekly, auto-create future bookings
- **M3.12 Facility / Room Scheduling** (P1) — Reserve rooms, equipment, courts. Visual studio layout (Phase 3)
- **M3.13 Events & Workshops** (P1) — One-time events with registration, capacity, pricing
- **M3.14 Google / Outlook Calendar Sync** (P1) — Bidirectional sync of bookings to personal calendar via CalDAV/Google Calendar API

---

See also: [Trainer & Staff](05-module-trainer-staff.md) for availability, [Notifications](08-module-notifications-engagement.md) for booking confirmations
