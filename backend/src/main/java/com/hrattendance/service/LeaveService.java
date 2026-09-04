package com.hrattendance.service;

import com.hrattendance.audit.AuditAction;
import com.hrattendance.audit.AuditService;
import com.hrattendance.dto.leave.LeaveRequestCreateRequest;
import com.hrattendance.dto.leave.LeaveRequestResponse;
import com.hrattendance.entity.Approval;
import com.hrattendance.entity.Employee;
import com.hrattendance.entity.LeaveRequest;
import com.hrattendance.entity.LeaveType;
import com.hrattendance.exception.InvalidStateTransitionException;
import com.hrattendance.exception.OverlappingLeaveException;
import com.hrattendance.exception.ResourceNotFoundException;
import com.hrattendance.mapper.LeaveMapper;
import com.hrattendance.notification.NotificationEvent;
import com.hrattendance.notification.NotificationService;
import com.hrattendance.repository.ApprovalRepository;
import com.hrattendance.repository.EmployeeRepository;
import com.hrattendance.repository.LeaveRequestRepository;
import com.hrattendance.repository.LeaveTypeRepository;
import com.hrattendance.repository.UserRepository;
import com.hrattendance.specification.LeaveRequestSpecifications;
import com.hrattendance.validation.DateRangeValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Centerpiece #2: overlap-safe leave approval + correct duration math.
 *
 * approve() never trusts an in-memory "does this overlap another approved
 * leave" SELECT before flipping status to APPROVED - two concurrent
 * transactions could both pass that check before either commits. Instead it
 * always attempts the status UPDATE and lets Postgres decide: the exclusion
 * constraint excl_leave_overlap (see V5__leave_and_overtime.sql) guarantees
 * no two APPROVED rows for the same employee can ever have overlapping
 * [start_date, end_date] ranges, evaluated atomically against concurrent
 * updates the same way a unique index is. saveAndFlush forces the UPDATE to
 * happen synchronously here so a real exclusion violation surfaces and is
 * translated into a typed 409 OverlappingLeaveException.
 *
 * Duration math (LeaveDurationCalculator) is applied once at request time
 * and stored, so WORKING_DAYS leave (weekends/holidays excluded) and
 * CALENDAR_DAYS leave (every day counted) are computed precisely and
 * consistently regardless of when the request is later approved.
 */
