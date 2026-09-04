package com.hrattendance.dto.leave;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record OvertimeRequestCreateRequest(
        @NotNull Long employeeId,
        @NotNull LocalDate workDate,
        @NotNull @Positive BigDecimal hours,
        String reason
) {
}
