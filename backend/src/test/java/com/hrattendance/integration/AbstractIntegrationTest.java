package com.hrattendance.integration;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

/**
 * Base class for tests that hit the real hr_attendance_test Postgres
 * database (never a mock, never H2/an in-memory substitute). Business
 * tables are truncated before each test so tests are independent; the RBAC
 * seed data from V6__seed_rbac.sql (roles/permissions/default users) is
 * left intact - TestDataFactory builds whatever org-structure fixtures each
 * test needs from scratch.
 */
@SpringBootTest
@ActiveProfiles("test")
public abstract class AbstractIntegrationTest {

    @Autowired
    protected JdbcTemplate jdbcTemplate;

    @BeforeEach
    void truncateBusinessTables() {
        jdbcTemplate.execute("TRUNCATE TABLE approvals, overtime_requests, leave_requests, leave_types, "
                + "attendance, employee_shifts, shifts, holidays, employees, positions, offices, departments, "
                + "audit_logs RESTART IDENTITY CASCADE");
    }
}
