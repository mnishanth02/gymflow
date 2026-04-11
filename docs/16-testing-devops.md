← [Security](15-security-compliance.md) | [Index](00-index.md) | [Next](17-risk-competitive-analysis.md) →

# PART 10: TESTING STRATEGY

| Layer | Tool | Scope | Coverage Target |
|-------|------|-------|----------------|
| **Unit (Backend)** | JUnit 5 + Mockito | Service layer, business logic, validators, commission calculation | 80%+ |
| **Integration (Backend)** | Testcontainers + Spring Boot Test | Repository layer with real PostgreSQL, RLS verification | 70%+ |
| **Contract** | OpenAPI 3.1 + Spring Cloud Contract / WireMock | Spec linting, backward-compatibility checks, Razorpay webhook contracts, WorkOS OIDC contracts | All shipped APIs + external APIs |
| **Unit (Frontend)** | Vitest + React Testing Library | Components, hooks, form validation, TanStack Query mocks | 60%+ |
| **E2E** | Playwright | Critical user flows: registration → payment → check-in → booking → dashboard | Top 10 flows |
| **Load** | k6 | API endpoints under concurrent load (100, 500, 1000 users) | All P0 endpoints |
| **Security** | OWASP ZAP (automated) | XSS, CSRF, injection, auth bypass | Every release |
| **Accessibility** | axe-core (Playwright plugin) | WCAG 2.1 AA compliance for all pages | All pages |

**CI Pipeline Integration:**
- OpenAPI lint + breaking-change check run on every PR
- Unit + Integration tests run on every PR
- E2E tests run on merge to main
- Security scan runs weekly + before release
- Load tests run before Phase 1a launch and after major changes

---

# PART 11: DEVOPS & DEPLOYMENT

## Environment Strategy

| Environment | Purpose | Database | Deployment Model | URL |
|-------------|---------|----------|------------------|-----|
| **local** | Developer machine | Docker Compose (PostgreSQL + Redis + Kafka + MinIO + Vault dev mode) | Docker Compose on localhost | localhost:3000 (FE), localhost:8080 (BE) |
| **dev** | Integration testing | Azure Managed PostgreSQL (Burstable B1ms) | Single Linux VM with Docker Compose, Nginx reverse proxy, GHCR image pulls | dev.gymflow.in |
| **staging** | QA, pre-production | Azure Managed PostgreSQL (Burstable B2ms) | Single Linux VM with Docker Compose and production-like configuration | staging.gymflow.in |
| **production** | Live traffic | Azure Managed PostgreSQL (GP D2ds_v5, HA) | Hardened Linux Docker host(s) with Docker Compose, Nginx reverse proxy, and standby rollback path | app.gymflow.in |

## CI/CD Pipeline (GitHub Actions + Docker Compose)

```
PR opened/updated:
  → Lint (ESLint + Checkstyle)
  → Unit Tests (JUnit 5 + Vitest)
  → Integration Tests (Testcontainers)
  → Build frontend + backend Docker images (test only)
  → Run Docker Compose smoke stack
  → Security scan (OWASP dependency-check)

Merge to main:
  → All above +
  → Docker Build → Trivy scan → Push versioned images to GitHub Container Registry (ghcr.io)
  → Auto-deploy to dev via SSH (`docker compose pull && docker compose up -d`)
  → Post-deploy smoke tests
  → Run E2E tests (Playwright against dev)

Release tag (v*):
  → Deploy to staging
  → Run full E2E + load tests
  → Manual approval gate
  → Blue/Green Docker Compose deploy to production (standby compose project / alternate upstream)
  → Switch Nginx upstream after smoke tests pass
  → Post-deploy smoke tests
  → Rollback by restoring previous image tag + upstream if smoke tests fail
```

## Database Migrations

- **Tool:** Flyway
- **Location:** `/src/main/resources/db/migration/`
- **Naming:** `V{version}__{description}.sql` (e.g., `V001__create_gyms_table.sql`)
- **Rollback:** Every migration has a corresponding `U{version}__{description}.sql` undo script
- **Policy:** Never modify a deployed migration. Create a new migration for changes.
- **RLS:** Location-scoped operational tables carry `organization_id` + `gym_id`; organization-level tables keep the narrowest direct scope key; explicit franchise roll-up/reporting tables may also use `franchise_group_id`, with policies applied via migration

## Data Lifecycle & Audit Controls

- **Audit logs:** Append-only application and admin audit records. Corrections are represented as compensating events, not updates/deletes.
- **Member deletion:** Deletion/anonymization jobs remove personal profile data while retaining the minimum audit, compliance, and financial records required by law and dispute handling.
- **Retention policy:** Data classes have explicit retention schedules documented alongside backup and restore procedures.

## Secrets Management

- **HashiCorp Vault** for all secrets (DB credentials, API keys, payment secrets, encryption keys)
- **Spring Cloud Vault** auto-loads Vault secrets as application properties at startup over the private Docker network
- **Hosted mode:** Vault runs as a Docker service with Raft storage; local development uses Vault dev mode
- **Zero secrets in code, config files, or committed Compose manifests** — all externalized to Vault
- **Secret rotation:** API keys rotated quarterly via Vault dynamic secrets, DB passwords rotated monthly (Vault database secrets engine)
- **Vault policies:** Least-privilege — each environment/service gets a dedicated Vault policy granting access only to required secret paths

