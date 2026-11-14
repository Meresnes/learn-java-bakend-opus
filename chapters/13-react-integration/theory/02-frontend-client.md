# Урок 2. Клиент API на TypeScript

Теперь сторона, которая тебе знакома. Но в ней есть места, где фронтенд встречается с бэкендом и где чаще всего ошибаются: типы, которые расходятся с API; токен, который «протух», а приложение делает вид, что всё хорошо; ошибки, разобранные по-разному в каждом компоненте. В уроке 4 шага: генерация типов, клиент `apiFetch`, вход и ответ 401, хук для страницы книг.

## Как проходить урок

- Нужен Node.js 20+. Один раз установи зависимости:

  ```bash
  cd chapters/13-react-integration/frontend
  npm install
  ```

- Твой код: [`exercises/frontend/src/`](../exercises/frontend/src/) — `api/client.ts`, `api/auth.ts`, `hooks/useBooks.ts`.
- Готово: `api/token.ts` (хранение токена), `api/types.ts` (короткие имена для типов), приложение [`frontend/app/`](../frontend/app/) — форма входа и таблица книг поверх твоего кода.
- Проверка — тесты Vitest в [`frontend/tests/`](../frontend/tests/), запуск из папки `frontend`:

  ```bash
  npm test
  ```

  Только один шаг: `npx vitest run tests/step2-client.test.ts`. Режим наблюдения, удобный во время работы: `npx vitest`.
- Эталон: [`solutions/frontend/src/`](../solutions/frontend/src/), проверка эталона: `npm run test:solutions`.

---

## Шаг 1. Типы из контракта

### Теория

Писать интерфейсы TypeScript для ответов API руками — значит дублировать DTO бэкенда и надеяться, что они не разойдутся. Надёжнее генерировать их из контракта OpenAPI:

```bash
npx openapi-typescript openapi.json -o src/api/schema.d.ts
```

Получается файл только с типами:

```ts
export interface components {
  schemas: {
    BookResponse: { id: number; title: string; author: string; year: number; available: boolean };
  };
}
export interface operations {
  listBooks: { parameters: { query?: { q?: string; page?: number; size?: number } }; ... };
}
```

Им пользуются через короткие псевдонимы (они уже есть в `api/types.ts`):

```ts
export type BookResponse = components['schemas']['BookResponse'];
```

Изменился DTO на бэкенде — выгрузи контракт заново, перегенерируй типы, и TypeScript покажет все места, которые нужно поправить. Генерацию обычно добавляют в скрипты сборки или CI, а иногда генерируют и сами функции запросов (`openapi-fetch`, Orval). В уроке функции запросов ты пишешь сам, чтобы видеть, что внутри.

### Задание

Сгенерируй типы TypeScript из контракта, выгруженного в конце урока 1 (`frontend/openapi.json`), в файл `exercises/frontend/src/api/schema.d.ts`. В `package.json` для этого есть скрипт `gen:api`.

Что должно получиться:

| Проверка | Результат |
|---|---|
| `schema.d.ts` | есть, в нём операции `listBooks`, `getBook`, `createBook`, `login` |
| поля `BookResponse` и `PageResponseBookResponse` | без `?`: `title: string;`, а не `title?: string;` |

Если поля получились с `?`, вернись к шагу 1 урока 1: контракт не говорит, что они обязательны.

### Проверка

```bash
npx vitest run tests/step1-types.test.ts
```

---

## Шаг 2. Один клиент для всех запросов

### Теория

`fetch`, разбросанный по компонентам, — это одинаковый код в двадцати местах: адрес API, заголовки, токен, разбор JSON, разбор ошибок. Его собирают в одну функцию-обёртку, и компоненты работают только с ней.

Что важно знать про `fetch`:

- он **не бросает исключение** на 404 или 500: промис выполняется успешно, ошибку надо распознать по `response.ok` / `response.status`;
- тело читается один раз: `await response.json()` или `await response.text()`;
- у ответа 204 (No Content) тела нет, и `response.json()` упадёт;
- ошибка может прийти и не в JSON: например, HTML-страница прокси с кодом 502.

Заголовки удобно собирать через `Headers`: этот класс принимает объект, массив или другой `Headers` из параметров вызова.

```ts
const headers = new Headers(init.headers);
headers.set('Accept', 'application/json');
const response = await fetch(url, { ...init, headers });
```

Ошибки API у нас всегда в формате ProblemDetail (урок 1). Удобно превращать их в один класс ошибки с полями `status`, `title`, `detail`, `errors`. Тогда компонент пишет `catch (e) { if (e instanceof ApiError && e.status === 404) ... }`, а не разбирает ответ сам. Класс `ApiError` в `client.ts` уже готов.

