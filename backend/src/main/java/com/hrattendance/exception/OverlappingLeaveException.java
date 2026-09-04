package com.hrattendance.exception;

/**
 * Thrown when approving a leave request would create two APPROVED leave
 * requests with overlapping date ranges for the same employee. Raised by
 * LeaveService#approve after the database's exclusion constraint
 * (excl_leave_overlap) rejects the conflicting row - see LeaveService.
 */
public class OverlappingLeaveException extends RuntimeException {
    public OverlappingLeaveException(Long employeeId) {
        super("Approving this leave request would overlap another approved leave for employee " + employeeId);
    }
}
