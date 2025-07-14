package com.example.quickcash.unittests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.constants.FieldConstants;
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

    private static final String email = TestConstants.ValidUser.EMAIL;
    private static final String password = TestConstants.ValidUser.PASSWORD;
    private static final String name = TestConstants.ValidUser.NAME;
    private static final String phoneNumber = TestConstants.ValidUser.PHONE_NUMBER;
    private static final String employee = TestConstants.ValidUser.ROLE_EMPLOYEE;
    private static final String employer = TestConstants.ValidUser.ROLE_EMPLOYER;
    private static final String upRatings = TestConstants.ValidUser.UP_RATINGS;
    private static final String downRatings = TestConstants.ValidUser.DOWN_RATINGS;

    @Before
    public void setup () {
        validator = new DashboardValidation();
        mockAuthManager = mock(AuthManager.class);

        employeeUser = new UserModel();
        employerUser = new UserModel();

        employeeUser.setUserModel(email, password, name, phoneNumber, employee, upRatings, downRatings);
        employerUser.setUserModel(email, password, name, phoneNumber, employer, upRatings, downRatings);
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
        assertEquals(FieldConstants.ROLE_TYPES.EMPLOYEE, validator.isUserType(employeeUser));
        assertEquals(FieldConstants.ROLE_TYPES.EMPLOYER, validator.isUserType(employerUser));
        assertNotEquals(FieldConstants.ROLE_TYPES.EMPLOYER, validator.isUserType(employeeUser));
        assertNotEquals(FieldConstants.ROLE_TYPES.EMPLOYEE, validator.isUserType(employerUser));
    }
}
