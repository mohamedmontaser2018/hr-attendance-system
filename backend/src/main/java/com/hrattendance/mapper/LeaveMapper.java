package com.hrattendance.mapper;

import com.hrattendance.dto.leave.LeaveRequestResponse;
import com.hrattendance.dto.leave.LeaveTypeResponse;
import com.hrattendance.dto.leave.OvertimeRequestResponse;
import com.hrattendance.entity.LeaveRequest;
import com.hrattendance.entity.LeaveType;
import com.hrattendance.entity.OvertimeRequest;
import org.springframework.stereotype.Component;

@Component
public class LeaveMapper {

    public LeaveTypeResponse toResponse(LeaveType t) {
        return new LeaveTypeResponse(t.getId(), t.getName(), t.getCode(), t.getDurationPolicy(), t.isPaid(), t.getStatus());
    }

    public LeaveRequestResponse toResponse(LeaveRequest r) {
        return new LeaveRequestResponse(
                r.getId(),
                r.getEmployee().getId(),
                r.getEmployee().fullName(),
                r.getLeaveType().getId(),
                r.getLeaveType().getName(),
                r.getStartDate(),
                r.getEndDate(),
                r.getDurationDays(),
                r.getReason(),
                r.getStatus());
    }

    public OvertimeRequestResponse toResponse(OvertimeRequest r) {
        return new OvertimeRequestResponse(
                r.getId(),
                r.getEmployee().getId(),
                r.getEmployee().fullName(),
                r.getWorkDate(),
                r.getHours(),
                r.getReason(),
                r.getStatus());
    }
}
