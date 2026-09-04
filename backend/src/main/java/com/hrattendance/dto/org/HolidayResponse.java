package com.hrattendance.dto.org;

import java.time.LocalDate;

public record HolidayResponse(Long id, String name, LocalDate holidayDate, boolean recurring, String status) {
}