@Service
@RequiredArgsConstructor
public class LeaveService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final LeaveTypeRepository leaveTypeRepository;
    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final ApprovalRepository approvalRepository;
    private final LeaveDurationCalculator durationCalculator;
    private final LeaveMapper mapper;
    private final AuditService auditService;
    private final NotificationService notificationService;

    @Transactional
    public LeaveRequestResponse request(LeaveRequestCreateRequest request) {
        Employee employee = employeeRepository.findById(request.employeeId())
                .orElseThrow(() -> new ResourceNotFoundException("Employee " + request.employeeId() + " not found"));
        LeaveType leaveType = leaveTypeRepository.findById(request.leaveTypeId())
                .orElseThrow(() -> new ResourceNotFoundException("Leave type " + request.leaveTypeId() + " not found"));

        DateRangeValidator.requireEndNotBeforeStart(request.startDate(), request.endDate(), "leave request");

        LeaveRequest leave = new LeaveRequest();
        leave.setEmployee(employee);
        leave.setLeaveType(leaveType);
        leave.setStartDate(request.startDate());
        leave.setEndDate(request.endDate());
        leave.setDurationDays(durationCalculator.calculate(request.startDate(), request.endDate(), leaveType));
        leave.setReason(request.reason());
        leave.setStatus(LeaveRequest.STATUS_PENDING);

        leave = leaveRequestRepository.save(leave);
        auditService.record("leave_requests", leave.getId(), AuditAction.LEAVE_REQUESTED, null,
                leave.getStartDate() + " to " + leave.getEndDate() + " (" + leave.getDurationDays() + "d)");
        return mapper.toResponse(leave);
    }

    @Transactional
    public LeaveRequestResponse approve(Long leaveRequestId, Long approverUserId, String comment) {
        LeaveRequest leave = leaveRequestRepository.findById(leaveRequestId)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request " + leaveRequestId + " not found"));
        if (!LeaveRequest.STATUS_PENDING.equals(leave.getStatus())) {
            throw new InvalidStateTransitionException(
                    "Leave request " + leaveRequestId + " is not pending (status=" + leave.getStatus() + ")");
        }

        leave.setStatus(LeaveRequest.STATUS_APPROVED);
        try {
            leave = leaveRequestRepository.saveAndFlush(leave);
        } catch (DataIntegrityViolationException e) {
            throw new OverlappingLeaveException(leave.getEmployee().getId());
        }

        recordApproval(leaveRequestId, approverUserId, Approval.DECISION_APPROVED, comment);
        auditService.record("leave_requests", leave.getId(), AuditAction.LEAVE_APPROVED, "PENDING", "APPROVED");
        notifyDecision(leave, true);
        return mapper.toResponse(leave);
    }

    @Transactional
    public LeaveRequestResponse reject(Long leaveRequestId, Long approverUserId, String comment) {
        LeaveRequest leave = leaveRequestRepository.findById(leaveRequestId)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request " + leaveRequestId + " not found"));
        if (!LeaveRequest.STATUS_PENDING.equals(leave.getStatus())) {
            throw new InvalidStateTransitionException(
                    "Leave request " + leaveRequestId + " is not pending (status=" + leave.getStatus() + ")");
        }

        leave.setStatus(LeaveRequest.STATUS_REJECTED);
        leave = leaveRequestRepository.save(leave);

        recordApproval(leaveRequestId, approverUserId, Approval.DECISION_REJECTED, comment);
        auditService.record("leave_requests", leave.getId(), AuditAction.LEAVE_REJECTED, "PENDING", "REJECTED");
        notifyDecision(leave, false);
        return mapper.toResponse(leave);
    }

    @Transactional
    public LeaveRequestResponse cancel(Long leaveRequestId) {
        LeaveRequest leave = leaveRequestRepository.findById(leaveRequestId)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request " + leaveRequestId + " not found"));
        if (!LeaveRequest.STATUS_PENDING.equals(leave.getStatus())) {
            throw new InvalidStateTransitionException(
                    "Leave request " + leaveRequestId + " can only be cancelled while pending (status=" + leave.getStatus() + ")");
        }
        leave.setStatus(LeaveRequest.STATUS_CANCELLED);
        leave = leaveRequestRepository.save(leave);
        auditService.record("leave_requests", leave.getId(), AuditAction.LEAVE_CANCELLED, "PENDING", "CANCELLED");
        return mapper.toResponse(leave);
    }

    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> listForEmployee(Long employeeId) {
        return leaveRequestRepository.findByEmployeeId(employeeId).stream().map(mapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> listAll() {
        return leaveRequestRepository.findAll().stream().map(mapper::toResponse).toList();
    }

    /** Filtered leave request search (approvals queue / HR screen) built from LeaveRequestSpecifications. */
    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> search(String status, Long employeeId, Long departmentId, LocalDate from, LocalDate to) {
        Specification<LeaveRequest> spec = Specification
                .where(LeaveRequestSpecifications.hasStatus(status))
                .and(LeaveRequestSpecifications.forEmployee(employeeId))
                .and(LeaveRequestSpecifications.forDepartment(departmentId))
                .and(LeaveRequestSpecifications.overlaps(from, to));
        return leaveRequestRepository.findAll(spec).stream().map(mapper::toResponse).toList();
    }

    private void recordApproval(Long leaveRequestId, Long approverUserId, String decision, String comment) {
        Approval approval = new Approval();
        approval.setApprovableType(Approval.TYPE_LEAVE_REQUEST);
        approval.setApprovableId(leaveRequestId);
        approval.setApproverUser(userRepository.getReferenceById(approverUserId));
        approval.setDecision(decision);
        approval.setComment(comment);
        approvalRepository.save(approval);
    }

    private void notifyDecision(LeaveRequest leave, boolean approved) {
        Long employeeUserId = leave.getEmployee().getUser() != null ? leave.getEmployee().getUser().getId() : null;
        notificationService.notify(NotificationEvent.leaveDecision(employeeUserId, approved, leave.getLeaveType().getName()));
    }
}
