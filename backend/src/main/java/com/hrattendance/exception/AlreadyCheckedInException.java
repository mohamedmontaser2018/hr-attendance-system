package com.hrattendance.exception;

/**
 * Thrown when an employee attempts to check in while they already have an
 * OPEN attendance session. Raised by AttendanceService#checkIn after the
 * database's partial unique index (uq_attendance_open_per_employee) rejects
 * a concurrent/duplicate insert - see AttendanceService for the guard.
 */
public class AlreadyCheckedInException extends RuntimeException {
    public AlreadyCheckedInException(Long employeeId) {
        super("Employee " + employeeId + " already has an open attendance session");
    }
}
