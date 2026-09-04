import '../../../core/api/api_client.dart';
import '../domain/overtime_request.dart';

class OvertimeRepository {
  final ApiClient apiClient;

  OvertimeRepository({required this.apiClient});

  Future<OvertimeRequest> request({
    required int employeeId,
    required DateTime workDate,
    required double hours,
    String? reason,
  }) async {
    final json = await apiClient.post('/api/overtime/requests', body: {
      'employeeId': employeeId,
      'workDate': _formatDate(workDate),
      'hours': hours,
      if (reason != null) 'reason': reason,
    }) as Map<String, dynamic>;
    return OvertimeRequest.fromJson(json);
  }

  Future<OvertimeRequest> approve(int id, {String? comment}) async {
    final json =
        await apiClient.post('/api/overtime/requests/$id/approve', body: {'comment': comment}) as Map<String, dynamic>;
    return OvertimeRequest.fromJson(json);
  }

  Future<OvertimeRequest> reject(int id, {String? comment}) async {
    final json =
        await apiClient.post('/api/overtime/requests/$id/reject', body: {'comment': comment}) as Map<String, dynamic>;
    return OvertimeRequest.fromJson(json);
  }

  Future<List<OvertimeRequest>> forEmployee(int employeeId) async {
    final response = await apiClient.get('/api/overtime/requests/employee/$employeeId') as List<dynamic>;
    return response.map((e) => OvertimeRequest.fromJson(e as Map<String, dynamic>)).toList();
  }

  Future<List<OvertimeRequest>> listAll() async {
    final response = await apiClient.get('/api/overtime/requests') as List<dynamic>;
    return response.map((e) => OvertimeRequest.fromJson(e as Map<String, dynamic>)).toList();
  }

  String _formatDate(DateTime date) {
    final y = date.year.toString().padLeft(4, '0');
    final m = date.month.toString().padLeft(2, '0');
    final d = date.day.toString().padLeft(2, '0');
    return '$y-$m-$d';
  }
}
