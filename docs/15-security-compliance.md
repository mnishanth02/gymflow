← [Business Model](14-business-model.md) | [Index](00-index.md) | [Next](16-testing-devops.md) →

---

# PART 9: SECURITY & COMPLIANCE

## Data Privacy

- **Encryption at Rest:** AES-256 (PostgreSQL TDE + MinIO server-side encryption + Vault transit engine for application-level encryption)
- **Encryption in Transit:** TLS 1.3
- **Sensitive Fields:** Bank details, PAN encrypted at application level (AES-256 via HashiCorp Vault Transit secrets engine)
- **No Biometric Data:** GymFlow does NOT collect, store, or process any biometric data (face, fingerprint, iris). GymFlow does NOT use Aadhaar biometrics.
- **DPDPA 2023 Compliance (India):**
  - Explicit consent capture during member registration
  - Purpose limitation (data used only for stated gym management purposes)
  - Data localization (production Docker hosts and managed data stores deployed in Azure India regions: Central India, South India)
  - Right to erasure / minimization (member data deletion request completed within 30 days while preserving only legally required records)
  - Right to data portability (export member data in standard format)
  - Data Processing Agreement (DPA) for each gym
  - Grievance officer designation
- **GDPR Compliance:** For international members — consent, portability, erasure, DPO
- **Data Retention:**
  - Audit logs: 1 year minimum, append-only during retention
  - Financial records: 8 years (Indian statutory requirement)
  - Member data: Until deletion requested + 30-day grace period, then minimized to the minimum retained record defined below
  - Notification logs: 90 days

## Access Control

- **Authentication:** JWT via WorkOS (OAuth2/OIDC tokens)
- **Authorization:** RBAC (6 roles) enforced at API layer via Spring Security, with one `UserAccount` able to hold multiple scoped role assignments
- **Session Management:** 1-hour token expiry, refresh token rotation
- **Multi-tenant Isolation:** PostgreSQL Row-Level Security using organization/location scope (`organization_id`, `gym_id`, optional franchise roll-up scope)
- **Audit Logging:** Every mutation logged with user_id, timestamp, IP, before/after in an append-only event store. No application role can edit or delete individual entries

## Compliance

| Requirement | Status | Details |
|-------------|--------|---------|
| **DPDPA 2023** | ✅ Planned | Consent, localization, erasure/minimization, portability |
| **PCI DSS** | ✅ Via Razorpay/Stripe | No card data stored locally |
| **RBI e-mandate** | ✅ Planned | Pre-debit notification, explicit recurring consent |
| **GST Compliance** | ✅ Phase 1 | GSTR-1 invoicing, TDS/TCS withholding, credit notes |
| **DLT Registration** | ✅ Phase 1 | Mandatory for Indian SMS (MSG91 handles) |
| **SOC 2 Type II** | 📋 Phase 1 evidence, Phase 2 audit | Evidence collection (access logs, change management, encryption) starts Phase 1. Formal assessment Phase 2 |
| **Minor Consent** | ✅ Phase 1 | Under-18 members require guardian consent and signature |
| **Aadhaar** | ❌ Not used | Explicitly stated: no Aadhaar integration |

## Tax Rules Configuration Engine

Indian tax compliance (GST, TDS, TCS) involves thresholds that change with government policy. These MUST NOT be hardcoded.

### Tax Rules Data Model

```java
@Entity
@Table(name = "tax_rules")
public class TaxRule {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    private TaxType taxType; // GST, TDS, TCS, CGST, SGST, IGST

    private String description;
    private BigDecimal rate;              // e.g., 18.00 for GST, 10.00 for TDS
    private BigDecimal thresholdAmount;   // e.g., 3000000 for TDS (₹30L annual)
    private String applicableCondition;   // e.g., "trainer_annual_turnover > threshold"
    private String hsnSacCode;            // e.g., "999723" for gym services
    private LocalDate effectiveFrom;
    private LocalDate effectiveTo;        // null = currently active
    private String jurisdiction;          // "IN" for India, state codes for SGST
    private boolean active;
    private Instant createdAt;
}
```

### GST Place-of-Supply Logic

| Scenario | Gym Location | Member Location | GST Type |
|----------|-------------|-----------------|----------|
| In-person session | Maharashtra | Maharashtra | CGST + SGST (intra-state) |
| In-person session | Maharashtra | Karnataka | IGST (inter-state) |
| Online/virtual session | Maharashtra | Karnataka | IGST (location of recipient) |
| B2B with GSTIN | Maharashtra | Karnataka | IGST (reverse charge may apply) |

**Implementation:** Determine place of supply based on gym's registered state vs. member's billing state. For virtual sessions (Phase 3), use member's state as place of supply per GST Act Section 12.

