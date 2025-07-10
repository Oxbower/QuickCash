package com.example.quickcash.unittests;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.quickcash.utils.constants.InputConstants;
import com.example.quickcash.utils.constants.TestConstants;
import com.example.quickcash.utils.validation.UserValidation;

import org.junit.Before;
import org.junit.Test;

public class AccountCreationTests {
    UserValidation validation;

    @Before
    public void setup() throws Exception {
        try {
            validation = new UserValidation();
        } catch (Exception e) {
            throw new Exception("Failed to instantiate validation class");
        }
    }

    @Test
    public void ifNameValid() {
        assertTrue(validation.validateName(TestConstants.ValidUser.NAME));
    }

    @Test
    public void ifNameNotValid() {
        assertFalse(validation.validateName(TestConstants.InvalidUser.NAME));
        assertFalse(validation.validateName(""));
    }

    @Test
    public void ifPasswordValid() {
        assertTrue(validation.validatePassword(TestConstants.ValidUser.PASSWORD));
    }

    @Test
    public void ifPasswordNotValid() {
        assertFalse(validation.validatePassword(TestConstants.InvalidUser.PASSWORD));
        assertFalse(validation.validatePassword("abcdefghijk"));
        assertFalse(validation.validatePassword("asbdahsjda0129312"));
    }

    @Test
    public void ifEmailValid() {
        assertTrue(validation.validateEmail(TestConstants.ValidUser.EMAIL));
        assertTrue(validation.validateEmail("noctis@insomnia.com"));
    }

    @Test
    public void ifEmailNotValid() {
        assertFalse(validation.validateEmail(TestConstants.InvalidUser.EMAIL));
        assertFalse(validation.validateEmail("barretmidgar.com"));
        assertFalse(validation.validateEmail("@.c"));
    }

    @Test
    public void ifPhoneNumberValid() {
        assertTrue(validation.validatePhoneNumber(TestConstants.ValidUser.PHONE_NUMBER));
    }

    @Test
    public void ifPhoneNumberNotValid() {
        assertFalse(validation.validatePhoneNumber(TestConstants.InvalidUser.PHONE_NUMBER));
        assertFalse(validation.validatePhoneNumber("1"));
        assertFalse(validation.validatePhoneNumber("123456789"));
    }

    @Test
    public void ifRoleValid() {
        assertTrue(validation.validateRole(InputConstants.ROLE_TYPES.get(1)));
        assertTrue(validation.validateRole(InputConstants.ROLE_TYPES.get(2)));
    }

    @Test
    public void ifRoleNotValid() {
        assertFalse(validation.validateRole(InputConstants.ROLE_TYPES.get(0)));
    }
}
