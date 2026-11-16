# Урок 3. Равенство объектов, records, неизменяемость

`HashSet`, `HashMap`, `list.contains()`, Hibernate — все они спрашивают у объектов, равны ли те друг другу. Если ответ неправильный, получаются баги вида «объект лежит в множестве, но `contains` говорит false». В этом уроке 5 шагов: чинишь равенство в обычном классе и знакомишься с `record` — способом описать неизменяемые данные одной строкой.

## Как проходить урок

- Код пишется в файлах пакета [`objects/`](../exercises/src/main/java/course/ch01/objects/). В каждом шаге указано, какой файл открыть.
- Проверка шага: команда в конце шага или зелёная стрелка возле теста в [`ObjectsTest.java`](../exercises/src/test/java/course/ch01/objects/ObjectsTest.java).
- Задание говорит, **что** должно получиться. **Как** — решаешь ты. Эталон на крайний случай лежит в [`solutions/.../objects/`](../solutions/src/main/java/course/ch01/objects/).

## Как читать теорию

Теория каждого шага: что это → как пишется → полный пример с выводом → детали и частые ошибки → короткий итог. Примеры — про точки, пользователей и цвета, не про библиотеку. Примеры с `main` можно запускать в Scratch-файле IntelliJ (`File → New → Scratch File → Java`).

---

## Шаг 1. equals и hashCode (исправляем баг)

### Теория

#### Два вида равенства

У объектов бывает два разных вопроса «равны ли они?»:

| Вопрос | Как спросить | Пример |
|---|---|---|
| это один и тот же объект в памяти? | `a == b` | урок 1, шаг 4 |
| эти объекты означают одно и то же? | `a.equals(b)` | две записи об одном пользователе |

Метод `equals` есть у каждого объекта: он объявлен в классе `Object`, от которого неявно наследуются все классы Java. Стандартная реализация в `Object` делает то же, что `==`:

```java
public class Point {
    private final int x;
    private final int y;

    public Point(int x, int y) {
        this.x = x;
        this.y = y;
    }
}

public class Main {
    public static void main(String[] args) {
        Point a = new Point(1, 2);
        Point b = new Point(1, 2);

        System.out.println(a == b);
        System.out.println(a.equals(b));
        System.out.println(List.of(a).contains(b));
    }
}
```

Вывод:

```
false
false
false
```

В JS так же: `{x: 1} === {x: 1}` даёт `false`, и изменить это нельзя. А в Java класс может **сам определить**, что значит «равны», — переопределив `equals`.

#### Как переопределить `equals`

```java
@Override
public boolean equals(Object o) {                      // параметр — именно Object
    if (this == o) return true;                        // тот же самый объект
    if (!(o instanceof Point other)) return false;     // null или другой тип
    return x == other.x && y == other.y;               // сравниваем значимые поля
}
```

Разберём по строкам:

1. **Сигнатура** — ровно `public boolean equals(Object o)`. Параметр типа `Object`, потому что сравнить можно с чем угодно.
2. **`this == o`** — быстрый выход, если это вообще один объект.
3. **`o instanceof Point other`** — проверяет, что `o` — это `Point` (для `null` проверка даёт `false`), и сразу заводит переменную `other` типа `Point`. Без такой проверки нельзя обратиться к `other.x`.
4. **Сравнение полей.** Числа — через `==`, объекты (строки и т. п.) — через `equals` или `Objects.equals(a, b)`, который не падает на `null`.

Какие поля сравнивать — решает смысл класса. Для точки важны обе координаты. Для пользователя с постоянным идентификатором часто важен только идентификатор: если человек сменил имя, это всё ещё тот же человек.

#### Ловушка: перегрузка вместо переопределения

```java
public boolean equals(Point other) {       // параметр Point, а не Object!
    return other != null && x == other.x && y == other.y;
}
```

Выглядит правильно и даже работает, если вызвать `a.equals(b)` с переменными типа `Point`. Но это **другой** метод с тем же именем — перегрузка, а не переопределение. Коллекции (`List.contains`, `HashSet`, `HashMap`) вызывают `equals(Object)`, а он по-прежнему унаследован от `Object` и сравнивает ссылки.

