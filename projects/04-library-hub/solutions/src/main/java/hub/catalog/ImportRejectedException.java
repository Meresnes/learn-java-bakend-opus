package hub.catalog;

import java.util.List;

/** Файл импорта отклонён целиком: 422 со списком ошибок. */
public class ImportRejectedException extends RuntimeException {

    private final List<String> errors;

    public ImportRejectedException(List<String> errors) {
        super("Import rejected: " + errors.size() + " invalid record(s)");
        this.errors = List.copyOf(errors);
    }

    public List<String> errors() {
        return errors;
    }
}
