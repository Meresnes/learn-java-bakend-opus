# Урок 4. enum, sealed-типы и pattern matching

Статусы заказа, роли пользователей, типы документов — в бэкенде это всегда `enum`. А `sealed`-типы вместе со `switch` дают аналог discriminated unions из TypeScript. В этом уроке 6 шагов на примере выдачи книг в библиотеке.

## Как проходить урок

- Код пишется в файлах пакета [`enums/`](../exercises/src/main/java/course/ch01/enums/). В каждом шаге указано, какой файл открыть.
- Проверка шага: команда в конце шага или зелёная стрелка возле теста в [`EnumsTest.java`](../exercises/src/test/java/course/ch01/enums/EnumsTest.java).
- Задание говорит, **что** должно получиться. **Как** — решаешь ты. Эталон на крайний случай лежит в [`solutions/.../enums/`](../solutions/src/main/java/course/ch01/enums/).

## Как читать теорию

Теория каждого шага: что это → как пишется → полный пример с выводом → детали и частые ошибки → короткий итог. Примеры — про светофоры, тарифы и фигуры, не про библиотеку. Примеры с `main` можно запускать в Scratch-файле IntelliJ (`File → New → Scratch File → Java`).

---

## Шаг 1. enum и switch по нему

### Теория

#### Что такое enum

`enum` (перечисление) — тип с **фиксированным набором значений**. Дни недели, статусы заказа, роли пользователей — всё, где вариантов конечное число и они известны заранее.

```java
public enum Light {
    RED, YELLOW, GREEN
}
```

Значения пишут ЗАГЛАВНЫМИ_БУКВАМИ (это константы), через запятую. Обращение — через имя типа:

```java
public class Main {
    public static void main(String[] args) {
        Light light = Light.RED;

        System.out.println(light);
        System.out.println(light == Light.RED);
        System.out.println(light == Light.GREEN);
    }
}
```

Вывод:

```
RED
true
false
```

В TS для этого пишут объединение строк: `type Light = "RED" | "YELLOW" | "GREEN"`. Разница: в Java `Light` — настоящий тип, и вместо него нельзя передать строку `"RED"` или опечатку `"REDD"` — компилятор не пропустит.

Каждое значение enum существует в программе **в единственном экземпляре**. Поэтому enum, в отличие от других объектов, сравнивают через `==` — это и быстро, и безопасно (не падает на `null`).

#### `switch` по enum

Чтобы выбрать действие в зависимости от значения, используют `switch`. В современной Java (14+) это **выражение**: оно возвращает значение, а ветки записываются через стрелку `->`:

```java
String action = switch (light) {
    case RED -> "stop";
    case YELLOW -> "wait";
    case GREEN -> "go";
};                                  // точка с запятой: это конец выражения
```

Детали записи:

- В `case` пишут имя значения **без** `Light.`.
- Несколько значений в одной ветке — через запятую: `case RED, YELLOW -> "stop";`.
- Ветка с несколькими строками кода оформляется блоком, а значение возвращается через `yield`:

```java
case GREEN -> {
    System.out.println("go!");
    yield "go";
}
```

- Ветки со стрелкой не «проваливаются» в следующую — `break` не нужен (в отличие от старого `switch` с двоеточиями, как в JS).

#### Почему без `default`

Если `switch` по enum возвращает значение, компилятор проверяет, что перечислены **все** значения. Забыл одно — ошибка компиляции: `the switch expression does not cover all possible input values`.

Это полезная защита. Допустим, позже добавят `FLASHING_YELLOW`. Каждый такой `switch` в программе перестанет компилироваться, и ты увидишь все места, где новое значение нужно обработать. Если же написать `default -> ...`, компилятор будет молчать, и новое значение тихо уйдёт в `default` — возможно, совсем не туда.

Правило: в `switch` по enum **не пиши `default`**, перечисляй значения явно.

#### Методы внутри enum

