package com.hrattendance.specification;

import com.hrattendance.entity.Attendance;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

/** Dynamic filters for the attendance list screen. */
public final class AttendanceSpecifications {

    private AttendanceSpecifications() {
    }

    public static Specification<Attendance> hasStatus(String status) {
        return (root, query, cb) -> status == null ? cb.conjunction() : cb.equal(root.get("status"), status);
    }

    public static Specification<Attendance> forDepartment(Long departmentId) {
        return (root, query, cb) -> departmentId == null ? cb.conjunction()
                : cb.equal(root.get("employee").get("department").get("id"), departmentId);
    }

    public static Specification<Attendance> workDateBetween(LocalDate from, LocalDate to) {
        return (root, query, cb) -> {
            if (from == null || to == null) {
                return cb.conjunction();
            }
            return cb.between(root.get("workDate"), from, to);
        };
    }
}