Защита — `@Override`. С ним такой код не скомпилируется: `method does not override or implement a method from a supertype`.

#### `hashCode`: вторая половина равенства

У каждого объекта есть ещё метод `int hashCode()` — число, вычисленное по содержимому объекта. Его используют хеш-коллекции: `HashSet` и `HashMap`.

Как `HashSet` ищет элемент:

1. вычисляет `hashCode()` искомого объекта и по нему выбирает «корзину»;
2. только внутри этой корзины сравнивает элементы через `equals`.

Если у двух равных объектов разные `hashCode`, они окажутся в разных корзинах, и до `equals` дело не дойдёт. Отсюда **контракт**:

> Если `a.equals(b)`, то `a.hashCode() == b.hashCode()`.
> (Обратное не требуется: у разных объектов hashCode иногда совпадает — это нормально.)

Стандартный `hashCode` из `Object` зависит от адреса в памяти. Поэтому правило:

**Переопределил `equals` — переопредели `hashCode` по тем же полям.**

Проще всего через `Objects.hash`, который принимает любое число значений:

```java
@Override
public int hashCode() {
    return Objects.hash(x, y);
}
```

Посмотри, что бывает, если забыть `hashCode`:

```java
public class Main {
    public static void main(String[] args) {
        // Point с правильным equals, но БЕЗ hashCode
        Set<Point> set = new HashSet<>();
        set.add(new Point(1, 2));
        set.add(new Point(1, 2));

        System.out.println(List.of(new Point(1, 2)).contains(new Point(1, 2)));
        System.out.println(set.size());
        System.out.println(set.contains(new Point(1, 2)));
    }
}
```

Вывод:

```
true
2
false
```

`List.contains` пользуется только `equals` — и работает. А `HashSet` хранит «дубликаты» и не находит элемент. С добавленным `hashCode` вывод станет `true`, `1`, `true`.

В `HashMap` то же самое для ключей: положил значение по ключу `new Point(1, 2)`, а достать по другому, но равному `new Point(1, 2)` не можешь.

#### Генерация кода

IntelliJ умеет генерировать оба метода: `Alt+Insert` (на Mac `Cmd+N`) → `equals() and hashCode()` → отметить поля. Сгенерированный код выглядит почти так, как выше. Но понимать, что в нём происходит, всё равно нужно: выбор полей — твоё решение.

#### Коротко

- `==` — тот же объект; `equals` — «означают одно и то же». По умолчанию `equals` работает как `==`.
- Сигнатура: `public boolean equals(Object o)` с `@Override`. Параметр другого типа — это перегрузка, коллекции её не увидят.
- Внутри: `this == o`, проверка типа через `instanceof`, сравнение значимых полей.
- `hashCode` переопределяется вместе с `equals`, по тем же полям: `Objects.hash(...)`.
- Без `hashCode` ломаются `HashSet` и `HashMap`, а `List` продолжает работать — поэтому баг легко пропустить.

### Задание

В этом шаге нужно исправить готовый код. Открой `Member.java`.

Класс описывает читателя библиотеки. Два объекта `Member` должны считаться одним и тем же читателем, если у них совпадает `id`. Имя и e-mail на равенство не влияют: человек может их сменить.

Сейчас это не работает: множество хранит дубликаты читателя, а поиск в списке и в словаре его не находит. Запусти проверку шага, посмотри на красные тесты и исправь класс.

Что должно получиться:

| Код | Результат |
|---|---|
| `List.of(new Member(1, "Ann", ...)).contains(new Member(1, "Ann B.", ...))` | `true` |
| в `HashSet` добавили читателей с id 1, 1 и 2 | в множестве 2 элемента |
| в `HashMap` положили по ключу `new Member(7, ...)`, достали по другому `new Member(7, ...)` | значение найдено |

### Проверка

```bash
./gradlew :ch01-oop-core:test --tests "*ObjectsTest.step01*"
```

---

## Шаг 2. toString

### Теория

#### Что такое `toString`

