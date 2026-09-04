package com.hrattendance.service;

import com.hrattendance.audit.AuditAction;
import com.hrattendance.audit.AuditService;
import com.hrattendance.dto.leave.OvertimeRequestCreateRequest;
import com.hrattendance.dto.leave.OvertimeRequestResponse;
import com.hrattendance.entity.Approval;
import com.hrattendance.entity.Employee;
import com.hrattendance.entity.OvertimeRequest;
import com.hrattendance.exception.InvalidStateTransitionException;
import com.hrattendance.exception.ResourceNotFoundException;
import com.hrattendance.mapper.LeaveMapper;
import com.hrattendance.notification.NotificationEvent;
import com.hrattendance.notification.NotificationService;
import com.hrattendance.repository.ApprovalRepository;
import com.hrattendance.repository.EmployeeRepository;
import com.hrattendance.repository.OvertimeRequestRepository;
import com.hrattendance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OvertimeService {

    private final OvertimeRequestRepository overtimeRequestRepository;
    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final ApprovalRepository approvalRepository;
    private final LeaveMapper mapper;
    private final AuditService auditService;
    private final NotificationService notificationService;

    @Transactional
    public OvertimeRequestResponse request(OvertimeRequestCreateRequest request) {
        Employee employee = employeeRepository.findById(request.employeeId())
                .orElseThrow(() -> new ResourceNotFoundException("Employee " + request.employeeId() + " not found"));

        OvertimeRequest overtime = new OvertimeRequest();
        overtime.setEmployee(employee);
        overtime.setWorkDate(request.workDate());
        overtime.setHours(request.hours());
        overtime.setReason(request.reason());
        overtime.setStatus(OvertimeRequest.STATUS_PENDING);
        overtime = overtimeRequestRepository.save(overtime);

        auditService.record("overtime_requests", overtime.getId(), AuditAction.OVERTIME_REQUESTED, null,
                overtime.getWorkDate() + " (" + overtime.getHours() + "h)");
        return mapper.toResponse(overtime);
    }

    @Transactional
    public OvertimeRequestResponse approve(Long id, Long approverUserId, String comment) {
        return decide(id, approverUserId, comment, true);
    }

    @Transactional
    public OvertimeRequestResponse reject(Long id, Long approverUserId, String comment) {
        return decide(id, approverUserId, comment, false);
    }

    private OvertimeRequestResponse decide(Long id, Long approverUserId, String comment, boolean approved) {
        OvertimeRequest overtime = overtimeRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Overtime request " + id + " not found"));
        if (!OvertimeRequest.STATUS_PENDING.equals(overtime.getStatus())) {
            throw new InvalidStateTransitionException(
                    "Overtime request " + id + " is not pending (status=" + overtime.getStatus() + ")");
        }
        overtime.setStatus(approved ? OvertimeRequest.STATUS_APPROVED : OvertimeRequest.STATUS_REJECTED);
        overtime = overtimeRequestRepository.save(overtime);

        Approval approval = new Approval();
        approval.setApprovableType(Approval.TYPE_OVERTIME_REQUEST);
        approval.setApprovableId(id);
        approval.setApproverUser(userRepository.getReferenceById(approverUserId));
        approval.setDecision(approved ? Approval.DECISION_APPROVED : Approval.DECISION_REJECTED);
        approval.setComment(comment);
        approvalRepository.save(approval);

        auditService.record("overtime_requests", overtime.getId(),
                approved ? AuditAction.OVERTIME_APPROVED : AuditAction.OVERTIME_REJECTED, "PENDING", overtime.getStatus());

        Long employeeUserId = overtime.getEmployee().getUser() != null ? overtime.getEmployee().getUser().getId() : null;
        notificationService.notify(NotificationEvent.overtimeDecision(employeeUserId, approved));
        return mapper.toResponse(overtime);
    }

    @Transactional(readOnly = true)
    public List<OvertimeRequestResponse> listForEmployee(Long employeeId) {
        return overtimeRequestRepository.findByEmployeeId(employeeId).stream().map(mapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<OvertimeRequestResponse> listAll() {
        return overtimeRequestRepository.findAll().stream().map(mapper::toResponse).toList();
    }
}
