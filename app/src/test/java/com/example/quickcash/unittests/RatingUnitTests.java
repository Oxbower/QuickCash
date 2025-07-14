package com.example.quickcash.unittests;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;

import com.example.quickcash.controllers.UserController;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.constants.TestConstants;

import org.junit.Before;
import org.junit.Test;

public class RatingUnitTests {
    UserController mockController;

    UserModel positiveUser;
    UserModel negativeUser;
    UserModel newUser;

    private static final String email = TestConstants.ValidUser.EMAIL;
    private static final String password = TestConstants.ValidUser.PASSWORD;
    private static final String name = TestConstants.ValidUser.NAME;
    private static final String phoneNumber = TestConstants.ValidUser.PHONE_NUMBER;
    private static final String employee = TestConstants.ValidUser.ROLE_EMPLOYEE;
    private static final String employer = TestConstants.ValidUser.ROLE_EMPLOYER;

    private static final int upRatings = 8;
    private static final int downRatings = 2;
    private static final int noRatings = 0;
    private static final String positiveUserRating = "80%";
    private static final String negativeUserRating = "20%";
    private static final String newUserRating = "Unrated";

    @Before
    public void setup() {
        mockController = mock(UserController.class);
        positiveUser = new UserModel();
        negativeUser = new UserModel();
        newUser = new UserModel();

        positiveUser.setUserModel(email, password, name, phoneNumber, employee, upRatings, downRatings);
        negativeUser.setUserModel(email, password, name, phoneNumber, employer, downRatings, upRatings);
        newUser.setUserModel(email, password, name, phoneNumber, employee, noRatings, noRatings);
    }

    @Test
    public void checkIfPositiveRating() {
        assertEquals(positiveUserRating, mockController.getPercentPositive(positiveUser.upRatings, positiveUser.downRatings));
    }

    @Test
    public void checkIfNegativeRating() {
        assertEquals(negativeUserRating, mockController.getPercentPositive(negativeUser.upRatings, negativeUser.downRatings));
    }

    @Test
    public void checkIfNoRating() {
        assertEquals(newUserRating, mockController.getPercentPositive(newUser.upRatings, newUser.downRatings));
    }
}
