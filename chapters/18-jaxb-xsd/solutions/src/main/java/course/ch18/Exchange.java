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

public class Exchange {
    private static XMLStreamReader source(String text) throws XMLStreamException {
        XMLInputFactory factory = XMLInputFactory.newFactory();
        factory.setProperty(XMLInputFactory.SUPPORT_DTD, false);
        factory.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);
        return factory.createXMLStreamReader(new StringReader(text));
    }

    // ШАГ 1 · Пространство имён ───────────────────────────
    /**
     * Распознай корень catalog версии urn:course:catalog:1 независимо от префикса.
     * Пример — c:catalog с верным URI ⇒ true / catalog без URI ⇒ false.
     * Подсказка — Префикс может меняться от файла к файлу.
     */
    public boolean matches(javax.xml.namespace.QName root) {
        return new javax.xml.namespace.QName("urn:course:catalog:1", "catalog").equals(root);
    }

    // ШАГ 2 · Загрузка схемы ───────────────────────────
    /**
     * Верни скомпилированный контракт /catalog.xsd из classpath. Запрети обращение к внешним схемам и DTD.
     * Пример — stock=5 ⇒ валидно / stock=-1 ⇒ нарушена граница.
     * Подсказка — Путь к ресурсу не зависит от рабочего каталога.
     */
    public Schema schema() throws Exception {
        var factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        factory.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        return factory.newSchema(Exchange.class.getResource("/catalog.xsd"));
    }

    // ШАГ 3 · Чтение XML ───────────────────────────
    /**
     * Прочитай каталог через подготовленный источник с обязательной проверкой XSD. Закрой XML-читатель даже при ошибке. Нарушение схемы передай как JAXBException.
     * Пример — пример ⇒ товар A / stock=-5 ⇒ JAXBException.
     * Подсказка — Привяжи проверку к операции чтения.
     */
    public Catalog read(String text) throws Exception {
        Unmarshaller in = JAXBContext.newInstance(Catalog.class).createUnmarshaller();
        in.setSchema(schema());
        XMLStreamReader reader = source(text);
        try {
            return (Catalog) in.unmarshal(reader);
        } finally {
            reader.close();
        }
    }

    // ШАГ 4 · Диагностика строки ───────────────────────────
    /**
     * Верни OK для корректного файла. Для первой ошибки в XML верни Строка N — и текст причины валидатора. Не разрешай внешние DTD и схемы.
     * Пример — верный файл ⇒ OK / отрицательный остаток ⇒ Строка 2 — причина с числом.
     * Подсказка — Номер строки относится к исходному XML.
     */
    public String diagnose(String text) throws Exception {
        var validator = schema().newValidator();
        validator.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        validator.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        try {
            validator.validate(new StreamSource(new StringReader(text)));
            return "OK";
        } catch (SAXParseException e) {
            return "Строка " + e.getLineNumber() + " — " + e.getMessage();
        }
    }

    // ШАГ 5 · Выгрузка и обратная проверка ───────────────────────────
    /**
     * Выгрузи каталог в строку XML с проверкой той же схемой. Сохрани значения при повторном чтении. Откажись выгружать пустой каталог.
     * Пример — A & B ⇒ после чтения A & B / нет товаров ⇒ JAXBException.
     * Подсказка — Сравнивай значения после обратного чтения.
     */
    public String write(Catalog catalog) throws Exception {
        Marshaller out = JAXBContext.newInstance(Catalog.class).createMarshaller();
        out.setSchema(schema());
        StringWriter target = new StringWriter();
        out.marshal(catalog, target);
        return target.toString();
    }
}
