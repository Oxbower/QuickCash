package com.example.quickcash.utils.constants;

import java.util.Arrays;
import java.util.List;

public class FieldConstants {
    public static final class ROLE_TYPES {
        public static final String SELECT = "Select your role";
        public static final String EMPLOYER = "Employer";
        public static final String EMPLOYEE = "Employee";
        public static final List<String> ROLE_TYPES_LIST = Arrays.asList("Select your role", "Employer", "Employee");
    }

    public static final class DURATION_UNITS {
        public static final String HOURS = "Hours";
        public static final String DAYS = "Days";
        public static final String WEEKS = "Weeks";
        public static final String MONTHS = "Months";
        public static final List<String> DURATION_UNITS_LIST = Arrays.asList("Hours", "Days", "Weeks", "Months");
    }

    public static final class RATE_TYPES {
        public static final String FIXED = "Fixed";
        public static final List<String> RATE_TYPES_LIST = Arrays.asList("Fixed");
    }

    public static final class JOB_CATEGORIES {
        public static final String SELECT = "Select Job Category";
        public static final String BABYSITTING = "Babysitting";
        public static final String YARD_WORK = "Yard Work";
        public static final String MANUAL_LABOUR = "Manual Labour";
        public static final String TECHNOLOGY = "Technology";
        public static final String TUTORING = "Tutoring";
        public static final String CLEANING = "Cleaning";
        public static final String OTHER = "Other";
        public static final List<String> JOB_CATEGORIES_LIST = Arrays.asList("Select Job Category", "Babysitting", "Yard Work", "Manual Labour", "Technology", "Tutoring", "Cleaning", "Other");
    }

    public static final class URGENCY_TYPES {
        public static final String SELECT = "Select Urgency Level";
        public static final String LOW = "Low";
        public static final String MEDIUM = "Medium";
        public static final String HIGH = "High";
        public static final List<String> URGENCY_TYPES_LIST = Arrays.asList("Select Urgency Level", "Low", "Medium", "High");
    }

    public static final class FILTER_KEYS {
        public static final String JOB_CATEGORY = "Job Category";
        public static final String MIN_PAY = "Min Pay";
        public static final String MAX_PAY = "Max Pay";
        public static final String MIN_DURATION = "Min Duration";
        public static final String MAX_DURATION = "Max Duration";
        public static final String DURATION_UNITS = "Duration Units";
        public static final String URGENCY = "Urgency";
        public static final String RADIUS = "Radius";
        public static final String USER_LATITUDE = "UserLatitude";
        public static final String USER_LONGITUDE = "UserLongitude";
        public static List<String> FILTER_KEYS_LIST = Arrays.asList("Job Categories", "Min Pay", "Max Pay", "Min Duration", "Max Duration", "Duration Units", "Urgency");
    }

    public static final class TIME_UNITS {
        public static int HOURS_IN_DAY = 24;
        public static int DAYS_IN_WEEK = 7;
        public static int DAYS_IN_MONTH = 30;
    }

    public static final class PostModelAttributes {
        public static final String POST_ID = "postId";
        public static final String TITLE = "title";
        public static final String ADDRESS = "address";
        public static final String DURATION = "duration";
        public static final String DURATION_UNIT = "durationUnit";
        public static final String RATE = "rate";
        public static final String PAY = "pay";
        public static final String DESCRIPTION = "description";
        public static final String CATEGORY = "category";
        public static final String START_DATE = "startDate";
        public static final String URGENCY = "urgency";
        public static final String EMPLOYER_NAME = "employerName";
        public static final String EMPLOYER_ID = "employerId";
        public static final String EMPLOYEE_NAME = "employeeName";
        public static final String EMPLOYEE_ID = "employeeId";
        public static final String DELETED = "deleted";
        public static final String COMPLETED = "completed";
        public static final String ACCEPTED = "accepted";
        public static final String LATITUDE = "latitude";
        public static final String LONGITUDE = "longitude";
        public static final String RATED_BY_EMPLOYER = "ratedByEmployer";
        public static final String RATED_BY_EMPLOYEE = "ratedByEmployee";
        public static final String TRANSACTION_ID = "transactionID";
    }

    public static final class UserModelAttributes {
        public static final String EMAIL = "email";
        public static final String PHONE_NUMBER = "phoneNumber";
        public static final String NAME = "name";
        public static final String PAYPAL_LINKED = "linkedPayPal";
        public static final String ROLE = "role";
        public static final String RADIUS = "locationRadius";
        public static final String UP_RATINGS = "upRatings";
        public static final String DOWN_RATINGS = "downRatings";
        public static final String TOTAL_INCOME = "totalIncome";
        public static final String LATITUDE = "latitude";
        public static final String LONGITUDE = "longitude";
    }

    public static final class PayPalAttributes {
        public static final String RESPONSE = "response";
        public static final String ID = "id";
    }

    public static final class RatingAttributes {
        public static final String UNRATED = "Unrated";
    }
}
