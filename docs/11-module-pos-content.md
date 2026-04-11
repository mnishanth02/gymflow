← [Operations](10-module-operations-analytics.md) | [Index](00-index.md) | [Next](12-phased-roadmap.md) →

## MODULE 8: POS & RETAIL (Phase 2)

**Purpose:** Sell supplements, merchandise, beverages, and other retail products. Based on competitive analysis — 4+ competitors (GymMaster, EZFacility, WellnessLiving, Wodify) offer POS.

### M8.1 Point of Sale (P0 — Phase 2)

- Product catalog management (name, SKU, price, category, image, tax rate)
- Quick sale interface (optimized for speed, large touch targets)
- Barcode scanning (optional, via device camera)
- Multiple payment methods (cash, card, UPI via Razorpay)
- POS sales reuse the shared payment lifecycle from Module 4: `PENDING`, `AUTHORIZED`, `SUCCEEDED`, `FAILED`, `CANCELED`, `PARTIALLY_REFUNDED`, `REFUNDED`
- Sale receipt generation (PDF, email, WhatsApp)
- Apply member discount (plan-based)
- Daily POS report (sales, cash collected, top products)
- Returns/exchanges with reason tracking and refund status sync

---

### M8.2 Inventory Management (P1 — Phase 2)

- Stock levels per product
- Low stock alerts (configurable threshold per product)
- Stock adjustments with reason (damaged, lost, restocked)
- Reorder notifications (email to manager when below threshold)
- Append-only stock history / audit trail
- Basic supplier tracking (name, contact)

---

## MODULE 9: DIGITAL CONTENT & ONLINE TRAINING (Phase 3)

**Purpose:** Enable trainers to deliver workout programs and educational content digitally. Based on competitive analysis — Trainerize, Exercise.com, FitBudd, WellnessLiving all offer this.

### M9.1 Workout Program Builder (P0 — Phase 3)

- Trainers create structured workout programs
- Exercise library with name, description, muscle group, instruction text, demo image/GIF
- Pre-built exercise database (100+ common exercises)
- Program structure: Weeks → Days → Exercises (sets × reps × weight)
- Assign programs to individual members
- Member views program in PWA with progress tracking
- Completion tracking (member marks sets as done)

---

### M9.2 Video Library (P1 — Phase 3)

- Upload workout/instructional videos (MinIO S3 + CDN)
- Categorize by type (cardio, strength, flexibility), difficulty, duration
- Member access via PWA (streaming via Cloudflare CDN)
- Trainer can link videos to exercises in programs
- View count and engagement tracking

---

### M9.3 Virtual / Live Classes (P1 — Phase 3)

- Live class streaming integration (Zoom SDK or custom WebRTC)
- Class scheduling with virtual room links
- Member RSVPs and attendance tracking
- Session recording and replay (on-demand library)
- Hybrid mode: in-person + virtual attendees for same class

---

**See also:** [Billing & Payments](07-module-billing-payments.md) for POS payment processing, [Phased Roadmap](12-phased-roadmap.md) for delivery timeline
