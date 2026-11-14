package course.ch04;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/** Проверки урока 3. Этот файл менять не нужно. */
@DisplayName("Урок 3")
class XmlBasicsTest {

    private static final BookXml CLEAN_CODE = new BookXml("b1", "Clean Code", "Robert Martin", 2008, 3500);

    @Test
    @DisplayName("Шаг 1 · toXml и fromXml: книга превращается в XML и обратно")
    void step01_roundTrip() throws Exception {
        String xml = XmlBasics.toXml(CLEAN_CODE);
        assertThat(xml).contains("<title>Clean Code</title>", "<year>2008</year>");
        assertThat(XmlBasics.fromXml(xml)).isEqualTo(CLEAN_CODE);
    }

    @Test
    @DisplayName("Шаг 2 · корневой элемент называется book")
    void step02_rootName() throws Exception {
        String xml = XmlBasics.toXml(CLEAN_CODE);
        assertThat(xml).startsWith("<book").endsWith("</book>");
    }

    @Test
    @DisplayName("Шаг 3 · идентификатор записан атрибутом корневого элемента")
    void step03_idAttribute() throws Exception {
        String xml = XmlBasics.toXml(CLEAN_CODE);
        assertThat(xml).contains(" id=\"b1\"");
        assertThat(xml).as("вложенного элемента <id> быть не должно").doesNotContain("<id>");
    }

    @Test
    @DisplayName("Шаг 4 · цена записана элементом price-cents")
    void step04_priceElement() throws Exception {
        String xml = XmlBasics.toXml(CLEAN_CODE);
        assertThat(xml).contains("<price-cents>3500</price-cents>").doesNotContain("priceCents");
        assertThat(XmlBasics.fromXml(xml).getPriceCents()).as("читается под тем же названием").isEqualTo(3500);
    }

    @Test
    @DisplayName("Шаг 5 · незнакомые элементы при чтении пропускаются")
    void step05_unknownElements() throws Exception {
        BookXml book = XmlBasics.fromXml("<book><title>Dune</title><isbn>978-0441013593</isbn><pages>896</pages></book>");
        assertThat(book.getTitle()).isEqualTo("Dune");
    }

    @Test
    @DisplayName("Итог урока · XML книги целиком")
    void lesson_finalXml() throws Exception {
        assertThat(XmlBasics.toXml(CLEAN_CODE)).isEqualTo(
                "<book id=\"b1\"><title>Clean Code</title><author>Robert Martin</author>"
                        + "<year>2008</year><price-cents>3500</price-cents></book>");
    }
}
