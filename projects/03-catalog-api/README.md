# Мини-проект 3. Catalog API

**Время:** ~10–12 часов · **Модуль Gradle:** `:p03-catalog-api` · **Нужны главы:** 06–09

Ты напишешь REST API каталога товаров: бренды, категории и товары в PostgreSQL. Каталог умеет искать товары постранично с фильтрами и сортировкой, создавать, изменять и удалять их, отвечать понятными ошибками и обмениваться всем каталогом с другими системами в XML. Это обычный бэкенд, с которым работает React-фронтенд: таблица с поиском и пагинацией, форма редактирования, кнопки «выгрузить» и «загрузить».

Готовое приложение работает так:

```bash
curl "http://localhost:8080/api/products?q=globex&category=PHONES&sort=priceCents,desc&size=2"
```

```json
{
  "items": [
    {"id": 5, "sku": "PH-2001", "name": "Globex One", "description": "Flagship phone",
     "brandId": 2, "brandName": "Globex", "categoryId": 2, "categoryCode": "PHONES",
     "priceCents": 5490000, "stock": 7},
    {"id": 6, "sku": "PH-2002", "name": "Globex One Mini", "description": null, ...}
  ],
  "page": 0, "size": 2, "totalElements": 2, "totalPages": 1
}
```

## Что ты соберёшь

```
             ┌──────────────────────────┐   ┌──────────────────────────┐   ┌───────────────────────────┐
  HTTP ────► │ ProductController (4)    │──►│ ProductService (3)       │──►│ ProductRepository (2)     │──┐
             │ ReferenceController (4)  │──►│ ...                      │──►│ Brand/CategoryRepository  │  │
             │ CatalogExchangeCtrl (6)  │──►│ CatalogExchangeService(6)│   └───────────────────────────┘  │
             └──────────┬───────────────┘   └──────────────────────────┘                                  ▼
                        │                                                                   ┌──────────────────────┐
             ApiExceptionHandler (5): ошибки → ProblemDetail                                │ PostgreSQL, схема p03│
                                                                                            │ Flyway: V1 (1)       │
                                                                                            └──────────────────────┘
```

В скобках — номер этапа. Код разложен **по функциям** (урок 1 главы 09): пакет `product` — всё о товарах, `reference` — бренды и категории, `exchange` — обмен XML, `common` — общее для всех.

## Чем проект отличается от уроков

- **Теории нет.** Всё нужное было в главах 06–09. В этапах только ссылки, где это смотреть, и короткие справки о новом.
- **Больше свободы.** Задан контракт: таблицы, адреса API, формат JSON и XML, публичные методы, которые вызывают тесты. Устройство кода внутри — твоё: какие классы, какие методы репозитория, писать маппер вручную или через MapStruct (он подключён).
- **Этапы зависят друг от друга.** Без схемы базы не заработает ничего, без сервиса — контроллер. Проходи по порядку.

## Перед началом

Нужна запущенная база. Запусти Docker Desktop и в корне проекта выполни:

```bash
docker compose up -d
```

Каталог живёт в отдельной схеме `p03`. Перед каждым тестом схема пересоздаётся: Flyway удаляет её, применяет **твои миграции** и загружает демо-данные: 3 бренда, 3 категории, 12 товаров.

## Файлы проекта

| Что | Где |
|---|---|
| твой код | [`exercises/src/main/java/project03/`](exercises/src/main/java/project03/) |
| твоя миграция | [`exercises/src/main/resources/db/migration/V1__create_catalog.sql`](exercises/src/main/resources/db/migration/V1__create_catalog.sql) |
| приёмочные тесты (не менять) | [`exercises/src/test/java/project03/`](exercises/src/test/java/project03/) |
| готовые классы (не менять) | [`shared/src/main/java/project03/`](shared/src/main/java/project03/) |
| настройки приложения | [`shared/src/main/resources/application.yml`](shared/src/main/resources/application.yml) |
| демо-данные | [`shared/src/main/resources/db/demo/afterMigrate.sql`](shared/src/main/resources/db/demo/afterMigrate.sql) |
| файлы для ручной проверки импорта | [`data/`](data/) |
| эталонное решение | [`solutions/`](solutions/src/main/) |

Готовые классы в `shared/`:

| Класс | Что это |
|---|---|
| `CatalogApplication` | главный класс приложения |
| `common.NotFoundException`, `ConflictException`, `BadRequestException` | ошибки сервисов: «нет записи», «противоречит существующим», «запрос составлен неверно» |
| `common.PageResponse<T>` | страница списка в ответе API |
| `reference.BrandResponse`, `CategoryResponse` | бренд и категория в ответе API |
| `product.ProductResponse` | товар в ответе API |
| `product.ProductFilter` | условия поиска товаров |
| `exchange.CatalogXml`, `ProductXml` | файл обмена, аннотации XML уже расставлены |
| `exchange.ImportResult`, `ImportRejectedException` | итог импорта и отказ в импорте со списком ошибок |

## Как работать

1. Прочитай этап: справку и задание.
2. Напиши код в местах, отмеченных `ЭТАП N`. Новые классы создавай в нужном пакете сам.
3. Запусти тесты этапа: команда стоит в конце этапа. В IntelliJ можно нажать зелёную стрелку возле класса `StageNTest`.
4. Все тесты этапа зелёные — переходи к следующему.

Тесты пронумерованы (`1.1`, `1.2`...). Удобно идти по ним сверху вниз. Задание описывает, **что** должно получиться. Если застрял надолго, загляни в эталон, но сначала попробуй сам.

Если приложение не стартует, все тесты падают с одной и той же ошибкой контекста Spring. Читай её с конца: самая нижняя причина `Caused by:` говорит, что не так (например, Hibernate не нашёл колонку, которую ждёт сущность).

---

## Этап 1. Схема базы (миграция Flyway)

### Справка

Миграции Flyway — урок 3 главы 08. Ограничения таблиц и `CHECK` с регулярным выражением — этап 1 мини-проекта 2.

Таблицами управляет только Flyway. Hibernate их не создаёт, а при старте приложения сверяет с ними сущности (`ddl-auto: validate`), поэтому типы колонок важны: они должны подходить к типам полей Java.

Колонки должны называться так, как их ждут [демо-данные](shared/src/main/resources/db/demo/afterMigrate.sql). Загляни в этот файл.

### Задание

Открой [`V1__create_catalog.sql`](exercises/src/main/resources/db/migration/V1__create_catalog.sql) и опиши три таблицы.

**`brands`** — бренды:

| Колонка | Тип | Правила |
|---|---|---|
| `id` | `BIGINT` | выдаёт база |
| `name` | строка | обязательно, не повторяется |

**`categories`** — категории:

| Колонка | Тип | Правила |
|---|---|---|
| `id` | `BIGINT` | выдаёт база |
| `code` | строка | обязателен, не повторяется |
| `name` | строка | обязательно |

**`products`** — товары:

| Колонка | Тип | Правила |
|---|---|---|
| `id` | `BIGINT` | выдаёт база |
| `sku` | строка | артикул: обязателен, не повторяется, две заглавные латинские буквы, дефис, четыре цифры (`AB-1234`) |
| `name` | строка до 200 символов | обязательно |
| `description` | строка до 2000 символов | необязательно |
| `brand_id` | `BIGINT` | обязателен, существующий бренд |
| `category_id` | `BIGINT` | обязательна, существующая категория |
| `price_cents` | `BIGINT` | цена в копейках: обязательна, не отрицательна |
| `stock` | `INTEGER` | остаток на складе: обязателен, не отрицателен |

Что должно получиться:

| Проверка | Результат |
|---|---|
| загрузка демо-данных | 3 бренда, 3 категории, 12 товаров, `id` с единицы |
| второй бренд `Acme`, вторая категория `AUDIO` | отвергнуты |
| артикулы `lt-1001`, `LT-100`, `LT1001`, `LTX-1001`, повтор `LT-1001` | отвергнуты |
| артикул `ZZ-0000` | принят |
| товар бренда 99, товар без категории | отвергнуты |
| удаление бренда или категории, у которых есть товары | отвергнуто |
| цена `-1` или остаток `-1` | отвергнуты |
| товар за 0 копеек, без описания и без остатка | принят |

### Проверка

```bash
./gradlew :p03-catalog-api:test --tests "*Stage1*"
```

Должно быть `passed 5 / 5`.

---

## Этап 2. Сущности и репозитории

### Справка

