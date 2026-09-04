import '../../../core/api/api_client.dart';
import '../../../core/api/api_exception.dart';
import '../../../core/api/token_storage.dart';
import '../domain/auth_session.dart';

class AuthRepository {
  final ApiClient apiClient;
  final TokenStorage tokenStorage;

  AuthRepository({required this.apiClient, required this.tokenStorage});

  Future<int?> _resolveEmployeeId(int userId) async {
    try {
      final response = await apiClient.get('/api/employees/by-user/$userId') as Map<String, dynamic>;
      return response['id'] as int;
    } on ApiException {
      // Not every user (e.g. a pure ADMIN account) has an employee profile.
      return null;
    }
  }

  Future<AuthSession> login(String username, String password) async {
    final response = await apiClient.post(
      '/api/auth/login',
      body: {'username': username, 'password': password},
      auth: false,
    ) as Map<String, dynamic>;

    final accessToken = response['accessToken'] as String;
    final refreshToken = response['refreshToken'] as String;
    final userId = response['userId'] as int;
    final actualUsername = response['username'] as String;
    final fullName = response['fullName'] as String;
    final roles = List<String>.from(response['roles'] as List);
    final permissions = List<String>.from(response['permissions'] as List);

    await tokenStorage.saveSession(
      accessToken: accessToken,
      refreshToken: refreshToken,
      userId: userId,
      username: actualUsername,
      fullName: fullName,
      roles: roles,
      permissions: permissions,
    );

    final employeeId = await _resolveEmployeeId(userId);
    await tokenStorage.saveEmployeeId(employeeId);

    return AuthSession(
      userId: userId,
      username: actualUsername,
      fullName: fullName,
      roles: roles,
      permissions: permissions,
      employeeId: employeeId,
    );
  }

  Future<AuthSession?> restoreSession() async {
    final token = await tokenStorage.readAccessToken();
    if (token == null) return null;
    final userId = await tokenStorage.readUserId();
    final username = await tokenStorage.readUsername();
    final fullName = await tokenStorage.readFullName();
    if (userId == null || username == null || fullName == null) return null;
    final roles = await tokenStorage.readRoles();
    final permissions = await tokenStorage.readPermissions();
    final employeeId = await tokenStorage.readEmployeeId();
    return AuthSession(
      userId: userId,
      username: username,
      fullName: fullName,
      roles: roles,
      permissions: permissions,
      employeeId: employeeId,
    );
  }

  Future<void> logout() => tokenStorage.clear();
}
