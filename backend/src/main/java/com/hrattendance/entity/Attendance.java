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
import java.time.LocalDateTime;

/**
 * One row per check-in/check-out session. `status` (OPEN while checked in,
 * CLOSED after checkout) is guarded at the database level by a partial
 * unique index (uq_attendance_open_per_employee) so an employee can never
 * have two OPEN rows at once - see AttendanceService#checkIn.
 */
@Getter
@Setter
@Entity
@Table(name = "attendance")
public class Attendance extends BaseEntity {

    public static final String STATUS_OPEN = "OPEN";
    public static final String STATUS_CLOSED = "CLOSED";

    @ManyToOne
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @ManyToOne
    @JoinColumn(name = "office_id", nullable = false)
    private Office office;

    @Column(name = "work_date", nullable = false)
    private LocalDate workDate;

    @Column(name = "check_in_at", nullable = false)
    private LocalDateTime checkInAt;

    @Column(name = "check_in_latitude", nullable = false, precision = 9, scale = 6)
    private BigDecimal checkInLatitude;

    @Column(name = "check_in_longitude", nullable = false, precision = 9, scale = 6)
    private BigDecimal checkInLongitude;

    @Column(name = "check_in_distance_meters", nullable = false, precision = 10, scale = 2)
    private BigDecimal checkInDistanceMeters;

    @Column(name = "check_out_at")
    private LocalDateTime checkOutAt;

    @Column(name = "check_out_latitude", precision = 9, scale = 6)
    private BigDecimal checkOutLatitude;

    @Column(name = "check_out_longitude", precision = 9, scale = 6)
    private BigDecimal checkOutLongitude;

    @Column(name = "check_out_distance_meters", precision = 10, scale = 2)
    private BigDecimal checkOutDistanceMeters;

    @Column(name = "break_minutes", nullable = false)
    private Integer breakMinutes = 0;

    @Column(name = "worked_minutes")
    private Integer workedMinutes;

    @Column(length = 500)
    private String notes;
}
