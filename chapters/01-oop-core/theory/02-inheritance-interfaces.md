# Урок 2. Наследование, интерфейсы, композиция

Spring построен на интерфейсах: ты будешь постоянно реализовывать чужие (`JpaRepository`, `UserDetailsService`) и писать свои. В этом уроке 6 шагов на примере библиотеки: предметы, которые выдаются на разный срок, и правила расчёта штрафа за просрочку.

## Как проходить урок

- Код пишется в нескольких файлах пакета [`inheritance/`](../exercises/src/main/java/course/ch01/inheritance/). В каждом шаге указано, какой файл открыть. Место шага отмечено комментарием `// ШАГ N`.
- Проверка шага: команда в конце шага или зелёная стрелка возле теста в [`InheritanceTest.java`](../exercises/src/test/java/course/ch01/inheritance/InheritanceTest.java).
- Задание говорит, **что** должно получиться. **Как** — решаешь ты. Эталон на крайний случай лежит в [`solutions/.../inheritance/`](../solutions/src/main/java/course/ch01/inheritance/).

## Как читать теорию

Теория каждого шага: что это → как пишется → полный пример с выводом → детали и частые ошибки → короткий итог. Примеры — про фигуры, отчёты и животных, не про библиотеку: перенести идею на задачу — это и есть задание. Примеры с `main` можно запускать в Scratch-файле IntelliJ (`File → New → Scratch File → Java`).

---

## Шаг 1. Наследование

### Теория

#### Что такое наследование

Наследование позволяет создать класс на основе существующего. Новый класс (**наследник**, подкласс) получает поля и методы старого (**родителя**, суперкласса) и может добавить своё или изменить унаследованное.

Наследование описывает отношение «**является**»: кошка является животным, книга является предметом библиотеки. Если фраза «X является Y» звучит странно, наследование — неправильный инструмент.

Синтаксис — ключевое слово `extends`, как в TS:

```java
public class Animal {
    private final String name;

    public Animal(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public String sound() {
        return "...";
    }
}

public class Cat extends Animal {          // Cat является Animal

    public Cat(String name) {
        super(name);                       // вызов конструктора Animal
    }

    @Override
    public String sound() {                // своя версия метода родителя
        return "Meow";
    }
}

public class Main {
    public static void main(String[] args) {
        Cat cat = new Cat("Tom");
        System.out.println(cat.getName());     // метод унаследован от Animal
        System.out.println(cat.sound());       // метод переопределён в Cat
    }
}
```

Вывод:

```
Tom
Meow
```

В Java класс может наследовать **только один** класс. `class A extends B, C` не скомпилируется.

#### Конструктор наследника и `super(...)`

Конструкторы не наследуются. У наследника свой конструктор, и первым делом он обязан дать родителю создать «свою часть» объекта — вызвать конструктор родителя через `super(...)`.

- `super(...)` должен быть **первой строкой** конструктора.
- Если у родителя есть конструктор без параметров, Java вызовет его сама, и `super()` можно не писать.
- Если у родителя только конструктор с параметрами (как `Animal(String name)`), вызвать его явно обязательно, иначе ошибка компиляции.

Приватные поля родителя (`name`) наследник не видит напрямую — только через публичные или `protected` методы родителя. Модификатор `protected` из урока 1 нужен как раз для этого: члены видны наследникам, но не всем подряд.

#### Свои поля у наследника

Наследник может добавить собственные поля. Они объявляются как обычно и заполняются в конструкторе **после** `super(...)`:

```java
public class Dog extends Animal {
    private final boolean trained;               // поле есть только у собак

    public Dog(String name, boolean trained) {
        super(name);                             // сначала родитель
        this.trained = trained;                  // потом своё
    }

    @Override
    public String sound() {
        if (trained) {
            return "Woof (politely)";
        }
        return "WOOF!";
    }
}
```

#### Переопределение и `@Override`

