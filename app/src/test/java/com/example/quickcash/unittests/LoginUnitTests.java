package com.example.quickcash.unittests;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;

import com.example.quickcash.controllers.UserController;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.FirebaseCallback;
import com.example.quickcash.utils.validation.LoginValidation;

import org.junit.Before;
import org.junit.Test;

public class LoginUnitTests {
    UserController mockController;
    LoginValidation validator;
    FirebaseCallback<UserModel> mockCallback;
    UserModel validUser = new UserModel();

    @Before
    public void setup() {
        mockController = mock(UserController.class);
        mockCallback = new FirebaseCallback<UserModel>() {
            @Override
            public void onSuccess(UserModel data) {
                validUser.setUserModel("valid@email.com", "Valid User", "1234567890", "Employee");
            }

            @Override
            public void onError(Exception e) {

            }
        };
        validator = new LoginValidation();
    }

    @Test
    public void checkIfEmailValid() {
        assertFalse(validator.isValidEmail(""));
        assertFalse(validator.isValidEmail("invalid@email"));
        assertTrue(validator.isValidEmail("valid@email.com"));
    }

    @Test
    public void checkIfPasswordValid() {
        assertFalse(validator.isValidPassword(""));
        assertFalse(validator.isValidPassword("InvalidPassword"));
        assertTrue(validator.isValidPassword("ValidPassword123!"));
    }

    @Test
    public void checkIfRoleValid() {
        assertFalse(validator.isValidRole("Select your role"));
        assertTrue(validator.isValidRole("Employee"));
        assertTrue(validator.isValidRole("Employer"));
    }

    @Test
    public void checkIfCredentialsMatch() {
        assertFalse(validator.isMatchingCredentials(validUser, "valid@email.com", "Employer"));
        assertTrue(validator.isMatchingCredentials(validUser, "valid@email.com", "Employee"));
    }
}
