package course.ch11.auth;

/**
 * Готовый код. Ответ на вход.
 *
 * @param token     JWT, который клиент присылает в заголовке {@code Authorization: Bearer <token>}
 * @param tokenType всегда {@code Bearer}
 * @param expiresIn сколько секунд токен действителен
 */
public record TokenResponse(String token, String tokenType, long expiresIn) {
}
