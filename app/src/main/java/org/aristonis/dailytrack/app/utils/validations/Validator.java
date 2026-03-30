package org.aristonis.dailytrack.app.utils.validations;

import java.util.regex.Pattern;

/**
 * Utility class for common validation and sanitization logic.
 */
public class Validator {

    private static final Pattern HEX_COLOR_PATTERN = Pattern.compile("^#([A-Fa-f0-9]{6}|[A-Fa-f0-9]{8})$");
    public static final int MAX_NAME_LENGTH = 50;

    public static boolean required(String input) {
        return input != null && !input.trim().isEmpty();
    }

    public static boolean minLength(String input, int min) {
        return input != null && input.trim().length() >= min;
    }

    public static boolean maxLength(String input, int max) {
        return input != null && input.trim().length() <= max;
    }

    public static boolean isValidHexColor(String color) {
        return color != null && HEX_COLOR_PATTERN.matcher(color).matches();
    }

    public static String sanitize(String input) {
        if (input == null) return "";
        // Trim and replace multiple spaces with a single space
        return input.trim().replaceAll("\\s+", " ");
    }
}
