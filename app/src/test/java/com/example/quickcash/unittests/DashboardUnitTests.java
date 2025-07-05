package com.example.quickcash.unittests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.constants.TestConstants;
import com.example.quickcash.utils.firebase.AuthManager;
import com.example.quickcash.utils.validation.DashboardValidation;

import org.junit.Before;
import org.junit.Test;

public class DashboardUnitTests {
    private DashboardValidation validator;
    private AuthManager mockAuthManager;
    private UserModel employeeUser;
    private UserModel employerUser;

    private String email = TestConstants.ValidUser.EMAIL;
    private String password = TestConstants.ValidUser.PASSWORD;
    private String name = TestConstants.ValidUser.NAME;
    private String phoneNumber = TestConstants.ValidUser.PHONE_NUMBER;
    private String employee = TestConstants.ValidUser.ROLE_EMPLOYEE;
    private String employer = TestConstants.ValidUser.ROLE_EMPLOYER;

    @Before
    public void setup () {
        validator = new DashboardValidation();
        mockAuthManager = mock(AuthManager.class);

        employeeUser = new UserModel();
        employerUser = new UserModel();

        employeeUser.setUserModel(email, password, name, phoneNumber, employee);
        employerUser.setUserModel(email, password, name, phoneNumber, employer);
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
        // Change these to InputConstants -KP.
        assertEquals("Employee", validator.isUserType(employeeUser));
        assertEquals("Employer", validator.isUserType(employerUser));
        assertNotEquals("Employer", validator.isUserType(employeeUser));
        assertNotEquals("Employee", validator.isUserType(employerUser));
    }
}
