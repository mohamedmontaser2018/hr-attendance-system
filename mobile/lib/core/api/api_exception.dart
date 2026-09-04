/// Mirrors the backend's error body shape (com.hrattendance.exception.ErrorResponse,
/// rendered by GlobalExceptionHandler) so the app can surface the real backend
/// rejection reason (e.g. OUTSIDE_GEOFENCE, ALREADY_CHECKED_IN, OVERLAPPING_LEAVE)
/// instead of a generic "something went wrong".
class ApiException implements Exception {
  final int statusCode;
  final String message;
  final String? code;

  ApiException({required this.statusCode, required this.message, this.code});

  @override
  String toString() => message;
}
