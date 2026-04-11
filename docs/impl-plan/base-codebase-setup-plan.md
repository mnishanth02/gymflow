← [Index](00-index.md) | [Executive Summary](01-executive-summary.md) →

---

# GymFlow — Base Codebase Setup Plan

## Document Information

| Attribute      | Value                                        |
| -------------- | -------------------------------------------- |
| **Purpose**    | Blueprint for initializing the GymFlow monorepo, local Docker dev stack, frontend, backend, and CI pipeline |
| **Covers**     | Sprint 0 (Pre-Sprint 1 engineering setup)    |
| **Status**     | Ready for execution                          |
| **References** | [Architecture](02-architecture-tech-stack.md), [Roadmap](12-phased-roadmap.md), [DevOps](16-testing-devops.md) |

---

## 1. Monorepo Structure

The entire project lives in a single Git repository. This keeps frontend, backend, contracts, infrastructure, and docs co-located for a solo developer workflow.

```
gymflow/
├── .github/
│   └── workflows/
│       ├── ci-backend.yml
│       ├── ci-frontend.yml
│       └── ci-contracts.yml
├── backend/
│   ├── pom.xml                          # Parent POM (Maven multi-module)
│   ├── apps/
│   │   └── api/
│   │       ├── pom.xml
│   │       └── src/
│   │           ├── main/
│   │           │   ├── java/in/gymflow/api/
│   │           │   │   ├── GymFlowApplication.java
│   │           │   │   └── config/
│   │           │   │       ├── SecurityConfig.java
│   │           │   │       ├── WebConfig.java
│   │           │   │       ├── JacksonConfig.java
│   │           │   │       ├── KafkaConfig.java
│   │           │   │       └── TenantFilter.java
│   │           │   └── resources/
│   │           │       ├── application.yml
│   │           │       ├── application-local.yml
│   │           │       ├── application-dev.yml
│   │           │       ├── application-staging.yml
│   │           │       ├── application-prod.yml
│   │           │       └── db/
│   │           │           └── migration/
│   │           │               ├── V001__create_extensions.sql
│   │           │               ├── V002__create_organizations_table.sql
│   │           │               ├── V003__create_gyms_table.sql
│   │           │               ├── V004__create_user_accounts_table.sql
│   │           │               ├── V005__create_role_assignments_table.sql
│   │           │               ├── V006__create_members_table.sql
│   │           │               ├── V007__create_membership_plans_table.sql
│   │           │               ├── V008__create_audit_logs_table.sql
│   │           │               ├── V009__create_outbox_events_table.sql
│   │           │               └── V010__create_idempotency_keys_table.sql
│   │           └── test/
│   │               └── java/in/gymflow/api/
│   │                   ├── GymFlowApplicationTests.java
│   │                   └── integration/
│   │                       ├── BaseIntegrationTest.java
│   │                       └── FlywayMigrationTest.java
│   ├── libs/
│   │   ├── common/
│   │   │   ├── pom.xml
│   │   │   └── src/main/java/in/gymflow/common/
│   │   │       ├── exception/
│   │   │       │   ├── GymFlowException.java
│   │   │       │   ├── NotFoundException.java
│   │   │       │   ├── ConflictException.java
│   │   │       │   └── ForbiddenException.java
│   │   │       ├── model/
│   │   │       │   ├── BaseEntity.java
│   │   │       │   ├── TenantAwareEntity.java
│   │   │       │   └── AuditableEntity.java
│   │   │       ├── dto/
│   │   │       │   └── PageResponse.java
│   │   │       └── util/
│   │   │           ├── SlugUtils.java
│   │   │           └── TimeUtils.java
│   │   ├── security/
│   │   │   ├── pom.xml
│   │   │   └── src/main/java/in/gymflow/security/
│   │   │       ├── CurrentUser.java
│   │   │       ├── CurrentUserService.java
│   │   │       ├── RbacService.java
│   │   │       └── Roles.java
│   │   ├── tenancy/
│   │   │   ├── pom.xml
│   │   │   └── src/main/java/in/gymflow/tenancy/
│   │   │       ├── TenantContext.java
│   │   │       ├── TenantInterceptor.java
│   │   │       └── RlsSessionCustomizer.java
│   │   ├── events/
│   │   │   ├── pom.xml
│   │   │   └── src/main/java/in/gymflow/events/
│   │   │       ├── DomainEvent.java
│   │   │       ├── EventPublisher.java
│   │   │       └── OutboxEvent.java
│   │   └── testing/
│   │       ├── pom.xml
│   │       └── src/main/java/in/gymflow/testing/
│   │           ├── TestContainerConfig.java
│   │           └── TestDataFactory.java
│   └── modules/
│       ├── gym/
│       │   ├── pom.xml
│       │   └── src/main/java/in/gymflow/module/gym/
│       │       ├── domain/
│       │       │   ├── Organization.java
│       │       │   ├── Gym.java
│       │       │   └── GymSettings.java
│       │       ├── application/
│       │       │   ├── OrganizationService.java
│       │       │   └── GymService.java
│       │       ├── api/
│       │       │   ├── OrganizationController.java
│       │       │   ├── GymController.java
│       │       │   ├── dto/
│       │       │   │   ├── CreateOrganizationRequest.java
│       │       │   │   ├── OrganizationResponse.java
│       │       │   │   ├── CreateGymRequest.java
│       │       │   │   └── GymResponse.java
│       │       │   └── mapper/
│       │       │       └── GymMapper.java
│       │       └── infra/
│       │           ├── OrganizationRepository.java
│       │           └── GymRepository.java
│       ├── identity/
│       │   ├── pom.xml
│       │   └── src/main/java/in/gymflow/module/identity/
│       │       ├── domain/
│       │       │   ├── UserAccount.java
│       │       │   └── RoleAssignment.java
│       │       ├── application/
│       │       │   ├── UserAccountService.java
│       │       │   └── RoleAssignmentService.java
│       │       ├── api/
│       │       │   ├── UserAccountController.java
│       │       │   ├── dto/
│       │       │   │   ├── UserAccountResponse.java
│       │       │   │   └── AssignRoleRequest.java
│       │       │   └── mapper/
│       │       │       └── IdentityMapper.java
│       │       └── infra/
│       │           ├── UserAccountRepository.java
│       │           └── RoleAssignmentRepository.java
│       ├── member/
│       │   ├── pom.xml
│       │   └── src/main/java/in/gymflow/module/member/
│       │       ├── domain/
│       │       │   ├── Member.java
│       │       │   ├── MembershipPlan.java
│       │       │   ├── Membership.java
│       │       │   └── MemberStatus.java
│       │       ├── application/
│       │       │   ├── MemberService.java
│       │       │   ├── MembershipPlanService.java
│       │       │   └── MemberSearchService.java
│       │       ├── api/
│       │       │   ├── MemberController.java
│       │       │   ├── MembershipPlanController.java
│       │       │   ├── dto/
│       │       │   │   ├── CreateMemberRequest.java
│       │       │   │   ├── MemberResponse.java
│       │       │   │   ├── CreateMembershipPlanRequest.java
│       │       │   │   └── MembershipPlanResponse.java
│       │       │   └── mapper/
│       │       │       └── MemberMapper.java
│       │       └── infra/
│       │           ├── MemberRepository.java
│       │           └── MembershipPlanRepository.java
│       ├── trainer/
│       │   ├── pom.xml
│       │   └── src/main/java/in/gymflow/module/trainer/
│       │       └── package-info.java
│       ├── booking/
│       │   ├── pom.xml
│       │   └── src/main/java/in/gymflow/module/booking/
│       │       └── package-info.java
│       ├── payment/
│       │   ├── pom.xml
│       │   └── src/main/java/in/gymflow/module/payment/
│       │       └── package-info.java
│       ├── notification/
│       │   ├── pom.xml
│       │   └── src/main/java/in/gymflow/module/notification/
│       │       └── package-info.java
│       ├── analytics/
│       │   ├── pom.xml
│       │   └── src/main/java/in/gymflow/module/analytics/
│       │       └── package-info.java
│       └── crm/
│           ├── pom.xml
│           └── src/main/java/in/gymflow/module/crm/
│               └── package-info.java
├── frontend/
│   ├── package.json
│   ├── vite.config.ts
│   ├── tsconfig.json
│   ├── tsconfig.app.json
│   ├── tsconfig.node.json
│   ├── tailwind.config.ts
│   ├── postcss.config.js
│   ├── components.json                  # shadcn/ui config
│   ├── index.html
│   ├── .env.example
│   ├── .env.local
│   ├── public/
│   │   ├── favicon.svg
│   │   └── manifest.json
│   └── src/
│       ├── main.tsx
│       ├── app/
│       │   ├── App.tsx
│       │   ├── providers.tsx            # QueryClient, Router, Theme, Auth
│       │   ├── router.tsx
│       │   └── theme.ts
│       ├── routes/
│       │   ├── __root.tsx               # Root layout (sidebar + header)
│       │   ├── _auth.tsx                # Auth layout wrapper
│       │   ├── _auth/
│       │   │   ├── sign-in.tsx
│       │   │   └── callback.tsx
│       │   ├── _app.tsx                 # Authenticated app layout
│       │   └── _app/
│       │       ├── dashboard/
│       │       │   └── index.tsx
│       │       ├── members/
│       │       │   ├── index.tsx
│       │       │   ├── $memberId.tsx
│       │       │   └── new.tsx
│       │       └── settings/
│       │           └── index.tsx
│       ├── features/
│       │   ├── auth/
│       │   │   ├── api/
│       │   │   │   └── auth-api.ts
│       │   │   ├── hooks/
│       │   │   │   └── use-auth.ts
│       │   │   ├── components/
│       │   │   │   └── sign-in-form.tsx
│       │   │   └── stores/
│       │   │       └── auth-store.ts
│       │   ├── dashboard/
│       │   │   ├── api/
│       │   │   │   └── dashboard-api.ts
│       │   │   ├── hooks/
│       │   │   │   └── use-dashboard.ts
│       │   │   └── components/
│       │   │       ├── kpi-card.tsx
│       │   │       └── dashboard-grid.tsx
│       │   ├── members/
│       │   │   ├── api/
│       │   │   │   └── members-api.ts
│       │   │   ├── hooks/
│       │   │   │   ├── use-members.ts
│       │   │   │   └── use-member-form.ts
│       │   │   ├── components/
│       │   │   │   ├── members-table.tsx
│       │   │   │   ├── member-form.tsx
│       │   │   │   └── member-detail.tsx
│       │   │   └── schemas/
│       │   │       └── member-schema.ts
│       │   └── settings/
│       │       ├── api/
│       │       │   └── settings-api.ts
│       │       └── components/
│       │           └── gym-settings-form.tsx
│       └── shared/
│           ├── api/
│           │   ├── api-client.ts        # Axios/fetch wrapper
│           │   └── query-keys.ts
│           ├── components/
│           │   └── ui/                  # shadcn/ui components land here
│           │       ├── button.tsx
│           │       ├── input.tsx
│           │       ├── card.tsx
│           │       ├── dialog.tsx
│           │       ├── table.tsx
│           │       └── ...
│           ├── hooks/
│           │   └── use-debounce.ts
│           ├── lib/
│           │   └── utils.ts             # cn() helper, formatters
│           └── types/
│               └── index.ts
├── contracts/
│   └── openapi/
│       └── gymflow-v1.yaml              # OpenAPI 3.1 spec (source of truth)
├── infra/
│   ├── compose/
│   │   ├── docker-compose.yml           # Core infra services
│   │   └── docker-compose.override.yml  # Optional: app containers for CI
│   ├── docker/
│   │   ├── backend.Dockerfile
│   │   └── frontend.Dockerfile
│   └── env/
│       ├── backend.env.example
│       ├── frontend.env.example
│       └── infra.env.example
├── docs/
│   ├── 00-index.md
│   ├── 00-base-codebase-setup-plan.md   # This document
│   ├── 01-executive-summary.md
│   ├── 02-architecture-tech-stack.md
│   └── ...
├── .gitignore
├── .editorconfig
└── README.md
```

