import 'package:geolocator/geolocator.dart';
import '../../../core/api/api_client.dart';
import '../domain/attendance.dart';

class AttendanceRepository {
  final ApiClient apiClient;

  AttendanceRepository({required this.apiClient});

  /// Requests location permission if needed and returns the current device
  /// position, throwing a descriptive [StateError] if location can't be
  /// obtained - the backend's own geofence check is the source of truth, but
  /// we still need real coordinates to send it.
  Future<Position> currentPosition() async {
    final serviceEnabled = await Geolocator.isLocationServiceEnabled();
    if (!serviceEnabled) {
      throw StateError('Location services are disabled on this device.');
    }
    LocationPermission permission = await Geolocator.checkPermission();
    if (permission == LocationPermission.denied) {
      permission = await Geolocator.requestPermission();
      if (permission == LocationPermission.denied) {
        throw StateError('Location permission was denied.');
      }
    }
    if (permission == LocationPermission.deniedForever) {
      throw StateError('Location permission is permanently denied. Enable it in device settings.');
    }
    return Geolocator.getCurrentPosition(
      locationSettings: const LocationSettings(accuracy: LocationAccuracy.high),
    );
  }

  Future<Attendance> checkIn(int employeeId, Position position) async {
    final json = await apiClient.post('/api/attendance/check-in', body: {
      'employeeId': employeeId,
      'latitude': position.latitude,
      'longitude': position.longitude,
    }) as Map<String, dynamic>;
    return Attendance.fromJson(json);
  }

  Future<Attendance> checkOut(int employeeId, Position position) async {
    final json = await apiClient.post('/api/attendance/check-out', body: {
      'employeeId': employeeId,
      'latitude': position.latitude,
      'longitude': position.longitude,
    }) as Map<String, dynamic>;
    return Attendance.fromJson(json);
  }

  Future<Attendance?> current(int employeeId) async {
    final json = await apiClient.get('/api/attendance/employee/$employeeId/current') as Map<String, dynamic>?;
    return json == null ? null : Attendance.fromJson(json);
  }

  Future<List<Attendance>> history(int employeeId, DateTime from, DateTime to) async {
    final f = _formatDate(from);
    final t = _formatDate(to);
    final response =
        await apiClient.get('/api/attendance/employee/$employeeId/history?from=$f&to=$t') as List<dynamic>;
    return response.map((e) => Attendance.fromJson(e as Map<String, dynamic>)).toList();
  }

  String _formatDate(DateTime date) {
    final y = date.year.toString().padLeft(4, '0');
    final m = date.month.toString().padLeft(2, '0');
    final d = date.day.toString().padLeft(2, '0');
    return '$y-$m-$d';
  }
}
