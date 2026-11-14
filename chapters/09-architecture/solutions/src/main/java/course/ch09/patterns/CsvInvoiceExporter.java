package course.ch09.patterns;

/** ЭТАЛОН к уроку 3, шаг 4. */
public class CsvInvoiceExporter extends InvoiceExporter {

    @Override
    protected String header(Invoice invoice) {
        return "title;price;quantity;amount";
    }

    @Override
    protected String row(InvoiceLine line) {
        return line.title() + ";" + money(line.priceCents()) + ";" + line.quantity() + ";" + money(line.amountCents());
    }

    @Override
    protected String footer(Invoice invoice) {
        return "TOTAL;;;" + money(invoice.totalCents());
    }
}
