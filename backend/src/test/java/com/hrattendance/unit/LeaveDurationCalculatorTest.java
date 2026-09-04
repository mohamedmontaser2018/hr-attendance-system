package com.hrattendance.unit;

import com.hrattendance.entity.Holiday;
import com.hrattendance.entity.LeaveType;
import com.hrattendance.repository.HolidayRepository;
import com.hrattendance.service.LeaveDurationCalculator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the two leave duration policies. Dates are anchored to a
 * guaranteed Monday (TemporalAdjusters.nextOrSame) rather than hardcoded
 * calendar dates, so the weekend/weekday structure of each test is
 * self-evident and doesn't depend on which real year is used.
 */
class LeaveDurationCalculatorTest {

    private HolidayRepository holidayRepository;
    private LeaveDurationCalculator calculator;

    private LocalDate monday;

    @BeforeEach
    void setUp() {
        holidayRepository = mock(HolidayRepository.class);
        calculator = new LeaveDurationCalculator(holidayRepository);
        monday = LocalDate.of(2026, 3, 1).with(TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY));
    }

    private LeaveType leaveType(String policy) {
        LeaveType type = new LeaveType();
        type.setName("Test Leave");
        type.setCode("TEST");
        type.setDurationPolicy(policy);
        type.setPaid(true);
        return type;
    }

    private Holiday holidayOn(LocalDate date) {
        Holiday h = new Holiday();
        h.setName("Test Holiday");
        h.setHolidayDate(date);
        h.setRecurring(false);
        return h;
    }

    @Test
    void calendarDays_countsEveryDayIncludingWeekend() {
        LocalDate start = monday;
        LocalDate end = monday.plusDays(6); // Mon..Sun inclusive = 7 calendar days

        BigDecimal duration = calculator.calculate(start, end, leaveType(LeaveType.POLICY_CALENDAR_DAYS));

        assertThat(duration).isEqualByComparingTo(BigDecimal.valueOf(7));
    }

    @Test
    void workingDays_excludesWeekendOnly_noHoliday() {
        LocalDate start = monday;
        LocalDate end = monday.plusDays(6); // Mon..Sun
        when(holidayRepository.findByHolidayDateBetween(any(), any())).thenReturn(List.of());

        BigDecimal duration = calculator.calculate(start, end, leaveType(LeaveType.POLICY_WORKING_DAYS));

        // Mon,Tue,Wed,Thu,Fri = 5 working days; Sat,Sun excluded.
        assertThat(duration).isEqualByComparingTo(BigDecimal.valueOf(5));
    }

    @Test
    void workingDays_excludesWeekendAndConfiguredHoliday() {
        LocalDate start = monday;
        LocalDate end = monday.plusDays(6); // Mon..Sun, spans one full weekend
        LocalDate wednesdayHoliday = monday.plusDays(2);
        when(holidayRepository.findByHolidayDateBetween(start, end))
                .thenReturn(List.of(holidayOn(wednesdayHoliday)));

        BigDecimal duration = calculator.calculate(start, end, leaveType(LeaveType.POLICY_WORKING_DAYS));

        // Mon,Tue,Thu,Fri = 4 working days; Wed excluded as holiday, Sat/Sun excluded as weekend.
        assertThat(duration).isEqualByComparingTo(BigDecimal.valueOf(4));
    }

    @Test
    void workingDays_entirelyWithinWeekend_isZero() {
        LocalDate saturday = monday.plusDays(5);
        LocalDate sunday = monday.plusDays(6);
        when(holidayRepository.findByHolidayDateBetween(any(), any())).thenReturn(List.of());

        BigDecimal duration = calculator.calculate(saturday, sunday, leaveType(LeaveType.POLICY_WORKING_DAYS));

        assertThat(duration).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void workingDays_singleWeekday_isOne() {
        when(holidayRepository.findByHolidayDateBetween(any(), any())).thenReturn(List.of());

        BigDecimal duration = calculator.calculate(monday, monday, leaveType(LeaveType.POLICY_WORKING_DAYS));

        assertThat(duration).isEqualByComparingTo(BigDecimal.ONE);
    }

    @Test
    void calendarDays_singleDay_isOne() {
        BigDecimal duration = calculator.calculate(monday, monday, leaveType(LeaveType.POLICY_CALENDAR_DAYS));

        assertThat(duration).isEqualByComparingTo(BigDecimal.ONE);
    }
}
