import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../features/attendance/presentation/attendance_screen.dart';
import '../../features/authentication/domain/auth_session.dart';
import '../../features/authentication/presentation/auth_controller.dart';
import '../../features/leave/presentation/leave_screen.dart';
import '../../features/overtime/presentation/overtime_screen.dart';

/// Bottom-nav shell shown once signed in: Attendance (check-in/out), Leave,
/// Overtime, and a Profile tab to sign out.
class HomeShell extends ConsumerStatefulWidget {
  const HomeShell({super.key});

  @override
  ConsumerState<HomeShell> createState() => _HomeShellState();
}

class _HomeShellState extends ConsumerState<HomeShell> {
  int _index = 0;

  @override
  Widget build(BuildContext context) {
    final session = ref.watch(authControllerProvider).value;
    final employeeId = session?.employeeId;

    final pages = <Widget>[
      Scaffold(
        appBar: AppBar(title: const Text('Attendance')),
        body: employeeId == null
            ? const Center(child: Text('This account has no employee profile.'))
            : AttendanceScreen(employeeId: employeeId),
      ),
      const LeaveScreen(),
      const OvertimeScreen(),
      _ProfileTab(session: session),
    ];

    return Scaffold(
      body: IndexedStack(index: _index, children: pages),
      bottomNavigationBar: NavigationBar(
        selectedIndex: _index,
        onDestinationSelected: (i) => setState(() => _index = i),
        destinations: const [
          NavigationDestination(icon: Icon(Icons.badge_outlined), selectedIcon: Icon(Icons.badge), label: 'Attendance'),
          NavigationDestination(icon: Icon(Icons.event_note_outlined), selectedIcon: Icon(Icons.event_note), label: 'Leave'),
          NavigationDestination(icon: Icon(Icons.timer_outlined), selectedIcon: Icon(Icons.timer), label: 'Overtime'),
          NavigationDestination(icon: Icon(Icons.person_outline), selectedIcon: Icon(Icons.person), label: 'Profile'),
        ],
      ),
    );
  }
}

class _ProfileTab extends ConsumerWidget {
  final AuthSession? session;

  const _ProfileTab({required this.session});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final current = session;
    return Scaffold(
      appBar: AppBar(title: const Text('Profile')),
      body: ListView(
        padding: const EdgeInsets.all(16),
        children: [
          if (current != null) ...[
            Text(current.fullName, style: Theme.of(context).textTheme.titleLarge),
            Text('@${current.username}', style: Theme.of(context).textTheme.bodyMedium),
            const SizedBox(height: 8),
            Wrap(
              spacing: 6,
              children: [for (final role in current.roles) Chip(label: Text(role))],
            ),
          ],
          const SizedBox(height: 24),
          FilledButton.icon(
            onPressed: () => ref.read(authControllerProvider.notifier).logout(),
            icon: const Icon(Icons.logout),
            label: const Text('Sign out'),
          ),
        ],
      ),
    );
  }
}
