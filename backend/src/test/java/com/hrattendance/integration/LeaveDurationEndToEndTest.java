package com.hrattendance.integration;

import com.hrattendance.dto.leave.LeaveRequestCreateRequest;
import com.hrattendance.dto.leave.LeaveRequestResponse;
import com.hrattendance.entity.Employee;
import com.hrattendance.entity.Holiday;
import com.hrattendance.entity.LeaveType;
import com.hrattendance.entity.Office;
import com.hrattendance.repository.HolidayRepository;
import com.hrattendance.service.LeaveService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * End-to-end (real Postgres) proof that LeaveService#request wires
 * LeaveDurationCalculator's two policies correctly against the real
 * holidays table, not just in isolated unit tests.
 */
class LeaveDurationEndToEndTest extends AbstractIntegrationTest {

    @Autowired
    private LeaveService leaveService;
    @Autowired
    private TestDataFactory testDataFactory;
    @Autowired
    private HolidayRepository holidayRepository;

    @Test
    void workingDaysLeave_excludesWeekendAndHoliday_endToEnd() {
        Office office = testDataFactory.createOffice(30.0, 31.0, 200);
        Employee employee = testDataFactory.createEmployee(office);
        LeaveType leaveType = testDataFactory.createLeaveType(LeaveType.POLICY_WORKING_DAYS);

        LocalDate monday = LocalDate.now().plusMonths(2).with(TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY));
        LocalDate sunday = monday.plusDays(6);
        LocalDate wednesdayHoliday = monday.plusDays(2);

        Holiday holiday = new Holiday();
        holiday.setName("Test Holiday");
        holiday.setHolidayDate(wednesdayHoliday);
        holiday.setRecurring(false);
        holidayRepository.save(holiday);

        LeaveRequestResponse response = leaveService.request(
                new LeaveRequestCreateRequest(employee.getId(), leaveType.getId(), monday, sunday, "Vacation"));

        // Mon,Tue,Thu,Fri = 4 working days; Wed excluded as holiday, Sat/Sun excluded as weekend.
        assertThat(response.durationDays()).isEqualByComparingTo(BigDecimal.valueOf(4));
    }

    @Test
    void calendarDaysLeave_countsEveryDay_endToEnd() {
        Office office = testDataFactory.createOffice(30.0, 31.0, 200);
        Employee employee = testDataFactory.createEmployee(office);
        LeaveType leaveType = testDataFactory.createLeaveType(LeaveType.POLICY_CALENDAR_DAYS);

        LocalDate monday = LocalDate.now().plusMonths(3).with(TemporalAdjusters.nextOrSame(DayOfWeek.MONDAY));
        LocalDate sunday = monday.plusDays(6);

        LeaveRequestResponse response = leaveService.request(
                new LeaveRequestCreateRequest(employee.getId(), leaveType.getId(), monday, sunday, "Sick"));

        assertThat(response.durationDays()).isEqualByComparingTo(BigDecimal.valueOf(7));
    }
}
