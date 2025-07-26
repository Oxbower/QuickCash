package com.example.quickcash.unittests;

import static com.example.quickcash.utils.constants.TestConstants.UserRatingConstants.negativeUserRating;
import static com.example.quickcash.utils.constants.TestConstants.UserRatingConstants.newUserRating;
import static com.example.quickcash.utils.constants.TestConstants.UserRatingConstants.positiveUserRating;
import static org.junit.Assert.assertEquals;

import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.constants.TestConstants;

import org.junit.Before;
import org.junit.Test;

public class RatingUnitTests {
    UserModel positiveUser;
    UserModel negativeUser;
    UserModel newUser;

    private static final String email = TestConstants.ValidUser.EMAIL;
    private static final String password = TestConstants.ValidUser.PASSWORD;
    private static final String name = TestConstants.ValidUser.NAME;
    private static final String phoneNumber = TestConstants.ValidUser.PHONE_NUMBER;
    private static final String employee = TestConstants.ValidUser.ROLE_EMPLOYEE;
    private static final String employer = TestConstants.ValidUser.ROLE_EMPLOYER;


    @Before
    public void setup() {
        positiveUser = new UserModel();
        negativeUser = new UserModel();
        newUser = new UserModel();

        positiveUser.setUserModel(email, password, name, phoneNumber, employee);
        positiveUser.upRatings = TestConstants.UserRatingConstants.moreRatings;
        positiveUser.downRatings = TestConstants.UserRatingConstants.fewerRatings;
        negativeUser.setUserModel(email, password, name, phoneNumber, employer);
        negativeUser.upRatings = TestConstants.UserRatingConstants.fewerRatings;
        negativeUser.downRatings = TestConstants.UserRatingConstants.moreRatings;
        newUser.setUserModel(email, password, name, phoneNumber, employee);
    }

    @Test
    public void checkIfPositiveRating() {
        assertEquals(positiveUserRating, positiveUser.getPercentPositive());
    }

    @Test
    public void checkIfNegativeRating() {
        assertEquals(negativeUserRating, negativeUser.getPercentPositive());
    }

    @Test
    public void checkIfNoRating() {
        assertEquals(newUserRating, newUser.getPercentPositive());
    }
}