Enum — полноценный класс. В него можно добавлять методы, и они есть у каждого значения. Внутри метода `this` — текущее значение:

```java
public enum Light {
    RED, YELLOW, GREEN;                     // после списка значений — точка с запятой

    public boolean canGo() {
        return this == GREEN;
    }

    public Light next() {
        return switch (this) {
            case RED -> GREEN;
            case GREEN -> YELLOW;
            case YELLOW -> RED;
        };
    }
}

public class Main {
    public static void main(String[] args) {
        Light light = Light.RED;
        for (int i = 0; i < 4; i++) {
            System.out.println(light + " canGo=" + light.canGo());
            light = light.next();
        }
    }
}
```

Вывод:

```
RED canGo=false
GREEN canGo=true
YELLOW canGo=false
RED canGo=false
```

Если в enum есть что-то кроме списка значений, после последнего значения **обязательна точка с запятой**.

Метод может принимать другое значение того же enum параметром и решать что-то в зависимости от пары «текущее + переданное». Внутри такого метода удобно вкладывать `switch (this)` и проверку параметра, а набор значений сравнивать через `==` и `||`.

#### Коротко

- `enum` — фиксированный набор значений; сравнение через `==`.
- `switch (x) { case A -> ...; case B, C -> ...; }` — выражение, возвращает значение.
- В `switch` по enum не пиши `default`: компилятор сам проверит, что учтены все значения.
- В enum можно добавлять методы; `this` — текущее значение. После списка значений — `;`.

### Задание

Открой `LoanStatus.java` и найди два блока `// ШАГ 1`. Строки с `throw` можно удалить.

`LoanStatus` — статус выдачи книги. Схема разрешённых переходов нарисована в комментарии в начале файла:

- выданная книга (`ACTIVE`) может стать просроченной (`OVERDUE`), возвращённой (`RETURNED`) или утерянной (`LOST`);
- просроченная может быть возвращена или утеряна;
- `RETURNED` и `LOST` — конечные статусы, из них переходов нет.

Напиши два метода:

- `isFinal` отвечает, конечный ли это статус;
- `canTransitionTo` отвечает, разрешён ли переход из текущего статуса в переданный. Переход «в самого себя» не разрешён.

Что должно получиться:

| Код | Результат |
|---|---|
| `RETURNED.isFinal()`, `LOST.isFinal()` | `true` |
| `ACTIVE.isFinal()`, `OVERDUE.isFinal()` | `false` |
| `ACTIVE.canTransitionTo(OVERDUE)` | `true` |
| `OVERDUE.canTransitionTo(RETURNED)` | `true` |
| `OVERDUE.canTransitionTo(ACTIVE)` | `false` |
| `ACTIVE.canTransitionTo(ACTIVE)` | `false` |
| `RETURNED.canTransitionTo(...)` для любого статуса | `false` |

### Проверка

```bash
./gradlew :ch01-oop-core:test --tests "*EnumsTest.step01*"
```

---

## Шаг 2. enum с полями

### Теория

#### Данные у каждого значения

Часто у каждого значения enum есть свои параметры: у тарифа — цена и лимиты, у HTTP-статуса — числовой код. Их можно разбросать по коду в виде `if (plan == PRO) limit = 10`, но тогда при новом тарифе придётся искать и править все такие места.

Лучше хранить данные **в самом enum**: объявить поля и конструктор, а значения передать в скобках прямо в списке:

```java
public enum Plan {
    FREE(1, 0),                              // вызов конструктора Plan(1, 0)
    PRO(10, 990),
    TEAM(50, 4990);                          // ; — обязательно

    private final int maxProjects;
    private final int priceRub;

    Plan(int maxProjects, int priceRub) {    // конструктор enum
        this.maxProjects = maxProjects;
        this.priceRub = priceRub;
    }

    public int maxProjects() {
        return maxProjects;
    }

    public int priceRub() {
        return priceRub;
    }

    public boolean allows(int projects) {
        return projects <= maxProjects;
    }
}

public class Main {
    public static void main(String[] args) {
        System.out.println(Plan.PRO.maxProjects());
        System.out.println(Plan.FREE.allows(3));
        System.out.println(Plan.TEAM.priceRub());
    }
}
```

