import 'package:shared_preferences/shared_preferences.dart';

/// Persists the JWT access/refresh tokens and lightweight session info
/// across app restarts using SharedPreferences.
class TokenStorage {
  static const _accessTokenKey = 'hr_access_token';
  static const _refreshTokenKey = 'hr_refresh_token';
  static const _userIdKey = 'hr_user_id';
  static const _usernameKey = 'hr_username';
  static const _fullNameKey = 'hr_full_name';
  static const _rolesKey = 'hr_roles';
  static const _permissionsKey = 'hr_permissions';
  static const _employeeIdKey = 'hr_employee_id';

  Future<void> saveSession({
    required String accessToken,
    required String refreshToken,
    required int userId,
    required String username,
    required String fullName,
    required List<String> roles,
    required List<String> permissions,
  }) async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.setString(_accessTokenKey, accessToken);
    await prefs.setString(_refreshTokenKey, refreshToken);
    await prefs.setInt(_userIdKey, userId);
    await prefs.setString(_usernameKey, username);
    await prefs.setString(_fullNameKey, fullName);
    await prefs.setStringList(_rolesKey, roles);
    await prefs.setStringList(_permissionsKey, permissions);
  }

  Future<void> saveEmployeeId(int? employeeId) async {
    final prefs = await SharedPreferences.getInstance();
    if (employeeId == null) {
      await prefs.remove(_employeeIdKey);
    } else {
      await prefs.setInt(_employeeIdKey, employeeId);
    }
  }

  Future<int?> readEmployeeId() async {
    final prefs = await SharedPreferences.getInstance();
    return prefs.getInt(_employeeIdKey);
  }

  Future<String?> readAccessToken() async {
    final prefs = await SharedPreferences.getInstance();
    return prefs.getString(_accessTokenKey);
  }

  Future<String?> readRefreshToken() async {
    final prefs = await SharedPreferences.getInstance();
    return prefs.getString(_refreshTokenKey);
  }

  Future<int?> readUserId() async {
    final prefs = await SharedPreferences.getInstance();
    return prefs.getInt(_userIdKey);
  }

  Future<String?> readUsername() async {
    final prefs = await SharedPreferences.getInstance();
    return prefs.getString(_usernameKey);
  }

  Future<String?> readFullName() async {
    final prefs = await SharedPreferences.getInstance();
    return prefs.getString(_fullNameKey);
  }

  Future<List<String>> readRoles() async {
    final prefs = await SharedPreferences.getInstance();
    return prefs.getStringList(_rolesKey) ?? const [];
  }

  Future<List<String>> readPermissions() async {
    final prefs = await SharedPreferences.getInstance();
    return prefs.getStringList(_permissionsKey) ?? const [];
  }

  Future<void> clear() async {
    final prefs = await SharedPreferences.getInstance();
    await prefs.remove(_accessTokenKey);
    await prefs.remove(_refreshTokenKey);
    await prefs.remove(_userIdKey);
    await prefs.remove(_usernameKey);
    await prefs.remove(_fullNameKey);
    await prefs.remove(_rolesKey);
    await prefs.remove(_permissionsKey);
    await prefs.remove(_employeeIdKey);
  }
}
