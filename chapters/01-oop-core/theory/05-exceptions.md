# Урок 5. Исключения

В бэкенде исключение — основной способ сказать «запрос выполнить нельзя». Сервис бросает `BookNotFoundException`, а Spring превращает его в ответ 404 (это будет в главе 07). В этом уроке 5 шагов: своё исключение, выбор типа исключения, перехват, checked-исключения и гарантированное закрытие ресурсов.

## Как проходить урок

- Код пишется в файлах пакета [`exceptions/`](../exercises/src/main/java/course/ch01/exceptions/). В каждом шаге указано, какой файл открыть.
- Готовые вспомогательные классы лежат в [`shared/.../exceptions/`](../shared/src/main/java/course/ch01/exceptions/), менять их не нужно.
- Проверка шага: команда в конце шага или зелёная стрелка возле теста в [`ExceptionsTest.java`](../exercises/src/test/java/course/ch01/exceptions/ExceptionsTest.java).
- Задание говорит, **что** должно получиться. **Как** — решаешь ты. Эталон на крайний случай лежит в [`solutions/.../exceptions/`](../solutions/src/main/java/course/ch01/exceptions/).

## Как читать теорию

Теория каждого шага: что это → как пишется → полный пример с выводом → детали и частые ошибки → короткий итог. Примеры — про магазин и файлы, не про библиотеку. Примеры с `main` можно запускать в Scratch-файле IntelliJ (`File → New → Scratch File → Java`).

---

## Шаг 1. Своё исключение

### Теория

#### Исключения в Java и в JS

`throw`, `try`, `catch`, `finally` работают почти как в JS. Отличия:

| | JavaScript | Java |
|---|---|---|
| что можно бросить | что угодно: `throw "oops"` | только объект-исключение |
| как ловить разные ошибки | один `catch`, внутри `if (e instanceof ...)` | несколько `catch`, каждый — **по типу** |
| обязательно ли обрабатывать | никогда | для некоторых типов — да (шаг 4) |

Главное: в Java исключения различают **по типу класса**. Поэтому для разных ошибок заводят разные классы, а не один общий с разным текстом.

#### Иерархия исключений

Все исключения — наследники класса `Throwable`. Упрощённо:

```
Throwable
├── Error                        сбои JVM (нехватка памяти) — не ловят
└── Exception                    ошибки, которые программа может обработать
    ├── IOException, SQLException...     checked (шаг 4)
    └── RuntimeException                 unchecked
        ├── IllegalArgumentException
        ├── IllegalStateException
        ├── NullPointerException
        └── ...твои бизнес-исключения
```

У любого исключения есть:

| Метод | Что возвращает |
|---|---|
| `getMessage()` | текст сообщения |
| `getCause()` | исключение-причину или `null` (шаг 4) |
| `printStackTrace()` | печатает стек вызовов |

#### Своё исключение

Исключение — обычный класс. Свои бизнес-исключения наследуют от `RuntimeException` (почему — в шаге 4). Сообщение принимает и хранит родитель, поэтому его передают в `super(...)`:

```java
public class ShopException extends RuntimeException {          // общий родитель ошибок магазина
    public ShopException(String message) {
        super(message);
    }
}

public class ProductNotFoundException extends ShopException {
    private final String sku;                                   // данные об ошибке

    public ProductNotFoundException(String sku) {
        super("Product not found: " + sku);                     // сообщение собирается здесь
        this.sku = sku;
    }

    public String getSku() {
        return sku;
    }
}

public class Main {
    public static void main(String[] args) {
        try {
            throw new ProductNotFoundException("A-17");
        } catch (ProductNotFoundException e) {
            System.out.println(e.getMessage());
            System.out.println(e.getSku());
            System.out.println(e instanceof ShopException);
        }
    }
}
```

Вывод:

```
Product not found: A-17
A-17
true
```

Обрати внимание: тот, кто бросает исключение, передаёт только `sku`. Текст сообщения собирает **сам класс исключения** — так формат одинаков во всём приложении.

#### Зачем три части