**Переопределение** (override) — наследник объявляет метод с той же сигнатурой (имя и типы параметров), что у родителя, и даёт ему свою реализацию.

Аннотация `@Override` над методом не обязательна, но всегда ставится. Она говорит компилятору: «я хочу переопределить метод родителя — проверь, что такой есть». Без неё опечатка проходит молча:

```java
public class Cow extends Animal {
    public String sond() {            // опечатка: это НОВЫЙ метод, а sound() остался родительским
        return "Moo";
    }
}

new Cow("Milka").sound();             // "..." — а не "Moo"
```

С `@Override` над `sond()` код не скомпилируется: `method does not override or implement a method from a supertype`.

Внутри переопределённого метода можно вызвать версию родителя: `super.sound()`.

#### Полиморфизм

Переменная типа родителя может хранить объект любого наследника. А вызванный метод — это **версия реального объекта**, а не типа переменной:

```java
public class Main {
    public static void main(String[] args) {
        List<Animal> animals = List.of(new Cat("Tom"), new Dog("Rex", false), new Dog("Lassie", true));

        for (Animal animal : animals) {
            System.out.println(animal.getName() + ": " + animal.sound());
        }
    }
}
```

Вывод:

```
Tom: Meow
Rex: WOOF!
Lassie: Woof (politely)
```

Цикл ничего не знает о кошках и собаках, он работает с `Animal`. Это и есть **полиморфизм** («много форм»): один вызов `animal.sound()`, разное поведение. Добавишь класс `Parrot` — цикл менять не придётся.

#### Коротко

- `class B extends A`: B получает поля и методы A. Родитель может быть только один.
- Конструктор наследника первой строкой вызывает `super(...)`.
- Свои поля наследника заполняются после `super(...)`.
- Переопределённый метод помечай `@Override` — компилятор поймает опечатку.
- Переменная типа родителя может хранить наследника; вызывается метод реального объекта.

### Задание

Открой файлы `Magazine.java` и `Dvd.java`, в каждом найди `// ШАГ 1`. Строки с `throw` можно удалить.

В библиотеке разные предметы выдаются на разный срок. Книга (готовый класс `Book`) — на 21 день. Нужно задать сроки ещё для двух видов:

- журнал `Magazine` выдаётся на 7 дней;
- диск `Dvd` выдаётся на 3 дня, но если это новинка, то всего на 1 день. Новинка это или нет, сообщается при создании диска вторым параметром конструктора. Диск должен это запомнить.

Что должно получиться:

| Код | Результат |
|---|---|
| `new Magazine("Wired").loanDays()` | `7` |
| `new Dvd("Matrix", false).loanDays()` | `3` |
| `new Dvd("Dune 3", true).loanDays()` | `1` |

### Проверка

```bash
./gradlew :ch01-oop-core:test --tests "*InheritanceTest.step01*"
```

---

## Шаг 2. Абстрактный класс: общий код для всех наследников

### Теория

#### Абстрактный класс

Иногда родитель — понятие слишком общее, чтобы создавать его объекты. «Животное вообще» не издаёт звука: звук есть только у конкретных животных. Такой класс объявляют **абстрактным**:

```java
public abstract class Animal {
    private final String name;

    protected Animal(String name) {           // конструктор для наследников
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public abstract String sound();           // абстрактный метод: без тела, с ; в конце
}
```

Правила:

- `new Animal("x")` не скомпилируется: объект абстрактного класса создать нельзя.
- **Абстрактный метод** не имеет тела. Каждый (не абстрактный) наследник **обязан** его реализовать, иначе ошибка компиляции.
- В абстрактном классе могут быть и обычные поля, конструкторы и методы с кодом — всё это наследники получают как есть.

Абстрактный класс — это «недоделанный» класс: общее уже написано, а пробелы заполнит наследник.

#### Обычный метод вызывает абстрактный

