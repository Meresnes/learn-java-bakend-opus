# Урок 1. Импорт с продолжением после сбоя

## Как проходить урок

Открой [ImportJob.java](../exercises/src/main/java/course/ch21/ImportJob.java) и [ImportJobTest.java](../exercises/src/test/java/course/ch21/ImportJobTest.java). После каждого шага запускай его тест из корня курса. Весь урок можно проверить одной командой.

~~~bash
./gradlew :ch21-spring-batch:test --tests "*ImportJobTest"
~~~

Нужен Docker Desktop. Открой [BatchRuntime](../shared/src/main/java/course/ch21/BatchRuntime.java) и [Rows](../shared/src/main/java/course/ch21/Rows.java). Первый связывает Spring Batch 4 с PostgreSQL. Второй читает неизменный список и умеет вернуться к позиции из ExecutionContext. В главе 16 ты сам выбирал границы транзакций. Здесь их определит размер порции.

~~~text
A B | C D
  ↑     ↑
commit  сбой при D → откат C и D
restart → C D
~~~

Job описывает сценарий. JobInstance определяют имя и идентифицирующие параметры. JobExecution — одна попытка. JobRepository хранит историю в таблицах batch_*. В тестах есть ещё таблица product с полями code и writes. Счётчик writes покажет даже повторную запись с тем же ключом.

---

## Шаг 1. Идентичность запуска

### Теория

#### Как найти тот же импорт

JobParametersBuilder собирает типизированный набор значений. По умолчанию параметр участвует в идентификации. Третий параметр false оставляет значение только для информации. Это похоже на ключ кеша запроса в React Query.

~~~java
package course.ch21;

import org.springframework.batch.core.*;
import org.springframework.batch.item.*;
import java.util.*;

public class Demo {
    public static void main(String[] args) throws Exception {
        var p = new JobParametersBuilder().addString("city","Омск",false).toJobParameters();
        System.out.println(p.getString("city"));
    }
}
~~~

**Вывод**

~~~text
Омск
~~~

В реальном импорте одно имя подходит только для неизменного файла. Если содержимое заменили, задай новую версию. Повтор завершившегося экземпляра обычно отвергается как JobInstanceAlreadyCompleteException.

#### Коротко

Для restart нужны прежние идентифицирующие параметры.

### Задание

В `ImportJob.java` найди `// ШАГ 1` и метод `params`. Верни параметры с идентифицирующим ключом file. Для одной версии файла результат должен быть стабильным.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| x дважды | равные параметры |
| x и y | разные параметры |

### Проверка

~~~bash
./gradlew :ch21-spring-batch:test --tests "*ImportJobTest.step01*"
~~~

---

## Шаг 2. Преобразование строки

### Теория

#### Reader и Processor

ItemReader.read возвращает один элемент либо null в конце данных. ItemProcessor.process получает элемент, преобразует его или возвращает null для фильтрации. Исключение попадает в политику ошибок шага.

~~~java
package course.ch21;

import org.springframework.batch.core.*;
import org.springframework.batch.item.*;
import java.util.*;

public class Demo {
    public static void main(String[] args) throws Exception {
        ItemProcessor<Integer,String> label = n -> n == 0 ? null : "№" + n;
        System.out.println(label.process(2));
        System.out.println(label.process(0));
    }
}
~~~

**Вывод**

~~~text
№2
null
~~~

Вернуть null из reader раньше времени означает завершить чтение. В processor такой же null означает пропуск без ошибки. В отличие от JS map, результат процессора может уменьшить число записей.

#### Коротко

Позиция в источнике и количество записанных строк могут различаться.

### Задание

В `ImportJob.java` найди `// ШАГ 2` и метод `normalize`. Верни обработчик строк. Удали крайние пробелы, приведи код к верхнему регистру независимо от языка ОС, пустую строку отклони через InvalidRow.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
|  ab | AB |
| пробелы | InvalidRow |

### Проверка

~~~bash
./gradlew :ch21-spring-batch:test --tests "*ImportJobTest.step02*"
~~~

---

## Шаг 3. Запись порции

### Теория

#### Транзакция chunk

В Batch 4 ItemWriter получает List<? extends T>. Фреймворк читает несколько элементов, передаёт обработанные элементы писателю и фиксирует порцию. Последняя порция может быть короче. В Batch 5 сигнатура изменилась, в курсе используется четвёртая версия.

~~~java
package course.ch21;

import org.springframework.batch.core.*;
import org.springframework.batch.item.*;
import java.util.*;

