# Урок 2. Транзакции импорта и блокировки

## Как проходить урок

Открой [ImportService.java](../exercises/src/main/java/course/ch16/ImportService.java) и [ImportServiceTest.java](../exercises/src/test/java/course/ch16/ImportServiceTest.java). Запусти Docker Desktop. После каждого шага запускай его тест из корня курса. Весь урок можно проверить одной командой.

~~~bash
./gradlew :ch16-spring-jdbc-postgres:test --tests "*ImportServiceTest"
~~~

В главе 05 один Connection удерживал транзакцию вручную. Здесь менеджер Spring связывает соединение с текущим потоком на время операции. DAO и менеджер должны использовать один DataSource. В этом уроке управляем границами программно, поэтому вызов через Spring-прокси не требуется.

Примеры Demo запускай в тестовом каталоге главы по [инструкции](../README.md). DemoDb выдаёт JdbcTemplate для чистой временной базы. В упражнениях тесты сами загружают исходные данные перед каждым шагом.

## Один импорт, три исхода

Пусть первая строка корректна, а у второй отрицательный остаток. Ограничение CHECK отклонит вторую вставку. Сравни, что останется после выхода из метода.

| Граница | Первая строка | Вторая строка | Независимая запись о попытке |
|---|---|---|---|
| Каждая вставка фиксируется сразу | сохранена | отклонена | нет |
| Общая транзакция на файл | отменена | отклонена | нет |
| Общая транзакция и отдельно зафиксированная заметка | отменена | отклонена | сохранена |

В JS отклонённый Promise не отменяет предыдущие HTTP-запросы. Здесь тоже важно, какие действия действительно входят в одну транзакцию базы. Результат проверяй отдельным чтением после выхода из блока.

---

## Шаг 1. Всё или ничего

### Теория

#### Блок работы в TransactionTemplate

Менеджер получает соединение, начинает транзакцию и завершает её после callback. executeWithoutResult удобен, когда возвращать нечего. При нормальном завершении новой транзакции выполняется commit. Необработанное RuntimeException или Error приводит к rollback.

~~~java
package course.ch16;

import java.util.*;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

public class Demo {
    public static void main(String[] args) throws Exception {
        DemoDb.run(db -> {
            db.execute("create table visit(id int)");
            var tx = new TransactionTemplate(new DataSourceTransactionManager(db.getDataSource()));
            tx.executeWithoutResult(s -> db.update("insert into visit values (1)"));
            System.out.println(db.queryForObject("select count(*) from visit", Integer.class));
        });
    }
}
~~~

**Вывод**

~~~text
1
~~~

JdbcTemplate переводит SQL-ошибки в непроверяемые исключения Spring. Если ловить ошибку внутри каждой итерации и продолжать, вызывающий код может не узнать о сбое. Особо проверь, где заканчивается callback относительно цикла.

#### Коротко

Транзакция должна охватывать всю бизнес-операцию.

### Задание

В `ImportService.java` найди `// ШАГ 1` и метод `load`. Вставь товары по одному как единую операцию. Ошибка ограничения stock должна дойти до вызывающего кода и отменить все вставки этого вызова.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| D=4 и E=-1 | ни одной новой строки |
| D=4 | D сохранён |

### Проверка

~~~bash
./gradlew :ch16-spring-jdbc-postgres:test --tests "*ImportServiceTest.step01*"
~~~

---

## Шаг 2. Пробный запуск

### Теория

#### Откат без ошибки

execute получает TransactionStatus и возвращает значение callback. setRollbackOnly помечает транзакцию для отката при завершении. Это удобно, когда бизнес-результат корректен, но изменения фиксировать рано.

~~~java
package course.ch16;

import java.util.*;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

public class Demo {
    public static void main(String[] args) throws Exception {
        DemoDb.run(db -> {
            db.execute("create table ticket(id int)");
            var tx = new TransactionTemplate(new DataSourceTransactionManager(db.getDataSource()));
            Integer rows = tx.execute(s -> {
                int changed = db.update("insert into ticket values (7)");
                s.setRollbackOnly();
                return changed;
            });
            System.out.println(rows);
            System.out.println(db.queryForObject("select count(*) from ticket", Integer.class));
        });
    }
}
~~~

**Вывод**

~~~text
1
0
~~~

По умолчанию REQUIRED присоединяется к уже открытой транзакции того же ресурса. Тогда пометка может затронуть и внешнюю операцию. Откат не возвращает потраченные значения sequence и не отменяет отправленные письма.

#### Коротко

Результат callback можно получить и после запланированного отката.

### Задание

В `ImportService.java` найди `// ШАГ 2` и метод `preview`. Для вызова вне внешней транзакции проверь вставки на самой базе. При успехе верни число товаров и отмени изменения. При ошибке передай её вызывающему коду.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| новый D | 1 без сохранения |
| существующий A | ошибка дубликата |

### Проверка

~~~bash
./gradlew :ch16-spring-jdbc-postgres:test --tests "*ImportServiceTest.step02*"
~~~

---

## Шаг 3. Независимый журнал

### Теория

#### Propagation и ресурсы

REQUIRED использует текущую транзакцию или начинает новую. REQUIRES_NEW приостанавливает внешнюю и запрашивает другое соединение. NESTED в поддерживающем JDBC-менеджере использует точку сохранения внутри общей транзакции.

~~~java
package course.ch16;

import java.util.*;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.TransactionDefinition;

