package course.ch00;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Эталонные решения к уроку 3. */
public class TsToJava {

    public static String httpStatusText(int code) {
        return switch (code) {
            case 200 -> "OK";
            case 201 -> "Created";
            case 204 -> "No Content";
            case 400 -> "Bad Request";
            case 401 -> "Unauthorized";
            case 403 -> "Forbidden";
            case 404 -> "Not Found";
            default -> (code >= 500 && code <= 599) ? "Server Error" : "Unknown";
        };
    }

    public static String formatPrice(long cents) {
        // BigDecimal.valueOf(1234, 2) == 12.34 — точная десятичная арифметика, без double.
        return BigDecimal.valueOf(cents, 2).toPlainString() + " RUB";
    }

    public static List<String> parseTags(String input) {
        List<String> result = new ArrayList<>();
        if (input == null || input.isEmpty()) {
            return result;
        }
        for (String part : input.split(",")) {
            String tag = part.strip().toLowerCase();
            if (!tag.isEmpty() && !result.contains(tag)) {
                result.add(tag);
            }
        }
        return result;
    }

    public static String initials(String fullName) {
        String trimmed = fullName.strip();
        if (trimmed.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (String word : trimmed.split("\\s+")) {
            sb.append(Character.toUpperCase(word.charAt(0))).append('.');
        }
        return sb.toString();
    }

    public static String maskEmail(String email) {
        int at = email.indexOf('@');
        if (at <= 0) {
            throw new IllegalArgumentException("Invalid email: " + email);
        }
        String local = email.substring(0, at);
        String domain = email.substring(at);
        String masked = local.length() == 1
                ? local + "***"
                : local.charAt(0) + "***" + local.charAt(local.length() - 1);
        return masked + domain;
    }

    public static boolean isStrongPassword(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }
        boolean digit = false, upper = false, lower = false;
        for (char c : password.toCharArray()) {
            if (Character.isWhitespace(c)) return false;
            if (Character.isDigit(c)) digit = true;
            else if (Character.isUpperCase(c)) upper = true;
            else if (Character.isLowerCase(c)) lower = true;
        }
        return digit && upper && lower;
    }
}
