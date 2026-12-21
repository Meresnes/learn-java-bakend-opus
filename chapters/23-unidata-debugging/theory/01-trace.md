# Урок 1. От точки останова до SQL

## Как проходить урок

Открой [DebugLab.java](../exercises/src/main/java/course/ch23/DebugLab.java) и [DebugLabTest.java](../exercises/src/test/java/course/ch23/DebugLabTest.java). После каждого шага запускай его тест из корня курса. Весь урок можно проверить одной командой.

~~~bash
./gradlew :ch23-unidata-debugging:test --tests "*DebugLabTest"
~~~

У урока два маршрута. Автопроверка работает в этом репозитории. Для чтения платформы открой E:\Unidata\unidata-platform в отдельном окне, без изменения файлов и запуска корпоративных сервисов. Порядок проверен по локальной версии enterprise-pipelines.json. В других профилях состав цепочки может отличаться.

В Windows при стандартной раскладке IDEA нажми Shift дважды для поиска класса. Ctrl+B ведёт к объявлению, Ctrl+Alt+B — к реализации, Alt+F7 показывает использования. Если сочетание занято, открой Find Action через Ctrl+Shift+A и введи название действия. Для первой остановки выбери Debug у теста, затем F8 для перехода к следующей строке, F7 для входа в метод и F9 для продолжения.

В учебном примере таблица и поисковый индекс заменены двумя картами. Сначала подготовь снимок, затем запиши строку и только после успеха опубликуй снимок. В последнем шаге уже есть дефект.

---

## Шаг 1. Запрос на входе

### Теория

#### Переход из REST

В org.unidata.mdm.rest.v2.data найди DataRecordsRestService.upsertEntity с @Path("/upsert"). Поставь точку на вызове executeUpsert(input). Перейди в AbstractDataRestService.executeUpsert. Найди создание ctx и вызов dataRecordsService.upsertRecord(ctx).

~~~java
package course.ch23;

import java.util.*;
import java.util.function.*;

public class Demo {
    public static void main(String[] args) throws Exception {
        String city = " Рим ";
        System.out.println("[" + city + "]");
    }
}
~~~

**Вывод**

~~~text
[ Рим ]
~~~

В учебном тесте остановись на входе в key. В Evaluate Expression (Alt+F8) посмотри raw.length() и raw.strip().length(). Выражения реально исполняются. Не вызывай из окна методы записи. В примере квадратные скобки помогают увидеть пробел.

#### Коротко

Первую проверку делай там, где меняется форма данных.

### Задание

В `DebugLab.java` найди `// ШАГ 1` и метод `key`. Приведи код к верхнему регистру без крайних пробелов независимо от языка ОС. Сравни raw и результат в отладчике.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
|  a | A |
| b2 | B2 |

### Проверка

~~~bash
./gradlew :ch23-unidata-debugging:test --tests "*DebugLabTest.step01*"
~~~

---

## Шаг 2. Навигация по стеку

### Теория

#### Frames и точка входа

Через Go to Implementation перейди к DataRecordsServiceImpl.upsertRecord в org.unidata.mdm.data. Внутри transactionTemplate.execute найди executionService.execute(ctx). В окне Frames выбери более ранний кадр, чтобы увидеть его локальные переменные.

~~~java
package course.ch23;

import java.util.*;
import java.util.function.*;

public class Demo {
    public static void main(String[] args) throws Exception {
        String name = StackWalker.getInstance().walk(s -> s.findFirst().get().getMethodName());
        System.out.println(name);
    }
}
~~~

**Вывод**

~~~text
main
~~~

Стек — активные вызовы. Завершившийся соседний этап исчезнет из него. Порядок таких этапов ищут в конфигурации или трассе. StackWalker позволяет получить кадры из программы, в примере проверяется только текущий метод.

#### Коротко

Стек отвечает на вопрос, кто вызвал текущий метод.

### Задание

В `DebugLab.java` найди `// ШАГ 2` и метод `route`. Верни путь от вызывающего к текущему методу по кадрам стека, перечисленным от текущего к внешнему. Не меняй вход.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| [dao, service, rest] | [rest, service, dao] |
| [] | [] |

### Проверка

~~~bash
./gradlew :ch23-unidata-debugging:test --tests "*DebugLabTest.step02*"
~~~

---

## Шаг 3. Подготовка индекса

### Теория

#### Поиск регистрации

Найди RecordUpsertIndexingExecutor.SEGMENT_ID и @Component. Скопируй часть RECORD_UPSERT_INDEXING в Find in Files (Ctrl+Shift+F). Открой docker/unidata-conf-ee/enterprise-pipelines.json. В блоке около строк 230–270 сравни RECORD_UPSERT_VALIDATE, RECORD_UPSERT_INDEXING и RECORD_UPSERT_PERSISTENCE.

