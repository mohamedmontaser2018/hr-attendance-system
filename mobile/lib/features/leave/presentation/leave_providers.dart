import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../../core/api/providers.dart';
import '../data/leave_repository.dart';
import '../domain/leave_request.dart';
import '../domain/leave_type.dart';

final leaveRepositoryProvider = Provider<LeaveRepository>((ref) {
  return LeaveRepository(apiClient: ref.watch(apiClientProvider));
});

final leaveTypesProvider = FutureProvider.autoDispose<List<LeaveType>>((ref) {
  return ref.watch(leaveRepositoryProvider).listTypes();
});

final myLeaveRequestsProvider = FutureProvider.autoDispose.family<List<LeaveRequest>, int>((ref, employeeId) async {
  final requests = await ref.watch(leaveRepositoryProvider).forEmployee(employeeId);
  requests.sort((a, b) => b.id.compareTo(a.id));
  return requests;
});

final pendingLeaveApprovalsProvider = FutureProvider.autoDispose<List<LeaveRequest>>((ref) {
  return ref.watch(leaveRepositoryProvider).search(status: 'PENDING');
});