---

## 2. Backend — Spring Boot Modular Monolith

### 2.1 Maven Multi-Module Layout

The backend uses a Maven multi-module project. The parent POM defines shared dependencies and plugin versions. Each sub-module has its own `pom.xml`.

```
backend/pom.xml                   ← Parent POM (dependency management, plugin management)
  ├── apps/api/pom.xml            ← Deployable Spring Boot app (depends on all modules + libs)
  ├── libs/common/pom.xml         ← Shared exceptions, base entities, DTOs, utilities
  ├── libs/security/pom.xml       ← RBAC, current user, role definitions
  ├── libs/tenancy/pom.xml        ← RLS session context, tenant interceptor
  ├── libs/events/pom.xml         ← Domain event base class, outbox, event publisher
  ├── libs/testing/pom.xml        ← Testcontainers config, test data factories
  ├── modules/gym/pom.xml         ← Organization + Gym + GymSettings
  ├── modules/identity/pom.xml    ← UserAccount + RoleAssignment
  ├── modules/member/pom.xml      ← Member + MembershipPlan + Membership
  ├── modules/trainer/pom.xml     ← Placeholder
  ├── modules/booking/pom.xml     ← Placeholder
  ├── modules/payment/pom.xml     ← Placeholder
  ├── modules/notification/pom.xml← Placeholder
  ├── modules/analytics/pom.xml   ← Placeholder
  └── modules/crm/pom.xml         ← Placeholder
```

**Dependency direction rules:**

```
modules/* → libs/*         ✅  Modules depend on libs
modules/* → modules/*      ❌  Modules NEVER depend on each other directly
libs/* → libs/common       ✅  Libs can depend on common
apps/api → modules/* + libs/*  ✅  API app aggregates everything
```

Cross-module communication is done exclusively through **Spring Application Events** (Phase 1) or **Kafka topics** (payment/notification from Day 1).

### 2.2 Parent POM Key Dependencies

| Dependency                        | Version    | Purpose                                     |
| --------------------------------- | ---------- | ------------------------------------------- |
| Spring Boot Starter               | 4.0.x      | Web (webmvc), JPA, Security, Actuator, Validation |
| Java                              | 25         | Virtual threads, records, pattern matching, stable value classes |
| PostgreSQL Driver                 | (Boot)     | JDBC driver                                 |
| Flyway                            | (Boot)     | Schema migrations                           |
| Spring Security OAuth2 Resource   | (Boot)     | JWT validation for WorkOS OIDC              |
| Spring Kafka                      | (Boot)     | Kafka producer/consumer                     |
| Jackson                           | (Boot)     | JSON serialization (ISO 8601 timestamps)    |
| SpringDoc OpenAPI                 | 2.8.x+     | Swagger UI + OpenAPI 3.1 (verify SB4 compat) |
| MapStruct                         | 1.6.x      | DTO ↔ Entity mapping                        |
| Lombok                            | (Boot)     | Boilerplate reduction (optional)            |
| JUnit 5                           | (Boot)     | Testing                                     |
| Mockito                           | (Boot)     | Mocking                                     |
| Testcontainers                    | (Boot)     | Integration tests with real PostgreSQL       |
| ShedLock                          | 6.x+       | Distributed scheduler lock (verify SF7 compat) |
| MinIO SDK                         | 8.5.x      | S3-compatible file storage client            |
| Apache PDFBox                     | 3.x        | PDF generation                              |
| Apache POI                        | 5.x        | Excel generation                            |
| Bucket4j                          | 8.x        | Rate limiting                               |

### 2.3 Module Internal Structure

Every real module follows the same four-layer package convention:

```
modules/{name}/src/main/java/in/gymflow/module/{name}/
  ├── domain/         # JPA entities, enums, value objects, domain exceptions
  ├── application/    # Service classes (use cases), event listeners, event publishers
  ├── api/            # REST controllers, request/response DTOs, mappers
  │   ├── dto/
  │   └── mapper/
  └── infra/          # JPA repositories, adapters (S3, email, etc.)
```

