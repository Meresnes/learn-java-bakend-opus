package course.ch11.auth;

import course.ch11.account.AccountResponse;
import org.springframework.stereotype.Service;

/**
 * Регистрация и вход. Вызывается из готового AuthController.
 *
 * Теория и задания: chapters/11-security-jwt/theory/01-filter-chain-passwords.md (регистрация)
 *                   chapters/11-security-jwt/theory/02-jwt.md (вход)
 *
 * Зависимости и конструктор добавляй сам. Сигнатуры методов не меняй.
 */
@Service
public class AuthService {

    // ════════════════════════════════════════════════════════════════
    // УРОК 1, ШАГ 3. Регистрация нового пользователя.
    // ════════════════════════════════════════════════════════════════
    public AccountResponse register(RegisterRequest request) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("Урок 1, ШАГ 3 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // УРОК 2, ШАГ 2. Вход: проверка имени и пароля, выдача токена.
    // ════════════════════════════════════════════════════════════════
    public TokenResponse login(LoginRequest request) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("Урок 2, ШАГ 2 ещё не сделан");
    }
}
