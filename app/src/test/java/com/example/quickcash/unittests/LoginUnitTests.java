package com.example.quickcash.unittests;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.quickcash.utils.testlib.InvalidUser;
import com.example.quickcash.utils.testlib.ValidUser;
import com.example.quickcash.utils.validation.LoginValidation;

import org.junit.Before;
import org.junit.Test;

public class LoginUnitTests {
    LoginValidation validator;

    @Before
    public void setup() throws Exception {
        try {
            validator = new LoginValidation();
        } catch (Exception e) {
            throw new Exception("Failed to instantiate validation class");
        }
    }

    @Test
    public void checkIfEmailValid() {
        assertFalse(validator.isValidEmail(""));
        assertFalse(validator.isValidEmail(InvalidUser.EMAIL));
        assertTrue(validator.isValidEmail(ValidUser.EMAIL));
    }

    @Test
    public void checkIfPasswordValid() {
        assertFalse(validator.isValidPassword(""));
        assertFalse(validator.isValidPassword(InvalidUser.PASSWORD));
        assertTrue(validator.isValidPassword(ValidUser.PASSWORD));
    }

    @Test
    public void checkIfRoleValid() {
        assertFalse(validator.isValidRole(InvalidUser.ROLE));
        assertTrue(validator.isValidRole(ValidUser.ROLE_EMPLOYEE));
        assertTrue(validator.isValidRole(ValidUser.ROLE_EMPLOYER));
    }
}
