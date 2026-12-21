package course.mdm;

public class Problem extends RuntimeException {
    public final String field;
    public final int status;

    public Problem(String field, String reason) { this(400, field, reason); }

    public Problem(int status, String field, String reason) {
        super(reason);
        this.status = status;
        this.field = field;
    }
}
