# Урок 4. XML: списки, вложенность, файлы

Настоящий XML-документ — это не одна книга, а структура: каталог с атрибутами, внутри список книг, у книги цена с валютой. В этом уроке 6 шагов. Ты описываешь такую структуру классами и учишься записывать её в виде, пригодном для файла.

## Как проходить урок

- Модели: [`CatalogXml.java`](../exercises/src/main/java/course/ch04/CatalogXml.java) (шаги 1–2), [`Price.java`](../exercises/src/main/java/course/ch04/Price.java) (шаг 3), [`TaggedBook.java`](../exercises/src/main/java/course/ch04/TaggedBook.java) (шаг 4). Классы уже написаны, в них нет только аннотаций.
- Код: [`CatalogIo.java`](../exercises/src/main/java/course/ch04/CatalogIo.java) (шаги 5–6).
- Проверка шага: команда в конце шага или зелёная стрелка возле теста в [`XmlStructureTest.java`](../exercises/src/test/java/course/ch04/XmlStructureTest.java).
- Задание говорит, **что** должно получиться. **Как** — решаешь ты. Эталон на крайний случай лежит в [`solutions/`](../solutions/src/main/java/course/ch04/).

Шаги 1–2 используют класс `BookXml` из урока 3. Для них достаточно, чтобы он просто существовал: тесты этого урока не зависят от того, какие аннотации ты в нём расставил.

---

## Шаг 1. Атрибуты документа

### Теория

Нового здесь нет: это закрепление урока 3 на другом классе. Корневой элемент документа обычно несёт сведения о самой выгрузке: откуда она, когда сделана, какой версии формат. Их записывают атрибутами корня.

Атрибутом можно записать значение любого простого типа, в том числе дату. Готовый маппер `Mappers.xml()` пишет `LocalDate` в формате `ГГГГ-ММ-ДД`.

### Задание

Открой `CatalogXml.java`.

Каталог — корневой элемент документа с именем `catalog`. Название библиотеки и дата выгрузки записываются его атрибутами `library` и `exportedOn`.

Что должно получиться:

| Объект | Начало XML |
|---|---|
| каталог библиотеки `Central`, выгружен 1 марта 2026 | `<catalog library="Central" exportedOn="2026-03-01">` |

### Проверка

```bash
./gradlew :ch04-jackson-json-xml:test --tests "*XmlStructureTest.step01*"
```

---

## Шаг 2. Список с обёрткой

### Теория

В JSON список — это массив в поле. В XML массивов нет, список записывается как несколько одноимённых элементов. Обычно их кладут в общий элемент-обёртку:

```xml
<order>
    <items>                    <!-- обёртка -->
        <item>...</item>       <!-- элемент списка -->
        <item>...</item>
    </items>
</order>
```

Здесь два имени: имя обёртки (`items`) и имя каждого элемента (`item`). Они задаются двумя аннотациями перед полем-списком:

```java
@JacksonXmlElementWrapper(localName = "items")     // имя обёртки
@JacksonXmlProperty(localName = "item")            // имя каждого элемента
private List<Item> items = new ArrayList<>();
```

Без аннотаций Jackson использует имя поля и для обёртки, и для элементов: `<items><items>...</items><items>...</items></items>`. Формально это правильный XML, но читать его неудобно.

Имя элемента списка берётся из аннотации поля, а не из `@JacksonXmlRootElement` класса элемента. Аннотация корня действует, только когда объект записывается сам по себе.

Поле-список стоит сразу инициализировать пустым списком, как в примере. Тогда у каталога без книг будет пустой список, а не `null`.

### Задание

Продолжаем в `CatalogXml.java`.

Книги каталога должны лежать внутри одного элемента `books`. Каждая книга записывается элементом `book`.

Что должно получиться:

```xml
<catalog library="Central" exportedOn="2026-03-01">
    <books>
        <book ...>...</book>
        <book ...>...</book>
    </books>
</catalog>
```

Каталог должен читаться обратно: объект, записанный в XML и прочитанный из него, равен исходному. Каталог без книг (`<books/>`) читается как каталог с пустым списком.

