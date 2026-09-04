package com.hrattendance.dto.org;

import java.time.LocalTime;

public record ShiftResponse(Long id, String name, LocalTime startTime, LocalTime endTime, Integer breakMinutes, String status) {
}
