# Урок 2. Построчный импорт товаров

## Как проходить урок

Открой [ProductFile.java](../exercises/src/main/java/course/ch14/ProductFile.java) и [ProductFileTest.java](../exercises/src/test/java/course/ch14/ProductFileTest.java). После каждого шага запускай его тест из корня курса. Весь урок можно проверить одной командой.

~~~bash
./gradlew :ch14-advanced-java:test --tests "*ProductFileTest"
~~~

Поставщик прислал TSV — текст, где ячейки разделены табуляцией, а первая строка содержит заголовки. В учебном формате нет кавычек, BOM и переносов внутри ячеек. В таблицах ниже ⇥ обозначает табуляцию. Сначала научимся читать файл, затем передадим каждую строку в Columns из первого урока.

## Как движутся данные

~~~text
байты файла → декодер UTF-8 → символы → строки → ячейки → Product → получатель
~~~

Проверь мысленно такой вход, где колонки поменялись местами.

~~~text
Название⇥SKU
Чай⇥A
Кофе⇥B
~~~

После чтения заголовка коды ещё неизвестны. После первой строки получатель уже может показать товар A. Если следующая строка испорчена, вызов для A не исчезнет. В главе 16 ты увидишь, как сделать несколько записей в базу одной неделимой операцией.

---

## Шаг 1. Байты и символы

### Теория

#### Откуда берутся нечитаемые буквы

InputStream передаёт байты, Reader передаёт символы. Между ними стоит декодер. Аналог в браузере — TextDecoder. Один символ может занимать несколько байтов, и граница блока может пройти посередине буквы.

~~~java
import java.io.*;
import java.nio.charset.*;
import java.nio.file.*;
import java.util.*;

public class Demo {
    public static void main(String[] args) throws Exception {
        byte[] data = "Я".getBytes(StandardCharsets.UTF_8);
        System.out.println(data.length);
        System.out.println(new String(data, StandardCharsets.UTF_8));
    }
}
~~~

**Вывод**

~~~text
2
Я
~~~

new String(bytes, charset) подходит для целого массива. При чтении блоками используй InputStreamReader, который сохраняет состояние декодера. Ошибочная кодировка иногда даёт внешне допустимый текст без исключения.

#### Коротко

Кодировка является частью контракта с поставщиком.

### Задание

В `ProductFile.java` найди `// ШАГ 1` и метод `decode`. Восстанови строку в указанной кодировке. Считай входные байты корректными для неё.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| UTF-8 для Ё | Ё |
| windows-1251 для Чай | Чай |

### Проверка

~~~bash
./gradlew :ch14-advanced-java:test --tests "*ProductFileTest.step01*"
~~~

---

## Шаг 2. Путь к выгрузке

### Теория

#### Path и Files

Path описывает адрес. Files выполняет операции. resolve соединяет путь с относительным именем, а абсолютный аргумент может заменить основу. normalize убирает лишние точки и переходы без обращения к диску.

~~~java
import java.io.*;
import java.nio.charset.*;
import java.nio.file.*;
import java.util.*;

public class Demo {
    public static void main(String[] args) throws Exception {
        Path p = Path.of("logs").resolve("old/../today.log");
        System.out.println(p.normalize().getFileName());
        System.out.println(Path.of("logs2").startsWith("logs"));
    }
}
~~~

**Вывод**

~~~text
today.log
false
~~~

toAbsolutePath учитывает рабочий каталог. Path.startsWith сравнивает целые компоненты, поэтому data2 и data различаются. Это лексическая проверка. Символические ссылки в реальной файловой системе она не разрешает.

#### Коротко

Составить путь и открыть файл — разные операции.

### Задание

В `ProductFile.java` найди `// ШАГ 2` и метод `source`. Верни нормализованный абсолютный путь внутри каталога. Для абсолютного имени, выхода наружу или самого каталога выброси IllegalArgumentException. Файл может ещё не существовать.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| a/../b.tsv | b.tsv внутри каталога |
| ../b.tsv | ошибка |

### Проверка

~~~bash
./gradlew :ch14-advanced-java:test --tests "*ProductFileTest.step02*"
~~~

---

## Шаг 3. Чтение заголовка

### Теория

#### Буфер и конец файла

BufferedReader читает данные порциями и позволяет запросить строку целиком. readLine() убирает окончание строки, в том числе CRLF из Windows. Пустая строка даёт пустой String. В конце потока получишь null.

~~~java
import java.io.*;
import java.nio.charset.*;
import java.nio.file.*;
import java.util.*;