Сущности, `@ManyToOne`, ленивая загрузка, производные запросы — уроки 1 и 2 главы 08.

Классы `Brand`, `Category` и `Product` уже написаны как обычные Java-классы, в них нет только аннотаций. В интерфейсах репозиториев стоят временные заглушки, как в главе 08: замени их настоящими методами.

### Задание

1. Сделай [`Brand`](exercises/src/main/java/project03/reference/Brand.java), [`Category`](exercises/src/main/java/project03/reference/Category.java) и [`Product`](exercises/src/main/java/project03/product/Product.java) сущностями, которые соответствуют таблицам этапа 1. Бренд и категория товара загружаются только тогда, когда к ним обращаются.
2. Сделай [`BrandRepository`](exercises/src/main/java/project03/reference/BrandRepository.java), [`CategoryRepository`](exercises/src/main/java/project03/reference/CategoryRepository.java) и [`ProductRepository`](exercises/src/main/java/project03/product/ProductRepository.java) репозиториями Spring Data со стандартными операциями CRUD и методами, которые в них объявлены.

Что должно получиться:

| Код | Результат |
|---|---|
| `brands.findByName("Globex")` | бренд с `id` 2 |
| `brands.findByName("globex")` | пусто |
| `categories.findByCode("AUDIO")` | категория `Audio` с `id` 3 |
| `products.findBySku("PH-2001")` | Globex One, бренд Globex, категория PHONES, 5 490 000 коп., остаток 7 |
| товар, прочитанный вне транзакции | бренд и категория ещё не загружены |
| сохранение нового товара | `id` 13 |
| `existsBySku("AU-4001")` после сохранения | `true` |

### Проверка

```bash
./gradlew :p03-catalog-api:test --tests "*Stage2*"
```

Должно быть `passed 4 / 4`.

---

## Этап 3. Сервис товаров

### Справка

Где живут бизнес-правила и что сервис возвращает наружу — урок 1 главы 09. Маппинг сущности в DTO — урок 2 главы 09. `@Transactional`, пагинация, `JOIN FETCH` и `@EntityGraph`, проблема N+1 — уроки 2 и 3 главы 08.

Новое одно: свой запрос с **необязательными** условиями. Если условие не задано, оно не должно ничего отсекать. Запрос с параметрами можно написать так, чтобы пустое значение параметра означало «без ограничения». Будь внимателен: PostgreSQL не любит параметры, у которых нет значения и по которым не понять тип, поэтому иногда проще передать в запрос значение, которое ничего не отсекает (например, шаблон `%` для `like`).

Сортировку клиент присылает сам, и пропускать в запрос любое имя поля опасно: сортировка по несуществующему полю — ошибка внутри Spring Data, а не понятный ответ клиенту. Поэтому разрешённые поля сортировки проверяются явно.

### Задание

Реализуй [`ProductService`](exercises/src/main/java/project03/product/ProductService.java) и сделай его бином. Классы, нужные для работы (маппер, новые методы репозиториев), добавляй сам.

**`get(id)`** — товар по `id`. Нет такого — `NotFoundException`, в сообщении есть `id`.

**`create(request)`** — новый товар, возвращает его со всеми полями, включая `id` от базы.
- Артикул занят — `ConflictException` с артикулом в сообщении.
- Бренда или категории с таким `id` нет — `BadRequestException` с этим `id` в сообщении.
- В обоих случаях ничего не сохраняется.

**`update(id, request)`** — меняет все поля товара, возвращает его новое состояние.
- Нет товара — `NotFoundException`.
- Новый артикул принадлежит другому товару — `ConflictException`. Свой собственный артикул оставить можно.
- Неизвестные бренд или категория — как при создании.

**`delete(id)`** — удаляет товар. Нет такого — `NotFoundException`.

**`search(filter, pageable)`** — страница товаров.
- `filter.q` — часть названия, без учёта регистра. `filter.category` — код категории. Пустое или из пробелов условие не применяется.
- Сортировать можно по `name`, `sku`, `priceCents`, `stock`. По любому другому полю — `BadRequestException` с его именем в сообщении. Без сортировки — по названию.
- Страница загружается не больше чем двумя SQL-запросами при любом её размере.

Что должно получиться:

| Код | Результат |
|---|---|
| `get(5)` | `ProductResponse(5, "PH-2001", "Globex One", "Flagship phone", 2, "Globex", 2, "PHONES", 5490000, 7)` |
| `create(AU-4001, бренд 1, категория 3, ...)` | товар с `id` 13, `brandName` Acme, `categoryCode` AUDIO |
| `create` с артикулом `AU-1001` / брендом 99 / категорией 77 | `ConflictException` / `BadRequestException` / `BadRequestException` |
| `update(5, PH-2009, бренд 3, ...)` | товар 5 с новым артикулом и брендом Initech |
| `update(5, PH-1001, ...)` | `ConflictException` |
| `search(без условий, страница 0 по 5)` | Acme Book 14, Acme Book 16 Pro, Acme Buds, Acme Phone S, Globex Air 13; всего 12, страниц 3 |
| `search(q = "GLOBEX one")` | Globex One, Globex One Mini |
| `search(q = "acme", category = "PHONES")` | Acme Phone S |
| `search(по priceCents убыв., 3 шт.)` | Acme Book 16 Pro, Acme Book 14, Globex Air 13 |
| `search(сортировка по password)` | `BadRequestException` |

### Проверка

```bash
./gradlew :p03-catalog-api:test --tests "*Stage3*"
```

Должно быть `passed 8 / 8`.

---

## Этап 4. REST API

### Справка

Контроллеры, `ResponseEntity`, коды ответов — урок 2 главы 07. Тонкий контроллер, который работает только с сервисом и DTO, — урок 1 главы 09.

Новое одно: Spring Data умеет сам собрать `Pageable` из параметров запроса `page`, `size` и `sort` (`sort=priceCents,desc`). Достаточно объявить параметр метода контроллера типа `Pageable`. Значения по умолчанию задаёт аннотация `@PageableDefault`. Верхнюю границу размера страницы уже ограничивает настройка в `application.yml`.

### Задание

Реализуй контроллеры [`ProductController`](exercises/src/main/java/project03/product/ProductController.java) и [`ReferenceController`](exercises/src/main/java/project03/reference/ReferenceController.java).

| Запрос | Ответ |
|---|---|
| `GET /api/products?q=&category=&page=&size=&sort=` | `200`, `PageResponse` с товарами; все параметры необязательны; по умолчанию страница 0 по 20 товаров, по названию |
| `GET /api/products/{id}` | `200`, товар |
| `POST /api/products` с `ProductRequest` в теле | `201`, созданный товар в теле, его адрес `/api/products/{id}` в заголовке `Location` |
| `PUT /api/products/{id}` с `ProductRequest` в теле | `200`, изменённый товар |
| `DELETE /api/products/{id}` | `204` без тела |
| `GET /api/brands` | `200`, все бренды по названию |
| `GET /api/categories` | `200`, все категории по названию |

Справочники отдаются как `BrandResponse` и `CategoryResponse`. Контроллеры не обращаются к репозиториям и не работают с сущностями: тест 4.8 проверяет это так же, как в уроке 1 главы 09.

Что должно получиться:

| Запрос | Результат |
|---|---|
| `GET /api/products` | 12 товаров, первый Acme Book 14, `size` 20, `totalPages` 1 |
| `GET /api/products?page=1&size=5` | Globex One … Initech Headset, `totalPages` 3 |
| `GET /api/products?category=AUDIO&sort=priceCents` | AU-3001, AU-1001, AU-3002, AU-2001 |
| `POST /api/products` | `201`, `Location: /api/products/13` |
| `GET /api/categories` | Audio, Laptops, Phones |

### Проверка

```bash
./gradlew :p03-catalog-api:test --tests "*Stage4*"
```

Должно быть `passed 8 / 8`. Теперь API можно потрогать руками: раздел «Запуск приложения» ниже.

---

## Этап 5. Ошибки и проверка данных

### Справка

Bean Validation — урок 3 главы 07. Единый формат ошибок `ProblemDetail` и `@RestControllerAdvice` — урок 4 главы 07, там же образец обработчика.

Для фронтенда важно, чтобы **любая** ошибка приходила в одном формате и с правильным кодом: по коду фронт решает, что показать (подсветить поле формы, сообщить «уже существует», перейти на «не найдено»). Ответ `500` на неправильный запрос клиента — ошибка бэкенда.

### Задание