### Проверка

```bash
./gradlew :ch04-jackson-json-xml:test --tests "*XmlStructureTest.step02*"
```

---

## Шаг 3. Атрибут и текст в одном элементе

### Теория

В XML у элемента может быть одновременно атрибут и текстовое содержимое:

```xml
<weight unit="kg">2.5</weight>
```

В JSON такого нет, там это были бы два поля: `{"unit": "kg", "value": 2.5}`. В Java это тоже два поля, а как их разместить в XML, говорят аннотации. С атрибутом ты уже знаком. Поле, которое должно стать текстом элемента, помечается `@JacksonXmlText`:

```java
@JacksonXmlRootElement(localName = "weight")
public class Weight {
    @JacksonXmlProperty(isAttribute = true)
    private String unit;

    @JacksonXmlText
    private BigDecimal value;
}
```

Текстом элемента может быть только одно поле класса. Остальные поля такого класса обычно делают атрибутами.

Для денежных сумм используется `BigDecimal`. Он сохраняет запись числа точно: `35.00` останется `35.00`, а не превратится в `35.0`.

### Задание

Открой `Price.java`.

Цена записывается элементом `price`. Валюта — его атрибут `currency`, а сумма — текст самого элемента.

Что должно получиться:

| Объект | XML |
|---|---|
| `new Price("RUB", new BigDecimal("35.00"))` | `<price currency="RUB">35.00</price>` |
| чтение `<price currency="USD">9.99</price>` | цена `9.99` в валюте `USD` |

### Проверка

```bash
./gradlew :ch04-jackson-json-xml:test --tests "*XmlStructureTest.step03*"
```

---

## Шаг 4. Список без обёртки

### Теория

Обёртка у списка есть не всегда. Встречается и такой формат, где одноимённые элементы идут подряд прямо внутри родителя:

```xml
<order>
    <number>42</number>
    <item>pen</item>
    <item>book</item>
</order>
```

Обёртку отключает параметр `useWrapping`:

```java
@JacksonXmlElementWrapper(useWrapping = false)
@JacksonXmlProperty(localName = "item")
private List<String> items = new ArrayList<>();
```

Какой вариант использовать, определяет формат, о котором договорились системы. Тебе нужно уметь описать оба.

Элементами списка могут быть не только объекты, но и простые значения, например строки.

### Задание

Открой `TaggedBook.java`.

Книга записывается элементом `book`. Её теги идут подряд внутри книги, каждый тег — элемент `tag`. Общей обёртки у тегов нет.

Что должно получиться:

| Объект | XML |
|---|---|
| книга `Dune` с тегами `scifi`, `classic` | `<book><title>Dune</title><tag>scifi</tag><tag>classic</tag></book>` |
| чтение `<book><title>Dune</title><tag>scifi</tag></book>` | книга с одним тегом `scifi` |

### Проверка

```bash
./gradlew :ch04-jackson-json-xml:test --tests "*XmlStructureTest.step04*"
```

---

## Шаг 5. XML для файла

### Теория

До сих пор XML получался одной строкой без переносов. Для передачи по сети это нормально. Но файл, который будет открывать человек, должен быть читаемым. И в начале XML-файла принято ставить заголовок (XML-декларацию) с версией и кодировкой:

```xml
<?xml version='1.0' encoding='UTF-8'?>
<catalog library="Central">
  <books>
    ...
```

Готовый маппер главы так не умеет, под эту задачу нужен свой. `XmlMapper` с настройками собирают через builder — объект, который копит настройки, а в конце создаёт маппер:

```java
XmlMapper mapper = XmlMapper.builder()
        .addModule(new JavaTimeModule())                                   // поддержка java.time
        .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)           // даты строкой
        .enable(SerializationFeature.INDENT_OUTPUT)                        // переносы строк и отступы
        .configure(ToXmlGenerator.Feature.WRITE_XML_DECLARATION, true)     // заголовок <?xml ...?>
        .build();
```

Первые две настройки ты знаешь по уроку 1, две последние новые.

