package com.example.quickcash.unittests;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.constants.TestConstants;

import org.junit.Before;
import org.junit.Test;

public class PayPalTests {
    UserModel employeeUser;
    UserModel employerUser;

    private static final String email = TestConstants.ValidUser.EMAIL;
    private static final String password = TestConstants.ValidUser.PASSWORD;
    private static final String name = TestConstants.ValidUser.NAME;
    private static final String phoneNumber = TestConstants.ValidUser.PHONE_NUMBER;
    private static final String employee = TestConstants.ValidUser.ROLE_EMPLOYEE;
    private static final String employer = TestConstants.ValidUser.ROLE_EMPLOYER;

    @Before
    public void setup() {
        employeeUser = new UserModel();
        employerUser = new UserModel();

        employeeUser.setUserModel(email, password, name, phoneNumber, employee);
        employeeUser.linkedPayPal = false;
        employerUser.setUserModel(email, password, name, phoneNumber, employer);
        employerUser.linkedPayPal = true;
    }

    @Test
    public void checkIfPayPal() {
        assertFalse(employeeUser.linkedPayPal);
        assertTrue(employerUser.linkedPayPal);
    }
}