Самое полезное в абстрактном классе: его **обычные** методы могут вызывать **абстрактные**. Код родителя пишется один раз и работает для всех наследников, а различающуюся деталь подставляет каждый наследник.

```java
public abstract class Report {

    protected abstract String title();             // деталь: своя у каждого отчёта
    protected abstract List<String> rows();        // и эта тоже

    public String render() {                       // общий алгоритм — один на всех
        String result = "=== " + title() + " ===\n";
        for (String row : rows()) {
            result += "- " + row + "\n";
        }
        result += "Total rows: " + rows().size();
        return result;
    }
}

public class SalesReport extends Report {
    @Override
    protected String title() { return "Sales"; }

    @Override
    protected List<String> rows() { return List.of("Mon: 10", "Tue: 7"); }
}

public class Main {
    public static void main(String[] args) {
        Report report = new SalesReport();
        System.out.println(report.render());
    }
}
```

Вывод:

```
=== Sales ===
- Mon: 10
- Tue: 7
Total rows: 2
```

`render()` написан в `Report` и ничего не знает про продажи. Когда он вызывает `title()`, вызывается версия `SalesReport` — тот же полиморфизм, что в шаге 1, только изнутри родителя.

Этот приём называется паттерном **Template Method** («шаблонный метод»): родитель задаёт шаблон, наследники заполняют пропуски. В Spring на нём построены, например, `JdbcTemplate` и фильтры безопасности.

#### Работа с датами: `LocalDate`

Для дат без времени (день рождения, дата выдачи) в Java есть класс `LocalDate` из пакета `java.time`. Он **неизменяемый**: методы не меняют дату, а возвращают новую.

```java
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Main {
    public static void main(String[] args) {
        LocalDate start = LocalDate.of(2026, 1, 1);      // год, месяц, день
        LocalDate later = start.plusDays(10);

        System.out.println(start);                              // start не изменился
        System.out.println(later);
        System.out.println(start.plusDays(31));                 // переход через месяц учитывается
        System.out.println(ChronoUnit.DAYS.between(start, later));
        System.out.println(ChronoUnit.DAYS.between(later, start));
        System.out.println(later.isAfter(start));
        System.out.println(start.isBefore(start));
    }
}
```

Вывод:

```
2026-01-01
2026-01-11
2026-02-01
10
-10
true
false
```

| Вызов | Что делает |
|---|---|
| `LocalDate.of(2026, 1, 1)` | создаёт дату |
| `date.plusDays(n)`, `minusDays(n)` | новая дата на `n` дней позже / раньше |
| `ChronoUnit.DAYS.between(a, b)` | сколько дней от `a` до `b`; отрицательное число, если `b` раньше `a` |
| `a.isAfter(b)`, `a.isBefore(b)`, `a.equals(b)` | сравнение дат |

Частая ошибка — вызвать `date.plusDays(5);` и не сохранить результат. Дата не изменится: метод вернул новую, а её выбросили. Это как `arr.concat(x)` в JS.

#### Ограничить число снизу

Чтобы результат не опускался ниже какой-то границы, используют `Math.max` — он возвращает большее из двух чисел:

```java
Math.max(0, 7)      // 7
Math.max(0, -3)     // 0
Math.min(10, 25)    // 10 — меньшее из двух
```

#### Коротко

- `abstract class` нельзя создать через `new`; он — основа для наследников.
- `abstract`-метод не имеет тела, наследник обязан его реализовать.
- Обычный метод родителя может вызывать абстрактный — получается общий алгоритм с «пропусками» (Template Method).
- `LocalDate` неизменяем: `plusDays` возвращает новую дату. Разница в днях — `ChronoUnit.DAYS.between`.
- `Math.max(0, x)` не даёт результату уйти ниже нуля.

### Задание

Открой `LibraryItem.java` и найди три блока `// ШАГ 2`. Строки с `throw` можно удалить.

Напиши общую для всех предметов логику сроков. Она должна работать для любого наследника без изменений, опираясь на его срок выдачи.

