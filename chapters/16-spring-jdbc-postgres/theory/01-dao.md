# Урок 1. Spring JDBC и SQL в XML

## Как проходить урок

Открой [ProductDao.java](../exercises/src/main/java/course/ch16/ProductDao.java) и [ProductDaoTest.java](../exercises/src/test/java/course/ch16/ProductDaoTest.java). Запусти Docker Desktop. После каждого шага запускай его тест из корня курса. Весь урок можно проверить одной командой.

~~~bash
./gradlew :ch16-spring-jdbc-postgres:test --tests "*ProductDaoTest"
~~~

В главе 05 ты управлял Connection и ResultSet вручную. В главе 08 запросы строил Spring Data. Здесь SQL остаётся у тебя, а Spring берёт на себя ресурсы и перевод SQLException в DataAccessException. Открой [запросы](../shared/src/main/resources/db/products-sql.xml) и [модель](../shared/src/main/java/course/ch16/Product.java).

Примеры Demo запускай в тестовом каталоге главы по [инструкции](../README.md). DemoDb выдаёт JdbcTemplate для чистой временной базы. В упражнениях тесты сами загружают исходные данные перед каждым шагом.

## Три вида JDBC-кода

| Кто отвечает за работу | JDBC из главы 05 | Spring JDBC |
|---|---|---|
| Получить и отпустить соединение | вызывающий код | шаблон совместно с DataSource |
| Задать SQL и аргументы | вызывающий код | по-прежнему ты |
| Пройти по строкам | цикл с rs.next() | метод query |
| Выбрать поля объекта | код внутри цикла | RowMapper |
| Сообщить об ошибке | SQLException | иерархия DataAccessException |

В исходниках Unidata начни с метода DAO, найди ключ запроса и открой соответствующий файл `*-sql.xml`. В модуле `org.unidata.mdm.data` один из таких файлов — `src/main/resources/db/records-sql.xml`. В учебной задаче путь короче, но принцип навигации тот же.

---

## Шаг 1. Регистрация миграции

### Теория

#### Как схема попадает в базу

В главе 08 Flyway находил миграции по соглашению об именах. Здесь мы моделируем явную регистрацию. Модуль объявляет пару «версия и SQL», исполнитель применяет версии по порядку. TreeMap сортирует числовые ключи. Sql.get читает запись из XML через Properties.loadFromXML.

~~~java
package course.ch16;

import java.util.*;

public class Demo {
    public static void main(String[] args) throws Exception {
        DemoDb.run(db -> {
            Map<Integer, String> plan = new TreeMap<>();
            plan.put(2, "alter table seat add column price int");
            plan.put(1, "create table seat(id int)");
            plan.values().forEach(db::execute);
            System.out.println(plan.keySet());
        });
    }
}
~~~

**Вывод**

~~~text
[1, 2]
~~~

В настоящей системе нужен журнал применённых версий в базе, а также контроль одновременного запуска. Учебная карта хранит только план. IF NOT EXISTS не проверяет совпадение структуры существующей таблицы. В XML символ < внутри текста экранируют как &lt; или помещают SQL в CDATA.

#### Коротко

Регистрация миграции и выполнение DDL — отдельные действия.

### Задание

В `ProductDao.java` найди `// ШАГ 1` и метод `register`. Добавь SQL из ресурса schema под версией 1 в учебный реестр. Не выполняй запрос. Если версия занята, оставь реестр прежним и выброси IllegalStateException.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| пустой реестр | версия 1 с DDL |
| 1 уже занята | ошибка |

### Проверка

~~~bash
./gradlew :ch16-spring-jdbc-postgres:test --tests "*ProductDaoTest.step01*"
~~~

---

## Шаг 2. Скалярный запрос

### Теория

#### Одна строка и один столбец

JdbcTemplate получает соединение через DataSource. queryForObject(sql, тип, параметры) ожидает ровно одну строку. Вариант с Class<T> читает один столбец. Позиции ? заполняются по порядку, без конкатенации пользовательского ввода.

~~~java
package course.ch16;

import java.util.*;

public class Demo {
    public static void main(String[] args) throws Exception {
        DemoDb.run(db -> {
            Integer value = db.queryForObject("select ?::int + ?", Integer.class, 2, 3);
            System.out.println(value);
        });
    }
}
~~~

**Вывод**

~~~text
5
~~~

count(*) без группировки возвращает строку даже при отсутствии совпадений. Обычный SELECT без результата приведёт к EmptyResultDataAccessException. В PostgreSQL count имеет тип bigint, для большого объёма выбирай Long. В упражнении число товаров помещается в int.

#### Коротко

Сначала определи форму результата запроса, затем выбирай метод JDBC.

### Задание

В `ProductDao.java` найди `// ШАГ 2` и метод `countAtLeast`. Верни количество товаров с остатком не ниже min, включая границу. Посчитай на стороне базы.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| min=2 | 2 |
| min=9 | 0 |

### Проверка

~~~bash
./gradlew :ch16-spring-jdbc-postgres:test --tests "*ProductDaoTest.step02*"
~~~

---

## Шаг 3. Преобразование строки

