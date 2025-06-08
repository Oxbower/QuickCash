package com.example.quickcash;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import com.example.quickcash.validators.LoginValidator;
import com.example.quickcash.validators.User;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class LoginUnitTests {
    @Mock
    FirebaseAuth mockAuth;
    @Mock
    Task<AuthResult> mockTask;
    @Mock
    FirebaseUser mockUser;

    LoginValidator validator;
    private final User validUser = new User("valid@email.com", "ValidPassword123!", "Employee");
    private final User invalidUser1 = new User("wrong@email.com", "WrongPassword123!", "Employer");
    private final User invalidUser2 = new User("valid@email.com", "WrongPassword123!", "Employer");
    private final User invalidUser3 = new User("valid@email.com", "ValidPassword123!", "Employer");
    private final User invalidUser4 = new User("valid@email.com", "WrongPassword123!", "Employee");

    @Before
    public void setup() {
        MockitoAnnotations.openMocks(this);
        validator = new LoginValidator(mockAuth);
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
        ArgumentCaptor<OnCompleteListener<AuthResult>> captor = ArgumentCaptor.forClass(OnCompleteListener.class);
        when(mockAuth.signInWithEmailAndPassword(anyString(), anyString())).thenReturn(mockTask);
        when(mockTask.isSuccessful()).thenReturn(true);
        when(mockAuth.getCurrentUser()).thenReturn(mockUser);

        FirebaseCallback<FirebaseUser> callback = new FirebaseCallback<FirebaseUser>() {
            @Override
            public void onSuccess(FirebaseUser data) {
                assertEquals(mockUser, data);
            }

            @Override
            public void onError(Exception e) {
                fail("Login should succeed");
            }
        };

        assertFalse(validator.isMatchingCredentials(invalidUser1));
        assertFalse(validator.isMatchingCredentials(invalidUser2));
        assertFalse(validator.isMatchingCredentials(invalidUser3));
        assertFalse(validator.isMatchingCredentials(invalidUser4));
        assertTrue(validator.isMatchingCredentials(validUser));
    }
}
