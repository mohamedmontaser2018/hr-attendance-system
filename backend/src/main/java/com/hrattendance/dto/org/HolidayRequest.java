package com.hrattendance.dto.org;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record HolidayRequest(
        @NotBlank String name,
        @NotNull LocalDate holidayDate,
        boolean recurring
) {
}
