package com.hrattendance.reporting;

import java.math.BigDecimal;

public record AttendanceSummaryDto(
        Long employeeId,
        String employeeName,
        long daysPresent,
        long totalWorkedMinutes,
        BigDecimal approvedLeaveDays
) {
}
