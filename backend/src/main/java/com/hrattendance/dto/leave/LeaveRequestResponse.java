package com.hrattendance.dto.leave;

import java.math.BigDecimal;
import java.time.LocalDate;

public record LeaveRequestResponse(
        Long id,
        Long employeeId,
        String employeeName,
        Long leaveTypeId,
        String leaveTypeName,
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal durationDays,
        String reason,
        String status
) {
}
