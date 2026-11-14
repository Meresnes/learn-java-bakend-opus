# Глава 08. Spring Data JPA, Hibernate, Flyway

**Время:** ~10 часов · **Модуль Gradle:** `:ch08-spring-data-jpa`

## Цели главы

- Описывать таблицы сущностями JPA, а доступ к ним — интерфейсами Spring Data.
- Строить запросы по имени метода, на JPQL и постранично.
- Описывать связи между сущностями и понимать ленивую загрузку.
- Управлять схемой базы миграциями Flyway.
- Использовать `@Transactional` и находить проблему N+1.

Всё, что в главе 05 ты писал руками (SQL, `ResultSet`, DAO, транзакции), здесь делают библиотеки. Но понимание главы 05 никуда не девается: под капотом тот же JDBC, и проблемы (N+1, транзакции) решаются, только если понимать, какой SQL уходит в базу.

## Перед началом

Нужна запущенная база. Запусти Docker Desktop и в корне проекта выполни:

```bash
docker compose up -d
```

Таблицы главы лежат в схеме `ch08`. Тесты перед каждой проверкой пересоздают схему через Flyway и заливают тестовые данные, так что испортить их невозможно.

Готовые настройки приложения — в [`application.yml`](shared/src/main/resources/application.yml), первая миграция — в [`V1__create_authors_and_books.sql`](shared/src/main/resources/db/migration/V1__create_authors_and_books.sql), тестовые данные — в [`afterMigrate.sql`](exercises/src/test/resources/db/testdata/afterMigrate.sql).

## Уроки

Каждый урок разбит на шаги «теория → задание → проверка». Команда проверки шага стоит в конце шага.

| # | Урок (теория и задания по шагам) | Файлы | Тесты |
|---|---|---|---|
| 1 | [Сущности и репозитории](theory/01-entities-repositories.md) | `Author`, `AuthorRepository` | `EntitiesTest` |
| 2 | [Связи и запросы](theory/02-relations-queries.md) | `Book`, `Author`, `BookRepository` | `RelationsQueriesTest` |
| 3 | [Миграции, транзакции, N+1](theory/03-transactions.md) | миграция V2, `Book`, `LibraryService`, `BookRepository` | `TransactionsTest` |

Твой код лежит в [`exercises/src/main/java/course/ch08/library/`](exercises/src/main/java/course/ch08/library/), твоя миграция — в [`exercises/src/main/resources/db/migration/`](exercises/src/main/resources/db/migration/).

Уроки идут строго по порядку: сущность `Book` (урок 2) ссылается на `Author` (урок 1), а сервис (урок 3) работает с репозиторием книг. Пока урок не сделан, тесты следующих уроков красные с сообщениями вида «В контейнере нет бина ...».

```bash
./gradlew :ch08-spring-data-jpa:test
./gradlew :ch08-spring-data-jpa:test --tests "*RelationsQueriesTest"
./gradlew :ch08-spring-data-jpa:test -Psolutions
```

После уроков: [шпаргалка](cheatsheet.md) и вопросы ниже.

## Вопросы для самопроверки

1. Чем JPA отличается от Hibernate, а Hibernate — от Spring Data JPA?
   <details><summary>Ответ</summary>JPA — стандарт (аннотации и интерфейсы). Hibernate — его реализация, которая генерирует SQL. Spring Data JPA — надстройка Spring, которая создаёт реализации репозиториев по интерфейсам и именам методов.</details>
2. Почему сущность не может быть record?
   <details><summary>Ответ</summary>Hibernate создаёт объект пустым конструктором и заполняет поля, а также меняет их при загрузке и отслеживает изменения. Поля record неизменяемы, а пустого конструктора у него нет.</details>
3. Зачем `@Enumerated(EnumType.STRING)`?
   <details><summary>Ответ</summary>Без неё enum хранится номером значения. Добавление значения в середину enum сдвинет номера, и данные в базе станут неверными. По имени хранить надёжно.</details>
4. Что делает `mappedBy` в `@OneToMany`?
   <details><summary>Ответ</summary>Говорит, что связь уже описана на другой стороне (в поле <code>@ManyToOne</code>), и внешний ключ хранится там. Без него Hibernate посчитает связь отдельной и будет искать для неё таблицу-связку.</details>
5. Почему применённую миграцию Flyway нельзя менять?
   <details><summary>Ответ</summary>Она уже выполнена на других базах (у коллег, на стендах, в боевой среде), и изменения в файле туда не попадут. Flyway хранит контрольную сумму и не стартует при расхождении. Исправления делают новой миграцией.</details>
6. Почему внутри `@Transactional`-метода не нужен `save()` после изменения сущности?
   <details><summary>Ответ</summary>Загруженная сущность управляется Hibernate. Перед фиксацией транзакции он сравнивает её с исходным состоянием и сам выполняет <code>UPDATE</code> (dirty checking).</details>
7. Что такое проблема N+1 и как её решать?
   <details><summary>Ответ</summary>Один запрос загружает N объектов, а затем для ленивой связи каждого уходит ещё по запросу. Решение — загрузить связь тем же запросом: <code>join fetch</code> в JPQL или <code>@EntityGraph</code>. Делать связь <code>EAGER</code> не помогает.</details>
8. Почему `@Transactional` не сработает, если метод вызван из другого метода того же класса?
   <details><summary>Ответ</summary>Транзакцию открывает прокси-объект Spring вокруг бина. Вызов через <code>this</code> идёт мимо прокси.</details>