Ещё один метод, который есть у каждого объекта, — `String toString()`. Он возвращает текстовое представление объекта. Java вызывает его сама, когда объект нужно превратить в строку:

- `System.out.println(obj)`;
- склейка со строкой: `"Got " + obj`;
- логирование: `log.info("Saved {}", obj)`;
- отладчик IntelliJ показывает объект через `toString`.

Стандартная реализация из `Object` печатает имя класса и шестнадцатеричный хеш — для человека бесполезно:

```java
System.out.println(new Point(1, 2));      // Point@1b6d3586
```

#### Как переопределить

```java
public class Point {
    private final int x;
    private final int y;

    // конструктор, equals, hashCode...

    @Override
    public String toString() {
        return "Point{x=" + x + ", y=" + y + "}";
    }
}

public class Main {
    public static void main(String[] args) {
        Point p = new Point(1, 2);
        System.out.println(p);
        System.out.println("Moved to " + p);
        System.out.println(List.of(p, new Point(3, 4)));
    }
}
```

Вывод:

```
Point{x=1, y=2}
Moved to Point{x=1, y=2}
[Point{x=1, y=2}, Point{x=3, y=4}]
```

Список при печати вызывает `toString` у каждого элемента.

Строки внутри `toString` принято брать в одинарные кавычки, чтобы были видны пробелы и пустые значения: `"User{name='" + name + "'}"` даст `User{name='Ann'}`, а для пустого имени — `User{name=''}`.

Если склеек много, удобнее `String.format` или `formatted` (как шаблонные строки в JS):

```java
"Point{x=%d, y=%d}".formatted(x, y)      // %d — целое число, %s — что угодно через toString
```

#### Что НЕ класть в `toString`

`toString` попадает в логи, а логи читают многие люди и системы: разработчики, сервисы сбора логов, поддержка. Поэтому в него **не включают персональные и секретные данные**: e-mail, телефон, паспорт, пароль, токен, номер карты.

```java
// Плохо: пароль и почта уедут в логи при первом же log.info("{}", user)
return "User{id=" + id + ", email=" + email + ", password=" + password + "}";

// Хорошо: достаточно, чтобы понять, о ком речь
return "User{id=" + id + ", name='" + name + "'}";
```

Утечка персональных данных через логи — реальная и частая проблема в проектах. Сгенерированный IntelliJ `toString` включает все поля, поэтому список полей проверяй руками.

#### Коротко

- `toString` вызывается при печати, склейке со строкой, логировании.
- Стандартный вывод `Point@1b6d3586` бесполезен — переопределяй с `@Override`.
- Строки внутри — в одинарных кавычках.
- Никаких персональных и секретных данных: `toString` уходит в логи.

### Задание

Продолжаем в `Member.java`. Добавь читателю текстовое представление для логов.

Строка должна содержать идентификатор и имя в таком формате: `Member{id=1, name='Ann'}`. E-mail в ней быть не должно.

Что должно получиться:

| Код | Результат |
|---|---|
| `new Member(1, "Ann", "ann@mail.com").toString()` | `"Member{id=1, name='Ann'}"` |

### Проверка

```bash
./gradlew :ch01-oop-core:test --tests "*ObjectsTest.step02*"
```

---

## Шаг 3. record и компактный конструктор

### Теория

#### Класс-«данные» и его цена

Чтобы правильно описать простую точку, понадобились: два `private final` поля, конструктор, два геттера, `equals`, `hashCode`, `toString` — около 30 строк. Таких классов в бэкенде много: DTO запросов и ответов, ключи, значения вроде «деньги» или «e-mail».

С Java 16 для этого есть **record** — класс, который описывает неизменяемые данные одной строкой:

```java
public record Point(int x, int y) {}
```

В скобках после имени — **компоненты** записи. Из них Java генерирует:

| Что | Как выглядит |
|---|---|
| поля | `private final int x;` `private final int y;` |
| конструктор | `new Point(1, 2)` — параметры в порядке компонентов |
| методы чтения | `x()`, `y()` — без приставки `get` |
| `equals` и `hashCode` | по всем компонентам |
| `toString` | `Point[x=1, y=2]` |

