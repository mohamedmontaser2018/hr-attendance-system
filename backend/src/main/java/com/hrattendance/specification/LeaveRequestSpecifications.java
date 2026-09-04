package com.hrattendance.specification;

import com.hrattendance.entity.LeaveRequest;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

/** Dynamic filters for the leave request list / approvals queue screen. */
public final class LeaveRequestSpecifications {

    private LeaveRequestSpecifications() {
    }

    public static Specification<LeaveRequest> hasStatus(String status) {
        return (root, query, cb) -> status == null ? cb.conjunction() : cb.equal(root.get("status"), status);
    }

    public static Specification<LeaveRequest> forEmployee(Long employeeId) {
        return (root, query, cb) -> employeeId == null ? cb.conjunction() : cb.equal(root.get("employee").get("id"), employeeId);
    }

    public static Specification<LeaveRequest> forDepartment(Long departmentId) {
        return (root, query, cb) -> departmentId == null ? cb.conjunction()
                : cb.equal(root.get("employee").get("department").get("id"), departmentId);
    }

    public static Specification<LeaveRequest> overlaps(LocalDate from, LocalDate to) {
        return (root, query, cb) -> {
            if (from == null || to == null) {
                return cb.conjunction();
            }
            return cb.and(
                    cb.lessThanOrEqualTo(root.get("startDate"), to),
                    cb.greaterThanOrEqualTo(root.get("endDate"), from));
        };
    }
}
