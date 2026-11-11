package course.ch01.exceptions;

/** Готовый пример своего исключения. По его образцу сделай {@code BookNotFoundException}. */
public class BookNotAvailableException extends LibraryException {

    private final String bookId;

    public BookNotAvailableException(String bookId) {
        super("No copies available: " + bookId);
        this.bookId = bookId;
    }

    public String getBookId() {
        return bookId;
    }
}
