class OvertimeRequest {
  final int id;
  final int employeeId;
  final String employeeName;
  final DateTime workDate;
  final double hours;
  final String? reason;
  final String status;

  const OvertimeRequest({
    required this.id,
    required this.employeeId,
    required this.employeeName,
    required this.workDate,
    required this.hours,
    this.reason,
    required this.status,
  });

  factory OvertimeRequest.fromJson(Map<String, dynamic> json) {
    return OvertimeRequest(
      id: json['id'] as int,
      employeeId: json['employeeId'] as int,
      employeeName: json['employeeName'] as String? ?? '',
      workDate: DateTime.parse(json['workDate'] as String),
      hours: (json['hours'] as num).toDouble(),
      reason: json['reason'] as String?,
      status: json['status'] as String,
    );
  }

  bool get isPending => status == 'PENDING';
}
