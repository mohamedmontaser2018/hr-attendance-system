package com.hrattendance.mapper;

import com.hrattendance.dto.org.DepartmentResponse;
import com.hrattendance.dto.org.HolidayResponse;
import com.hrattendance.dto.org.OfficeResponse;
import com.hrattendance.dto.org.PositionResponse;
import com.hrattendance.dto.org.ShiftResponse;
import com.hrattendance.entity.Department;
import com.hrattendance.entity.Holiday;
import com.hrattendance.entity.Office;
import com.hrattendance.entity.Position;
import com.hrattendance.entity.Shift;
import org.springframework.stereotype.Component;

@Component
public class OrgMapper {

    public DepartmentResponse toResponse(Department d) {
        return new DepartmentResponse(d.getId(), d.getName(), d.getCode(), d.getStatus());
    }

    public PositionResponse toResponse(Position p) {
        return new PositionResponse(p.getId(), p.getTitle(), p.getDepartment().getId(), p.getDepartment().getName(), p.getStatus());
    }

    public OfficeResponse toResponse(Office o) {
        return new OfficeResponse(o.getId(), o.getName(), o.getAddress(), o.getLatitude(), o.getLongitude(), o.getRadiusMeters(), o.getStatus());
    }

    public ShiftResponse toResponse(Shift s) {
        return new ShiftResponse(s.getId(), s.getName(), s.getStartTime(), s.getEndTime(), s.getBreakMinutes(), s.getStatus());
    }

    public HolidayResponse toResponse(Holiday h) {
        return new HolidayResponse(h.getId(), h.getName(), h.getHolidayDate(), h.isRecurring(), h.getStatus());
    }
}
