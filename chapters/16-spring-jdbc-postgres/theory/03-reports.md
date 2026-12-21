# Урок 3. CTE, оконные функции и план запроса

## Как проходить урок

Открой [Reports.java](../exercises/src/main/java/course/ch16/Reports.java) и [ReportsTest.java](../exercises/src/test/java/course/ch16/ReportsTest.java). Запусти Docker Desktop. После каждого шага запускай его тест из корня курса. Весь урок можно проверить одной командой.

~~~bash
./gradlew :ch16-spring-jdbc-postgres:test --tests "*ReportsTest"
~~~

Есть журнал stock_change(id, code, delta). Чем больше id, тем позже операция. У товара A два изменения +4 и +1, у B два изменения +2 и −1. У C движений нет. Журнал охватывает только часть истории, поэтому сумма изменений может отличаться от текущего остатка product.stock.

Примеры Demo запускай в тестовом каталоге главы по [инструкции](../README.md). DemoDb выдаёт JdbcTemplate для чистой временной базы. В упражнениях тесты сами загружают исходные данные перед каждым шагом.

## Одни движения, три представления

| id | code | delta | Сумма с начала по товару | Номер от самого нового по товару |
|---|---|---|---|---|
| 1 | A | +4 | 4 | 2 |
| 2 | B | +2 | 2 | 2 |
| 3 | A | +1 | 5 | 1 |
| 4 | B | −1 | 1 | 1 |

Два последних столбца вычисляются на лету. Обрати внимание, как для одной и той же строки меняется смысл порядка. Сумму удобно считать от старых движений, а позицию последнего движения — от новых. До запуска SQL попробуй добавить в таблицу пятую строку для A с изменением −2.

---

## Шаг 1. Отчёт с промежуточной таблицей

### Теория

#### Common Table Expression

WITH имя AS (запрос) задаёт отношение на время одной команды. В основном запросе к нему обращаются как к таблице. Это похоже на локальную переменную для промежуточного результата цепочки map и reduce.

~~~java
package course.ch16;

import java.util.*;

public class Demo {
    public static void main(String[] args) throws Exception {
        DemoDb.run(db -> {
            String sql = "with flights(city, seats) as (values ('Рим', 3), ('Рим', 5)) "
                    + "select city from flights group by city having sum(seats) > 6";
            System.out.println(db.queryForList(sql, String.class));
        });
    }
}
~~~

**Вывод**

~~~text
[Рим]
~~~

Внутренний GROUP BY выбирает единицу отчёта. Внешний WHERE уже видит вычисленный столбец. PostgreSQL может встроить CTE в основной запрос. Отдельная физическая таблица при этом не обязательна.

#### Коротко

CTE даёт имя промежуточному набору строк.

### Задание

В `Reports.java` найди `// ШАГ 1` и метод `active`. Составь SQL-отчёт с именованным промежуточным результатом. Верни коды из журнала с суммой изменений не ниже minimum. Сортируй по убыванию суммы, при равенстве по коду.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| minimum=1 | A,B |
| minimum=2 | A |

### Проверка

~~~bash
./gradlew :ch16-spring-jdbc-postgres:test --tests "*ReportsTest.step01*"
~~~

---

## Шаг 2. Накопительная сумма

### Теория

#### Агрегат без потери строк

Обычный GROUP BY сворачивает группу в строку. Синтаксис функция OVER (...) оставляет исходные строки. PARTITION BY задаёт независимые группы, ORDER BY внутри окна задаёт последовательность вычисления.

~~~java
package course.ch16;

import java.util.*;

public class Demo {
    public static void main(String[] args) throws Exception {
        DemoDb.run(db -> {
            String sql = "select max(score) over (order by day rows unbounded preceding) "
                    + "from (values (1, 7), (2, 3), (3, 9)) t(day, score) order by day";
            System.out.println(db.queryForList(sql, Integer.class));
        });
    }
}
~~~

**Вывод**

~~~text
[7, 7, 9]
~~~

ROWS BETWEEN UNBOUNDED PRECEDING AND CURRENT ROW включает всё от начала группы до текущей строки. Краткая форма ROWS UNBOUNDED PRECEDING эквивалентна. Внешний ORDER BY отвечает за порядок выдачи. SUM(integer) в PostgreSQL даёт bigint.

#### Коротко

Оконная функция добавляет вычисление к каждой строке.

### Задание

В `Reports.java` найди `// ШАГ 2` и метод `balances`. Для каждого движения выбранного товара верни накопленную сумму delta с начала журнала по эту строку. Вычисление выполни в SQL. Порядок по возрастанию id.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| A | [4, 5] |
| B | [2, 1] |
| C | [] |

### Проверка

~~~bash
./gradlew :ch16-spring-jdbc-postgres:test --tests "*ReportsTest.step02*"
~~~

---

## Шаг 3. Последнее движение каждого товара

### Теория

#### Нумерация внутри группы

row_number() присваивает номера с единицы. В каждой PARTITION нумерация начинается заново. Если ключи сортировки совпадают, добавь уникальный критерий. rank() даёт одинаковым значениям одинаковое место с пропусками, dense_rank() без пропусков.

~~~java
package course.ch16;

