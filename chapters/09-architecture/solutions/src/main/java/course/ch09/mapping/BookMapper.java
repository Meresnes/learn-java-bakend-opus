package course.ch09.mapping;

import java.math.BigDecimal;
import java.util.List;

/** ЭТАЛОН к уроку 2, шаг 1. Маппер, написанный вручную. */
public final class BookMapper {

    public static BookResponse toResponse(Book book) {
        String authorName = book.getAuthor() == null ? null : book.getAuthor().getName();
        return new BookResponse(book.getId(), book.getTitle(), authorName, formatPrice(book.getPriceCents()), book.getYear());
    }

    public static List<BookResponse> toResponses(List<Book> books) {
        return books.stream().map(BookMapper::toResponse).toList();
    }

    static String formatPrice(long cents) {
        return BigDecimal.valueOf(cents, 2).toPlainString();
    }

    private BookMapper() {
    }
}
