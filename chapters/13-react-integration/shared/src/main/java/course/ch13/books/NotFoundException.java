package course.ch13.books;

/** Готовый код. В API превращается в 404. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
