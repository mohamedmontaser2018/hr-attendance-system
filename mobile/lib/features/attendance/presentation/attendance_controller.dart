import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../../core/api/providers.dart';
import '../data/attendance_repository.dart';
import '../domain/attendance.dart';

final attendanceRepositoryProvider = Provider<AttendanceRepository>((ref) {
  return AttendanceRepository(apiClient: ref.watch(apiClientProvider));
});

class AttendanceState {
  final Attendance? current;
  final List<Attendance> recentHistory;

  const AttendanceState({this.current, this.recentHistory = const []});
}

class AttendanceController extends FamilyAsyncNotifier<AttendanceState, int> {
  @override
  Future<AttendanceState> build(int employeeId) async {
    return _load(employeeId);
  }

  Future<AttendanceState> _load(int employeeId) async {
    final repo = ref.read(attendanceRepositoryProvider);
    final now = DateTime.now();
    final results = await Future.wait([
      repo.current(employeeId),
      repo.history(employeeId, now.subtract(const Duration(days: 6)), now),
    ]);
    final current = results[0] as Attendance?;
    final history = (results[1] as List<Attendance>)..sort((a, b) => b.workDate.compareTo(a.workDate));
    return AttendanceState(current: current, recentHistory: history);
  }

  Future<void> checkIn() async {
    final repo = ref.read(attendanceRepositoryProvider);
    state = const AsyncLoading();
    state = await AsyncValue.guard(() async {
      final position = await repo.currentPosition();
      await repo.checkIn(arg, position);
      return _load(arg);
    });
  }

  Future<void> checkOut() async {
    final repo = ref.read(attendanceRepositoryProvider);
    state = const AsyncLoading();
    state = await AsyncValue.guard(() async {
      final position = await repo.currentPosition();
      await repo.checkOut(arg, position);
      return _load(arg);
    });
  }
}

final attendanceControllerProvider =
    AsyncNotifierProvider.family<AttendanceController, AttendanceState, int>(AttendanceController.new);