- `dueDate` получает дату выдачи и возвращает дату, к которой предмет нужно вернуть.
- `overdueDays` получает дату выдачи и сегодняшнюю дату и возвращает, на сколько дней предмет просрочен. Если срок ещё не вышел, просрочка равна нулю, отрицательной она не бывает. День возврата — ещё не просрочка.
- `isOverdue` отвечает, просрочен ли предмет на указанную дату.

Что должно получиться (журнал, срок 7 дней, выдан 1 января 2026):

| Код | Результат |
|---|---|
| `dueDate(1 января)` | 8 января |
| `overdueDays(1 января, 5 января)` | `0` |
| `overdueDays(1 января, 8 января)` | `0` |
| `overdueDays(1 января, 10 января)` | `2` |
| `isOverdue(1 января, 9 января)` | `true` |

### Проверка

```bash
./gradlew :ch01-oop-core:test --tests "*InheritanceTest.step02*"
```

---

## Шаг 3. Интерфейс и его реализация

### Теория

#### Что такое интерфейс

Интерфейс — это **контракт**: список методов, которые класс обещает уметь. Как метод работает, интерфейс не говорит — это решает каждый класс сам.

```java
public interface Shape {
    double area();             // нет тела; public abstract подразумевается
    double perimeter();
}
```

Класс **реализует** интерфейс через `implements` и обязан написать все его методы:

```java
public class Circle implements Shape {
    private final double radius;

    public Circle(double radius) {
        this.radius = radius;
    }

    @Override
    public double area() {
        return Math.PI * radius * radius;
    }

    @Override
    public double perimeter() {
        return 2 * Math.PI * radius;
    }
}

public class Square implements Shape {
    private final double side;

    public Square(double side) {
        this.side = side;
    }

    @Override
    public double area() { return side * side; }

    @Override
    public double perimeter() { return 4 * side; }
}

public class Main {
    public static void main(String[] args) {
        List<Shape> shapes = List.of(new Circle(1), new Square(2));
        for (Shape shape : shapes) {
            System.out.println(shape.area());
        }
    }
}
```

Вывод:

```
3.141592653589793
4.0
```

Объект интерфейса создать нельзя (`new Shape()` не скомпилируется), но переменная типа интерфейса может хранить любой объект, который его реализует. Полиморфизм работает так же, как с родительским классом.

#### Отличия от TypeScript

В TS интерфейсы **структурные**: объект подходит, если у него «нужная форма», даже если об интерфейсе никто не знал. В Java интерфейсы **номинальные**: класс подходит, только если явно написал `implements Shape`. Совпадения методов недостаточно.

Ещё отличие: в Java интерфейс описывает только методы, не поля. Данные хранит класс.

#### Интерфейс или абстрактный класс

| | `interface` | `abstract class` |
|---|---|---|
| сколько можно взять | `implements A, B, C` — сколько угодно | `extends A` — только один |
| поля с состоянием | нет | есть |
| конструктор | нет | есть |
| смысл | «умеет делать» | «является разновидностью» |

На практике интерфейсы используют гораздо чаще. Почти весь Spring построен на них: ты пишешь интерфейс, класс его реализует, а остальной код зависит только от интерфейса. Тогда реализацию можно заменить (например, на заглушку в тестах), не трогая остальной код.

#### Настройки через конструктор

Разные объекты одного класса часто отличаются настройкой: квадрат со стороной 2 и квадрат со стороной 5. Такие настройки передают в конструктор и хранят в `private final` полях. Конструктор проверяет их так же, как в уроке 1: если настройка бессмысленна, объект не создаётся.

```java
public class Square implements Shape {
    private final double side;

    public Square(double side) {
        if (side <= 0) {
            throw new IllegalArgumentException("Side must be positive: " + side);
        }
        this.side = side;
    }
    // ...
}
```

#### Коротко

