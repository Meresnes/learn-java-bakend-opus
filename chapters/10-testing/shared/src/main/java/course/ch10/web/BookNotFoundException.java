package course.ch10.web;

/** Готовый код урока 3. */
public class BookNotFoundException extends RuntimeException {

    public BookNotFoundException(long id) {
        super("Book " + id + " not found");
    }
}
