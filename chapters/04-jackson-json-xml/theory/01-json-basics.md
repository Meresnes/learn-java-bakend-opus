# Урок 1. Jackson: объекты и JSON

В мини-проекте ты разбирал текст руками через `split`. В реальных приложениях этим занимается библиотека. В мире Java это почти всегда **Jackson**: Spring использует её, чтобы превращать объекты в JSON-ответы и JSON-запросы в объекты. В уроке 5 шагов.

## Как проходить урок

- Код пишется в [`JsonBasics.java`](../exercises/src/main/java/course/ch04/JsonBasics.java). Место каждого шага отмечено комментарием `// ШАГ N`.
- Готовые классы лежат в [`shared/`](../shared/src/main/java/course/ch04/): record `Book(id, title, author, year, priceCents)`, record `LoanDto(bookId, member, borrowedOn)`, исключение `DataFormatException`.
- Проверка шага: команда в конце шага или зелёная стрелка возле теста в [`JsonBasicsTest.java`](../exercises/src/test/java/course/ch04/JsonBasicsTest.java).
- Задание говорит, **что** должно получиться. **Как** — решаешь ты. Эталон на крайний случай: [`solutions/.../JsonBasics.java`](../solutions/src/main/java/course/ch04/JsonBasics.java).

Jackson — сторонняя библиотека, её нет в JDK. Она подключена в [`build.gradle.kts`](../build.gradle.kts) главы, загляни туда: это аналог раздела `dependencies` в `package.json`.

---

## Шаг 1. Объект → JSON

### Теория

В JS превращение объекта в JSON встроено в язык: `JSON.stringify(user)`. В Java эту работу делает объект класса `ObjectMapper`:

```java
ObjectMapper mapper = new ObjectMapper();

String json = mapper.writeValueAsString(user);     // аналог JSON.stringify(user)
// {"id":1,"name":"Ann"}
```

Этот процесс называют **сериализацией**. Jackson сам находит свойства объекта: у record это его компоненты, у обычного класса — методы `getXxx()`. Имя свойства становится ключом JSON.

Два практических замечания:

- `writeValueAsString` объявляет проверяемое исключение `JsonProcessingException`. В сигнатурах методов первых трёх шагов уже написано `throws JsonProcessingException`, поэтому ловить его пока не нужно. Что с ним делать по-хорошему, разберём в шаге 5.
- `ObjectMapper` создаётся один раз и используется многократно. Его создание дорогое, а готовый маппер можно безопасно вызывать из разных потоков. Обычно его хранят в `private static final` поле.

### Задание

Найди в `JsonBasics.java` блок `// ШАГ 1` с методом `toJson`. Строку с `throw` можно удалить.

Метод получает книгу и возвращает её в виде строки JSON. В JSON должны быть все пять полей книги под теми же названиями, что у компонентов record. Порядок полей и пробелы не важны.

Что должно получиться:

| Код | Результат |
|---|---|
| `toJson(new Book("b1", "Clean Code", "Robert Martin", 2008, 3500))` | `{"id":"b1","title":"Clean Code","author":"Robert Martin","year":2008,"priceCents":3500}` |

### Проверка

```bash
./gradlew :ch04-jackson-json-xml:test --tests "*JsonBasicsTest.step01*"
```

---

## Шаг 2. JSON → объект

### Теория

Обратное превращение называют **десериализацией**. В JS `JSON.parse(text)` возвращает объект «как есть», без всякой проверки типов. В Java нужно сказать, объект какого класса ты хочешь получить:

```java
User user = mapper.readValue(json, User.class);     // User.class — «описание класса User»
```

Jackson создаёт объект и заполняет его значениями из JSON по совпадению имён. При этом он проверяет типы: если в поле типа `int` пришла строка `"abc"`, будет исключение.

Что происходит при несовпадении набора полей:

| Ситуация | Поведение по умолчанию |
|---|---|
| в JSON **нет** поля, которое есть в классе | поле получает значение по умолчанию: `null`, `0`, `false` |
| в JSON **есть** поле, которого нет в классе | исключение `UnrecognizedPropertyException` |

