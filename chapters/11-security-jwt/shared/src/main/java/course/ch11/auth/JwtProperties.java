package course.ch11.auth;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * Готовый код. Настройки JWT из application.yml (раздел app.jwt).
 *
 * @param secret секретный ключ подписи в Base64, не короче 32 байт
 * @param ttl    сколько живёт токен
 */
@ConfigurationProperties("app.jwt")
public record JwtProperties(String secret, Duration ttl) {
}
