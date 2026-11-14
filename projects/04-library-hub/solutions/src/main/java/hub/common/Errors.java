package hub.common;

/** Исключения сервисов. ApiErrors превращает их в ProblemDetail. */
public final class Errors {

    /** 404 */
    public static class NotFound extends RuntimeException {
        public NotFound(String message) {
            super(message);
        }
    }

    /** 409 */
    public static class Conflict extends RuntimeException {
        public Conflict(String message) {
            super(message);
        }
    }

    /** 400: запрос не противоречит правилам полей, но не имеет смысла (неизвестный автор, сортировка...). */
    public static class BadRequest extends RuntimeException {
        public BadRequest(String message) {
            super(message);
        }
    }

    public static NotFound notFound(String what, long id) {
        return new NotFound(what + " " + id + " not found");
    }

    private Errors() {
    }
}
