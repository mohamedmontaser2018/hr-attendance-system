package com.hrattendance.service;

import com.hrattendance.audit.AuditAction;
import com.hrattendance.audit.AuditService;
import com.hrattendance.dto.attendance.AttendanceResponse;
import com.hrattendance.dto.attendance.CheckInRequest;
import com.hrattendance.dto.attendance.CheckOutRequest;
import com.hrattendance.entity.Attendance;
import com.hrattendance.entity.Employee;
import com.hrattendance.entity.EmployeeShift;
import com.hrattendance.entity.Office;
import com.hrattendance.exception.AlreadyCheckedInException;
import com.hrattendance.exception.OutsideGeofenceException;
import com.hrattendance.exception.ResourceNotFoundException;
import com.hrattendance.mapper.AttendanceMapper;
import com.hrattendance.repository.AttendanceRepository;
import com.hrattendance.repository.EmployeeRepository;
import com.hrattendance.repository.EmployeeShiftRepository;
import com.hrattendance.specification.AttendanceSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Centerpiece #1: geofenced check-in with an atomic single-open-session
 * guard.
 *
 * checkIn() never trusts an in-memory "does this employee already have an
 * open session" read before inserting. It always attempts the insert and
 * lets the database decide: the partial unique index
 * uq_attendance_open_per_employee (see V4__attendance.sql) can only ever
 * let one OPEN row exist per employee, evaluated atomically by Postgres
 * against concurrent inserts. saveAndFlush forces the INSERT to happen
 * synchronously inside this method (rather than being deferred to
 * transaction commit) so a real unique-violation surfaces here and is
 * translated into a typed 409 AlreadyCheckedInException - of any number of
 * truly concurrent check-in attempts for the same employee, exactly one can
 * ever succeed.
 */
@Service
@RequiredArgsConstructor
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final EmployeeRepository employeeRepository;
    private final EmployeeShiftRepository employeeShiftRepository;
    private final AttendanceMapper mapper;
    private final AuditService auditService;

    @Transactional
    public AttendanceResponse checkIn(CheckInRequest request) {
        Employee employee = employeeRepository.findById(request.employeeId())
                .orElseThrow(() -> new ResourceNotFoundException("Employee " + request.employeeId() + " not found"));
        Office office = employee.getOffice();

        BigDecimal distance = validateWithinGeofence(request.latitude(), request.longitude(), office);

        Attendance attendance = new Attendance();
        attendance.setEmployee(employee);
        attendance.setOffice(office);
        attendance.setWorkDate(LocalDate.now());
        attendance.setCheckInAt(LocalDateTime.now());
        attendance.setCheckInLatitude(request.latitude());
        attendance.setCheckInLongitude(request.longitude());
        attendance.setCheckInDistanceMeters(distance);
        attendance.setBreakMinutes(currentShiftBreakMinutes(employee.getId()));
        attendance.setStatus(Attendance.STATUS_OPEN);

        try {
            attendance = attendanceRepository.saveAndFlush(attendance);
        } catch (DataIntegrityViolationException e) {
            throw new AlreadyCheckedInException(employee.getId());
        }

        auditService.record("attendance", attendance.getId(), AuditAction.CHECK_IN, null,
                "checked in at " + attendance.getCheckInAt() + " (" + distance + "m from office)");
        return mapper.toResponse(attendance);
    }

    @Transactional
    public AttendanceResponse checkOut(CheckOutRequest request) {
        Attendance attendance = attendanceRepository
                .findByEmployeeIdAndStatus(request.employeeId(), Attendance.STATUS_OPEN)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No open attendance session for employee " + request.employeeId()));

        BigDecimal distance = validateWithinGeofence(request.latitude(), request.longitude(), attendance.getOffice());

        attendance.setCheckOutAt(LocalDateTime.now());
        attendance.setCheckOutLatitude(request.latitude());
        attendance.setCheckOutLongitude(request.longitude());
        attendance.setCheckOutDistanceMeters(distance);
        attendance.setStatus(Attendance.STATUS_CLOSED);
        attendance.setWorkedMinutes(workedMinutes(attendance));

        attendance = attendanceRepository.save(attendance);
        auditService.record("attendance", attendance.getId(), AuditAction.CHECK_OUT, "OPEN", "CLOSED");
        return mapper.toResponse(attendance);
    }

    /**
     * Net worked time: elapsed check-in-to-check-out time minus the break
     * allotted by the employee's shift at check-in time (break-time
     * correctness) - a lunch break is unpaid/non-working time and must not
     * be counted toward hours worked.
     */
    private Integer workedMinutes(Attendance attendance) {
        long totalMinutes = Duration.between(attendance.getCheckInAt(), attendance.getCheckOutAt()).toMinutes();
        int breakMinutes = attendance.getBreakMinutes() != null ? attendance.getBreakMinutes() : 0;
        return (int) Math.max(0, totalMinutes - breakMinutes);
    }

    private BigDecimal validateWithinGeofence(BigDecimal latitude, BigDecimal longitude, Office office) {
        BigDecimal distance = HaversineCalculator.distanceMeters(
                latitude, longitude, office.getLatitude(), office.getLongitude());
        if (distance.compareTo(BigDecimal.valueOf(office.getRadiusMeters())) > 0) {
            throw new OutsideGeofenceException(distance, office.getRadiusMeters());
        }
        return distance;
    }

    private Integer currentShiftBreakMinutes(Long employeeId) {
        return employeeShiftRepository.findCurrentForEmployee(employeeId, LocalDate.now())
                .map(EmployeeShift::getShift)
                .map(com.hrattendance.entity.Shift::getBreakMinutes)
                .orElse(0);
    }

    @Transactional(readOnly = true)
    public List<AttendanceResponse> history(Long employeeId, LocalDate from, LocalDate to) {
        return attendanceRepository.findByEmployeeIdAndWorkDateBetweenOrderByWorkDateDesc(employeeId, from, to)
                .stream().map(mapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public AttendanceResponse currentStatus(Long employeeId) {
        return attendanceRepository.findByEmployeeIdAndStatus(employeeId, Attendance.STATUS_OPEN)
                .map(mapper::toResponse)
                .orElse(null);
    }

    /** Filtered attendance search (HR/manager screen) built from AttendanceSpecifications. */
    @Transactional(readOnly = true)
    public List<AttendanceResponse> search(String status, Long departmentId, LocalDate from, LocalDate to) {
        Specification<Attendance> spec = Specification
                .where(AttendanceSpecifications.hasStatus(status))
                .and(AttendanceSpecifications.forDepartment(departmentId))
                .and(AttendanceSpecifications.workDateBetween(from, to));
        return attendanceRepository.findAll(spec).stream().map(mapper::toResponse).toList();
    }
}
