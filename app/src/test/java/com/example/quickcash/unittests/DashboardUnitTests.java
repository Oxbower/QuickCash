package com.example.quickcash.unittests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.firebase.UserAccount;
import com.example.quickcash.utils.validation.DashboardValidation;

import org.junit.Before;
import org.junit.Test;

public class DashboardUnitTests {
    DashboardValidation validator;
    UserAccount mockAuthManager;
    UserModel employeeUser;
    UserModel employerUser;

    @Before
    public void setup () {
        validator = new DashboardValidation();
        mockAuthManager = mock(UserAccount.class);

        employeeUser = new UserModel();
        employerUser = new UserModel();

        employeeUser.setUserModel("employee@email.com", "Employee User", "1234567890", "Employee");
        employerUser.setUserModel("employer@email.com", "Employer User", "1234567890", "Employer");
    }

    @Test
    public void checkLoggedIn() {
        when(mockAuthManager.isUserLoggedIn()).thenReturn(true);
        assertTrue(validator.isLoggedIn(mockAuthManager));

        when(mockAuthManager.isUserLoggedIn()).thenReturn(false);
        assertFalse(validator.isLoggedIn(mockAuthManager));
    }

    @Test
    public void checkForUserRole() {
        assertEquals("Employee", validator.isUserType(employeeUser));
        assertEquals("Employer", validator.isUserType(employerUser));
        assertNotEquals("Employer", validator.isUserType(employeeUser));
        assertNotEquals("Employee", validator.isUserType(employerUser));
    }
}