- **Свой тип** позволяет поймать именно эту ошибку и не перепутать с другими.
- **Общий родитель** (`ShopException`) позволяет одним `catch` поймать любую ошибку магазина.
- **Поля** несут данные для обработчика. Например, в главе 07 ты будешь превращать `ProductNotFoundException` в HTTP-ответ 404 с `sku` в теле — парсить для этого текст сообщения было бы хрупко.

Название исключения заканчивается на `Exception` и описывает, **что случилось**: `ProductNotFoundException`, `PaymentDeclinedException`.

#### Коротко

- В Java бросают только объекты-исключения, ловят их по типу.
- Своё исключение — класс-наследник `RuntimeException`; сообщение передаётся в `super(message)`.
- Данные об ошибке — в `private final` полях с геттерами.
- Сообщение собирает конструктор исключения.
- Общий родитель для ошибок одной области позволяет ловить их все сразу.

### Задание

Открой `BookNotFoundException.java` и найди `// ШАГ 1`. Заглушки можно заменить своим кодом.

Сделай исключение «книга не найдена» для библиотеки. Оно уже наследуется от `LibraryException`. Исключение создаётся с идентификатором книги и должно:

- иметь сообщение `Book not found: <id книги>`;
- помнить идентификатор и отдавать его через `getBookId()`.

Что должно получиться:

| Код | Результат |
|---|---|
| `new BookNotFoundException("b42").getMessage()` | `"Book not found: b42"` |
| `new BookNotFoundException("b42").getBookId()` | `"b42"` |

### Проверка

```bash
./gradlew :ch01-oop-core:test --tests "*ExceptionsTest.step01*"
```

---

## Шаг 2. Бросаем подходящее исключение

### Теория

#### Исключение — часть контракта метода

Метод обещает результат. Если он не может его дать, он должен **сказать почему** — и тип исключения как раз и есть ответ. Для метода `buy(sku)` возможны разные причины отказа: товара нет в каталоге; товар есть, но закончился. Вызывающий код, возможно, захочет реагировать на них по-разному — поэтому и типы разные.

#### Проверяй заранее, а не жди падения

Ожидаемые ситуации проверяют явно, **до** выполнения действия:

```java
public class Shop {
    private final Map<String, Integer> stock = new HashMap<>();

    public Shop() {
        stock.put("pen", 2);
        stock.put("ink", 0);
    }

    public void buy(String sku) {
        Integer left = stock.get(sku);
        if (left == null) {
            throw new ProductNotFoundException(sku);
        }
        if (left == 0) {
            throw new OutOfStockException(sku);
        }
        stock.put(sku, left - 1);
    }
}

public class Main {
    public static void main(String[] args) {
        Shop shop = new Shop();
        shop.buy("pen");
        for (String sku : List.of("pen", "ink", "cup")) {
            try {
                shop.buy(sku);
                System.out.println(sku + ": bought");
            } catch (ShopException e) {
                System.out.println(sku + ": " + e.getClass().getSimpleName() + " — " + e.getMessage());
            }
        }
    }
}
```

Вывод:

```
pen: bought
ink: OutOfStockException — Out of stock: ink
cup: ProductNotFoundException — Product not found: cup
```

Что было бы без проверки `left == null`? `stock.put(sku, left - 1)` попытался бы вычесть единицу из `null` и упал бы с `NullPointerException`. Такое исключение ничего не говорит о причине: вызывающий не поймёт, что товара нет, а в логах будет выглядеть как баг. Явная проверка превращает «странное падение» в понятный ответ.

#### Словарь `Map`: основные операции

| Вызов | Результат |
|---|---|
| `map.get(key)` | значение или `null`, если ключа нет |
| `map.containsKey(key)` | `true`, если ключ есть |
| `map.put(key, value)` | записывает значение (заменяет старое) |
| `map.getOrDefault(key, def)` | значение или `def`, если ключа нет |

Значения `Map<String, Integer>` хранятся как объекты `Integer`. `int x = map.get(key)` упадёт с `NullPointerException`, если ключа нет, — Java попытается развернуть `null` в `int`. Поэтому проверяй наличие ключа до того, как работать со значением как с числом.

#### Коротко

