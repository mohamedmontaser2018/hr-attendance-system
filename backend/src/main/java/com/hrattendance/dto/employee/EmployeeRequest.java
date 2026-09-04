package com.hrattendance.dto.employee;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record EmployeeRequest(
        @NotBlank String employeeCode,
        Long userId,
        @NotBlank String firstName,
        @NotBlank String lastName,
        @NotBlank @Email String email,
        String phone,
        @NotNull Long departmentId,
        @NotNull Long positionId,
        @NotNull Long officeId,
        Long managerId,
        @NotNull LocalDate hireDate
) {
}
