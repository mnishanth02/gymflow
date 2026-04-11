← [Phased Roadmap](12-phased-roadmap.md) | [Index](00-index.md) | [Next](14-business-model.md) →

---

# PART 6: INTEGRATIONS

| Category | Provider | Purpose | Phase |
|----------|----------|---------|-------|
| **API Contracts** | OpenAPI 3.1 | Contract-first backend/frontend development, versioned specs, future partner API foundation | 1 |
| **Auth** | WorkOS | OIDC login and identity management; app-owned role assignments and tenancy scope support one account with multiple roles | 1 |
| **Enterprise SSO** | WorkOS | SSO, SAML, directory sync for large chains and franchise groups | 3 |
| **Payments (India)** | Razorpay | UPI, cards, net banking, wallets, EMI, Route for splits, mandates | 1 |
| **Email** | SendGrid | Transactional + marketing emails, templates | 1 |
| **SMS** | MSG91 | DLT-compliant SMS for India, delivery tracking | 1 |
| **WhatsApp** | MSG91 / Gupshup (WhatsApp Business API) | Rich notifications, booking confirmations, payment receipts | 1 |
| **Push** | Firebase Cloud Messaging | PWA web push notifications | 1 |
| **Real-time** | Spring WebSocket (STOMP) + Redis pub/sub | Live dashboard updates, occupancy counter. Multi-instance fanout via Redis | 1 |
| **Storage** | MinIO (S3-compatible) | Invoices, photos, waivers, exports. Portable to any S3/Blob provider | 1 |
| **Monitoring** | Prometheus + Grafana + Loki + Tempo | Metrics, dashboards, log aggregation, distributed tracing via OpenTelemetry | 1 |
| **Door Locks** | HID, ZKTeco (REST API) | Smart access control for check-in (optional) | 1 |
| **Accounting** | QuickBooks / Tally | Accounting integration, transaction sync | 3 |
| **Public API Access** | OAuth2 + API keys | Partner integrations, controlled customer API access, developer portal | 3 |
| **Automation** | Zapier | No-code integrations with 5000+ apps | 3 |
| **Calendar** | Google Calendar / Outlook | Bidirectional booking sync | 2 |
| **Payments (Intl)** | Stripe | International payments for post-India expansion | 3 |
| **Video** | Zoom SDK | Virtual/live class streaming | 3 |
| **Marketplace** | Wellhub / Gympass / ClassPass | Aggregator marketplace listings | 4 |
| **Wearables** | Garmin, Apple Watch, Fitbit, Mi Band | Health data sync | 4 |
| **Heart Rate** | Spivi, AccuroFit | Real-time heart-rate display for group classes | 4 |

---

**See also:** [Architecture](02-architecture-tech-stack.md) for how integrations fit into the tech stack
