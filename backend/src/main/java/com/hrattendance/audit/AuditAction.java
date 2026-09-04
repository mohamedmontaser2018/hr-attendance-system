package com.hrattendance.audit;

public final class AuditAction {
    public static final String EMPLOYEE_CREATED = "EMPLOYEE_CREATED";
    public static final String EMPLOYEE_UPDATED = "EMPLOYEE_UPDATED";
    public static final String CHECK_IN = "CHECK_IN";
    public static final String CHECK_OUT = "CHECK_OUT";
    public static final String LEAVE_REQUESTED = "LEAVE_REQUESTED";
    public static final String LEAVE_APPROVED = "LEAVE_APPROVED";
    public static final String LEAVE_REJECTED = "LEAVE_REJECTED";
    public static final String LEAVE_CANCELLED = "LEAVE_CANCELLED";
    public static final String OVERTIME_REQUESTED = "OVERTIME_REQUESTED";
    public static final String OVERTIME_APPROVED = "OVERTIME_APPROVED";
    public static final String OVERTIME_REJECTED = "OVERTIME_REJECTED";

    private AuditAction() {
    }
}
