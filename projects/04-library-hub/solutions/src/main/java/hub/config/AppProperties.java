package hub.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/** Настройки раздела app (application.yml). */
@ConfigurationProperties("app")
@Validated
public record AppProperties(@Valid @NotNull Jwt jwt, @Valid @NotNull Admin admin, @Valid @NotNull Loans loans) {

    public record Jwt(@NotBlank String secret, @NotNull Duration ttl) {
    }

    public record Admin(@NotBlank String username, @NotBlank @Size(min = 8) String password) {
    }

    public record Loans(@Min(1) int maxActive, @Min(1) int days) {
    }
}
