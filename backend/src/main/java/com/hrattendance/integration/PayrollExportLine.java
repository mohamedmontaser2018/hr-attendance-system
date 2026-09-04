package com.hrattendance.integration;

import java.math.BigDecimal;

/** One row of a payroll-system export: an employee's worked hours and paid leave for a pay period. */
public record PayrollExportLine(
        String employeeCode,
        String employeeName,
        BigDecimal workedHours,
        BigDecimal paidLeaveDays,
        BigDecimal overtimeHours
) {
    public String toCsvRow() {
        return String.join(",",
                employeeCode,
                "\"" + employeeName.replace("\"", "\"\"") + "\"",
                workedHours.toPlainString(),
                paidLeaveDays.toPlainString(),
                overtimeHours.toPlainString());
    }
}
