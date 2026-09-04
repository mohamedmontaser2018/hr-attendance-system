import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../../core/api/api_exception.dart';
import 'leave_providers.dart';

class RequestLeaveScreen extends ConsumerStatefulWidget {
  final int employeeId;

  const RequestLeaveScreen({super.key, required this.employeeId});

  @override
  ConsumerState<RequestLeaveScreen> createState() => _RequestLeaveScreenState();
}

class _RequestLeaveScreenState extends ConsumerState<RequestLeaveScreen> {
  final _reasonController = TextEditingController();
  int? _leaveTypeId;
  DateTime? _startDate;
  DateTime? _endDate;
  bool _submitting = false;
  String? _error;

  @override
  void dispose() {
    _reasonController.dispose();
    super.dispose();
  }

  Future<void> _pickDate({required bool isStart}) async {
    final picked = await showDatePicker(
      context: context,
      initialDate: DateTime.now(),
      firstDate: DateTime.now().subtract(const Duration(days: 30)),
      lastDate: DateTime.now().add(const Duration(days: 365)),
    );
    if (picked == null) return;
    setState(() => isStart ? _startDate = picked : _endDate = picked);
  }

  Future<void> _submit() async {
    if (_leaveTypeId == null || _startDate == null || _endDate == null) {
      setState(() => _error = 'Choose a leave type and both dates.');
      return;
    }
    setState(() {
      _submitting = true;
      _error = null;
    });
    try {
      await ref.read(leaveRepositoryProvider).request(
            employeeId: widget.employeeId,
            leaveTypeId: _leaveTypeId!,
            startDate: _startDate!,
            endDate: _endDate!,
            reason: _reasonController.text.trim().isEmpty ? null : _reasonController.text.trim(),
          );
      ref.invalidate(myLeaveRequestsProvider(widget.employeeId));
      if (mounted) Navigator.of(context).pop();
    } on ApiException catch (e) {
      setState(() => _error = e.message);
    } finally {
      if (mounted) setState(() => _submitting = false);
    }
  }

  String _fmt(DateTime? d) => d == null ? 'Select date' : '${d.year}-${d.month.toString().padLeft(2, '0')}-${d.day.toString().padLeft(2, '0')}';

  @override
  Widget build(BuildContext context) {
    final typesAsync = ref.watch(leaveTypesProvider);

    return Scaffold(
      appBar: AppBar(title: const Text('Request Leave')),
      body: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.stretch,
          children: [
            if (_error != null) ...[
              Text(_error!, style: TextStyle(color: Colors.red.shade700)),
              const SizedBox(height: 12),
            ],
            typesAsync.when(
              loading: () => const LinearProgressIndicator(),
              error: (e, _) => Text('Could not load leave types: $e', style: TextStyle(color: Colors.red.shade700)),
              data: (types) => DropdownButtonFormField<int>(
                value: types.any((t) => t.id == _leaveTypeId) ? _leaveTypeId : null,
                decoration: const InputDecoration(labelText: 'Leave type'),
                items: types
                    .map((t) => DropdownMenuItem(value: t.id, child: Text('${t.name} (${t.paid ? 'paid' : 'unpaid'})')))
                    .toList(),
                onChanged: (value) => setState(() => _leaveTypeId = value),
              ),
            ),
            const SizedBox(height: 16),
            ListTile(
              contentPadding: EdgeInsets.zero,
              title: const Text('Start date'),
              subtitle: Text(_fmt(_startDate)),
              trailing: const Icon(Icons.calendar_month),
              onTap: () => _pickDate(isStart: true),
            ),
            ListTile(
              contentPadding: EdgeInsets.zero,
              title: const Text('End date'),
              subtitle: Text(_fmt(_endDate)),
              trailing: const Icon(Icons.calendar_month),
              onTap: () => _pickDate(isStart: false),
            ),
            const SizedBox(height: 16),
            TextField(
              controller: _reasonController,
              decoration: const InputDecoration(labelText: 'Reason (optional)'),
              maxLines: 2,
            ),
            const SizedBox(height: 24),
            FilledButton(
              onPressed: _submitting ? null : _submit,
              child: _submitting
                  ? const SizedBox(
                      height: 18,
                      width: 18,
                      child: CircularProgressIndicator(strokeWidth: 2, color: Colors.white),
                    )
                  : const Text('Submit request'),
            ),
          ],
        ),
      ),
    );
  }
}
