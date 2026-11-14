package project02;

/**
 * Готовый код. Книга — строка таблицы books.
 *
 * @param id          идентификатор из базы; {@code null}, пока книга не сохранена
 * @param isbn        бизнес-ключ: 13 цифр
 * @param publisherId идентификатор издательства (внешний ключ)
 * @param priceCents  цена в копейках
 */
public record Book(Long id, String isbn, String title, long publisherId, int year, long priceCents) {

    /** Книга, которой ещё нет в базе. */
    public static Book unsaved(String isbn, String title, long publisherId, int year, long priceCents) {
        return new Book(null, isbn, title, publisherId, year, priceCents);
    }
}
