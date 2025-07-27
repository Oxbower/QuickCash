package com.example.quickcash.utils.lib;

public class DistanceCalculator {
    public static double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        double deltaLat = Math.toRadians(lat2 - lat1);
        double deltaLon = Math.toRadians(lon2 - lon1);
        return Math.sqrt(Math.pow(deltaLat, 2) + Math.pow(deltaLon, 2));
    }
}
