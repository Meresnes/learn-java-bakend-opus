package course.ch18;

import course.xml.Catalog;
import javax.xml.bind.*;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.XMLConstants;
import javax.xml.stream.*;
import javax.xml.transform.stream.StreamSource;
import java.io.*;
import org.xml.sax.SAXParseException;
import org.junit.jupiter.api.*;
import static org.assertj.core.api.Assertions.*;


@DisplayName("Урок 1 · От XSD до импорта справочника")
class ExchangeTest {
    private final Exchange io = new Exchange();
    private final String xml = "<catalog xmlns='urn:course:catalog:1'>\n"
            + "<product code='A'><name>Чай</name><stock>5</stock></product>\n</catalog>";

    @Test
    @DisplayName("Шаг 1 · Пространство имён")
    void step01() throws Exception {
        assertThat(io.matches(new javax.xml.namespace.QName("urn:course:catalog:1","catalog","c"))).as("Префикс может меняться от файла к файлу.").isTrue();
        assertThat(io.matches(new javax.xml.namespace.QName("catalog"))).isFalse();
        assertThat(io.matches(new javax.xml.namespace.QName("urn:course:catalog:1","item"))).isFalse();
    }

    @Test
    @DisplayName("Шаг 2 · Загрузка схемы")
    void step02() throws Exception {
        var check = io.schema().newValidator();
        check.validate(new StreamSource(new StringReader(xml)));
        assertThatThrownBy(() -> check.validate(new StreamSource(new StringReader(xml.replace(">5<", ">-1<")))))
                .as("Путь к ресурсу не зависит от рабочего каталога.").isInstanceOf(SAXParseException.class);
    }

    @Test
    @DisplayName("Шаг 3 · Чтение XML")
    void step03() throws Exception {
        var p = io.read(xml).getProduct().get(0);
        assertThat(p.getName()).as("Привяжи проверку к операции чтения.").isEqualTo("Чай");
        assertThat(p.getCode()).isEqualTo("A");
        assertThatThrownBy(() -> io.read(xml.replace(">5<", ">-5<"))).isInstanceOf(JAXBException.class);
    }

    @Test
    @DisplayName("Шаг 4 · Диагностика строки")
    void step04() throws Exception {
        assertThat(io.diagnose(xml)).as("Номер строки относится к исходному XML.").isEqualTo("OK");
        assertThat(io.diagnose(xml.replace(">5<", ">-2<"))).startsWith("Строка 2 — ").contains("-2");
        assertThat(io.diagnose(xml.replace(" code='A'", ""))).contains("code");
    }

    @Test
    @DisplayName("Шаг 5 · Выгрузка и обратная проверка")
    void step05() throws Exception {
        Catalog cat = io.read(xml);
        cat.getProduct().get(0).setName("A & B");
        assertThat(io.read(io.write(cat)).getProduct().get(0).getName()).as("Сравнивай значения после обратного чтения.").isEqualTo("A & B");
        cat.getProduct().clear();
        assertThatThrownBy(() -> io.write(cat)).isInstanceOf(JAXBException.class);
    }
}
