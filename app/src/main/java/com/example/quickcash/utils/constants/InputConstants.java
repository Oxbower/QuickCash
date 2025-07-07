package com.example.quickcash.utils.constants;

import java.util.Arrays;
import java.util.List;

public class InputConstants {
    public static final List<String> ROLE_TYPES = Arrays.asList("Select your role", "Employer", "Employee");

    public static final List<String> DURATION_UNITS = Arrays.asList("Hours", "Days", "Weeks", "Months");
    public static final List<String> RATE_TYPES = Arrays.asList("Hourly", "Fixed");
    public static final List<String> JOB_TYPES = Arrays.asList("Select Job Category", "Babysitting", "Yard Work", "Manual Labour", "Technology", "Tutoring", "Cleaning");
    public static final List<String> URGENCY_TYPES = Arrays.asList("Select Urgency Level", "Low", "Medium", "High");

    public static List<String> FILTER_KEYS = Arrays.asList("Job Type", "Min Pay", "Max Pay", "Min Duration", "Max Duration", "Duration Units", "Urgency");
    public static int HOURS_IN_DAY = 24;
    public static int DAYS_IN_WEEK = 7;
    public static int DAYS_IN_MONTH = 30;
}
