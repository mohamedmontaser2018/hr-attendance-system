package com.hrattendance.repository;

import com.hrattendance.entity.EmployeeShift;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface EmployeeShiftRepository extends JpaRepository<EmployeeShift, Long> {

    List<EmployeeShift> findByEmployeeId(Long employeeId);

    @org.springframework.data.jpa.repository.Query("""
            SELECT es FROM EmployeeShift es
            WHERE es.employee.id = :employeeId
              AND es.effectiveFrom <= :date
              AND (es.effectiveTo IS NULL OR es.effectiveTo >= :date)
              AND es.status = 'ACTIVE'
            ORDER BY es.effectiveFrom DESC
            """)
    List<EmployeeShift> findActiveForEmployeeOn(Long employeeId, LocalDate date);

    default Optional<EmployeeShift> findCurrentForEmployee(Long employeeId, LocalDate date) {
        return findActiveForEmployeeOn(employeeId, date).stream().findFirst();
    }
}
