import 'package:flutter_test/flutter_test.dart';
import 'package:mobile/features/attendance/domain/attendance.dart';
import 'package:mobile/features/authentication/domain/auth_session.dart';
import 'package:mobile/features/leave/domain/leave_request.dart';
import 'package:mobile/features/overtime/domain/overtime_request.dart';

void main() {
  group('Attendance.fromJson', () {
    test('parses an open attendance record with a check-in distance', () {
      final attendance = Attendance.fromJson({
        'id': 1,
        'employeeId': 3,
        'employeeName': 'Amina Employee',
        'officeId': 1,
        'officeName': 'Cairo HQ',
        'workDate': '2026-08-20',
        'checkInAt': '2026-08-20T09:02:00',
        'checkInDistanceMeters': 42.5,
        'checkOutAt': null,
        'checkOutDistanceMeters': null,
        'breakMinutes': 60,
        'workedMinutes': null,
        'status': 'OPEN',
      });

      expect(attendance.isOpen, isTrue);
      expect(attendance.employeeName, 'Amina Employee');
      expect(attendance.checkInDistanceMeters, 42.5);
      expect(attendance.checkOutAt, isNull);
    });

    test('a closed record has both check-in and check-out plus worked minutes', () {
      final attendance = Attendance.fromJson({
        'id': 2,
        'employeeId': 3,
        'employeeName': 'Amina Employee',
        'officeId': 1,
        'officeName': 'Cairo HQ',
        'workDate': '2026-08-19',
        'checkInAt': '2026-08-19T09:00:00',
        'checkInDistanceMeters': 10.0,
        'checkOutAt': '2026-08-19T17:05:00',
        'checkOutDistanceMeters': 12.0,
        'breakMinutes': 60,
        'workedMinutes': 425,
        'status': 'CLOSED',
      });

      expect(attendance.isOpen, isFalse);
      expect(attendance.workedMinutes, 425);
    });
  });

  group('LeaveRequest.fromJson', () {
    test('parses duration and pending status', () {
      final request = LeaveRequest.fromJson({
        'id': 5,
        'employeeId': 3,
        'employeeName': 'Amina Employee',
        'leaveTypeId': 1,
        'leaveTypeName': 'Annual Leave',
        'startDate': '2026-09-01',
        'endDate': '2026-09-03',
        'durationDays': 3.0,
        'reason': 'Family trip',
        'status': 'PENDING',
      });

      expect(request.isPending, isTrue);
      expect(request.durationDays, 3.0);
      expect(request.leaveTypeName, 'Annual Leave');
    });
  });

  group('OvertimeRequest.fromJson', () {
    test('parses hours and status', () {
      final request = OvertimeRequest.fromJson({
        'id': 7,
        'employeeId': 3,
        'employeeName': 'Amina Employee',
        'workDate': '2026-08-15',
        'hours': 2.5,
        'reason': 'Release deployment',
        'status': 'APPROVED',
      });

      expect(request.isPending, isFalse);
      expect(request.hours, 2.5);
    });
  });

  group('AuthSession permission helpers', () {
    test('an EMPLOYEE has none of the manager/finance-style permissions', () {
      const session = AuthSession(
        userId: 3,
        username: 'employee1',
        fullName: 'Amina Employee',
        roles: ['EMPLOYEE'],
        permissions: ['ATTENDANCE_SELF', 'LEAVE_REQUEST', 'OVERTIME_REQUEST'],
        employeeId: 3,
      );

      expect(session.canApproveLeave, isFalse);
      expect(session.canApproveOvertime, isFalse);
      expect(session.canViewReports, isFalse);
    });

    test('a MANAGER can approve leave/overtime and view reports', () {
      const session = AuthSession(
        userId: 2,
        username: 'manager1',
        fullName: 'Mostafa Manager',
        roles: ['MANAGER'],
        permissions: ['ATTENDANCE_VIEW_ALL', 'LEAVE_APPROVE', 'OVERTIME_APPROVE', 'REPORT_VIEW'],
        employeeId: 2,
      );

      expect(session.canApproveLeave, isTrue);
      expect(session.canApproveOvertime, isTrue);
      expect(session.canViewReports, isTrue);
    });

    test('a pure ADMIN account can have no employee profile at all', () {
      const session = AuthSession(
        userId: 1,
        username: 'admin',
        fullName: 'System Administrator',
        roles: ['ADMIN'],
        permissions: ['USER_MANAGE'],
        employeeId: null,
      );

      expect(session.employeeId, isNull);
    });
  });
}