~~~java
package course.ch23;

import java.util.*;
import java.util.function.*;

public class Demo {
    public static void main(String[] args) throws Exception {
        var state = new HashMap<String,Integer>();
        var plan = Map.of("seat", 2);
        System.out.println(state.size());
        state.putAll(plan);
        System.out.println(state.size());
    }
}
~~~

**Вывод**

~~~text
0
1
~~~

В RecordUpsertIndexingExecutor.point проверь collectUpdates и построение IndexRequestContext. Найди ветви index и upsert. Состав запроса зависит от подсказок контекста. Наличие объекта запроса ещё не доказывает отправку. В учебной задаче сравни pending и db.search.

#### Коротко

Ищи и объявление компонента, и конкретное место в цепочке.

### Задание

В `DebugLab.java` найди `// ШАГ 3` и метод `prepare`. Запиши prepare в трассу и верни отдельный снимок из одной пары код и остаток. Не изменяй таблицу или поиск.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| A,8 | снимок A=8 |
| поиск | без изменений |

### Проверка

~~~bash
./gradlew :ch23-unidata-debugging:test --tests "*DebugLabTest.step03*"
~~~

---

## Шаг 4. Ключ SQL

### Теория

#### От Point к запросу

Пройди по RecordUpsertPersistenceExecutor.point → apply → recordChangeSetProcessor.apply(set). В RecordChangeSetProcessorImpl найди вызов dataRecordsDao.insertEtalonRecords. Это ветка вставки новой записи. Перейди к RecordsDAOImpl.insertEtalonRecords и найди INSERT_ETALON_SQL.

~~~java
package course.ch23;

import java.util.*;
import java.util.function.*;

public class Demo {
    public static void main(String[] args) throws Exception {
        var sql = Map.of("findSeat","select id from seat");
        System.out.println(sql.get("findSeat"));
    }
}
~~~

**Вывод**

~~~text
select id from seat
~~~

Константа связана со строкой insertEtalonSQL. В конструкторе посмотри @Qualifier("records-sql"). В org.unidata.mdm.data/src/main/resources/db/records-sql.xml найди entry с этим ключом. Не переноси вывод о вставке на ветку обновления. В упражнении сравни db.table до и после записи.

#### Коротко

Ключ ресурса соединяет Java-вызов с текстом SQL.

### Задание

В `DebugLab.java` найди `// ШАГ 4` и метод `persist`. Выбери ключ insertProduct для нового товара и updateProduct для существующего. Запиши выбранный ключ в trace, обнови таблицу и верни текст запроса из queries.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| новый K | insert |
| K с остатком 0 уже есть | update |

### Проверка

~~~bash
./gradlew :ch23-unidata-debugging:test --tests "*DebugLabTest.step04*"
~~~

---

## Шаг 5. Потерянное обновление

### Теория

#### Условная точка останова

Нажми Ctrl+F8 на строке записи. В свойствах точки задай условие stock == 9. Запусти step05 в Debug. Сравни db.table, pending и db.search до и после публикации. В Watches добавь db.search.get(code). Запиши первую строку, на которой фактические данные расходятся с ожидаемыми.

~~~java
package course.ch23;

import java.util.*;
import java.util.function.*;

public class Demo {
    public static void main(String[] args) throws Exception {
        var actual = Map.of("zone",7);
        var expected = Map.of("zone",9);
        System.out.println(actual.equals(expected));
    }
}
~~~

**Вывод**

~~~text
false
~~~

Для похожей задачи в Unidata открой RecordUpsertIndexingExecutorTest и RecordUpsertValidateExecutorTest из org.unidata.mdm.data/src/test. Для проверки входного HTTP-контракта ищи DataRecordsRestServiceTest в модуле REST v2. Выбор теста зависит от места первого расхождения.

#### Коротко

После исправления повтори успешный и ошибочный сценарии.

### Задание

В `DebugLab.java` найди `// ШАГ 5` и метод `save`. Исправь дефект повторного сохранения. После второго вызова таблица и поиск должны совпасть. Отрицательный остаток отклоняй до любых действий через IllegalArgumentException. Порядок действий для верного входа сохранён.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| A=3 затем A=9 | обе карты A=9 |
| A=-1 | прежнее состояние |

### Проверка

~~~bash
./gradlew :ch23-unidata-debugging:test --tests "*DebugLabTest.step05*"
~~~

## Что запомнить

- Первую проверку делай там, где меняется форма данных.
- Стек отвечает на вопрос, кто вызвал текущий метод.
- Ищи и объявление компонента, и конкретное место в цепочке.
- Ключ ресурса соединяет Java-вызов с текстом SQL.
- После исправления повтори успешный и ошибочный сценарии.

## Почитать глубже

- [IntelliJ IDEA — отладка Java](https://www.jetbrains.com/help/idea/debugging-code.html)
