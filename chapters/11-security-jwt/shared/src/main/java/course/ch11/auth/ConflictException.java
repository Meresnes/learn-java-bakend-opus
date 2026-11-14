package course.ch11.auth;

/** Готовый код. В API превращается в 409. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
