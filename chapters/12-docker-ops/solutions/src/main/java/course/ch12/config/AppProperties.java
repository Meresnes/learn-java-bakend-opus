package course.ch12.config;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.nio.file.Path;

/** Настройки приложения из раздела app (эталон). Неверные значения не дают приложению стартовать. */
@ConfigurationProperties("app")
@Validated
public record AppProperties(
        @NotBlank String name,
        @NotBlank @Size(min = 32) String jwtSecret,
        @Min(1) @Max(20) int maxLoansPerUser,
        @NotNull Path storageDir) {
}
