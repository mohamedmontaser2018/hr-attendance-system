package com.hrattendance.dto.org;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record OfficeRequest(
        @NotBlank String name,
        String address,
        @NotNull BigDecimal latitude,
        @NotNull BigDecimal longitude,
        @NotNull @Positive Integer radiusMeters
) {
}
