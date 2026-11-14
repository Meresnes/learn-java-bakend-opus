package course.ch05;

/** Готовый код. Строка таблицы books в виде объекта. */
public record Book(long id, String title, long authorId, String genre, int year, long priceCents, int copies) {
}