public class Demo {
    public static void main(String[] args) throws Exception {
        DemoDb.run(db -> {
            var manager = new DataSourceTransactionManager(db.getDataSource());
            var outer = new TransactionTemplate(manager);
            var inner = new TransactionTemplate(manager);
            inner.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);
            outer.executeWithoutResult(a -> inner.executeWithoutResult(b ->
                    System.out.println(b.isNewTransaction())));
        });
    }
}
~~~

**Вывод**

~~~text
false
~~~

Независимой операции нужно ещё одно свободное соединение. Она не увидит незафиксированные изменения внешней транзакции. Попытка изменить заблокированную снаружи строку может привести к ожиданию. Для журнала выбрана отдельная таблица.

#### Коротко

Выбор propagation определяет судьбу внутренней записи при внешнем откате.

### Задание

В `ImportService.java` найди `// ШАГ 3` и метод `note`. Добавь message в audit_log.note так, чтобы запись пережила откат внешнего импорта. Изменения товара во внешней операции фиксировать нельзя.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| внешний rollback | сообщение осталось |
| остаток A | 5 |

### Проверка

~~~bash
./gradlew :ch16-spring-jdbc-postgres:test --tests "*ImportServiceTest.step03*"
~~~

---

## Шаг 4. Согласованный снимок

### Теория

#### Изоляция и видимость

В PostgreSQL READ COMMITTED получает свежий снимок для каждой команды. REPEATABLE READ сохраняет снимок с первого запроса данных. SERIALIZABLE дополнительно проверяет, допустим ли результат при последовательном выполнении, и может потребовать повторить транзакцию.

~~~java
package course.ch16;

import java.util.*;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.TransactionDefinition;

public class Demo {
    public static void main(String[] args) throws Exception {
        DemoDb.run(db -> {
            var tx = new TransactionTemplate(new DataSourceTransactionManager(db.getDataSource()));
            tx.setIsolationLevel(TransactionDefinition.ISOLATION_READ_COMMITTED);
            tx.executeWithoutResult(s ->
                    System.out.println(db.queryForObject("show transaction_isolation", String.class)));
        });
    }
}
~~~

**Вывод**

~~~text
read committed
~~~

readOnly и уровень изоляции решают разные задачи. Первый передаёт намерение читать, его реализация зависит от драйвера. Второй определяет видимость изменений. Настройки шаблона применяются при старте новой транзакции.

#### Коротко

Повторяемость чтения задаётся уровнем изоляции.

### Задание

В `ImportService.java` найди `// ШАГ 4` и метод `snapshot`. Верни новый шаблон для отчёта только для чтения с уровнем REPEATABLE READ. При запуске вне другой транзакции повторное чтение должно видеть исходный снимок.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| в отчёте A до и после чужого commit | 5 и 5 |
| после отчёта | 8 |

### Проверка

~~~bash
./gradlew :ch16-spring-jdbc-postgres:test --tests "*ImportServiceTest.step04*"
~~~

---

## Шаг 5. Резервирование строки

### Теория

#### Когда чтение защищает изменение

SELECT ... FOR UPDATE получает блокировку выбранных строк. Другой писатель обычно ждёт. NOWAIT требует немедленной ошибки при конфликте строк, SKIP LOCKED пропускает занятые строки. Обычный SELECT продолжает видеть доступную версию.

~~~java
package course.ch16;

import java.util.*;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

public class Demo {
    public static void main(String[] args) throws Exception {
        DemoDb.run(db -> {
            db.execute("create table seat(id int primary key)");
            db.update("insert into seat values (9)");
            var tx = new TransactionTemplate(new DataSourceTransactionManager(db.getDataSource()));
            tx.executeWithoutResult(s -> {
                String sql = "select id from seat where id=9 for update skip locked";
                System.out.println(db.queryForObject(sql, Integer.class));
            });
        });
    }
}
~~~

**Вывод**

~~~text
9
~~~

В режиме autocommit защита закончится сразу после команды. Чтение и изменение нужно объединить транзакцией. Тест использует два соединения и короткий аварийный тайм-аут, чтобы неверное решение не зависло.

#### Коротко

Блокировка строки живёт до конца транзакции, которая её получила.

### Задание

В `ImportService.java` найди `// ШАГ 5` и метод `lock`. Внутри уже начатой транзакции верни остаток товара и заблокируй выбранную строку для обновления до завершения транзакции. Если строка занята, немедленно передай ошибку СУБД. Остальные строки должны оставаться доступными.

### Что должно получиться

| Вызов или условие | Результат |
|---|---|
| A свободен | 5 |
| A занят другой транзакцией | SQLSTATE 55P03 |

### Проверка

~~~bash
./gradlew :ch16-spring-jdbc-postgres:test --tests "*ImportServiceTest.step05*"
~~~

## Что запомнить

- Транзакция должна охватывать всю бизнес-операцию.
- Результат callback можно получить и после запланированного отката.
- Выбор propagation определяет судьбу внутренней записи при внешнем откате.
- Повторяемость чтения задаётся уровнем изоляции.
- Блокировка строки живёт до конца транзакции, которая её получила.

## Почитать глубже

- [Spring 5.3 — JDBC и транзакции](https://docs.spring.io/spring-framework/docs/5.3.39/reference/html/data-access.html)
- [PostgreSQL 16 — SQL](https://www.postgresql.org/docs/16/sql.html)
- [Изоляция в PostgreSQL](https://www.postgresql.org/docs/16/transaction-iso.html)
