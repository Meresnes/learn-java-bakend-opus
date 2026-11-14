# Урок 5. Обмен данными между системами

В корпоративной среде системы постоянно обмениваются данными: одна выгружает справочник в XML, другая принимает его, третья хочет то же самое в JSON. Данные при этом бывают неполными и ошибочными. В этом уроке 5 шагов на примере справочника стран, типичной задачи для MDM-системы.

## Как проходить урок

- Код: [`Exchange.java`](../exercises/src/main/java/course/ch04/Exchange.java) (шаги 1, 2 и 5), [`MoneySerializer.java`](../exercises/src/main/java/course/ch04/MoneySerializer.java) (шаг 3), [`MoneyDeserializer.java`](../exercises/src/main/java/course/ch04/MoneyDeserializer.java) (шаг 4).
- Готовые классы в [`shared/`](../shared/src/main/java/course/ch04/): `Country` и `Dictionary` (модель справочника с аннотациями), `PriceTag`, `ImportResult`, `DataFormatException`, `Mappers`.
- Проверка шага: команда в конце шага или зелёная стрелка возле теста в [`ExchangeTest.java`](../exercises/src/test/java/course/ch04/ExchangeTest.java).
- Задание говорит, **что** должно получиться. **Как** — решаешь ты. Эталон на крайний случай лежит в [`solutions/`](../solutions/src/main/java/course/ch04/).

Методы этого урока не объявляют `throws`. Ошибки Jackson в них нужно оборачивать в `DataFormatException`, как в уроках 1 и 4.

---

## Шаг 1. Чтение без класса: дерево JsonNode

### Теория

Не для всякого JSON стоит заводить класс. Иногда нужно достать одно значение из большого документа. Иногда структура заранее неизвестна или меняется от сообщения к сообщению. Для таких случаев Jackson читает JSON в **дерево узлов**, с которым работают примерно как с объектом в JS:

```java
JsonNode root = mapper.readTree(json);

root.path("user").path("address").path("city").asText()     // user.address.city
root.path("items").path(0)                                   // items[0]
```

Метод `path` безопасен: если ключа нет, он возвращает не `null`, а специальный «отсутствующий узел». Поэтому цепочку можно продолжать без проверок, как с `?.` в TS. Проверки делаются в конце:

| Метод | Что проверяет |
|---|---|
| `node.isMissingNode()` | такого ключа в JSON вообще нет |
| `node.isNull()` | ключ есть, но значение равно `null` |
| `node.asText()` | значение строкой; числа тоже превращаются в текст |
| `node.asInt()`, `node.asLong()`, `node.asBoolean()` | значение нужного типа |

Осторожно: у отсутствующего узла `asText()` возвращает пустую строку, а у узла со значением `null` — строку `"null"`. Поэтому сначала проверяют, потом читают.

Рядом есть метод `get`. Он возвращает `null` для отсутствующего ключа, и цепочка на нём падает с `NullPointerException`. Для навигации удобнее `path`.

### Задание

Открой `Exchange.java` и найди `// ШАГ 1` с методом `readVersion`. Строку с `throw` можно удалить.

Системы присылают сообщения разной структуры, но во многих есть блок `meta` с полем `version` — версией формата. Метод получает JSON и возвращает эту версию строкой. Версия может быть записана и строкой, и числом.

Если версию определить нельзя (нет блока `meta`, в нём нет `version` или её значение равно `null`), метод возвращает `unknown`. Если переданный текст вообще не является JSON, метод бросает `DataFormatException`.

Что должно получиться:

| JSON | Результат |
|---|---|
| `{"meta":{"version":"2.1","source":"mdm"},"items":[1,2]}` | `"2.1"` |
| `{"meta":{"version":3}}` | `"3"` |
| `{"items":[]}` | `"unknown"` |
| `{"meta":{"source":"mdm"}}` | `"unknown"` |
| `{"meta":{"version":null}}` | `"unknown"` |
| `<meta version='2.1'/>` | `DataFormatException` |

### Проверка

```bash
./gradlew :ch04-jackson-json-xml:test --tests "*ExchangeTest.step01*"
```

---

## Шаг 2. Одна модель, два формата

### Теория

`ObjectMapper` и `XmlMapper` работают с одними и теми же классами. Значит, перевод из формата в формат — это два действия: прочитать объект одним маппером и записать другим.

```java
Point point = Mappers.json().readValue(json, Point.class);     // JSON → объект
String xml = Mappers.xml().writeValueAsString(point);          // объект → XML
```

Объект посередине называют **моделью**. Она не зависит от формата, а форматы — всего лишь способы её записать. На этой идее построен весь обмен данными в бэкенде: REST-контроллер Spring может отдавать один и тот же объект в JSON или в XML в зависимости от того, что попросил клиент.

Про аннотации при этом нужно помнить одно:

- общие аннотации (`@JsonProperty`, `@JsonIgnore`, `@JsonFormat`...) действуют в обоих форматах;
- аннотации `JacksonXml...` действуют только в XML. JSON-маппер их не замечает.

