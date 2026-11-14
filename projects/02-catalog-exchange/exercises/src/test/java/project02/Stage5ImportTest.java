package project02;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Приёмочные тесты этапа 5. Этот файл менять не нужно. */
@DisplayName("Этап 5 · Импорт")
class Stage5ImportTest {

    private final PublisherDao publisherDao = new JdbcPublisherDao(Db.dataSource());
    private final BookDao bookDao = new JdbcBookDao(Db.dataSource());
    private final CatalogImporter importer = new CatalogImporter(publisherDao, bookDao);

    @BeforeEach
    void resetDatabase() {
        TestDb.reset();
    }

    private static String catalog(String publishers, String books) {
        return "<catalog exportedOn=\"2026-03-01\"><publishers>" + publishers
                + "</publishers><books>" + books + "</books></catalog>";
    }

    private static String publisher(String code, String name, String country) {
        return "<publisher code=\"" + code + "\"><name>" + name + "</name>"
                + (country == null ? "" : "<country>" + country + "</country>") + "</publisher>";
    }

    private static String book(String isbn, String title, String publisher, String year, String price) {
        return "<book isbn=\"" + isbn + "\"><title>" + title + "</title><publisher>" + publisher
                + "</publisher><year>" + year + "</year><price>" + price + "</price></book>";
    }

    @Test
    @DisplayName("5.1 · свой же экспорт импортируется без изменений")
    void importOwnExport() {
        String xml = new CatalogExporter(publisherDao, bookDao).export(LocalDate.of(2026, 3, 1));
        assertThat(importer.importXml(xml)).isEqualTo(new ImportReport(0, 0, 0, 0, java.util.List.of()));
    }

    @Test
    @DisplayName("5.2 · новые записи добавляются; книга может ссылаться на издательство из того же файла")
    void createsNew() {
        ImportReport report = importer.importXml(catalog(
                publisher("ORLY", "O'Reilly Media", "USA"),
                book("9781492078005", "Learning SQL", "ORLY", "2020", "45.50")));
        assertThat(report).isEqualTo(new ImportReport(1, 0, 1, 0, java.util.List.of()));
        assertThat(TestDb.rows("SELECT b.title, p.code, b.year, b.price_cents FROM books b "
                + "JOIN publishers p ON p.id = b.publisher_id WHERE b.isbn = '9781492078005'"))
                .containsExactly("Learning SQL | ORLY | 2020 | 4550");
    }

    @Test
    @DisplayName("5.3 · существующие записи обновляются по коду и ISBN; одинаковые не считаются изменёнными")
    void updatesExisting() {
        ImportReport report = importer.importXml(catalog(
                publisher("PH", "Prentice Hall PTR", "USA") + publisher("AW", "Addison-Wesley", "USA"),
                book("9780441013593", "Dune", "ACE", "1965", "17.00")
                        + book("9780132350884", "Clean Code", "PH", "2008", "35.00")));
        assertThat(report).as("PH и Dune изменились, AW и Clean Code — нет")
                .isEqualTo(new ImportReport(0, 1, 0, 1, java.util.List.of()));
        assertThat(publisherDao.findByCode("PH").orElseThrow().name()).isEqualTo("Prentice Hall PTR");
        assertThat(bookDao.findByIsbn("9780441013593").orElseThrow().priceCents()).isEqualTo(1700);
        assertThat(TestDb.single("SELECT COUNT(*) FROM publishers")).as("новых строк нет").isEqualTo("3");
    }

    @Test
    @DisplayName("5.4 · неверные издательства отклоняются, остальные записи загружаются")
    void rejectsInvalidPublishers() {
        ImportReport report = importer.importXml(catalog(
                publisher("orly", "Lower Case", null)
                        + publisher("NEW", "  ", null)
                        + publisher("GOOD", "Good Publisher", null)
                        + publisher("GOOD", "Duplicate In File", null),
                ""));
        assertThat(report.publishersCreated()).isEqualTo(1);
        assertThat(report.errors()).hasSize(3);
        assertThat(report.errors().get(0)).as("код из заглавных латинских букв и цифр").contains("orly");
        assertThat(report.errors().get(1)).as("пустое название").contains("NEW");
        assertThat(report.errors().get(2)).as("повтор кода в файле").contains("GOOD");
        assertThat(publisherDao.findByCode("GOOD").orElseThrow().name()).as("принята первая запись").isEqualTo("Good Publisher");
    }

    @Test
    @DisplayName("5.5 · неверные книги отклоняются, остальные загружаются")
    void rejectsInvalidBooks() {
        ImportReport report = importer.importXml(catalog("",
                book("12345", "Short ISBN", "PH", "2020", "10.00")
                        + book("9780000000001", "Unknown Publisher", "NOPE", "2020", "10.00")
                        + book("9780000000002", "Bad Price", "PH", "2020", "10.999")
                        + book("9780000000003", "Negative", "PH", "2020", "-1.00")
                        + book("9780000000004", "  ", "PH", "2020", "10.00")
                        + book("9780000000005", "Fine Book", "PH", "2020", "10")
                        + book("9780000000005", "Duplicate", "PH", "2020", "11.00")));
        assertThat(report.booksCreated()).isEqualTo(1);
        assertThat(report.errors()).hasSize(6);
        assertThat(report.errors()).as("в каждом сообщении есть ISBN записи").satisfiesExactly(
                e -> assertThat(e).contains("12345"),
                e -> assertThat(e).contains("9780000000001"),
                e -> assertThat(e).contains("9780000000002"),
                e -> assertThat(e).contains("9780000000003"),
                e -> assertThat(e).contains("9780000000004"),
                e -> assertThat(e).contains("9780000000005"));
        assertThat(bookDao.findByIsbn("9780000000005").orElseThrow().priceCents()).isEqualTo(1000);
    }

    @Test
    @DisplayName("5.6 · книга без года или цены отклоняется")
    void missingFields() {
        ImportReport report = importer.importXml(catalog("",
                "<book isbn=\"9780000000006\"><title>No Year</title><publisher>PH</publisher><price>1.00</price></book>"
                        + "<book isbn=\"9780000000007\"><title>No Price</title><publisher>PH</publisher><year>2020</year></book>"));
        assertThat(report.booksCreated()).isZero();
        assertThat(report.errors()).hasSize(2);
    }

    @Test
    @DisplayName("5.7 · испорченный XML — DataFormatException, база не меняется")
    void brokenXml() {
        assertThatThrownBy(() -> importer.importXml("<catalog><publishers><publisher code=\"X\"></catalog>"))
                .isInstanceOf(DataFormatException.class);
        assertThat(TestDb.single("SELECT COUNT(*) FROM publishers")).isEqualTo("3");
    }
}
