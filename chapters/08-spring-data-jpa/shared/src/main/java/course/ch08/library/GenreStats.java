package course.ch08.library;

/**
 * Готовый код. Строка отчёта по жанрам (урок 2, шаг 3).
 *
 * @param books             сколько книг жанра
 * @param averagePriceCents средняя цена в копейках
 */
public record GenreStats(Genre genre, long books, double averagePriceCents) {
}