Вывод:

```
10
false
4990
```

Особенности конструктора enum:

- он всегда приватный: `new Plan(...)` снаружи не напишешь, все значения перечислены в списке;
- модификатор `private` можно не писать — он подразумевается.

Теперь новый тариф — это одна строка в списке, а все параметры видны в одном месте.

#### Целочисленная арифметика и проценты

Задачи с процентами на целых числах — источник незаметных ошибок. Главное правило: **деление целых отбрасывает дробную часть** (округляет к нулю).

```java
public class Main {
    public static void main(String[] args) {
        long price = 999;
        int percent = 20;

        System.out.println(7 / 2);
        System.out.println(price * percent / 100);          // сначала умножение
        System.out.println(price / 100 * percent);          // сначала деление — неверно
        System.out.println(price * (100 - percent) / 100);
    }
}
```

Вывод:

```
3
199
180
799
```

Строки 2 и 3 различаются только порядком действий, а результат — на 19 копеек. `999 / 100` даёт `9`, и 99 копеек пропадают ещё до умножения. Правило: **сначала умножай, потом дели**.

Для положительных чисел отбрасывание дробной части — то же, что округление вниз: `799.2` → `799`.

Ещё одна ловушка: если все операнды — `int`, результат тоже `int`, и большое произведение может переполниться. Когда в выражении есть `long` (как `price` выше), всё считается в `long`.

#### Коротко

- У значений enum могут быть поля: значения передаются в скобках в списке, принимает их конструктор enum.
- Конструктор enum приватный; новые значения — только в списке.
- Деление целых отбрасывает дробную часть. Проценты: сначала умножение, потом деление.

### Задание

Открой `MembershipLevel.java` и найди `// ШАГ 2`. Строку с `throw` можно удалить.

`MembershipLevel` — уровень членства читателя. У каждого уровня уже заданы лимит книг и скидка в процентах (поле `discountPercent`): у `BASIC` скидки нет, у `STUDENT` 50%, у `PREMIUM` 20%.

Метод `applyDiscount` получает цену в копейках и возвращает цену со скидкой этого уровня. Если результат получается с долями копейки, он округляется вниз.

Что должно получиться:

| Код | Результат |
|---|---|
| `BASIC.applyDiscount(1000)` | `1000` |
| `STUDENT.applyDiscount(1000)` | `500` |
| `PREMIUM.applyDiscount(999)` | `799` (799,2 округлили вниз) |

### Проверка

```bash
./gradlew :ch01-oop-core:test --tests "*EnumsTest.step02*"
```

---

## Шаг 3. enum из строки

### Теория

#### Встроенные методы enum

У каждого enum автоматически есть несколько методов:

```java
public class Main {
    public static void main(String[] args) {
        System.out.println(Plan.PRO.name());
        System.out.println(Plan.valueOf("TEAM"));
        System.out.println(Plan.values().length);
        for (Plan p : Plan.values()) {
            System.out.print(p + " ");
        }
        System.out.println();
        System.out.println(Plan.PRO.ordinal());
        System.out.println(Plan.valueOf("pro"));
    }
}
```

Вывод:

```
PRO
TEAM
3
FREE PRO TEAM 
1
Exception in thread "main" java.lang.IllegalArgumentException: No enum constant Plan.pro
```

| Метод | Что делает |
|---|---|
| `value.name()` | имя значения строкой: `"PRO"` |
| `Plan.valueOf("PRO")` | значение по имени; имя должно совпасть **точно**, иначе `IllegalArgumentException` |
| `Plan.values()` | массив всех значений в порядке объявления |
| `value.ordinal()` | порядковый номер с нуля |

