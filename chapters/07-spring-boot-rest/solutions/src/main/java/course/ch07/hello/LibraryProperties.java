package course.ch07.hello;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Настройки библиотеки из application.yml (блок library).
 */
@ConfigurationProperties(prefix = "library")
public record LibraryProperties(String name, int loanDays, int maxBooks) {
}
