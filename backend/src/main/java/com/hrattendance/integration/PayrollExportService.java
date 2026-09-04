package com.hrattendance.integration;

import com.hrattendance.entity.Attendance;
import com.hrattendance.entity.Employee;
import com.hrattendance.entity.LeaveRequest;
import com.hrattendance.entity.LeaveType;
import com.hrattendance.entity.OvertimeRequest;
import com.hrattendance.repository.AttendanceRepository;
import com.hrattendance.repository.EmployeeRepository;
import com.hrattendance.repository.LeaveRequestRepository;
import com.hrattendance.repository.OvertimeRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Boundary component for exporting an approved pay period's worked hours,
 * paid leave, and approved overtime as a payroll-system-ready CSV feed.
 * This is a real, exercised transformation (no external HTTP call is made -
 * a real deployment would push this file/stream to the payroll vendor's
 * SFTP/API, which the portfolio can't authenticate against in a test
 * environment, so the integration boundary is this line format itself).
 */
@Service
@RequiredArgsConstructor
public class PayrollExportService {

    private static final String CSV_HEADER = "employee_code,employee_name,worked_hours,paid_leave_days,overtime_hours";

    private final EmployeeRepository employeeRepository;
    private final AttendanceRepository attendanceRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final OvertimeRequestRepository overtimeRequestRepository;

    @Transactional(readOnly = true)
    public List<PayrollExportLine> buildExportLines(LocalDate from, LocalDate to) {
        List<PayrollExportLine> lines = new ArrayList<>();
        for (Employee employee : employeeRepository.findAll()) {
            int workedMinutes = attendanceRepository
                    .findByEmployeeIdAndWorkDateBetweenOrderByWorkDateDesc(employee.getId(), from, to).stream()
                    .filter(a -> a.getWorkedMinutes() != null)
                    .mapToInt(Attendance::getWorkedMinutes)
                    .sum();
            BigDecimal workedHoursDecimal = BigDecimal.valueOf(workedMinutes)
                    .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);

            BigDecimal paidLeaveDays = leaveRequestRepository.findByEmployeeId(employee.getId()).stream()
                    .filter(l -> LeaveRequest.STATUS_APPROVED.equals(l.getStatus()))
                    .filter(l -> l.getLeaveType().isPaid())
                    .filter(l -> !l.getEndDate().isBefore(from) && !l.getStartDate().isAfter(to))
                    .map(LeaveRequest::getDurationDays)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal overtimeHours = overtimeRequestRepository.findByEmployeeId(employee.getId()).stream()
                    .filter(o -> OvertimeRequest.STATUS_APPROVED.equals(o.getStatus()))
                    .filter(o -> !o.getWorkDate().isBefore(from) && !o.getWorkDate().isAfter(to))
                    .map(OvertimeRequest::getHours)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            lines.add(new PayrollExportLine(employee.getEmployeeCode(), employee.fullName(),
                    workedHoursDecimal, paidLeaveDays, overtimeHours));
        }
        return lines;
    }

    @Transactional(readOnly = true)
    public String buildCsv(LocalDate from, LocalDate to) {
        StringBuilder sb = new StringBuilder(CSV_HEADER).append('\n');
        for (PayrollExportLine line : buildExportLines(from, to)) {
            sb.append(line.toCsvRow()).append('\n');
        }
        return sb.toString();
    }
}