`ordinal()` почти никогда не используют: если вставить новое значение в середину списка, номера всех следующих сдвинутся. Особенно опасно хранить его в базе данных — сохраняй `name()`.

`valueOf` с `null` бросает `NullPointerException`.

#### Разбор внешних данных

Значения enum приходят из внешнего мира строкой: из JSON, из параметра URL, из файла. А там пишут как угодно: `"pro"`, `" Pro "`, `"PRO"`. `valueOf` строг к регистру и пробелам, а его сообщение (`No enum constant com.example.Plan.pro`) раскрывает внутреннее устройство и непонятно пользователю API.

Поэтому для разбора внешних данных пишут свой статический метод-фабрику: он приводит строку к нужному виду, а при ошибке бросает исключение с понятным текстом.

Пригодятся методы строк: `strip()` убирает пробелы по краям, `toUpperCase()` переводит в верхний регистр.

#### Перехват исключения и своё сообщение

Если вызванный метод бросает исключение с неудачным сообщением, его можно **перехватить** и бросить своё. Для этого есть `try/catch`:

```java
public static int parseAge(String text) {
    try {
        return Integer.parseInt(text);                     // может бросить NumberFormatException
    } catch (NumberFormatException e) {                    // если бросил — попадаем сюда
        throw new IllegalArgumentException("Age must be a number: " + text, e);
    }
}

parseAge("42")      // 42
parseAge("abc")     // IllegalArgumentException: Age must be a number: abc
```

Как это работает:

- выполняется блок `try`;
- если в нём возникло исключение указанного в `catch` типа, выполнение переходит в блок `catch`, переменная `e` — пойманное исключение;
- если исключения не было, `catch` пропускается.

Второй аргумент конструктора (`e`) — **причина**: исходное исключение сохраняется внутри нового и видно в логах. Подробно об этом — в уроке 5.

#### Коротко

- `name()`, `valueOf(String)`, `values()` есть у каждого enum.
- `valueOf` требует точного совпадения имени и бросает `IllegalArgumentException` с техническим сообщением.
- Для внешних данных пиши свой метод: нормализуй строку и бросай исключение с понятным текстом.
- `try { ... } catch (Тип e) { ... }` перехватывает исключение; при перебрасывании передавай исходное вторым аргументом.
- Храни в БД `name()`, а не `ordinal()`.

### Задание

Найди в `MembershipLevel.java` блок `// ШАГ 3` с методом `fromCode`. Строку с `throw` можно удалить.

Метод получает код уровня строкой, как он пришёл из запроса, и возвращает соответствующий уровень. Пользователи пишут по-разному, поэтому регистр букв и пробелы по краям не должны мешать.

Если такого уровня нет, метод бросает `IllegalArgumentException` с сообщением `Unknown membership level: <код>`. Если код не передан вовсе, это тоже `IllegalArgumentException`.

Что должно получиться:

| Код | Результат |
|---|---|
| `fromCode(" premium ")` | `PREMIUM` |
| `fromCode("Student")` | `STUDENT` |
| `fromCode("gold")` | `IllegalArgumentException("Unknown membership level: gold")` |
| `fromCode(null)` | `IllegalArgumentException` |

### Проверка

```bash
./gradlew :ch01-oop-core:test --tests "*EnumsTest.step03*"
```

---

## Шаг 4. sealed-типы и switch с паттернами

### Теория

#### Варианты с разными данными

Enum хорош, пока у всех вариантов одинаковый набор данных. Но бывает, что данные у вариантов **разные**: у круга — радиус, у прямоугольника — ширина и высота. В TS для этого есть discriminated union:

```ts
type Shape =
  | { kind: "circle"; radius: number }
  | { kind: "rect"; width: number; height: number };
```

В Java то же самое описывают **sealed-интерфейсом** и records:

```java
public sealed interface Shape permits Circle, Rect {}

public record Circle(double radius) implements Shape {}
public record Rect(double width, double height) implements Shape {}
```

