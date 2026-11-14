package course.ch09.patterns;

/** Готовый пример наследника шаблона: выгрузка счёта таблицей Markdown. */
public class MarkdownInvoiceExporter extends InvoiceExporter {

    @Override
    protected String header(Invoice invoice) {
        return "| Book | Qty | Amount |\n|---|---|---|";
    }

    @Override
    protected String row(InvoiceLine line) {
        return "| " + line.title() + " | " + line.quantity() + " | " + money(line.amountCents()) + " |";
    }

    @Override
    protected String footer(Invoice invoice) {
        return "**Total for " + invoice.customer() + ": " + money(invoice.totalCents()) + "**";
    }
}