Адрес API — относительный, `/api/...`. В разработке такие запросы dev-сервер Vite пересылает на `localhost:8080` (настройка `server.proxy` в [`vite.config.ts`](../frontend/vite.config.ts)). Для браузера это один источник, и CORS не нужен. В продакшене фронтенд и API обычно отдаёт один сервер (nginx), и адрес остаётся тем же.

### Задание

Реализуй `apiFetch(path, request)` в [`client.ts`](../exercises/frontend/src/api/client.ts). Функция отправляет запрос к API и возвращает разобранный ответ:

- адрес — `API_BASE` + `path`; клиент просит ответ в JSON;
- если в хранилище есть токен (`getToken()` из `token.ts`), он уходит в заголовке `Authorization: Bearer ...`; с параметром `auth: false` токен не прикладывается;
- параметр `json` отправляется как тело в формате JSON с правильным `Content-Type`; остальные параметры (`method`, `signal`, свои заголовки...) передаются в `fetch`;
- успешный ответ возвращается разобранным из JSON; ответ 204 — `undefined`;
- ошибка — исключение `ApiError` с кодом ответа и полями ProblemDetail (`title`, `detail`, `errors`); если тело ошибки не JSON — `ApiError` с кодом и текстом статуса.

Что должно получиться:

| Вызов | Результат |
|---|---|
| `apiFetch('/books/1')` | запрос `/api/books/1` с `Accept: application/json`, ответ — объект |
| с токеном `abc.def.ghi` в хранилище | `Authorization: Bearer abc.def.ghi` |
| `apiFetch('/public', { auth: false })` | без `Authorization` |
| `apiFetch('/books', { method: 'POST', json: { title: 'New', year: 2026 } })` | тело `{"title":"New","year":2026}`, `Content-Type: application/json` |
| ответ 204 | `undefined` |
| ответ 404 ProblemDetail | `ApiError`: `status` 404, `title`, `detail`, `message` = `detail` |
| ответ 502 с HTML | `ApiError`: `status` 502, `title` = Bad Gateway |

### Проверка

```bash
npx vitest run tests/step2-client.test.ts
```

---

## Шаг 3. Вход, выход и ответ 401

### Теория

Токен живёт час (глава 11). Пользователь оставил вкладку открытой, вернулся — и любой запрос получает 401. Если приложение этого не замечает, пользователь видит пустые таблицы и непонятные ошибки. Правильная реакция: забыть токен и показать форму входа с пояснением.

Делать это в каждом компоненте не нужно: все запросы идут через `apiFetch`, значит и реакция на 401 — там. Клиент API не знает о React и роутере, поэтому сообщает наружу через обработчик, который регистрирует приложение (`setUnauthorizedHandler` уже готов). Так устроены interceptors в axios.

Различай случаи:

- **401 на запрос с токеном** — сессия кончилась: забыть токен, сообщить приложению;
- **401 при входе** (неверный пароль) — это ответ на конкретную форму, а не «сессия кончилась»: показать ошибку в форме;
- **403** — пользователь вошёл, но прав нет. Токен в порядке, выкидывать на вход не нужно.

Где хранить токен (готовый `token.ts` использует `localStorage`):

| Где | Плюсы | Минусы |
|---|---|---|
| переменная в памяти | недоступна другим скриптам | теряется при обновлении страницы |
| `localStorage` | просто, переживает обновление страницы | читается любым скриптом на странице: XSS — и токен украден |
| cookie `HttpOnly` | скрипты её не видят | нужна защита от CSRF, бэкенд сложнее |

Для учебного проекта `localStorage` подходит. В реальном приложении главное — не допускать XSS: React экранирует вывод сам, опасен только `dangerouslySetInnerHTML` и сторонние скрипты.

### Задание

1. В [`auth.ts`](../exercises/frontend/src/api/auth.ts) реализуй:
   - `login(username, password)` — вход через `POST /api/auth/login`; старый токен к запросу не прикладывается; полученный токен сохраняется в хранилище; функция возвращает ответ сервера;
   - `logout()` — забыть токен;
   - `isLoggedIn()` — есть ли токен.
2. В `apiFetch` добавь реакцию на 401 для запросов с токеном: токен удаляется, обработчик из `setUnauthorizedHandler` вызывается. На 401 при входе и на 403 этого не происходит.

Что должно получиться:

| Ситуация | Результат |
|---|---|
| `login('ann', 'ann-password')` при старом токене в хранилище | `POST /api/auth/login` с телом `{"username","password"}` без `Authorization`; новый токен в хранилище |
| неверный пароль | `ApiError` 401, токена нет, обработчик не вызван |
| 401 на обычный запрос с токеном | токен удалён, обработчик вызван один раз, `ApiError` 401 |
| 403 | токен на месте, обработчик не вызван |
| `logout()` | `isLoggedIn()` = `false` |

