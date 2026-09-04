import '../../../core/api/api_client.dart';
import '../domain/leave_request.dart';
import '../domain/leave_type.dart';

class LeaveRepository {
  final ApiClient apiClient;

  LeaveRepository({required this.apiClient});

  Future<List<LeaveType>> listTypes() async {
    final response = await apiClient.get('/api/leave/types') as List<dynamic>;
    return response.map((e) => LeaveType.fromJson(e as Map<String, dynamic>)).toList();
  }

  Future<LeaveRequest> request({
    required int employeeId,
    required int leaveTypeId,
    required DateTime startDate,
    required DateTime endDate,
    String? reason,
  }) async {
    final json = await apiClient.post('/api/leave/requests', body: {
      'employeeId': employeeId,
      'leaveTypeId': leaveTypeId,
      'startDate': _formatDate(startDate),
      'endDate': _formatDate(endDate),
      if (reason != null) 'reason': reason,
    }) as Map<String, dynamic>;
    return LeaveRequest.fromJson(json);
  }

  Future<LeaveRequest> approve(int id, {String? comment}) async {
    final json = await apiClient.post('/api/leave/requests/$id/approve', body: {'comment': comment}) as Map<String, dynamic>;
    return LeaveRequest.fromJson(json);
  }

  Future<LeaveRequest> reject(int id, {String? comment}) async {
    final json = await apiClient.post('/api/leave/requests/$id/reject', body: {'comment': comment}) as Map<String, dynamic>;
    return LeaveRequest.fromJson(json);
  }

  Future<LeaveRequest> cancel(int id) async {
    final json = await apiClient.post('/api/leave/requests/$id/cancel') as Map<String, dynamic>;
    return LeaveRequest.fromJson(json);
  }

  Future<List<LeaveRequest>> forEmployee(int employeeId) async {
    final response = await apiClient.get('/api/leave/requests/employee/$employeeId') as List<dynamic>;
    return response.map((e) => LeaveRequest.fromJson(e as Map<String, dynamic>)).toList();
  }

  Future<List<LeaveRequest>> search({String? status}) async {
    final query = status != null ? '?status=$status' : '';
    final response = await apiClient.get('/api/leave/requests$query') as List<dynamic>;
    return response.map((e) => LeaveRequest.fromJson(e as Map<String, dynamic>)).toList();
  }

  String _formatDate(DateTime date) {
    final y = date.year.toString().padLeft(4, '0');
    final m = date.month.toString().padLeft(2, '0');
    final d = date.day.toString().padLeft(2, '0');
    return '$y-$m-$d';
  }
}
