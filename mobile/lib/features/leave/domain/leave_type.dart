class LeaveType {
  final int id;
  final String name;
  final String code;
  final String durationPolicy;
  final bool paid;

  const LeaveType({
    required this.id,
    required this.name,
    required this.code,
    required this.durationPolicy,
    required this.paid,
  });

  factory LeaveType.fromJson(Map<String, dynamic> json) {
    return LeaveType(
      id: json['id'] as int,
      name: json['name'] as String,
      code: json['code'] as String,
      durationPolicy: json['durationPolicy'] as String,
      paid: json['paid'] as bool,
    );
  }
}
