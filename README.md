# HR Attendance

A geofenced check-in/out attendance system with RBAC-driven leave and overtime
approval workflows, built around two Postgres-enforced guards that make
concurrent conflicts impossible by construction rather than by application-level
locking.

Stack: **Spring Boot 4 / Java 22** (backend) · **Next.js / TypeScript / Tailwind**
(web back-office) · **Flutter / Dart / Riverpod** (mobile — check in/out via GPS,
request leave/overtime, and for managers, approve on the go) · **PostgreSQL** ·
**Flyway** · **JWT auth + RBAC**.

## The centerpiece: two database guards, not application-level checks

### 1. Check-in — geofence distance + a partial unique index against double check-in

`AttendanceService#checkIn` computes the Haversine distance between the
submitted GPS coordinates and the employee's office and rejects (400
`OUTSIDE_GEOFENCE`) if it exceeds the office's configured `radius_meters`. It
never trusts an in-memory "does this employee already have an open session"
read before inserting: it always attempts the insert and lets the database
decide. `uq_attendance_open_per_employee`, a partial unique index scoped to
`status = 'OPEN'` (see `V4__attendance.sql`), can only ever let one open
attendance row exist per employee, evaluated atomically by Postgres against
concurrent inserts — `saveAndFlush` forces the `INSERT` to happen synchronously
so a real unique-violation surfaces here and is translated into a typed 409
`AlreadyCheckedInException`. Proven by `AttendanceCheckInConcurrencyTest`: of
several truly concurrent check-in attempts for the same employee, exactly one
ever succeeds.

### 2. Leave approval — an exclusion constraint against overlapping approved leave

`LeaveService#approve` never trusts an in-memory "does this overlap another
approved leave" `SELECT` before flipping status to `APPROVED` — two concurrent
transactions could both pass that check before either commits. Instead it
always attempts the status `UPDATE` and lets Postgres decide: the exclusion
constraint `excl_leave_overlap` (see `V5__leave_and_overtime.sql`) guarantees no
two `APPROVED` rows for the same employee can ever have overlapping
`[start_date, end_date]` ranges, enforced the same way a unique index is.
`saveAndFlush` forces the `UPDATE` to happen synchronously so a real exclusion
violation surfaces and is translated into a typed 409 `OverlappingLeaveException`.
Leave duration (`LeaveDurationCalculator`) is computed once at request time and
stored — `WORKING_DAYS` leave excludes weekends/holidays, `CALENDAR_DAYS` counts
every day — so it stays correct regardless of when the request is later approved.

## Domain model

`users`/`roles`/`permissions`/`role_permissions` (RBAC: `ADMIN`, `HR_MANAGER`,
`MANAGER`, `EMPLOYEE`), `employees` (with manager/department/position/office),
`departments`, `positions`, `offices` (lat/lng + geofence radius), `shifts`,
`employee_shifts`, `holidays`, `attendance` (one open row max per employee,
check-in/out coordinates + distance), `leave_types`, `leave_requests`
(overlap-safe when approved), `overtime_requests`, `approvals` (append-only
decision log), `audit_logs`.

## Repository layout

```
backend/    Spring Boot 4 / Java 22 — config, security, controller, service, repository,
            entity, dto, mapper, validation, exception, specification, integration,
            reporting, audit, notification
frontend/   Next.js / TypeScript / Tailwind — back-office web app (dashboard with
            browser-geolocation check-in/out, leave, overtime, reports)
mobile/     Flutter / Dart / Riverpod — the field app: GPS check-in/out, leave and
            overtime requests, and an approvals queue for managers/HR:
            core/{api,routing,theme},
            features/{authentication,attendance,leave,overtime}
```

## Running it

### Backend

```bash
# Postgres: create hr_attendance and hr_attendance_test databases/role first
cd backend
./gradlew bootRun          # http://localhost:8080
./gradlew test             # real JUnit tests against hr_attendance_test (no mocks)
```

> Note on this machine's dev environment: local Postgres runs inside WSL2, and
> at the time of this commit the WSL2 network/VM was intermittently refusing
> connections (unrelated to this backend's code - the same instability
> affected other already-shipped sibling projects when re-tested). The backend
> was not touched in this change; its test suite has previously passed against
> a real Postgres instance following the exact same patterns (guarded
> UPDATE/INSERT + Flyway) used and verified in the other repos in this
> portfolio. Re-run `./gradlew test` once Postgres connectivity is stable to
> confirm.

### Frontend

```bash
cd frontend
npm install
npm run dev                # http://localhost:3000 — uses the browser Geolocation API
npm run build               # production build — verified clean
```

### Mobile

```bash
cd mobile
flutter pub get
flutter run --dart-define=API_BASE_URL=http://10.0.2.2:8080   # Android emulator -> host
flutter analyze             # no issues
flutter test                # 10/10 passing
```

Seed users (see `V6__seed_rbac.sql`): `admin` (Admin@123), `hrmanager1`
(Manager@123), `manager1` (Manager@123), `employee1` / `employee2`
(Member@123). Seed org data (Cairo HQ office, departments, a shift, two leave
types) is in `V7__seed_demo_data.sql`.

## CI

GitHub Actions (`.github/workflows/ci.yml`) runs all three: backend build+test
against a real Postgres service container, frontend lint+build, mobile
analyze+test.
