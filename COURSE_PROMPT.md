# Промпт для генерации курса «Java Backend для React-разработчика»

> Рекомендуемая модель: **Claude Opus 5.5** (лучше держит структуру большого курса и выдаёт код, который компилируется).
> Генерировать по одной главе за раз (см. «Порядок работы» в конце).

---

## Роль и контекст

Ты — опытный Java/Spring-разработчик и преподаватель. Создай практический курс.

**Студент:**
- Frontend-разработчик на React/TypeScript, база IT есть (HTTP, REST, JSON, Git, npm, async).
- Базовый синтаксис Java знает примерно, его нужно углубить.
- Цель: перейти на работе в fullstack (React + Java). Рабочий домен — MDM (мастер-данные, справочники, обмен XML).
- Основная часть (00–13 и Library Hub) рассчитана на ~10 ч/неделю, 10–12 недель. Продолжение (14–23 и Mini MDM Platform) проходить после неё в отдельном темпе.

**Принципы курса:**
- Теория проработанная, в стиле w3schools.com/java и freeCodeCamp: каждое понятие объясняется с нуля, без академической глубины, но и без пропусков.
- Где возможно, сравнивать с JS/TS/React («`Optional` — это примерно `?.` + `??`», «`@RestController` — как express-роутер», «Gradle — как npm + package.json»).
- Формат как во freeCodeCamp: прочитал тему, сразу закрепил задачей, тест загорелся зелёным.
- Только реальные, общеизвестные ссылки: dev.java, docs.oracle.com, docs.spring.io, spring.io/guides, baeldung.com, hibernate.org, github.com/FasterXML, postgresql.org, postgrestutorial.com, junit.org, testcontainers.com, flywaydb.org, docs.docker.com. Ссылки не выдумывать. Если не уверен в точном URL, давать корень раздела документации.
- Язык материалов — русский, код и идентификаторы — на английском.

## Технический стек

- **Java 21** (records, sealed, pattern matching, `var`, text blocks)
- **Gradle (Kotlin DSL)** с wrapper, multi-project build
- **Spring Boot 3.x**: Web, Validation, Data JPA, Security
- **PostgreSQL 16** + **Hibernate/JPA**, **Flyway**
- **Jackson** (JSON) + **jackson-dataformat-xml** (XML-модели)
- **JUnit 5, AssertJ, Mockito, Testcontainers**
- **Docker / docker-compose**
- **React + TypeScript (Vite)** только в проекте Library Hub
- IDE: IntelliJ IDEA Community

## Структура репозитория

```
*current-repo*/
├── README.md                  # как пользоваться курсом, как запускать тесты, карта курса
├── PROGRESS.md                # чек-лист всех уроков/задач/проектов
├── settings.gradle.kts        # подключает все модули глав
├── build.gradle.kts           # общие настройки (Java 21, JUnit 5, AssertJ)
├── gradlew / gradlew.bat
├── docker-compose.yml         # PostgreSQL для глав с БД
└── chapters/
    └── 03-streams/
        ├── README.md          # обзор главы, цели, порядок уроков, ссылки
        ├── theory/
        │   ├── 01-lambdas.md
        │   └── 02-collectors.md
        ├── exercises/         # Gradle-модуль: код с TODO + тесты
        │   ├── src/main/java/...
        │   └── src/test/java/...
        └── solutions/         # эталонные решения (те же пакеты и классы)
            └── src/main/java/...
```

**Механизм проверки:**
- `./gradlew :ch03-streams:test` прогоняет тесты на коде студента из `exercises/src/main`.
- `./gradlew :ch03-streams:test -Psolutions` прогоняет те же тесты на `solutions/src/main` (подмена `sourceSets.main` по свойству). Так проверяется, что эталон проходит тесты.
- Код заданий **обязан компилироваться**: незаполненные методы бросают `UnsupportedOperationException("ШАГ N ещё не сделан")`, поэтому тесты падают красным, а не ломают сборку.
- Тест на каждую задачу назван понятно (`@DisplayName("Шаг 3 · группирует заказы по статусу")`). Сообщения assert подсказывают, что не так.