- Интерфейс — контракт из методов без реализации.
- Класс реализует его через `implements` и пишет все методы с `@Override`.
- В Java нужно явно написать `implements`, «похожей формы» недостаточно.
- Интерфейсов у класса может быть много, родительский класс — один.
- Настройки объекта — через конструктор, в `private final` поля, с проверкой.

### Задание

Открой `FlatDailyFee.java` и найди `// ШАГ 3`. Строки с `throw` можно удалить.

Это самое простое правило штрафа: фиксированная сумма за каждый день просрочки. Размер суммы за день задаётся при создании объекта.

- Штраф равен числу дней просрочки, умноженному на сумму за день.
- Если просрочки нет (ноль или отрицательное число дней), штраф нулевой.
- Сумма за день не может быть отрицательной: такой объект создать нельзя, конструктор бросает `IllegalArgumentException`.

Что должно получиться:

| Код | Результат |
|---|---|
| `new FlatDailyFee(50).feeCents(3)` | `150` |
| `new FlatDailyFee(50).feeCents(0)` | `0` |
| `new FlatDailyFee(50).feeCents(-2)` | `0` |
| `new FlatDailyFee(-1)` | `IllegalArgumentException` |

### Проверка

```bash
./gradlew :ch01-oop-core:test --tests "*InheritanceTest.step03*"
```

---

## Шаг 4. default-метод интерфейса

### Теория

#### Метод с реализацией в интерфейсе: `default`

Начиная с Java 8 интерфейс может содержать метод с готовым телом. Такой метод помечается словом `default`. Его получают все классы, реализующие интерфейс; переопределять его не обязательно, но можно.

```java
public interface Shape {
    double area();                                  // абстрактный: свой у каждой фигуры

    default String describe() {                     // готовый: один на всех
        return getClass().getSimpleName() + " with area " + area();
    }

    default boolean isBiggerThan(Shape other) {
        return area() > other.area();
    }
}

public class Main {
    public static void main(String[] args) {
        Shape circle = new Circle(1);
        Shape square = new Square(2);

        System.out.println(circle.describe());
        System.out.println(square.describe());
        System.out.println(square.isBiggerThan(circle));
    }
}
```

Вывод:

```
Circle with area 3.141592653589793
Square with area 4.0
true
```

Ни `Circle`, ни `Square` не писали `describe()`, но оба его имеют. Внутри default-метода вызов `area()` попадает в реализацию **того объекта**, у которого вызвали `describe()`. Это тот же приём, что Template Method из шага 2, только в интерфейсе.

Зачем это нужно: добавить в интерфейс полезный метод, не заставляя все существующие классы его реализовывать. Например, `List` получил `default`-метод `sort` в Java 8, и миллионы классов, реализующих `List`, не сломались.

Ограничение: у интерфейса нет полей, поэтому default-метод может опираться только на другие методы интерфейса и свои параметры.

#### Статические методы интерфейса

В интерфейсе могут быть и `static`-методы, обычно — фабрики готовых реализаций:

```java
public interface Shape {
    double area();

    static Shape point() {
        return () -> 0;            // фигура с нулевой площадью
    }
}

Shape.point().area()               // 0.0
```

Запись `() -> 0` — **лямбда**: короткий способ реализовать интерфейс, в котором ровно один абстрактный метод. Читается как стрелочная функция в JS: «без параметров, вернуть 0». Если у метода один параметр: `x -> x * 2`. Подробно лямбды будут в главе 03, пока достаточно узнавать запись.

#### Суммирование в цикле

Частая задача — пройти по списку и накопить результат. Нужна переменная-накопитель, объявленная **до** цикла:

```java
public static double totalArea(List<Shape> shapes) {
    double total = 0;
    for (Shape shape : shapes) {
        total += shape.area();
    }
    return total;
}
```

Для пустого списка тело цикла не выполнится ни разу, и вернётся начальное значение `0`.

