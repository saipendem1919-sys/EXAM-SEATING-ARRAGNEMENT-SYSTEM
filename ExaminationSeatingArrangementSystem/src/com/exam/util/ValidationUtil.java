package com.exam.util;

import com.exam.exception.InvalidDataException;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class ValidationUtil {

    private ValidationUtil() {
    }

    public static String requireNonEmpty(String value, String fieldName) throws InvalidDataException {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidDataException(fieldName + " cannot be empty.");
        }
        return value.trim();
    }

    public static void requirePositive(int value, String fieldName) throws InvalidDataException {
        if (value <= 0) {
            throw new InvalidDataException(fieldName + " must be greater than 0.");
        }
    }

    public static void requireSemesterRange(int semester) throws InvalidDataException {
        if (semester < 1 || semester > 8) {
            throw new InvalidDataException("Semester must be between 1 and 8.");
        }
    }

    public static LocalDate validateDate(String dateText) throws InvalidDataException {
        requireNonEmpty(dateText, "Exam date");
        try {
            return LocalDate.parse(dateText.trim());
        } catch (DateTimeParseException e) {
            throw new InvalidDataException("Invalid date format. Use YYYY-MM-DD.");
        }
    }

    public static void requireSelection(Object selectedValue, String fieldName) throws InvalidDataException {
        if (selectedValue == null) {
            throw new InvalidDataException("Please select " + fieldName + ".");
        }
    }
}