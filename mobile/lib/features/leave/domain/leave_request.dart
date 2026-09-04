class LeaveRequest {
  final int id;
  final int employeeId;
  final String employeeName;
  final int leaveTypeId;
  final String leaveTypeName;
  final DateTime startDate;
  final DateTime endDate;
  final double durationDays;
  final String? reason;
  final String status;

  const LeaveRequest({
    required this.id,
    required this.employeeId,
    required this.employeeName,
    required this.leaveTypeId,
    required this.leaveTypeName,
    required this.startDate,
    required this.endDate,
    required this.durationDays,
    this.reason,
    required this.status,
  });

  factory LeaveRequest.fromJson(Map<String, dynamic> json) {
    return LeaveRequest(
      id: json['id'] as int,
      employeeId: json['employeeId'] as int,
      employeeName: json['employeeName'] as String? ?? '',
      leaveTypeId: json['leaveTypeId'] as int,
      leaveTypeName: json['leaveTypeName'] as String? ?? '',
      startDate: DateTime.parse(json['startDate'] as String),
      endDate: DateTime.parse(json['endDate'] as String),
      durationDays: (json['durationDays'] as num).toDouble(),
      reason: json['reason'] as String?,
      status: json['status'] as String,
    );
  }

  bool get isPending => status == 'PENDING';
}
