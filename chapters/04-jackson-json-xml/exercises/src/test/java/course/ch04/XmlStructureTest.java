package course.ch04;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Проверки урока 4. Этот файл менять не нужно. */
@DisplayName("Урок 4")
class XmlStructureTest {

    private static final CatalogXml CATALOG = new CatalogXml("Central", LocalDate.of(2026, 3, 1), List.of(
            new BookXml("b1", "Clean Code", "Robert Martin", 2008, 3500),
            new BookXml("b3", "Dune", "Frank Herbert", 1965, 1500)));

    private static String xml(Object value) throws JsonProcessingException {
        return Mappers.xml().writeValueAsString(value);
    }

    private static int count(String text, String part) {
        return text.split(java.util.regex.Pattern.quote(part), -1).length - 1;
    }

    @Test
    @DisplayName("Шаг 1 · корень catalog, название библиотеки и дата выгрузки — атрибуты")
    void step01_catalogAttributes() throws Exception {
        assertThat(xml(CATALOG)).startsWith("<catalog library=\"Central\" exportedOn=\"2026-03-01\">")
                .endsWith("</catalog>");
    }

    @Test
    @DisplayName("Шаг 2 · книги лежат в элементе books, каждая книга — элемент book")
    void step02_booksWrapper() throws Exception {
        String xml = xml(CATALOG);
        assertThat(count(xml, "<books>")).as("обёртка <books> одна").isEqualTo(1);
        assertThat(count(xml, "</book>")).as("элементов <book> два").isEqualTo(2);
        assertThat(Mappers.xml().readValue(xml, CatalogXml.class)).as("каталог читается обратно").isEqualTo(CATALOG);

        CatalogXml empty = Mappers.xml().readValue("<catalog library=\"Central\"><books/></catalog>", CatalogXml.class);
        assertThat(empty.getBooks()).isEmpty();
        assertThat(empty.getLibrary()).isEqualTo("Central");
    }

    @Test
    @DisplayName("Шаг 3 · Price: валюта — атрибут, сумма — текст элемента")
    void step03_price() throws Exception {
        Price price = new Price("RUB", new BigDecimal("35.00"));
        assertThat(xml(price)).isEqualTo("<price currency=\"RUB\">35.00</price>");
        assertThat(Mappers.xml().readValue("<price currency=\"USD\">9.99</price>", Price.class))
                .isEqualTo(new Price("USD", new BigDecimal("9.99")));
    }

    @Test
    @DisplayName("Шаг 4 · TaggedBook: теги идут подряд, без общей обёртки")
    void step04_tags() throws Exception {
        TaggedBook book = new TaggedBook("Dune", List.of("scifi", "classic"));
        assertThat(xml(book)).isEqualTo("<book><title>Dune</title><tag>scifi</tag><tag>classic</tag></book>");
        assertThat(Mappers.xml().readValue("<book><title>Dune</title><tag>scifi</tag></book>", TaggedBook.class))
                .as("один тег — тоже список").isEqualTo(new TaggedBook("Dune", List.of("scifi")));
    }

    @Test
    @DisplayName("Шаг 5 · write: XML-заголовок, отступы, дата строкой")
    void step05_write() {
        String text = CatalogIo.write(CATALOG).replace("\r\n", "\n");
        assertThat(text).as("первая строка — XML-заголовок").startsWith("<?xml version='1.0' encoding='UTF-8'?>\n<catalog ");
        assertThat(text).as("вложенные элементы на отдельных строках с отступом").contains("\n  <books>\n    <book");
        assertThat(text).contains("exportedOn=\"2026-03-01\"");
    }

    @Test
    @DisplayName("Шаг 6 · read читает то, что записал write")
    void step06_read() {
        assertThat(CatalogIo.read(CatalogIo.write(CATALOG))).isEqualTo(CATALOG);
    }

    @Test
    @DisplayName("Шаг 6 · read оборачивает ошибки в DataFormatException")
    void step06_readErrors() {
        assertThatThrownBy(() -> CatalogIo.read("<catalog><books><book></catalog>"))
                .as("теги закрыты неправильно")
                .isInstanceOf(DataFormatException.class)
                .hasCauseInstanceOf(JsonProcessingException.class);
        assertThatThrownBy(() -> CatalogIo.read("<catalog exportedOn=\"вчера\"/>"))
                .as("дата в неверном формате")
                .isInstanceOf(DataFormatException.class);
    }
}
