package com.hrattendance.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * A geofence center point (latitude/longitude) plus the allowed radius in
 * meters. See {@code com.hrattendance.service.HaversineCalculator} for the
 * distance math used to validate a check-in GPS fix against this geofence.
 */
@Getter
@Setter
@Entity
@Table(name = "offices")
public class Office extends BaseEntity {

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 500)
    private String address;

    @Column(nullable = false, precision = 9, scale = 6)
    private BigDecimal latitude;

    @Column(nullable = false, precision = 9, scale = 6)
    private BigDecimal longitude;

    @Column(name = "radius_meters", nullable = false)
    private Integer radiusMeters = 200;
}