**Rules:**

- `domain/` has zero Spring dependencies (pure Java/JPA annotations only).
- `application/` orchestrates domain logic, publishes events, never exposes HTTP details.
- `api/` handles HTTP request/response mapping, validation annotations, OpenAPI annotations.
- `infra/` contains Spring Data JPA interfaces, external service adapters.
- DTOs are always separate from domain entities. MapStruct handles mapping.

### 2.4 Cross-Cutting Libs Detail

#### `libs/common`

| Class                | Purpose                                                        |
| -------------------- | -------------------------------------------------------------- |
| `BaseEntity`         | `id` (UUID), `createdAt`, `updatedAt` (Instant, UTC)          |
| `TenantAwareEntity`  | Extends BaseEntity + `organizationId`, `gymId`                 |
| `AuditableEntity`    | Extends TenantAwareEntity + `createdBy`, `updatedBy`           |
| `GymFlowException`   | Base exception with RFC 7807 Problem Detail fields             |
| `NotFoundException`  | 404 exception                                                  |
| `ConflictException`  | 409 exception                                                  |
| `ForbiddenException` | 403 exception                                                  |
| `PageResponse<T>`    | Cursor-based pagination response wrapper                       |

> **Note:** For RFC 7807 error responses, use Spring's built-in `org.springframework.http.ProblemDetail` class directly (enabled by default in Spring Boot 4.x via `spring.mvc.problemdetails.enabled=true`). No custom ProblemDetail DTO is needed.

#### `libs/security`

| Class                | Purpose                                                        |
| -------------------- | -------------------------------------------------------------- |
| `CurrentUser`        | Record holding userId, email, roles, organizationIds, gymIds   |
| `CurrentUserService` | Extracts `CurrentUser` from SecurityContext (JWT claims)        |
| `RbacService`        | `checkPermission(user, action, resource)` logic                |
| `Roles`              | Constants: `SUPER_ADMIN`, `GYM_OWNER`, `MANAGER`, `TRAINER`, `FRONT_DESK`, `MEMBER` |

#### `libs/tenancy`

| Class                    | Purpose                                                    |
| ------------------------ | ---------------------------------------------------------- |
| `TenantContext`          | ThreadLocal holder for current org/gym IDs                 |
| `TenantInterceptor`      | Spring HandlerInterceptor — sets TenantContext from JWT    |
| `RlsSessionCustomizer`   | Hibernate session customizer — executes `SET LOCAL app.allowed_organization_ids = ...` and `SET LOCAL app.allowed_gym_ids = ...` on every connection. Implement via `HibernatePropertiesCustomizer` or `StatementInspector` (verify Hibernate 7 API) |

#### `libs/events`

| Class              | Purpose                                                        |
| ------------------ | -------------------------------------------------------------- |
| `DomainEvent`      | Abstract base: `eventId` (UUID), `eventType`, `occurredAt`, `payload` |
| `EventPublisher`   | Wraps Spring `ApplicationEventPublisher` + writes to outbox table for Kafka events |
| `OutboxEvent`      | JPA entity for the `outbox_events` table                       |

#### `libs/testing`

| Class                | Purpose                                                      |
| -------------------- | ------------------------------------------------------------ |
| `TestContainerConfig`| Shared Testcontainers PostgreSQL setup (`@TestConfiguration`) |
| `TestDataFactory`    | Builders for Organization, Gym, UserAccount, Member test data |

### 2.5 Spring Profiles

| Profile     | Purpose                          | Database                       | Kafka          |
| ----------- | -------------------------------- | ------------------------------ | -------------- |
| `local`     | Developer machine                | Docker Compose PostgreSQL      | Docker Compose |
| `dev`       | Azure dev environment            | Azure Managed PostgreSQL       | Strimzi        |
| `staging`   | Pre-production QA                | Azure Managed PostgreSQL       | Strimzi        |
| `prod`      | Production                       | Azure Managed PostgreSQL (HA)  | Strimzi        |
| `test`      | JUnit / Testcontainers           | Testcontainers PostgreSQL      | Embedded       |

### 2.6 Application Configuration (`application.yml`)

```yaml
server:
  port: 8080
  shutdown: graceful

spring:
  application:
    name: gymflow-api
  datasource:
    url: jdbc:postgresql://localhost:5432/gymflow
    username: gymflow
    password: ${DB_PASSWORD}
    hikari:
      maximum-pool-size: 20
      connection-timeout: 5000
  jpa:
    open-in-view: false
    hibernate:
      ddl-auto: validate          # Flyway manages schema, Hibernate only validates
    properties:
      hibernate:
        default_schema: public
        jdbc:
          time_zone: UTC
  flyway:
    enabled: true
    locations: classpath:db/migration
    baseline-on-migrate: false
  kafka:
    bootstrap-servers: localhost:9092
    producer:
      key-serializer: org.apache.kafka.common.serialization.StringSerializer
      value-serializer: org.springframework.kafka.support.serializer.JsonSerializer
    consumer:
      group-id: gymflow-api
      auto-offset-reset: earliest
  jackson:
    serialization:
      write-dates-as-timestamps: false    # ISO 8601
    default-property-inclusion: non_null

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  endpoint:
    health:
      show-details: when_authorized

springdoc:
  api-docs:
    path: /api/docs
  swagger-ui:
    path: /api/swagger-ui
```

---

## 3. Frontend — React 19 + Vite SPA

### 3.1 Tech Stack Versions

| Package                    | Version  | Purpose                            |
| -------------------------- | -------- | ---------------------------------- |
| React                      | 19.x     | UI framework                       |
| Vite                       | 6.x      | Build tool + dev server            |
| TypeScript                 | 5.x      | Type safety                        |
| TanStack Router            | latest   | Type-safe file-based routing       |
| TanStack Query             | v5       | Server state, caching, mutations   |
| Zustand                    | 5.x      | Client-side UI state               |
| Tailwind CSS               | v4       | Utility-first styling              |
| shadcn/ui                  | latest   | Component library (copy-paste)     |
| Radix UI                   | latest   | Accessible primitive components    |
| React Hook Form            | 7.x      | Form state management              |
| Zod                        | 3.x      | Schema validation                  |
| Axios                      | 1.x      | HTTP client                        |
| Recharts                   | 2.x      | Charts (dashboard)                 |
| Vitest                     | 2.x      | Unit/component tests               |
| React Testing Library      | 16.x     | Component testing utilities        |
| Playwright                 | latest   | E2E tests (added later)            |

### 3.2 Feature Folder Structure

Each feature is self-contained with its own API layer, hooks, components, schemas, and stores.

```
src/features/{feature}/
  ├── api/            # TanStack Query hooks + API call functions
  ├── hooks/          # Custom hooks specific to this feature
  ├── components/     # React components
  ├── schemas/        # Zod validation schemas
  ├── stores/         # Zustand stores (only if needed)
  └── types/          # Feature-specific TypeScript types
```

**Rules:**

- Features import from `shared/` but NEVER from other features.
- Cross-feature coordination goes through the router (navigation) or shared stores in `shared/`.
- API functions are thin wrappers around the shared API client.
- TanStack Query hooks live in `api/` alongside fetch functions.

### 3.3 Shared Folder

```
src/shared/
  ├── api/
  │   ├── api-client.ts       # Configured Axios instance (base URL, auth header, error interceptor)
  │   └── query-keys.ts       # Centralized query key factory
  ├── components/
  │   └── ui/                 # shadcn/ui components
  ├── hooks/
  │   ├── use-debounce.ts
  │   └── use-media-query.ts
  ├── lib/
  │   └── utils.ts            # cn() class merge helper, date formatters, currency formatters
  └── types/
      └── index.ts            # Shared types: Pagination, ApiError, etc.
```

### 3.4 API Client Configuration

