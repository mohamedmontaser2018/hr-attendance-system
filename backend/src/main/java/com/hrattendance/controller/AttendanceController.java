package com.hrattendance.controller;

import com.hrattendance.dto.attendance.AttendanceResponse;
import com.hrattendance.dto.attendance.CheckInRequest;
import com.hrattendance.dto.attendance.CheckOutRequest;
import com.hrattendance.service.AttendanceService;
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
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;

    @PostMapping("/check-in")
    @PreAuthorize("hasAuthority('ATTENDANCE_SELF')")
    public AttendanceResponse checkIn(@Valid @RequestBody CheckInRequest request) {
        return attendanceService.checkIn(request);
    }

    @PostMapping("/check-out")
    @PreAuthorize("hasAuthority('ATTENDANCE_SELF')")
    public AttendanceResponse checkOut(@Valid @RequestBody CheckOutRequest request) {
        return attendanceService.checkOut(request);
    }

    @GetMapping("/employee/{employeeId}/current")
    public AttendanceResponse current(@PathVariable Long employeeId) {
        return attendanceService.currentStatus(employeeId);
    }

    @GetMapping("/employee/{employeeId}/history")
    public List<AttendanceResponse> history(
            @PathVariable Long employeeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return attendanceService.history(employeeId, from, to);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ATTENDANCE_VIEW_ALL')")
    public List<AttendanceResponse> search(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return attendanceService.search(status, departmentId, from, to);
    }
}
