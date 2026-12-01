package com.dietlog.util;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Provides reusable validation methods for console input.
 *
 * Handles text, numeric values and date validation.
 */
public final class InputValidator {

    private InputValidator() {
        // Prevent object creation.
    }

    /**
     * Validates non-empty text input.
     */
    public static String validateText(
            String value,
            String fieldName) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " cannot be empty."
            );
        }

        return value.trim();
    }

    /**
     * Parses an integer within the specified range.
     */
    public static int parseInteger(
            String value,
            int minimum,
            int maximum,
            String fieldName) {

        try {
            int number = Integer.parseInt(value.trim());

            if (number < minimum || number > maximum) {
                throw new IllegalArgumentException(
                        fieldName + " must be between "
                                + minimum + " and " + maximum + "."
                );
            }

            return number;

        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    fieldName + " must be a valid integer."
            );
        }
    }

    /**
     * Parses a positive decimal number.
     */
    public static double parsePositiveDouble(
            String value,
            String fieldName) {

        try {
            double number = Double.parseDouble(value.trim());

            if (!Double.isFinite(number) || number <= 0) {
                throw new IllegalArgumentException(
                        fieldName + " must be a positive number."
                );
            }

            return number;

        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    fieldName + " must be a valid number."
            );
        }
    }

    /**
     * Parses a non-negative decimal number.
     */
    public static double parseNonNegativeDouble(
            String value,
            String fieldName) {

        try {
            double number = Double.parseDouble(value.trim());

            if (!Double.isFinite(number) || number < 0) {
                throw new IllegalArgumentException(
                        fieldName + " cannot be negative."
                );
            }

            return number;

        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    fieldName + " must be a valid number."
            );
        }
    }

    /**
     * Parses a date using ISO format: yyyy-MM-dd.
     */
    public static LocalDate parseDate(String value) {

        try {
            return LocalDate.parse(
                    validateText(value, "Date")
            );

        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException(
                    "Invalid date. Use yyyy-MM-dd format."
            );
        }
    }
}