import { apiFetch } from "@/services/apiClient";
import { AttendanceSummaryDto } from "@/types/api";

export function attendanceSummary(from: string, to: string): Promise<AttendanceSummaryDto[]> {
  return apiFetch<AttendanceSummaryDto[]>(`/api/reports/attendance-summary?from=${from}&to=${to}`);
}

export function payrollExportCsv(from: string, to: string): Promise<string> {
  return apiFetch<string>(`/api/reports/payroll-export?from=${from}&to=${to}`, { raw: true });
}
