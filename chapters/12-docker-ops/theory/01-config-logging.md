# Урок 1. Конфигурация и логи

Одно и то же приложение работает в разных местах: на твоей машине, в тестах, на сервере. Код один, а адрес базы, секреты и уровень подробности логов — разные. В этом уроке 3 шага: профили и переменные окружения, типизированные настройки с проверкой, номер запроса в логах.

## Как проходить урок

- Настройки: [`application.yml`](../exercises/src/main/resources/application.yml), [`application-dev.yml`](../exercises/src/main/resources/application-dev.yml), [`application-prod.yml`](../exercises/src/main/resources/application-prod.yml).
- Код: [`config/AppProperties.java`](../exercises/src/main/java/course/ch12/config/AppProperties.java), [`logging/RequestIdFilter.java`](../exercises/src/main/java/course/ch12/logging/RequestIdFilter.java).
- Готово: приложение с одним адресом `GET /api/stats` ([`StatsController`](../shared/src/main/java/course/ch12/web/StatsController.java)) и миграция Flyway.
- Тесты поднимают PostgreSQL через Testcontainers (глава 10), нужен запущенный Docker Desktop.
- Проверка шага: команда в конце шага или зелёная стрелка возле теста в [`ConfigTest.java`](../exercises/src/test/java/course/ch12/ConfigTest.java).
- Эталон: [`solutions/src/main/`](../solutions/src/main/).

---

## Шаг 1. Профили и переменные окружения

### Теория

**Профиль** — именованный набор настроек. Spring Boot читает `application.yml` всегда, а `application-<профиль>.yml` — только когда профиль активен. Значения из файла профиля перекрывают общие.

```
application.yml          общее для всех: имя приложения, бизнес-настройки, формат логов
application-dev.yml      машина разработчика: localhost, учебные пароли, подробные логи
application-prod.yml     сервер: всё из переменных окружения
```

Как выбрать профиль:

- переменная окружения `SPRING_PROFILES_ACTIVE=prod` (так делают в контейнерах);
- в тестах `@ActiveProfiles("test")`;
- в `application.yml` — `spring.profiles.default: dev`: профиль, который включается, **только если** никакой не выбран явно. В отличие от `spring.profiles.active`, он не перебивает выбор из окружения.

**Переменные окружения в настройках.** В значении можно сослаться на другую настройку или переменную окружения:

```yaml
spring:
  datasource:
    url: ${DATABASE_URL}                 # обязательно: нет переменной — приложение не стартует
app:
  export-dir: ${EXPORT_DIR:/tmp/export}  # после двоеточия — значение по умолчанию
```

Правило из «двенадцатифакторного приложения»: **конфигурация, которая отличается между окружениями, — в окружении, а не в коде**. Особенно секреты: пароль базы и ключ JWT не должны лежать в репозитории. Для секретов в prod значений по умолчанию не бывает: лучше упасть при старте, чем молча работать с учебным паролем.

Spring Boot умеет и без ссылок: переменная `SPRING_DATASOURCE_URL` сама попадает в `spring.datasource.url` (точки → подчёркивания, всё заглавными). Явные `${...}` нагляднее показывают, что ожидается снаружи.

### Задание

1. В `application.yml` сделай так, чтобы без явного выбора включался профиль `dev`.
2. В `application-dev.yml` опиши запуск на машине разработчика:
   - база курса из `docker compose` (`localhost:5432`, база, пользователь и пароль `course`), таблицы в схеме `ch12` — и для подключения, и для Flyway;
   - секрет JWT для разработки (`app.jwt-secret`, не короче 32 символов) и папка выгрузок `app.storage-dir` внутри проекта;
   - подробные логи пакета `course.ch12`.
3. В `application-prod.yml` опиши запуск на сервере: адрес базы, пользователь и пароль — из переменных `DB_URL`, `DB_USER`, `DB_PASSWORD`, секрет JWT — из `JWT_SECRET`, всё без значений по умолчанию. Папка выгрузок — из `STORAGE_DIR`, по умолчанию `/app/exports`.

Что должно получиться:

| Проверка | Результат |
|---|---|
| `spring.profiles.default` в `application.yml` | `dev` |
| `application-dev.yml` | localhost, база `course`, схема `ch12` для подключения и Flyway, секрет ≥ 32 символов, папка выгрузок |
| запуск с профилем `prod` и переменными `DB_URL` и др. | адрес базы, пользователь, секрет и папка — из переменных |
| запуск с профилем `prod` без `DB_URL` | приложение не стартует |

### Проверка

```bash
./gradlew :ch12-docker-ops:test --tests "*ConfigTest.step01*"
```

---

## Шаг 2. Типизированные настройки с проверкой

### Теория

`@Value("${app.max-loans}")` в десяти классах — это опечатки в строках и отсутствие проверок. Настройки одного раздела собирают в record (глава 06):

```java
@ConfigurationProperties("mail")
@Validated
public record MailProperties(
        @NotBlank String host,
        @Min(1) @Max(65535) int port,
        @NotNull Duration timeout) {
}
```

- `mail.host`, `mail.port`, `mail.timeout` из любых источников (yml, переменные окружения) попадают в поля; имена `kebab-case` в yml сопоставляются с `camelCase` в Java (`max-loans-per-user` → `maxLoansPerUser`);
- Spring сам приводит типы: `Duration` из `30s`, `Path` из строки, `int` из числа;
- `@Validated` + аннотации Bean Validation проверяют значения **при старте**: неверная настройка — приложение не запускается и пишет, какое поле не так. Ошибку конфигурации лучше увидеть сразу, чем в три часа ночи на первом запросе;
- record регистрируется как бин через `@ConfigurationPropertiesScan` (уже стоит на `Ch12Application`) или `@EnableConfigurationProperties`, дальше его внедряют через конструктор.