## Формат урока (theory/*.md) — утверждённый паттерн

Урок — **один md-файл**, разбитый на шаги. Вступление «Как проходить урок» (какие два файла открыть, как запускать проверку), затем шаги, в конце «Что запомнить» и «Почитать глубже».

Каждый шаг:

1. **Теория** — всё, что нужно для этого шага, подробно: подразделы `####` по темам; в каждом «что это → синтаксис → полный запускаемый пример с `main` и блоком «Вывод:» → детали, частые ошибки, сравнение с JS/TS»; в конце «#### Коротко». Примеры на другом предмете (не на задаче шага), чтобы не стать готовым решением.
2. **Задание** — формулирует, **ЧТО нужно получить, а не КАК**:
   - где писать: файл и маркер `// ШАГ N`;
   - что получает метод/класс, что должен вернуть, какие особые случаи учесть;
   - **без** пошагового алгоритма и **без** названий конструкций и методов, которыми решать (`if`, цикл, `isBlank`...). Инструменты даёт теория шага, выбирает ученик;
   - тон: «Строку с throw можно удалить. Метод должен вернуть приветствие с именем из параметра. Не забудь про случай, когда имя не передано».
3. **Что должно получиться** — таблица «вызов → результат».
4. **Проверка** — команда `./gradlew :chNN-name:test --tests "*XxxTest.stepNN*"`.

Спойлеров с каркасом решения нет. Если ученик застрял, он смотрит эталон в `solutions/`.

В Java-файле: баннер `// ШАГ N` с однострочным описанием, пометка «твой код здесь ↓», заглушка `throw new UnsupportedOperationException("ШАГ N ещё не сделан")`.
В тестах: методы `stepNN_...`, `@DisplayName("Шаг N · ...")`, подсказка о причине ошибки в `.as(...)`.

Размер шага — средний: один метод или небольшой класс целиком. 5–8 шагов на урок, последний может быть со звёздочкой.

## Типы шагов

- **Написать** — реализовать метод или класс по описанию.
- **Исправить баг** — код написан, но работает неверно. В задании описано правильное поведение, место ошибки не называется.
- **Отрефакторить** — код работает, но написан плохо. Переписать, сохранив зелёные тесты.
- **Сконфигурировать** — аннотации, бины, `application.yml`, миграции.

## Программа курса

