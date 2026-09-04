package com.hrattendance.controller;

import com.hrattendance.dto.leave.LeaveDecisionRequest;
import com.hrattendance.dto.leave.OvertimeRequestCreateRequest;
import com.hrattendance.dto.leave.OvertimeRequestResponse;
import com.hrattendance.security.SecurityUtils;
import com.hrattendance.service.OvertimeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/overtime")
@RequiredArgsConstructor
public class OvertimeController {

    private final OvertimeService overtimeService;

    @PostMapping("/requests")
    @PreAuthorize("hasAuthority('OVERTIME_REQUEST')")
    public OvertimeRequestResponse request(@Valid @RequestBody OvertimeRequestCreateRequest request) {
        return overtimeService.request(request);
    }

    @PostMapping("/requests/{id}/approve")
    @PreAuthorize("hasAuthority('OVERTIME_APPROVE')")
    public OvertimeRequestResponse approve(@PathVariable Long id, @RequestBody(required = false) LeaveDecisionRequest request) {
        String comment = request != null ? request.comment() : null;
        return overtimeService.approve(id, SecurityUtils.currentUserId(), comment);
    }

    @PostMapping("/requests/{id}/reject")
    @PreAuthorize("hasAuthority('OVERTIME_APPROVE')")
    public OvertimeRequestResponse reject(@PathVariable Long id, @RequestBody(required = false) LeaveDecisionRequest request) {
        String comment = request != null ? request.comment() : null;
        return overtimeService.reject(id, SecurityUtils.currentUserId(), comment);
    }

    @GetMapping("/requests/employee/{employeeId}")
    public List<OvertimeRequestResponse> forEmployee(@PathVariable Long employeeId) {
        return overtimeService.listForEmployee(employeeId);
    }

    @GetMapping("/requests")
    @PreAuthorize("hasAuthority('OVERTIME_APPROVE')")
    public List<OvertimeRequestResponse> listAll() {
        return overtimeService.listAll();
    }
}
