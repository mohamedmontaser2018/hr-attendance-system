package com.hrattendance.integration;

import com.hrattendance.entity.Department;
import com.hrattendance.entity.Employee;
import com.hrattendance.entity.LeaveType;
import com.hrattendance.entity.Office;
import com.hrattendance.entity.Position;
import com.hrattendance.repository.DepartmentRepository;
import com.hrattendance.repository.EmployeeRepository;
import com.hrattendance.repository.LeaveTypeRepository;
import com.hrattendance.repository.OfficeRepository;
import com.hrattendance.repository.PositionRepository;
import com.hrattendance.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.concurrent.atomic.AtomicInteger;

/** Creates minimal valid fixtures directly via repositories for integration tests. */
@Component
public class TestDataFactory {

    private static final AtomicInteger COUNTER = new AtomicInteger();

    @Autowired
    private DepartmentRepository departmentRepository;
    @Autowired
    private PositionRepository positionRepository;
    @Autowired
    private OfficeRepository officeRepository;
    @Autowired
    private EmployeeRepository employeeRepository;
    @Autowired
    private LeaveTypeRepository leaveTypeRepository;
    @Autowired
    private UserRepository userRepository;

    public Office createOffice(double latitude, double longitude, int radiusMeters) {
        Office office = new Office();
        office.setName("Test Office " + COUNTER.incrementAndGet());
        office.setAddress("Nowhere");
        office.setLatitude(BigDecimal.valueOf(latitude));
        office.setLongitude(BigDecimal.valueOf(longitude));
        office.setRadiusMeters(radiusMeters);
        return officeRepository.save(office);
    }

    public Department createDepartment() {
        Department department = new Department();
        int n = COUNTER.incrementAndGet();
        department.setName("Test Dept " + n);
        department.setCode("TD" + n);
        return departmentRepository.save(department);
    }

    public Position createPosition(Department department) {
        Position position = new Position();
        position.setTitle("Test Role " + COUNTER.incrementAndGet());
        position.setDepartment(department);
        return positionRepository.save(position);
    }

    public Employee createEmployee(Office office) {
        Department department = createDepartment();
        Position position = createPosition(department);
        int n = COUNTER.incrementAndGet();

        Employee employee = new Employee();
        employee.setEmployeeCode("TEST-EMP-" + n);
        employee.setFirstName("Test");
        employee.setLastName("Employee" + n);
        employee.setEmail("test.employee" + n + "@example.com");
        employee.setPhone("+1-000-000-" + n);
        employee.setDepartment(department);
        employee.setPosition(position);
        employee.setOffice(office);
        employee.setHireDate(LocalDate.now().minusYears(1));
        employee.setEmploymentStatus("ACTIVE");
        return employeeRepository.save(employee);
    }

    public LeaveType createLeaveType(String durationPolicy) {
        int n = COUNTER.incrementAndGet();
        LeaveType type = new LeaveType();
        type.setName("Test Leave Type " + n);
        type.setCode("TLT" + n);
        type.setDurationPolicy(durationPolicy);
        type.setPaid(true);
        return leaveTypeRepository.save(type);
    }

    /** The seeded ADMIN user's id (V6__seed_rbac.sql), used as an approver in tests. */
    public Long adminUserId() {
        return userRepository.findByUsername("admin").orElseThrow().getId();
    }
}