- Для каждой ожидаемой причины отказа — своё исключение.
- Проверяй условия явно и **до** изменений.
- Не полагайся на `NullPointerException` как на сигнал: по нему не понять причину.
- `map.get` возвращает `null` для отсутствующего ключа; `containsKey` проверяет наличие.

### Задание

Открой `Library.java` и найди два блока `// ШАГ 2`. Строки с `throw` можно удалить.

Класс `Library` хранит остатки книг в словаре `stock`: идентификатор книги → сколько свободных экземпляров. Напиши два метода.

`borrow` выдаёт один экземпляр книги: остаток уменьшается на единицу. Выдать книгу можно не всегда:

- библиотека может вообще не знать такую книгу;
- книга может быть известна, но все экземпляры на руках.

Для каждой из этих ситуаций есть своё исключение (одно ты написал в шаге 1, второе лежит в `shared/`).

`giveBack` принимает экземпляр обратно: остаток увеличивается на единицу. Вернуть книгу, которой библиотека не знает, нельзя.

Что должно получиться (в библиотеке `b1` — 1 экземпляр, `b2` — 0):

| Код | Результат |
|---|---|
| `borrow("b1")` | остаток `b1` стал 0 |
| `giveBack("b1")` | остаток `b1` увеличился на 1 |
| `borrow("nope")` | `BookNotFoundException` с текстом `Book not found: nope` |
| `borrow("b2")` | `BookNotAvailableException` |
| `giveBack("nope")` | `BookNotFoundException` |

### Проверка

```bash
./gradlew :ch01-oop-core:test --tests "*ExceptionsTest.step02*"
```

---

## Шаг 3. Перехват исключений

### Теория

#### `try/catch` по шагам

```java
try {
    // код, который может бросить исключение
} catch (ProductNotFoundException e) {
    // выполняется, если брошен ProductNotFoundException или его наследник
}
// дальше программа идёт как обычно
```

Порядок выполнения:

1. Выполняется блок `try`.
2. Если исключение не возникло, `catch` пропускается.
3. Если возникло, оставшиеся строки `try` **не выполняются**, управление переходит в первый подходящий `catch`.
4. Если ни один `catch` не подошёл, исключение летит дальше вверх.

`return` можно писать и в `try`, и в `catch`:

```java
public static int parseOrZero(String text) {
    try {
        return Integer.parseInt(text);
    } catch (NumberFormatException e) {
        return 0;
    }
}

parseOrZero("15")     // 15
parseOrZero("x")      // 0
```

#### Несколько `catch` и иерархия

`catch` ловит указанный тип **и всех его наследников**. Блоков `catch` может быть несколько; проверяются сверху вниз:

```java
try {
    shop.buy(sku);
} catch (OutOfStockException e) {
    System.out.println("Закончился, попробуйте позже");
} catch (ShopException e) {                 // любая другая ошибка магазина
    System.out.println("Не получилось: " + e.getMessage());
}
```

Более конкретный тип ставят **выше**. Если поставить `ShopException` первым, ветка `OutOfStockException` станет недостижимой — компилятор это не пропустит.

Два типа с одинаковой обработкой можно объединить: `catch (OutOfStockException | ProductNotFoundException e)`.

#### Насколько широко ловить

| `catch` | Что поймает |
|---|---|
| `ProductNotFoundException` | только «товар не найден» |
| `ShopException` | любую ошибку магазина |
| `RuntimeException` / `Exception` | вообще всё, включая `NullPointerException` из-за бага в твоём коде |

Ловить `Exception` целиком почти всегда ошибка: вместе с ожидаемыми ситуациями ты спрячешь настоящие баги. Метод будет «вежливо» возвращать `false` там, где на самом деле в коде `NullPointerException`, и баг проживёт месяцы. Лови ровно то, что ожидаешь и умеешь обработать, — конкретный тип или общий родитель своей области.

#### Пустой `catch`

```java
try {
    shop.buy(sku);
} catch (ShopException e) {
    // ничего
}
```

Исключение «проглочено»: ошибка была, но о ней никто не узнает. Если проглотить исключение действительно нужно, это должно быть осознанное решение, видное в коде — например, метод возвращает признак неудачи. Молча ничего не делать — нельзя.