| # | Модуль | Темы | Неделя |
|---|---|---|---|
| 00 | `ch00-setup` | JDK 21, IntelliJ, Gradle (vs npm), структура проекта, запуск тестов, Docker Postgres. Карта «JS/TS → Java» | 1 |
| 01 | `ch01-oop-core` | Классы, интерфейсы, абстрактные классы, `record`, `enum`, `sealed`, `equals/hashCode/toString`, иммутабельность, исключения (checked/unchecked, свои исключения), `try-with-resources` | 1–2 |
| 02 | `ch02-collections-generics` | Generics (`<T>`, `? extends`/`? super` кратко), List/Set/Map и их реализации, когда что брать, `Comparable`/`Comparator`, `Optional`, утилиты `Collections`, `Arrays`, `Objects`, `String`/`StringBuilder` | 2 |
| 03 | `ch03-streams` | Лямбды, method references, функциональные интерфейсы (`Function`, `Predicate`, `Supplier`, `Consumer`), Stream API: `map/filter/reduce/flatMap/sorted/distinct`, `Collectors` (`groupingBy`, `partitioningBy`, `toMap`, `joining`, downstream-коллекторы), `Optional`-цепочки, `java.time` | 3 |
| 🔨 | **Мини-проект 1** | **Анализатор данных (CLI):** загрузка CSV пользователей/заказов, отчёты на Stream API, вывод топов и агрегатов. Только чистая Java | 4 |
| 04 | `ch04-jackson-json-xml` | `ObjectMapper`, `XmlMapper`, сериализация/десериализация, аннотации `@JsonProperty`, `@JsonIgnore`, `@JsonFormat`, `@JacksonXmlRootElement`, `@JacksonXmlProperty(isAttribute)`, `@JacksonXmlElementWrapper`, `@JacksonXmlText`, вложенные списки, даты, records + Jackson, кастомный сериализатор. Пример в духе MDM: выгрузка/загрузка справочника в XML | 4–5 |
| 05 | `ch05-sql-jdbc` | Повтор SQL (JOIN, GROUP BY, индексы, транзакции, ограничения), PostgreSQL в Docker, JDBC: `Connection`, `PreparedStatement`, `ResultSet`, транзакции вручную, паттерн **DAO** (интерфейс + реализация), SQL-инъекции | 5 |
| 🔨 | **Мини-проект 2** | **CRUD DAO на JDBC + XML-обмен:** консольное приложение «Справочник», CRUD через DAO, импорт/экспорт XML через Jackson | 6 |
| 06 | `ch06-spring-core` | IoC/DI (зачем, сравнение с React Context/props), `@Component/@Service/@Repository`, `@Configuration` + `@Bean`, внедрение через конструктор, scopes, профили, `@Value`/`@ConfigurationProperties`, жизненный цикл бина | 6–7 |
| 07 | `ch07-spring-boot-rest` | Стартеры, автоконфигурация, `application.yml`, `@RestController`, `@GetMapping/...`, `@PathVariable/@RequestParam/@RequestBody`, `ResponseEntity`, DTO, Bean Validation (`@Valid`, `@NotBlank`...), `@RestControllerAdvice` + единый формат ошибок (ProblemDetail), springdoc-openapi/Swagger, JSON **и XML** ответы через content negotiation | 7 |
| 08 | `ch08-spring-data-jpa` | Entity, `@Id`/генерация, связи `@OneToMany/@ManyToOne/@ManyToMany`, owning side, `FetchType`, проблема N+1 и `@EntityGraph`/`JOIN FETCH`, `JpaRepository`, derived queries, `@Query`, пагинация и сортировка, `@Transactional` (границы, readOnly), **Flyway**-миграции, `ddl-auto=validate` | 8 |
| 09 | `ch09-architecture` | Слоистая архитектура Controller → Service → Repository, DTO vs Entity, маппинг (вручную и MapStruct), DAO vs Repository, SOLID на примерах, паттерны: Builder, Factory, Strategy, Template Method, Adapter. Обработка ошибок по слоям. Структура пакетов: package-by-layer vs package-by-feature | 9 |
| 🔨 | **Мини-проект 3** | **REST CRUD API «Каталог»** на Spring Boot + JPA + Flyway: 3–4 связанные таблицы, пагинация, валидация, ошибки, импорт/экспорт XML-эндпоинтом | 9–10 |
| 10 | `ch10-testing` | JUnit 5, AssertJ, Mockito (`@Mock`, `when/verify`), unit-тесты сервисов, `@WebMvcTest` + MockMvc, `@DataJpaTest`, Testcontainers с PostgreSQL, пирамида тестирования | 10 |
| 11 | `ch11-security-jwt` | Spring Security: filter chain, `SecurityFilterChain`, `UserDetailsService`, `PasswordEncoder` (BCrypt), регистрация/логин, JWT (выдача, проверка, фильтр), роли `USER/ADMIN`, `@PreAuthorize`, CORS для React | 11 |
| 12 | `ch12-docker-ops` | Dockerfile для Spring Boot (multi-stage), docker-compose (app + db), профили `dev/prod`, переменные окружения, логирование (SLF4J/Logback), Actuator health | 11 |
| 13 | `ch13-react-integration` | Контракт API для фронта: DTO, пагинация, формат ошибок, CORS, генерация TS-клиента из OpenAPI, хранение JWT на клиенте, обработка 401/403 | 12 |
| 🏁 | **Итоговый проект** | См. ниже | 12+ |

## Итоговый проект: «Library Hub»

Сервис библиотеки (простой домен с авторизацией и классическими таблицами):

- **Таблицы:** `users`, `roles` (или enum), `authors`, `books`, `book_authors` (N:M), `loans` (выдачи: user ↔ book, даты, статус).
- **Функции:**
  - регистрация/логин, JWT, роли USER/ADMIN;
  - ADMIN: CRUD книг и авторов, импорт/экспорт каталога в **XML** (Jackson XML; связь с рабочим MDM-контекстом);
  - USER: поиск книг (фильтры + пагинация), взять/вернуть книгу, мои выдачи;
  - отчёты на Stream API (топ книг, просрочки).
