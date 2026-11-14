package course.ch00;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Урок 3. Переводим TypeScript на Java.
 *
 * <p>В каждом методе в комментарии дан исходный TS-код. Перепиши его на Java.
 * <br>Тесты: {@code TsToJavaTest}. Запуск: {@code ./gradlew :ch00-setup:test --tests "*TsToJavaTest"}
 */
public class TsToJava {

    // ════════════════════════════════════════════════════════════════
    // ШАГ 1. httpStatusText — текст HTTP-статуса по его коду.
    // ════════════════════════════════════════════════════════════════
    public static String httpStatusText(int code) {
        // твой код здесь ↓
        String res = switch (code) {
            case 200 -> "OK";
            case 201 -> "Created";
            case 204 -> "No Content";
            case 400 -> "Bad Request";
            case 401 -> "Unauthorized";
            case 403 -> "Forbidden";
            case 404 -> "Not Found";

            default -> code >= 500 && code <= 599 ? "Server Error": "Unknown";
        };

        return res;
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. formatPrice — цена из копеек в строку: 1234 → "12.34 RUB".
    // ════════════════════════════════════════════════════════════════
    public static String formatPrice(long cents) {
        // твой код здесь ↓
        String formatedValue = BigDecimal.valueOf(cents, 2).toPlainString();
        return formatedValue + " RUB";
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. parseTags — строка с тегами через запятую → список тегов.
    // ════════════════════════════════════════════════════════════════
    public static List<String> parseTags(String input) {
        // твой код здесь ↓
        if (input == null) {
            return new ArrayList<>();
        }

        String[] list = input.strip().toLowerCase().split(",");

        ArrayList<String> res = new ArrayList<>();

        for (String w : list) {
            if (!res.contains(w) && !w.trim().isEmpty()) {
                res.add(w.strip());
            }
        }

        return res;
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 4. initials — инициалы из полного имени: "ivan petrov" → "I.P."
    // ════════════════════════════════════════════════════════════════
    public static String initials(String fullName) {
        StringBuilder res = new StringBuilder();

        for (String w : fullName.split("\\s+")) {
            if (!w.isEmpty()) {
                res.append(w.trim().toUpperCase().charAt(0)).append(".");
            }

        }
        return res.toString();
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 5. maskEmail — маскирование e-mail: "romeo@mail.com" → "r***o@mail.com".
    // ════════════════════════════════════════════════════════════════
    public static String maskEmail(String email) {
        // твой код здесь ↓
        StringBuilder res = new StringBuilder();

        int dogIndex = email.indexOf("@");

        if (dogIndex > 1) {
            res.append(email.charAt(0));
            res.append("***");
            res.append(email.charAt(dogIndex - 1));
            res.append(email.substring(dogIndex));
        } else if (dogIndex == 1) {
            res.append(email.charAt(0));
            res.append("***");;
            res.append(email.substring(dogIndex));
        } else {
            throw new IllegalArgumentException(email);
        }

        return res.toString();
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 6 ★. isStrongPassword — проверка сложности пароля.
    // ════════════════════════════════════════════════════════════════
    public static boolean isStrongPassword(String password) {
        // твой код здесь ↓
        boolean correctLength = false;
        boolean hasChar = false;
        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasSpace = false;

        if (password == null) {
            return false;
        }


        for (char k : password.toCharArray()) {
            if (!hasChar && Character.isDigit(k)) {
                hasChar = true;
            }

            if (!hasUpper && Character.isUpperCase(k)) {
                hasUpper = true;
            }

            if (!hasLower && Character.isLowerCase(k)) {
                hasLower = true;
            }

            if (!hasSpace && k == ' ') {
                hasSpace = true;
            }
        }

        if (password.length() >= 8 ) {
            correctLength = true;
        }

        return hasChar && correctLength && hasUpper && hasLower && !hasSpace;
    }
}
