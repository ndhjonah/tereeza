# Tereeza

Civic issue reporting and case tracking API for Uganda. Citizens can report infrastructure problems such as burst water pipes, broken roads, or faulty streetlights (anonymously or with an account) and follow resolution progress using a tracking code. Responsible agencies such as NWSC, UEDCL, and UNRA manage only the cases assigned to their domain.

## Tech Stack
- Java 21
- Spring Boot 4.1
- PostgreSQL 18
- Spring Security (JWT via HttpOnly cookies & CSRF protection)

## Core Features
- **Authentication & Roles:** Role-based access for citizens, agency staff, supervisors, technicians, and system administrators.
- **Citizen Reporting:** Anonymous or authenticated issue submission with photo uploads, idempotent submission handling, and automatic deduplication of nearby repeat reports.
- **Public Tracking:** Status lookup using a generated tracking code.
- **Agency Case Management:** Agency-scoped case listing, technician assignment with target dates, progress notes, geofenced case closure with photo verification, reopening, rejection with feedback, and overdue escalation warnings.

## Getting Started

### 1. Database Setup
Create the PostgreSQL user and database:
```bash
psql -U postgres -c "create role tereeza login password 'tereeza'"
psql -U postgres -c "create database tereeza owner tereeza"
```

### 2. Run the API
Start the application from the project root using the `dev` profile (JPA/Hibernate updates the schema automatically and seeds local test accounts):
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

The API runs on `http://localhost:8080`.

### 3. Default Dev Accounts
All seeded local accounts use the password configured in `src/main/resources/application-dev.yml`:
- `admin@tereeza.local`
- `nwsc.admin@tereeza.local`
- `nwsc.supervisor@tereeza.local`
- `nwsc.tech@tereeza.local`
- `uedcl.admin@tereeza.local`
- `unra.admin@tereeza.local`

### 4. Production Environment Variables
When running outside the `dev` profile, configure the following environment variables (secrets must be at least 32 characters):
- `DB_PASSWORD`
- `JWT_SECRET`
- `CODE_PEPPER`

## Testing with Postman
1. Call `GET /api/v1/lookups` first to receive the `XSRF-TOKEN` cookie and fetch valid problem types and districts.
2. Include the `X-XSRF-TOKEN` header matching the `XSRF-TOKEN` cookie on `POST` requests.
3. Submit a report via `POST /api/v1/reports` (multipart/form-data with `report` JSON and optional `photos`) or authenticate via `POST /api/v1/auth/login`.