```java
public class Main {
    public static void main(String[] args) {
        Point a = new Point(1, 2);
        Point b = new Point(1, 2);

        System.out.println(a);
        System.out.println(a.x());
        System.out.println(a.equals(b));
        System.out.println(new HashSet<>(List.of(a, b)).size());
    }
}
```

Вывод:

```
Point[x=1, y=2]
1
true
1
```

Ближайший аналог в TS — `type Point = Readonly<{ x: number; y: number }>`, только с честным сравнением по значению.

Что record **не умеет**:

- менять поля: сеттеров нет, поля `final`;
- наследовать другой класс (но реализовывать интерфейсы может);
- иметь дополнительные поля экземпляра сверх компонентов.

Поэтому record — для **данных**: DTO, value-объекты, ключи словарей. Для объектов с изменяемым состоянием (счёт из урока 1) и для JPA-сущностей (глава 08) нужны обычные классы.

#### Свои методы в record

Record — обычный класс, в него можно добавлять методы. Внутри доступны компоненты как поля:

```java
public record Point(int x, int y) {
    public int distanceToOrigin() {
        return Math.abs(x) + Math.abs(y);
    }
}

new Point(3, -4).distanceToOrigin()     // 7
```

Можно добавлять и `static`-методы, и `static`-константы — например, фабрики: `public static Point origin() { return new Point(0, 0); }`.

#### Компактный конструктор: проверка и нормализация

Сгенерированный конструктор просто сохраняет параметры. Если нужно их проверить, пишут **компактный конструктор** — без списка параметров:

```java
public record Username(String value) {

    public Username {                                    // нет скобок с параметрами
        Objects.requireNonNull(value, "value");
        value = value.strip().toLowerCase();             // параметр можно переприсвоить
        if (value.length() < 3) {
            throw new IllegalArgumentException("Username too short: " + value);
        }
    }                                                    // в поле попадёт итоговое value

    public char firstLetter() {
        return value.charAt(0);
    }
}

public class Main {
    public static void main(String[] args) {
        Username u = new Username("  AnnaK ");
        System.out.println(u.value());
        System.out.println(u.equals(new Username("annak")));
        System.out.println(u.firstLetter());
        new Username("ab");
    }
}
```

Вывод:

```
annak
true
a
Exception in thread "main" java.lang.IllegalArgumentException: Username too short: ab
```

Как это устроено: компактный конструктор выполняется **до** записи в поля. Внутри него `value` — это параметр. Его можно проверить и переприсвоить, а после последней строки Java сама запишет итоговое значение в поле. Писать `this.value = ...` в компактном конструкторе нельзя.

Обрати внимание на результат: `"  AnnaK "` и `"annak"` дали равные объекты — сравнение идёт уже по нормализованному значению.

#### Value-объекты

Маленькие неизменяемые типы вроде `Username`, `Email`, `Money` называют **value-объектами**. Их сила в гарантии: если в программе есть объект `Username`, он **уже** проверен и приведён к единому виду. Метод, принимающий `Username` вместо `String`, не должен ничего проверять, а перепутать имя пользователя с паролем компилятор не даст.

#### Строки и регулярные выражения

Для нормализации и проверки строк пригодятся методы, принимающие **регулярное выражение** — шаблон текста, как `/.../` в JS. В Java шаблон пишется обычной строкой, а обратный слэш удваивается: `\\d` в коде означает `\d` в шаблоне.

| Шаблон | Что означает |
|---|---|
| `\\d` | одна цифра |
| `\\s` | пробельный символ (пробел, табуляция) |
| `[-\\s]` | один символ: дефис или пробельный |
| `\\d{5}` | ровно пять цифр подряд |
| `[A-Z]+` | одна или больше заглавных латинских букв |

| Вызов | Результат | Что делает |
|---|---|---|
| `"a-b c".replaceAll("[-\\s]", "")` | `"abc"` | заменяет все совпадения |
| `"12345".matches("\\d{5}")` | `true` | вся строка целиком соответствует шаблону? |
| `"12a45".matches("\\d{5}")` | `false` | |
| `"ABCDEF".substring(0, 3)` | `"ABC"` | символы с 0-го по 3-й, не включая 3-й |
| `"Abc".toLowerCase()` | `"abc"` | |

