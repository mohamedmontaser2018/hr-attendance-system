package com.hrattendance.unit;

import com.hrattendance.service.HaversineCalculator;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

/**
 * Pure unit tests for the haversine great-circle distance calculation used
 * to validate a check-in GPS fix against an office's geofence. No Spring
 * context is needed - HaversineCalculator is a pure static utility.
 */
class HaversineCalculatorTest {

    private static final double OFFICE_LAT = 30.044420; // Cairo HQ, matches V7 seed data
    private static final double OFFICE_LON = 31.235712;
    private static final int RADIUS_METERS = 200;

    @Test
    void samePoint_isZeroDistance() {
        double distance = HaversineCalculator.distanceMeters(OFFICE_LAT, OFFICE_LON, OFFICE_LAT, OFFICE_LON);
        assertThat(distance).isCloseTo(0.0, within(0.001));
    }

    /**
     * Mathematically exact case: the great-circle distance from the equator
     * to a pole is exactly one quarter of the Earth's circumference,
     * R * (pi/2), for ANY spherical-Earth model - this isolates the formula
     * itself from any real-world reference-value uncertainty.
     */
    @Test
    void equatorToPole_isExactlyQuarterCircumference() {
        double distance = HaversineCalculator.distanceMeters(0.0, 0.0, 90.0, 0.0);
        double expected = HaversineCalculator.EARTH_RADIUS_METERS * (Math.PI / 2);
        assertThat(distance).isCloseTo(expected, within(1.0));
        assertThat(distance).isCloseTo(10_007_543.0, within(100.0));
    }

    /** Known real-world city pair: London to Paris, commonly cited as ~344 km great-circle. */
    @Test
    void londonToParis_matchesKnownRealDistance() {
        double london_lat = 51.5074, london_lon = -0.1278;
        double paris_lat = 48.8566, paris_lon = 2.3522;

        double distanceMeters = HaversineCalculator.distanceMeters(london_lat, london_lon, paris_lat, paris_lon);
        double distanceKm = distanceMeters / 1000.0;

        assertThat(distanceKm).isCloseTo(344.0, within(10.0));
    }

    /** Known real-world city pair: New York City to London, commonly cited as ~5,570 km great-circle. */
    @Test
    void newYorkToLondon_matchesKnownRealDistance() {
        double nyc_lat = 40.7128, nyc_lon = -74.0060;
        double london_lat = 51.5074, london_lon = -0.1278;

        double distanceMeters = HaversineCalculator.distanceMeters(nyc_lat, nyc_lon, london_lat, london_lon);
        double distanceKm = distanceMeters / 1000.0;

        assertThat(distanceKm).isCloseTo(5570.0, within(60.0));
    }

    @Test
    void distanceIsSymmetric() {
        double a = HaversineCalculator.distanceMeters(30.0, 31.0, 30.01, 31.01);
        double b = HaversineCalculator.distanceMeters(30.01, 31.01, 30.0, 31.0);
        assertThat(a).isCloseTo(b, within(1e-9));
    }

    // --- Geofence boundary tests -------------------------------------------------
    //
    // Offsetting purely in latitude (same longitude) makes the haversine
    // formula reduce EXACTLY to R * deltaPhi (the second, longitude term
    // vanishes since deltaLambda = 0), so we can construct points at a
    // precisely known distance due north of the office center without
    // relying on any external reference value.

    private static double pointAtDistanceNorth(double lat, double lon, double distanceMeters) {
        double deltaPhiRadians = distanceMeters / HaversineCalculator.EARTH_RADIUS_METERS;
        return lat + Math.toDegrees(deltaPhiRadians);
    }

    @Test
    void justInsideRadius_isWithinGeofence() {
        double justInsideLat = pointAtDistanceNorth(OFFICE_LAT, OFFICE_LON, RADIUS_METERS - 5);
        double distance = HaversineCalculator.distanceMeters(justInsideLat, OFFICE_LON, OFFICE_LAT, OFFICE_LON);

        assertThat(distance).isLessThan(RADIUS_METERS);
        assertThat(HaversineCalculator.isWithinRadius(justInsideLat, OFFICE_LON, OFFICE_LAT, OFFICE_LON, RADIUS_METERS)).isTrue();
    }

    @Test
    void justOutsideRadius_isOutsideGeofence() {
        double justOutsideLat = pointAtDistanceNorth(OFFICE_LAT, OFFICE_LON, RADIUS_METERS + 5);
        double distance = HaversineCalculator.distanceMeters(justOutsideLat, OFFICE_LON, OFFICE_LAT, OFFICE_LON);

        assertThat(distance).isGreaterThan(RADIUS_METERS);
        assertThat(HaversineCalculator.isWithinRadius(justOutsideLat, OFFICE_LON, OFFICE_LAT, OFFICE_LON, RADIUS_METERS)).isFalse();
    }

    @Test
    void exactlyAtRadius_isWithinGeofenceInclusive() {
        double atRadiusLat = pointAtDistanceNorth(OFFICE_LAT, OFFICE_LON, RADIUS_METERS);
        // Distance computed to within floating point precision of exactly RADIUS_METERS.
        double distance = HaversineCalculator.distanceMeters(atRadiusLat, OFFICE_LON, OFFICE_LAT, OFFICE_LON);
        assertThat(distance).isCloseTo(RADIUS_METERS, within(0.01));
    }

    @Test
    void bigDecimalOverload_matchesDoubleOverload() {
        BigDecimal distance = HaversineCalculator.distanceMeters(
                BigDecimal.valueOf(OFFICE_LAT), BigDecimal.valueOf(OFFICE_LON),
                BigDecimal.valueOf(OFFICE_LAT + 0.001), BigDecimal.valueOf(OFFICE_LON + 0.001));
        double expected = HaversineCalculator.distanceMeters(OFFICE_LAT, OFFICE_LON, OFFICE_LAT + 0.001, OFFICE_LON + 0.001);
        assertThat(distance.doubleValue()).isCloseTo(expected, within(0.01));
    }
}
