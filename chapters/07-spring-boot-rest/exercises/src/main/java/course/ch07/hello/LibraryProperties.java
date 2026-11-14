package course.ch07.hello;

/**
 * Настройки библиотеки из application.yml.
 *
 * УРОК 1, ШАГ 4. Теория и задания: chapters/07-spring-boot-rest/theory/01-spring-boot.md
 * Состав record менять не нужно.
 */
public record LibraryProperties(String name, int loanDays, int maxBooks) {
}
