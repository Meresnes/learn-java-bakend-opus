# Урок 1. От XSD до импорта справочника

## Как проходить урок

Открой [Exchange.java](../exercises/src/main/java/course/ch18/Exchange.java) и [ExchangeTest.java](../exercises/src/test/java/course/ch18/ExchangeTest.java). После каждого шага запускай его тест из корня курса. Весь урок можно проверить одной командой.

~~~bash
./gradlew :ch18-jaxb-xsd:test --tests "*ExchangeTest"
~~~

Открой [контракт](../shared/src/main/resources/catalog.xsd) и [пример](../catalog.xml). В главе 04 ты описывал Java-модель вручную. Здесь поставщик уже определил контракт. Запусти `./gradlew :ch18-jaxb-xsd:generateCatalog` и посмотри в build/generated/sources/catalog/course/xml. Найди @XmlRootElement, @XmlAttribute и package-info.java. Меняй исходную схему, файлы в build генерируются заново.

| В XSD | В модели XJC |
|---|---|
| корневой элемент catalog | Catalog |
| повторяющийся product | изменяемый список Catalog.Product |
| обязательный атрибут code | String |
| xs:int с нижней границей | int, границу проверяет валидатор |

Источник XML для JAXB уже настроен в source. В этой задаче каталог целиком помещается в память.

---

## Шаг 1. Пространство имён

### Теория

#### Из чего состоит имя

В XML одинаковое имя в двух словарях может иметь разный смысл. xmlns привязывает префикс или пространство по умолчанию к URI. Как при переименовании импорта в TS, локальное сокращение выбирает автор файла.

~~~java
package course.ch18;

import javax.xml.bind.*;
import javax.xml.stream.*;
import java.io.*;

public class Demo {
    public static void main(String[] args) throws Exception {
        var a = new javax.xml.namespace.QName("urn:rail", "seat", "r");
        var b = new javax.xml.namespace.QName("urn:rail", "seat", "x");
        System.out.println(a.equals(b));
    }
}
~~~

**Вывод**

~~~text
true
~~~

targetNamespace в XSD задаёт словарь. elementFormDefault=qualified распространяет его на локальные элементы. Простой атрибут code в нашей схеме остаётся без пространства имён. URI не требуется открывать в браузере.

#### Коротко

Для сравнения важны URI и локальное имя.

### Задание

В `Exchange.java` найди `// ШАГ 1` и метод `matches`. Распознай корень catalog версии urn:course:catalog:1 независимо от префикса.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| c:catalog с верным URI | true |
| catalog без URI | false |

### Проверка

~~~bash
./gradlew :ch18-jaxb-xsd:test --tests "*ExchangeTest.step01*"
~~~

---

## Шаг 2. Загрузка схемы

### Теория

#### Генератор и валидатор

XJC строит классы при сборке. SchemaFactory компилирует описание правил во время работы программы. Schema можно переиспользовать, а отдельный Validator хранит состояние текущей проверки.

~~~java
package course.ch18;

import javax.xml.bind.*;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.XMLConstants;
import javax.xml.stream.*;
import javax.xml.transform.stream.StreamSource;
import java.io.*;

public class Demo {
    public static void main(String[] args) throws Exception {
        String xsd = "<xs:schema xmlns:xs='http://www.w3.org/2001/XMLSchema'>"
                + "<xs:element name='age' type='xs:int'/></xs:schema>";
        var f = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        var rules = f.newSchema(new StreamSource(new StringReader(xsd)));
        rules.newValidator().validate(new StreamSource(new StringReader("<age>8</age>")));
        System.out.println("OK");
    }
}
~~~

**Вывод**

~~~text
OK
~~~

xs:sequence фиксирует порядок. У minOccurs значение по умолчанию 1. maxOccurs=unbounded снимает верхний предел. Ограничение minInclusive включает границу. Настройки ACCESS_EXTERNAL_DTD и ACCESS_EXTERNAL_SCHEMA принимают список разрешённых протоколов, пустая строка запрещает все.

#### Коротко

Наличие сгенерированного класса не гарантирует соответствие входа схеме.

### Задание

В `Exchange.java` найди `// ШАГ 2` и метод `schema`. Верни скомпилированный контракт /catalog.xsd из classpath. Запрети обращение к внешним схемам и DTD.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| stock=5 | валидно |
| stock=-1 | нарушена граница |

### Проверка

~~~bash
./gradlew :ch18-jaxb-xsd:test --tests "*ExchangeTest.step02*"
~~~

---

## Шаг 3. Чтение XML

### Теория

#### Как работает unmarshal

JAXBContext строит описание классов и их XML-имён. Unmarshaller заполняет объект по событиям парсера. @XmlRootElement позволяет определить тип по корню. Вызов setSchema включает проверку во время чтения.

~~~java
package course.ch18;

