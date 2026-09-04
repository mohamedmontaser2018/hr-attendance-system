package com.hrattendance.controller;

import com.hrattendance.dto.org.DepartmentRequest;
import com.hrattendance.dto.org.DepartmentResponse;
import com.hrattendance.dto.org.HolidayRequest;
import com.hrattendance.dto.org.HolidayResponse;
import com.hrattendance.dto.org.OfficeRequest;
import com.hrattendance.dto.org.OfficeResponse;
import com.hrattendance.dto.org.PositionRequest;
import com.hrattendance.dto.org.PositionResponse;
import com.hrattendance.dto.org.ShiftRequest;
import com.hrattendance.dto.org.ShiftResponse;
import com.hrattendance.service.OrgService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/org")
@RequiredArgsConstructor
public class OrgController {

    private final OrgService orgService;

    @PostMapping("/departments")
    @PreAuthorize("hasAuthority('ORG_MANAGE')")
    public DepartmentResponse createDepartment(@Valid @RequestBody DepartmentRequest request) {
        return orgService.createDepartment(request);
    }

    @GetMapping("/departments")
    public List<DepartmentResponse> listDepartments() {
        return orgService.listDepartments();
    }

    @PostMapping("/positions")
    @PreAuthorize("hasAuthority('ORG_MANAGE')")
    public PositionResponse createPosition(@Valid @RequestBody PositionRequest request) {
        return orgService.createPosition(request);
    }

    @GetMapping("/positions")
    public List<PositionResponse> listPositions() {
        return orgService.listPositions();
    }

    @PostMapping("/offices")
    @PreAuthorize("hasAuthority('ORG_MANAGE')")
    public OfficeResponse createOffice(@Valid @RequestBody OfficeRequest request) {
        return orgService.createOffice(request);
    }

    @GetMapping("/offices")
    public List<OfficeResponse> listOffices() {
        return orgService.listOffices();
    }

    @PostMapping("/shifts")
    @PreAuthorize("hasAuthority('ORG_MANAGE')")
    public ShiftResponse createShift(@Valid @RequestBody ShiftRequest request) {
        return orgService.createShift(request);
    }

    @GetMapping("/shifts")
    public List<ShiftResponse> listShifts() {
        return orgService.listShifts();
    }

    @PostMapping("/holidays")
    @PreAuthorize("hasAuthority('ORG_MANAGE')")
    public HolidayResponse createHoliday(@Valid @RequestBody HolidayRequest request) {
        return orgService.createHoliday(request);
    }

    @GetMapping("/holidays")
    public List<HolidayResponse> listHolidays() {
        return orgService.listHolidays();
    }
}