### Проверка

```bash
npx vitest run tests/step3-auth.test.ts
```

---

## Шаг 4. Хук для страницы книг

### Теория

Компонент таблицы хочет просто: «дай мне страницу книг для таких-то параметров и скажи, грузится ли она и нет ли ошибки». Это и есть хук:

```ts
const { data, loading, error } = useBooks({ page, size: 5, q });
```

Внутри — `useEffect`, который запускает запрос при каждой смене параметров. Две проблемы, которые всплывают с настоящим API:

**Гонка запросов.** Пользователь быстро печатает в поиске: `d` → `du` → `dun`. Уходят три запроса, а ответы могут прийти в любом порядке. Если ответ на `d` придёт последним, таблица покажет не то. Решение: отменять устаревший запрос в функции очистки эффекта. `fetch` принимает `signal` от `AbortController`, а после `abort()` ответ на этот запрос нужно игнорировать.

```ts
useEffect(() => {
  const controller = new AbortController();
  load({ signal: controller.signal }).then((result) => {
    if (!controller.signal.aborted) setState(result);
  });
  return () => controller.abort();          // параметры изменились или компонент ушёл со страницы
}, [query]);
```

**Мигание при листании.** Если при каждой загрузке очищать данные, таблица исчезает и появляется на каждой странице. Приятнее показывать прежнюю страницу с индикатором загрузки, пока не придёт новая.

Параметры запроса собирают через `URLSearchParams`: он сам экранирует значения.

В реальных проектах для этого берут TanStack Query (React Query): кеш, повторы, отмена и состояние загрузки там уже есть. Поняв, что делает хук внутри, ты будешь понимать и библиотеку.

### Задание

Реализуй хук `useBooks({ page, size, q })` в [`useBooks.ts`](../exercises/frontend/src/hooks/useBooks.ts). Он загружает страницу книг через `apiFetch` и возвращает `{ data, loading, error }`:

- запрос `GET /api/books?page=...&size=...`; если `q` не пустой после обрезки пробелов — ещё `&q=...` без пробелов по краям;
- пока запрос идёт, `loading` = `true`; при смене параметров на экране остаются прежние данные, пока не придут новые;
- ошибка API попадает в `error` (`ApiError`), `loading` выключается;
- ответ на устаревший запрос не меняет состояние.

Что должно получиться:

| Ситуация | Результат |
|---|---|
| первый рендер | `loading` = `true`, затем данные; запрос `/api/books?page=0&size=5` |
| смена `page` на 1 | `loading` = `true`, `data` — прежняя страница; затем новая |
| `q: '  '`, затем `q: ' dune '` | `/api/books?page=0&size=5`, затем `...&q=dune` |
| ответ 500 | `error.status` = 500, `loading` = `false` |
| медленный ответ на старые параметры пришёл после нового | на экране новые данные |

### Проверка

```bash
npx vitest run tests/step4-useBooks.test.tsx
```

---

## Урок пройден

```bash
npm test
```

Должно быть 18 зелёных тестов. Теперь всё вместе: в одном терминале бэкенд, в другом фронтенд.

```bash
./gradlew :ch13-react-integration:bootRun
```

```bash
cd chapters/13-react-integration/frontend && npm run dev
```

Открой http://localhost:5173, войди как `ann` / `ann-password`, полистай книги, поищи `herbert`. Чтобы увидеть реакцию на 401, удали или испорти `library.token` в DevTools → Application → Local Storage и перелистни страницу.

Сравни с [эталоном](../solutions/frontend/src/) и отметь урок в [`PROGRESS.md`](../../../PROGRESS.md).

## Что запомнить

| Задача | Как |
|---|---|
| типы из контракта | `openapi-typescript openapi.json -o schema.d.ts` |
| один вход для запросов | обёртка над `fetch`: адрес, токен, JSON, ошибки |
| `fetch` и ошибки | промис не падает на 4xx/5xx: проверяй `response.ok` |
| 401 | забыть токен, вызвать обработчик приложения; кроме формы входа |
| 403 | показать «нет прав», токен не трогать |
| гонка запросов | `AbortController` в очистке `useEffect` |
| запросы в dev без CORS | прокси Vite: `server.proxy` |

## Почитать глубже (необязательно)

- openapi-typescript: https://openapi-ts.dev/
- MDN — Using the Fetch API: https://developer.mozilla.org/ru/docs/Web/API/Fetch_API/Using_Fetch
- React — You Might Not Need an Effect (раздел про загрузку данных): https://react.dev/learn/you-might-not-need-an-effect#fetching-data
- TanStack Query: https://tanstack.com/query/latest
