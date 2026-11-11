package course.ch03;

import java.util.List;

/**
 * Готовый код. Книга каталога.
 *
 * @param priceCents цена в копейках
 * @param rating     средняя оценка читателей, от 0 до 5
 * @param tags       теги книги
 */
public record Book(String title, String author, int year, Genre genre,
                   long priceCents, double rating, List<String> tags) {

    public Book {
        tags = List.copyOf(tags);
    }
}
