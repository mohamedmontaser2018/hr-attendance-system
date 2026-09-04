package com.hrattendance.integration;

import com.hrattendance.dto.attendance.AttendanceResponse;
import com.hrattendance.dto.attendance.CheckInRequest;
import com.hrattendance.entity.Attendance;
import com.hrattendance.entity.Employee;
import com.hrattendance.entity.Office;
import com.hrattendance.exception.AlreadyCheckedInException;
import com.hrattendance.repository.AttendanceRepository;
import com.hrattendance.service.AttendanceService;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Centerpiece #1 (part 2): fires TWO (and then N) truly concurrent
 * check-in attempts for the SAME employee and asserts exactly one wins.
 * Both/all threads block on a CountDownLatch so they submit their guarded
 * insert as close together as physically possible, then race against the
 * real Postgres database - this is not a simulated race, it is the actual
 * concurrency primitive (the partial unique index
 * uq_attendance_open_per_employee, enforced via AttendanceService#checkIn's
 * saveAndFlush + DataIntegrityViolationException translation) under actual
 * concurrent load.
 */
class AttendanceCheckInConcurrencyTest extends AbstractIntegrationTest {

    private static final double OFFICE_LAT = 30.044420;
    private static final double OFFICE_LON = 31.235712;

    @Autowired
    private AttendanceService attendanceService;
    @Autowired
    private AttendanceRepository attendanceRepository;
    @Autowired
    private TestDataFactory testDataFactory;

    @Test
    void twoConcurrentCheckIns_exactlyOneWins() throws Exception {
        Office office = testDataFactory.createOffice(OFFICE_LAT, OFFICE_LON, 200);
        Employee employee = testDataFactory.createEmployee(office);

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch go = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(2);

        try {
            Future<Result> resultA = pool.submit(() -> attemptCheckIn(employee.getId(), ready, go));
            Future<Result> resultB = pool.submit(() -> attemptCheckIn(employee.getId(), ready, go));

            ready.await(5, TimeUnit.SECONDS);
            go.countDown();

            Result a = resultA.get(10, TimeUnit.SECONDS);
            Result b = resultB.get(10, TimeUnit.SECONDS);

            long successes = List.of(a, b).stream().filter(r -> r.success).count();
            long rejections = List.of(a, b).stream().filter(r -> !r.success).count();

            assertThat(successes).as("exactly one concurrent check-in should win").isEqualTo(1);
            assertThat(rejections).isEqualTo(1);

            Result rejected = a.success ? b : a;
            assertThat(rejected.exception).isInstanceOf(AlreadyCheckedInException.class);

            long openSessions = attendanceRepository.findAll().stream()
                    .filter(att -> att.getEmployee().getId().equals(employee.getId()))
                    .filter(att -> Attendance.STATUS_OPEN.equals(att.getStatus()))
                    .count();
            assertThat(openSessions).as("employee must end up with exactly one OPEN session, never zero or two").isEqualTo(1);
        } finally {
            pool.shutdownNow();
        }
    }

    /** Higher-load variant: N=6 threads race to check in the same employee. Still exactly one must win. */
    @RepeatedTest(2)
    void manyConcurrentCheckIns_exactlyOneWins() throws Exception {
        Office office = testDataFactory.createOffice(OFFICE_LAT, OFFICE_LON, 200);
        Employee employee = testDataFactory.createEmployee(office);
        int contenders = 6;

        CountDownLatch ready = new CountDownLatch(contenders);
        CountDownLatch go = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(contenders);
        try {
            List<Future<Result>> futures = IntStream.range(0, contenders)
                    .mapToObj(i -> pool.submit(() -> attemptCheckIn(employee.getId(), ready, go)))
                    .toList();

            ready.await(5, TimeUnit.SECONDS);
            go.countDown();

            AtomicInteger successCount = new AtomicInteger();
            for (Future<Result> f : futures) {
                Result r = f.get(10, TimeUnit.SECONDS);
                if (r.success) {
                    successCount.incrementAndGet();
                } else {
                    assertThat(r.exception).isInstanceOf(AlreadyCheckedInException.class);
                }
            }
            assertThat(successCount.get()).isEqualTo(1);
        } finally {
            pool.shutdownNow();
        }
    }

    private Result attemptCheckIn(Long employeeId, CountDownLatch ready, CountDownLatch go) {
        try {
            ready.countDown();
            go.await();
            AttendanceResponse response = attendanceService.checkIn(
                    new CheckInRequest(employeeId, BigDecimal.valueOf(OFFICE_LAT), BigDecimal.valueOf(OFFICE_LON)));
            return new Result(true, response, null);
        } catch (Exception e) {
            return new Result(false, null, e);
        }
    }

    private record Result(boolean success, AttendanceResponse response, Exception exception) {
    }
}
