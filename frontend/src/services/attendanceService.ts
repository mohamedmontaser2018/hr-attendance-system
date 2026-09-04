import { apiFetch } from "@/services/apiClient";
import { AttendanceResponse } from "@/types/api";

export function checkIn(employeeId: number, latitude: number, longitude: number): Promise<AttendanceResponse> {
  return apiFetch<AttendanceResponse>("/api/attendance/check-in", {
    method: "POST",
    body: { employeeId, latitude, longitude },
  });
}

export function checkOut(employeeId: number, latitude: number, longitude: number): Promise<AttendanceResponse> {
  return apiFetch<AttendanceResponse>("/api/attendance/check-out", {
    method: "POST",
    body: { employeeId, latitude, longitude },
  });
}

export function currentStatus(employeeId: number): Promise<AttendanceResponse | undefined> {
  return apiFetch<AttendanceResponse | undefined>(`/api/attendance/employee/${employeeId}/current`);
}

export function history(employeeId: number, from: string, to: string): Promise<AttendanceResponse[]> {
  return apiFetch<AttendanceResponse[]>(`/api/attendance/employee/${employeeId}/history?from=${from}&to=${to}`);
}
