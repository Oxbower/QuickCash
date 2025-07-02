package com.example.quickcash.utils.validation;

import static java.lang.Integer.parseInt;

public class PostValidation {
    public boolean validateDate(String date) {
        return date.matches("^(0?[1-9]|[12]\\d|3[01])-[A-Za-z]+-\\d{4}$");
    }

    public boolean validatePositiveNumber(String value) {
        return !value.isEmpty() && 0 <= parseInt(value);
    }
}
