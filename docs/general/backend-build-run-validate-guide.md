# Backend Build, Run, and Validation Guide

Generated: 2026-04-12

## Purpose

Use this guide whenever you want to manually validate the current backend foundation.

It covers:

- starting local infrastructure
- selecting the correct JDK
- building the backend
- running a one-command Flyway migration smoke check
- running the backend locally
- validating health and Swagger
- seeding sample data
- testing the current gym API
- shutting everything down cleanly

## Current Scope

This guide validates the backend work currently implemented in the repository, including:

- Maven multi-module backend build
- Testcontainers-backed Flyway migration smoke for `apps/api`
- Spring Boot startup
- Flyway migrations
- PostgreSQL connectivity
- `modules/gym` layered flow
- tenant header extraction
- tenant-aware gym listing

## Prerequisites

Make sure these are installed:

- Docker Desktop
- PowerShell
- JDK 25

Current JDK path used by this repo:

```text
C:\Program Files\Eclipse Adoptium\jdk-25.0.2.10-hotspot
```

## 1. Start Infrastructure

From the repository root:

```powershell
docker compose -f infra/compose/docker-compose.yml up -d
```

This starts:

- PostgreSQL
- Kafka
- MinIO
- MinIO bucket bootstrap for `gymflow-local`

Optional check:

```powershell
docker compose -f infra/compose/docker-compose.yml ps
```

Expected result:

- containers should be running
- PostgreSQL should become healthy
- MinIO should be running
- `minio-init` should complete successfully once the bucket exists

## 2. Set JDK 25 for the Session

In PowerShell:

```powershell
$env:JAVA_HOME="C:\Program Files\Eclipse Adoptium\jdk-25.0.2.10-hotspot"
$env:Path="$env:JAVA_HOME\bin;" + $env:Path
java -version
```

Expected result:

- Java version should show `25.0.2`

## 3. Build and Run Backend Verification

From `backend/`:

```powershell
./mvnw.cmd verify
```

What this validates:

- all backend Maven modules compile
- tests run successfully
- the API jar is packaged successfully

Expected result:

```text
BUILD SUCCESS
```

If this fails, stop and fix the build before trying to run the app manually.

## 4. Run the Backend Application

From `backend/`:

```powershell
./mvnw.cmd -pl apps/api -am spring-boot:run
```

Local startup notes:

- the default `local` profile now provides safe development defaults for:
  - `gymflow.security.authentication-enabled=false`
  - `gymflow.member.qr.signing-secret`
- if you want to override them, use the values documented in `infra/env/backend.env.example`
- if you launch from an IDE or a tool that supports env files, you can also point it at the repository-root `.env`

Expected result:

- Spring Boot starts successfully
- Flyway migrations run automatically
- backend listens on port `8080`

Why this command matters:

- `-pl apps/api` selects the API application module
- `-am` also builds required local modules such as `libs/*` and `modules/*`
- without `-am`, Maven tries to resolve those sibling artifacts from the local Maven cache and fails with `Could not find artifact in.gymflow:...:0.0.1-SNAPSHOT`

Base URL:

```text
http://localhost:8080
```

## 5. Validate Basic Endpoints

Open these URLs in the browser:

- `http://localhost:8080/actuator/health`
- `http://localhost:8080/swagger-ui.html`

Expected result:

- health endpoint returns `UP`
- Swagger UI loads successfully

## 6. Seed Sample Data Manually

Right now, the backend has a `GET /api/v1/gyms` endpoint, but no create endpoint yet.

So for manual validation, insert sample rows directly into PostgreSQL.

Reusable seed file:

```text
infra/seed/backend-validation-seed.sql
```

Open a PostgreSQL shell:

```powershell
docker compose -f infra/compose/docker-compose.yml exec postgres psql -U gymflow -d gymflow
```

Run this SQL:

```sql
INSERT INTO organizations (id, slug, legal_name)
VALUES ('11111111-1111-1111-1111-111111111111', 'fitlife', 'FitLife India Pvt Ltd');

INSERT INTO gyms (id, organization_id, slug, name, city, timezone)
VALUES
('22222222-2222-2222-2222-222222222221', '11111111-1111-1111-1111-111111111111', 'koramangala', 'FitLife Koramangala', 'Bengaluru', 'Asia/Kolkata'),
('22222222-2222-2222-2222-222222222222', '11111111-1111-1111-1111-111111111111', 'indiranagar', 'FitLife Indiranagar', 'Bengaluru', 'Asia/Kolkata');
```

Or load the reusable seed file directly:

```powershell
Get-Content infra/seed/backend-validation-seed.sql | docker compose -f infra/compose/docker-compose.yml exec -T postgres psql -U gymflow -d gymflow
```

Exit psql:

```sql
\q
```

## 7. Test the Gyms API

Authentication is currently disabled by default for local development, so no token is needed.

### 7.1 List all gyms

```powershell
Invoke-RestMethod http://localhost:8080/api/v1/gyms
```

Expected result:

- JSON array of gym summaries
- should include both gyms inserted above

