package project02;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

/** Приёмочные тесты этапа 4. Этот файл менять не нужно. */
@DisplayName("Этап 4 · Экспорт")
class Stage4ExportTest {

    private static final LocalDate MARCH_1 = LocalDate.of(2026, 3, 1);

    private final CatalogExporter exporter =
            new CatalogExporter(new JdbcPublisherDao(Db.dataSource()), new JdbcBookDao(Db.dataSource()));

    @BeforeEach
    void resetDatabase() {
        TestDb.reset();
    }

    private String export() {
        return exporter.export(MARCH_1).replace("\r\n", "\n").strip();
    }

    @Test
    @DisplayName("4.1 · заголовок, корень catalog с датой выгрузки, обёртки publishers и books")
    void structure() {
        String xml = export();
        assertThat(xml).startsWith("<?xml version='1.0' encoding='UTF-8'?>\n<catalog exportedOn=\"2026-03-01\">\n  <publishers>\n");
        assertThat(xml).contains("\n  </publishers>\n  <books>\n").endsWith("</catalog>");
    }

    @Test
    @DisplayName("4.2 · издательство: код — атрибут; без страны нет элемента country")
    void publishers() {
        String xml = export();
        assertThat(xml).contains("""
                    <publisher code="AW">
                      <name>Addison-Wesley</name>
                      <country>USA</country>
                    </publisher>
                """);
        assertThat(xml).as("у Ace Books страна не указана").contains("""
                    <publisher code="ACE">
                      <name>Ace Books</name>
                    </publisher>
                """);
    }

    @Test
    @DisplayName("4.3 · книга: ISBN — атрибут, издательство — код, цена — в рублях")
    void books() {
        assertThat(export()).contains("""
                    <book isbn="9780132350884">
                      <title>Clean Code</title>
                      <publisher>PH</publisher>
                      <year>2008</year>
                      <price>35.00</price>
                    </book>
                """);
    }

    @Test
    @DisplayName("4.4 · порядок: издательства по коду, книги по названию")
    void order() {
        String xml = export();
        assertThat(xml.indexOf("code=\"ACE\"")).isLessThan(xml.indexOf("code=\"AW\""));
        assertThat(xml.indexOf("code=\"AW\"")).isLessThan(xml.indexOf("code=\"PH\""));
        assertThat(xml.indexOf("<title>Clean Architecture</title>")).isLessThan(xml.indexOf("<title>Clean Code</title>"));
        assertThat(xml.indexOf("<title>Dune</title>")).isLessThan(xml.indexOf("<title>Effective Java</title>"));
    }

    @Test
    @DisplayName("4.5 · выгрузку можно прочитать обратно в CatalogXml")
    void roundTrip() throws Exception {
        CatalogXml catalog = Xml.mapper().readValue(export(), CatalogXml.class);
        assertThat(catalog.getExportedOn()).isEqualTo(MARCH_1);
        assertThat(catalog.getPublishers()).hasSize(3)
                .contains(new PublisherXml("ACE", "Ace Books", null));
        assertThat(catalog.getBooks()).hasSize(5)
                .contains(new BookXml("9780441013593", "Dune", "ACE", 1965, new BigDecimal("15.00")));
    }
}
