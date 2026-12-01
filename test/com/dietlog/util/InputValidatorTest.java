package com.dietlog.util;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class InputValidatorTest {

    @Test
    void shouldValidateTextSuccessfully() {

        String result = InputValidator.validateText(
                "  Arsh  ", "Name"
        );

        assertEquals("Arsh", result);
    }

    @Test
    void shouldRejectEmptyText() {

        assertThrows(
                IllegalArgumentException.class,
                () -> InputValidator.validateText(" ", "Name")
        );
    }

    @Test
    void shouldRejectNullText() {

        assertThrows(
                IllegalArgumentException.class,
                () -> InputValidator.validateText(null, "Name")
        );
    }

    @Test
    void shouldParseIntegerSuccessfully() {

        int result = InputValidator.parseInteger(
                "20", 1, 100, "Age"
        );

        assertEquals(20, result);
    }

    @Test
    void shouldRejectIntegerBelowMinimum() {

        assertThrows(
                IllegalArgumentException.class,
                () -> InputValidator.parseInteger(
                        "0", 1, 100, "Age"
                )
        );
    }

    @Test
    void shouldRejectIntegerAboveMaximum() {

        assertThrows(
                IllegalArgumentException.class,
                () -> InputValidator.parseInteger(
                        "150", 1, 100, "Age"
                )
        );
    }

    @Test
    void shouldRejectInvalidInteger() {

        assertThrows(
                IllegalArgumentException.class,
                () -> InputValidator.parseInteger(
                        "abc", 1, 100, "Age"
                )
        );
    }

    @Test
    void shouldParsePositiveDoubleSuccessfully() {

        double result = InputValidator.parsePositiveDouble(
                "55.5", "Weight"
        );

        assertEquals(55.5, result, 0.001);
    }

    @Test
    void shouldRejectZeroPositiveDouble() {

        assertThrows(
                IllegalArgumentException.class,
                () -> InputValidator.parsePositiveDouble(
                        "0", "Weight"
                )
        );
    }

    @Test
    void shouldRejectNegativeDouble() {

        assertThrows(
                IllegalArgumentException.class,
                () -> InputValidator.parsePositiveDouble(
                        "-5", "Weight"
                )
        );
    }

    @Test
    void shouldParseNonNegativeDoubleSuccessfully() {

        double result = InputValidator.parseNonNegativeDouble(
                "0", "Calories"
        );

        assertEquals(0, result, 0.001);
    }

    @Test
    void shouldRejectNegativeNonNegativeDouble() {

        assertThrows(
                IllegalArgumentException.class,
                () -> InputValidator.parseNonNegativeDouble(
                        "-10", "Calories"
                )
        );
    }

    @Test
    void shouldParseValidDateSuccessfully() {

        LocalDate result = InputValidator.parseDate(
                "2026-11-18"
        );

        assertEquals(
                LocalDate.of(2026, 11, 18),
                result
        );
    }

    @Test
    void shouldRejectInvalidDateFormat() {

        assertThrows(
                IllegalArgumentException.class,
                () -> InputValidator.parseDate("18-11-2026")
        );
    }

    @Test
    void shouldRejectEmptyDate() {

        assertThrows(
                IllegalArgumentException.class,
                () -> InputValidator.parseDate(" ")
        );
    }
}