### TDS/TCS Tracking

```java
@Entity
@Table(name = "trainer_tax_tracking")
public class TrainerTaxTracking {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID trainerId;
    private UUID gymId;
    private String financialYear;         // "2026-27"
    private BigDecimal totalPayments;     // Running total for the FY
    private BigDecimal tdsDeducted;       // Running total TDS deducted
    private BigDecimal tcsCollected;      // Running total TCS collected
    private boolean isGstRegistered;      // Trainer's GST registration status
    private String trainerGstin;
    private Instant lastUpdatedAt;
}
```

**Rules:**
- TDS (Section 194J): 10% on professional services if annual payment to trainer > ₹30,000 (not ₹30L — verify current threshold)
- TCS (Section 206C): 1% if annual payment to single payee > ₹50L (verify current threshold)
- Thresholds are checked per financial year (April–March), tracked dynamically
- Rate changes picked up from `tax_rules` table without code deployment

## Performance Targets

| Operation | Target |
|-----------|--------|
| Page Load (SPA) | < 2 seconds |
| API Response (95th percentile) | < 500ms |
| Search Results (full-text) | < 200ms |
| Check-in Decision | < 2 seconds |
| Dashboard Real-time Update | < 2 seconds (WebSocket STOMP) |
| Bulk Import (5000 rows) | < 60 seconds |
| Invoice PDF Generation | < 3 seconds |
| Database Query (95th) | < 100ms |

## Security Architecture

### Network Topology

All services run on Docker hosts with isolated Docker networks and host-level firewall rules enforcing separation. No internal service is directly internet-accessible. Only the Nginx reverse proxy receives external traffic (via Cloudflare).

```
┌─────────────────────────────────────────────────────┐
│                Docker Compose Host                   │
│                                                      │
│  ┌──────────────────┐  ┌──────────────────────────┐ │
│  │   app network     │  │   data network            │ │
│  │  (Spring Boot,    │──│  (Redis, Kafka,           │ │
│  │   Frontend)       │  │   MinIO)                  │ │
│  └──────────────────┘  └──────────────────────────┘ │
│                                                      │
│  ┌──────────────────┐  ┌──────────────────────────┐ │
│  │ platform network  │  │ edge network              │ │
│  │ (Vault,           │  │ (Nginx Reverse Proxy)     │ │
│  │  Prometheus,      │  │ Only public listener)     │ │
│  │  Grafana, Loki)   │  │                            │ │
│  └──────────────────┘  └────────────┬─────────────┘ │
└─────────────────────────────────────┼───────────────┘
                                      │ Only public entry point
                        ┌─────────────┴─────────────┐
                        │ Cloudflare WAF + CDN       │
                        │ (DDoS, TLS, Edge Caching)  │
                        └───────────────────────────┘
                                      │
                        ┌─────────────▼─────────────┐
                        │ Azure Managed PostgreSQL   │
                        │ (Private networking /      │
                        │  allowlisted host access)  │
                        └───────────────────────────┘
```

**Docker Network Segmentation & Host Firewall Rules:**
- **edge network → app network:** Allowed (Nginx routes traffic to frontend and Spring Boot containers)
- **app network → data/platform networks:** Allowed (application reaches Redis, Kafka, MinIO, Vault, Prometheus endpoints as needed)
- **data/platform networks → public internet:** Denied by default unless explicitly required
- **No published ports for internal services:** Redis, Kafka, MinIO admin endpoints, Vault, Prometheus, Loki, and Tempo stay private to Docker networks
- **PostgreSQL:** Private networking or host-IP allowlisting only — no public internet access
- **Vault:** Internal-only service, reachable from the app network with environment-scoped Vault policies
- **Kafka:** Internal listeners only; producers/consumers run from application containers
- **MinIO:** Internal admin/API exposure only; public access uses pre-signed URLs or controlled reverse-proxy paths

### Consent Ledger (DPDPA/GDPR Compliance)

```java
@Entity
@Table(name = "consent_records")
public class ConsentRecord {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID gymId;

    @Column(nullable = false)
    private UUID userAccountId;

    @Enumerated(EnumType.STRING)
    private ConsentPurpose purpose; // MEMBERSHIP_MANAGEMENT, MARKETING_EMAIL, MARKETING_SMS,
                                    // MARKETING_WHATSAPP, PUSH_NOTIFICATIONS, DATA_SHARING,
                                    // ANALYTICS, THIRD_PARTY_INTEGRATION

    @Column(nullable = false)
    private boolean granted;

    private String noticeVersion;    // Version of privacy notice shown at consent time
    private String ipAddress;
    private String userAgent;
    private UUID capturedByStaffId;  // If consent captured by staff on behalf of member

    @Column(nullable = false)
    private Instant grantedAt;

    private Instant withdrawnAt;
    private String withdrawalMethod; // SELF_SERVICE, STAFF_REQUEST, DSAR, AUTO_EXPIRY
}
```

