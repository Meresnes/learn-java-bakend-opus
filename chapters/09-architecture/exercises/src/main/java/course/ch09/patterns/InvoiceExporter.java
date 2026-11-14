package course.ch09.patterns;

import java.math.BigDecimal;

/**
 * УРОК 3, ШАГ 4. Шаблонный метод: общий алгоритм выгрузки счёта, детали — в наследниках.
 *
 * Теория и задания: chapters/09-architecture/theory/03-patterns.md
 * Проверка шага:    ./gradlew :ch09-architecture:test --tests "*PatternsTest.step04*"
 *
 * Готовый наследник для примера — MarkdownInvoiceExporter.
 */
public abstract class InvoiceExporter {

    // ════════════════════════════════════════════════════════════════
    // ШАГ 4. export — общий алгоритм: заголовок, строки, итог.
    // ════════════════════════════════════════════════════════════════
    public final String export(Invoice invoice) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 4 ещё не сделан");
    }

    /** Первая строка выгрузки. */
    protected abstract String header(Invoice invoice);

    /** Строка выгрузки для одной строки счёта. */
    protected abstract String row(InvoiceLine line);

    /** Последняя строка выгрузки. */
    protected abstract String footer(Invoice invoice);

    /** Готовый помощник для наследников: копейки → "15.00". */
    protected static String money(long cents) {
        return BigDecimal.valueOf(cents, 2).toPlainString();
    }
}
