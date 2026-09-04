-- Leave types, leave requests, overtime requests, and the approvals log.
--
-- Centerpiece #2 guard: an APPROVED leave request must never date-overlap
-- another APPROVED leave request for the same employee. This is enforced
-- by a Postgres EXCLUDE constraint over a GiST index (the canonical,
-- race-safe way to prevent overlapping ranges - the same primitive behind
-- "no double room booking" systems) rather than an application-side
-- SELECT-then-INSERT check, which two concurrent transactions could both
-- pass before either commits. The exclusion constraint is evaluated by
-- Postgres itself at commit time against the real committed+in-flight
-- rows, so of two concurrent approvals of overlapping leave, exactly one
-- can succeed - the other raises a unique/exclusion violation that the
-- service layer maps to a typed 409 OverlappingLeaveException.
CREATE EXTENSION IF NOT EXISTS btree_gist;

CREATE TABLE leave_types (
    id              BIGSERIAL PRIMARY KEY,
    name            VARCHAR(100) NOT NULL UNIQUE,
    code            VARCHAR(30) NOT NULL UNIQUE,
    duration_policy VARCHAR(30) NOT NULL DEFAULT 'WORKING_DAYS',
    paid            BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by      VARCHAR(100),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by      VARCHAR(100),
    status          VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    version         BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT chk_leave_type_duration_policy CHECK (duration_policy IN ('WORKING_DAYS', 'CALENDAR_DAYS'))
);

CREATE TABLE leave_requests (
    id              BIGSERIAL PRIMARY KEY,
    employee_id     BIGINT NOT NULL REFERENCES employees(id),
    leave_type_id   BIGINT NOT NULL REFERENCES leave_types(id),
    start_date      DATE NOT NULL,
    end_date        DATE NOT NULL,
    duration_days   NUMERIC(6,2) NOT NULL,
    reason          VARCHAR(1000),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by      VARCHAR(100),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by      VARCHAR(100),
    status          VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    version         BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT chk_leave_request_dates CHECK (end_date >= start_date),
    CONSTRAINT chk_leave_request_status CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED', 'CANCELLED')),
    CONSTRAINT excl_leave_overlap EXCLUDE USING gist (
        employee_id WITH =,
        daterange(start_date, end_date, '[]') WITH &&
    ) WHERE (status = 'APPROVED')
);

CREATE INDEX idx_leave_requests_employee ON leave_requests(employee_id);

CREATE TABLE overtime_requests (
    id              BIGSERIAL PRIMARY KEY,
    employee_id     BIGINT NOT NULL REFERENCES employees(id),
    work_date       DATE NOT NULL,
    hours           NUMERIC(4,2) NOT NULL,
    reason          VARCHAR(1000),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by      VARCHAR(100),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by      VARCHAR(100),
    status          VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    version         BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT chk_overtime_hours_positive CHECK (hours > 0),
    CONSTRAINT chk_overtime_status CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED'))
);

CREATE INDEX idx_overtime_requests_employee ON overtime_requests(employee_id);

-- Append-only approval decision log (parallel to audit_logs: no status/
-- version of its own, rows are never mutated after insert).
CREATE TABLE approvals (
    id                  BIGSERIAL PRIMARY KEY,
    approvable_type     VARCHAR(30) NOT NULL,
    approvable_id       BIGINT NOT NULL,
    approver_user_id    BIGINT NOT NULL REFERENCES users(id),
    decision            VARCHAR(30) NOT NULL,
    comment             VARCHAR(1000),
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT chk_approval_type CHECK (approvable_type IN ('LEAVE_REQUEST', 'OVERTIME_REQUEST')),
    CONSTRAINT chk_approval_decision CHECK (decision IN ('APPROVED', 'REJECTED'))
);

CREATE INDEX idx_approvals_target ON approvals(approvable_type, approvable_id);