В `shared/` лежит готовая модель страны [`Country`](../shared/src/main/java/course/ch04/Country.java) с полями `code`, `name`, `validFrom`. В XML она записывается так:

```xml
<country code="RU"><name>Russia</name><validFrom>1991-12-25</validFrom></country>
```

### Задание

Найди блок `// ШАГ 2` с методом `jsonToXml`. Строку с `throw` можно удалить.

Метод получает описание страны в JSON и возвращает ту же страну в XML. Имена полей в JSON совпадают с именами полей класса `Country`. Если JSON прочитать не удалось, метод бросает `DataFormatException`.

Что должно получиться:

| JSON | Результат |
|---|---|
| `{"code":"RU","name":"Russia","validFrom":"1991-12-25"}` | `<country code="RU"><name>Russia</name><validFrom>1991-12-25</validFrom></country>` |
| `{"code":` | `DataFormatException` |

### Проверка

```bash
./gradlew :ch04-jackson-json-xml:test --tests "*ExchangeTest.step02*"
```

---

## Шаг 3. Свой способ записи значения

### Теория

Аннотаций хватает не всегда. Допустим, цена в программе хранится целым числом копеек (`3500`), а в файле обмена должна быть записана в рублях (`35.00`). Готовой аннотации для такого пересчёта нет.

Тогда пишут свой **сериализатор** — класс, который решает, как записать значение:

```java
public class UpperCaseSerializer extends JsonSerializer<String> {

    @Override
    public void serialize(String value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        gen.writeString(value.toUpperCase());      // что именно попадёт в документ
    }
}
```

`JsonGenerator` — объект, который пишет документ. Основные методы: `writeString(text)`, `writeNumber(n)`, `writeBoolean(b)`.

Сериализатор подключается к полю аннотацией:

```java
@JsonSerialize(using = UpperCaseSerializer.class)
String code
```

Несмотря на слово `Json` в названиях, такой сериализатор работает и для XML: он пишет значение, а во что его оформить, решает маппер.

Для `null` сериализатор не вызывается, проверять это внутри не нужно.

Копейки в рубли без ошибок округления переводит `BigDecimal.valueOf(3500, 2).toPlainString()` (глава 00).

В `shared/` лежит готовый record [`PriceTag`](../shared/src/main/java/course/ch04/PriceTag.java) с полями `title` и `priceCents`. К полю цены уже подключены твои классы `MoneySerializer` и `MoneyDeserializer`.

### Задание

Открой `MoneySerializer.java`, найди `// ШАГ 3`. Строку с `throw` можно удалить.

Сериализатор получает цену в копейках и должен записать её **строкой** в рублях: рубли, точка, копейки двумя цифрами.

Что должно получиться:

| Объект | JSON | XML |
|---|---|---|
| `new PriceTag("Dune", 3500L)` | `{"title":"Dune","priceCents":"35.00"}` | `...<priceCents>35.00</priceCents>...` |
| `new PriceTag("Pen", 5L)` | `"priceCents":"0.05"` | |

### Проверка

```bash
./gradlew :ch04-jackson-json-xml:test --tests "*ExchangeTest.step03*"
```

---

## Шаг 4. Свой способ чтения значения

### Теория

У сериализатора есть пара — **десериализатор**. Он получает значение из документа и возвращает значение для поля:

```java
public class TrimmedDeserializer extends JsonDeserializer<String> {

    @Override
    public String deserialize(JsonParser parser, DeserializationContext context) throws IOException {
        String text = parser.getText();        // текущее значение из документа в виде текста
        return text.strip();
    }
}
```

Подключается он аннотацией `@JsonDeserialize(using = ...)`.

Если значение прочитать нельзя, десериализатор сообщает об этом исключением Jackson. Тогда вызывающий код получит обычную ошибку чтения с указанием места в документе:

```java
throw new JsonParseException(parser, "Invalid code: " + text);
```

Для точного разбора десятичных чисел служит `BigDecimal`:

```java
new BigDecimal("35.00")                       // точное число; для "abc" бросит NumberFormatException
new BigDecimal("35.00").movePointRight(2)     // 3500 — запятая сдвинута на два знака вправо
value.longValueExact()                        // целое число; бросит ArithmeticException,
                                              // если у value осталась дробная часть
```

Использовать здесь `double` нельзя: `Double.parseDouble("0.29") * 100` даёт `28.999999999999996`.

### Задание

Открой `MoneyDeserializer.java`, найди `// ШАГ 4`. Строку с `throw` можно удалить.

Десериализатор выполняет обратную работу: получает сумму в рублях текстом и возвращает цену в копейках. Сумма может быть записана и без копеек.

Если текст не является числом или в нём больше двух знаков после точки (долей копейки не бывает), чтение должно закончиться ошибкой Jackson.

Что должно получиться:

