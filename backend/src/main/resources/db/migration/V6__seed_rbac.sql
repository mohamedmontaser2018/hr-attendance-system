-- Seed roles, permissions, role-permission mappings, and starter users.
-- Passwords are BCrypt hashes (strength 10) of the plaintext noted per user;
-- these are seed/demo credentials only, not meant for production use.

INSERT INTO roles (name, description) VALUES
    ('ADMIN', 'Full system access, user and role management'),
    ('HR_MANAGER', 'Manages employees, org structure, and approves leave/overtime company-wide'),
    ('MANAGER', 'Approves leave/overtime for direct reports, views team attendance'),
    ('EMPLOYEE', 'Mobile: checks in/out, requests leave and overtime');

INSERT INTO permissions (code, description) VALUES
    ('USER_MANAGE', 'Create/update/deactivate users and role assignments'),
    ('EMPLOYEE_MANAGE', 'Create/update employee records'),
    ('ORG_MANAGE', 'Manage departments, positions, offices, shifts, holidays'),
    ('ATTENDANCE_SELF', 'Check in/out for own attendance'),
    ('ATTENDANCE_VIEW_ALL', 'View attendance records for other employees'),
    ('LEAVE_REQUEST', 'Submit own leave requests'),
    ('LEAVE_APPROVE', 'Approve/reject leave requests'),
    ('OVERTIME_REQUEST', 'Submit own overtime requests'),
    ('OVERTIME_APPROVE', 'Approve/reject overtime requests'),
    ('REPORT_VIEW', 'View attendance and leave reports'),
    ('AUDIT_VIEW', 'View audit log history');

INSERT INTO role_permissions (role_id, permission_id)
SELECT (SELECT id FROM roles WHERE name = 'ADMIN'), id FROM permissions;

INSERT INTO role_permissions (role_id, permission_id)
SELECT (SELECT id FROM roles WHERE name = 'HR_MANAGER'), id
FROM permissions WHERE code IN
    ('EMPLOYEE_MANAGE','ORG_MANAGE','ATTENDANCE_VIEW_ALL','LEAVE_APPROVE','OVERTIME_APPROVE','REPORT_VIEW','AUDIT_VIEW');

INSERT INTO role_permissions (role_id, permission_id)
SELECT (SELECT id FROM roles WHERE name = 'MANAGER'), id
FROM permissions WHERE code IN
    ('ATTENDANCE_VIEW_ALL','LEAVE_APPROVE','OVERTIME_APPROVE','REPORT_VIEW');

INSERT INTO role_permissions (role_id, permission_id)
SELECT (SELECT id FROM roles WHERE name = 'EMPLOYEE'), id
FROM permissions WHERE code IN
    ('ATTENDANCE_SELF','LEAVE_REQUEST','OVERTIME_REQUEST');

-- admin / Admin@123, hrmanager1 / Manager@123, manager1 / Manager@123, employee1 & employee2 / Member@123
INSERT INTO users (username, email, password_hash, full_name, active) VALUES
    ('admin', 'admin@hrattendance.local', '$2b$10$6mn3Rj0Ga4uC00gpscNajOelwE968wssQRNgN.S0/EcdurasXBa0S', 'System Administrator', TRUE),
    ('hrmanager1', 'hrmanager1@hrattendance.local', '$2b$10$O1rGxspNQZMXtY9755FXG.utG8ugptRZrvNdbelVOKR5yyOpNQqke', 'Hana HR Manager', TRUE),
    ('manager1', 'manager1@hrattendance.local', '$2b$10$bPRVUA39O.ezR3CLglSXleanSUDh/sLIQJqSP1zPBQD4HnYAxcODG', 'Mostafa Manager', TRUE),
    ('employee1', 'employee1@hrattendance.local', '$2b$10$oQV5garv7bnE0cFjst9vwOmAU7cMM7Bxuswopun6FWbuNHxtdJvBS', 'Amina Employee', TRUE),
    ('employee2', 'employee2@hrattendance.local', '$2b$10$jGZnsvWEsO.JeGTX82/E0uwKIL4DHJVpAFUVwQpOrX55CdRbegK/K', 'Omar Employee', TRUE);

INSERT INTO user_roles (user_id, role_id)
SELECT (SELECT id FROM users WHERE username = 'admin'), (SELECT id FROM roles WHERE name = 'ADMIN');
INSERT INTO user_roles (user_id, role_id)
SELECT (SELECT id FROM users WHERE username = 'hrmanager1'), (SELECT id FROM roles WHERE name = 'HR_MANAGER');
INSERT INTO user_roles (user_id, role_id)
SELECT (SELECT id FROM users WHERE username = 'manager1'), (SELECT id FROM roles WHERE name = 'MANAGER');
INSERT INTO user_roles (user_id, role_id)
SELECT (SELECT id FROM users WHERE username = 'employee1'), (SELECT id FROM roles WHERE name = 'EMPLOYEE');
INSERT INTO user_roles (user_id, role_id)
SELECT (SELECT id FROM users WHERE username = 'employee2'), (SELECT id FROM roles WHERE name = 'EMPLOYEE');
