package com.example.quickcash.unittests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.mockito.Mockito.mock;

import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.firebase.UserAccount;
import com.example.quickcash.utils.validation.DashboardValidation;

import org.junit.Before;
import org.junit.Test;

public class DashboardUnitTests {
    DashboardValidation validator;
    UserAccount mockUser;
    UserModel employeeUser;
    UserModel employerUser;

    @Before
    public void setup () {
        validator = new DashboardValidation();
        mockUser = mock(new UserAccount());
        // Something to set mock authToken...
        employeeUser = new UserModel();
        employeeUser.setUserModel("employee@email.com", "Employee User", "1234567890", "Employee");
        employerUser = new UserModel();
        employerUser.setUserModel("employer@email.com", "Employer User", "1234567890", "Employer");
    }

    @Test
    public void checkLoggedIn() {
        // Buggy
        assertFalse(validator.isLoggedIn(mockUser));
        assertTrue(validator.isLoggedIn(mockUser));
    }

    @Test
    public void checkForUserRole() {
        assertEquals("Employee", validator.isUserType(employeeUser));
        assertEquals("Employer", validator.isUserType(employerUser));
        assertNotEquals("Employer", validator.isUserType(employeeUser));
        assertNotEquals("Employee", validator.isUserType(employerUser));
    }
}
