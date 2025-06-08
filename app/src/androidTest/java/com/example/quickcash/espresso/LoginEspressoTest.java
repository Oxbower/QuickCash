package com.example.quickcash.espresso;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withSpinnerText;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import android.app.Activity;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.test.espresso.matcher.ViewMatchers;
import androidx.test.ext.junit.rules.ActivityScenarioRule;

import com.example.quickcash.R;
import com.example.quickcash.activities.Login;
import com.example.quickcash.utils.firebase.UserAccount;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.Mockito;

import java.util.concurrent.Executor;

public class LoginEspressoTest {
    @Rule
    public ActivityScenarioRule<Login> activity = new ActivityScenarioRule<>(Login.class);

    private final String email = "james@james.com";
    private final String password = "Password123!";
    private final String role = "Employer";
    Task<AuthResult> successTask;
    Task<AuthResult> failTask;

    @Mock
    FirebaseAuth mockAuth;
    UserAccount userAccount;

    @Before
    public void setup(){
        successTask = new Task<AuthResult>() {
            @NonNull
            @Override
            public Task<AuthResult> addOnFailureListener(@NonNull OnFailureListener onFailureListener) {
                return null;
            }

            @NonNull
            @Override
            public Task<AuthResult> addOnFailureListener(@NonNull Activity activity, @NonNull OnFailureListener onFailureListener) {
                return null;
            }

            @NonNull
            @Override
            public Task<AuthResult> addOnFailureListener(@NonNull Executor executor, @NonNull OnFailureListener onFailureListener) {
                return null;
            }

            @NonNull
            @Override
            public Task<AuthResult> addOnSuccessListener(@NonNull OnSuccessListener<? super AuthResult> onSuccessListener) {
                return null;
            }

            @NonNull
            @Override
            public Task<AuthResult> addOnSuccessListener(@NonNull Activity activity, @NonNull OnSuccessListener<? super AuthResult> onSuccessListener) {
                return null;
            }

            @NonNull
            @Override
            public Task<AuthResult> addOnSuccessListener(@NonNull Executor executor, @NonNull OnSuccessListener<? super AuthResult> onSuccessListener) {
                return null;
            }

            @NonNull
            public Task<AuthResult> addOnCompleteListener(@NonNull Executor executor, @NonNull OnCompleteListener<AuthResult> onCompleteListener) {
                onCompleteListener.onComplete(successTask);
                return successTask;
            }

            @Nullable
            @Override
            public Exception getException() {
                return null;
            }

            @Override
            public AuthResult getResult() {
                return null;
            }

            @Override
            public <X extends Throwable> AuthResult getResult(@NonNull Class<X> aClass) throws X {
                return null;
            }

            @Override
            public boolean isCanceled() {
                return false;
            }

            @Override
            public boolean isComplete() {
                return true;
            }

            @Override
            public boolean isSuccessful() {
                return true;
            }
        };
        failTask = new Task<AuthResult>() {
            @NonNull
            @Override
            public Task<AuthResult> addOnFailureListener(@NonNull OnFailureListener onFailureListener) {
                return null;
            }

            @NonNull
            @Override
            public Task<AuthResult> addOnFailureListener(@NonNull Activity activity, @NonNull OnFailureListener onFailureListener) {
                return null;
            }

            @NonNull
            @Override
            public Task<AuthResult> addOnFailureListener(@NonNull Executor executor, @NonNull OnFailureListener onFailureListener) {
                return null;
            }

            @NonNull
            @Override
            public Task<AuthResult> addOnSuccessListener(@NonNull OnSuccessListener<? super AuthResult> onSuccessListener) {
                return null;
            }

            @NonNull
            @Override
            public Task<AuthResult> addOnSuccessListener(@NonNull Activity activity, @NonNull OnSuccessListener<? super AuthResult> onSuccessListener) {
                return null;
            }

            @NonNull
            @Override
            public Task<AuthResult> addOnSuccessListener(@NonNull Executor executor, @NonNull OnSuccessListener<? super AuthResult> onSuccessListener) {
                return null;
            }

            @NonNull
            public Task<AuthResult> addOnCompleteListener(@NonNull Executor executor, @NonNull OnCompleteListener<AuthResult> onCompleteListener) {
                onCompleteListener.onComplete(failTask);
                return failTask;
            }

            @Nullable
            @Override
            public Exception getException() {
                return null;
            }

            @Override
            public AuthResult getResult() {
                return null;
            }

            @Override
            public <X extends Throwable> AuthResult getResult(@NonNull Class<X> aClass) throws X {
                return null;
            }

            @Override
            public boolean isCanceled() {
                return false;
            }

            @Override
            public boolean isComplete() {
                return true;
            }

            @Override
            public boolean isSuccessful() {
                return false;
            }
        };

    }

    @Test
    public void doesUIExistTest() {
        onView(ViewMatchers.withId(R.id.userEmail)).check(matches(isDisplayed()));
        onView(withId(R.id.userPassword)).check(matches(isDisplayed()));
        onView(withId(R.id.userRole)).check(matches(isDisplayed()));
        onView(withId(R.id.loginButton)).check(matches(isDisplayed()));
    }

    @Test
    public void validCredentialsTest() {
        onView(withId(R.id.userEmail)).perform(typeText(email));
        onView(withId(R.id.userPassword)).perform(typeText(password));
        onView(withId(R.id.userRole)).perform(click());
        onView(withText("Employer")).perform(click());
        onView(withId(R.id.userRole)).check(matches(withSpinnerText("Employer")));
        onView(withId(R.id.loginButton)).perform(click());

        Mockito.when(mockAuth.signInWithEmailAndPassword(email, password)).thenReturn(successTask);
        userAccount.loginAccount(mockAuth, email, password, role);
        verify(mockAuth).getCurrentUser();
    }

    @Test
    public void invalidCredentialsTest() {
        onView(withId(R.id.userEmail)).perform(typeText(email));
        onView(withId(R.id.userPassword)).perform(typeText(password));
        onView(withId(R.id.userRole)).perform(click());
        onView(withText("Employer")).perform(click());
        onView(withId(R.id.userRole)).check(matches(withSpinnerText("Employer")));
        onView(withId(R.id.loginButton)).perform(click());

        Mockito.when(mockAuth.signInWithEmailAndPassword(email, password)).thenReturn(failTask);
        userAccount.loginAccount(mockAuth, email, password, role);
        verify(mockAuth, never()).getCurrentUser();
    }

    @Test
    public void invalidRoleTest() {
        onView(withId(R.id.userEmail)).perform(typeText(email));
        onView(withId(R.id.userPassword)).perform(typeText(password));
        onView(withId(R.id.userRole)).perform(click());
        onView(withText("Employer")).perform(click());
        onView(withId(R.id.userRole)).check(matches(withSpinnerText("Employee")));
        onView(withId(R.id.loginButton)).perform(click());

        Mockito.when(mockAuth.signInWithEmailAndPassword(email, password)).thenReturn(successTask);
        userAccount.loginAccount(mockAuth, email, password, role);
        verify(mockAuth, never()).getCurrentUser();
    }
}
