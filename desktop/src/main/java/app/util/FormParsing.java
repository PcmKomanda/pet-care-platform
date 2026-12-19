package app.util;

import javafx.scene.control.TextInputControl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public final class FormParsing {

    private static final DateTimeFormatter DATE_TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private FormParsing() {
    }

    public static int parseInt(String text, String errorMessage) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(errorMessage);
        }
    }

    public static BigDecimal parseBigDecimal(String text, String errorMessage) {
        try {
            return new BigDecimal(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(errorMessage);
        }
    }

    public static BigDecimal parseOptionalBigDecimal(String text, String errorMessage) {
        if (text == null || text.isBlank()) {
            return null;
        }
        return parseBigDecimal(text, errorMessage);
    }

    public static LocalDateTime parseDateTime(String text, String errorMessage) {
        try {
            return LocalDateTime.parse(text.trim(), DATE_TIME_FORMAT);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException(errorMessage);
        }
    }

    public static LocalDateTime parseDateTime(LocalDate date, String time, String errorMessage) {
        try {
            if (date == null) {
                throw new IllegalArgumentException(errorMessage);
            }
            return date.atTime(LocalTime.parse(time.trim()));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(errorMessage);
        }
    }

    public static LocalTime parseTime(String text, String errorMessage) {
        try {
            return LocalTime.parse(text.trim(), DateTimeFormatter.ofPattern("HH:mm"));
        } catch (RuntimeException e) {
            throw new IllegalArgumentException(errorMessage);
        }
    }

    public static String textOrNull(TextInputControl field) {
        String text = field.getText();
        return text == null || text.isBlank() ? null : text.trim();
    }
}
