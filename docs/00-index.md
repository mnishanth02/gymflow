# GymFlow — Product Plan Documentation

## Document Information

| Attribute | Value |
|-----------|-------|
| **Product Name** | GymFlow |
| **Subtitle** | Gym Operations Platform for Single-Gym, Multi-Location, and Franchise Operators |
| **Version** | 3.4 (Docker-First Delivery Pivot) |
| **Status** | Final — Docker-First Delivery Confirmed |
| **Author** | Product Team |
| **Date** | April 2026 |
| **Team Size** | Solo Developer (Phase 1), scaling in later phases |

---

## Table of Contents

### Setup

| File | Description |
|------|-------------|
| [00-base-codebase-setup-plan.md](00-base-codebase-setup-plan.md) | Monorepo structure, backend modules, frontend features, Docker Compose, Flyway migrations, CI pipeline, developer quickstart |

### Foundation

| File | Description |
|------|-------------|
| [01-executive-summary.md](01-executive-summary.md) | What is GymFlow, Core Differentiators, Problem Statement, Target Market, Success Metrics |
| [02-architecture-tech-stack.md](02-architecture-tech-stack.md) | Architecture Overview, Tech Stack Tables, API Design, Async Communication, Architecture Diagram, Multi-Tenant RLS |
| [03-roles-permissions.md](03-roles-permissions.md) | User Roles & Permissions (RBAC), Permission Matrix, Identity Model |

### Modules & Features (PART 4)

| File | Description |
|------|-------------|
| [04-module-member-lifecycle.md](04-module-member-lifecycle.md) | Member CRUD, Bulk Import, Check-in/Check-out, Access Control, Expiry, Self-Service Portal, Waivers, Churn Scoring |
| [05-module-trainer-staff.md](05-module-trainer-staff.md) | Trainer Profiles, Onboarding, Commission Configuration, Earnings, Staff Scheduling |
| [06-module-booking-scheduling.md](06-module-booking-scheduling.md) | PT Session Booking, Trainer Availability, Cancellation, Reschedule, No-Show, Member Confirmation |
| [07-module-billing-payments.md](07-module-billing-payments.md) | Razorpay Integration, Membership Plans, Payment Collection, Commission Splits, GST Invoicing, Dunning, Refunds |
| [08-module-notifications-engagement.md](08-module-notifications-engagement.md) | SMS, Email, WhatsApp, In-App, Push Notifications, Templates, Points, Badges, Leaderboards, Challenges, Streaks |
| [09-module-marketing-crm.md](09-module-marketing-crm.md) | Lead Capture, Lead Pipeline/CRM, Trial/Guest Pass, Marketing Automation, Promotions |
| [10-module-operations-analytics.md](10-module-operations-analytics.md) | Multi-Location Dashboard, Live KPIs, Reports, Export, Audit Logs, Gym Settings, Onboarding Wizard, Platform Foundation |
| [11-module-pos-content.md](11-module-pos-content.md) | Point of Sale, Inventory Management, Workout Program Builder, Video Library, Virtual Classes |

### Strategy & Planning

| File | Description |
|------|-------------|
| [12-phased-roadmap.md](12-phased-roadmap.md) | Phase 1a (Core Ops MVP), Phase 1b (Revenue Polish), Phase 2 (Engagement), Phase 3 (Enterprise APIs/SSO/Native), Phase 4 (Marketplace) |
| [13-integrations.md](13-integrations.md) | Integration matrix — OpenAPI-first contracts, Auth, Payments, Messaging, Storage, Monitoring, and phased partner integrations |
| [14-business-model.md](14-business-model.md) | Pricing tiers by operator type (single gym → multi-location → franchise), revenue model, go-to-market, customer support |
| [15-security-compliance.md](15-security-compliance.md) | Data Privacy, DPDPA/GDPR, Tax Rules Engine, Security Architecture, Consent Ledger, Incident Response |
| [16-testing-devops.md](16-testing-devops.md) | Testing Strategy, Environment Strategy, CI/CD Pipeline, OpenAPI contract checks, data lifecycle controls, backup, monitoring, Pre-Sprint Checklist |
| [17-risk-competitive-analysis.md](17-risk-competitive-analysis.md) | Technical/Market/Operational Risks, updated rollout assumptions, Competitive Analysis vs 15+ competitors |
| [18-appendix.md](18-appendix.md) | Feature Summary, Key User Stories (US1-US10), clarified decisions log, Platform & Delivery Learning Path, Change Log |
| [impl-plan/design-docker-delivery-model-1.md](impl-plan/design-docker-delivery-model-1.md) | Implementation-plan record for the Docker-first delivery model and deferred Kubernetes adoption |