Как и в уроке 1, маппер создают один раз, а проверяемое исключение Jackson оборачивают в `DataFormatException`.

### Задание

Открой `CatalogIo.java` и найди `// ШАГ 5` с методом `write`. Строку с `throw` можно удалить.

Метод получает каталог и возвращает текст для XML-файла. Текст начинается с XML-заголовка. Каждый вложенный элемент стоит на отдельной строке с отступом. Дата выгрузки записана строкой в формате `ГГГГ-ММ-ДД`. В сигнатуре метода нет `throws`: ошибку записи он превращает в `DataFormatException`.

Что должно получиться:

```xml
<?xml version='1.0' encoding='UTF-8'?>
<catalog library="Central" exportedOn="2026-03-01">
  <books>
    <book id="b1">
      <title>Clean Code</title>
      ...
```

### Проверка

```bash
./gradlew :ch04-jackson-json-xml:test --tests "*XmlStructureTest.step05*"
```

---

## Шаг 6. Чтение файла и ошибки

### Теория

XML строже JSON к оформлению, и ошибок в нём бывает больше:

| Ошибка | Пример |
|---|---|
| не закрыт или перепутан тег | `<book><title>Dune</book>` |
| значение не подходит по типу | `<year>давно</year>`, `exportedOn="вчера"` |
| незнакомый элемент | `<isbn>...</isbn>`, если класс к этому не готов |

Jackson сообщает обо всех них исключениями-наследниками `JsonProcessingException`. В сообщении указаны строка и колонка, где найдена проблема.

Чтение — граница твоей программы с внешним миром, поэтому здесь действует то же правило, что в уроке 1: проверяемое исключение библиотеки оборачивается в своё с сохранением причины.

Маппер с отступами и заголовком читает обычный XML точно так же, как любой другой. Настройки вывода на чтение не влияют.

### Задание

Найди в `CatalogIo.java` блок `// ШАГ 6` с методом `read`. Строку с `throw` можно удалить.

Метод получает текст XML-файла и возвращает каталог. Он должен читать то, что записал метод `write`. Если текст не удалось прочитать как каталог, метод бросает `DataFormatException`, причиной которого является исходная ошибка Jackson.

Что должно получиться:

| Код | Результат |
|---|---|
| `read(write(каталог))` | каталог, равный исходному |
| `read("<catalog><books><book></catalog>")` | `DataFormatException` с причиной `JsonProcessingException` |
| `read("<catalog exportedOn=\"вчера\"/>")` | `DataFormatException` |

### Проверка

```bash
./gradlew :ch04-jackson-json-xml:test --tests "*XmlStructureTest.step06*"
```

---

## Урок пройден

```bash
./gradlew :ch04-jackson-json-xml:test --tests "*XmlStructureTest"
```

Должно быть `passed 7 / 7`. Сравни свой код с [эталоном](../solutions/src/main/java/course/ch04/) и отметь урок в [`PROGRESS.md`](../../../PROGRESS.md).

## Что запомнить

| Нужно получить | Аннотации перед полем |
|---|---|
| `<items><item/><item/></items>` | `@JacksonXmlElementWrapper(localName = "items")` и `@JacksonXmlProperty(localName = "item")` |
| `<item/><item/>` без обёртки | `@JacksonXmlElementWrapper(useWrapping = false)` и `@JacksonXmlProperty(localName = "item")` |
| `<price currency="RUB">35.00</price>` | `@JacksonXmlProperty(isAttribute = true)` для валюты, `@JacksonXmlText` для суммы |

| Настройка маппера | Что даёт |
|---|---|
| `enable(SerializationFeature.INDENT_OUTPUT)` | переносы и отступы |
| `configure(ToXmlGenerator.Feature.WRITE_XML_DECLARATION, true)` | заголовок `<?xml ...?>` |

## Почитать глубже (необязательно)

- Jackson XML — аннотации модуля: https://github.com/FasterXML/jackson-dataformat-xml/wiki/Jackson-XML-annotations
- Baeldung — XML Serialization and Deserialization with Jackson: https://www.baeldung.com/jackson-xml-serialization-and-deserialization
