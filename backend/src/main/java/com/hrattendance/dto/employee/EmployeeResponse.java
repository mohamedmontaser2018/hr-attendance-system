package com.hrattendance.dto.employee;

import java.time.LocalDate;

public record EmployeeResponse(
        Long id,
        String employeeCode,
        Long userId,
        String firstName,
        String lastName,
        String email,
        String phone,
        Long departmentId,
        String departmentName,
        Long positionId,
        String positionTitle,
        Long officeId,
        String officeName,
        Long managerId,
        String managerName,
        LocalDate hireDate,
        String employmentStatus,
        String status
) {
}
