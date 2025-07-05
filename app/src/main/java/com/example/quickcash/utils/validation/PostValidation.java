package com.example.quickcash.utils.validation;

import static java.lang.Integer.parseInt;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class PostValidation {
    public boolean validateDate(String date) {
        if (!date.matches("^(0?[1-9]|[12]\\d|3[01])-[A-Z][a-z]+-\\d{4}$")) return false;
        LocalDate currentDate = LocalDate.now();
        DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("d-MMMM-yyyy", Locale.ENGLISH);
        LocalDate formattedInputDate = LocalDate.parse(date, dateFormat);
        return currentDate.isBefore(formattedInputDate);
    }

    // Fix this method -- inverted and no idea why it exists -KP.
    public boolean validatePositiveNumber(String value) {
        return !value.isEmpty() && 0 <= parseInt(value);
    }
}
