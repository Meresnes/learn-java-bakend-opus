package project03.exchange;

import java.util.List;

/** Готовый код. Файл импорта отклонён целиком: в нём есть ошибочные записи. В API превращается в 422. */
public class ImportRejectedException extends RuntimeException {

    private final List<String> errors;

    public ImportRejectedException(List<String> errors) {
        super("Import rejected: " + errors.size() + " invalid record(s)");
        this.errors = List.copyOf(errors);
    }

    /** По одному сообщению на каждую ошибочную запись, в порядке следования в файле. */
    public List<String> errors() {
        return errors;
    }
}
