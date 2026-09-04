import { apiFetch } from "@/services/apiClient";
import { OvertimeRequestResponse } from "@/types/api";

export function requestOvertime(
  employeeId: number,
  workDate: string,
  hours: number,
  reason: string
): Promise<OvertimeRequestResponse> {
  return apiFetch<OvertimeRequestResponse>("/api/overtime/requests", {
    method: "POST",
    body: { employeeId, workDate, hours, reason },
  });
}

export function approveOvertime(id: number, comment?: string): Promise<OvertimeRequestResponse> {
  return apiFetch<OvertimeRequestResponse>(`/api/overtime/requests/${id}/approve`, {
    method: "POST",
    body: { comment },
  });
}

export function rejectOvertime(id: number, comment?: string): Promise<OvertimeRequestResponse> {
  return apiFetch<OvertimeRequestResponse>(`/api/overtime/requests/${id}/reject`, {
    method: "POST",
    body: { comment },
  });
}

export function overtimeForEmployee(employeeId: number): Promise<OvertimeRequestResponse[]> {
  return apiFetch<OvertimeRequestResponse[]>(`/api/overtime/requests/employee/${employeeId}`);
}

export function listAllOvertime(): Promise<OvertimeRequestResponse[]> {
  return apiFetch<OvertimeRequestResponse[]>("/api/overtime/requests");
}
