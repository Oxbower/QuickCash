package com.example.quickcash.unittests;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.quickcash.utils.validation.UserValidation;

import org.junit.Before;
import org.junit.Test;

public class AccountCreationTests {
    // Change all these to TestConstants -KP.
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
        assertTrue(validation.validateName("Cloud Strife"));
    }

    @Test
    public void ifNameNotValid() {
        assertFalse(validation.validateName(""));
    }

    @Test
    public void ifPasswordValid() {
        assertTrue(validation.validatePassword("H-{sd8=+sda9("));
    }

    @Test
    public void ifPasswordNotValid() {
        assertFalse(validation.validatePassword("0123456789"));
        assertFalse(validation.validatePassword("abcdefghijk"));
        assertFalse(validation.validatePassword("asbdahsjda0129312"));
    }

    @Test
    public void ifEmailValid() {
        assertTrue(validation.validateEmail("goku@cloud.city.com"));
        assertTrue(validation.validateEmail("noctis@insomnia.com"));
    }

    @Test
    public void ifEmailNotValid() {
        assertFalse(validation.validateEmail("goku @cloud.city.com"));
        assertFalse(validation.validateEmail("barretmidgar.com"));
        assertFalse(validation.validateEmail("@.c"));
    }

    @Test
    public void ifPhoneNumberValid() {
        assertTrue(validation.validatePhoneNumber("1234567890"));
    }

    @Test
    public void ifPhoneNumberNotValid() {
        assertFalse(validation.validatePhoneNumber("1 23 5654"));
        assertFalse(validation.validatePhoneNumber("1"));
        assertFalse(validation.validatePhoneNumber("123456789"));
    }

    @Test
    public void ifRoleValid() {
        assertTrue(validation.validateRole("Employer"));
        assertTrue(validation.validateRole("Employee"));
    }

    @Test
    public void ifRoleNotValid() {
        assertFalse(validation.validateRole("Select your role"));
    }
}
