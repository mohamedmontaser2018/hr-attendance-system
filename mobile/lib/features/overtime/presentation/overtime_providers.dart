import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../../core/api/providers.dart';
import '../data/overtime_repository.dart';
import '../domain/overtime_request.dart';

final overtimeRepositoryProvider = Provider<OvertimeRepository>((ref) {
  return OvertimeRepository(apiClient: ref.watch(apiClientProvider));
});

final myOvertimeRequestsProvider = FutureProvider.autoDispose.family<List<OvertimeRequest>, int>((ref, employeeId) async {
  final requests = await ref.watch(overtimeRepositoryProvider).forEmployee(employeeId);
  requests.sort((a, b) => b.id.compareTo(a.id));
  return requests;
});

final pendingOvertimeApprovalsProvider = FutureProvider.autoDispose<List<OvertimeRequest>>((ref) async {
  final all = await ref.watch(overtimeRepositoryProvider).listAll();
  return all.where((o) => o.isPending).toList();
});
