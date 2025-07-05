package com.example.quickcash.utils.constants;

public class TestConstants {
    public static final class ValidUser {
        public static final String NAME = "Valid User";
        public static final String EMAIL = "valid@email.com";
        public static final String PHONE_NUMBER = "9025551234";
        public static final String PASSWORD = "ValidPassword123!";
        public static final String ROLE_EMPLOYEE = "Employee";
        public static final String ROLE_EMPLOYER = "Employer";
    }
    public static final class InvalidUser {
        public static final String NAME = "Invalid User 123";
        public static final String EMAIL = "invalid@email";
        public static final String PHONE_NUMBER = "902555";
        public static final String PASSWORD = "InvalidPassword";
        public static final String ROLE = "Select your role";
    }

    public static final class LocationConstants {
        public static final String VALID = "6283 Alumni Crescent, Halifax, NS B3H 4R2";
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

    }
}