1. Добавь в [`ProductRequest`](exercises/src/main/java/project03/product/ProductRequest.java) правила проверки, а в контроллер — их применение:
   - `sku` обязателен и в формате `AB-1234`;
   - `name` обязательно, не из одних пробелов, до 200 символов;
   - `description` необязательно, до 2000 символов;
   - `brandId`, `categoryId` обязательны;
   - `priceCents`, `stock` обязательны и не отрицательны.
2. Реализуй [`ApiExceptionHandler`](exercises/src/main/java/project03/common/ApiExceptionHandler.java): все ошибки API отдаются в формате `ProblemDetail` (`application/problem+json`).

| Ситуация | Код | Тело |
|---|---|---|
| `NotFoundException` | `404` | сообщение исключения в `detail` |
| `ConflictException` | `409` | сообщение исключения в `detail` |
| `BadRequestException` | `400` | сообщение исключения в `detail` |
| нарушены правила полей запроса | `400` | в свойстве `errors` — объект «имя поля → сообщение» для каждого поля с ошибкой |
| испорченный JSON, `id` не числом | `400` | |
| любая другая ошибка | `500` | без подробностей: они уходят в лог |

Что должно получиться:

| Запрос | Ответ |
|---|---|
| `GET /api/products/99`, `PUT /api/products/99`, `DELETE /api/products/99` | `404` |
| `POST` с артикулом `AU-1001` | `409`, в `detail` есть `AU-1001` |
| `POST {"sku": "bad", "name": " ", "priceCents": -1, "stock": -5}` | `400`, ошибки у `sku`, `name`, `brandId`, `categoryId`, `priceCents`, `stock`; у `description` нет |
| `POST` с `brandId` 99 | `400`, в `detail` есть `99` |
| `GET /api/products?sort=password` | `400`, в `detail` есть `password` |
| `GET /api/products/abc` | `400` |

### Проверка

```bash
./gradlew :p03-catalog-api:test --tests "*Stage5*"
```

Должно быть `passed 5 / 5`.

---

## Этап 6. Обмен каталогом в XML

### Справка

Бизнес-ключи и upsert — раздел «Идентификатор и бизнес-ключ» мини-проекта 2. XML через Jackson — глава 04: классы файла `CatalogXml` и `ProductXml` уже готовы, с аннотациями.

Новое — XML в REST API. Библиотека `jackson-dataformat-xml` подключена, поэтому Spring умеет читать тело запроса в формате XML и отдавать XML в ответе. Каким форматом пользоваться, решают заголовки: `Content-Type` — формат тела запроса, `Accept` — формат, который ждёт клиент. Метод контроллера может явно объявить, что он принимает и что отдаёт: атрибуты `consumes` и `produces` у `@GetMapping`/`@PostMapping`.

Второе новое — **импорт целиком или никак**. В мини-проекте 2 каждая запись файла загружалась сама по себе. Здесь правило строже, как часто бывает в MDM: если в файле есть хоть одна ошибочная запись, файл отклоняется целиком и база не меняется. Это работа для транзакции (урок 3 главы 08): исключение, вылетевшее из метода с `@Transactional`, отменяет все его изменения.

### Задание

Реализуй [`CatalogExchangeService`](exercises/src/main/java/project03/exchange/CatalogExchangeService.java) и [`CatalogExchangeController`](exercises/src/main/java/project03/exchange/CatalogExchangeController.java). Дополни `ApiExceptionHandler`.

**`GET /api/catalog/export`** — весь каталог в XML (`application/xml`) в формате `CatalogXml`:
- товары по артикулу;
- бренд — названием, категория — кодом; идентификаторов базы в файле нет;
- у товара без описания нет элемента `description`.

**`POST /api/catalog/import`** — тело в XML (`Content-Type: application/xml`), ответ в JSON.

Запись файла ошибочна, если:
- артикул не в формате `AB-1234` или уже встречался раньше в этом же файле;
- название не задано или из одних пробелов;
- бренда с таким названием или категории с таким кодом нет в базе;
- цена или остаток не заданы или отрицательны.

Если ошибочных записей нет, все записи применяются: товар ищется по артикулу, нет — добавляется, есть и отличается — обновляется, есть и не отличается — не трогается. Ответ — `200` и `ImportResult`: сколько добавлено, сколько изменено.