```typescript
// src/shared/api/api-client.ts
import axios from "axios";

export const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || "http://localhost:8080/api/v1",
  headers: {
    "Content-Type": "application/json",
  },
});

// Auth interceptor — attaches JWT from WorkOS
apiClient.interceptors.request.use((config) => {
  const token = localStorage.getItem("access_token"); // or from auth store
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Error interceptor — maps to RFC 7807 Problem Detail
apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    // Handle 401 → redirect to sign-in
    // Handle 403 → show forbidden
    // Handle 4xx/5xx → parse Problem Detail
    return Promise.reject(error);
  }
);
```

### 3.5 Environment Variables

```bash
# frontend/.env.example
VITE_API_BASE_URL=http://localhost:8080/api/v1
VITE_WORKOS_CLIENT_ID=
VITE_WORKOS_REDIRECT_URI=http://localhost:5173/callback
VITE_POSTHOG_KEY=
VITE_POSTHOG_HOST=
```

### 3.6 Initial Pages

| Route                | Page                  | Feature    | Sprint |
| -------------------- | --------------------- | ---------- | ------ |
| `/sign-in`           | Sign In               | auth       | 1      |
| `/callback`          | OAuth Callback        | auth       | 1      |
| `/dashboard`         | Dashboard (placeholder)| dashboard | 1      |
| `/members`           | Members List          | members    | 3      |
| `/members/new`       | Create Member         | members    | 3      |
| `/members/:id`       | Member Detail         | members    | 3      |
| `/settings`          | Gym Settings          | settings   | 2      |

---

## 4. Docker Compose — Local Infrastructure

### 4.1 Development Model

```
┌──────────────────────────────────────────────────────────────┐
│                    Developer Machine                          │
│                                                              │
│  ┌──────────────────────────────────────────────────────┐    │
│  │ Docker Compose (infra only)                           │    │
│  │                                                       │    │
│  │  ┌──────────┐  ┌───────┐  ┌───────┐  ┌──────┐       │    │
│  │  │PostgreSQL│  │ Redis │  │ Kafka │  │MinIO │       │    │
│  │  │  :5432   │  │ :6379 │  │ :9092 │  │:9000 │       │    │
│  │  └──────────┘  └───────┘  └───────┘  │:9001 │       │    │
│  │                                       └──────┘       │    │
│  │  ┌──────────┐  ┌─────────┐  ┌──────────┐            │    │
│  │  │  Vault   │  │Kafka UI │  │ Mailpit  │            │    │
│  │  │  :8200   │  │  :8090  │  │  :8025   │            │    │
│  │  └──────────┘  └─────────┘  └──────────┘            │    │
│  └──────────────────────────────────────────────────────┘    │
│                                                              │
│  ┌─────────────────────┐  ┌──────────────────────────┐      │
│  │ Backend (host)       │  │ Frontend (host)           │      │
│  │ ./mvnw spring-boot: │  │ npm run dev               │      │
│  │   run                │  │ localhost:5173             │      │
│  │ localhost:8080       │  │                            │      │
│  └─────────────────────┘  └──────────────────────────┘      │
└──────────────────────────────────────────────────────────────┘
```

**Why this model:**

- Backend and frontend run natively on the host for instant hot reload.
- Infrastructure services run in Docker because they are stateful and match production exactly.
- No container rebuild cycle for application code changes.
- Debugging (breakpoints, profiling) works natively.

### 4.2 docker-compose.yml

```yaml
# infra/compose/docker-compose.yml
name: gymflow

services:
  # ─── PostgreSQL ────────────────────────────────────────────
  postgres:
    image: postgres:16-alpine
    container_name: gymflow-postgres
    ports:
      - "5432:5432"
    environment:
      POSTGRES_DB: gymflow
      POSTGRES_USER: gymflow
      POSTGRES_PASSWORD: ${POSTGRES_PASSWORD:-gymflow_local}
    volumes:
      - postgres_data:/var/lib/postgresql/data
      - ./init-scripts/01-create-extensions.sql:/docker-entrypoint-initdb.d/01-create-extensions.sql
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U gymflow"]
      interval: 5s
      timeout: 3s
      retries: 5

  # ─── Redis ─────────────────────────────────────────────────
  redis:
    image: redis:7-alpine
    container_name: gymflow-redis
    ports:
      - "6379:6379"
    command: redis-server --maxmemory 128mb --maxmemory-policy allkeys-lru
    volumes:
      - redis_data:/data
    healthcheck:
      test: ["CMD", "redis-cli", "ping"]
      interval: 5s
      timeout: 3s
      retries: 5

  # ─── Apache Kafka (KRaft single-node) ─────────────────────
  kafka:
    image: bitnami/kafka:3.7
    container_name: gymflow-kafka
    ports:
      - "9092:9092"
    environment:
      KAFKA_CFG_NODE_ID: 0
      KAFKA_CFG_PROCESS_ROLES: broker,controller
      KAFKA_CFG_CONTROLLER_QUORUM_VOTERS: 0@kafka:9093
      KAFKA_CFG_LISTENERS: PLAINTEXT://:9092,CONTROLLER://:9093
      KAFKA_CFG_ADVERTISED_LISTENERS: PLAINTEXT://localhost:9092
      KAFKA_CFG_LISTENER_SECURITY_PROTOCOL_MAP: CONTROLLER:PLAINTEXT,PLAINTEXT:PLAINTEXT
      KAFKA_CFG_CONTROLLER_LISTENER_NAMES: CONTROLLER
      KAFKA_CFG_AUTO_CREATE_TOPICS_ENABLE: "true"
      KAFKA_CFG_NUM_PARTITIONS: 3
      KAFKA_CFG_DEFAULT_REPLICATION_FACTOR: 1
      KAFKA_CFG_LOG_RETENTION_HOURS: 168
    volumes:
      - kafka_data:/bitnami/kafka
    healthcheck:
      test: ["CMD-SHELL", "kafka-broker-api-versions.sh --bootstrap-server localhost:9092"]
      interval: 10s
      timeout: 5s
      retries: 10

  # ─── MinIO (S3-compatible storage) ─────────────────────────
  minio:
    image: minio/minio:latest
    container_name: gymflow-minio
    ports:
      - "9000:9000"     # S3 API
      - "9001:9001"     # Console UI
    environment:
      MINIO_ROOT_USER: ${MINIO_ROOT_USER:-minioadmin}
      MINIO_ROOT_PASSWORD: ${MINIO_ROOT_PASSWORD:-minioadmin}
    command: server /data --console-address ":9001"
    volumes:
      - minio_data:/data
    healthcheck:
      test: ["CMD", "mc", "ready", "local"]
      interval: 10s
      timeout: 5s
      retries: 5

  # ─── HashiCorp Vault (dev mode) ───────────────────────────
  vault:
    image: hashicorp/vault:1.17
    container_name: gymflow-vault
    ports:
      - "8200:8200"
    environment:
      VAULT_DEV_ROOT_TOKEN_ID: gymflow-dev-token
      VAULT_DEV_LISTEN_ADDRESS: 0.0.0.0:8200
    cap_add:
      - IPC_LOCK
    healthcheck:
      test: ["CMD", "vault", "status"]
      interval: 5s
      timeout: 3s
      retries: 5

  # ─── Kafka UI (optional, dev convenience) ──────────────────
  kafka-ui:
    image: provectuslabs/kafka-ui:latest
    container_name: gymflow-kafka-ui
    ports:
      - "8090:8080"
    environment:
      KAFKA_CLUSTERS_0_NAME: gymflow-local
      KAFKA_CLUSTERS_0_BOOTSTRAPSERVERS: kafka:9092
    depends_on:
      kafka:
        condition: service_healthy
    profiles:
      - tools

  # ─── Mailpit (local email testing) ─────────────────────────
  mailpit:
    image: axllent/mailpit:latest
    container_name: gymflow-mailpit
    ports:
      - "8025:8025"     # Web UI
      - "1025:1025"     # SMTP
    profiles:
      - tools

volumes:
  postgres_data:
  redis_data:
  kafka_data:
  minio_data:
```

