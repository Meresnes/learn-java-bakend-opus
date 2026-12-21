# Урок 1. Как связать заголовки файла с полями Java

## Как проходить урок

Открой [Columns.java](../exercises/src/main/java/course/ch14/Columns.java) и [ColumnsTest.java](../exercises/src/test/java/course/ch14/ColumnsTest.java). После каждого шага запускай его тест из корня курса. Весь урок можно проверить одной командой.

~~~bash
./gradlew :ch14-advanced-java:test --tests "*ColumnsTest"
~~~

В главе 04 Jackson сам находил свойства по аннотациям. Теперь соберём маленькую часть похожего механизма. Вход — строка товара, где ключи заданы поставщиком. На выходе нужен объект с привычными Java-именами. Для начала ограничимся собственными полями типа String, без наследования и преобразования чисел.

## От строки до объекта

Проследи за одной ячейкой. У неё есть значение, имя у поставщика и имя в Java. Привычный доступ `product.code` работает, только когда имя поля известно при написании программы. Здесь его нужно узнать при запуске.

| Что известно | Пример | Что можно узнать дальше |
|---|---|---|
| Модель | `Product.class` | какие у неё поля |
| Описание поля | `Field` для `code` | какую метку оставил разработчик |
| Метка | `@Column("SKU")` | в какой колонке искать значение |
| Ячейка | `SKU=P7` | что записать в конкретный объект |

Обрати внимание на `internal`. Оно существует в Java, но не входит в контракт импорта. Проверь в отладчике, что даже одноимённая колонка из файла его не изменит.

---

## Шаг 1. Описание класса

### Теория

#### Класс тоже объект

В TS интерфейс исчезает после компиляции. В Java JVM хранит описание загруженного класса. Литерал String.class даёт это описание заранее, а вызов getClass() получает его у значения. Class<?> означает «описание некоторого типа».

~~~java
import java.lang.annotation.*;
import java.lang.reflect.*;
import java.util.*;

public class Demo {
    public static void main(String[] args) throws Exception {
        Number n = 7;
        System.out.println(n.getClass().getSimpleName());
        System.out.println(n.getClass() == Integer.class);
    }
}
~~~

**Вывод**

~~~text
Integer
true
~~~

Переменная объявлена как Number. При выполнении JVM видит Integer. Вызов у null приведёт к NullPointerException. Сравнение имён строками потеряет сведения о пакете и загрузчике.

#### Коротко

Class<?> хранит сведения о типе, а не значения полей экземпляра.

### Задание

В `Columns.java` найди `// ШАГ 1` и метод `typeOf`. Верни фактический класс переданного непустого объекта. Поддержи произвольный тип.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| new Product() | Product.class |
| строка | String.class |

### Проверка

~~~bash
./gradlew :ch14-advanced-java:test --tests "*ColumnsTest.step01*"
~~~

---

## Шаг 2. Поля экземпляра

### Теория

#### Метаданные Field

Reflection позволяет осмотреть класс без создания объекта. getFields() включает публичные унаследованные поля. getDeclaredFields() даёт все поля, объявленные именно здесь. У каждого Field есть имя, тип и набор модификаторов.

~~~java
import java.lang.annotation.*;
import java.lang.reflect.*;
import java.util.*;

public class Demo {
    static class Ticket {
        private int price;
    }

    public static void main(String[] args) throws Exception {
        Field f = Ticket.class.getDeclaredField("price");
        System.out.println(f.getType());
        System.out.println(Modifier.isStatic(f.getModifiers()));
    }
}
~~~

**Вывод**

~~~text
int
false
~~~

Порядок обхода не гарантирован. Модификаторы закодированы битами, поэтому проверяй их через Modifier.isStatic(...). У внутреннего класса компилятор может добавить ссылку на внешний объект. Такие искусственные поля отмечены isSynthetic().

#### Коротко

Видимость, принадлежность классу и происхождение поля проверяются отдельно.

### Задание

В `Columns.java` найди `// ШАГ 2` и метод `fields`. Верни имена собственных полей экземпляра любой видимости. Исключи унаследованные, статические и сгенерированные компилятором поля.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| Product.class | code, name, internal |
| класс без полей | пустое множество |

### Проверка

~~~bash
./gradlew :ch14-advanced-java:test --tests "*ColumnsTest.step02*"
~~~

---

## Шаг 3. Аннотация как контракт

### Теория

#### Как объявить собственную аннотацию

@interface задаёт набор метаданных. @Target ограничивает места применения. @Retention определяет срок хранения. SOURCE исчезает после компиляции, CLASS сохраняется в байткоде, RUNTIME доступна через reflection. Значение по умолчанию для retention — CLASS.

