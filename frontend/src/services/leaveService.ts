import { apiFetch } from "@/services/apiClient";
import { LeaveRequestResponse, LeaveTypeResponse } from "@/types/api";

export function listLeaveTypes(): Promise<LeaveTypeResponse[]> {
  return apiFetch<LeaveTypeResponse[]>("/api/leave/types");
}

export function requestLeave(
  employeeId: number,
  leaveTypeId: number,
  startDate: string,
  endDate: string,
  reason: string
): Promise<LeaveRequestResponse> {
  return apiFetch<LeaveRequestResponse>("/api/leave/requests", {
    method: "POST",
    body: { employeeId, leaveTypeId, startDate, endDate, reason },
  });
}

export function approveLeave(id: number, comment?: string): Promise<LeaveRequestResponse> {
  return apiFetch<LeaveRequestResponse>(`/api/leave/requests/${id}/approve`, { method: "POST", body: { comment } });
}

export function rejectLeave(id: number, comment?: string): Promise<LeaveRequestResponse> {
  return apiFetch<LeaveRequestResponse>(`/api/leave/requests/${id}/reject`, { method: "POST", body: { comment } });
}

export function cancelLeave(id: number): Promise<LeaveRequestResponse> {
  return apiFetch<LeaveRequestResponse>(`/api/leave/requests/${id}/cancel`, { method: "POST" });
}

export function leaveForEmployee(employeeId: number): Promise<LeaveRequestResponse[]> {
  return apiFetch<LeaveRequestResponse[]>(`/api/leave/requests/employee/${employeeId}`);
}

export function searchLeave(status?: string): Promise<LeaveRequestResponse[]> {
  const query = status ? `?status=${status}` : "";
  return apiFetch<LeaveRequestResponse[]>(`/api/leave/requests${query}`);
}