### 4.3 PostgreSQL Init Script

```sql
-- infra/compose/init-scripts/01-create-extensions.sql
-- Extensions needed by GymFlow (runs once on first container start)

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";     -- UUID generation
CREATE EXTENSION IF NOT EXISTS "pgcrypto";       -- Encryption functions
CREATE EXTENSION IF NOT EXISTS "pg_trgm";        -- Trigram similarity (fuzzy search)
```

### 4.4 Docker Compose Commands

```bash
# Start core infrastructure (PostgreSQL, Redis, Kafka, MinIO, Vault)
docker compose -f infra/compose/docker-compose.yml up -d

# Start with optional dev tools (Kafka UI, Mailpit)
docker compose -f infra/compose/docker-compose.yml --profile tools up -d

# Stop everything
docker compose -f infra/compose/docker-compose.yml down

# Stop and delete all data volumes (full reset)
docker compose -f infra/compose/docker-compose.yml down -v

# View logs
docker compose -f infra/compose/docker-compose.yml logs -f postgres
docker compose -f infra/compose/docker-compose.yml logs -f kafka
```

### 4.5 Service Access Table (Local)

| Service        | URL / Connection                           | Credentials                      |
| -------------- | ------------------------------------------ | -------------------------------- |
| PostgreSQL     | `jdbc:postgresql://localhost:5432/gymflow`  | `gymflow` / `gymflow_local`      |
| Redis          | `localhost:6379`                            | No auth                          |
| Kafka          | `localhost:9092`                            | No auth                          |
| MinIO API      | `http://localhost:9000`                     | `minioadmin` / `minioadmin`      |
| MinIO Console  | `http://localhost:9001`                     | `minioadmin` / `minioadmin`      |
| Vault          | `http://localhost:8200`                     | Token: `gymflow-dev-token`       |
| Kafka UI       | `http://localhost:8090`                     | No auth (dev only)               |
| Mailpit UI     | `http://localhost:8025`                     | No auth (dev only)               |
| Mailpit SMTP   | `localhost:1025`                            | No auth (dev only)               |
| Backend API    | `http://localhost:8080`                     | JWT (WorkOS)                     |
| Frontend SPA   | `http://localhost:5173`                     | —                                |
| Swagger UI     | `http://localhost:8080/api/swagger-ui`      | JWT (WorkOS)                     |

---

## 5. Dockerfiles (For CI and Deployments)

### 5.1 Backend Dockerfile

```dockerfile
# infra/docker/backend.Dockerfile
# Multi-stage build for Spring Boot + Java 25

# ── Stage 1: Build ───────────────────────────────────────────
FROM eclipse-temurin:25-jdk-alpine AS build
WORKDIR /app

# Cache Maven dependencies
COPY backend/pom.xml ./pom.xml
COPY backend/apps/api/pom.xml ./apps/api/pom.xml
COPY backend/libs/common/pom.xml ./libs/common/pom.xml
COPY backend/libs/security/pom.xml ./libs/security/pom.xml
COPY backend/libs/tenancy/pom.xml ./libs/tenancy/pom.xml
COPY backend/libs/events/pom.xml ./libs/events/pom.xml
COPY backend/libs/testing/pom.xml ./libs/testing/pom.xml
COPY backend/modules/gym/pom.xml ./modules/gym/pom.xml
COPY backend/modules/identity/pom.xml ./modules/identity/pom.xml
COPY backend/modules/member/pom.xml ./modules/member/pom.xml
COPY backend/modules/trainer/pom.xml ./modules/trainer/pom.xml
COPY backend/modules/booking/pom.xml ./modules/booking/pom.xml
COPY backend/modules/payment/pom.xml ./modules/payment/pom.xml
COPY backend/modules/notification/pom.xml ./modules/notification/pom.xml
COPY backend/modules/analytics/pom.xml ./modules/analytics/pom.xml
COPY backend/modules/crm/pom.xml ./modules/crm/pom.xml

RUN apk add --no-cache maven && mvn dependency:go-offline -B

# Copy source and build
COPY backend/ ./
RUN mvn package -DskipTests -B

# ── Stage 2: Runtime ─────────────────────────────────────────
FROM eclipse-temurin:25-jre-alpine AS runtime
WORKDIR /app

RUN addgroup -S gymflow && adduser -S gymflow -G gymflow
USER gymflow

COPY --from=build /app/apps/api/target/gymflow-api-*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", \
  "-XX:+UseZGC", \
  "-XX:MaxRAMPercentage=75.0", \
  "-jar", "app.jar"]
```

### 5.2 Frontend Dockerfile

```dockerfile
# infra/docker/frontend.Dockerfile
# Multi-stage build for React SPA

# ── Stage 1: Build ───────────────────────────────────────────
FROM node:22-alpine AS build
WORKDIR /app

COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci

COPY frontend/ ./

ARG VITE_API_BASE_URL
ARG VITE_WORKOS_CLIENT_ID
ARG VITE_WORKOS_REDIRECT_URI

RUN npm run build

# ── Stage 2: Serve ───────────────────────────────────────────
FROM nginx:1.27-alpine AS runtime

COPY --from=build /app/dist /usr/share/nginx/html
COPY infra/docker/nginx.conf /etc/nginx/conf.d/default.conf

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]
```

---

## 6. Environment Configuration

### 6.1 Backend Environment Variables

```bash
# infra/env/backend.env.example
# ── Database ─────────────────────────────────────────────────
DB_HOST=localhost
DB_PORT=5432
DB_NAME=gymflow
DB_USERNAME=gymflow
DB_PASSWORD=gymflow_local

# ── Redis ────────────────────────────────────────────────────
REDIS_HOST=localhost
REDIS_PORT=6379

# ── Kafka ────────────────────────────────────────────────────
KAFKA_BOOTSTRAP_SERVERS=localhost:9092

# ── MinIO (S3) ───────────────────────────────────────────────
MINIO_ENDPOINT=http://localhost:9000
MINIO_ACCESS_KEY=minioadmin
MINIO_SECRET_KEY=minioadmin
MINIO_BUCKET=gymflow

# ── Vault ────────────────────────────────────────────────────
VAULT_ADDR=http://localhost:8200
VAULT_TOKEN=gymflow-dev-token

# ── WorkOS (Auth) ───────────────────────────────────────────
WORKOS_CLIENT_ID=
WORKOS_API_KEY=
WORKOS_REDIRECT_URI=http://localhost:5173/callback

# ── External Services (leave empty for local dev) ───────────
RAZORPAY_KEY_ID=
RAZORPAY_KEY_SECRET=
SENDGRID_API_KEY=
MSG91_AUTH_KEY=
```

### 6.2 Frontend Environment Variables

```bash
# infra/env/frontend.env.example
VITE_API_BASE_URL=http://localhost:8080/api/v1
VITE_WORKOS_CLIENT_ID=
VITE_WORKOS_REDIRECT_URI=http://localhost:5173/callback
VITE_POSTHOG_KEY=
VITE_POSTHOG_HOST=
```

---

## 7. Initial Database Schema (Flyway Migrations)

These are the baseline migrations that run on first startup. They cover foundation tables only — feature-specific tables are added in later sprints.

### V001: Extensions

```sql
-- V001__create_extensions.sql
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pgcrypto";
CREATE EXTENSION IF NOT EXISTS "pg_trgm";
```

### V002: Organizations

```sql
-- V002__create_organizations_table.sql
CREATE TABLE organizations (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name            VARCHAR(255) NOT NULL,
    slug            VARCHAR(100) NOT NULL UNIQUE,
    type            VARCHAR(50) NOT NULL DEFAULT 'SINGLE_GYM',
        -- SINGLE_GYM, MULTI_LOCATION, FRANCHISE
    status          VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    gst_number      VARCHAR(20),
    pan_number      VARCHAR(15),
    address_line1   VARCHAR(255),
    address_line2   VARCHAR(255),
    city            VARCHAR(100),
    state           VARCHAR(100),
    country         VARCHAR(3) NOT NULL DEFAULT 'IND',
    postal_code     VARCHAR(15),
    phone           VARCHAR(20),
    email           VARCHAR(255),
    website         VARCHAR(255),
    logo_url        VARCHAR(512),
    metadata        JSONB DEFAULT '{}',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_organizations_slug ON organizations(slug);
CREATE INDEX idx_organizations_status ON organizations(status);
```

