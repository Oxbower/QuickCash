package com.example.quickcash.unittests;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;

import android.provider.ContactsContract;

import com.example.quickcash.models.PostModel;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.constants.TestConstants;
import com.example.quickcash.utils.firebase.AuthManager;
import com.example.quickcash.utils.validation.PostingDetailsValidation;
import com.example.quickcash.utils.validation.UserValidation;

import org.junit.Before;
import org.junit.Test;

public class PostDetailsTest {
    private PostModel post;
    private PostingDetailsValidation validator;
    private UserValidation userValidator;
    private AuthManager mockAuthManager;
    private UserModel  havePaypalEmail ;
    private UserModel noPayPalEmail;
    private static final String email = TestConstants.ValidUser.EMAIL;
    private static final String paypalEmail = TestConstants.ValidUser.EMAIL;
    private static final String password = TestConstants.ValidUser.PASSWORD;
    private static final String name = TestConstants.ValidUser.NAME;
    private static final String phoneNumber = TestConstants.ValidUser.PHONE_NUMBER;
    private static final String employee = TestConstants.ValidUser.ROLE_EMPLOYEE;


    @Before
    public void setup() {
        post = new PostModel();
        validator = new PostingDetailsValidation();
        userValidator= new UserValidation();
        mockAuthManager = mock(AuthManager.class);

        havePaypalEmail = new UserModel();
        noPayPalEmail = new UserModel();

        havePaypalEmail.setUserModel(email, paypalEmail, password, name, phoneNumber, employee);
        noPayPalEmail.setUserModel(email, password, name, phoneNumber, employee);
    }

    @Test
    public void testShouldShowAcceptButton() {
        post.accepted = false; post.completed = false;
        assertTrue(validator.showAcceptButton(post, false));
    }

    @Test
    public void testShouldShowDeleteButton() {
        post.completed = false; post.accepted = false;
        assertTrue(validator.showDeleteButton(post, true));
    }

    @Test
    public void testShouldNotShowDeleteButton() {
        post.completed = false; post.accepted = false;
        assertFalse(validator.showDeleteButton(post, false));

        post.completed = false; post.accepted = true;
        assertFalse(validator.showDeleteButton(post, true));

        post.completed = true; post.accepted = true;
        assertFalse(validator.showDeleteButton(post, true));
    }

    @Test
    public void testShouldNotShowAcceptButton() {
        post.completed = false; post.accepted = false;
        assertFalse(validator.showAcceptButton(post, true));

        post.completed = false; post.accepted = true;
        assertFalse(validator.showAcceptButton(post, false));

        post.completed = true; post.accepted = true;
        assertFalse(validator.showAcceptButton(post, false));
    }

    @Test
    public void testAcceptButtonAvailable(){
        /*Create a new variable in Usermodel called paypalEmail, and in UserValidation it will
   check whether the paypalEmaill exist or not, if exist return false, if not exist return true.*/
        assertTrue(userValidator.notSetPaypal(noPayPalEmail));
        assertFalse(userValidator.notSetPaypal(havePaypalEmail));
    }
}
