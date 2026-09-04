import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../../core/api/api_exception.dart';
import '../domain/attendance.dart';
import 'attendance_controller.dart';

class AttendanceScreen extends ConsumerWidget {
  final int employeeId;

  const AttendanceScreen({super.key, required this.employeeId});

  Future<void> _handle(BuildContext context, WidgetRef ref, Future<void> Function() action) async {
    await action();
    final state = ref.read(attendanceControllerProvider(employeeId));
    if (state.hasError && context.mounted) {
      final err = state.error;
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text(err is ApiException ? err.message : err.toString())),
      );
    }
  }

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final stateAsync = ref.watch(attendanceControllerProvider(employeeId));
    final controller = ref.read(attendanceControllerProvider(employeeId).notifier);

    return RefreshIndicator(
      onRefresh: () => ref.refresh(attendanceControllerProvider(employeeId).future),
      child: stateAsync.when(
        loading: () => const Center(child: CircularProgressIndicator()),
        error: (e, _) => ListView(children: [
          Padding(
            padding: const EdgeInsets.all(24),
            child: Text('Could not load attendance: ${e is ApiException ? e.message : e}'),
          ),
        ]),
        data: (data) {
          final current = data.current;
          return ListView(
            padding: const EdgeInsets.all(16),
            children: [
              Card(
                child: Padding(
                  padding: const EdgeInsets.all(20),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.stretch,
                    children: [
                      if (current != null && current.isOpen) ...[
                        const Text('Checked in', style: TextStyle(fontWeight: FontWeight.bold, fontSize: 18)),
                        const SizedBox(height: 8),
                        Text('At ${_formatTime(current.checkInAt!)} · ${current.officeName}'),
                        if (current.checkInDistanceMeters != null)
                          Text('${current.checkInDistanceMeters!.toStringAsFixed(0)}m from office'),
                        const SizedBox(height: 16),
                        FilledButton.icon(
                          onPressed: () => _handle(context, ref, controller.checkOut),
                          icon: const Icon(Icons.logout),
                          label: const Text('Check out'),
                        ),
                      ] else ...[
                        const Text('Not checked in yet', style: TextStyle(fontWeight: FontWeight.bold, fontSize: 18)),
                        const SizedBox(height: 16),
                        FilledButton.icon(
                          onPressed: () => _handle(context, ref, controller.checkIn),
                          icon: const Icon(Icons.login),
                          label: const Text('Check in'),
                        ),
                      ],
                    ],
                  ),
                ),
              ),
              const SizedBox(height: 16),
              Text('Last 7 days', style: Theme.of(context).textTheme.titleMedium),
              const SizedBox(height: 8),
              if (data.recentHistory.isEmpty)
                const Padding(
                  padding: EdgeInsets.symmetric(vertical: 16),
                  child: Text('No attendance records in the last 7 days.', style: TextStyle(color: Colors.grey)),
                )
              else
                ...data.recentHistory.map(_HistoryTile.new),
            ],
          );
        },
      ),
    );
  }

  static String _formatTime(DateTime dt) {
    final h = dt.hour.toString().padLeft(2, '0');
    final m = dt.minute.toString().padLeft(2, '0');
    return '$h:$m';
  }
}

class _HistoryTile extends StatelessWidget {
  final Attendance attendance;

  const _HistoryTile(this.attendance);

  @override
  Widget build(BuildContext context) {
    final date = attendance.workDate;
    final dateLabel = '${date.year}-${date.month.toString().padLeft(2, '0')}-${date.day.toString().padLeft(2, '0')}';
    return ListTile(
      title: Text(dateLabel),
      subtitle: Text(
        attendance.checkInAt == null
            ? 'No check-in'
            : 'In ${AttendanceScreen._formatTime(attendance.checkInAt!)}'
                '${attendance.checkOutAt != null ? ' · Out ${AttendanceScreen._formatTime(attendance.checkOutAt!)}' : ''}',
      ),
      trailing: attendance.workedMinutes != null ? Text('${attendance.workedMinutes} min') : null,
    );
  }
}
