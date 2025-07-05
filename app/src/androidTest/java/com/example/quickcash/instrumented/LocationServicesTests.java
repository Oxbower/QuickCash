package com.example.quickcash.instrumented;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.mock;

import android.content.Context;
import android.location.Address;
import android.location.LocationManager;

import androidx.test.core.app.ApplicationProvider;

import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.Response;
import com.example.quickcash.utils.constants.TestConstants;
import com.example.quickcash.utils.services.LocationServices;

import org.junit.Before;
import org.junit.Test;

import java.util.List;

public class LocationServicesTests {
    LocationServices locationService;
    LocationManager mockManager;
    Context context;

    String validAddress = TestConstants.LocationConstants.VALID;
    String invalidAddress = TestConstants.LocationConstants.INVALID;

    @Before
    public void setup() {
        context = ApplicationProvider.getApplicationContext();
        mockManager = mock(LocationManager.class);
        locationService = new LocationServices(context, mockManager);
    }

    @Test
    public void checkValidSearchAddress() {
        locationService.searchAddress(TestConstants.LocationConstants.PARTIAL, new FirebaseCallback<List<Address>>() {
            @Override
            public void onSuccess(Response<List<Address>> response) {
                List<Address> addresses = response.data;
                int counter = addresses.size();
                assertEquals(7, counter);
            }

            @Override
            public void onError(Response<List<Address>> response) {}
        });
    }

    @Test
    public void checkInvalidSearchAddress() {
        locationService.searchAddress(invalidAddress, new FirebaseCallback<List<Address>>() {
            @Override
            public void onSuccess(Response<List<Address>> response) {
                List<Address> addresses = response.data;
                int counter = addresses.size();
                assertEquals(0, counter);
            }

            @Override
            public void onError(Response<List<Address>> response) {}
        });
    }

    @Test
    public void checkValidAddress() {
        locationService.getAddressFromLocationName(validAddress, new FirebaseCallback<Address>() {
            @Override
            public void onSuccess(Response<Address> response) {
                Address addresses = response.data;
                assertEquals(validAddress, addresses.getAddressLine(0));
            }

            @Override
            public void onError(Response<Address> response) {}
        });
    }

    @Test
    public void checkInvalidAddress() {
        locationService.getAddressFromLocationName(invalidAddress, new FirebaseCallback<Address>() {
            @Override
            public void onSuccess(Response<Address> response) {}

            @Override
            public void onError(Response<Address> response) {
                assertNull(response.data);
            }
        });
    }
}