#### Коротко

- `catch (Тип e)` ловит этот тип и всех наследников.
- Несколько `catch` проверяются сверху вниз; конкретные типы — выше общих.
- Лови конкретный тип или общего родителя своей области, а не `Exception`.
- Пустой `catch`, который молча глотает ошибку, — нельзя.

### Задание

Найди в `Library.java` блок `// ШАГ 3` с методом `tryBorrow`. Строку с `throw` можно удалить.

Иногда вызывающему коду не нужны подробности, достаточно ответа «получилось или нет». Метод `tryBorrow` пытается выдать книгу и возвращает `true`, если она выдана, и `false`, если выдать не удалось по любой причине, связанной с библиотекой. Исключение наружу при этом не выходит.

Что должно получиться (в библиотеке `b1` — 1 экземпляр):

| Код | Результат |
|---|---|
| `tryBorrow("b1")` | `true` |
| `tryBorrow("b1")` ещё раз | `false` (экземпляры кончились) |
| `tryBorrow("nope")` | `false` (нет такой книги) |

### Проверка

```bash
./gradlew :ch01-oop-core:test --tests "*ExceptionsTest.step03*"
```

---

## Шаг 4. Checked-исключения и причина ошибки

### Теория

#### Checked и unchecked

Исключения в Java делятся на два вида:

```
Exception                  checked: компилятор требует их обработать
└── RuntimeException       unchecked: обрабатывать не обязательно
```

| | checked | unchecked |
|---|---|---|
| от кого наследуется | `Exception` (но не `RuntimeException`) | `RuntimeException` |
| примеры | `IOException`, `SQLException` | `IllegalArgumentException`, `NullPointerException` |
| что требует компилятор | объявить или обработать | ничего |

Если метод может бросить **checked**-исключение, он обязан объявить это в сигнатуре словом `throws`:

```java
public static String readFirstLine(Path file) throws IOException {
    return Files.readAllLines(file).get(0);           // Files.readAllLines объявляет throws IOException
}
```

А тот, кто вызывает такой метод, обязан выбрать одно из двух — иначе код не скомпилируется (`unreported exception IOException; must be caught or declared to be thrown`):

```java
// 1. Обработать
public static String firstLineOrEmpty(Path file) {
    try {
        return readFirstLine(file);
    } catch (IOException e) {
        return "";
    }
}

// 2. Передать дальше, тоже объявив throws
public static String upperFirstLine(Path file) throws IOException {
    return readFirstLine(file).toUpperCase();
}
```

В TS аналога нет: там никакая ошибка не видна в сигнатуре.

Checked-исключения встречаются в JDK (`IOException`, `SQLException`) и на границах с внешним миром. Свои бизнес-исключения в современных проектах и в Spring делают **unchecked**: `throws` на каждом уровне вызова быстро превращается в шум.

#### Оборачивание и причина (cause)

Частая ситуация: низкоуровневый код бросает техническое исключение, а твоему методу нужно сообщить об ошибке на языке своей задачи. Тогда исключение ловят и бросают своё, а исходное передают в конструктор как **причину**:

```java
public class ReportException extends Exception {          // checked: наследник Exception
    public ReportException(String message) {
        super(message);
    }

    public ReportException(String message, Throwable cause) {
        super(message, cause);                              // родитель запомнит причину
    }
}

public class Main {
    static int pageNumber(String text) throws ReportException {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new ReportException("Bad page number: " + text, e);    // e — причина
        }
    }

    public static void main(String[] args) {
        try {
            pageNumber("ten");
        } catch (ReportException e) {
            System.out.println(e.getMessage());
            System.out.println(e.getCause());
        }
    }
}
```

Вывод:

```
Bad page number: ten
java.lang.NumberFormatException: For input string: "ten"
```

Зачем передавать причину: без неё в логах останется только твоё сообщение, а настоящий источник — какая строка, какой файл, какой стек — потеряется. В выводе `printStackTrace()` причина печатается после строки `Caused by:`.

