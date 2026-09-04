class Attendance {
  final int id;
  final int employeeId;
  final String employeeName;
  final int officeId;
  final String officeName;
  final DateTime workDate;
  final DateTime? checkInAt;
  final double? checkInDistanceMeters;
  final DateTime? checkOutAt;
  final double? checkOutDistanceMeters;
  final int? breakMinutes;
  final int? workedMinutes;
  final String status;

  const Attendance({
    required this.id,
    required this.employeeId,
    required this.employeeName,
    required this.officeId,
    required this.officeName,
    required this.workDate,
    this.checkInAt,
    this.checkInDistanceMeters,
    this.checkOutAt,
    this.checkOutDistanceMeters,
    this.breakMinutes,
    this.workedMinutes,
    required this.status,
  });

  factory Attendance.fromJson(Map<String, dynamic> json) {
    return Attendance(
      id: json['id'] as int,
      employeeId: json['employeeId'] as int,
      employeeName: json['employeeName'] as String? ?? '',
      officeId: json['officeId'] as int,
      officeName: json['officeName'] as String? ?? '',
      workDate: DateTime.parse(json['workDate'] as String),
      checkInAt: json['checkInAt'] == null ? null : DateTime.parse(json['checkInAt'] as String),
      checkInDistanceMeters: (json['checkInDistanceMeters'] as num?)?.toDouble(),
      checkOutAt: json['checkOutAt'] == null ? null : DateTime.parse(json['checkOutAt'] as String),
      checkOutDistanceMeters: (json['checkOutDistanceMeters'] as num?)?.toDouble(),
      breakMinutes: json['breakMinutes'] as int?,
      workedMinutes: json['workedMinutes'] as int?,
      status: json['status'] as String,
    );
  }

  bool get isOpen => status == 'OPEN';
}