| Документ | Результат |
|---|---|
| `{"title":"Dune","priceCents":"35.00"}` | `new PriceTag("Dune", 3500L)` |
| `{"priceCents":"0.05"}` | цена `5` |
| `{"priceCents":"12"}` | цена `1200` |
| `<PriceTag><priceCents>35.00</priceCents></PriceTag>` | цена `3500` |
| `{"priceCents":"дорого"}`, `{"priceCents":"1.999"}` | `JsonProcessingException` |

### Проверка

```bash
./gradlew :ch04-jackson-json-xml:test --tests "*ExchangeTest.step04*"
```

---

## Шаг 5 ★. Импорт справочника с проверкой

### Теория

Jackson проверяет **форму** данных: теги закрыты, типы подходят. Но он ничего не знает о **смысле**: что код страны состоит из двух заглавных букв, что название не может быть пустым, что коды не должны повторяться. Такие правила проверяет твой код уже после чтения. Это называют валидацией.

У импорта есть две стратегии:

- **всё или ничего**: одна плохая запись — отклонён весь файл;
- **частичный импорт**: хорошие записи принимаются, плохие пропускаются, а о каждой из них остаётся сообщение.

Для справочников чаще выбирают вторую. Из-за одной опечатки не должны остаться без обновления тысячи записей, а сообщения об ошибках отправляют ответственному за данные.

Результат частичного импорта — не просто список, а пара «принято» и «отклонено». В `shared/` для него есть готовый record `ImportResult(accepted, errors)`.

Справочник описан готовым классом [`Dictionary`](../shared/src/main/java/course/ch04/Dictionary.java): у него есть название и список стран, который возвращает `getItems()`.

```xml
<dictionary name="countries">
  <items>
    <country code="RU"><name>Russia</name><validFrom>1991-12-25</validFrom></country>
    ...
  </items>
</dictionary>
```

Напоминание: `text.matches("[A-Z]{2}")` проверяет, что строка состоит ровно из двух заглавных латинских букв. Метод `add` у множества возвращает `false`, если такой элемент в нём уже есть.

### Задание

Найди в `Exchange.java` блок `// ШАГ 5 ★` с методом `importDictionary`. Строку с `throw` можно удалить.

Метод получает XML справочника стран и возвращает итог импорта: список принятых стран и список сообщений об отклонённых записях. Оба списка идут в порядке следования записей в файле.

Запись принимается, если выполнены все правила:

- код состоит ровно из двух заглавных латинских букв;
- название задано и не состоит из пробелов;
- страна с таким кодом ещё не встречалась в этом файле. Из записей с одинаковым кодом принимается первая.

Каждая отклонённая запись даёт одно сообщение. Формулировка свободная, но в сообщении должен быть код записи, чтобы её можно было найти в файле.

Если сам XML испорчен, импорт невозможен: метод бросает `DataFormatException`.

Что должно получиться:

| Запись в файле | Итог |
|---|---|
| `RU`, Russia | принята |
| `de`, Germany | отклонена: код не из заглавных букв |
| `FR`, название из пробелов | отклонена: пустое название |
| `RU`, Russian Federation | отклонена: код уже был |
| `KZ`, Kazakhstan | принята |

Итог: приняты две страны (`RU`, `KZ`), три сообщения об ошибках (с кодами `de`, `FR`, `RU`).

### Проверка

```bash
./gradlew :ch04-jackson-json-xml:test --tests "*ExchangeTest.step05*"
```

---

## Урок пройден

```bash
./gradlew :ch04-jackson-json-xml:test --tests "*ExchangeTest"
```

Должно быть `passed 8 / 8`. Сравни свой код с [эталоном](../solutions/src/main/java/course/ch04/) и отметь урок в [`PROGRESS.md`](../../../PROGRESS.md).

После этого глава 04 пройдена целиком. Проверь всё разом: `./gradlew :ch04-jackson-json-xml:test` должно показать `passed 33 / 33`.

## Что запомнить

| Задача | Инструмент |
|---|---|
| достать значение без класса | `readTree(json)`, затем `path("a").path("b")` |
| ключа нет / значение null | `isMissingNode()` / `isNull()` |
| перевести JSON в XML | прочитать `Mappers.json()`, записать `Mappers.xml()` |
| нестандартная запись значения | свой `JsonSerializer` и `@JsonSerialize(using = ...)` |
| нестандартное чтение значения | свой `JsonDeserializer` и `@JsonDeserialize(using = ...)` |
| проверка смысла данных | свой код после чтения |

- Jackson проверяет форму данных, а бизнес-правила проверяешь ты.
- При частичном импорте результат — принятые записи плюс список ошибок.

## Почитать глубже (необязательно)

- Baeldung — Working with Tree Model Nodes in Jackson: https://www.baeldung.com/jackson-json-node-tree-model
- Baeldung — Jackson Custom Serializer: https://www.baeldung.com/jackson-custom-serialization
- Baeldung — Getting Started with Custom Deserialization in Jackson: https://www.baeldung.com/jackson-deserialization
