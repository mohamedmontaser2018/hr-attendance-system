package com.hrattendance.exception;

import java.math.BigDecimal;

/** Thrown when a check-in/check-out GPS fix falls outside the assigned office's geofence radius. */
public class OutsideGeofenceException extends RuntimeException {
    public OutsideGeofenceException(BigDecimal distanceMeters, int radiusMeters) {
        super(String.format(
                "Location is %.2fm from the office, which exceeds the allowed radius of %dm",
                distanceMeters.doubleValue(), radiusMeters));
    }
}
