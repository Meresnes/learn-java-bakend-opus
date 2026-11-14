package course.ch12.config;

import java.nio.file.Path;

/**
 * УРОК 1, ШАГ 2. Настройки приложения из раздела app в типизированном виде.
 *
 * Теория и задание: chapters/12-docker-ops/theory/01-config-logging.md
 * Проверка шага:    ./gradlew :ch12-docker-ops:test --tests "*ConfigTest.step02*"
 *
 * Состав полей не меняй: их используют тесты и урок 2. Аннотации добавляешь сам.
 *
 * @param name            название библиотеки
 * @param jwtSecret       секрет подписи токенов (глава 11)
 * @param maxLoansPerUser сколько книг можно взять одновременно
 * @param storageDir      папка для файлов выгрузки
 */
public record AppProperties(
        String name,
        String jwtSecret,
        int maxLoansPerUser,
        Path storageDir) {
}