public class Demo {
    public static void main(String[] args) throws Exception {
        try (var in = new BufferedReader(new StringReader("май\n\n"))) {
            System.out.println(in.readLine());
            System.out.println(in.readLine().isEmpty());
            System.out.println(in.readLine() == null);
        }
    }
}
~~~

**Вывод**

~~~text
май
true
true
~~~

Для файла используй Files.newBufferedReader(path, charset). try-with-resources закрывает открытый ресурс даже при раннем return. Обычный split теряет пустой хвост, а перегрузка с отрицательным пределом сохраняет его.

#### Коротко

Буферизация позволяет читать строки без загрузки всего файла.

### Задание

В `ProductFile.java` найди `// ШАГ 3` и метод `headers`. Прочитай только первую строку UTF-8. Верни заголовки по порядку. Для пустого файла верни пустой список, для повторяющихся или пустых и пробельных имён выброси IllegalArgumentException.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| SKU⇥Название | [SKU, Название] |
| A⇥A | ошибка |

### Проверка

~~~bash
./gradlew :ch14-advanced-java:test --tests "*ProductFileTest.step03*"
~~~

---

## Шаг 4. Пустая последняя ячейка

### Теория

#### Разделитель как регулярное выражение

У Java String.split первый аргумент — регулярное выражение. Если разделитель содержит специальные символы, его можно экранировать через Pattern.quote. Табуляцию обозначают как `\t`.

~~~java
import java.io.*;
import java.nio.charset.*;
import java.nio.file.*;
import java.util.*;

public class Demo {
    public static void main(String[] args) throws Exception {
        String line = "зал,ряд,";
        System.out.println(line.split(",").length);
        System.out.println(Arrays.toString(line.split(",", -1)));
    }
}
~~~

**Вывод**

~~~text
2
[зал, ряд, ]
~~~

В JS строка 'a,'.split(',') сохраняет пустую строку. В Java результат зависит от второго аргумента. trim или strip для строки целиком тоже может удалить крайние табуляции.

#### Коротко

Проверяй ширину строки до сопоставления значений.

### Задание

В `ProductFile.java` найди `// ШАГ 4` и метод `cells`. Исправь ошибку разбора строки. Для проверенных заголовков верни все пары без обрезки значений. Если число ячеек отличается от числа заголовков, выброси IllegalArgumentException.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| A,B и 7⇥ | A=7, B=пустая строка |
| A,B и 7 | ошибка |

### Проверка

~~~bash
./gradlew :ch14-advanced-java:test --tests "*ProductFileTest.step04*"
~~~

---

## Шаг 5. Импорт без накопления строк

### Теория

#### Кто владеет ресурсом

Consumer<T> — функция с одним аргументом без результата. Она напоминает callback в JS. Читающий метод контролирует время жизни файла, а вызывающий код выбирает действие для очередного объекта.

~~~java
import java.io.*;
import java.nio.charset.*;
import java.nio.file.*;
import java.util.*;
import java.util.function.Consumer;

public class Demo {
    public static void main(String[] args) throws Exception {
        Consumer<String> print = System.out::println;
        try (var in = new BufferedReader(new StringReader("A\nB"))) {
            in.lines().forEachOrdered(print);
        }
    }
}
~~~

**Вывод**

~~~text
A
B
~~~

Files.lines тоже ленивый, но возвращённый Stream нужно закрыть. Если вернуть его из уже закрытого try, чтение не состоится. При построчном обходе память зависит от длины строки и от того, что хранит сам получатель.

#### Коротко

Потоковый импорт передаёт результат до завершения всего файла.

### Задание

В `ProductFile.java` найди `// ШАГ 5` и метод `read`. Передавай товары получателю по одному в порядке файла UTF-8. Используй контракт Columns из урока 1. Верни количество товаров. При ошибке остановись, сохрани уже переданные результаты и пробрось исключение. Файл во время чтения неизменен.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| заголовок и 2 строки | 2 вызова и результат 2 |
| пустой файл | 0 |

### Проверка

~~~bash
./gradlew :ch14-advanced-java:test --tests "*ProductFileTest.step05*"
~~~

## Что запомнить

- Кодировка является частью контракта с поставщиком.
- Составить путь и открыть файл — разные операции.
- Буферизация позволяет читать строки без загрузки всего файла.
- Проверяй ширину строки до сопоставления значений.
- Потоковый импорт передаёт результат до завершения всего файла.

## Почитать глубже

- [Oracle — ввод и вывод](https://docs.oracle.com/javase/tutorial/essential/io/)
- [Files в Java 11](https://docs.oracle.com/en/java/javase/11/docs/api/java.base/java/nio/file/Files.html)
