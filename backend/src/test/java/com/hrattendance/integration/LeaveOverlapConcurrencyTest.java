package com.hrattendance.integration;

import com.hrattendance.dto.leave.LeaveRequestCreateRequest;
import com.hrattendance.dto.leave.LeaveRequestResponse;
import com.hrattendance.entity.Employee;
import com.hrattendance.entity.LeaveType;
import com.hrattendance.entity.Office;
import com.hrattendance.exception.InvalidStateTransitionException;
import com.hrattendance.exception.OverlappingLeaveException;
import com.hrattendance.service.LeaveService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Centerpiece #2: fires TWO truly concurrent approval attempts at two
 * PENDING leave requests for the SAME employee whose date ranges overlap,
 * and asserts exactly one approval wins. Both threads block on a
 * CountDownLatch so their guarded status UPDATEs land as close together as
 * physically possible, then race against the real Postgres database's
 * excl_leave_overlap exclusion constraint (see V5__leave_and_overtime.sql
 * and LeaveService#approve) - not a simulated race, the actual database
 * constraint under actual concurrent load.
 */
class LeaveOverlapConcurrencyTest extends AbstractIntegrationTest {

    @Autowired
    private LeaveService leaveService;
    @Autowired
    private TestDataFactory testDataFactory;

    @Test
    void twoConcurrentApprovalsOfOverlappingLeave_exactlyOneWins() throws Exception {
        Office office = testDataFactory.createOffice(30.0, 31.0, 200);
        Employee employee = testDataFactory.createEmployee(office);
        LeaveType leaveType = testDataFactory.createLeaveType(LeaveType.POLICY_CALENDAR_DAYS);
        Long approverId = testDataFactory.adminUserId();

        LocalDate startA = LocalDate.now().plusDays(30);
        LocalDate endA = startA.plusDays(5);
        LocalDate startB = startA.plusDays(2); // overlaps A
        LocalDate endB = startB.plusDays(5);

        LeaveRequestResponse leaveA = leaveService.request(
                new LeaveRequestCreateRequest(employee.getId(), leaveType.getId(), startA, endA, "Trip A"));
        LeaveRequestResponse leaveB = leaveService.request(
                new LeaveRequestCreateRequest(employee.getId(), leaveType.getId(), startB, endB, "Trip B"));

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch go = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Future<Result> resultA = pool.submit(() -> attemptApprove(leaveA.id(), approverId, ready, go));
            Future<Result> resultB = pool.submit(() -> attemptApprove(leaveB.id(), approverId, ready, go));

            ready.await(5, TimeUnit.SECONDS);
            go.countDown();

            Result a = resultA.get(10, TimeUnit.SECONDS);
            Result b = resultB.get(10, TimeUnit.SECONDS);

            long successes = List.of(a, b).stream().filter(r -> r.success).count();
            assertThat(successes).as("exactly one of two overlapping approvals should win").isEqualTo(1);

            Result rejected = a.success ? b : a;
            assertThat(rejected.exception).isInstanceOf(OverlappingLeaveException.class);
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void sequentialApproval_secondOverlappingRequestIsRejected() {
        Office office = testDataFactory.createOffice(30.0, 31.0, 200);
        Employee employee = testDataFactory.createEmployee(office);
        LeaveType leaveType = testDataFactory.createLeaveType(LeaveType.POLICY_CALENDAR_DAYS);
        Long approverId = testDataFactory.adminUserId();

        LocalDate startA = LocalDate.now().plusDays(60);
        LocalDate endA = startA.plusDays(3);
        LocalDate startB = startA.plusDays(1); // overlaps A
        LocalDate endB = startB.plusDays(3);

        LeaveRequestResponse leaveA = leaveService.request(
                new LeaveRequestCreateRequest(employee.getId(), leaveType.getId(), startA, endA, "First"));
        LeaveRequestResponse leaveB = leaveService.request(
                new LeaveRequestCreateRequest(employee.getId(), leaveType.getId(), startB, endB, "Second"));

        LeaveRequestResponse approved = leaveService.approve(leaveA.id(), approverId, "ok");
        assertThat(approved.status()).isEqualTo("APPROVED");

        assertThatThrownBy(() -> leaveService.approve(leaveB.id(), approverId, "ok"))
                .isInstanceOf(OverlappingLeaveException.class);
    }

    @Test
    void nonOverlappingLeaveRequests_bothApprovable() {
        Office office = testDataFactory.createOffice(30.0, 31.0, 200);
        Employee employee = testDataFactory.createEmployee(office);
        LeaveType leaveType = testDataFactory.createLeaveType(LeaveType.POLICY_CALENDAR_DAYS);
        Long approverId = testDataFactory.adminUserId();

        LocalDate startA = LocalDate.now().plusDays(90);
        LocalDate endA = startA.plusDays(2);
        LocalDate startB = endA.plusDays(5); // no overlap
        LocalDate endB = startB.plusDays(2);

        LeaveRequestResponse leaveA = leaveService.request(
                new LeaveRequestCreateRequest(employee.getId(), leaveType.getId(), startA, endA, "First"));
        LeaveRequestResponse leaveB = leaveService.request(
                new LeaveRequestCreateRequest(employee.getId(), leaveType.getId(), startB, endB, "Second"));

        assertThat(leaveService.approve(leaveA.id(), approverId, null).status()).isEqualTo("APPROVED");
        assertThat(leaveService.approve(leaveB.id(), approverId, null).status()).isEqualTo("APPROVED");
    }

    @Test
    void approvingAlreadyDecidedRequest_isRejected() {
        Office office = testDataFactory.createOffice(30.0, 31.0, 200);
        Employee employee = testDataFactory.createEmployee(office);
        LeaveType leaveType = testDataFactory.createLeaveType(LeaveType.POLICY_CALENDAR_DAYS);
        Long approverId = testDataFactory.adminUserId();

        LeaveRequestResponse leave = leaveService.request(new LeaveRequestCreateRequest(
                employee.getId(), leaveType.getId(), LocalDate.now().plusDays(120), LocalDate.now().plusDays(122), "x"));
        leaveService.approve(leave.id(), approverId, null);

        assertThatThrownBy(() -> leaveService.approve(leave.id(), approverId, null))
                .isInstanceOf(InvalidStateTransitionException.class);
    }

    private Result attemptApprove(Long leaveRequestId, Long approverId, CountDownLatch ready, CountDownLatch go) {
        try {
            ready.countDown();
            go.await();
            LeaveRequestResponse response = leaveService.approve(leaveRequestId, approverId, "concurrent test");
            return new Result(true, response, null);
        } catch (Exception e) {
            return new Result(false, null, e);
        }
    }

    private record Result(boolean success, LeaveRequestResponse response, Exception exception) {
    }
}
