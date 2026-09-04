package com.hrattendance.service;

import com.hrattendance.audit.AuditAction;
import com.hrattendance.audit.AuditService;
import com.hrattendance.dto.employee.EmployeeRequest;
import com.hrattendance.dto.employee.EmployeeResponse;
import com.hrattendance.entity.Department;
import com.hrattendance.entity.Employee;
import com.hrattendance.entity.Office;
import com.hrattendance.entity.Position;
import com.hrattendance.exception.ResourceNotFoundException;
import com.hrattendance.mapper.EmployeeMapper;
import com.hrattendance.repository.DepartmentRepository;
import com.hrattendance.repository.EmployeeRepository;
import com.hrattendance.repository.OfficeRepository;
import com.hrattendance.repository.PositionRepository;
import com.hrattendance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final PositionRepository positionRepository;
    private final OfficeRepository officeRepository;
    private final UserRepository userRepository;
    private final EmployeeMapper mapper;
    private final AuditService auditService;

    @Transactional
    public EmployeeResponse create(EmployeeRequest request) {
        Employee employee = new Employee();
        applyRequest(employee, request);
        employee = employeeRepository.save(employee);
        auditService.record("employees", employee.getId(), AuditAction.EMPLOYEE_CREATED, null, employee.getEmployeeCode());
        return mapper.toResponse(employee);
    }

    @Transactional
    public EmployeeResponse update(Long id, EmployeeRequest request) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee " + id + " not found"));
        applyRequest(employee, request);
        employee = employeeRepository.save(employee);
        auditService.record("employees", employee.getId(), AuditAction.EMPLOYEE_UPDATED, null, employee.getEmployeeCode());
        return mapper.toResponse(employee);
    }

    private void applyRequest(Employee employee, EmployeeRequest request) {
        Department department = departmentRepository.findById(request.departmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department " + request.departmentId() + " not found"));
        Position position = positionRepository.findById(request.positionId())
                .orElseThrow(() -> new ResourceNotFoundException("Position " + request.positionId() + " not found"));
        Office office = officeRepository.findById(request.officeId())
                .orElseThrow(() -> new ResourceNotFoundException("Office " + request.officeId() + " not found"));

        employee.setEmployeeCode(request.employeeCode());
        employee.setFirstName(request.firstName());
        employee.setLastName(request.lastName());
        employee.setEmail(request.email());
        employee.setPhone(request.phone());
        employee.setDepartment(department);
        employee.setPosition(position);
        employee.setOffice(office);
        employee.setHireDate(request.hireDate());
        if (request.userId() != null) {
            employee.setUser(userRepository.findById(request.userId())
                    .orElseThrow(() -> new ResourceNotFoundException("User " + request.userId() + " not found")));
        }
        if (request.managerId() != null) {
            employee.setManager(employeeRepository.findById(request.managerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Manager employee " + request.managerId() + " not found")));
        }
    }

    @Transactional(readOnly = true)
    public EmployeeResponse get(Long id) {
        return mapper.toResponse(employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee " + id + " not found")));
    }

    @Transactional(readOnly = true)
    public EmployeeResponse getByUserId(Long userId) {
        return mapper.toResponse(employeeRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("No employee profile for user " + userId)));
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> list() {
        return employeeRepository.findAll().stream().map(mapper::toResponse).toList();
    }
}