- `sealed` («запечатанный») — интерфейс, у которого **закрытый список** реализаций.
- `permits Circle, Rect` — этот список. Никакой другой класс реализовать `Shape` не сможет — ошибка компиляции.
- Записи-реализации могут лежать в том же файле, что и интерфейс; тогда `permits` можно не писать — компилятор возьмёт их из файла.

Так компилятор знает **все** возможные виды `Shape` — как все значения enum. Это и даёт главный бонус ниже.

#### `switch` с паттернами типов

Чтобы обработать каждый вид по-своему, используют `switch` по объекту с **паттернами**:

```java
static double area(Shape shape) {
    return switch (shape) {
        case Circle c -> Math.PI * c.radius() * c.radius();
        case Rect r -> r.width() * r.height();
    };
}
```

`case Circle c` читается так: «если `shape` — это `Circle`, назови его `c` и выполни ветку». Внутри ветки у `c` уже тип `Circle`, и доступны его методы.

`default` не нужен по той же причине, что в enum: список видов закрыт, компилятор проверяет, что все учтены. Добавишь `Triangle` в `permits` — все такие `switch` перестанут компилироваться, пока не обработаешь треугольник.

Переменную в паттерне можно и не использовать в ветке, если важен только сам факт типа.

#### Разбор record на компоненты

Паттерн может сразу разобрать record на компоненты — как деструктуризация `const { width, height } = shape` в JS:

```java
case Rect(double w, double h) -> w * h;
```

Типы компонентов можно заменить на `var`: `case Rect(var w, var h) -> w * h;`.

#### Дополнительное условие `when`

К паттерну можно добавить условие через `when`. Ветка сработает, только если и тип подошёл, и условие истинно:

```java
static String describe(Shape shape) {
    return switch (shape) {
        case Circle c when c.radius() == 0 -> "point";
        case Circle c -> "circle r=" + c.radius();
        case Rect(double w, double h) when w == h -> "square " + w;
        case Rect(double w, double h) -> "rect " + w + "x" + h;
    };
}

public class Main {
    public static void main(String[] args) {
        System.out.println(describe(new Circle(0)));
        System.out.println(describe(new Circle(2)));
        System.out.println(describe(new Rect(3, 3)));
        System.out.println(describe(new Rect(2, 5)));
    }
}
```

Вывод:

```
point
circle r=2.0
square 3.0
rect 2.0x5.0
```

Ветки проверяются **сверху вниз**, срабатывает первая подходящая. Поэтому ветка с `when` должна стоять **выше** общей ветки того же типа. Если поставить `case Circle c` выше `case Circle c when ...`, компилятор скажет, что вторая ветка недостижима (`this case label is dominated by a preceding case label`).

#### Склейка строк с датой

При склейке объекта со строкой вызывается его `toString`. У `LocalDate` он даёт формат ISO: `"Issued on " + LocalDate.of(2026, 1, 5)` → `"Issued on 2026-01-05"`.

#### Коротко

- Варианты с разными данными: `sealed interface ... permits A, B` + records.
- `switch (obj) { case A a -> ...; case B b -> ...; }` — выбор по типу; `default` не нужен.
- `case Rect(double w, double h)` разбирает record на компоненты.
- `when` добавляет условие; такая ветка стоит выше общей ветки того же типа.

### Задание

Открой `LoanEvents.java` и найди `// ШАГ 4` с методом `describe`. Строку с `throw` можно удалить.

Метод получает событие и возвращает его описание для журнала операций. Формат зависит от вида события:

- выдача: `Borrowed <id книги> on <дата>`;
- возврат вовремя: `Returned <id книги>`;
- возврат с просрочкой: `Returned <id книги> (overdue <N> days)`;
- утеря: `Lost <id книги>`.

Что должно получиться:

| Код | Результат |
|---|---|
| `describe(new Borrowed("b1", 1 января 2026))` | `"Borrowed b1 on 2026-01-01"` |
| `describe(new Returned("b1", 0))` | `"Returned b1"` |
| `describe(new Returned("b1", 3))` | `"Returned b1 (overdue 3 days)"` |
| `describe(new Lost("b1", 1500))` | `"Lost b1"` |

### Проверка

```bash
./gradlew :ch01-oop-core:test --tests "*EnumsTest.step04*"
```

---

## Шаг 5. Расчёт по виду события

### Теория

#### Закрепление: вычисление по виду объекта

Новых конструкций в этом шаге нет. Это закрепление шага 4: тот же `switch` с паттернами, только ветки возвращают не строку, а число.

Пример — стоимость доставки зависит от вида посылки, и у каждого вида свои данные:

```java
public sealed interface Parcel permits Letter, Box, Pallet {}
public record Letter(String to) implements Parcel {}
public record Box(String to, int weightKg) implements Parcel {}
public record Pallet(String to, int boxes) implements Parcel {}

public class Delivery {
    public static final long LETTER_PRICE = 50;
    public static final long PRICE_PER_KG = 30;
    public static final long PALLET_SURCHARGE = 1000;

    public static long price(Parcel parcel) {
        return switch (parcel) {
            case Letter l -> LETTER_PRICE;
            case Box b -> b.weightKg() * PRICE_PER_KG;
            case Pallet p -> p.boxes() * 10 * PRICE_PER_KG + PALLET_SURCHARGE;
        };
    }
}

public class Main {
    public static void main(String[] args) {
        System.out.println(Delivery.price(new Letter("Ann")));
        System.out.println(Delivery.price(new Box("Bob", 4)));
        System.out.println(Delivery.price(new Pallet("Shop", 2)));
    }
}
```

Вывод:

```
50
120
1600
```

Ветка может вообще не использовать данные объекта (`Letter l` → константа).

#### Константы

Обрати внимание на поля `public static final` с именами ЗАГЛАВНЫМИ_БУКВАМИ. Так в Java объявляют **константы**:

- `static` — одна на весь класс;
- `final` — не меняется;
- имя в UPPER_SNAKE_CASE — соглашение, по которому константу видно сразу.

Пиши в формулах имена констант, а не числа. `b.weightKg() * PRICE_PER_KG` читается сам, а `b.weightKg() * 30` заставляет гадать, что такое 30. И если тариф изменится, править придётся одно место. Числа без объяснения в коде называют «магическими».

#### Коротко

- `switch` с паттернами может возвращать любой тип, в том числе число.
- Ветке не обязательно использовать данные объекта.
- Константы — `static final` с именем ЗАГЛАВНЫМИ; в формулах — имена, а не «магические числа».

### Задание

Найди блок `// ШАГ 5` с методом `fee`. Строку с `throw` можно удалить.

Метод считает, сколько копеек нужно начислить читателю за событие:

- за выдачу ничего не начисляется;
- за возврат начисляется штраф за каждый день просрочки по дневному тарифу. Нет просрочки — нет штрафа;
- за утерю читатель платит цену книги и сверху сбор за утерю.

Что должно получиться:

| Код | Результат |
|---|---|
| `fee(new Borrowed("b1", ...))` | `0` |
| `fee(new Returned("b1", 0))` | `0` |
| `fee(new Returned("b1", 4))` | `40` |
| `fee(new Lost("b1", 1000))` | `1500` |

### Проверка

```bash
./gradlew :ch01-oop-core:test --tests "*EnumsTest.step05*"
```

---

## Шаг 6 ★. История событий

### Теория

#### `instanceof`: просто проверить тип

`switch` нужен, когда для каждого вида своё действие. Если же вопрос один — «это объект такого-то типа?» — достаточно оператора `instanceof`:

```java
Shape shape = new Circle(2);

shape instanceof Circle          // true
shape instanceof Rect            // false
null instanceof Circle           // false — для null всегда false
```

Как и в `switch`, можно сразу завести переменную нужного типа (**pattern matching для instanceof**):

