package com.hrattendance.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "leave_types")
public class LeaveType extends BaseEntity {

    public static final String POLICY_WORKING_DAYS = "WORKING_DAYS";
    public static final String POLICY_CALENDAR_DAYS = "CALENDAR_DAYS";

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 30)
    private String code;

    @Column(name = "duration_policy", nullable = false, length = 30)
    private String durationPolicy = POLICY_WORKING_DAYS;

    @Column(nullable = false)
    private boolean paid = true;
}