### Задание

Сделай [`AppProperties`](../exercises/src/main/java/course/ch12/config/AppProperties.java) типизированными настройками раздела `app` с проверкой при старте:

- название не пустое;
- секрет JWT не пустой и не короче 32 символов;
- лимит выдач от 1 до 20;
- папка выгрузок указана.

Что должно получиться:

| Настройки | Результат |
|---|---|
| `app.name=Library`, правильный секрет, `app.max-loans-per-user=5`, `app.storage-dir=/tmp/exports` | бин `AppProperties` с этими значениями, папка — `Path` |
| секрет `short` или пустой | приложение не стартует |
| лимит 0 или 21 | приложение не стартует |
| имя из пробела | приложение не стартует |

### Проверка

```bash
./gradlew :ch12-docker-ops:test --tests "*ConfigTest.step02*"
```

---

## Шаг 3. Номер запроса в логах

### Теория

**Логи** пишут через SLF4J — общий интерфейс, за которым в Spring Boot стоит Logback:

```java
private static final Logger log = LoggerFactory.getLogger(OrderService.class);

log.info("Order {} paid by {}", orderId, customer);   // параметры {}, а не склейка строк
log.debug("Cart details: {}", cart);                  // пишется, только если уровень debug включён
log.error("Payment failed for order {}", orderId, e); // исключение последним аргументом — со стектрейсом
```

Уровни: `ERROR` → `WARN` → `INFO` → `DEBUG` → `TRACE`. Уровень настраивается по пакетам: `logging.level.course.ch12: debug`. В логи не пишут пароли, токены и персональные данные.

**Номер запроса.** В логе сервера перемешаны строки сотен одновременных запросов. Чтобы найти все строки одного запроса, каждой строке добавляют его номер. Для этого есть **MDC** (Mapped Diagnostic Context): словарь, привязанный к текущему потоку. Что положил в MDC — попадает в каждую строку лога этого потока, если формат лога это значение выводит. Формат в `application.yml` уже настроен: `[%X{requestId:-}]`.

Заполнять MDC удобно в **фильтре** — он видит каждый запрос до контроллера и после:

```java
@Component
public class TimingFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        long start = System.nanoTime();
        try {
            chain.doFilter(request, response);            // дальше: другие фильтры, контроллер
        } finally {
            log.info("{} {} took {} ms", request.getMethod(), request.getRequestURI(),
                    (System.nanoTime() - start) / 1_000_000);
        }
    }
}
```

Две ловушки:

- **Потоки переиспользуются.** Сервер обрабатывает запросы пулом потоков. Не убрал значение из MDC — следующий запрос в этом потоке получит чужой номер. Убирать нужно в `finally`.
- **Чужим данным не доверяют.** Если клиент присылает свой номер в заголовке (так делают, чтобы связать логи фронтенда и бэкенда), его проверяют: перевод строки в заголовке позволит подделать строки лога (log injection).

Номер возвращают клиенту в заголовке ответа: пользователь сообщает его в поддержку, и по нему находят все строки.

### Задание

Реализуй [`RequestIdFilter`](../exercises/src/main/java/course/ch12/logging/RequestIdFilter.java):

- у каждого запроса есть номер: из заголовка запроса `X-Request-Id`, если он состоит только из латинских букв, цифр и дефисов и не длиннее 64 символов; иначе — новый UUID;
- номер лежит в MDC под ключом `requestId` всё время обработки запроса и убирается после;
- номер возвращается в заголовке ответа `X-Request-Id`.

Что должно получиться:

| Запрос `GET /api/stats` | Результат |
|---|---|
| с `X-Request-Id: abc-123` | в ответе `X-Request-Id: abc-123`, в логе строка `[abc-123] ... Stats requested: 3 books` |
| без заголовка | в ответе новый UUID |
| с заголовком, в котором перевод строки | в ответе новый UUID, текст заголовка в лог не попал |
| после запроса | в MDC нет `requestId` |

### Проверка

```bash
./gradlew :ch12-docker-ops:test --tests "*ConfigTest.step03*"
```

---

## Урок пройден

```bash
./gradlew :ch12-docker-ops:test --tests "*ConfigTest"
```

Попробуй запуск с профилем dev: `docker compose up -d` в корне курса, затем `./gradlew :ch12-docker-ops:bootRun` и `curl -i localhost:8080/api/stats`. В консоли приложения видны строки с номером запроса.

Сравни с [эталоном](../solutions/src/main/) и отметь урок в [`PROGRESS.md`](../../../PROGRESS.md).

## Что запомнить

| Задача | Как |
|---|---|
| настройки окружения | `application-<профиль>.yml` |
| профиль по умолчанию | `spring.profiles.default` |
| выбрать профиль снаружи | `SPRING_PROFILES_ACTIVE=prod` |
| значение из окружения | `${VAR}`, с запасным значением `${VAR:default}` |
| настройки в record | `@ConfigurationProperties("prefix")` + `@Validated` |
| лог | `LoggerFactory.getLogger(...)`, `log.info("x = {}", x)` |
| контекст в каждой строке лога | MDC в фильтре, очистка в `finally` |

## Почитать глубже (необязательно)

- Spring Boot — Externalized Configuration: https://docs.spring.io/spring-boot/reference/features/external-config.html
- Spring Boot — Logging: https://docs.spring.io/spring-boot/reference/features/logging.html
- The Twelve-Factor App — Config: https://12factor.net/ru/config
