class AuthSession {
  final int userId;
  final String username;
  final String fullName;
  final List<String> roles;
  final List<String> permissions;

  /// Null for an account with no employee profile (e.g. a pure ADMIN login).
  final int? employeeId;

  const AuthSession({
    required this.userId,
    required this.username,
    required this.fullName,
    required this.roles,
    required this.permissions,
    this.employeeId,
  });

  bool hasPermission(String code) => permissions.contains(code);

  bool get canApproveLeave => hasPermission('LEAVE_APPROVE');
  bool get canApproveOvertime => hasPermission('OVERTIME_APPROVE');
  bool get canViewReports => hasPermission('REPORT_VIEW');
}
