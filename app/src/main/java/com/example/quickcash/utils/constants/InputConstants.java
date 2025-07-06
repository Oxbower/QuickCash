package com.example.quickcash.utils.constants;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class InputConstants {
    public static final List<String> ROLE_TYPES = Arrays.asList("Select your role", "Employer", "Employee");

    public static final List<String> DURATION_UNITS = Arrays.asList("Hours", "Days", "Weeks", "Months");
    public static final List<String> RATE_TYPES = Arrays.asList("Hourly", "Fixed");
    public static List<String> JOB_TYPES = new ArrayList<>(Arrays.asList("Select Job Category", "Babysitting", "Yard Work", "Manual Labour", "Technology", "Tutoring", "Cleaning"));
    public static List<String> URGENCY_TYPES = new ArrayList<>(Arrays.asList("Select Urgency Level", "Low", "Medium", "High"));
}