### Теория

#### RowMapper и ResultSet

RowMapper<T> получает уже выбранную строку ResultSet и её номер с нуля. Он напоминает callback массива в JS. Spring вызывает его отдельно для каждой строки, собирает список и закрывает ресурсы.

~~~java
package course.ch16;

import java.util.*;
import org.springframework.jdbc.core.RowMapper;

public class Demo {
    public static void main(String[] args) throws Exception {
        DemoDb.run(db -> {
            RowMapper<String> label = (rs, n) -> n + "-" + rs.getString("city");
            System.out.println(db.query("select 'Омск' as city", label));
        });
    }
}
~~~

**Вывод**

~~~text
[0-Омск]
~~~

Не вызывай rs.next() внутри преобразователя, иначе пропустишь строки. getInt для SQL NULL возвращает 0. Для nullable-колонки полезен getObject с Integer.class. Наш stock объявлен NOT NULL.

#### Коротко

Перемещением курсора управляет JdbcTemplate.

### Задание

В `ProductDao.java` найди `// ШАГ 3` и метод `mapper`. Верни преобразователь текущей строки в Product. Порядок трёх столбцов может меняться.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| B, Кофе, 2 | Product с этими значениями |
| три строки | три объекта |

### Проверка

~~~bash
./gradlew :ch16-spring-jdbc-postgres:test --tests "*ProductDaoTest.step03*"
~~~

---

## Шаг 4. Именованные параметры

### Теория

#### От :name к параметрам JDBC

NamedParameterJdbcTemplate разбирает имена в SQL и строит обычные позиционные параметры. Значения можно передать в Map без двоеточий. Для коллекции в IN (:ids) Spring подготовит нужное количество позиций.

~~~java
package course.ch16;

import org.springframework.jdbc.core.JdbcTemplate;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

public class Demo {
    public static void main(String[] args) throws Exception {
        DemoDb.run(db -> {
            var named = new NamedParameterJdbcTemplate(db);
            String sql = "select 3 in (:ids)";
            System.out.println(named.queryForObject(sql, Map.of("ids", List.of(1, 3)), Boolean.class));
        });
    }
}
~~~

**Вывод**

~~~text
true
~~~

Пустое IN () в PostgreSQL недопустимо. Несколько одинаковых элементов в IN не размножают строки. Предсказуемый порядок даёт ORDER BY. Параметр обозначает значение, подставлять им имя таблицы нельзя.

#### Коротко

Списки параметров требуют решения для пустого входа.

### Задание

В `ProductDao.java` найди `// ШАГ 4` и метод `find`. Верни найденные товары по списку кодов в порядке кода без повторов. Используй контракт запроса byCodes из XML. Пустой вход даёт пустой результат.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| C,A,C | A,C |
| пустой список | пустой список |

### Проверка

~~~bash
./gradlew :ch16-spring-jdbc-postgres:test --tests "*ProductDaoTest.step04*"
~~~

---

## Шаг 5. Пакетная вставка

### Теория

#### Одна команда, много наборов значений

batchUpdate принимает SQL и список Object[]. Каждый массив представляет параметры одного выполнения. Драйвер может сократить число обращений к серверу. Возвращаемый int[] содержит результаты по операциям.

~~~java
package course.ch16;

import java.util.*;

public class Demo {
    public static void main(String[] args) throws Exception {
        DemoDb.run(db -> {
            db.execute("create table seat(n int)");
            var rows = List.of(new Object[]{7}, new Object[]{8});
            System.out.println(Arrays.toString(db.batchUpdate("insert into seat values (?)", rows)));
        });
    }
}
~~~

**Вывод**

~~~text
[1, 1]
~~~

Драйвер вправе вернуть Statement.SUCCESS_NO_INFO вместо точного количества. В тесте используется стандартная настройка PostgreSQL JDBC. Пакет сам по себе не задаёт общую транзакцию для нескольких разных запросов. Это сделаем дальше.

#### Коротко

Пакетирование влияет на передачу команд, транзакция определяет их атомарность.

### Задание

В `ProductDao.java` найди `// ШАГ 5` и метод `insert`. Выполни пакетную вставку товаров по контракту insert из XML. Верни массив результатов драйвера в порядке входа. Пробрось ошибку дубликата, не заменяй существующий товар.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| два новых товара | [1, 1] |
| нет товаров | [] |

### Проверка

~~~bash
./gradlew :ch16-spring-jdbc-postgres:test --tests "*ProductDaoTest.step05*"
~~~

## Что запомнить

- Регистрация миграции и выполнение DDL — отдельные действия.
- Сначала определи форму результата запроса, затем выбирай метод JDBC.
- Перемещением курсора управляет JdbcTemplate.
- Списки параметров требуют решения для пустого входа.
- Пакетирование влияет на передачу команд, транзакция определяет их атомарность.

## Почитать глубже

- [Spring 5.3 — JDBC и транзакции](https://docs.spring.io/spring-framework/docs/5.3.39/reference/html/data-access.html)
- [PostgreSQL 16 — SQL](https://www.postgresql.org/docs/16/sql.html)
