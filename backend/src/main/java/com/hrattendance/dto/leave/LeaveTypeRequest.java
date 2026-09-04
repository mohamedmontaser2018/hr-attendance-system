package com.hrattendance.dto.leave;

import jakarta.validation.constraints.NotBlank;

public record LeaveTypeRequest(
        @NotBlank String name,
        @NotBlank String code,
        @NotBlank String durationPolicy,
        boolean paid
) {
}