### 7.2 List gyms using tenant header

```powershell
Invoke-RestMethod `
  -Uri http://localhost:8080/api/v1/gyms `
  -Headers @{ "X-Organization-Id" = "11111111-1111-1111-1111-111111111111" }
```

Expected result:

- JSON array filtered by `organization_id`
- same two gyms in the sample data above

## 8. What This Manual Validation Proves

If all steps pass, you have confirmed:

- Docker infrastructure is usable locally
- JDK 25 is configured correctly
- backend multi-module build is healthy
- Spring Boot app starts cleanly
- Flyway migrations apply successfully
- PostgreSQL integration works
- `modules/gym` uses proper layering:
  - `api`
  - `application`
  - `infra`
- tenant header extraction is active
- tenant-aware gym listing works

## 9. Common Troubleshooting

### Java version is wrong

Symptom:

- Maven fails with Java version or release errors

Fix:

```powershell
$env:JAVA_HOME="C:\Program Files\Eclipse Adoptium\jdk-25.0.2.10-hotspot"
$env:Path="$env:JAVA_HOME\bin;" + $env:Path
java -version
```

### Docker is not running

Symptom:

- `docker compose` fails
- backend fails to connect to PostgreSQL

Fix:

- start Docker Desktop
- rerun:

```powershell
docker compose -f infra/compose/docker-compose.yml up -d
```

### Missing environment variables for security settings

Symptom:

- startup fails while binding `gymflow.security.authentication-enabled`
- or member QR code generation later fails because a signing secret was not configured for a non-local profile

Fix:

- for normal local development, use the default `local` profile
- for other profiles, set the variables listed in `infra/env/backend.env.example`
- make sure `GYMFLOW_MEMBER_QR_SIGNING_SECRET` is at least 32 characters long

### Port 8080 is already in use

Symptom:

- Spring Boot fails to start

Fix:

- stop the process using port `8080`
- or run the backend with a different port

### Duplicate sample inserts fail

Symptom:

- SQL insert fails with duplicate key or unique constraint error

Fix:

- either delete old sample rows first
- or change the UUIDs/slugs before re-inserting

Example cleanup:

```sql
DELETE FROM gyms WHERE organization_id = '11111111-1111-1111-1111-111111111111';
DELETE FROM organizations WHERE id = '11111111-1111-1111-1111-111111111111';
```

## 10. Shut Everything Down

To stop only the backend app:

- press `Ctrl + C` in the Spring Boot terminal

To stop infrastructure:

```powershell
docker compose -f infra/compose/docker-compose.yml down
```

## 11. One-Command Flyway Migration Smoke Check

Use this command when you want a finite, repeatable check that boots the real API application context against ephemeral PostgreSQL and Kafka containers and verifies the M1.3 Flyway migrations applied successfully.

From `backend/`:

```powershell
./mvnw.cmd -q -pl apps/api -am -Dtest=FlywayMigrationSmokeTests -Dsurefire.failIfNoSpecifiedTests=false test
```

What this command does:

- compiles the API module and required sibling modules
- starts PostgreSQL 17 and Kafka with Testcontainers
- boots a full Spring Boot test context without the lightweight `application-test.yaml` exclusions
- runs Flyway against a fresh PostgreSQL database
- uses session-level Flyway PostgreSQL locks so the `V013` concurrent index migration can complete on a real database
- asserts that migrations `013` through `016` applied and created the expected schema objects

Why this is the preferred smoke check:

- it exits on its own
- it proves the new non-transactional/concurrent Flyway migrations run on real PostgreSQL
- it can be reused in CI or before opening a PR

Expected result:

```text
BUILD SUCCESS
```

If this fails:

- make sure Docker Desktop is running
- make sure JDK 25 is active for the shell
- make sure `spring.flyway.postgresql.transactional-lock=false` is still present if the migration set includes `CREATE INDEX CONCURRENTLY`
- read the failing test output for the exact Flyway migration or container startup failure

## 12. Repeatable Validation Checklist

Use this quick checklist every time:

1. Start Docker infra
2. Set `JAVA_HOME` to JDK 25
3. Run `./mvnw.cmd verify` from `backend/`
4. Run `./mvnw.cmd -q -pl apps/api -am -Dtest=FlywayMigrationSmokeTests -Dsurefire.failIfNoSpecifiedTests=false test`
5. Run `./mvnw.cmd -pl apps/api -am spring-boot:run`
6. Check `/actuator/health`
7. Check Swagger UI
8. Seed sample data if needed
9. Call `GET /api/v1/gyms`
10. Call `GET /api/v1/gyms` with `X-Organization-Id`
11. Stop app and infra cleanly

## 13. Recommended Future Updates To This Guide

Update this file whenever any of the following changes:

- new infrastructure services are required locally
- auth becomes mandatory for local API validation
- new seed scripts are added
- the Flyway/Testcontainers smoke test class or command changes
- a `POST /api/v1/gyms` endpoint is added
- module validation expands beyond `gym`

This file should remain the single repeatable manual validation runbook for the backend.
