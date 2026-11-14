# Урок 1. Spring Boot: первое приложение

В главе 06 ты собирал контейнер Spring руками: конфигурация, сканирование, файл настроек. **Spring Boot** делает всё это сам и добавляет встроенный веб-сервер. Одна аннотация и один метод `main` — и у тебя работающее HTTP-приложение. В уроке 4 шага.

## Как проходить урок

- Работаешь с файлами [`LibraryApplication.java`](../exercises/src/main/java/course/ch07/LibraryApplication.java), пакетом [`hello/`](../exercises/src/main/java/course/ch07/hello/) и файлом настроек [`application.yml`](../exercises/src/main/resources/application.yml).
- Проверка шага: команда в конце шага или зелёная стрелка возле теста в [`SpringBootBasicsTest.java`](../exercises/src/test/java/course/ch07/SpringBootBasicsTest.java).
- Задание говорит, **что** должно получиться. **Как** — решаешь ты. Эталон на крайний случай лежит в [`solutions/`](../solutions/src/main/).

Тесты главы поднимают приложение целиком и отправляют в него HTTP-запросы через **MockMvc** — имитацию HTTP без настоящего сервера. Пока приложение не стартует (шаг 1), красными будут **все** тесты главы, не только этого урока.

## Что делает Spring Boot

| Без Boot (глава 06) | Со Spring Boot |
|---|---|
| сам пишешь `@Configuration` и `@ComponentScan` | одна аннотация `@SpringBootApplication` |
| сам создаёшь `ObjectMapper`, `DataSource`... | **автоконфигурация** создаёт их, если видит нужную библиотеку |
| подбираешь совместимые версии библиотек | **стартеры** и единый список версий |
| ставишь и настраиваешь веб-сервер | Tomcat встроен в приложение |
| подключаешь файл настроек | `application.yml` читается автоматически |

**Стартер** — зависимость, которая тянет за собой набор согласованных библиотек. Открой [`build.gradle.kts`](../build.gradle.kts) главы: `spring-boot-starter-web` — это Spring MVC, Jackson и встроенный Tomcat сразу. Аналогия из фронтенда: как `create-react-app` или шаблон Vite, только в виде зависимости.

**Автоконфигурация** — набор готовых конфигураций с условиями: «если в проекте есть Jackson и нет своего `ObjectMapper`, создай стандартный». Поэтому в Boot-приложении почти ничего не нужно настраивать руками, а если нужно — свой бин заменяет автоматический.