### V003: Gyms

```sql
-- V003__create_gyms_table.sql
CREATE TABLE gyms (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    organization_id UUID NOT NULL REFERENCES organizations(id),
    name            VARCHAR(255) NOT NULL,
    slug            VARCHAR(100) NOT NULL,
    status          VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    timezone        VARCHAR(50) NOT NULL DEFAULT 'Asia/Kolkata',
    currency        VARCHAR(3) NOT NULL DEFAULT 'INR',
    address_line1   VARCHAR(255),
    address_line2   VARCHAR(255),
    city            VARCHAR(100),
    state           VARCHAR(100),
    country         VARCHAR(3) NOT NULL DEFAULT 'IND',
    postal_code     VARCHAR(15),
    phone           VARCHAR(20),
    email           VARCHAR(255),
    capacity        INT,
    opening_time    TIME,
    closing_time    TIME,
    settings        JSONB DEFAULT '{}',
    metadata        JSONB DEFAULT '{}',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    UNIQUE (organization_id, slug)
);

CREATE INDEX idx_gyms_organization_id ON gyms(organization_id);
CREATE INDEX idx_gyms_status ON gyms(status);

-- RLS
ALTER TABLE gyms ENABLE ROW LEVEL SECURITY;
ALTER TABLE gyms FORCE ROW LEVEL SECURITY;

CREATE POLICY gym_tenant_isolation ON gyms
    USING (organization_id = ANY (
        string_to_array(current_setting('app.allowed_organization_ids', TRUE), ',')::UUID[]
    ));
```

### V004: User Accounts

```sql
-- V004__create_user_accounts_table.sql
CREATE TABLE user_accounts (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    external_id     VARCHAR(255) UNIQUE,       -- WorkOS user ID
    email           VARCHAR(255) NOT NULL UNIQUE,
    phone           VARCHAR(20),
    first_name      VARCHAR(100) NOT NULL,
    last_name       VARCHAR(100),
    avatar_url      VARCHAR(512),
    status          VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    email_verified  BOOLEAN NOT NULL DEFAULT FALSE,
    phone_verified  BOOLEAN NOT NULL DEFAULT FALSE,
    last_login_at   TIMESTAMPTZ,
    metadata        JSONB DEFAULT '{}',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_user_accounts_email ON user_accounts(email);
CREATE INDEX idx_user_accounts_external_id ON user_accounts(external_id);
CREATE INDEX idx_user_accounts_phone ON user_accounts(phone);
```

### V005: Role Assignments

```sql
-- V005__create_role_assignments_table.sql
CREATE TABLE role_assignments (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_account_id UUID NOT NULL REFERENCES user_accounts(id),
    role            VARCHAR(50) NOT NULL,
        -- SUPER_ADMIN, GYM_OWNER, MANAGER, TRAINER, FRONT_DESK, MEMBER
    organization_id UUID REFERENCES organizations(id),
    gym_id          UUID REFERENCES gyms(id),
    assigned_by     UUID REFERENCES user_accounts(id),
    assigned_at     TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    revoked_at      TIMESTAMPTZ,

    -- A user cannot hold the same role at the same scope twice
    UNIQUE (user_account_id, role, organization_id, gym_id)
);

CREATE INDEX idx_role_assignments_user ON role_assignments(user_account_id);
CREATE INDEX idx_role_assignments_org ON role_assignments(organization_id);
CREATE INDEX idx_role_assignments_gym ON role_assignments(gym_id);

-- RLS
ALTER TABLE role_assignments ENABLE ROW LEVEL SECURITY;
ALTER TABLE role_assignments FORCE ROW LEVEL SECURITY;

CREATE POLICY role_tenant_isolation ON role_assignments
    USING (
        organization_id IS NULL  -- SUPER_ADMIN has no org scope
        OR organization_id = ANY (
            string_to_array(current_setting('app.allowed_organization_ids', TRUE), ',')::UUID[]
        )
    );
```

### V006: Members

```sql
-- V006__create_members_table.sql
CREATE TABLE members (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    organization_id UUID NOT NULL REFERENCES organizations(id),
    gym_id          UUID NOT NULL REFERENCES gyms(id),
    user_account_id UUID REFERENCES user_accounts(id),
    member_code     VARCHAR(30) NOT NULL,           -- Human-readable code (e.g., GYM-0001)
    first_name      VARCHAR(100) NOT NULL,
    last_name       VARCHAR(100),
    email           VARCHAR(255),
    phone           VARCHAR(20) NOT NULL,
    date_of_birth   DATE,
    gender          VARCHAR(20),
    emergency_contact_name  VARCHAR(200),
    emergency_contact_phone VARCHAR(20),
    address_line1   VARCHAR(255),
    address_line2   VARCHAR(255),
    city            VARCHAR(100),
    state           VARCHAR(100),
    postal_code     VARCHAR(15),
    photo_url       VARCHAR(512),
    status          VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
        -- ACTIVE, INACTIVE, EXPIRED, FROZEN, BLACKLISTED
    joined_at       TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    notes           TEXT,
    tags            TEXT[],
    metadata        JSONB DEFAULT '{}',
    search_vector   TSVECTOR,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),

    UNIQUE (gym_id, member_code)
);

CREATE INDEX idx_members_organization_id ON members(organization_id);
CREATE INDEX idx_members_gym_id ON members(gym_id);
CREATE INDEX idx_members_user_account_id ON members(user_account_id);
CREATE INDEX idx_members_phone ON members(phone);
CREATE INDEX idx_members_email ON members(email);
CREATE INDEX idx_members_status ON members(status);
CREATE INDEX idx_members_search_vector ON members USING GIN(search_vector);
CREATE INDEX idx_members_name_trgm ON members USING GIN ((first_name || ' ' || COALESCE(last_name, '')) gin_trgm_ops);

-- Auto-update search vector
CREATE OR REPLACE FUNCTION members_search_vector_trigger() RETURNS trigger AS $$
BEGIN
    NEW.search_vector :=
        setweight(to_tsvector('english', COALESCE(NEW.first_name, '')), 'A') ||
        setweight(to_tsvector('english', COALESCE(NEW.last_name, '')), 'A') ||
        setweight(to_tsvector('english', COALESCE(NEW.email, '')), 'B') ||
        setweight(to_tsvector('english', COALESCE(NEW.phone, '')), 'B') ||
        setweight(to_tsvector('english', COALESCE(NEW.member_code, '')), 'A');
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_members_search_vector
    BEFORE INSERT OR UPDATE ON members
    FOR EACH ROW EXECUTE FUNCTION members_search_vector_trigger();

-- RLS
ALTER TABLE members ENABLE ROW LEVEL SECURITY;
ALTER TABLE members FORCE ROW LEVEL SECURITY;

CREATE POLICY member_tenant_isolation ON members
    USING (gym_id = ANY (
        string_to_array(current_setting('app.allowed_gym_ids', TRUE), ',')::UUID[]
    ));
```

### V007: Membership Plans

