package com.hrattendance.dto.org;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PositionRequest(
        @NotBlank String title,
        @NotNull Long departmentId
) {
}