Новый проект на Spring Boot обычно создают на сайте [start.spring.io](https://start.spring.io/) (Spring Initializr): выбираешь стартеры, скачиваешь готовый каркас. Для курса каркас уже создан.

## Как запустить по-настоящему

Тесты работают без сервера. Но приложение можно и запустить:

```bash
./gradlew :ch07-spring-boot-rest:bootRun
```

Сервер стартует на `http://localhost:8080`. Запросы удобно отправлять из браузера (для GET), через `curl` или из Postman. Остановить сервер: `Ctrl+C` в терминале.

```bash
curl http://localhost:8080/api/hello
```

---

## Шаг 1. Главный класс приложения

### Теория

Spring Boot-приложение начинается с класса, помеченного `@SpringBootApplication`, и метода `main`, который запускает приложение:

```java
@SpringBootApplication
public class ShopApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShopApplication.class, args);
    }
}
```

`@SpringBootApplication` объединяет три аннотации:

- `@Configuration` — класс является конфигурацией;
- `@ComponentScan` — искать бины в пакете этого класса и во всех вложенных;
- `@EnableAutoConfiguration` — включить автоконфигурацию.

Отсюда важное правило: **главный класс кладут в корневой пакет приложения**. Классы вне его пакета (и вложенных) Spring не найдёт.

Тесты с `@SpringBootTest` ищут этот класс сами, поднимаясь по пакетам вверх от пакета теста.

### Задание

Открой `LibraryApplication.java`. Метод `main` уже написан. Сделай класс главным классом Spring Boot-приложения.

Что должно получиться:

| Проверка | Результат |
|---|---|
| приложение стартует | в контейнере есть готовый бин `BookStore` из пакета `course.ch07.books` |

### Проверка

```bash
./gradlew :ch07-spring-boot-rest:test --tests "*SpringBootBasicsTest.step01*"
```

---

## Шаг 2. Первый эндпоинт

### Теория

**Эндпоинт** — пара «HTTP-метод + адрес», на которую отвечает приложение: `GET /api/books`, `POST /api/members`. Обрабатывает запросы **контроллер** — бин, помеченный `@RestController`:

```java
@RestController
@RequestMapping("/api/status")          // общая часть адреса для всех методов класса
public class StatusController {

    @GetMapping                         // GET /api/status
    public String status() {
        return "OK";
    }

    @GetMapping("/version")             // GET /api/status/version
    public String version() {
        return "1.0";
    }
}
```

- Аннотации `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping` связывают метод с HTTP-методом и адресом.
- То, что метод вернул, становится телом ответа. Строка отдаётся как есть, объект превращается в JSON (через Jackson, как в главе 04). Статус по умолчанию — 200.
- `@RequestMapping` на классе необязателен, он просто убирает повтор общей части адреса.

Сравни с Express: `app.get("/api/status", (req, res) => res.send("OK"))`. Идея та же, только маршрут описан аннотацией над методом.

### Задание

Открой `HelloController.java`, найди `// ШАГ 2`.

Сделай класс контроллером, а метод `hello` — обработчиком запроса `GET /api/hello`. В ответ приходит текст `Hello, Library!`.

Что должно получиться:

| Запрос | Ответ |
|---|---|
| `GET /api/hello` | `200`, `Hello, Library!` |

### Проверка

```bash
./gradlew :ch07-spring-boot-rest:test --tests "*SpringBootBasicsTest.step02*"
```

---

## Шаг 3. Параметры запроса

### Теория

Данные из запроса попадают в метод через параметры с аннотациями:

| Откуда | Аннотация | Пример адреса | Аналог в Express |
|---|---|---|---|
| часть пути | `@PathVariable` | `/api/books/42` | `req.params.id` |
| строка запроса | `@RequestParam` | `/api/books?author=martin` | `req.query.author` |
| тело запроса | `@RequestBody` | JSON в теле `POST` | `req.body` |

```java
@GetMapping("/api/orders/{id}")
public String order(@PathVariable long id,                               // {id} из адреса
                    @RequestParam(defaultValue = "short") String view) {  // ?view=..., если нет — "short"
    ...
}
```

- Имя переменной пути в фигурных скобках совпадает с именем параметра метода.
- Spring сам превращает текст из адреса в нужный тип: `long`, `int`, `boolean`, `LocalDate`.
- `@RequestParam` по умолчанию обязателен: без него запрос получит ответ 400. Сделать его необязательным можно через `defaultValue` или `required = false` (тогда значение будет `null`).

### Задание

Найди в `HelloController.java` блок `// ШАГ 3`.

Метод `helloName` обрабатывает `GET /api/hello/{name}`: здоровается с человеком, чьё имя указано в адресе. Язык приветствия выбирается необязательным параметром строки запроса `lang`: для `ru` приветствие русское, во всех остальных случаях и когда параметра нет — английское.

Что должно получиться:

| Запрос | Ответ |
|---|---|
| `GET /api/hello/Ann` | `Hello, Ann!` |
| `GET /api/hello/Ann?lang=ru` | `Привет, Ann!` |
| `GET /api/hello/Bob?lang=en` | `Hello, Bob!` |

### Проверка

```bash
./gradlew :ch07-spring-boot-rest:test --tests "*SpringBootBasicsTest.step03*"
```

---

## Шаг 4. Настройки приложения

### Теория

Spring Boot читает настройки из файла `src/main/resources/application.yml` (или `application.properties`). Формат YAML — вложенность отступами, как в `docker-compose.yml`:

```yaml
server:
  port: 8081            # стандартная настройка Boot: порт сервера

shop:                   # свои настройки приложения
  name: Book Shop
  delivery-days: 3
```

В главе 06 ты читал отдельные значения через `@Value`. В Spring Boot для группы связанных настроек есть способ удобнее — **`@ConfigurationProperties`**. Настройки с общим префиксом собираются в один объект:

```java
@ConfigurationProperties(prefix = "shop")
public record ShopProperties(String name, int deliveryDays) { }
```

- Имена в файле пишут через дефис (`delivery-days`), в Java — в camelCase (`deliveryDays`). Spring сопоставляет их сам.
- Чтобы Spring нашёл такие классы, на главный класс приложения добавляют `@ConfigurationPropertiesScan`.
- Объект настроек — обычный бин: его получают через конструктор.

Объект, который вернул метод контроллера, Spring превращает в JSON. Record с настройками тоже.

Значения в `application.yml` можно переопределить при запуске, не трогая файл: переменной окружения (`SHOP_NAME=...`) или аргументом (`--shop.name=...`). Так одно и то же приложение настраивают для разных сред.

### Задание

1. В [`application.yml`](../exercises/src/main/resources/application.yml) добавь настройки библиотеки с префиксом `library`: название `City Library`, срок выдачи 21 день, не больше 3 книг на руках.
2. Сделай record `LibraryProperties` объектом настроек с этим префиксом и подключи поиск таких классов в приложении.
3. Напиши `InfoController`: на запрос `GET /api/info` он отвечает объектом настроек библиотеки.

Что должно получиться:

| Запрос | Ответ |
|---|---|
| `GET /api/info` | `{"name": "City Library", "loanDays": 21, "maxBooks": 3}` |

### Проверка

```bash
./gradlew :ch07-spring-boot-rest:test --tests "*SpringBootBasicsTest.step04*"
```

---

## Урок пройден

```bash
./gradlew :ch07-spring-boot-rest:test --tests "*SpringBootBasicsTest"
```

Должно быть `passed 4 / 4`. Сравни с [эталоном](../solutions/src/main/) и отметь урок в [`PROGRESS.md`](../../../PROGRESS.md).

Запусти приложение по-настоящему (`bootRun`) и открой в браузере `http://localhost:8080/api/info`.

## Что запомнить

| Задача | Как |
|---|---|
| главный класс | `@SpringBootApplication` + `SpringApplication.run`, в корневом пакете |
| контроллер | `@RestController`, общий адрес — `@RequestMapping` |
| обработчик | `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping` |
| часть адреса | `@PathVariable` |
| строка запроса | `@RequestParam`, необязательный — `defaultValue` или `required = false` |
| свои настройки | `application.yml` + `@ConfigurationProperties` + `@ConfigurationPropertiesScan` |

## Почитать глубже (необязательно)

- Spring Guides — Building a RESTful Web Service: https://spring.io/guides/gs/rest-service
- Spring Boot Reference — Externalized Configuration: https://docs.spring.io/spring-boot/reference/features/external-config.html
- Baeldung — Guide to @ConfigurationProperties in Spring Boot: https://www.baeldung.com/configuration-properties-in-spring-boot