- **Бэкенд:** Spring Boot, слоистая архитектура, DTO + MapStruct, Flyway, валидация, единый формат ошибок, Swagger.
- **Тесты:** unit (Mockito), `@WebMvcTest`, интеграционные с Testcontainers.
- **Фронтенд:** React + TS (Vite): логин, список книг с пагинацией, карточка книги, «мои выдачи», админка CRUD.
- **Инфраструктура:** docker-compose (postgres + backend + frontend), README с запуском одной командой.

Итоговый проект выдать **не готовым кодом**, а как:
1. `SPEC.md` — требования, ER-диаграмма (mermaid), список эндпоинтов, критерии приёмки;
2. `MILESTONES.md` — 6–8 этапов, у каждого: цель, подсказки, ссылки на главы;
3. скелет проекта (build, docker-compose, пустые пакеты) + **приёмочные тесты** на каждый этап;
4. `solution/` — эталонная реализация.

Мини-проекты оформить так же, только компактнее (SPEC + скелет + тесты + solution).

## Часть 2. Работа с корпоративным Java-бэкендом Unidata

Цель — научиться прослеживать запрос от действия в React до SQL и поискового индекса, находить место для изменения бизнес-логики и проверять результат тестом. Сохранить формат уроков, заданий и проверки из первой части. Для сквозных примеров использовать справочник товаров с фиксированными полями.

| # | Модуль | Темы и практический результат |
|---|---|---|
| 14 | `ch14-advanced-java` | Reflection, собственные аннотации, retention и target, Java IO/NIO, потоки байтов и символов, кодировки, буферизация. Прочитать большой файл построчно и сопоставить колонки с полями по аннотациям. |
| 15 | `ch15-advanced-spring` | Spring Framework без Boot, иерархия контекстов, регистрация компонентов разных модулей, Spring AOP, прокси, вызовы внутри одного бина, события. Проследить, как вызов попадает в прокси и когда срабатывает обработчик события. |
| 16 | `ch16-spring-jdbc-postgres` | Spring JDBC, JdbcTemplate, NamedParameterJdbcTemplate, RowMapper, пакетные операции, SQL в XML-ресурсах, регистрация миграций. TransactionTemplate, propagation, изоляция, блокировки и откат. CTE, оконные функции, EXPLAIN ANALYZE. Реализовать DAO и проверить откат импорта при ошибке. |
| 17 | `ch17-jaxrs-cxf` | JAX-RS, Apache CXF, регистрация ресурсов, параметры, фильтры, ExceptionMapper, модели запросов и ответов (RO), конвертеры. Gradle Groovy DSL, сборка WAR, развёртывание в Tomcat. Поднять эндпоинт и проверить HTTP-контракт. |
| 18 | `ch18-jaxb-xsd` | XML namespaces, XSD, ограничения схемы, генерация Java-классов через XJC, JAXB, чтение и запись XML, валидация. Импортировать справочник и показать причину ошибки в некорректном файле. |
| 19 | `ch19-enterprise-architecture` | Границы модулей и зависимости, публичные интерфейсы и реализации, RO → Context → DTO → RO, PO и DAO. Pipeline, Segment, Executor, Chain of Responsibility, Command, Observer, Decorator, Composite. Добавить этап проверки записи и доказать тестом, что при ошибке сохранение не вызывается. |
| 20 | `ch20-opensearch` | Индексы, mapping, анализаторы, text и keyword, запросы, фильтры, сортировка, пагинация, агрегации, пакетная индексация и переиндексация. Найти причину расхождения между PostgreSQL и поисковой выдачей. |
| 21 | `ch21-spring-batch` | Job, Step, JobRepository, параметры запуска, Reader, Processor, Writer, chunk, границы транзакций, retry, skip, restart, назначение Partitioning. Возобновить прерванную массовую загрузку без дубликатов. |
| 22 | `ch22-hazelcast-jms` | Hazelcast, распределённый кеш, TTL и инвалидация. JMS, очереди и топики, отправка и получение сообщений, подтверждение, повторная доставка и идемпотентность. Проверить обновление кеша после изменения записи и повторной доставки события. |
| 23 | `ch23-unidata-debugging` | Практикум в IntelliJ IDEA. Поиск реализаций и мест вызова, точки останова, стек вызовов, Evaluate Expression, удалённая отладка локального Tomcat. Проследить сохранение записи в Unidata, найти SQL, этап индексации и подходящий тест. |

