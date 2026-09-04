package com.hrattendance.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * `status` transitions PENDING -> APPROVED|REJECTED|CANCELLED. The
 * database-level exclusion constraint excl_leave_overlap
 * (see V5__leave_and_overtime.sql) guarantees no two APPROVED rows for the
 * same employee ever have overlapping [start_date, end_date] ranges, even
 * under concurrent approval requests - see LeaveService#approve.
 */
@Getter
@Setter
@Entity
@Table(name = "leave_requests")
public class LeaveRequest extends BaseEntity {

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_APPROVED = "APPROVED";
    public static final String STATUS_REJECTED = "REJECTED";
    public static final String STATUS_CANCELLED = "CANCELLED";

    @ManyToOne
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @ManyToOne
    @JoinColumn(name = "leave_type_id", nullable = false)
    private LeaveType leaveType;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "duration_days", nullable = false, precision = 6, scale = 2)
    private BigDecimal durationDays;

    @Column(length = 1000)
    private String reason;
}
