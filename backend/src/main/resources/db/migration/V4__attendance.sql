-- Attendance: one row per check-in/check-out session. The `status` column
-- (repurposed here, as elsewhere in the schema, for the domain state
-- machine rather than the generic soft-delete flag) holds OPEN while an
-- employee is checked in and CLOSED once they check out.
--
-- Centerpiece #1 guard: an employee may have at most one OPEN attendance
-- row at a time. This is enforced by a partial unique index rather than an
-- application-level "check then insert" - Postgres evaluates the index
-- atomically against concurrent inserts, so two truly simultaneous
-- check-ins (two devices, or a retried request) can never both create an
-- OPEN row; the loser gets a unique-violation that the service layer maps
-- to a typed 409 AlreadyCheckedInException.
CREATE TABLE attendance (
    id                      BIGSERIAL PRIMARY KEY,
    employee_id             BIGINT NOT NULL REFERENCES employees(id),
    office_id               BIGINT NOT NULL REFERENCES offices(id),
    work_date               DATE NOT NULL,
    check_in_at             TIMESTAMPTZ NOT NULL,
    check_in_latitude       NUMERIC(9,6) NOT NULL,
    check_in_longitude      NUMERIC(9,6) NOT NULL,
    check_in_distance_meters NUMERIC(10,2) NOT NULL,
    check_out_at            TIMESTAMPTZ,
    check_out_latitude      NUMERIC(9,6),
    check_out_longitude     NUMERIC(9,6),
    check_out_distance_meters NUMERIC(10,2),
    break_minutes           INTEGER NOT NULL DEFAULT 0,
    worked_minutes          INTEGER,
    notes                   VARCHAR(500),
    created_at              TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by              VARCHAR(100),
    updated_at              TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by              VARCHAR(100),
    status                  VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    version                 BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT chk_attendance_status CHECK (status IN ('OPEN', 'CLOSED'))
);

CREATE UNIQUE INDEX uq_attendance_open_per_employee
    ON attendance(employee_id)
    WHERE status = 'OPEN';

CREATE INDEX idx_attendance_employee_date ON attendance(employee_id, work_date);
