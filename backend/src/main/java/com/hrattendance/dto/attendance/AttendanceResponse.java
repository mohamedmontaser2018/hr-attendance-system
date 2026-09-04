package com.hrattendance.dto.attendance;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record AttendanceResponse(
        Long id,
        Long employeeId,
        String employeeName,
        Long officeId,
        String officeName,
        LocalDate workDate,
        LocalDateTime checkInAt,
        BigDecimal checkInDistanceMeters,
        LocalDateTime checkOutAt,
        BigDecimal checkOutDistanceMeters,
        Integer breakMinutes,
        Integer workedMinutes,
        String status
) {
}