Числа в `List<Long>` хранятся как объекты-обёртки `Long`, но в арифметике Java сама разворачивает их в `long`: `long days = list.get(0);` и `total += days * 2` работают без лишних преобразований.

#### Коротко

- `default`-метод интерфейса имеет тело и достаётся всем реализациям.
- Внутри него можно вызывать абстрактные методы — сработает реализация конкретного объекта.
- `static`-методы интерфейса — обычно фабрики; вызываются через имя интерфейса.
- Лямбда `x -> ...` — короткая реализация интерфейса с одним методом.
- Накопитель для суммы объявляется до цикла.

### Задание

Открой `FeePolicy.java` и найди `// ШАГ 4`. Строку с `throw` можно удалить.

Добавь всем правилам штрафа общую возможность: посчитать суммарный штраф сразу по нескольким просрочкам. Метод `totalFeeCents` получает список, где каждый элемент — число дней просрочки одной книги, и возвращает сумму штрафов по всем книгам. Штраф за каждую книгу считается по правилу конкретной политики. Для пустого списка сумма равна нулю.

Что должно получиться:

| Код | Результат | Почему |
|---|---|---|
| `new FlatDailyFee(10).totalFeeCents(List.of(1L, 0L, 3L))` | `40` | 10 + 0 + 30 |
| `FeePolicy.noFee().totalFeeCents(List.of(5L, 10L))` | `0` | штрафов нет |
| `new FlatDailyFee(10).totalFeeCents(List.of())` | `0` | пустой список |

### Проверка

```bash
./gradlew :ch01-oop-core:test --tests "*InheritanceTest.step04*"
```

---

## Шаг 5. Композиция вместо наследования

### Теория

#### Проблема «наследования на всё»

Допустим, у фигур появилось требование: «площадь в отчётах не может превышать 100». Первая мысль — наследник: `class CappedCircle extends Circle`. Но ограничение нужно и квадрату, и треугольнику — понадобятся `CappedSquare`, `CappedTriangle`... А потом появится требование «округлять площадь», и классов станет ещё вдвое больше.

Наследование жёстко связывает класс с одним конкретным родителем на этапе написания кода. Для «добавить поведение к чему угодно» оно не подходит.

#### Композиция: «имеет», а не «является»

**Композиция** — объект хранит внутри другой объект и обращается к нему. Вместо «я являюсь кругом» — «у меня есть фигура, и я ею пользуюсь».

```java
public class CappedShape implements Shape {
    private final Shape inner;                 // любая фигура
    private final double maxArea;

    public CappedShape(Shape inner, double maxArea) {
        this.inner = Objects.requireNonNull(inner, "inner");
        this.maxArea = maxArea;
    }

    @Override
    public double area() {
        double original = inner.area();        // спросили у вложенного объекта
        if (original > maxArea) {               // добавили своё правило
            return maxArea;
        }
        return original;
    }
}

public class Main {
    public static void main(String[] args) {
        Shape big = new CappedShape(new Square(20), 100);
        Shape small = new CappedShape(new Circle(1), 100);
        Shape twice = new CappedShape(new CappedShape(new Square(20), 300), 100);

        System.out.println(big.area());
        System.out.println(small.area());
        System.out.println(twice.area());
    }
}
```

Вывод:

```
100.0
3.141592653589793
100.0
```

Обрати внимание:

- `CappedShape` сам **реализует** `Shape`. Значит, его можно использовать везде, где ждут фигуру, — и даже обернуть ещё раз (`twice`).
- Он работает с **любой** реализацией `Shape`, включая те, что напишут позже.
- Один класс вместо `CappedCircle`, `CappedSquare`, `CappedTriangle`.

Такая обёртка называется паттерном **Decorator** («декоратор»). В React на неё похожи компоненты-обёртки (HOC): `withAuth(Component)` добавляет поведение любому компоненту.

