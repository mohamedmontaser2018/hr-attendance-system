package com.hrattendance.dto.attendance;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CheckOutRequest(
        @NotNull Long employeeId,
        @NotNull BigDecimal latitude,
        @NotNull BigDecimal longitude
) {
}