### Совместимость с рабочим проектом

- В начале второй части объяснить различия между Java 21 и 11, Spring Boot 3 и Spring Framework 5.3, Spring MVC и JAX-RS, Jakarta и Java EE. Сопоставлять новые инструменты с уже изученными в главах 04–09.
- Для примеров, воспроизводящих стек Unidata, изолировать зависимости в отдельных Gradle-модулях. Использовать совместимый с Java 11 код, Spring Framework 5.3.x, CXF 3.x, `javax.ws.rs`, JAXB 2.x и Tomcat 9 там, где они нужны. Основную сборку курса оставить на JDK 21. Не смешивать несовместимые версии библиотек в одном модуле.
- Для практикума использовать локальный репозиторий `E:\Unidata\unidata-platform` только для чтения. Проверить путь вызова по актуальным исходникам, начиная с `DataRecordsRestService.upsertEntity`, `AbstractDataRestService.executeUpsert` и `DataRecordsServiceImpl.upsertRecord`. Показать, как найти регистрацию исполнителей и запрос в `records-sql.xml`. Для отладки и автопроверки предусмотреть учебный пример, работающий без корпоративного Nexus и запущенной Unidata.

## Итоговый проект второй части — Mini MDM Platform

Учебный бэкенд справочника товаров. Реализовать сквозной сценарий от загрузки XML до поиска товара через REST.

- Принимать XML по XSD через JAXB, запускать массовый импорт через Spring Batch и возвращать статус задания.
- Для ручного сохранения и импорта использовать общую цепочку проверки и записи через Spring JDBC в PostgreSQL. Отдавать ошибки через JAX-RS/CXF с указанием проблемного поля.
- После успешной фиксации изменений обновлять поисковый индекс OpenSearch и инвалидировать кеш Hazelcast через события JMS. Предусмотреть повторную обработку сообщения.
- Проверить приёмочными тестами успешный импорт, ошибку схемы, откат записи, повторный запуск задания, поиск и обновление кеша. Подготовить локальный запуск зависимостей через Docker Compose и развёртывание WAR в Tomcat.
- Выдать в том же формате, что и Library Hub — SPEC.md, MILESTONES.md, скелет, приёмочные тесты и отдельное эталонное решение.

## Требования к качеству

- Весь код компилируется на Java 21. Тесты проходят на `solutions` (`-Psolutions`) и падают на `exercises`.
- В первой части использовать современные Jakarta API. Во второй части применять `javax` для совместимости со стеком Unidata, как описано выше. `WebSecurityConfigurerAdapter` не использовать.
- Код в стиле реальных проектов: конструкторное внедрение, `final`-поля, понятные имена, без лишней магии.
- Каждый Javadoc задачи содержит: что сделать, пример входа/выхода, подсказку.
- В конце каждой главы — «Шпаргалка» (cheatsheet.md, 1 страница) и 5 вопросов для самопроверки с ответами в `<details>`.

## Порядок работы

1. Сначала создать корневые файлы: `README.md`, `PROGRESS.md`, Gradle-обвязку, `docker-compose.yml`, главу `00`. Проверить `./gradlew build`.
2. Дальше по одной главе: теория → задачи → тесты → решения → прогон `./gradlew :chXX:test -Psolutions` (должно быть зелёным) и `./gradlew :chXX:test` (должно быть красным, но компилироваться).
3. После каждой главы обновить `PROGRESS.md` и показать краткий отчёт.
4. Мини-проекты — сразу после соответствующих глав. После главы 13 — Library Hub, затем главы 14–23 по одной, после главы 23 — Mini MDM Platform.