Правило, которое часто цитируют: **предпочитай композицию наследованию**. Наследование — для настоящего «является», композиция — для «добавить или собрать поведение».

#### `Objects.requireNonNull`

Обёртка без вложенного объекта бессмысленна: первый же вызов `inner.area()` упадёт. Лучше упасть сразу, при создании, с понятным сообщением. Для этого есть стандартный метод:

```java
this.inner = Objects.requireNonNull(inner, "inner");
```

- если `inner` не `null` — возвращает его, и он сохраняется в поле;
- если `null` — бросает `NullPointerException` с сообщением `"inner"`.

Это стандартный способ сказать «здесь `null` недопустим». Принцип называется **fail-fast**: ошибка проявляется там, где совершена, а не где-то потом.

Остальные параметры конструктора проверяются как обычно — `if` и `IllegalArgumentException`.

#### Коротко

- Наследование ради «добавить поведение» плодит классы.
- Композиция: объект хранит другой объект того же интерфейса и вызывает его.
- Decorator реализует тот же интерфейс, что и оборачиваемый объект, поэтому подходит везде и оборачивается многократно.
- `Objects.requireNonNull(x, "x")` — запрет `null` в конструкторе.

### Задание

Открой `CappedFee.java` и найди `// ШАГ 5`. Строки с `throw` можно удалить.

Напиши правило-обёртку «штраф с потолком». При создании оно получает любое другое правило штрафа и лимит в копейках. Штраф считается по вложенному правилу, но если получилось больше лимита, возвращается лимит.

Ограничения при создании:

- вложенное правило обязательно: для `null` конструктор бросает `NullPointerException`;
- лимит не может быть отрицательным: иначе `IllegalArgumentException`.

Что должно получиться:

| Код | Результат |
|---|---|
| `new CappedFee(new FlatDailyFee(100), 500).feeCents(3)` | `300` |
| `new CappedFee(new FlatDailyFee(100), 500).feeCents(10)` | `500` |
| `new CappedFee(null, 10)` | `NullPointerException` |
| `new CappedFee(FeePolicy.noFee(), -1)` | `IllegalArgumentException` |

### Проверка

```bash
./gradlew :ch01-oop-core:test --tests "*InheritanceTest.step05*"
```

---

## Шаг 6 ★. Всё вместе: код, который не знает конкретных классов

### Теория

#### Программируй на уровне интерфейсов

Ты уже видел все части: наследование с полиморфизмом (шаг 1), абстрактный класс (шаг 2), интерфейсы (шаги 3–5). Их общая цель — писать код, который зависит от **абстракции**, а не от конкретных классов.

Сравни две версии кода, который печатает площади:

```java
// Плохо: код знает все конкретные классы
for (Object o : items) {
    if (o instanceof Circle c) {
        System.out.println(Math.PI * c.getRadius() * c.getRadius());
    } else if (o instanceof Square s) {
        System.out.println(s.getSide() * s.getSide());
    }
}

// Хорошо: код знает только интерфейс
for (Shape shape : shapes) {
    System.out.println(shape.area());
}
```

Первую версию придётся править при каждой новой фигуре, и рано или поздно её забудут поправить. Вторую — никогда. Цепочка `instanceof` по видам объектов — верный признак, что полиморфизм не используется.

Особенно хорошо, когда код собирает **несколько независимых абстракций**. Например, «фигура» знает свою площадь, а «тариф покраски» знает цену квадратного метра. Калькулятор стоимости, которому дали оба объекта, не знает ни о кругах, ни о видах тарифов — и не меняется, когда они появляются:

```java
public interface PaintPrice {
    double priceFor(double area);
}

public class PaintCalculator {
    private final PaintPrice price;                       // какой-то тариф

    public PaintCalculator(PaintPrice price) {
        this.price = price;
    }

    public double cost(List<Shape> shapes) {
        double total = 0;
        for (Shape shape : shapes) {
            total += price.priceFor(shape.area());        // фигура + тариф
        }
        return total;
    }
}
```

