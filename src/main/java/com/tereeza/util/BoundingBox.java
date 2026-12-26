package com.tereeza.util;

public record BoundingBox(double minLat, double maxLat, double minLng, double maxLng) {

    private static final double METRES_PER_DEGREE_LATITUDE = 111_320.0;

    public static BoundingBox around(double latitude, double longitude, double radiusMetres) {
        double latDelta = radiusMetres / METRES_PER_DEGREE_LATITUDE;
        double metresPerDegreeLongitude = METRES_PER_DEGREE_LATITUDE * Math.cos(Math.toRadians(latitude));
        double lngDelta = radiusMetres / metresPerDegreeLongitude;
        return new BoundingBox(latitude - latDelta, latitude + latDelta, longitude - lngDelta, longitude + lngDelta);
    }
}