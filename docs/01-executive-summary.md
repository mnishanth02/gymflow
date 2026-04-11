← [Index](00-index.md) | [Next: Architecture & Tech Stack](02-architecture-tech-stack.md) →

# PART 1: EXECUTIVE SUMMARY

## What is GymFlow?

GymFlow is a **multi-tenant gym management SaaS platform** for **single-location gyms, multi-location owners, and franchise operators in India**. It provides core gym operations — member management, billing, scheduling, check-in, dashboards, and communications — with **India-first compliance** (GST, DPDPA, DLT). The platform uses **one account with multiple role assignments**, is **OpenAPI-first** from Phase 1, and expands into CRM, POS, gamification, public API access, and native apps in later phases.

## Core Differentiators

1. **India-First Compliance Engine** — Built-in GST/TDS/TCS invoicing, DPDPA data handling, RBI e-mandate readiness, append-only audit logs, and DLT-registered messaging patterns.
2. **Operator Model Flexibility** — The same product supports a single gym, a multi-location owner, or a franchise network, with one account able to hold multiple roles across locations.
3. **OpenAPI-First Foundation** — APIs are contract-defined from the start so frontend, backend, integrations, and later partner access evolve from the same versioned specification.
4. **Modern Payments Operations** — Razorpay-led collections, GST invoicing, and standard payment lifecycle statuses that match modern payment-app expectations for staff and members.
5. **Phased Expansion Without Overpromising** — Core operations ship first; CRM, POS, public API access, SSO/SAML, native app, and advanced franchise controls arrive in later phases.

## Problem Statement

Indian gym owners, multi-location operators, and franchise teams face:

1. **No operational visibility** — Owners lack real-time KPIs across one or more locations
2. **Manual billing chaos** — GST compliance, commission splits, and reconciliation done manually
3. **High member churn** — 60–70% annual churn due to lack of engagement
4. **Membership abuse** — Expired members accessing gyms without detection
5. **No lead management** — Walk-in leads and trial members tracked on paper, resulting in poor conversion rates
6. **Fragmented tools** — Separate tools for billing, scheduling, marketing, and communication with no integration

## Target Market

| Segment | Description |
|---------|-------------|
| **Primary** | Single-location gyms and fitness studios in India (50–500 members) |
| **Secondary** | Multi-location gym owners and franchise operators in India |
| **Long-term** | Regional expansion to Southeast Asia after India fit is proven |

## Success Metrics (Phase 1 MVP)

| Metric | Target |
|--------|--------|
| Feature Adoption | 80% of features used by customers |
| Dashboard Latency | < 2 seconds |
| Payment Processing Success | 98%+ |
| API Uptime | 99.9% |
| Monthly Customer Churn | < 5% |
| NPS Score | 50+ |
| Gym Onboarding Time | < 30 minutes to first value |
| Check-in Latency | < 2 seconds |
| Search Response Time | < 200ms |

---

**See also:** [Architecture & Tech Stack](02-architecture-tech-stack.md), [Roles & Permissions](03-roles-permissions.md)
