package com.hrattendance.service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Great-circle distance between two GPS coordinates using the haversine
 * formula, over a spherical approximation of the Earth (mean radius
 * 6,371,000m). This is deliberately NOT a naive Euclidean/Pythagorean
 * approximation over raw lat/lon degrees - that approach is wrong in two
 * ways that matter for a geofence check: degrees of longitude do not cover
 * a constant distance (they shrink toward the poles by a factor of
 * cos(latitude)), and even degrees of latitude vs. longitude at the equator
 * aren't the same physical distance, so a flat Euclidean distance in
 * degree-space is not proportional to meters anywhere except along a single
 * meridian.
 *
 * The haversine formula instead computes the central angle between the two
 * points on the sphere and multiplies by the Earth's radius, which is
 * accurate to within about 0.5% of true (ellipsoidal) distance for any two
 * points on Earth - more than sufficient for a several-hundred-meter office
 * geofence.
 */
public final class HaversineCalculator {

    /** Mean Earth radius in meters (IUGG value). */
    public static final double EARTH_RADIUS_METERS = 6_371_000.0;

    private HaversineCalculator() {
    }

    public static double distanceMeters(double lat1, double lon1, double lat2, double lon2) {
        double phi1 = Math.toRadians(lat1);
        double phi2 = Math.toRadians(lat2);
        double deltaPhi = Math.toRadians(lat2 - lat1);
        double deltaLambda = Math.toRadians(lon2 - lon1);

        double sinDeltaPhi = Math.sin(deltaPhi / 2);
        double sinDeltaLambda = Math.sin(deltaLambda / 2);

        double a = sinDeltaPhi * sinDeltaPhi
                + Math.cos(phi1) * Math.cos(phi2) * sinDeltaLambda * sinDeltaLambda;
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_METERS * c;
    }

    public static BigDecimal distanceMeters(BigDecimal lat1, BigDecimal lon1, BigDecimal lat2, BigDecimal lon2) {
        double meters = distanceMeters(lat1.doubleValue(), lon1.doubleValue(), lat2.doubleValue(), lon2.doubleValue());
        return BigDecimal.valueOf(meters).setScale(2, RoundingMode.HALF_UP);
    }

    /** True if (lat, lon) is within radiusMeters of (centerLat, centerLon), inclusive. */
    public static boolean isWithinRadius(double lat, double lon, double centerLat, double centerLon, double radiusMeters) {
        return distanceMeters(lat, lon, centerLat, centerLon) <= radiusMeters;
    }
}
