import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:shared_preferences/shared_preferences.dart';

import 'package:mobile/core/api/api_client.dart';
import 'package:mobile/core/api/providers.dart';
import 'package:mobile/core/routing/auth_gate.dart';

import '../support/mock_api.dart';

void main() {
  setUp(() {
    SharedPreferences.setMockInitialValues({});
  });

  testWidgets('shows the login form when signed out', (tester) async {
    final client = buildMockHttpClient({});

    await tester.pumpWidget(
      ProviderScope(
        overrides: [apiClientProvider.overrideWithValue(ApiClient(httpClient: client))],
        child: const MaterialApp(home: AuthGate()),
      ),
    );
    await tester.pumpAndSettle();

    expect(find.text('HR Attendance'), findsOneWidget);
    expect(find.widgetWithText(TextField, 'Username'), findsOneWidget);
    expect(find.widgetWithText(TextField, 'Password'), findsOneWidget);
    expect(find.widgetWithText(FilledButton, 'Sign in'), findsOneWidget);
  });

  testWidgets('shows the backend error message on failed login', (tester) async {
    final client = buildMockHttpClient(
      {
        'POST /api/auth/login': {'message': 'Invalid username or password.'},
      },
      statusOverrides: {'POST /api/auth/login': 401},
    );

    await tester.pumpWidget(
      ProviderScope(
        overrides: [apiClientProvider.overrideWithValue(ApiClient(httpClient: client))],
        child: const MaterialApp(home: AuthGate()),
      ),
    );
    await tester.pumpAndSettle();

    await tester.enterText(find.widgetWithText(TextField, 'Username'), 'employee1');
    await tester.enterText(find.widgetWithText(TextField, 'Password'), 'wrong-password');
    await tester.tap(find.widgetWithText(FilledButton, 'Sign in'));
    await tester.pumpAndSettle();

    expect(find.text('Invalid username or password.'), findsOneWidget);
  });

  testWidgets('an employee signs in and lands on the Attendance tab of the bottom-nav shell', (tester) async {
    final client = buildMockHttpClient({
      'POST /api/auth/login': {
        'accessToken': 'fake-access-token',
        'refreshToken': 'fake-refresh-token',
        'tokenType': 'Bearer',
        'userId': 3,
        'username': 'employee1',
        'fullName': 'Amina Employee',
        'roles': ['EMPLOYEE'],
        'permissions': ['ATTENDANCE_SELF', 'LEAVE_REQUEST', 'OVERTIME_REQUEST'],
      },
      'GET /api/employees/by-user/3': {
        'id': 3,
        'employeeCode': 'EMP-1003',
        'userId': 3,
        'firstName': 'Amina',
        'lastName': 'Employee',
        'email': 'employee1@hrattendance.local',
        'phone': null,
        'departmentId': 1,
        'departmentName': 'Engineering',
        'positionId': 1,
        'positionTitle': 'Software Engineer',
        'officeId': 1,
        'officeName': 'Cairo HQ',
        'managerId': 2,
        'managerName': 'Mostafa Manager',
        'hireDate': '2022-06-01',
        'employmentStatus': 'ACTIVE',
        'status': 'ACTIVE',
      },
      'GET /api/attendance/employee/3/current': null,
      'GET /api/attendance/employee/3/history': [],
      'GET /api/leave/requests/employee/3': [],
      'GET /api/overtime/requests/employee/3': [],
    });

    await tester.pumpWidget(
      ProviderScope(
        overrides: [apiClientProvider.overrideWithValue(ApiClient(httpClient: client))],
        child: const MaterialApp(home: AuthGate()),
      ),
    );
    await tester.pumpAndSettle();

    await tester.enterText(find.widgetWithText(TextField, 'Username'), 'employee1');
    await tester.enterText(find.widgetWithText(TextField, 'Password'), 'Member@123');
    await tester.tap(find.widgetWithText(FilledButton, 'Sign in'));
    await tester.pumpAndSettle();

    expect(find.text('Not checked in yet'), findsOneWidget);
    expect(find.text('Attendance'), findsWidgets);
    expect(find.text('Leave'), findsWidgets);
    expect(find.text('Overtime'), findsWidgets);
    expect(find.text('Profile'), findsWidgets);
    // An EMPLOYEE cannot approve, so no Approvals tab should render anywhere.
    expect(find.text('Approvals'), findsNothing);
  });
}