**Rules:**
- Consent is never deleted — only withdrawn (new record with `granted = false`)
- Every consent change is immutable (append-only log)
- DSAR (Data Subject Access Request) must export full consent history
- Marketing consent (SMS, Email, WhatsApp) must be explicitly opted-in (not pre-checked)
- Withdrawal of consent stops processing within 48 hours

### Data Erasure vs. Retention Strategy

Indian law requires 8-year financial record retention, but DPDPA grants right to erasure. Resolution:

| Data Category | Retention | On Erasure Request |
|--------------|-----------|-------------------|
| **Member master record** | Until erasure requested + 30-day workflow | **Minimize** — retain only `member_id`, `organization_id`, `gym_id`, deletion metadata, and required financial/compliance reference IDs |
| **Financial records** (invoices, payments, tax) | 8 years (statutory) | **Retain** — keep document IDs, dates, amounts, tax fields, status; remove direct PII from rendered references where possible |
| **Audit logs** | 1 year | **Retain** — append-only record; pseudonymize displayed member/user details if needed, but do not edit event history |
| **Check-in history** | 1 year | **Delete or anonymize** unless tied to an open dispute or security investigation |
| **Notification logs** | 90 days | **Delete** |
| **Consent records** | Indefinite | **Retain** (legal basis: compliance) |

**Minimum retained member data after deletion:**
- Internal member UUID
- `organization_id` and `gym_id`
- Invoice/payment/tax reference IDs, dates, amounts, and statuses
- Consent / waiver evidence IDs, versions, and timestamps
- Deletion request / processed timestamps, reason code, and actor IDs

**Implementation:** Erasure is a multi-step process:
1. Verify identity of requester
2. Freeze the account and stop non-required processing
3. Minimize the member master record to the retained tombstone fields only
4. Anonymize financial displays where possible while preserving statutory values
5. Delete or anonymize non-retained operational data
6. Log erasure event in append-only audit trail
7. Confirm to requester within 30 days

### Incident Response Plan

| Step | Action | Owner | SLA |
|------|--------|-------|-----|
| 1. Detection | Prometheus/Grafana alert / user report / security scan | Automated + Dev | — |
| 2. Triage | Assess severity (P0–P3), identify affected data/users | Dev / Founder | < 1 hour |
| 3. Containment | Rotate compromised credentials, block attack vector, enable WAF rules | Dev | < 2 hours |
| 4. Investigation | Root cause analysis, determine data exposure scope | Dev | < 24 hours |
| 5. Notification | Notify affected users (DPDPA: 72 hours), notify DPA if required | Founder | < 72 hours |
| 6. Remediation | Fix vulnerability, deploy patch, verify fix | Dev | < 48 hours |
| 7. Post-mortem | Document timeline, root cause, and preventive measures | Dev / Founder | < 1 week |

**Breach notification:** Under DPDPA 2023, significant data breaches must be reported to the Data Protection Board of India within 72 hours. Maintain pre-drafted notification templates.

### Container Security Requirements

- **Base images:** Use distroless or Alpine-based images, no full OS
- **Non-root:** All containers run as non-root user
- **Image scanning:** Trivy vulnerability scanning in CI pipeline on every push + GitHub Container Registry (ghcr.io) for storage
- **SBOM:** Generate Software Bill of Materials for each release
- **Dependency scanning:** OWASP dependency-check in CI pipeline (already planned)
- **Egress control:** Host firewall rules and Docker network isolation — whitelist outbound destinations (Razorpay, SendGrid, MSG91, WorkOS, Cloudflare)
- **Secrets:** Never bake secrets into images — fetch from HashiCorp Vault at application startup or mount environment-specific secrets generated outside source control

### Audit Log PII Protection

Audit log entries are immutable after write. Corrections are captured as new compensating events rather than in-place edits.

**Fields EXCLUDED from audit log before/after payloads:**
- Bank account details (`bankAccountEncrypted`)
- PAN number (`panNumber`)
- UPI ID (`upiId`)
- Password hashes (if any)
- Full phone numbers (log last 4 digits only)
- Medical conditions (`medicalConditions`)
- Emergency contact details

**Implementation:** Use `@AuditExclude` custom annotation on sensitive entity fields. The audit interceptor checks for this annotation before serializing before/after values.

---

**See also:** [Architecture](02-architecture-tech-stack.md) for infrastructure security, [Billing](07-module-billing-payments.md) for GST invoicing