Важно: `matches` проверяет строку **целиком**, а не ищет совпадение внутри — в отличие от `regex.test()` в JS.

#### Коротко

- `record Name(Type a, Type b) {}` — неизменяемые данные: поля, конструктор, методы `a()`, `b()`, `equals`, `hashCode`, `toString`.
- В record можно добавлять методы и `static`-фабрики, но не изменяемые поля.
- Компактный конструктор `public Name { ... }` проверяет и нормализует параметры до записи в поля.
- Value-объект гарантирует корректность значения одним своим существованием.
- `replaceAll`, `matches` работают с регулярными выражениями; `matches` проверяет всю строку.

### Задание

Открой `Isbn.java` и найди `// ШАГ 3`. Строки с `throw` можно удалить.

ISBN — международный номер книги из 13 цифр. Его пишут по-разному: слитно, через дефисы, через пробелы. Сделай value-объект, который принимает любой из этих вариантов и хранит номер в едином виде: только цифры.

- Два ISBN, записанные по-разному, но с одинаковыми цифрами, должны быть равны.
- Если после удаления дефисов и пробелов осталось не ровно 13 цифр, это не ISBN: такой объект создать нельзя, `IllegalArgumentException`.
- Значение обязательно: для `null` — `NullPointerException`.
- Метод `prefix` возвращает первые три цифры номера (у книг это `978` или `979`).

Что должно получиться:

| Код | Результат |
|---|---|
| `new Isbn("978-0-13-235088-4").value()` | `"9780132350884"` |
| `new Isbn("978-0-13-235088-4").equals(new Isbn("9780132350884"))` | `true` |
| `new Isbn("979 1 234 56789 0").prefix()` | `"979"` |
| `new Isbn("123")`, `new Isbn("978-0-13-23508X-4")` | `IllegalArgumentException` |
| `new Isbn(null)` | `NullPointerException` |

### Проверка

```bash
./gradlew :ch01-oop-core:test --tests "*ObjectsTest.step03*"
```

---

## Шаг 4. Неизменяемый объект с операциями

### Теория

#### Операции над неизменяемым объектом

Record нельзя изменить. Как тогда «сдвинуть точку»? Метод не меняет текущий объект, а **возвращает новый**:

```java
public record Point(int x, int y) {
    public Point moveRight(int dx) {
        return new Point(x + dx, y);
    }

    public Point plus(Point other) {
        return new Point(x + other.x, y + other.y);
    }
}

public class Main {
    public static void main(String[] args) {
        Point a = new Point(1, 1);
        Point b = a.moveRight(5);
        Point c = a.plus(b);

        System.out.println(a);
        System.out.println(b);
        System.out.println(c);
    }
}
```

Вывод:

```
Point[x=1, y=1]
Point[x=6, y=1]
Point[x=7, y=2]
```

`a` остался прежним. Так устроены `String`, `LocalDate`, `BigDecimal`: `"abc".toUpperCase()` не меняет строку, а возвращает новую. В React это привычно: состояние не мутируют, а создают новое — `setState({...state, x: 5})`.

Почему это удобно: неизменяемый объект можно отдать куда угодно — в другой метод, в другой поток, в кеш — и никто не испортит его по дороге. Утечек состояния из урока 1 с ним не бывает в принципе.

#### Проверка совместимости в операции

Операция может иметь смысл не для любых аргументов. Например, складывать расстояния в разных единицах нельзя:

```java
public record Distance(long value, String unit) {
    public Distance plus(Distance other) {
        if (!unit.equals(other.unit)) {
            throw new IllegalArgumentException("Cannot add " + unit + " and " + other.unit);
        }
        return new Distance(value + other.value, unit);
    }
}
```

Строки сравниваются через `equals`, не через `==` (глава 00).

#### Переопределение сгенерированных методов

Любой сгенерированный метод record можно заменить своим — например, `toString`, если формат `Distance[value=5, unit=km]` не подходит для показа:

```java
@Override
public String toString() {
    return value + " " + unit;      // "5 km"
}
```

`equals` и `hashCode` при этом остаются сгенерированными — переопределять их в record обычно незачем.

#### Деньги: целые копейки и форматирование

Денежные суммы хранят в **целых** минимальных единицах (копейках, центах) типа `long`, а не в `double`: `0.1 + 0.2` в `double` даёт `0.30000000000000004`, и копейки начинают «теряться».

Чтобы показать сумму в копейках как рубли с копейками, удобен `BigDecimal` — точное десятичное число:

```java
BigDecimal.valueOf(1999, 2)                       // 19.99 — число 1999 со сдвигом запятой на 2 знака
BigDecimal.valueOf(1999, 2).toPlainString()       // "19.99"
BigDecimal.valueOf(5, 2).toPlainString()          // "0.05"
BigDecimal.valueOf(-50, 2).toPlainString()        // "-0.50"
```

Второй аргумент `valueOf(число, scale)` — сколько цифр считать дробной частью. Поэтому нули дополняются сами: 5 копеек — это `0.05`, а не `0.5`.

Класс лежит в пакете `java.math`, в начале файла нужен `import java.math.BigDecimal;`. IntelliJ добавит его сам: поставь курсор на подчёркнутое имя класса и нажми `Alt+Enter`.

Длина строки — `s.length()`, перевод в верхний регистр — `s.toUpperCase()`.

#### Коротко

- Операция над неизменяемым объектом возвращает **новый** объект, исходный не меняется.
- Если операция возможна не для любых аргументов, проверь это и брось `IllegalArgumentException`.
- В record можно переопределить сгенерированный `toString`.
- Деньги — в целых копейках (`long`); для показа удобен `BigDecimal.valueOf(cents, 2)`.

### Задание

Открой `Money.java` и найди `// ШАГ 4`. Строки с `throw` можно удалить (их четыре).

Сделай value-объект «деньги»: сумма в копейках и трёхбуквенный код валюты.

- **Создание.** Валюта обязательна (`null` → `NullPointerException`) и хранится в верхнем регистре, как бы её ни передали. Код валюты всегда из трёх символов, иначе `IllegalArgumentException`. Отрицательная сумма допустима: это долг.
- **`plus`** складывает две суммы. Складывать можно только деньги в одной валюте, иначе `IllegalArgumentException`.
- **`times`** умножает сумму на количество (цена × число товаров).
- **`toString`** показывает деньги в привычном виде: рубли, точка, копейки двумя цифрами, пробел, валюта.

Исходные объекты при операциях не меняются.

Что должно получиться:

| Код | Результат |
|---|---|
| `new Money(1234, "rub").currency()` | `"RUB"` |
| `new Money(1234, "rub").equals(Money.rub(1234))` | `true` |
| `Money.rub(1234).toString()` | `"12.34 RUB"` |
| `new Money(-50, "USD").toString()` | `"-0.50 USD"` |
| `Money.rub(250).times(3)` | `Money.rub(750)` |
| `Money.rub(250).plus(Money.rub(50))` | `Money.rub(300)` |
| `Money.rub(250).plus(new Money(1, "USD"))` | `IllegalArgumentException` |
| `new Money(1, "RU")` | `IllegalArgumentException` |

### Проверка

```bash
./gradlew :ch01-oop-core:test --tests "*ObjectsTest.step04*"
```

---

## Шаг 5. Record и изменяемые поля (исправляем баг)

### Теория

#### Неизменяемость record — поверхностная

Поля record — `final`. Но вспомни урок 1: `final` защищает **ссылку**, а не содержимое объекта, на который она указывает. Если компонент record — изменяемый список, record «неизменяем» только на словах:

```java
public record Team(String name, List<String> members) {}

public class Main {
    public static void main(String[] args) {
        List<String> list = new ArrayList<>(List.of("Ann"));
        Team team = new Team("core", list);

        list.add("Intruder");                 // путь 1: через исходный список
        team.members().add("Another");        // путь 2: через метод чтения

        System.out.println(team);
    }
}
```

Вывод:

```
Team[name=core, members=[Ann, Intruder, Another]]
```

Record сохранил **тот самый** список, который ему передали, и тот же список отдаёт наружу. Это утечка состояния из урока 1 (шаг 5), только с двух сторон сразу:

- **на входе** — у вызывающего осталась ссылка на список, который стал полем;
- **на выходе** — метод чтения отдаёт ссылку на поле.

Хуже того, `equals` и `hashCode` такого record зависят от списка. Если положить `team` ключом в `HashMap`, а потом изменить список, ключ «потеряется»: hashCode стал другим, корзина другая.

#### Защитная копия в компактном конструкторе

Решение — сохранить в поле не чужой список, а **свою неизменяемую копию**. Тогда закрываются оба пути сразу: исходный список больше не связан с record, а копию изменить нельзя ни через какой метод.

Место для этого — компактный конструктор из шага 3, ведь в нём можно переприсвоить параметр:

```java
public record Roles(Set<String> values) {
    public Roles {
        values = Set.copyOf(values);      // вместо чужого множества — своя неизменяемая копия
    }
}

public class Main {
    public static void main(String[] args) {
        Set<String> source = new HashSet<>(Set.of("reader"));
        Roles roles = new Roles(source);

        source.add("admin");
        System.out.println(roles.values());

        roles.values().add("admin");
    }
}
```

Вывод:

```
[reader]
Exception in thread "main" java.lang.UnsupportedOperationException
```

Детали `List.copyOf` / `Set.copyOf`:

- возвращает неизменяемый список: `add`, `remove`, `clear` бросают `UnsupportedOperationException`;
- бросает `NullPointerException`, если сам список или любой его элемент `null` — заодно это проверка входа;
- если передать ему список, который уже неизменяемый (результат `List.of` или другого `copyOf`), копирование не происходит — это дёшево.

Есть такие методы для всех основных коллекций: `List.copyOf`, `Set.copyOf`, `Map.copyOf`.

#### Коротко

- `final` в record защищает ссылку, а не содержимое. Изменяемый компонент — дыра в неизменяемости.
- Утечка возможна и через исходный объект, и через метод чтения.
- Лечится защитной неизменяемой копией в компактном конструкторе.
- Изменяемые компоненты в record портят и `equals`/`hashCode`.

### Задание

В этом шаге нужно исправить готовый код. Открой `Order.java`.

Заказ состоит из идентификатора и списка товаров. После создания заказ не должен меняться. Сейчас его можно изменить двумя способами: через список, который передали при создании, и через список, который возвращает `items()`. Исправь record так, чтобы оба способа перестали работать.

Что должно получиться:

| Код | Результат |
|---|---|
| создали заказ из списка `["book"]`, потом добавили в **исходный** список `"hacked"` | `order.items()` по-прежнему `["book"]` |
| `order.items().add("x")` | `UnsupportedOperationException` |

### Проверка

```bash
./gradlew :ch01-oop-core:test --tests "*ObjectsTest.step05*"
```

---

## Урок пройден

```bash
./gradlew :ch01-oop-core:test --tests "*ObjectsTest"
```

Должно быть `passed 8 / 8`. Сравни свой код с [эталоном](../solutions/src/main/java/course/ch01/objects/) и отметь урок в [`PROGRESS.md`](../../../PROGRESS.md).

## Что запомнить

| Тема | Правило |
|---|---|
| `equals` | параметр типа `Object`, всегда с `@Override` |
| `hashCode` | переопределяется вместе с `equals`, по тем же полям |
| `toString` | для логов, без персональных данных |
| `record` | неизменяемые данные: DTO, value-объекты, ключи словарей |
| обычный класс | изменяемое состояние, сервисы, JPA-сущности |
| компактный конструктор | проверка и нормализация данных record |
| список в record | защитная копия `List.copyOf` |

## Почитать глубже (необязательно)

- Dev.java — Records: https://dev.java/learn/records/
- Baeldung — equals() and hashCode() Contracts: https://www.baeldung.com/java-equals-hashcode-contracts
- Baeldung — Java Records: https://www.baeldung.com/java-record-keyword