import javax.xml.bind.*;
import javax.xml.stream.*;
import java.io.*;

public class Demo {
    @javax.xml.bind.annotation.XmlRootElement
    public static class Seat {
        @javax.xml.bind.annotation.XmlValue public int id;
    }

    public static void main(String[] args) throws Exception {
        var ctx = JAXBContext.newInstance(Seat.class);
        var seat = (Seat) ctx.createUnmarshaller().unmarshal(new StringReader("<seat>7</seat>"));
        System.out.println(seat.id);
    }
}
~~~

**Вывод**

~~~text
7
~~~

Reader управляет символами, XMLStreamReader выдаёт события элементов. В готовом source отключены DTD и внешние сущности. При повторном импорте контекст можно сохранить, но для каждого вызова нужен отдельный Unmarshaller.

#### Коротко

Чтение и проверку можно совместить в одном проходе.

### Задание

В `Exchange.java` найди `// ШАГ 3` и метод `read`. Прочитай каталог через подготовленный источник с обязательной проверкой XSD. Закрой XML-читатель даже при ошибке. Нарушение схемы передай как JAXBException.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| пример | товар A |
| stock=-5 | JAXBException |

### Проверка

~~~bash
./gradlew :ch18-jaxb-xsd:test --tests "*ExchangeTest.step03*"
~~~

---

## Шаг 4. Диагностика строки

### Теория

#### Координаты ошибки

SAXParseException содержит строку, колонку и сообщение. Отдельная проверка полезна в интерфейсе предварительного просмотра. В React можно подсветить строку редактора и вывести причину рядом.

~~~java
package course.ch18;

import javax.xml.bind.*;
import javax.xml.stream.*;
import java.io.*;
import org.xml.sax.SAXParseException;

public class Demo {
    public static void main(String[] args) throws Exception {
        var error = new SAXParseException("Нет даты", null, null, 4, 9);
        System.out.println(error.getLineNumber() + "/" + error.getColumnNumber());
    }
}
~~~

**Вывод**

~~~text
4/9
~~~

Не меняй форматирование до проверки, иначе номера строк сдвинутся. Текст сообщения зависит от реализации и языка JVM, поэтому тест проверяет только устойчивые фрагменты.

#### Коротко

Координаты важны так же, как причина отказа.

### Задание

В `Exchange.java` найди `// ШАГ 4` и метод `diagnose`. Верни OK для корректного файла. Для первой ошибки в XML верни Строка N — и текст причины валидатора. Не разрешай внешние DTD и схемы.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| верный файл | OK |
| отрицательный остаток | Строка 2 — причина с числом |

### Проверка

~~~bash
./gradlew :ch18-jaxb-xsd:test --tests "*ExchangeTest.step04*"
~~~

---

## Шаг 5. Выгрузка и обратная проверка

### Теория

#### Сериализация через Marshaller

Marshaller получает Java-объект и место назначения. StringWriter собирает текст в памяти. OutputStream пригодится для байтов файла. При записи в поток учитывай кодировку документа.

~~~java
package course.ch18;

import javax.xml.bind.*;
import javax.xml.stream.*;
import java.io.*;

public class Demo {
    @javax.xml.bind.annotation.XmlRootElement
    public static class Label {
        public String text = "R&D";
    }

    public static void main(String[] args) throws Exception {
        var out = new StringWriter();
        var writer = JAXBContext.newInstance(Label.class).createMarshaller();
        writer.marshal(new Label(), out);
        System.out.println(out.toString().contains("&amp;"));
    }
}
~~~

**Вывод**

~~~text
true
~~~

Экранирование выполняет библиотека. Повторное ручное экранирование амперсанда меняет данные. У XJC getProduct возвращает живой список, поэтому clear изменяет исходный каталог. Перед выдачей клиенту полезно проверить и исходящий документ.

#### Коротко

Round trip проверяет сохранность данных при смене формата.

### Задание

В `Exchange.java` найди `// ШАГ 5` и метод `write`. Выгрузи каталог в строку XML с проверкой той же схемой. Сохрани значения при повторном чтении. Откажись выгружать пустой каталог.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| A & B | после чтения A & B |
| нет товаров | JAXBException |

### Проверка

~~~bash
./gradlew :ch18-jaxb-xsd:test --tests "*ExchangeTest.step05*"
~~~

## Что запомнить

- Для сравнения важны URI и локальное имя.
- Наличие сгенерированного класса не гарантирует соответствие входа схеме.
- Чтение и проверку можно совместить в одном проходе.
- Координаты важны так же, как причина отказа.
- Round trip проверяет сохранность данных при смене формата.

## Почитать глубже

- [JAXB RI](https://eclipse-ee4j.github.io/jaxb-ri/)
- [JAXP — валидация](https://docs.oracle.com/javase/tutorial/jaxp/)
