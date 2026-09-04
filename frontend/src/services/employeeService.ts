import { apiFetch } from "@/services/apiClient";
import { EmployeeResponse } from "@/types/api";

export function getEmployeeByUserId(userId: number): Promise<EmployeeResponse> {
  return apiFetch<EmployeeResponse>(`/api/employees/by-user/${userId}`);
}

export function listEmployees(): Promise<EmployeeResponse[]> {
  return apiFetch<EmployeeResponse[]>("/api/employees");
}
