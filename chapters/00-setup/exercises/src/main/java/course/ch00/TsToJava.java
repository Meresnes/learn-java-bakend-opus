package course.ch00;

import java.util.List;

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
        throw new UnsupportedOperationException("ШАГ 1 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. formatPrice — цена из копеек в строку: 1234 → "12.34 RUB".
    // ════════════════════════════════════════════════════════════════
    public static String formatPrice(long cents) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 2 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. parseTags — строка с тегами через запятую → список тегов.
    // ════════════════════════════════════════════════════════════════
    public static List<String> parseTags(String input) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 3 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 4. initials — инициалы из полного имени: "ivan petrov" → "I.P."
    // ════════════════════════════════════════════════════════════════
    public static String initials(String fullName) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 4 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 5. maskEmail — маскирование e-mail: "romeo@mail.com" → "r***o@mail.com".
    // ════════════════════════════════════════════════════════════════
    public static String maskEmail(String email) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 5 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 6 ★. isStrongPassword — проверка сложности пароля.
    // ════════════════════════════════════════════════════════════════
    public static boolean isStrongPassword(String password) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 6 ещё не сделан");
    }
}
