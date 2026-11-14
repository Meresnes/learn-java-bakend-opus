package course.ch13.auth;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

/** Готовый код. Ответ на вход: токен и сведения о пользователе для интерфейса. */
public record TokenResponse(
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String token,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) long expiresIn,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) String username,
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) List<String> roles) {
}
