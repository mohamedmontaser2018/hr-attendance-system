package com.hrattendance.service;

import com.hrattendance.entity.LeaveType;
import com.hrattendance.repository.HolidayRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/**
 * Computes leave duration for a [startDate, endDate] (inclusive) range under
 * one of two policies:
 *
 * <ul>
 *   <li>CALENDAR_DAYS - every day in the range counts, weekends and
 *       holidays included. Duration is simply (end - start + 1) days.</li>
 *   <li>WORKING_DAYS - Saturdays, Sundays, and any date present in the
 *       holidays table are excluded from the count. This is the trickier of
 *       the two: a 7-day range spanning one full weekend and one configured
 *       holiday inside it must come out to 4, not 7 or 5.</li>
 * </ul>
 */
@Component
@RequiredArgsConstructor
public class LeaveDurationCalculator {

    private final HolidayRepository holidayRepository;

    public BigDecimal calculate(LocalDate startDate, LocalDate endDate, LeaveType leaveType) {
        if (LeaveType.POLICY_CALENDAR_DAYS.equals(leaveType.getDurationPolicy())) {
            return calendarDays(startDate, endDate);
        }
        return workingDays(startDate, endDate);
    }

    private BigDecimal calendarDays(LocalDate startDate, LocalDate endDate) {
        long days = java.time.temporal.ChronoUnit.DAYS.between(startDate, endDate) + 1;
        return BigDecimal.valueOf(days);
    }

    private BigDecimal workingDays(LocalDate startDate, LocalDate endDate) {
        Set<LocalDate> holidays = new HashSet<>();
        holidayRepository.findByHolidayDateBetween(startDate, endDate)
                .forEach(h -> holidays.add(h.getHolidayDate()));

        long count = 0;
        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            boolean isWeekend = date.getDayOfWeek() == DayOfWeek.SATURDAY || date.getDayOfWeek() == DayOfWeek.SUNDAY;
            if (!isWeekend && !holidays.contains(date)) {
                count++;
            }
        }
        return BigDecimal.valueOf(count);
    }
}
