package com.example.quickcash.utils.validation;

import com.example.quickcash.utils.constants.InputConstants;

public class SearchValidation {
    public boolean isMinLessThanMax(int min, int max) {
        return min <= max;
    }

    public boolean isValidJobType(String jobType) {
        return !jobType.equals(InputConstants.JOB_CATEGORIES.get(0));
    }

    public boolean isValidUrgency(String urgency) {
        return !urgency.equals(InputConstants.URGENCY_TYPES.get(0));
    }
}
