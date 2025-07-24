package com.example.quickcash.utils.lib;

public class DistanceCalculator {
    public static double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final double R = 6371.0;
        double radiansLat1 = Math.toRadians(lat1);
        double radiansLat2 = Math.toRadians(lat2);
        double radiansDiffLat = Math.toRadians(lat2 - lat1);
        double radiansDiffLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(radiansDiffLat / 2) * Math.sin(radiansDiffLat / 2)
                + Math.cos(radiansLat1) * Math.cos(radiansLat2)
                * Math.sin(radiansDiffLon / 2) * Math.sin(radiansDiffLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return R * c;
    }
}