public class Demo {
    public static void main(String[] args) throws Exception {
        List<Integer> saved = new ArrayList<>();
        ItemWriter<Integer> writer = rows -> saved.addAll(rows);
        writer.write(List.of(1,2));
        System.out.println(saved);
    }
}
~~~

**Вывод**

~~~text
[1, 2]
~~~

В PostgreSQL INSERT ... ON CONFLICT (ключ) DO UPDATE SET ... разрешает конфликт уникальности. Вызов JdbcTemplate участвует в общей транзакции шага, если источник совпадает с источником менеджера.

#### Коротко

Писатель не должен независимо фиксировать строки внутри порции.

### Задание

В `ImportJob.java` найди `// ШАГ 3` и метод `writer`. Верни запись порции кодов в product. Для нового кода writes по умолчанию равен 1, для уже существующего увеличь его на 1. Не создавай второй товар с тем же ключом.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| A, B, B | две строки |
| writes для B | 2 |

### Проверка

~~~bash
./gradlew :ch21-spring-batch:test --tests "*ImportJobTest.step03*"
~~~

---

## Шаг 4. Политика ошибок

### Теория

#### Retry и skip

Фабрика steps.get даёт builder шага. После выбора типов и chunk подключают reader, processor и writer. faultTolerant открывает настройки retry с retryLimit и skip со skipLimit. Политика связывается с конкретным классом исключения.

~~~java
package course.ch21;

import org.springframework.batch.core.*;
import org.springframework.batch.item.*;
import java.util.*;

public class Demo {
    public static void main(String[] args) throws Exception {
        var result = new org.springframework.batch.core.StepExecution("mail",
                new JobExecution(1L));
        result.setProcessSkipCount(1);
        System.out.println(result.getSkipCount());
    }
}
~~~

**Вывод**

~~~text
1
~~~

Повтор полезен для кратковременного сбоя, а пустая строка от второго чтения не изменится. Из-за отката процессор может быть вызван снова. Не отправляй из него необратимые уведомления.

#### Коротко

Для разных причин сбоя нужны разные правила.

### Задание

В `ImportJob.java` найди `// ШАГ 4` и метод `step`. Собери шаг с порцией 2, переданными источником и обработчиком, писателем из шага 3. Для Temporary разреши до трёх попыток, для InvalidRow один пропуск на шаг. Остальные ошибки останавливают импорт.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| одна временная ошибка | повтор |
| одна плохая строка | один skip |

### Проверка

~~~bash
./gradlew :ch21-spring-batch:test --tests "*ImportJobTest.step04*"
~~~

---

## Шаг 5. Перезапуск после отката

### Теория

#### Контрольная точка

JobBuilderFactory.get выбирает имя задания. start связывает первый шаг, build завершает описание. JobLauncher.run получает Job и JobParameters. В нашем стенде он работает синхронно. При commit ItemStream обновляет ExecutionContext. Rows использует сохранённое число строк для перехода к следующей позиции.

~~~java
package course.ch21;

import org.springframework.batch.core.*;
import org.springframework.batch.item.*;
import java.util.*;

public class Demo {
    public static void main(String[] args) throws Exception {
        var state = new ExecutionContext();
        state.putInt("page", 3);
        System.out.println(state.getInt("page", 0));
    }
}
~~~

**Вывод**

~~~text
3
~~~

При partitioning источник делят на диапазоны с отдельными StepExecution и контрольными точками. Диапазоны должны покрыть вход без пересечений. В этом упражнении достаточно одного диапазона. Перестановка строк между попытками сделает сохранённую позицию неверной.

#### Коротко

Restart продолжает прежний экземпляр с последней сохранённой позиции.

### Задание

В `ImportJob.java` найди `// ШАГ 5` и метод `run`. Запусти задание catalog с одним шагом и переданным обработчиком. Для повторной попытки используй прежнюю идентичность и новый читатель Rows. Верни попытку запуска. После сбоя на D повтор не должен записать A и B снова.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| сбой на D | сохранены A,B |
| restart | все четыре записаны один раз |

### Проверка

~~~bash
./gradlew :ch21-spring-batch:test --tests "*ImportJobTest.step05*"
~~~

## Что запомнить

- Для restart нужны прежние идентифицирующие параметры.
- Позиция в источнике и количество записанных строк могут различаться.
- Писатель не должен независимо фиксировать строки внутри порции.
- Для разных причин сбоя нужны разные правила.
- Restart продолжает прежний экземпляр с последней сохранённой позиции.

## Почитать глубже

- [Spring Batch 4.3](https://docs.spring.io/spring-batch/docs/4.3.x/reference/html/index.html)
