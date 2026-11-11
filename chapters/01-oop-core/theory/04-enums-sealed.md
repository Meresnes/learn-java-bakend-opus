# Урок 4. enum, sealed-типы и pattern matching

Статусы заказа, роли пользователей, типы документов — в бэкенде это всегда `enum`. А `sealed`-типы вместе со `switch` дают аналог discriminated unions из TypeScript. В этом уроке 6 шагов на примере выдачи книг в библиотеке.

## Как проходить урок

- Код пишется в файлах пакета [`enums/`](../exercises/src/main/java/course/ch01/enums/). В каждом шаге указано, какой файл открыть.
- Проверка шага: команда в конце шага или зелёная стрелка возле теста в [`EnumsTest.java`](../exercises/src/test/java/course/ch01/enums/EnumsTest.java).
- Задание говорит, **что** должно получиться. **Как** — решаешь ты. Эталон на крайний случай лежит в [`solutions/.../enums/`](../solutions/src/main/java/course/ch01/enums/).

---

## Шаг 1. enum и switch по нему

### Теория

В TS набор допустимых значений описывают объединением строк: `type Color = "RED" | "GREEN"`. В Java для этого есть `enum`:

```java
public enum TaskStatus {
    TODO, IN_PROGRESS, DONE
}

TaskStatus s = TaskStatus.TODO;
s == TaskStatus.DONE              // enum сравнивают через ==, это безопасно
```

Enum — полноценный класс, в него можно добавлять методы. Внутри метода `this` — это текущее значение:

```java
public enum TaskStatus {
    TODO, IN_PROGRESS, DONE;       // после списка значений — точка с запятой

    public boolean isOpen() {
        return switch (this) {
            case TODO, IN_PROGRESS -> true;
            case DONE -> false;
        };                         // default не нужен
    }
}
```

Важная деталь: в `switch` по enum **не пишут `default`**. Компилятор сам проверяет, что перечислены все значения. Если позже добавить статус `CANCELLED`, каждый такой `switch` перестанет компилироваться, и ты не забудешь обработать новый случай. С `default` эта защита пропадает.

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

У каждого значения enum могут быть свои данные. Они передаются в конструктор прямо в списке значений:

```java
public enum Plan {
    FREE(1, 0),
    PRO(10, 990);

    private final int maxProjects;
    private final int priceRub;

    Plan(int maxProjects, int priceRub) {     // конструктор enum всегда приватный
        this.maxProjects = maxProjects;
        this.priceRub = priceRub;
    }

    public int maxProjects() { return maxProjects; }
}

Plan.PRO.maxProjects()     // 10
```

Так вместо разбросанных по коду `if (plan == PRO) limit = 10` все параметры лежат в одном месте.

Напоминание про числа: деление целых отбрасывает дробную часть (`799 / 100` равно `7`). При вычислении процентов сначала умножай, потом дели, иначе точность потеряется раньше времени.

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

Из HTTP-запроса или из БД значение enum приходит строкой. У каждого enum есть встроенные статические методы:

```java
Plan.valueOf("PRO")        // Plan.PRO
Plan.valueOf("pro")        // IllegalArgumentException: имя должно совпасть точно
Plan.valueOf("GOLD")       // IllegalArgumentException: такого значения нет
Plan.values()              // массив всех значений: [FREE, PRO]
plan.name()                // "PRO" — имя значения строкой
```

`valueOf` строг к регистру и пробелам, а его сообщение об ошибке непонятно пользователю API (`No enum constant com.example.Plan.GOLD`). Поэтому для разбора внешних данных обычно пишут свой метод, который прощает мелочи и бросает исключение с понятным текстом.

Перехватить исключение и бросить своё можно так (подробно — в уроке 5):

```java
try {
    return riskyCall();
} catch (IllegalArgumentException e) {
    throw new IllegalArgumentException("Понятное сообщение", e);
}
```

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

Enum хорош, пока у вариантов нет своих данных. Если данные у вариантов разные, в TS пишут discriminated union:

```ts
type Shape =
  | { kind: "circle"; radius: number }
  | { kind: "rect"; width: number; height: number };
```

В Java это `sealed`-интерфейс и records:

```java
public sealed interface Shape permits Circle, Rect {}       // permits — закрытый список наследников
public record Circle(double radius) implements Shape {}
public record Rect(double width, double height) implements Shape {}
```

Обрабатывают такие типы через `switch` с **паттернами**. Он определяет конкретный тип и сразу достаёт из record нужные поля:

```java
String describe(Shape shape) {
    return switch (shape) {
        case Circle c -> "circle r=" + c.radius();                    // паттерн типа
        case Rect(double w, double h) when w == h -> "square " + w;   // разбор на поля + условие
        case Rect(double w, double h) -> "rect " + w + "x" + h;
    };
}
```

- `case Circle c` — если это `Circle`, он доступен в переменной `c`.
- `case Rect(double w, double h)` — разбирает record на поля, как деструктуризация `const { width, height } = shape`.
- `when` — дополнительное условие. Ветка с условием должна стоять **выше** общей ветки для того же типа.
- `default` снова не нужен: список наследников закрыт, компилятор проверяет полноту.

В уроке уже объявлены события выдачи, они лежат в [`shared/.../LoanEvent.java`](../shared/src/main/java/course/ch01/enums/LoanEvent.java):

```java
record Borrowed(String bookId, LocalDate date)    // книгу выдали
record Returned(String bookId, int overdueDays)   // книгу вернули (с просрочкой или без)
record Lost(String bookId, long priceCents)       // книгу потеряли
```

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

Новой теории нет: это закрепление `switch` с паттернами. Обрати внимание на две константы в начале `LoanEvents.java`:

```java
public static final long DAILY_FEE_CENTS = 10;    // штраф за день просрочки
public static final long LOST_FEE_CENTS = 500;    // сбор за утерю
```

`static final` поле с именем ЗАГЛАВНЫМИ_БУКВАМИ — так в Java объявляют константы. Используй их вместо чисел в коде: если тариф изменится, править придётся одно место.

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

Иногда нужно не разобрать объект на поля, а просто узнать его тип. Для этого есть `instanceof`:

```java
if (shape instanceof Circle) { ... }             // только проверка типа
if (shape instanceof Circle c) { c.radius(); }   // проверка и переменная нужного типа
```

Данные из внешних систем бывают противоречивыми. Если метод обнаружил, что данные нарушают правила предметной области (а не просто неверный аргумент), обычно бросают `IllegalStateException`.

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