```sql
-- V007__create_membership_plans_table.sql
CREATE TABLE membership_plans (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    organization_id UUID NOT NULL REFERENCES organizations(id),
    gym_id          UUID NOT NULL REFERENCES gyms(id),
    name            VARCHAR(255) NOT NULL,
    description     TEXT,
    duration_days   INT NOT NULL,
    price           DECIMAL(12,2) NOT NULL,
    currency        VARCHAR(3) NOT NULL DEFAULT 'INR',
    gst_rate        DECIMAL(5,2) NOT NULL DEFAULT 18.00,
    max_freezes     INT DEFAULT 0,
    freeze_max_days INT DEFAULT 0,
    includes_pt     BOOLEAN DEFAULT FALSE,
    pt_sessions     INT DEFAULT 0,
    status          VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
        -- ACTIVE, ARCHIVED
    sort_order      INT DEFAULT 0,
    metadata        JSONB DEFAULT '{}',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_membership_plans_gym_id ON membership_plans(gym_id);
CREATE INDEX idx_membership_plans_status ON membership_plans(status);

-- RLS
ALTER TABLE membership_plans ENABLE ROW LEVEL SECURITY;
ALTER TABLE membership_plans FORCE ROW LEVEL SECURITY;

CREATE POLICY plan_tenant_isolation ON membership_plans
    USING (gym_id = ANY (
        string_to_array(current_setting('app.allowed_gym_ids', TRUE), ',')::UUID[]
    ));
```

### V008: Audit Logs

```sql
-- V008__create_audit_logs_table.sql
CREATE TABLE audit_logs (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    organization_id UUID NOT NULL REFERENCES organizations(id),
    gym_id          UUID REFERENCES gyms(id),
    user_account_id UUID REFERENCES user_accounts(id),
    action          VARCHAR(100) NOT NULL,
        -- e.g., member.created, payment.captured, role.assigned
    entity_type     VARCHAR(100) NOT NULL,
    entity_id       UUID NOT NULL,
    changes         JSONB,                         -- { field: { old, new } }
    ip_address      INET,
    user_agent      VARCHAR(500),
    occurred_at     TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- Append-only: no UPDATE or DELETE policies
-- Partitioned by month for performance (optional, add later)
CREATE INDEX idx_audit_logs_entity ON audit_logs(entity_type, entity_id);
CREATE INDEX idx_audit_logs_user ON audit_logs(user_account_id);
CREATE INDEX idx_audit_logs_action ON audit_logs(action);
CREATE INDEX idx_audit_logs_occurred_at ON audit_logs(occurred_at);
CREATE INDEX idx_audit_logs_org ON audit_logs(organization_id);

-- RLS
ALTER TABLE audit_logs ENABLE ROW LEVEL SECURITY;
ALTER TABLE audit_logs FORCE ROW LEVEL SECURITY;

CREATE POLICY audit_tenant_isolation ON audit_logs
    USING (organization_id = ANY (
        string_to_array(current_setting('app.allowed_organization_ids', TRUE), ',')::UUID[]
    ));
```

### V009: Outbox Events

```sql
-- V009__create_outbox_events_table.sql
CREATE TABLE outbox_events (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    aggregate_type  VARCHAR(100) NOT NULL,         -- e.g., payment, notification
    aggregate_id    UUID NOT NULL,
    event_type      VARCHAR(100) NOT NULL,         -- e.g., payment.captured
    payload         JSONB NOT NULL,
    status          VARCHAR(30) NOT NULL DEFAULT 'PENDING',
        -- PENDING, PUBLISHED, FAILED
    retry_count     INT DEFAULT 0,
    max_retries     INT DEFAULT 5,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    published_at    TIMESTAMPTZ,
    next_retry_at   TIMESTAMPTZ
);

CREATE INDEX idx_outbox_events_status ON outbox_events(status, next_retry_at);
CREATE INDEX idx_outbox_events_aggregate ON outbox_events(aggregate_type, aggregate_id);
```

### V010: Idempotency Keys

```sql
-- V010__create_idempotency_keys_table.sql
CREATE TABLE idempotency_keys (
    key             VARCHAR(255) NOT NULL,
    gym_id          UUID NOT NULL REFERENCES gyms(id),
    request_hash    VARCHAR(64) NOT NULL,
    response_body   JSONB,
    status_code     INT,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    expires_at      TIMESTAMPTZ NOT NULL DEFAULT (NOW() + INTERVAL '24 hours'),

    PRIMARY KEY (key, gym_id)
);

CREATE INDEX idx_idempotency_keys_expires ON idempotency_keys(expires_at);
```

---

## 8. OpenAPI Contract

The OpenAPI spec is the source of truth for all API endpoints. It lives in `contracts/openapi/gymflow-v1.yaml` and is checked on every PR for breaking changes.

**Initial scope (Sprint 1-2):**

```yaml
paths:
  # Health
  /api/v1/health                    GET

  # Auth
  /api/v1/auth/session              GET     (current user + roles)

  # Organizations
  /api/v1/organizations             GET, POST
  /api/v1/organizations/{id}        GET, PUT

  # Gyms
  /api/v1/gyms                      GET, POST
  /api/v1/gyms/{id}                 GET, PUT
  /api/v1/gyms/{id}/settings        GET, PUT

  # Members (Sprint 3-4, but define contracts in Sprint 1-2)
  /api/v1/members                   GET, POST
  /api/v1/members/{id}              GET, PUT, DELETE
  /api/v1/members/search            GET
  /api/v1/members/import            POST

  # Membership Plans
  /api/v1/membership-plans          GET, POST
  /api/v1/membership-plans/{id}     GET, PUT
```

**Conventions (from product plan):**

- Noun-based URLs: `/api/v1/{resource}`
- Cursor-based pagination: `?cursor=xxx&limit=20`
- Error format: RFC 7807 `application/problem+json`
- Timestamps: ISO 8601 with timezone
- IDs: UUID v4
- Idempotency: `Idempotency-Key` header on mutations

---

## 9. CI Pipeline (GitHub Actions)

### 9.1 Backend CI

```yaml
# .github/workflows/ci-backend.yml
name: Backend CI

on:
  pull_request:
    paths:
      - 'backend/**'
      - '.github/workflows/ci-backend.yml'
  push:
    branches: [main]
    paths:
      - 'backend/**'

jobs:
  build-and-test:
    runs-on: ubuntu-latest
    services:
      postgres:
        image: postgres:16-alpine
        env:
          POSTGRES_DB: gymflow_test
          POSTGRES_USER: gymflow
          POSTGRES_PASSWORD: test
        ports:
          - 5432:5432
        options: >-
          --health-cmd "pg_isready -U gymflow"
          --health-interval 10s
          --health-timeout 5s
          --health-retries 5

    steps:
      - uses: actions/checkout@v4

      - name: Set up JDK 25
        uses: actions/setup-java@v4
        with:
          java-version: '25'
          distribution: 'temurin'
          cache: maven

      - name: Build & Test
        working-directory: backend
        run: |
          mvn verify -B
        env:
          SPRING_PROFILES_ACTIVE: test

      - name: Upload test results
        if: always()
        uses: actions/upload-artifact@v4
        with:
          name: test-results
          path: backend/**/target/surefire-reports/

  docker-build:
    runs-on: ubuntu-latest
    needs: build-and-test
    if: github.ref == 'refs/heads/main'
    steps:
      - uses: actions/checkout@v4

      - name: Build Docker image
        run: |
          docker build -f infra/docker/backend.Dockerfile -t gymflow-api:${{ github.sha }} .
```

### 9.2 Frontend CI

```yaml
# .github/workflows/ci-frontend.yml
name: Frontend CI

on:
  pull_request:
    paths:
      - 'frontend/**'
      - '.github/workflows/ci-frontend.yml'
  push:
    branches: [main]
    paths:
      - 'frontend/**'

jobs:
  build-and-test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4

      - name: Set up Node 22
        uses: actions/setup-node@v4
        with:
          node-version: '22'
          cache: npm
          cache-dependency-path: frontend/package-lock.json

      - name: Install dependencies
        working-directory: frontend
        run: npm ci

      - name: Lint
        working-directory: frontend
        run: npm run lint

      - name: Type check
        working-directory: frontend
        run: npm run type-check

      - name: Test
        working-directory: frontend
        run: npm run test

      - name: Build
        working-directory: frontend
        run: npm run build
```

### 9.3 Contract CI

```yaml
# .github/workflows/ci-contracts.yml
name: Contract CI

on:
  pull_request:
    paths:
      - 'contracts/**'
      - '.github/workflows/ci-contracts.yml'

jobs:
  lint:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4

      - name: Lint OpenAPI spec
        uses: stoplightio/spectral-action@latest
        with:
          file_glob: contracts/openapi/*.yaml
```

