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
- Время: ~10 ч/неделю, 10–12 недель.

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
- **React + TypeScript (Vite)** только в итоговом проекте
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

## Требования к качеству

- Весь код компилируется на Java 21. Тесты проходят на `solutions` (`-Psolutions`) и падают на `exercises`.
- Никаких устаревших API (`javax.*` → `jakarta.*`, `WebSecurityConfigurerAdapter` не использовать).
- Код в стиле реальных проектов: конструкторное внедрение, `final`-поля, понятные имена, без лишней магии.
- Каждый Javadoc задачи содержит: что сделать, пример входа/выхода, подсказку.
- В конце каждой главы — «Шпаргалка» (cheatsheet.md, 1 страница) и 5 вопросов для самопроверки с ответами в `<details>`.

## Порядок работы

1. Сначала создать корневые файлы: `README.md`, `PROGRESS.md`, Gradle-обвязку, `docker-compose.yml`, главу `00`. Проверить `./gradlew build`.
2. Дальше по одной главе: теория → задачи → тесты → решения → прогон `./gradlew :chXX:test -Psolutions` (должно быть зелёным) и `./gradlew :chXX:test` (должно быть красным, но компилироваться).
3. После каждой главы обновить `PROGRESS.md` и показать краткий отчёт.
4. Мини-проекты — сразу после соответствующих глав, итоговый — в конце.
