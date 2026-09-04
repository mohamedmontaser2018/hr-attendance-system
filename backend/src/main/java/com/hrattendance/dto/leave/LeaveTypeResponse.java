package com.hrattendance.dto.leave;

public record LeaveTypeResponse(Long id, String name, String code, String durationPolicy, boolean paid, String status) {
}
