-- Demo org data for local development and the curl smoke test: one office
-- (real-world coordinates, downtown Cairo, radius 200m), a department,
-- position, shift, two leave types (one WORKING_DAYS, one CALENDAR_DAYS),
-- a holiday, and employee profiles linked to the seeded users.

INSERT INTO offices (name, address, latitude, longitude, radius_meters) VALUES
    ('Cairo HQ', 'Tahrir Square, Cairo, Egypt', 30.044420, 31.235712, 200);

INSERT INTO departments (name, code) VALUES
    ('Engineering', 'ENG'),
    ('Human Resources', 'HR');

INSERT INTO positions (title, department_id) VALUES
    ('Software Engineer', (SELECT id FROM departments WHERE code = 'ENG')),
    ('Engineering Manager', (SELECT id FROM departments WHERE code = 'ENG')),
    ('HR Manager', (SELECT id FROM departments WHERE code = 'HR'));

INSERT INTO shifts (name, start_time, end_time, break_minutes) VALUES
    ('Standard Day Shift', '09:00:00', '17:00:00', 60);

INSERT INTO leave_types (name, code, duration_policy, paid) VALUES
    ('Annual Leave', 'ANNUAL', 'WORKING_DAYS', TRUE),
    ('Sick Leave', 'SICK', 'CALENDAR_DAYS', TRUE);

INSERT INTO holidays (name, holiday_date, recurring) VALUES
    ('New Year''s Day', DATE '2026-01-01', TRUE);

INSERT INTO employees (employee_code, user_id, first_name, last_name, email, phone,
                        department_id, position_id, office_id, manager_id, hire_date, employment_status)
VALUES
    ('EMP-1001', (SELECT id FROM users WHERE username = 'hrmanager1'), 'Hana', 'HR Manager',
        'hrmanager1@hrattendance.local', '+20-100-000-0001',
        (SELECT id FROM departments WHERE code = 'HR'),
        (SELECT id FROM positions WHERE title = 'HR Manager'),
        (SELECT id FROM offices WHERE name = 'Cairo HQ'),
        NULL, DATE '2020-01-15', 'ACTIVE'),
    ('EMP-1002', (SELECT id FROM users WHERE username = 'manager1'), 'Mostafa', 'Manager',
        'manager1@hrattendance.local', '+20-100-000-0002',
        (SELECT id FROM departments WHERE code = 'ENG'),
        (SELECT id FROM positions WHERE title = 'Engineering Manager'),
        (SELECT id FROM offices WHERE name = 'Cairo HQ'),
        NULL, DATE '2020-03-01', 'ACTIVE');

INSERT INTO employees (employee_code, user_id, first_name, last_name, email, phone,
                        department_id, position_id, office_id, manager_id, hire_date, employment_status)
VALUES
    ('EMP-1003', (SELECT id FROM users WHERE username = 'employee1'), 'Amina', 'Employee',
        'employee1@hrattendance.local', '+20-100-000-0003',
        (SELECT id FROM departments WHERE code = 'ENG'),
        (SELECT id FROM positions WHERE title = 'Software Engineer'),
        (SELECT id FROM offices WHERE name = 'Cairo HQ'),
        (SELECT id FROM employees WHERE employee_code = 'EMP-1002'), DATE '2022-06-01', 'ACTIVE'),
    ('EMP-1004', (SELECT id FROM users WHERE username = 'employee2'), 'Omar', 'Employee',
        'employee2@hrattendance.local', '+20-100-000-0004',
        (SELECT id FROM departments WHERE code = 'ENG'),
        (SELECT id FROM positions WHERE title = 'Software Engineer'),
        (SELECT id FROM offices WHERE name = 'Cairo HQ'),
        (SELECT id FROM employees WHERE employee_code = 'EMP-1002'), DATE '2023-02-15', 'ACTIVE');

INSERT INTO employee_shifts (employee_id, shift_id, effective_from)
SELECT id, (SELECT id FROM shifts WHERE name = 'Standard Day Shift'), DATE '2020-01-01'
FROM employees;
