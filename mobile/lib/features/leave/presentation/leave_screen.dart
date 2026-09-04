import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../../core/api/api_exception.dart';
import '../../authentication/presentation/auth_controller.dart';
import '../domain/leave_request.dart';
import 'leave_providers.dart';
import 'request_leave_screen.dart';

class LeaveScreen extends ConsumerWidget {
  const LeaveScreen({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final session = ref.watch(authControllerProvider).value;
    final canApprove = session?.canApproveLeave ?? false;
    final employeeId = session?.employeeId;

    return DefaultTabController(
      length: canApprove ? 2 : 1,
      child: Scaffold(
        appBar: AppBar(
          title: const Text('Leave'),
          bottom: canApprove ? const TabBar(tabs: [Tab(text: 'My Requests'), Tab(text: 'Approvals')]) : null,
        ),
        body: employeeId == null
            ? const Center(child: Text('This account has no employee profile.'))
            : canApprove
                ? TabBarView(children: [_MyRequestsTab(employeeId: employeeId), const _ApprovalsTab()])
                : _MyRequestsTab(employeeId: employeeId),
        floatingActionButton: employeeId == null
            ? null
            : FloatingActionButton.extended(
                onPressed: () => Navigator.of(context).push(
                  MaterialPageRoute(builder: (_) => RequestLeaveScreen(employeeId: employeeId)),
                ),
                icon: const Icon(Icons.add),
                label: const Text('Request leave'),
              ),
      ),
    );
  }
}

class _MyRequestsTab extends ConsumerWidget {
  final int employeeId;

  const _MyRequestsTab({required this.employeeId});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final requestsAsync = ref.watch(myLeaveRequestsProvider(employeeId));
    return requestsAsync.when(
      loading: () => const Center(child: CircularProgressIndicator()),
      error: (e, _) => Center(child: Text('Could not load requests: $e')),
      data: (requests) {
        if (requests.isEmpty) {
          return const Center(child: Text('No leave requests yet.'));
        }
        return RefreshIndicator(
          onRefresh: () => ref.refresh(myLeaveRequestsProvider(employeeId).future),
          child: ListView.builder(
            itemCount: requests.length,
            itemBuilder: (context, index) {
              final r = requests[index];
              return ListTile(
                title: Text(r.leaveTypeName),
                subtitle: Text('${_fmt(r.startDate)} → ${_fmt(r.endDate)} · ${r.durationDays} day(s)'),
                trailing: r.isPending
                    ? TextButton(
                        onPressed: () async {
                          try {
                            await ref.read(leaveRepositoryProvider).cancel(r.id);
                            ref.invalidate(myLeaveRequestsProvider(employeeId));
                          } on ApiException catch (e) {
                            if (context.mounted) {
                              ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(e.message)));
                            }
                          }
                        },
                        child: const Text('Cancel'),
                      )
                    : Chip(label: Text(r.status)),
              );
            },
          ),
        );
      },
    );
  }
}

class _ApprovalsTab extends ConsumerWidget {
  const _ApprovalsTab();

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final requestsAsync = ref.watch(pendingLeaveApprovalsProvider);
    return requestsAsync.when(
      loading: () => const Center(child: CircularProgressIndicator()),
      error: (e, _) => Center(child: Text('Could not load approvals: $e')),
      data: (requests) {
        if (requests.isEmpty) {
          return const Center(child: Text('Nothing waiting on your approval.'));
        }
        return RefreshIndicator(
          onRefresh: () => ref.refresh(pendingLeaveApprovalsProvider.future),
          child: ListView.builder(
            itemCount: requests.length,
            itemBuilder: (context, index) => _ApprovalTile(request: requests[index]),
          ),
        );
      },
    );
  }
}

class _ApprovalTile extends ConsumerWidget {
  final LeaveRequest request;

  const _ApprovalTile({required this.request});

  Future<void> _decide(BuildContext context, WidgetRef ref, bool approve) async {
    try {
      if (approve) {
        await ref.read(leaveRepositoryProvider).approve(request.id);
      } else {
        await ref.read(leaveRepositoryProvider).reject(request.id);
      }
      ref.invalidate(pendingLeaveApprovalsProvider);
    } on ApiException catch (e) {
      if (context.mounted) {
        ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(e.message)));
      }
    }
  }

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    return ListTile(
      title: Text('${request.employeeName} · ${request.leaveTypeName}'),
      subtitle: Text('${_fmt(request.startDate)} → ${_fmt(request.endDate)} · ${request.durationDays} day(s)'),
      trailing: Row(
        mainAxisSize: MainAxisSize.min,
        children: [
          IconButton(
            icon: const Icon(Icons.check, color: Colors.green),
            onPressed: () => _decide(context, ref, true),
          ),
          IconButton(
            icon: const Icon(Icons.close, color: Colors.red),
            onPressed: () => _decide(context, ref, false),
          ),
        ],
      ),
    );
  }
}

String _fmt(DateTime d) => '${d.year}-${d.month.toString().padLeft(2, '0')}-${d.day.toString().padLeft(2, '0')}';