Если ошибочные записи есть, не применяется ничего: ответ `422` в формате `ProblemDetail`, в свойстве `errors` — по одному сообщению на каждую ошибочную запись, в порядке следования в файле, с её артикулом (`ImportRejectedException`). Испорченный XML — `400`.

Что должно получиться:

| Файл | Ответ |
|---|---|
| только что выгруженный каталог | `200`, `{"created": 0, "updated": 0}` |
| новый AU-4001, PH-2001 с новой ценой, LT-1001 без изменений | `200`, `{"created": 1, "updated": 1}` |
| AU-4001, PH-2001 с новой ценой, `x1`, AU-4002 бренда `Nope`, AU-4001 повторно, AU-4003 без цены | `422`, 4 ошибки: `x1`, `AU-4002`, `AU-4001`, `AU-4003`; в базе ничего не изменилось, PH-2001 со старой ценой |
| `<catalog><product sku="AU-4001"><name>Broken</catalog>` | `400` |

### Проверка

```bash
./gradlew :p03-catalog-api:test --tests "*Stage6*"
```

Должно быть `passed 5 / 5`.

---

## Проект готов

Все приёмочные тесты:

```bash
./gradlew :p03-catalog-api:test
```

Должно быть `passed 35 / 35`.

### Запуск приложения

```bash
./gradlew :p03-catalog-api:bootRun
```

При старте Flyway применит миграции к схеме `p03` и дольёт демо-данные. Открой Swagger UI: http://localhost:8080/swagger-ui.html — там можно вызвать любой метод API из браузера.

Попробуй из второго терминала (команды запускай из папки `projects/03-catalog-api`):

```bash
curl "http://localhost:8080/api/products?category=AUDIO&sort=priceCents,desc"
```

```bash
curl -H "Accept: application/xml" http://localhost:8080/api/catalog/export
```

```bash
curl -X POST -H "Content-Type: application/xml" --data-binary @data/new-products.xml http://localhost:8080/api/catalog/import
```

```bash
curl -X POST -H "Content-Type: application/xml" --data-binary @data/broken-products.xml http://localhost:8080/api/catalog/import
```

Изменения, сделанные через API, сохраняются между запусками. Если после запуска приложения ты поменял уже применённую миграцию `V1`, Flyway откажется стартовать (контрольная сумма не совпадёт). Тогда сбрось схему и запусти приложение снова:

```bash
docker exec course-postgres psql -U course -d course -c "DROP SCHEMA IF EXISTS p03 CASCADE"
```

Сравни своё решение с [эталоном](solutions/src/main/) и отметь проект в [`PROGRESS.md`](../../PROGRESS.md).

## Проверь себя

- [ ] Нет ли в контроллерах логики: проверок, расчётов, работы с репозиториями?
- [ ] Не уходит ли наружу сущность — в ответе API или в исключении?
- [ ] Стоят ли транзакции на методах сервиса, а не контроллера? Помечены ли методы чтения `readOnly`?
- [ ] Не делает ли импорт по запросу в базу на каждую запись файла, если можно одним запросом на весь файл?
- [ ] Совпадают ли правила проверки в трёх местах: ограничения таблицы, аннотации `ProductRequest` и проверки импорта? Что будет, если они разойдутся?
- [ ] Что получит клиент, если в `q` передать `%` или `_`?

## Идеи для развития (по желанию)

- CRUD для брендов и категорий; удаление бренда, у которого есть товары, — понятный `409`, а не `500` от базы;
- фильтры по бренду и диапазону цены (`minPrice`, `maxPrice`), поиск по описанию;
- оптимистическая блокировка: колонка `version` и `@Version` в сущности, чтобы два редактора не затёрли изменения друг друга (`409` при конфликте);
- импорт в режиме «только проверить» (`?dryRun=true`): ответ как обычно, база не меняется;
- маппер на MapStruct вместо ручного.

## Что дальше

Приёмочные тесты этого проекта поднимают всё приложение и настоящую базу: это надёжно, но медленно. В главе 10 разберём, как тестировать каждый слой отдельно и быстро: сервис — с подменёнными репозиториями (Mockito), контроллер — без базы (`@WebMvcTest`), репозитории — в изолированной базе (`@DataJpaTest`, Testcontainers).
