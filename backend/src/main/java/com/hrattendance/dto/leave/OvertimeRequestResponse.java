package com.hrattendance.dto.leave;

import java.math.BigDecimal;
import java.time.LocalDate;

public record OvertimeRequestResponse(
        Long id, Long employeeId, String employeeName, LocalDate workDate, BigDecimal hours, String reason, String status
) {
}
