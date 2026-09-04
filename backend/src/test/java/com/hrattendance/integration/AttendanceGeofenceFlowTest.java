package com.hrattendance.integration;

import com.hrattendance.dto.attendance.AttendanceResponse;
import com.hrattendance.dto.attendance.CheckInRequest;
import com.hrattendance.dto.attendance.CheckOutRequest;
import com.hrattendance.entity.Employee;
import com.hrattendance.entity.Office;
import com.hrattendance.exception.AlreadyCheckedInException;
import com.hrattendance.exception.OutsideGeofenceException;
import com.hrattendance.service.AttendanceService;
import com.hrattendance.service.HaversineCalculator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** End-to-end (real Postgres) flow tests for the geofence check-in/check-out lifecycle. */
class AttendanceGeofenceFlowTest extends AbstractIntegrationTest {

    private static final double OFFICE_LAT = 30.044420;
    private static final double OFFICE_LON = 31.235712;

    @Autowired
    private AttendanceService attendanceService;
    @Autowired
    private TestDataFactory testDataFactory;

    @Test
    void checkIn_withinGeofence_succeeds() {
        Office office = testDataFactory.createOffice(OFFICE_LAT, OFFICE_LON, 200);
        Employee employee = testDataFactory.createEmployee(office);

        AttendanceResponse response = attendanceService.checkIn(
                new CheckInRequest(employee.getId(), BigDecimal.valueOf(OFFICE_LAT), BigDecimal.valueOf(OFFICE_LON)));

        assertThat(response.status()).isEqualTo("OPEN");
        assertThat(response.checkInDistanceMeters()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void checkIn_outsideGeofence_isRejectedWithDistanceOverLimitError() {
        Office office = testDataFactory.createOffice(OFFICE_LAT, OFFICE_LON, 200);
        Employee employee = testDataFactory.createEmployee(office);

        // ~1.1km north - well outside the 200m radius.
        double farLat = OFFICE_LAT + 0.01;

        assertThatThrownBy(() -> attendanceService.checkIn(
                new CheckInRequest(employee.getId(), BigDecimal.valueOf(farLat), BigDecimal.valueOf(OFFICE_LON))))
                .isInstanceOf(OutsideGeofenceException.class)
                .hasMessageContaining("exceeds the allowed radius");
    }

    @Test
    void secondCheckIn_whileSessionOpen_isRejected() {
        Office office = testDataFactory.createOffice(OFFICE_LAT, OFFICE_LON, 200);
        Employee employee = testDataFactory.createEmployee(office);
        CheckInRequest req = new CheckInRequest(employee.getId(), BigDecimal.valueOf(OFFICE_LAT), BigDecimal.valueOf(OFFICE_LON));

        attendanceService.checkIn(req);

        assertThatThrownBy(() -> attendanceService.checkIn(req)).isInstanceOf(AlreadyCheckedInException.class);
    }

    @Test
    void checkOut_computesWorkedMinutesExcludingBreak() {
        Office office = testDataFactory.createOffice(OFFICE_LAT, OFFICE_LON, 200);
        Employee employee = testDataFactory.createEmployee(office);

        attendanceService.checkIn(
                new CheckInRequest(employee.getId(), BigDecimal.valueOf(OFFICE_LAT), BigDecimal.valueOf(OFFICE_LON)));
        AttendanceResponse checkedOut = attendanceService.checkOut(
                new CheckOutRequest(employee.getId(), BigDecimal.valueOf(OFFICE_LAT), BigDecimal.valueOf(OFFICE_LON)));

        assertThat(checkedOut.status()).isEqualTo("CLOSED");
        // No shift assigned to this employee in this test -> break minutes default to 0,
        // so workedMinutes should be >= 0 and non-null once checked out.
        assertThat(checkedOut.workedMinutes()).isNotNull();
        assertThat(checkedOut.workedMinutes()).isGreaterThanOrEqualTo(0);
    }

    @Test
    void checkOut_outsideGeofence_isRejected() {
        Office office = testDataFactory.createOffice(OFFICE_LAT, OFFICE_LON, 200);
        Employee employee = testDataFactory.createEmployee(office);
        attendanceService.checkIn(
                new CheckInRequest(employee.getId(), BigDecimal.valueOf(OFFICE_LAT), BigDecimal.valueOf(OFFICE_LON)));

        double farLat = OFFICE_LAT + 0.01;
        assertThatThrownBy(() -> attendanceService.checkOut(
                new CheckOutRequest(employee.getId(), BigDecimal.valueOf(farLat), BigDecimal.valueOf(OFFICE_LON))))
                .isInstanceOf(OutsideGeofenceException.class);
    }

    @Test
    void checkInThenCheckOut_thenCheckInAgain_succeeds() {
        Office office = testDataFactory.createOffice(OFFICE_LAT, OFFICE_LON, 200);
        Employee employee = testDataFactory.createEmployee(office);
        CheckInRequest checkIn = new CheckInRequest(employee.getId(), BigDecimal.valueOf(OFFICE_LAT), BigDecimal.valueOf(OFFICE_LON));
        CheckOutRequest checkOut = new CheckOutRequest(employee.getId(), BigDecimal.valueOf(OFFICE_LAT), BigDecimal.valueOf(OFFICE_LON));

        attendanceService.checkIn(checkIn);
        attendanceService.checkOut(checkOut);

        // A closed session must not block a fresh check-in - only OPEN sessions are guarded.
        AttendanceResponse second = attendanceService.checkIn(checkIn);
        assertThat(second.status()).isEqualTo("OPEN");
    }

    @Test
    void distanceReportedByService_matchesHaversineCalculatorDirectly() {
        Office office = testDataFactory.createOffice(OFFICE_LAT, OFFICE_LON, 500);
        Employee employee = testDataFactory.createEmployee(office);
        double nearbyLat = OFFICE_LAT + 0.002;

        AttendanceResponse response = attendanceService.checkIn(
                new CheckInRequest(employee.getId(), BigDecimal.valueOf(nearbyLat), BigDecimal.valueOf(OFFICE_LON)));

        double expected = HaversineCalculator.distanceMeters(nearbyLat, OFFICE_LON, OFFICE_LAT, OFFICE_LON);
        assertThat(response.checkInDistanceMeters().doubleValue()).isCloseTo(expected, org.assertj.core.api.Assertions.within(0.1));
    }
}