~~~java
import java.lang.annotation.*;
import java.lang.reflect.*;
import java.util.*;

public class Demo {
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    @interface Label { String value(); }

    static class Seat {
        @Label("ряд") int row;
    }

    public static void main(String[] args) throws Exception {
        Field f = Seat.class.getDeclaredField("row");
        System.out.println(f.getAnnotation(Label.class).value());
    }
}
~~~

**Вывод**

~~~text
ряд
~~~

У элемента с именем value можно опустить имя в записи @Label("ряд"). getAnnotation возвращает null при отсутствии метки. Аннотация сама не запускает код. Нужен читатель, как у Jackson или Spring.

#### Коротко

Для чтения метки через reflection выбирай RUNTIME.

### Задание

В `Columns.java` найди `// ШАГ 3` и метод `header`. Верни название внешней колонки для отмеченного поля. Для поля без Column верни пустой результат.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| name | Название |
| internal | пустой Optional |

### Проверка

~~~bash
./gradlew :ch14-advanced-java:test --tests "*ColumnsTest.step03*"
~~~

---

## Шаг 4. Индекс по внешнему имени

### Теория

#### Уникальность ключа

Если файл содержит сто тысяч строк, разбирать описания полей для каждой ячейки дорого. Один раз составь индекс. Как и в JS Map, обычное добавление по занятому ключу может перезаписать значение.

~~~java
import java.lang.annotation.*;
import java.lang.reflect.*;
import java.util.*;

public class Demo {
    public static void main(String[] args) throws Exception {
        Map<String, Integer> seats = new HashMap<>();
        seats.put("B", 8);
        System.out.println(seats.putIfAbsent("B", 9));
        System.out.println(seats.get("B"));
    }
}
~~~

**Вывод**

~~~text
8
8
~~~

putIfAbsent возвращает прежнее значение либо null. Такой сигнал однозначен, если значения индекса никогда не бывают null. Конфликт меток — ошибка описания класса, даже если в файле пока нет данных.

#### Коротко

Неоднозначные соответствия лучше выявлять до чтения строк.

### Задание

В `Columns.java` найди `// ШАГ 4` и метод `index`. Построй соответствие внешних заголовков отмеченным полям экземпляра из шага 2. При повторе заголовка выброси IllegalArgumentException с этим заголовком в сообщении.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| Product.class | SKU ↦ code, Название ↦ name |
| Broken.class | ошибка с A |

### Проверка

~~~bash
./gradlew :ch14-advanced-java:test --tests "*ColumnsTest.step04*"
~~~

---

## Шаг 5. Заполнение объекта

### Теория

#### Создание и запись

Параметр T связывает вход Class<T> и тип результата. getDeclaredConstructor() выбирает конструктор без параметров. У Field.set два аргумента — объект-получатель и новое значение. Это похоже на obj[key] = value в JS, но JVM проверяет тип и доступ.

~~~java
import java.lang.annotation.*;
import java.lang.reflect.*;
import java.util.*;

public class Demo {
    static class Seat {
        public int number;
    }

    public static void main(String[] args) throws Exception {
        Seat s = Seat.class.getDeclaredConstructor().newInstance();
        Seat.class.getField("number").set(s, 12);
        System.out.println(s.number);
    }
}
~~~

**Вывод**

~~~text
12
~~~

Недоступный конструктор или поле могут вызвать ReflectiveOperationException либо её подкласс. Несовместимое значение вызовет IllegalArgumentException. Не открывай доступ ко всем приватным полям ради импорта. Список разрешённых полей задаёт модель.

#### Коротко

Динамическое заполнение требует явного контракта модели.

### Задание

В `Columns.java` найди `// ШАГ 5` и метод `bind`. Создай новый объект с доступным конструктором без аргументов. Заполни отмеченные публичные изменяемые строковые поля по заголовкам. Неизвестные ключи игнорируй, отсутствующие значения оставляй исходными.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| SKU=P7 | code=P7 |
| ID=A для Partner | key=A |

### Проверка

~~~bash
./gradlew :ch14-advanced-java:test --tests "*ColumnsTest.step05*"
~~~

## Что запомнить

- Class<?> хранит сведения о типе, а не значения полей экземпляра.
- Видимость, принадлежность классу и происхождение поля проверяются отдельно.
- Для чтения метки через reflection выбирай RUNTIME.
- Неоднозначные соответствия лучше выявлять до чтения строк.
- Динамическое заполнение требует явного контракта модели.

## Почитать глубже

- [Oracle — Reflection](https://docs.oracle.com/javase/tutorial/reflect/)
- [Oracle — аннотации](https://docs.oracle.com/javase/tutorial/java/annotations/)