## Backup & Recovery

- **PostgreSQL:** Azure managed automated backups, 35-day retention, Point-in-Time Restore (PITR)
- **Audit/compliance data:** Included in PostgreSQL PITR scope, with periodic restore drills validating append-only audit history and retained financial evidence
- **MinIO:** Bucket versioning enabled for invoices, erasure coding for durability, lifecycle policies for cleanup
- **Kafka:** Topic retention = 7 days for replay. Consumer offsets in Kafka. Critical events also persisted in PostgreSQL outbox table
- **Vault:** Raft integrated storage with scheduled snapshots and secure recovery key storage
- **Docker Hosts:** OS snapshots + encrypted backups of Docker volumes and environment configuration; Compose files versioned in Git
- **Disaster Recovery:** PostgreSQL geo-redundant backups. MinIO data replicated across availability zones. Docker hosts can be rebuilt, images re-pulled from GHCR, and services restored via Docker Compose
- **RTO:** < 2 hours (provision replacement host, install Docker, restore DB/MinIO/Vault, run Docker Compose)
- **RPO:** < 5 minutes (PostgreSQL continuous backup), < 1 hour (MinIO, Kafka topic retention)

## Monitoring & Alerting

| Metric | Alert Threshold | Channel |
|--------|-----------------|---------|
| API error rate | > 1% for 5 min | Email + Slack |
| API latency (p95) | > 2 seconds for 5 min | Email |
| Payment webhook failures | > 3 in 10 min | Email + SMS (critical) |
| DB CPU utilization | > 80% for 15 min | Email |
| Container restarts / unhealthy services | > 2 in 10 min | Email + Slack (via Alertmanager) |
| Disk usage | > 85% | Email |
| SSL certificate expiry | < 30 days | Email |

# PART 11b: PRE-SPRINT 1 CHECKLIST

These tasks must be completed BEFORE Sprint 1 begins. They involve external dependencies with multi-week lead times.

| # | Task | Lead Time | Owner | Status |
|---|------|-----------|-------|--------|
| 1 | **WhatsApp Business Account** — Apply for WhatsApp Business API access via MSG91 or Gupshup. Requires business verification, Facebook Business Manager setup. | 2–4 weeks | Founder | ⬜ Not Started |
| 2 | **WhatsApp Template Registration** — Submit message templates for approval (booking confirmation, payment receipt, expiry reminder, session confirmation). Each template takes 1–3 business days. | 1–2 weeks (after #1) | Founder | ⬜ Not Started |
| 3 | **DLT Registration** — Register sender ID and SMS templates on TRAI DLT platform. Required for all Indian SMS. MSG91 can assist. | 1–2 weeks | Founder | ⬜ Not Started |
| 4 | **Razorpay Account** — Create Razorpay account, complete KYC verification, enable Route (for commission splits), get test API keys. | 1–2 weeks | Founder | ⬜ Not Started |
| 5 | **Azure Subscription + Docker Hosts** — Set up Azure subscription, configure billing alerts, provision dev/staging Linux VMs, install Docker Engine, Docker Compose, and Nginx. | 1–3 days | Dev | ⬜ Not Started |
| 6 | **Infrastructure (Docker Compose Stack)** — Provision dev environment: Managed PostgreSQL, Docker Compose services for Redis, Kafka, MinIO, Vault, Prometheus/Grafana/Loki/Tempo stack, and GHCR authentication. | Sprint 1 deliverable | Dev | ⬜ Not Started |
| 7 | **WorkOS Account** — Create WorkOS account, configure the Phase 1 OIDC application, and seed test identities; app-owned roles/scopes are configured in GymFlow, while enterprise SSO/SAML is deferred to Phase 3. | 1–2 days | Dev | ⬜ Not Started |
| 8 | **SendGrid Account** — Create account directly, verify sender domain, set up API key. | 1 day | Dev | ⬜ Not Started |
| 9 | **MSG91 Account** — Create account, configure DLT sender ID, get API credentials. | 1–2 days | Dev | ⬜ Not Started |
| 10 | **Domain & DNS** — Register gymflow.in, configure DNS for dev/staging/prod subdomains, set up SSL certificates. | 1–2 days | Dev | ⬜ Not Started |
| 11 | **GitHub Repository** — Create monorepo, configure branch protection, set up GitHub Actions CI/CD skeleton for Docker build/test/deploy. | 1 day | Dev | ⬜ Not Started |
| 12 | **Legal Entity** — Establish business entity (LLP or Pvt Ltd) for Razorpay merchant account and GST registration. | 2–4 weeks | Founder | ⬜ Not Started |

**Critical Path Items:** #1, #2, #3, #4, and #12 have external dependencies and should be started **immediately** (2–4 weeks before Sprint 1).

---

See also: [Architecture](02-architecture-tech-stack.md) for infrastructure stack, [Phased Roadmap](12-phased-roadmap.md) for sprint planning
