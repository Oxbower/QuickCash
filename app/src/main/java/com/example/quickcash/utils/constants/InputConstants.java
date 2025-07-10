package com.example.quickcash.utils.constants;

import java.util.Arrays;
import java.util.List;

public class InputConstants {
    public static final List<String> ROLE_TYPES = Arrays.asList("Select your role", "Employer", "Employee");

    public static final List<String> DURATION_UNITS = Arrays.asList("Hours", "Days", "Weeks", "Months");
    public static final List<String> RATE_TYPES = Arrays.asList("Hourly", "Fixed");
    public static final List<String> JOB_CATEGORIES = Arrays.asList("Select Job Category", "Babysitting", "Yard Work", "Manual Labour", "Technology", "Tutoring", "Cleaning", "Other");
    public static final List<String> URGENCY_TYPES = Arrays.asList("Select Urgency Level", "Low", "Medium", "High");

    public static List<String> FILTER_KEYS = Arrays.asList("Job Type", "Min Pay", "Max Pay", "Min Duration", "Max Duration", "Duration Units", "Urgency");
    public static int HOURS_IN_DAY = 24;
    public static int DAYS_IN_WEEK = 7;
    public static int DAYS_IN_MONTH = 30;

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
    }
}
