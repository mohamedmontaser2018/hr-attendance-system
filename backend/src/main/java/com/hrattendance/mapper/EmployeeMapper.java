package com.hrattendance.mapper;

import com.hrattendance.dto.employee.EmployeeResponse;
import com.hrattendance.entity.Employee;
import org.springframework.stereotype.Component;

@Component
public class EmployeeMapper {

    public EmployeeResponse toResponse(Employee e) {
        return new EmployeeResponse(
                e.getId(),
                e.getEmployeeCode(),
                e.getUser() != null ? e.getUser().getId() : null,
                e.getFirstName(),
                e.getLastName(),
                e.getEmail(),
                e.getPhone(),
                e.getDepartment().getId(),
                e.getDepartment().getName(),
                e.getPosition().getId(),
                e.getPosition().getTitle(),
                e.getOffice().getId(),
                e.getOffice().getName(),
                e.getManager() != null ? e.getManager().getId() : null,
                e.getManager() != null ? e.getManager().fullName() : null,
                e.getHireDate(),
                e.getEmploymentStatus(),
                e.getStatus());
    }
}
