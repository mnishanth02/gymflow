← [Booking](06-module-booking-scheduling.md) | [Index](00-index.md) | [Next](08-module-notifications-engagement.md) →

## MODULE 4: BILLING & PAYMENTS

**Purpose:** Handle revenue operations across memberships, services, invoicing, collections, refunds, settlements, and finance-facing visibility.

## Planning Guardrail

This document defines billing scope, business flows, compliance expectations, and phase sequencing.

It does not define entity classes, webhook processing design, exact ledger mechanics, database locking strategy, or event implementation.

### M4.1 Payment Provider Integration (P0)

- Gym-level payment-provider connection and operational readiness
- Support for online and offline collection modes required for the India-first launch
- Clear connection-status visibility for operators
- Failure-aware payment lifecycle planning

### M4.2 Membership Plans (P0)

**What We Are Planning:**
- Plan catalog management
- Pricing, duration, benefits, promotional periods, and visibility controls
- Support for pause/freeze policies where the business allows them
- Operator control over which plans are actively sold

### M4.3 Payment Collection (P0)

- Member-facing and staff-assisted payment flows
- Clear amount, tax, and discount visibility before payment
- Receipt and invoice generation as standard operational outcomes
- Support for recurring-payment readiness where applicable

### M4.4 Commission Splits (P0)

- Clear separation between gym revenue and trainer payables
- Support for automatic or internal payout handling depending on configuration and readiness
- Manager visibility into exceptions and failed payout situations

### M4.5 Tax-Compliant Invoicing (P0)

- Invoice generation aligned with India-first compliance expectations
- Support for tax breakup and required business identifiers
- Credit-note and refund-linked invoice outcomes where required
- Export readiness for compliance workflows

**Planning Rule:**
The docs may define invoicing obligations and compliance outcomes, but must not prescribe numbering algorithms, locking mechanics, or tax-rule implementation code.

### M4.6 Payment Status Tracking (P0)

- One shared payment lifecycle across booking, billing, and POS-related workflows
- Status visibility for operators and members
- Reporting and notifications driven from consistent payment outcomes

### M4.7 Failed Payment Retry / Dunning (P1)

- Configurable retry and reminder sequence
- Escalation path toward suspension or other business action where configured
- Clear operational visibility into collection risk

### M4.8 Cash / Offline Payment Entry (P0)

- Staff-assisted offline collections
- Verification and reconciliation path
- Fraud-aware handling and approval requirements for higher-risk entries

### M4.9 Settlement Reports (P1)

- Operator-facing settlement visibility
- Breakdown by business line and payable obligations
- Reconciliation support across payment and payout outcomes

### M4.10 Refund And Dispute Workflow (P0)

- Request, review, approval, rejection, and processing lifecycle
- Partial and full refund support
- Linkage to credit notes, trainer clawback, and member communication where applicable
- Dispute notes and resolution tracking

### M4.11 Prorated Billing (P1)

- Upgrade and downgrade adjustments within an active billing period
- Transparent prorated outcomes before member confirmation

### M4.12 Payment Links (P1)

- Shareable collection flows for renewals and dues
- Clear expiry and conversion visibility for operators

### M4.13 Package / Class Pack Sales (P0 - Phase 2)

- Multi-session or packaged sales beyond standard memberships
- Balance tracking and usage visibility

### M4.14-M4.17 Enterprise Billing (Phase 3)

- **M4.14 International Payments** - Expansion beyond India payment coverage
- **M4.15 Invoice Customization** - Branded finance outputs per operator
- **M4.16 Bulk Invoicing** - Scale billing support for larger operators
- **M4.17 Chargeback Management** - More mature dispute handling and evidence workflows

## Cross-Module Dependencies

- Member lifecycle for activation, renewal, pause, and expiry consequences
- Booking for session-linked charges and refund consequences
- Trainer and staff for commissions and payables
- Notifications for receipts, reminders, refunds, and due communications
- Security and compliance for tax, audit, retention, and consent implications

## Phase Intent

| Phase | Billing Module Outcome |
|-------|-------------------------|
| **Phase 1a** | Core collections, plan management, tax-aware invoicing, offline handling, and payment status visibility |
| **Phase 1b** | Dunning, settlements, refunds, prorated billing, and stronger reporting |
| **Phase 2** | Package sales and broader commercial workflows |
| **Phase 3** | International and enterprise-grade billing expansion |

## Open Decisions Deferred To Implementation

- Exact integration mechanics with payment providers
- Internal ledger and reconciliation design
- Tax-rule execution model
- Refund orchestration and dispute-state persistence
- Idempotency and reliability implementation details

---

See also: [Security & Compliance](15-security-compliance.md) for tax and data obligations, [Integrations](13-integrations.md) for provider direction
