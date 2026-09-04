package com.hrattendance.controller;

import com.hrattendance.dto.leave.LeaveDecisionRequest;
import com.hrattendance.dto.leave.LeaveRequestCreateRequest;
import com.hrattendance.dto.leave.LeaveRequestResponse;
import com.hrattendance.dto.leave.LeaveTypeRequest;
import com.hrattendance.dto.leave.LeaveTypeResponse;
import com.hrattendance.entity.LeaveType;
import com.hrattendance.mapper.LeaveMapper;
import com.hrattendance.repository.LeaveTypeRepository;
import com.hrattendance.security.SecurityUtils;
import com.hrattendance.service.LeaveService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/leave")
@RequiredArgsConstructor
public class LeaveController {

    private final LeaveService leaveService;
    private final LeaveTypeRepository leaveTypeRepository;
    private final LeaveMapper leaveMapper;

    @PostMapping("/types")
    @PreAuthorize("hasAuthority('ORG_MANAGE')")
    public LeaveTypeResponse createType(@Valid @RequestBody LeaveTypeRequest request) {
        LeaveType type = new LeaveType();
        type.setName(request.name());
        type.setCode(request.code());
        type.setDurationPolicy(request.durationPolicy());
        type.setPaid(request.paid());
        return leaveMapper.toResponse(leaveTypeRepository.save(type));
    }

    @GetMapping("/types")
    public List<LeaveTypeResponse> listTypes() {
        return leaveTypeRepository.findAll().stream().map(leaveMapper::toResponse).toList();
    }

    @PostMapping("/requests")
    @PreAuthorize("hasAuthority('LEAVE_REQUEST')")
    public LeaveRequestResponse request(@Valid @RequestBody LeaveRequestCreateRequest request) {
        return leaveService.request(request);
    }

    @PostMapping("/requests/{id}/approve")
    @PreAuthorize("hasAuthority('LEAVE_APPROVE')")
    public LeaveRequestResponse approve(@PathVariable Long id, @RequestBody(required = false) LeaveDecisionRequest request) {
        String comment = request != null ? request.comment() : null;
        return leaveService.approve(id, SecurityUtils.currentUserId(), comment);
    }

    @PostMapping("/requests/{id}/reject")
    @PreAuthorize("hasAuthority('LEAVE_APPROVE')")
    public LeaveRequestResponse reject(@PathVariable Long id, @RequestBody(required = false) LeaveDecisionRequest request) {
        String comment = request != null ? request.comment() : null;
        return leaveService.reject(id, SecurityUtils.currentUserId(), comment);
    }

    @PostMapping("/requests/{id}/cancel")
    @PreAuthorize("hasAuthority('LEAVE_REQUEST')")
    public LeaveRequestResponse cancel(@PathVariable Long id) {
        return leaveService.cancel(id);
    }

    @GetMapping("/requests/employee/{employeeId}")
    public List<LeaveRequestResponse> forEmployee(@PathVariable Long employeeId) {
        return leaveService.listForEmployee(employeeId);
    }

    @GetMapping("/requests")
    @PreAuthorize("hasAuthority('LEAVE_APPROVE')")
    public List<LeaveRequestResponse> search(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long employeeId,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return leaveService.search(status, employeeId, departmentId, from, to);
    }
}
