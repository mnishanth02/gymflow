← [Trainer & Staff](05-module-trainer-staff.md) | [Index](00-index.md) | [Next](07-module-billing-payments.md) →

## MODULE 3: BOOKING & SCHEDULING

**Purpose:** Enable members and authorized staff to schedule sessions, manage trainer availability, and operate clear attendance and cancellation workflows.

## Planning Guardrail

This document is limited to booking scope, workflow expectations, and business rules.

It does not define entity structure, concurrency implementation, notification wiring, or integration mechanics.

### M3.1 PT Session Booking (P0)

**What We Are Planning:**
- Booking creation for member and staff-initiated flows
- Availability-driven slot selection and confirmation
- Double-booking prevention as a mandatory business outcome
- Booking references and operator traceability
- Timely confirmation to both parties

### M3.2 Trainer Availability (P0)

- Recurring and exception-based availability control
- Leave and blocked-time visibility
- Trainer self-management where allowed by role policy

### M3.3 Booking Confirmation (P0)

- Immediate confirmation after successful booking
- Clear session details for both trainer and member
- Booking communication as an operational expectation, not a manual task

### M3.4 Booking Cancellation (P1)

**What We Are Planning:**
- Configurable cancellation policy by gym
- Penalty visibility before confirmation
- Release of capacity when cancellations occur
- Alignment with refund and notification workflows

### M3.5 Booking Reschedule (P1)

- Rescheduling through available alternative slots
- Controlled reschedule limits
- Consistent communication to affected parties

### M3.6 No-Show Handling (P1)

- Member and trainer no-show outcomes
- Escalation or flagging rules for repeated no-shows
- Clear link to refund and performance workflows when needed

### M3.7 Member Session Confirmation (P1)

**What We Are Planning:**
- Lightweight post-session confirmation as a trust and dispute-reduction mechanism
- A manager review path for disputed or unclear outcomes
- Clear connection between confirmed completion and payout/reporting effects

### M3.8-M3.14 Enhanced Booking Features (Phase 2)

- **M3.8 Group Class Scheduling** - Group sessions with capacity planning
- **M3.9 Class Booking** - Member booking into group activities
- **M3.10 Waitlist Management** - Fill released capacity efficiently
- **M3.11 Recurring Bookings** - Repeated session planning for stable routines
- **M3.12 Facility / Room Scheduling** - Shared-resource reservation support
- **M3.13 Events & Workshops** - Event-style booking and registration flows
- **M3.14 Calendar Sync** - External calendar coordination for convenience

## Cross-Module Dependencies

- Trainer and staff module for availability and assignment context
- Billing and payments for session charges, penalties, and refunds
- Notifications for confirmations, reminders, changes, and follow-ups
- Operations and analytics for utilization and performance reporting

## Phase Intent

| Phase | Booking Module Outcome |
|-------|-------------------------|
| **Phase 1a** | Reliable PT session booking and availability management |
| **Phase 1b** | Cancellation, reschedule, no-show, and confirmation polish |
| **Phase 2** | Group scheduling, waitlists, recurring flows, and broader calendar use cases |

## Open Decisions Deferred To Implementation

- Exact booking consistency and conflict-control mechanism
- Reminder delivery mechanics
- Calendar artifact generation and sync design
- Detailed session-completion confirmation flow implementation

---

See also: [Trainer & Staff](05-module-trainer-staff.md) for availability, [Notifications](08-module-notifications-engagement.md) for booking communications