Обрати внимание: в этом примере метод **проверяет** одни ошибки сам (бросает `ReportException` без причины), а другие **оборачивает**. Свою проверку пишут до вызова, который может упасть, — и тогда у исключения просто нет причины.

#### Разбор чисел

`Integer.parseInt(text)` превращает строку в `int`:

| Вызов | Результат |
|---|---|
| `Integer.parseInt("8080")` | `8080` |
| `Integer.parseInt("-5")` | `-5` |
| `Integer.parseInt(" 42")` | `NumberFormatException` — пробелы не допускаются |
| `Integer.parseInt("4.2")` | `NumberFormatException` |
| `Integer.parseInt(null)` | `NumberFormatException` |

`NumberFormatException` — наследник `IllegalArgumentException`, unchecked.

#### Коротко

- Checked-исключение (наследник `Exception`, не `RuntimeException`) нужно объявить через `throws` или поймать.
- Свои бизнес-исключения делают unchecked.
- Оборачивая исключение, передавай исходное вторым аргументом конструктора — это причина (`getCause()`).
- `Integer.parseInt` бросает `NumberFormatException` на всё, что не является целым числом.

### Задание

Открой `ConfigParser.java` и найди два блока `// ШАГ 4`. Строки с `throw` можно удалить.

`parsePort` получает номер сетевого порта строкой из файла настроек и возвращает его числом. Пробелы по краям значения допустимы. На любое некорректное значение метод отвечает исключением `InvalidConfigException`:

- значение не задано. В сообщении должно быть слово `required`;
- значение не является числом. Исходная ошибка разбора должна сохраниться как причина;
- число вне допустимого диапазона портов: от 1 до 65535.

`portOrDefault` — «мягкая» версия: возвращает порт из строки, а если строка некорректна, значение по умолчанию. Этот метод исключений не бросает.

Что должно получиться:

| Код | Результат |
|---|---|
| `parsePort("8080")` | `8080` |
| `parsePort(" 443 ")` | `443` |
| `parsePort(null)` | `InvalidConfigException`, в сообщении `required` |
| `parsePort("http")` | `InvalidConfigException` с причиной `NumberFormatException` |
| `parsePort("0")`, `parsePort("70000")` | `InvalidConfigException` |
| `portOrDefault("9090", 8080)` | `9090` |
| `portOrDefault("oops", 8080)` | `8080` |

### Проверка

```bash
./gradlew :ch01-oop-core:test --tests "*ExceptionsTest.step04*"
```

---

## Шаг 5. Ресурсы нужно закрывать всегда (исправляем баг)

### Теория

#### Ресурсы и утечки

**Ресурс** — то, что программа берёт у системы и обязана вернуть: открытый файл, соединение с базой данных, сетевое соединение. Возвращают ресурс вызовом `close()`.

Незакрытые ресурсы копятся. У базы данных, например, ограниченный пул соединений; если каждый упавший запрос «забывает» вернуть соединение, через какое-то время новые запросы будут ждать вечно, и приложение встанет. Это называется **утечкой ресурсов**.

#### Почему `close()` в конце не работает

```java
Connection conn = open();
conn.execute(sql);       // если здесь вылетит исключение...
conn.close();            // ...до этой строки выполнение не дойдёт
```

Пока всё хорошо, код работает. Но исключение обрывает метод, и `close()` пропускается — ровно в тот момент, когда что-то пошло не так.

#### `finally`

Блок `finally` выполняется **всегда**: и после успешного `try`, и после исключения, и даже после `return`:

```java
Connection conn = open();
try {
    conn.execute(sql);
} finally {
    conn.close();        // выполнится в любом случае
}
```

Исключение из `try` при этом не теряется: после `finally` оно летит дальше. Это рабочий, но многословный способ, особенно когда ресурсов несколько.

#### try-with-resources

В Java 7 появилась конструкция, которая делает то же короче и надёжнее. Ресурс объявляется в скобках после `try` и закрывается **автоматически** при выходе из блока — как бы этот выход ни произошёл:

