# Глава 04. Jackson: JSON и XML

**Время:** ~10 часов · **Модуль Gradle:** `:ch04-jackson-json-xml`

## Цели главы

- Превращать объекты в JSON и обратно с помощью `ObjectMapper`.
- Управлять видом JSON аннотациями: имена полей, скрытые поля, даты, enum.
- Описывать XML-документы классами: корень, атрибуты, вложенные элементы, списки.
- Читать данные произвольной структуры через дерево `JsonNode`.
- Писать свои сериализаторы и проверять входящие данные.

Это первая глава со сторонней библиотекой. Jackson — стандарт для JSON в мире Java, и именно его использует Spring. XML-модели этой главы устроены так же, как в корпоративных проектах с обменом данными.

## Уроки

Каждый урок разбит на шаги «теория → задание → проверка». Команда проверки шага стоит в конце шага.

| # | Урок (теория и задания по шагам) | Файлы с кодом | Тесты |
|---|---|---|---|
| 1 | [Объекты и JSON](theory/01-json-basics.md) | `JsonBasics` | `JsonBasicsTest` |
| 2 | [Аннотации: управляем видом JSON](theory/02-json-annotations.md) | `UserDto`, `Role` | `JsonAnnotationsTest` |
| 3 | [XML: основы](theory/03-xml-basics.md) | `XmlBasics`, `BookXml` | `XmlBasicsTest` |
| 4 | [XML: списки, вложенность, файлы](theory/04-xml-structure.md) | `CatalogXml`, `Price`, `TaggedBook`, `CatalogIo` | `XmlStructureTest` |
| 5 | [Обмен данными между системами](theory/05-data-exchange.md) | `Exchange`, `MoneySerializer`, `MoneyDeserializer` | `ExchangeTest` |

Твой код лежит в [`exercises/src/main/java/course/ch04/`](exercises/src/main/java/course/ch04/), готовые классы — в [`shared/`](shared/src/main/java/course/ch04/).

В этой главе часть шагов необычная: ты не пишешь код, а добавляешь аннотации в готовый класс и смотришь, как меняется результат.

```bash
./gradlew :ch04-jackson-json-xml:test
./gradlew :ch04-jackson-json-xml:test --tests "*XmlBasicsTest"
./gradlew :ch04-jackson-json-xml:test -Psolutions
```

После уроков: [шпаргалка](cheatsheet.md) и вопросы ниже.

## Вопросы для самопроверки

1. Почему `mapper.readValue(json, List.class)` — плохой способ прочитать список книг?
   <details><summary>Ответ</summary>Из-за стирания типов Jackson не знает, что элементы должны быть <code>Book</code>, и создаёт словари <code>LinkedHashMap</code>. Ошибка проявится позже, при обращении к элементу. Нужен <code>new TypeReference&lt;List&lt;Book&gt;&gt;() { }</code>.</details>
2. Почему «голый» `new ObjectMapper()` не может записать объект с полем `LocalDate`?
   <details><summary>Ответ</summary>Поддержка типов <code>java.time</code> вынесена в отдельный модуль. Его нужно зарегистрировать: <code>registerModule(new JavaTimeModule())</code>. Spring Boot делает это сам.</details>
3. Чем `@JsonIgnore` отличается от `@JsonProperty(access = WRITE_ONLY)`?
   <details><summary>Ответ</summary><code>@JsonIgnore</code> исключает поле и из записи, и из чтения. <code>WRITE_ONLY</code> исключает только из записи: значение можно принять во входящем JSON, но оно никогда не попадёт в исходящий. Так поступают с паролем.</details>
4. Зачем в XML-модели список помечают двумя аннотациями?
   <details><summary>Ответ</summary>У списка в XML два имени: имя элемента-обёртки (<code>@JacksonXmlElementWrapper</code>) и имя каждого элемента внутри (<code>@JacksonXmlProperty</code>). Без них оба имени совпадут с именем поля.</details>
5. Аннотация `@JacksonXmlProperty(localName = "price-cents")` стоит на поле. Как это поле будет называться в JSON?
   <details><summary>Ответ</summary>По имени поля: <code>priceCents</code>. Аннотации <code>JacksonXml...</code> действуют только в XML. Чтобы задать имя для обоих форматов, используют <code>@JsonProperty</code>.</details>
6. Почему `JsonProcessingException` обычно оборачивают в своё исключение?
   <details><summary>Ответ</summary>Оно проверяемое: без оборачивания <code>throws</code> придётся писать по всей цепочке вызовов, и остальной код узнает о Jackson. Оборачивают на границе, где вызывается библиотека, и обязательно передают исходное исключение как причину.</details>
7. Jackson успешно прочитал файл. Значит ли это, что данные правильные?
   <details><summary>Ответ</summary>Нет. Jackson проверяет только форму: синтаксис и типы. Смысловые правила (формат кода, обязательность названия, уникальность) проверяет код приложения после чтения.</details>
