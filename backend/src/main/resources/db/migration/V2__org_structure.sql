-- Organizational structure: departments, positions, offices (each office is
-- a geofence center point + radius used to validate mobile check-ins), and
-- employees.

CREATE TABLE departments (
    id              BIGSERIAL PRIMARY KEY,
    name            VARCHAR(150) NOT NULL UNIQUE,
    code            VARCHAR(30) NOT NULL UNIQUE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by      VARCHAR(100),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by      VARCHAR(100),
    status          VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    version         BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE positions (
    id              BIGSERIAL PRIMARY KEY,
    title           VARCHAR(150) NOT NULL,
    department_id   BIGINT NOT NULL REFERENCES departments(id),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by      VARCHAR(100),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by      VARCHAR(100),
    status          VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    version         BIGINT NOT NULL DEFAULT 0,
    UNIQUE (title, department_id)
);

-- Geofence center: latitude/longitude of the office plus the allowed radius
-- (meters) an employee's GPS fix must fall within to check in.
CREATE TABLE offices (
    id              BIGSERIAL PRIMARY KEY,
    name            VARCHAR(150) NOT NULL,
    address         VARCHAR(500),
    latitude        NUMERIC(9,6) NOT NULL,
    longitude       NUMERIC(9,6) NOT NULL,
    radius_meters   INTEGER NOT NULL DEFAULT 200,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by      VARCHAR(100),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by      VARCHAR(100),
    status          VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    version         BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT chk_office_radius_positive CHECK (radius_meters > 0)
);

CREATE TABLE employees (
    id                  BIGSERIAL PRIMARY KEY,
    employee_code       VARCHAR(30) NOT NULL UNIQUE,
    user_id             BIGINT UNIQUE REFERENCES users(id),
    first_name          VARCHAR(100) NOT NULL,
    last_name           VARCHAR(100) NOT NULL,
    email               VARCHAR(255) NOT NULL UNIQUE,
    phone               VARCHAR(30),
    department_id       BIGINT NOT NULL REFERENCES departments(id),
    position_id         BIGINT NOT NULL REFERENCES positions(id),
    office_id           BIGINT NOT NULL REFERENCES offices(id),
    manager_id          BIGINT REFERENCES employees(id),
    hire_date           DATE NOT NULL,
    employment_status    VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    created_by          VARCHAR(100),
    updated_at          TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_by          VARCHAR(100),
    status              VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    version             BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_employees_department ON employees(department_id);
CREATE INDEX idx_employees_office ON employees(office_id);
CREATE INDEX idx_employees_manager ON employees(manager_id);
