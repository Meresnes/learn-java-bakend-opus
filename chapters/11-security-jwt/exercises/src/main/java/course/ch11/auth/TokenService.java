package course.ch11.auth;

import org.springframework.stereotype.Service;

import java.util.List;

/**
 * УРОК 2, ШАГ 1. Выдача JWT.
 *
 * Теория и задание: chapters/11-security-jwt/theory/02-jwt.md
 * Проверка шага:    ./gradlew :ch11-security-jwt:test --tests "*JwtTest.step01*"
 *
 * Зависимости и конструктор добавляй сам. Сигнатуру issue не меняй.
 */
@Service
public class TokenService {

    // ════════════════════════════════════════════════════════════════
    // УРОК 2, ШАГ 1. Токен для пользователя с указанными ролями (без префикса ROLE_).
    // ════════════════════════════════════════════════════════════════
    public TokenResponse issue(String username, List<String> roles) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("Урок 2, ШАГ 1 ещё не сделан");
    }
}
