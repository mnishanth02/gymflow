---
goal: Track implemented GymFlow backend features and supporting implementation work
version: 1.0
date_created: 2026-04-12
last_updated: 2026-04-12
owner: GymFlow engineering
tags: [feature, process, tracking, backend, frontend]
---

# Introduction

This root-level `PROGRESS.md` file is the single implementation tracker for work that materially changes GymFlow product behavior or delivery capability. Record only implementation-relevant work. Exclude routine chat guidance, editor settings, hook maintenance, and incidental IDE metadata.

## 1. Requirements & Constraints

- **REQ-001**: Track product-facing or platform-enabling implementation work already present in the workspace.
- **REQ-002**: Include backend code, API contracts, schema changes, reusable seed data, and validation docs that directly support implemented behavior.
- **CON-001**: Exclude conversational history, transient debugging steps, `.idea/**`, `.vscode/**`, and `.github/hooks/**` housekeeping.
- **GUD-001**: Group work into durable implementation slices instead of micro-commits.
- **GUD-002**: Update `PROGRESS.md` whenever implementation-relevant files change before ending an agent session.
- **PAT-001**: Prefer one entry per delivered capability or enabling cross-cutting foundation.

## 2. Implementation Steps

### Implementation Phase 1

- **GOAL-001**: Establish the member management foundation in the backend.

| Task | Description | Completed | Date |
| ---- | ----------- | --------- | ---- |
| TASK-001 | Register `backend/modules/member` in `backend/pom.xml` and wire it into `backend/apps/api/pom.xml` for API composition. | ✅ | 2026-04-12 |
| TASK-002 | Add Flyway migration `backend/apps/api/src/main/resources/db/migration/V009__create_members.sql` to create the `members` table and indexes. | ✅ | 2026-04-12 |
| TASK-003 | Implement `POST /api/v1/members`, `GET /api/v1/members`, and `GET /api/v1/members/{memberId}` with validation, lookup, and response mapping. | ✅ | 2026-04-12 |
| TASK-004 | Add member module unit tests for controller and service behaviors under `backend/modules/member/src/test/...`. | ✅ | 2026-04-12 |

### Implementation Phase 2

- **GOAL-002**: Add cross-cutting support required by member flows.

| Task | Description | Completed | Date |
| ---- | ----------- | --------- | ---- |
| TASK-005 | Add audit logging primitives in `backend/libs/common/src/main/java/in/gymflow/common/audit/**`: `AuditEntry`, `AuditLog`, `AuditLogRepository`, and `AuditLogService`. | ✅ | 2026-04-12 |
| TASK-006 | Add `backend/libs/tenancy/src/main/java/in/gymflow/tenancy/RequiredOrganizationScopeResolver.java` to enforce organization-scoped request handling. | ✅ | 2026-04-12 |
| TASK-007 | Publish member registration domain events from the member creation workflow. | ✅ | 2026-04-12 |

### Implementation Phase 3

- **GOAL-003**: Align contracts and validation tooling with the current backend implementation.

| Task | Description | Completed | Date |
| ---- | ----------- | --------- | ---- |
| TASK-008 | Extend `contracts/openapi/gymflow-v1.yaml` with member endpoints and schemas. | ✅ | 2026-04-12 |
| TASK-009 | Add reusable seed data in `infra/seed/backend-validation-seed.sql` for organizations and gyms. | ✅ | 2026-04-12 |
| TASK-010 | Update `docs/general/backend-build-run-validate-guide.md` for the multi-module run command and reusable seed usage. | ✅ | 2026-04-12 |

### Implementation Phase 4

- **GOAL-004**: Apply the safest currently-supported authorization hardening to member APIs.

| Task | Description | Completed | Date |
| ---- | ----------- | --------- | ---- |
| TASK-011 | Enforce organization-scoped operator-role checks on member APIs using existing `role_assignments` data; trainer-assigned and member-self RBAC remain pending richer authorization primitives. | ✅ | 2026-04-12 |

## 3. Alternatives

- **ALT-001**: Track every file-level change individually. Rejected because it creates noise from IDE/config churn and obscures product progress.
- **ALT-002**: Use only git history as the tracker. Rejected because implementation intent is harder to scan than grouped capability entries.

## 4. Dependencies

- **DEP-001**: Java 25 and Spring Boot 4.0.5 backend baseline.
- **DEP-002**: PostgreSQL and Flyway for schema evolution and validation seeds.
- **DEP-003**: Existing tenancy and events libraries for organization scoping and domain events.

## 5. Files

- **FILE-001**: `backend/modules/member/**` — member module foundation.
- **FILE-002**: `backend/apps/api/src/main/resources/db/migration/V009__create_members.sql` — member schema.
- **FILE-003**: `backend/libs/common/src/main/java/in/gymflow/common/audit/**` — audit foundation.
- **FILE-004**: `backend/libs/tenancy/src/main/java/in/gymflow/tenancy/RequiredOrganizationScopeResolver.java` — required organization scope resolution.
- **FILE-005**: `contracts/openapi/gymflow-v1.yaml` — member API contract.
- **FILE-006**: `infra/seed/backend-validation-seed.sql` — reusable validation seed data.
- **FILE-007**: `docs/general/backend-build-run-validate-guide.md` — backend operator validation guide.
- **FILE-008**: `backend/pom.xml` and `backend/apps/api/pom.xml` — module composition updates.
- **FILE-009**: `backend/modules/member/src/main/java/in/gymflow/modules/member/api/MemberAuthorization.java` — organization-scoped member endpoint RBAC hooks.
- **FILE-010**: `backend/modules/member/src/test/java/in/gymflow/modules/member/api/MemberAuthorizationTests.java` — member authorization coverage.

## 6. Testing

- **TEST-001**: Controller request/response tests in `backend/modules/member/src/test/java/in/gymflow/modules/member/api/MemberControllerTests.java`.
- **TEST-002**: Service behavior tests in `backend/modules/member/src/test/java/in/gymflow/modules/member/application/CreateMemberServiceTests.java`.
- **TEST-003**: Maven verify flow for the multi-module backend once Docker and Testcontainers are available.
- **TEST-004**: Member authorization and security annotation tests in `backend/modules/member/src/test/java/in/gymflow/modules/member/api/MemberAuthorizationTests.java` and `MemberControllerSecurityAnnotationsTests.java`.

## 7. Risks & Assumptions

- **RISK-001**: Tracking still depends on humans or agents grouping work into implementation slices; borderline docs/config changes may need policy tuning.
- **RISK-002**: The member module currently establishes a foundation only; wider lifecycle workflows beyond create/list/get are not yet tracked as implemented.
- **RISK-003**: Member APIs can now enforce only organization-scoped operator roles from `role_assignments`; gym-scoped trainer/member-self authorization still needs explicit scope linkage before release-complete RBAC exists.
- **ASSUMPTION-001**: Build and validation doc changes are implementation-relevant when they directly enable current backend flows.
- **ASSUMPTION-002**: IDE-local changes such as `.idea/**` and `.vscode/**` are not part of product implementation tracking.

## 8. Related Specifications / Further Reading

- `docs/architecture.md`
- `docs/product-plan.md`
- `docs/requirements.md`
- `contracts/openapi/gymflow-v1.yaml`
