package com.example.quickcash.utils.constants;

public class TestConstants {
    public static final class ValidUser {
        public static final String NAME = "Valid User";
        public static final String EMAIL = "valid@email.com";
        public static final String PHONE_NUMBER = "9025551234";
        public static final String PASSWORD = "ValidPassword123!";
        public static final String ROLE_EMPLOYEE = "Employee";
        public static final String ROLE_EMPLOYER = "Employer";
        public static final String UID = "123456789";
        public static final int UP_RATINGS = 500;
        public static final int DOWN_RATINGS = 500;
        public static final double TOTAL_INCOME = 300.0;
        public static final int RADIUS = 5;
    }

    public static final class InvalidUser {
        public static final String NAME = "Invalid User 123";
        public static final String EMAIL = "invalid@email";
        public static final String PHONE_NUMBER = "902555";
        public static final String PASSWORD = "InvalidPassword";
        public static final String ROLE = "Select your role";
    }

    public static final class LocationConstants {
        public static final String VALID = "6283 Alumni Crescent, Halifax, NS B3H 4R2, Canada";
        public static final String INVALID = "asdjaldj1oij3131231djalskda";
        public static final String PARTIAL = "Location Rd,";
    }

    public static final class JobPost {
        public static final String POSTER_ID = "fake123";
        public static final String TITLE = "test creating job post";
        public static final String ADDRESS = LocationConstants.VALID;
        public static final String DURATION = "5";
        public static final String DURATION_UNIT = "Hours";
        public static final String URGENCY = "High";
        public static final String RATE = "Fixed";
        public static final String PAY = "16";
        public static final String DESCRIPTION = "fake job description";
        public static final String JOB_TYPE = "Technology";
        public static final String START_DATE = "25-December-2025";
        public static final String START_DAY = "25";
        public static final String START_MONTH = "December";
        public static final String START_YEAR = "2025";
        public static final String EMPLOYEE_ID = "fake456";
    }

    public static final class JobPost1 {
        public static final String POST_ID = "Job Post 1";
        public static final String POSTER_ID = "JobPoster1";
        public static final String POSTER_NAME = "Poster 1";
        public static final String TITLE = "The Industrial Revolution and its Consequences 1";
        public static final String ADDRESS = "123 Street Rd";
        public static final String DURATION = "1";
        public static final String DURATION_UNIT = "Hours";
        public static final String RATE = "Fixed";
        public static final String PAY = "11";
        public static final String DESCRIPTION = "Test job description 1.";
        public static final String JOB_TYPE = "Babysitting";
        public static final String START_DATE = "1-September-2025";
        public static final String URGENCY = "Low";
    }

    public static final class JobPost2 {
        public static final String POST_ID = "Job Post 2";
        public static final String POSTER_ID = "JobPoster2";
        public static final String POSTER_NAME = "Poster 2";
        public static final String TITLE = "Quiz Employment Listing 2";
        public static final String ADDRESS = "234 Street Rd";
        public static final String DURATION = "2";
        public static final String DURATION_UNIT = "Days";
        public static final String RATE = "Fixed";
        public static final String PAY = "22";
        public static final String DESCRIPTION = "Test job description 2.";
        public static final String JOB_TYPE = "Babysitting";
        public static final String START_DATE = "1-September-2025";
        public static final String URGENCY = "Medium";
    }

    public static final class JobPost3 {
        public static final String POST_ID = "Job Post 3";
        public static final String POSTER_ID = JobPost1.POSTER_ID;
        public static final String POSTER_NAME = JobPost1.POSTER_NAME;
        public static final String TITLE = "Test Job Post 3";
        public static final String ADDRESS = "345 Street Rd";
        public static final String DURATION = "3";
        public static final String DURATION_UNIT = "Weeks";
        public static final String RATE = "Fixed";
        public static final String PAY = "333";
        public static final String DESCRIPTION = "Test job description 3.";
        public static final String JOB_TYPE = "Yard Work";
        public static final String START_DATE = "15-September-2025";
        public static final String URGENCY = "High";
    }

    public static final class JobPost4 {
        public static final String POST_ID = "Job Post 4";
        public static final String POSTER_ID = "JobPoster4";
        public static final String POSTER_NAME = "Poster 4";
        public static final String TITLE = "Test Job Post 4";
        public static final String ADDRESS = "456 Street Rd";
        public static final String DURATION = "4";
        public static final String DURATION_UNIT = "Months";
        public static final String RATE = "Fixed";
        public static final String PAY = "4444";
        public static final String DESCRIPTION = "Test job description 4.";
        public static final String JOB_TYPE = "Technology";
        public static final String START_DATE = "15-October-2025";
        public static final String URGENCY = "High";
    }

    public static final class User1 {
        public static final String EMPLOYEE_ID = "ID 1";
        public static final String ACCOUNT_NAME = "Testing User 1";
        public static final String JOB_TITLE = "Testing Title 1";
        public static final String USER_RATING = "80%";
    }

    public static final class User2 {
        public static final String EMPLOYEE_ID = User1.EMPLOYEE_ID;
        public static final String ACCOUNT_NAME = User1.ACCOUNT_NAME;
        public static final String JOB_TITLE = "Testing Title 2";
        public static final String USER_RATING = "80%";
    }

    public static final class User3 {
        public static final String EMPLOYEE_ID = "ID 3";
        public static final String ACCOUNT_NAME = "Testing User 3";
        public static final String JOB_TITLE = "Testing Title 3";
        public static final String USER_RATING = "50%";
    }

    public static final class UserRatingConstants {
        public static final String positiveUserRating = "80%";
        public static final String negativeUserRating = "20%";
        public static final String newUserRating = "Unrated";
        public static final int moreRatings = 8;
        public static final int fewerRatings = 2;
    }

    public static final class UpdatedUserInfo {
        public static final String NEW_NAME = "New Name";
        public static final String NEW_PHONE = "9025554321";
        public static final String NEW_RADIUS = "3";
    }
}