import java.util.*;

public class Demo {
    public static void main(String[] args) throws Exception {
        DemoDb.run(db -> {
            String sql = "select row_number() over (partition by team order by score desc) "
                    + "from (values ('X',8),('X',4),('Y',7)) t(team,score) order by team,score desc";
            System.out.println(db.queryForList(sql, Long.class));
        });
    }
}
~~~

**Вывод**

~~~text
[1, 2, 1]
~~~

Оконные функции вычисляются после WHERE своего уровня. Чтобы отобрать строку по рассчитанному номеру, нужен внешний запрос. Порядок вычисления внутри окна может отличаться от порядка выдачи.

#### Коротко

Раздели вычисление позиции и отбор по ней на два уровня SQL.

### Задание

В `Reports.java` найди `// ШАГ 3` и метод `latest`. Пронумеруй в SQL движения каждого товара от самого нового. Верни id первых движений в порядке кода товара. Не включай товары без движений.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| исходный журнал | [3, 4] |
| добавили A с id=7 | [7, 4] |

### Проверка

~~~bash
./gradlew :ch16-spring-jdbc-postgres:test --tests "*ReportsTest.step03*"
~~~

---

## Шаг 4. Индекс для истории

### Теория

#### Составной B-tree

Представь телефонную книгу, упорядоченную по городу и фамилии. По одному городу можно найти соседнюю группу фамилий. Аналогично индекс (city, price DESC) подходит для выбора дорогих предложений в одном городе.

~~~java
package course.ch16;

import java.util.*;

public class Demo {
    public static void main(String[] args) throws Exception {
        DemoDb.run(db -> {
            db.execute("create table hotel(city text, price int)");
            db.execute("create index if not exists ix_hotel on hotel(city, price desc)");
            String sql = "select count(*) from pg_indexes where indexname='ix_hotel'";
            System.out.println(db.queryForObject(sql, Integer.class));
        });
    }
}
~~~

**Вывод**

~~~text
1
~~~

B-tree допускает обратный обход. При смешанных направлениях сортировки по нескольким ключам их порядок особенно важен. Индекс расходует место и замедляет изменения. На четырёх строках планировщик вполне может предпочесть последовательное чтение.

#### Коротко

Подбирай порядок ключей по фильтру и сортировке частого запроса.

### Задание

В `Reports.java` найди `// ШАГ 4` и метод `index`. Создай индекс ix_history для поиска по равенству code и чтения id от новых к старым. Используй обычный B-tree с code по возрастанию и id по убыванию. Повторный запуск должен быть допустим.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| первый запуск | индекс создан |
| второй | без ошибки |

### Проверка

~~~bash
./gradlew :ch16-spring-jdbc-postgres:test --tests "*ReportsTest.step04*"
~~~

---

## Шаг 5. Проверка фактического плана

### Теория

#### Читаем EXPLAIN ANALYZE

EXPLAIN показывает дерево операций. В cost указаны условные единицы затрат, rows до блока actual — оценка. ANALYZE запускает запрос и добавляет фактические показатели. В примере проверяем наличие статистики вместо сравнения нестабильных миллисекунд.

~~~java
package course.ch16;

import java.util.*;

public class Demo {
    public static void main(String[] args) throws Exception {
        DemoDb.run(db -> {
            var lines = db.queryForList("explain (analyze, timing off) select 42", String.class);
            System.out.println(lines.get(0).contains("actual"));
        });
    }
}
~~~

**Вывод**

~~~text
true
~~~

Читай узлы от источника данных к вершине. Seq Scan читает таблицу последовательно, Index Scan идёт через индекс, Sort сортирует результат. Сравни оценку rows с actual rows на один проход и проверь loops. Buffers показывает обращения к страницам. Для UPDATE или DELETE вариант ANALYZE реально изменяет данные. В уроке исследуем только SELECT.

#### Коротко

Сравнивай реальные строки и работу с буферами, не требуй Index Scan на маленькой таблице.

### Задание

В `Reports.java` найди `// ШАГ 5` и метод `plan`. Верни строки фактического плана PostgreSQL со статистикой буферов для чтения id движений заданного товара по убыванию id. Передавай code как значение параметра.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| A | фактически 2 строки |
| неизвестный код | 0 строк |

### Проверка

~~~bash
./gradlew :ch16-spring-jdbc-postgres:test --tests "*ReportsTest.step05*"
~~~

## Что запомнить

- CTE даёт имя промежуточному набору строк.
- Оконная функция добавляет вычисление к каждой строке.
- Раздели вычисление позиции и отбор по ней на два уровня SQL.
- Подбирай порядок ключей по фильтру и сортировке частого запроса.
- Сравнивай реальные строки и работу с буферами, не требуй Index Scan на маленькой таблице.

## Почитать глубже

- [Spring 5.3 — JDBC и транзакции](https://docs.spring.io/spring-framework/docs/5.3.39/reference/html/data-access.html)
- [PostgreSQL 16 — SQL](https://www.postgresql.org/docs/16/sql.html)
- [Примеры EXPLAIN](https://www.postgresql.org/docs/16/using-explain.html)
- [Оконные функции](https://www.postgresql.org/docs/16/tutorial-window.html)
