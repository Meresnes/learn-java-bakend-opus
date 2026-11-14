package course.ch09.patterns;

/**
 * УРОК 3, ШАГ 4. Выгрузка счёта в CSV.
 *
 * Теория и задания: chapters/09-architecture/theory/03-patterns.md
 */
public class CsvInvoiceExporter extends InvoiceExporter {

    // ════════════════════════════════════════════════════════════════
    // ШАГ 4. Три детали шаблона для формата CSV.
    // ════════════════════════════════════════════════════════════════
    @Override
    protected String header(Invoice invoice) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 4 ещё не сделан");
    }

    @Override
    protected String row(InvoiceLine line) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 4 ещё не сделан");
    }

    @Override
    protected String footer(Invoice invoice) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 4 ещё не сделан");
    }
}
