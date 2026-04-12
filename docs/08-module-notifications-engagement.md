← [Billing & Payments](07-module-billing-payments.md) | [Index](00-index.md) | [Next](09-module-marketing-crm.md) →

## MODULE 5: NOTIFICATIONS & ENGAGEMENT

**Purpose:** Keep members and operators informed through timely communication, reduce churn, and support later engagement and loyalty workflows.

## Planning Guardrail

This document defines communication channels, engagement scope, and phased product intent.

It does not define notification entities, template storage structure, event payloads, or delivery pipeline implementation.

### M5.1 SMS Notifications (P0)

- India-focused transactional SMS capability
- Delivery visibility and compliance-aware template usage
- Rate and preference controls for non-transactional use cases

### M5.2 Email Notifications (P0)

- Transactional and operational email support
- Responsive templates for confirmations, invoices, and reminders
- Basic delivery and complaint awareness

### M5.3 WhatsApp Notifications (P0)

- WhatsApp as a primary India-market communication channel
- Support for confirmations, receipts, reminders, payment links, and follow-up prompts
- Explicit consent and template-governance expectations
- SMS fallback where appropriate

### M5.4 In-App Notifications (P0)

- Real-time operational notifications inside the product experience
- Role-aware notification relevance for managers, trainers, staff, and members
- Read/unread state and short-term notification history

### M5.5 Push Notifications / PWA (P0)

- PWA-based push support for reminders and timely member prompts
- User preference controls by notification category

### M5.6 Notification Templates (P1)

- Editable operator-facing templates where allowed
- Variable-driven content for reusable business events
- Preview, validation, and version awareness at the planning level

### M5.7 Points System (P0 - Phase 2)

- A simple reward layer tied to member activity and engagement
- Immediate recognition of qualifying actions
- Visible points history and configurable operator policy

### M5.8 Badges And Achievements (P0 - Phase 2)

- Milestone-driven recognition and progression
- Visible member achievements that reinforce retention and habit formation

### M5.9 Leaderboards (P0 - Phase 2)

- Competitive or community-oriented ranking views
- Privacy-aware operator controls and member participation settings

### M5.10 Challenges (P0 - Phase 2)

- Operator-created and system-defined engagement challenges
- Progress visibility, reward outcomes, and optional group participation

### M5.11 Streak Tracking (P0 - Phase 2)

- Consistency-focused engagement mechanic tied to attendance or activity
- Warning and encouragement prompts when streaks are at risk

### M5.12 Rewards Redemption (P1 - Phase 2)

- Configurable reward catalog based on points or engagement outcomes
- Approval path for higher-value redemptions where needed

### M5.13 Referral Program (P1 - Phase 2)

- Referral-driven acquisition tied to member rewards or credits
- Visibility into referral conversion and reward issuance

### M5.14-M5.17 Advanced Engagement (Phase 2-3)

- **M5.14 Social Sharing** - Shareable member achievements
- **M5.15 Unified Inbox** - Cross-channel message visibility
- **M5.16 Corporate Wellness Dashboard** - Employer-level engagement visibility
- **M5.17 Corporate Bulk Memberships** - Bulk membership administration for corporate use cases

## Cross-Module Dependencies

- Member lifecycle for renewals, expiry, retention, and self-service messaging
- Booking for confirmations, reminders, and completion follow-up
- Billing for receipts, dues reminders, refund updates, and payment links
- CRM and marketing for phase-based growth communications

## Phase Intent

| Phase | Notification / Engagement Outcome |
|-------|------------------------------------|
| **Phase 1a** | Reliable transactional messaging across key channels |
| **Phase 1b** | Template control and stronger communication management |
| **Phase 2** | Gamification, referrals, leaderboards, and broader engagement loops |
| **Phase 3** | Expanded multi-party and corporate engagement scenarios |

## Open Decisions Deferred To Implementation

- Channel orchestration and retry design
- Template rendering and storage mechanics
- Real-time delivery architecture
- Exact gamification scoring rules and progression logic

---

**See also:** [Integrations](13-integrations.md) for SMS/Email/WhatsApp provider direction