---

## 10. .gitignore

```gitignore
# ── Java / Maven ─────────────────────────────────────────────
backend/**/target/
*.class
*.jar
*.war
*.log
.mvn/wrapper/maven-wrapper.jar

# ── Node / Frontend ──────────────────────────────────────────
frontend/node_modules/
frontend/dist/
frontend/.vite/
*.tsbuildinfo

# ── Environment / Secrets ────────────────────────────────────
.env
.env.local
.env.*.local
!*.env.example

# ── IDE ──────────────────────────────────────────────────────
.idea/
*.iml
.vscode/
*.swp
*.swo

# ── OS ───────────────────────────────────────────────────────
.DS_Store
Thumbs.db

# ── Docker ───────────────────────────────────────────────────
infra/compose/postgres_data/
infra/compose/redis_data/
infra/compose/kafka_data/
infra/compose/minio_data/
```

---

## 11. Developer Quickstart

### Prerequisites

| Tool         | Version | Purpose                          |
| ------------ | ------- | -------------------------------- |
| Docker       | 24+     | Infrastructure services          |
| Java JDK     | 25      | Backend                          |
| Maven        | 3.9+    | Backend build (or use `./mvnw`)  |
| Node.js      | 22 LTS  | Frontend                         |
| npm           | 10+    | Frontend package manager         |
| Git          | 2.40+   | Source control                   |

### First-Time Setup

```bash
# 1. Clone the repo
git clone <repo-url> gymflow
cd gymflow

# 2. Start infrastructure
docker compose -f infra/compose/docker-compose.yml up -d

# 3. Wait for health checks to pass (about 30 seconds)
docker compose -f infra/compose/docker-compose.yml ps

# 4. Start backend (runs Flyway migrations automatically)
cd backend
./mvnw spring-boot:run -pl apps/api -Dspring-boot.run.profiles=local

# 5. In a separate terminal, start frontend
cd frontend
npm install
npm run dev

# 6. Open browser
# Frontend:  http://localhost:5173
# Swagger:   http://localhost:8080/api/swagger-ui
# Kafka UI:  http://localhost:8090   (if --profile tools used)
# MinIO:     http://localhost:9001
# Mailpit:   http://localhost:8025   (if --profile tools used)
```

---

## 12. Execution Milestones (Sprint 0)

Sprint 0 is the pre-Sprint 1 engineering setup. All items below should be complete before feature development begins.

| #  | Milestone                                          | Estimated Time | Depends On |
| -- | -------------------------------------------------- | -------------- | ---------- |
| 1  | Create monorepo folder structure                   | 1 hour         | —          |
| 2  | Initialize backend Maven multi-module project      | 2–3 hours      | 1          |
| 3  | Initialize frontend Vite + React + TypeScript      | 1–2 hours      | 1          |
| 4  | Set up Docker Compose (all 5 core services)        | 1–2 hours      | 1          |
| 5  | Connect backend to PostgreSQL + run Flyway          | 1 hour         | 2, 4       |
| 6  | Write baseline Flyway migrations (V001–V010)       | 3–4 hours      | 5          |
| 7  | Implement base entities + tenancy + RLS filter      | 2–3 hours      | 6          |
| 8  | Add health endpoint + Swagger UI                   | 1 hour         | 5          |
| 9  | Create `gym` module (Org + Gym CRUD)               | 3–4 hours      | 7          |
| 10 | Create `identity` module (UserAccount + Roles)     | 3–4 hours      | 7          |
| 11 | Create `member` module (placeholder CRUD)          | 2–3 hours      | 7          |
| 12 | Set up frontend app shell + TanStack Router        | 2–3 hours      | 3          |
| 13 | Set up shadcn/ui + Tailwind + base layout          | 1–2 hours      | 12         |
| 14 | Create OpenAPI contract YAML (initial endpoints)    | 2–3 hours      | 8          |
| 15 | Set up Vitest + one frontend test                  | 1 hour         | 12         |
| 16 | Set up Testcontainers + one backend integration test| 1–2 hours     | 5          |
| 17 | Create .gitignore, .editorconfig, README            | 30 min         | 1          |
| 18 | Set up GitHub Actions CI (backend + frontend)       | 1–2 hours      | 2, 3       |
| 19 | Create Dockerfiles (backend + frontend)             | 1 hour         | 2, 3       |
| 20 | End-to-end verification (compose up → backend → frontend → API call) | 1 hour | All |

**Total estimated time: 4–6 working days for a solo developer.**

---

## 13. Design Decision Log

| #  | Decision                             | Choice Made                              | Rationale                                                |
| -- | ------------------------------------ | ---------------------------------------- | -------------------------------------------------------- |
| 1  | Repo structure                       | Monorepo                                 | Solo developer, shared contracts, simpler CI              |
| 2  | Backend architecture                 | Modular monolith (Maven multi-module)    | Solo dev, clean extraction path to microservices later    |
| 3  | Module communication                 | Spring Events (internal), Kafka (external)| Loose coupling, durable events for payments/notifications |
| 4  | Local dev model                      | Infra in Docker, apps on host            | Fast reload, easy debugging, infra parity with prod       |
| 5  | Database migrations                  | Flyway (SQL-first)                       | Full control over PostgreSQL-specific features (RLS, tsvector) |
| 6  | Multi-tenancy                        | PostgreSQL RLS                           | Database-enforced isolation, no ORM filter leaks          |
| 7  | API style                            | REST + OpenAPI 3.1 (contract-first)      | Universal compatibility, strong tooling                   |
| 8  | Frontend state                       | TanStack Query (server) + Zustand (client)| Separation of concerns, minimal boilerplate             |
| 9  | UI component library                 | shadcn/ui (copy-paste)                   | Full ownership, accessible, no runtime CSS-in-JS          |
| 10 | Routing                              | TanStack Router (file-based)             | Type-safe, code splitting, search params                  |
| 11 | Java version                         | 25                                       | Virtual threads, records, pattern matching, stable value classes |
| 12 | Container runtime for infra          | Docker Compose (local)                   | Standard, simple, matches prod service topology           |
| 13 | Placeholder modules                  | `package-info.java` only                 | Reserve namespace, add feature code when sprint arrives   |
| 14 | Initial feature modules              | gym, identity, member                    | Minimum viable for Sprint 1-2 deliverables                |
| 15 | Kafka from Day 1 for payments/notifs | Yes                                      | External webhooks need durable processing + DLQ           |
| 16 | Spring Boot version                  | 4.0.x (Spring Framework 7, Hibernate 7) | Latest GA, long-term support, `spring-boot-starter-webmvc` replaces `spring-boot-starter-web` |
| 17 | JSON column mapping (Hibernate 7)    | `@JdbcTypeCode(SqlTypes.JSON)` + `@Column(columnDefinition = "jsonb")` | Replaces deprecated `@Type(JsonType.class)` from Hibernate 6. No hypersistence-utils dependency needed |
| 18 | RFC 7807 error responses             | Spring's built-in `ProblemDetail`        | Spring Boot 4.x has native RFC 7807 support via `spring.mvc.problemdetails.enabled=true`. No custom DTO needed |

---

## 14. What This Plan Does NOT Cover

These items are deferred to later sprints or separate planning documents:

- WorkOS OAuth2/OIDC detailed integration (Sprint 1 task)
- Razorpay integration and webhook handling (Sprint 5-6)
- Kubernetes / AKS / Terraform setup (Sprint 1-2, separate infra plan)
- Production deployment pipeline (after dev environment is stable)
- PWA / service worker configuration (Sprint 9-10)
- WebSocket / STOMP real-time setup (Sprint 9-10)
- Microservice extraction strategy (Phase 2+)
- Load testing / k6 configuration (Phase 1b)
- Security scanning / OWASP ZAP (Phase 1b)

---

**Next step:** Execute Milestone 1 — create the monorepo folder structure and begin scaffolding.