Объект получает нужную ему зависимость (`PaintPrice`) через конструктор. Это **внедрение зависимости** — основа Spring, к ней вернёмся в главе 06.

#### Словарь `Map` и его обход

`Map<K, V>` — словарь «ключ → значение», как `Map` в JS или объект-словарь `Record<K, V>` в TS. Ключом может быть любой объект.

```java
Map<String, Integer> stock = new HashMap<>();
stock.put("apple", 5);
stock.put("pear", 0);

stock.get("apple")           // 5
stock.get("plum")            // null — ключа нет
stock.size()                 // 2
```

Обойти словарь по парам «ключ — значение» можно циклом по `entrySet()`. Каждая пара — объект `Map.Entry` с методами `getKey()` и `getValue()`:

```java
public class Main {
    public static void main(String[] args) {
        Map<Shape, Integer> order = new HashMap<>();
        order.put(new Square(2), 3);          // три квадрата 2×2
        order.put(new Circle(1), 1);          // один круг

        double total = 0;
        for (Map.Entry<Shape, Integer> entry : order.entrySet()) {
            Shape shape = entry.getKey();
            int count = entry.getValue();
            total += shape.area() * count;
        }
        System.out.println(total);
    }
}
```

Вывод:

```
15.141592653589793
```

Это аналог `for (const [key, value] of map.entries())` в JS. Порядок обхода `HashMap` не гарантирован — если результат зависит только от суммы, это не важно.

#### Коротко

- Код, который работает с интерфейсами, не меняется при появлении новых реализаций.
- Цепочка `instanceof` по видам объектов — признак, что полиморфизм не используется.
- Зависимость объект получает через конструктор и хранит в поле.
- `Map` обходят через `entrySet()`; у каждой пары есть `getKey()` и `getValue()`.

### Задание

Открой `FeeCalculator.java` и найди `// ШАГ 6 ★`. Строку с `throw` можно удалить.

Калькулятор создаётся с правилом штрафа (оно уже сохранено в поле `policy`). Метод `totalFee` получает выдачи читателя в виде словаря «предмет → дата, когда его выдали» и сегодняшнюю дату. Он должен вернуть суммарный штраф по всем выдачам. Непросроченные предметы на сумму не влияют. Если выдач нет, штраф нулевой.

Что должно получиться (правило `FlatDailyFee(10)`, сегодня 31 января 2026):

| Выдача | Просрочка | Штраф |
|---|---|---|
| книга, выдана 1 января | 9 дней | 90 |
| журнал, выдан 30 января | нет | 0 |
| DVD-новинка, выдан 28 января | 2 дня | 20 |
| **итого** | | **110** |

### Проверка

```bash
./gradlew :ch01-oop-core:test --tests "*InheritanceTest.step06*"
```

---

## Урок пройден

```bash
./gradlew :ch01-oop-core:test --tests "*InheritanceTest"
```

Должно быть `passed 8 / 8`. Сравни свой код с [эталоном](../solutions/src/main/java/course/ch01/inheritance/) и отметь урок в [`PROGRESS.md`](../../../PROGRESS.md).

## Что запомнить

| Нужно | Выбор |
|---|---|
| контракт, который реализуют разные классы | `interface` |
| общий код и обязательная «дырка» для наследников | `abstract class` |
| добавить поведение к существующему объекту | композиция (обёртка) |
| переопределение метода | всегда с `@Override` |
| запретить null в конструкторе | `Objects.requireNonNull(x, "x")` |

## Почитать глубже (необязательно)

- Dev.java — Interfaces: https://dev.java/learn/interfaces/
- Dev.java — Inheritance: https://dev.java/learn/inheritance/
- Refactoring.Guru — Decorator: https://refactoring.guru/design-patterns/decorator
- Refactoring.Guru — Template Method: https://refactoring.guru/design-patterns/template-method