```java
public class Door implements AutoCloseable {
    private final String name;

    public Door(String name) {
        this.name = name;
        System.out.println(name + " opened");
    }

    public void walkThrough(boolean trip) {
        if (trip) {
            throw new IllegalStateException("tripped in " + name);
        }
        System.out.println("walked through " + name);
    }

    @Override
    public void close() {
        System.out.println(name + " closed");
    }
}

public class Main {
    public static void main(String[] args) {
        try (Door door = new Door("A")) {
            door.walkThrough(false);
        }

        try (Door door = new Door("B")) {
            door.walkThrough(true);
        } catch (IllegalStateException e) {
            System.out.println("caught: " + e.getMessage());
        }
    }
}
```

Вывод:

```
A opened
walked through A
A closed
B opened
B closed
caught: tripped in B
```

Посмотри на порядок для двери B: сначала ресурс закрылся (`B closed`), и только потом исключение дошло до `catch`. Исключение не пропало — оно просто пролетело через закрытие.

Детали:

- Работает с любым классом, реализующим интерфейс `AutoCloseable` (у него один метод `close()`). Все файлы, потоки и соединения JDK его реализуют.
- Несколько ресурсов — через точку с запятой: `try (A a = ...; B b = ...)`. Закрываются в обратном порядке.
- Если ресурс уже лежит в переменной (например, пришёл параметром), его можно указать просто по имени: `try (resource) { ... }` (Java 9+). Переменная должна быть `final` или не переприсваиваться.
- `catch` и `finally` после try-with-resources писать можно, но не обязательно.

В главе 05 (JDBC) эта конструкция будет в каждом методе: соединение, запрос, результат — всё закрывается так.

#### Коротко

- Ресурс (файл, соединение) обязательно закрывают; незакрытые копятся и роняют приложение.
- `close()` в конце метода пропускается при исключении.
- `finally` выполняется всегда; исключение после него летит дальше.
- `try (Resource r = ...) { }` закрывает ресурс автоматически. Нужен `AutoCloseable`.
- Уже существующий ресурс можно передать в `try (r)`.

### Задание

В этом шаге нужно исправить готовый код. Открой `ResourceReader.java`.

Метод `readAllLines` читает из ресурса все строки и закрывает его. Пока чтение проходит без ошибок, всё хорошо. Но если чтение падает с исключением, ресурс остаётся незакрытым. Исправь метод: ресурс должен закрываться в любом случае, а исключение чтения по-прежнему должно доходить до вызывающего кода.

Что должно получиться:

| Ситуация | Результат |
|---|---|
| ресурс со строками `a`, `b` | возвращён список `["a", "b"]`, ресурс закрыт |
| ресурс, который падает при чтении | наружу вышло исключение `Disk error`, ресурс **закрыт** |

### Проверка

```bash
./gradlew :ch01-oop-core:test --tests "*ExceptionsTest.step05*"
```

---

## Урок пройден

```bash
./gradlew :ch01-oop-core:test --tests "*ExceptionsTest"
```

Должно быть `passed 9 / 9`. Сравни свой код с [эталоном](../solutions/src/main/java/course/ch01/exceptions/) и отметь урок в [`PROGRESS.md`](../../../PROGRESS.md).

После этого глава 01 пройдена целиком. Проверь всё разом: `./gradlew :ch01-oop-core:test` должно показать `passed 41 / 41`.

## Что запомнить

| Тема | Правило |
|---|---|
| бизнес-ошибка | свой класс, наследник `RuntimeException`, с общим родителем |
| ожидаемая ситуация | явная проверка и подходящее исключение |
| `catch` | конкретный тип или общий родитель домена, не `Exception` |
| пустой `catch` | никогда |
| оборачивание | исходное исключение передаётся как причина |
| checked | `throws` в сигнатуре, вызывающий обязан обработать |
| ресурсы | только через try-with-resources |

## Почитать глубже (необязательно)

- Dev.java — Exceptions: https://dev.java/learn/exceptions/
- Oracle Tutorials — The try-with-resources Statement: https://docs.oracle.com/javase/tutorial/essential/exceptions/tryResourceClose.html
- Baeldung — Checked and Unchecked Exceptions: https://www.baeldung.com/java-checked-unchecked-exceptions
