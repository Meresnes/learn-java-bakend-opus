package course.ch01.exceptions;

public class BookNotFoundException extends LibraryException {

    private final String bookId;

    public BookNotFoundException(String bookId) {
        super("Book not found: " + bookId);
        this.bookId = bookId;
    }

    public String getBookId() {
        return bookId;
    }
}
