package com.example.quickcash.utils.validation;

import com.example.quickcash.utils.constants.FieldConstants;

public class SearchValidation {
    public boolean isMinLessThanMax(int min, int max) {
        return min <= max;
    }

    public boolean isValidJobType(String jobType) {
        return !jobType.equals(FieldConstants.JOB_CATEGORIES.SELECT);
    }

    public boolean isValidUrgency(String urgency) {
        return !urgency.equals(FieldConstants.URGENCY_TYPES.SELECT);
    }
}