```java
if (shape instanceof Circle c) {
    System.out.println(c.radius());      // c уже типа Circle
}
```

И даже разобрать record: `if (shape instanceof Rect(double w, double h) && w == h) { ... }`.

#### Обход списка с состоянием

Иногда при обходе списка нужно помнить что-то о **предыдущих** элементах: «был ли уже такой-то элемент?». Для этого заводят переменную-флаг **до** цикла и меняют её внутри:

```java
public static int countAfterFirstStop(List<String> commands) {
    boolean stopped = false;
    int after = 0;
    for (String command : commands) {
        if (stopped) {
            after++;
        }
        if (command.equals("STOP")) {
            stopped = true;
        }
    }
    return after;
}

countAfterFirstStop(List.of("GO", "STOP", "GO", "GO"))     // 2
countAfterFirstStop(List.of("GO", "GO"))                   // 0
```

Порядок проверок внутри цикла имеет значение: здесь сначала проверяем флаг, потом обновляем его — поэтому сама команда `STOP` не считается.

#### Когда данные нарушают правила

Данные приходят из других систем, из базы, из старых версий программы — и бывают противоречивыми: посылка «доставлена» раньше, чем «отправлена»; заказ «оплачен» дважды. Это не плохой аргумент в обычном смысле — это нарушение **правил предметной области** (инвариантов).

Для таких случаев обычно бросают `IllegalStateException` с описанием, что именно не так:

```java
if (delivered && shipped == null) {
    throw new IllegalStateException("Parcel delivered before it was shipped");
}
```

Важно обнаружить противоречие и **остановиться**, а не посчитать «что получится»: неверная сумма, тихо записанная в отчёт, хуже честной ошибки.

#### Коротко

- `x instanceof Type` — проверка типа; `x instanceof Type t` — проверка и переменная.
- Чтобы помнить о прошлых элементах при обходе, заведи флаг до цикла.
- Противоречивые данные, нарушающие правила предметной области, — `IllegalStateException`.

### Задание

Найди блок `// ШАГ 6 ★` с методом `totalFee`. Строку с `throw` можно удалить.

Метод получает историю событий одной книги в хронологическом порядке и возвращает общую сумму начислений по всем событиям. Для пустой истории это ноль.

У истории есть правило целостности: после утери с книгой уже ничего происходить не может. Если в истории после события `Lost` есть ещё хоть одно событие, данные испорчены, и метод должен бросить `IllegalStateException`.

Что должно получиться:

| История | Результат |
|---|---|
| выдача, возврат с просрочкой 2 дня | `20` |
| выдача, утеря книги за 1000 | `1500` |
| пустая | `0` |
| выдача, утеря, возврат | `IllegalStateException` |

### Проверка

```bash
./gradlew :ch01-oop-core:test --tests "*EnumsTest.step06*"
```

---

## Урок пройден

```bash
./gradlew :ch01-oop-core:test --tests "*EnumsTest"
```

Должно быть `passed 7 / 7`. Сравни свой код с [эталоном](../solutions/src/main/java/course/ch01/enums/) и отметь урок в [`PROGRESS.md`](../../../PROGRESS.md).

## Что запомнить

| Тема | Правило |
|---|---|
| набор значений | `enum`, сравнение через `==` |
| параметры значений | поля и конструктор enum |
| enum из строки | свой метод поверх `valueOf` с понятной ошибкой |
| варианты с разными данными | `sealed interface` + `record` |
| обработка вариантов | `switch` с паттернами, без `default` |
| хранение enum в БД | по имени (`name()`), не по номеру (`ordinal()`) |

## Почитать глубже (необязательно)

- Dev.java — Enums: https://dev.java/learn/classes-objects/enums/
- Dev.java — Pattern Matching: https://dev.java/learn/pattern-matching/
- Baeldung — Sealed Classes and Interfaces: https://www.baeldung.com/java-sealed-classes-interfaces
