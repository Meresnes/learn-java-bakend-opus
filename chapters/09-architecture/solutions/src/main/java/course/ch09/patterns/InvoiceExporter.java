package course.ch09.patterns;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** ЭТАЛОН к уроку 3, шаг 4. Шаблонный метод: общий алгоритм выгрузки, детали — в наследниках. */
public abstract class InvoiceExporter {

    public final String export(Invoice invoice) {
        List<String> out = new ArrayList<>();
        out.add(header(invoice));
        for (InvoiceLine line : invoice.lines()) {
            out.add(row(line));
        }
        out.add(footer(invoice));
        return String.join("\n", out);
    }

    protected abstract String header(Invoice invoice);

    protected abstract String row(InvoiceLine line);

    protected abstract String footer(Invoice invoice);

    /** Готовый помощник для наследников: копейки → "15.00". */
    protected static String money(long cents) {
        return BigDecimal.valueOf(cents, 2).toPlainString();
    }
}
