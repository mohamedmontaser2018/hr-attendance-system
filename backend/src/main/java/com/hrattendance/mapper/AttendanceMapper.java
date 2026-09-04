package com.hrattendance.mapper;

import com.hrattendance.dto.attendance.AttendanceResponse;
import com.hrattendance.entity.Attendance;
import org.springframework.stereotype.Component;

@Component
public class AttendanceMapper {

    public AttendanceResponse toResponse(Attendance a) {
        return new AttendanceResponse(
                a.getId(),
                a.getEmployee().getId(),
                a.getEmployee().fullName(),
                a.getOffice().getId(),
                a.getOffice().getName(),
                a.getWorkDate(),
                a.getCheckInAt(),
                a.getCheckInDistanceMeters(),
                a.getCheckOutAt(),
                a.getCheckOutDistanceMeters(),
                a.getBreakMinutes(),
                a.getWorkedMinutes(),
                a.getStatus());
    }
}
