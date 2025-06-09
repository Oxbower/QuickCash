package com.example.quickcash.unittests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.validation.DashboardValidation;

import org.junit.Before;
import org.junit.Test;

public class DashboardUnitTests {
    DashboardValidation validator;
    UserModel employeeUser;
    UserModel employerUser;

    @Before
    public void setup () {
        validator = new DashboardValidation();
        employeeUser = new UserModel();
        employeeUser.setUserModel("employee@email.com", "Employee User", "1234567890", "Employee");
        employerUser = new UserModel();
        employerUser.setUserModel("employer@email.com", "Employer User", "1234567890", "Employer");
    }

    @Test
    public void checkForUserRole() {
        // Buggy -- Needs to be switched to UserAccount instead of UserModel.
        assertEquals("Employee", validator.isUserType(employeeUser));
        assertEquals("Employer", validator.isUserType(employerUser));
        assertNotEquals("Employer", validator.isUserType(employeeUser));
        assertNotEquals("Employee", validator.isUserType(employerUser));
    }
}
