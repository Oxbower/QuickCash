package com.example.quickcash.utils.services;

import android.content.Context;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;

import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.env.EnvironmentConstants;
import com.example.quickcash.utils.constants.env.ResponseTypes;
import com.example.quickcash.utils.lib.Logger;

import java.util.List;
import java.util.Locale;

public class LocationServices {
    private Geocoder geocoder;
    private LocationManager locationManager;
    private LocationListener locationListener;

    private double userLatitude;
    private double userLongitude;

    public LocationServices(Context context, LocationManager locationManager) {
        this.geocoder = new Geocoder(context.getApplicationContext(), Locale.getDefault());
        this.locationManager = locationManager;

        locationListener = new LocationListener() {
            @Override
            public void onLocationChanged(@NonNull Location location) {
                double latitude = location.getLatitude();
                double longitude = location.getLongitude();
                updateLatLong(latitude, longitude);
                locationManager.removeUpdates(this);
            }
        };
    }

    public void updateLatLong(double userLatitude, double userLongitude) {
        this.userLatitude = userLatitude;
        this.userLongitude = userLongitude;
    }

    public double getUserLatitude(){return userLatitude;}

    public double getUserLongitude() {return userLongitude;}

    public void getCurrentUserLocation(FirebaseCallback<Address> callback) {
        //HEY! when calling this function always make sure to add the following at the end of the call
        //locationManager.removeUpdates(locationListener);
        //need to do this since it spawns another thread in the main loop which will deadlock gradle
        new Handler(Looper.getMainLooper()).post(() -> {
            try {
                locationManager.requestLocationUpdates(
                        LocationManager.GPS_PROVIDER,
                        5000,
                        10,
                        locationListener);
                callback.onSuccess(new Response<>(true, null, ResponseTypes.SUCCESS));
            } catch (SecurityException e) {
                callback.onSuccess(new Response<>(false, null, ResponseTypes.FORBIDDEN));
            }
        });
    }

    public void stopLocationUpdates() {locationManager.removeUpdates(locationListener);}

    public void searchAddress(String address, FirebaseCallback<List<Address>> callback) {
        geocoder.getFromLocationName(address, 10, new Geocoder.GeocodeListener() {
            @Override
            public void onGeocode(@NonNull List<Address> addresses) {
                if (!addresses.isEmpty()) {
                    Logger.info(EnvironmentConstants.LOCATIONS_TAG, "Valid location");
                    callback.onSuccess(new Response<>(true, addresses, ResponseTypes.SUCCESS));
                } else {
                    Logger.info(EnvironmentConstants.LOCATIONS_TAG, "Address provided does not exist");
                    callback.onError(new Response<>(false, null, ResponseTypes.BAD_REQUEST));
                }
            }

            @Override
            public void onError(String errorMessage) {
                Logger.info(EnvironmentConstants.LOCATIONS_TAG, "Service is not responding");
                callback.onError(new Response<>(false, null, ResponseTypes.SERVICE_UNAVAILABLE));
            }
        });
    }

    public void getAddressFromCoordinates(double latitude, double longitude, FirebaseCallback<Address> callback) {
        geocoder.getFromLocation(latitude, longitude, 1, new Geocoder.GeocodeListener() {
            @Override
            public void onGeocode(@NonNull List<Address> addresses) {
                if (!addresses.isEmpty()) {
                    Logger.info(EnvironmentConstants.LOCATIONS_TAG, "Valid location");
                    callback.onSuccess(new Response<>(true, addresses.get(0), ResponseTypes.SUCCESS));
                }
            }

            @Override
            public void onError(String errorMessage) {
                Logger.info(EnvironmentConstants.LOCATIONS_TAG, "Service is not responding");
                callback.onError(new Response<>(false, null, ResponseTypes.SERVICE_UNAVAILABLE));
            }
        });
    }

    public void getAddressFromLocationName(String address, FirebaseCallback<Address> callback) {
        geocoder.getFromLocationName(address, 1, new Geocoder.GeocodeListener() {
            @Override
            public void onGeocode(@NonNull List<Address> addresses) {
                if (!addresses.isEmpty()) {
                    Logger.info(EnvironmentConstants.LOCATIONS_TAG, "Valid location");
                    callback.onSuccess(new Response<>(true, addresses.get(0), ResponseTypes.SUCCESS));
                }
            }

            @Override
            public void onError(String errorMessage) {
                Logger.info(EnvironmentConstants.LOCATIONS_TAG, "Service is not responding");
                callback.onError(new Response<>(false, null, ResponseTypes.SERVICE_UNAVAILABLE));
            }
        });
    }

}
