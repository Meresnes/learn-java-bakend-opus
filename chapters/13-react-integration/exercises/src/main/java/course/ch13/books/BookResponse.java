package course.ch13.books;

/** Книга в ответе API — УРОК 1, ШАГ 1: всё ли здесь обязательно, контракт должен говорить явно. */
public record BookResponse(
        long id,
        String title,
        String author,
        int year,
        boolean available) {

    static BookResponse of(Book book) {
        return new BookResponse(book.id(), book.title(), book.author(), book.year(), book.available());
    }
}
