package com.hrattendance.controller;

import com.hrattendance.integration.PayrollExportService;
import com.hrattendance.reporting.AttendanceSummaryDto;
import com.hrattendance.reporting.ReportingService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportingController {

    private final ReportingService reportingService;
    private final PayrollExportService payrollExportService;

    @GetMapping("/attendance-summary")
    @PreAuthorize("hasAuthority('REPORT_VIEW')")
    public List<AttendanceSummaryDto> attendanceSummary(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return reportingService.monthlySummary(from, to);
    }

    @GetMapping(value = "/payroll-export", produces = MediaType.TEXT_PLAIN_VALUE)
    @PreAuthorize("hasAuthority('REPORT_VIEW')")
    public String payrollExport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return payrollExportService.buildCsv(from, to);
    }
}