Второе правило часто мешает, и его отключают. Это будет в шаге 4.

### Задание

Найди блок `// ШАГ 2` с методом `fromJson`. Строку с `throw` можно удалить.

Метод получает строку JSON с описанием книги и возвращает объект `Book` с теми же значениями.

Что должно получиться:

| Код | Результат |
|---|---|
| `fromJson("{\"id\":\"b1\",\"title\":\"Clean Code\",\"author\":\"Robert Martin\",\"year\":2008,\"priceCents\":3500}")` | `new Book("b1", "Clean Code", "Robert Martin", 2008, 3500)` |
| `fromJson("{ \"title\": \"Dune\", \"year\": 1965 }")` | `new Book(null, "Dune", null, 1965, 0)` |

### Проверка

```bash
./gradlew :ch04-jackson-json-xml:test --tests "*JsonBasicsTest.step02*"
```

---

## Шаг 3. Списки и стёртые типы

### Теория

С одиночным объектом всё просто: `readValue(json, Book.class)`. А как прочитать массив книг? Напрашивается `List<Book>.class`, но такой записи в Java нет. Причина в **стирании типов** (type erasure): во время выполнения программы `List<Book>` и `List<String>` — один и тот же класс `List`, информация об элементах не сохраняется.

Если написать `readValue(json, List.class)`, код скомпилируется и даже вернёт список. Но Jackson не знает, что внутри должны быть книги, и положит туда словари `LinkedHashMap`. Ошибка всплывёт позже, при первом обращении к элементу как к `Book`.

Чтобы передать полный тип, в Jackson есть класс `TypeReference`:

```java
List<User> users = mapper.readValue(json, new TypeReference<List<User>>() { });
```

Фигурные скобки в конце создают анонимный подкласс. Это технический приём, который сохраняет тип `List<User>` до времени выполнения. Запомни запись как готовую формулу.

Так же читаются словари: `new TypeReference<Map<String, User>>() { }`.

### Задание

Найди блок `// ШАГ 3` с методом `readBooks`. Строку с `throw` можно удалить.

Метод получает строку с JSON-массивом книг и возвращает список объектов `Book` в том же порядке. Для пустого массива список пуст.

Что должно получиться:

| Код | Результат |
|---|---|
| `readBooks("[{\"id\":\"b1\",...},{\"id\":\"b3\",\"title\":\"Dune\"}]")` | список из двух объектов `Book` |
| `readBooks("[]")` | пустой список |

### Проверка

```bash
./gradlew :ch04-jackson-json-xml:test --tests "*JsonBasicsTest.step03*"
```

---

## Шаг 4. Настройка маппера

### Теория

Поведение `ObjectMapper` настраивается. Три настройки нужны почти в каждом проекте.

**Даты.** «Голый» маппер не умеет работать с типами `java.time`: на `LocalDate` он бросит исключение. Поддержка подключается отдельным модулем:

```java
mapper.registerModule(new JavaTimeModule());
```

**Формат дат.** С модулем дата по умолчанию пишется массивом чисел: `[2026,1,5]`. Чтобы получить привычную строку `"2026-01-05"`, отключают одну опцию:

```java
mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
```

**Незнакомые поля.** Чтобы маппер не падал, когда в JSON есть поле, которого нет в классе:

```java
mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
```

Последняя настройка особенно важна при обмене между системами. Другая система может добавить в свой ответ новое поле, и твой сервис не должен от этого ломаться.

Все три метода возвращают сам маппер, поэтому их можно вызывать цепочкой.

Spring Boot настраивает свой `ObjectMapper` именно так, поэтому в Spring-приложениях даты и лишние поля «просто работают». Теперь ты знаешь, почему.

### Задание

Найди блок `// ШАГ 4` с методом `createMapper`. Строку с `throw` можно удалить.

Метод создаёт и возвращает настроенный `ObjectMapper`. Он должен:

- записывать даты `LocalDate` строкой в формате `ГГГГ-ММ-ДД` и читать их из такой строки;
- при чтении пропускать поля JSON, которых нет в классе, вместо ошибки.

Что должно получиться:

