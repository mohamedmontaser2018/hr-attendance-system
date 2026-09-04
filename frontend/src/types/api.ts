export interface ApiErrorBody {
  status: number;
  code: string;
  message: string;
  details?: string[];
}

export interface LoginResponse {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  userId: number;
  username: string;
  fullName: string;
  roles: string[];
  permissions: string[];
}

export interface EmployeeResponse {
  id: number;
  employeeCode: string;
  userId: number | null;
  firstName: string;
  lastName: string;
  email: string;
  phone: string | null;
  departmentId: number;
  departmentName: string;
  positionId: number;
  positionTitle: string;
  officeId: number;
  officeName: string;
  managerId: number | null;
  managerName: string | null;
  hireDate: string;
  employmentStatus: string;
  status: string;
}

export interface AttendanceResponse {
  id: number;
  employeeId: number;
  employeeName: string;
  officeId: number;
  officeName: string;
  workDate: string;
  checkInAt: string | null;
  checkInDistanceMeters: number | null;
  checkOutAt: string | null;
  checkOutDistanceMeters: number | null;
  breakMinutes: number | null;
  workedMinutes: number | null;
  status: string;
}

export interface LeaveTypeResponse {
  id: number;
  name: string;
  code: string;
  durationPolicy: string;
  paid: boolean;
  status: string;
}

export interface LeaveRequestResponse {
  id: number;
  employeeId: number;
  employeeName: string;
  leaveTypeId: number;
  leaveTypeName: string;
  startDate: string;
  endDate: string;
  durationDays: number;
  reason: string | null;
  status: string;
}

export interface OvertimeRequestResponse {
  id: number;
  employeeId: number;
  employeeName: string;
  workDate: string;
  hours: number;
  reason: string | null;
  status: string;
}

export interface AttendanceSummaryDto {
  employeeId: number;
  employeeName: string;
  daysPresent: number;
  totalWorkedMinutes: number;
  approvedLeaveDays: number;
}
