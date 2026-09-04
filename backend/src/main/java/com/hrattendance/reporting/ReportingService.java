package com.hrattendance.reporting;

import com.hrattendance.entity.Attendance;
import com.hrattendance.entity.Employee;
import com.hrattendance.entity.LeaveRequest;
import com.hrattendance.repository.AttendanceRepository;
import com.hrattendance.repository.EmployeeRepository;
import com.hrattendance.repository.LeaveRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Attendance + leave summary reporting for HR/managers over a date range. */
@Service
@RequiredArgsConstructor
public class ReportingService {

    private final EmployeeRepository employeeRepository;
    private final AttendanceRepository attendanceRepository;
    private final LeaveRequestRepository leaveRequestRepository;

    @Transactional(readOnly = true)
    public List<AttendanceSummaryDto> monthlySummary(LocalDate from, LocalDate to) {
        List<AttendanceSummaryDto> result = new ArrayList<>();
        for (Employee employee : employeeRepository.findAll()) {
            List<Attendance> records = attendanceRepository
                    .findByEmployeeIdAndWorkDateBetweenOrderByWorkDateDesc(employee.getId(), from, to);
            long daysPresent = records.size();
            long totalWorkedMinutes = records.stream()
                    .filter(a -> a.getWorkedMinutes() != null)
                    .mapToLong(Attendance::getWorkedMinutes)
                    .sum();

            BigDecimal approvedLeaveDays = leaveRequestRepository.findByEmployeeId(employee.getId()).stream()
                    .filter(l -> LeaveRequest.STATUS_APPROVED.equals(l.getStatus()))
                    .filter(l -> !l.getEndDate().isBefore(from) && !l.getStartDate().isAfter(to))
                    .map(LeaveRequest::getDurationDays)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            result.add(new AttendanceSummaryDto(employee.getId(), employee.fullName(), daysPresent, totalWorkedMinutes, approvedLeaveDays));
        }
        return result;
    }
}