| Код | Результат |
|---|---|
| записать `new LoanDto("b1", "ann", 5 января 2026)` | в JSON `"borrowedOn":"2026-01-05"` |
| прочитать этот JSON обратно | такой же объект `LoanDto` |
| прочитать книгу из `{"id":"b1","title":"Clean Code","isbn":"978-0132350884"}` | книга с названием `Clean Code`, поле `isbn` пропущено |

### Проверка

```bash
./gradlew :ch04-jackson-json-xml:test --tests "*JsonBasicsTest.step04*"
```

---

## Шаг 5. Ошибки чтения

### Теория

Все ошибки Jackson наследуются от `JsonProcessingException`: и текст, который вообще не является JSON, и значение неподходящего типа, и незнакомое поле.

Это **проверяемое** исключение. Если оставить его в сигнатуре, слово `throws JsonProcessingException` расползётся по всем методам, которые вызывают твой, вплоть до контроллера. Сервисный код при этом узнает о том, что внутри используется Jackson, хотя ему это знать незачем.

Поэтому на границе, где вызывается библиотека, исключение обычно ловят и оборачивают в своё непроверяемое (глава 01, урок 5):

```java
try {
    return mapper.readValue(json, Order.class);
} catch (JsonProcessingException e) {
    throw new OrderFormatException("Cannot read order", e);     // e — причина
}
```

Причину передавать обязательно: в её сообщении Jackson указывает строку и колонку, где нашёл ошибку. Без неё искать проблему в большом файле придётся вслепую.

В `shared/` лежит готовое непроверяемое исключение `DataFormatException` с конструктором `(message, cause)`.

### Задание

Найди блок `// ШАГ 5` с методом `parseBook`. Строку с `throw` можно удалить.

Метод делает то же, что `fromJson` из шага 2, но в его сигнатуре нет `throws`. Если строку не удалось прочитать как книгу (это не JSON, или тип значения не подходит), метод бросает `DataFormatException`. Исходная ошибка Jackson сохраняется как причина.

Что должно получиться:

| Код | Результат |
|---|---|
| `parseBook` с правильным JSON книги | объект `Book` |
| `parseBook("{ это не JSON")` | `DataFormatException` с причиной `JsonProcessingException` |
| `parseBook("{\"year\":\"давно\"}")` | `DataFormatException` |

### Проверка

```bash
./gradlew :ch04-jackson-json-xml:test --tests "*JsonBasicsTest.step05*"
```

---

## Урок пройден

```bash
./gradlew :ch04-jackson-json-xml:test --tests "*JsonBasicsTest"
```

Должно быть `passed 6 / 6`. Сравни свой код с [эталоном](../solutions/src/main/java/course/ch04/JsonBasics.java) и отметь урок в [`PROGRESS.md`](../../../PROGRESS.md).

В следующих уроках главы используется готовый настроенный маппер из [`Mappers.java`](../shared/src/main/java/course/ch04/Mappers.java): `Mappers.json()` для JSON и `Mappers.xml()` для XML.

## Что запомнить

| JS | Jackson |
|---|---|
| `JSON.stringify(obj)` | `mapper.writeValueAsString(obj)` |
| `JSON.parse(text)` | `mapper.readValue(text, Book.class)` |
| массив | `mapper.readValue(text, new TypeReference<List<Book>>() { })` |

| Настройка | Зачем |
|---|---|
| `registerModule(new JavaTimeModule())` | типы `java.time` |
| `disable(WRITE_DATES_AS_TIMESTAMPS)` | даты строкой |
| `disable(FAIL_ON_UNKNOWN_PROPERTIES)` | не падать на лишних полях |

- Маппер создаётся один раз.
- `JsonProcessingException` оборачивают в своё непроверяемое исключение с причиной.

## Почитать глубже (необязательно)

- Jackson Databind — документация проекта: https://github.com/FasterXML/jackson-databind
- Baeldung — Intro to the Jackson ObjectMapper: https://www.baeldung.com/jackson-object-mapper-tutorial
- Baeldung — Jackson Date: https://www.baeldung.com/jackson-serialize-dates
