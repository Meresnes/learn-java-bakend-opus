# Глава 13. Интеграция с React

**Время:** ~6–8 часов · **Модуль Gradle:** `:ch13-react-integration` · **Фронтенд:** `chapters/13-react-integration/frontend`

## Цели главы

- Делать API, с которым удобно фронтенду: точный контракт OpenAPI, обязательные поля, единый формат ошибок, включая 401 и 403.
- Настраивать CORS с учётом того, что видит браузер: заголовки ответа, кеш предварительной проверки.
- Генерировать типы TypeScript из контракта OpenAPI.
- Писать клиент API: токен, JSON, разбор ошибок, реакция на истёкшую сессию.
- Загружать данные в React без гонок запросов.

Глава из двух частей: урок 1 — бэкенд (Java, тесты Gradle), урок 2 — фронтенд (TypeScript, тесты Vitest). Для урока 2 нужен Node.js 20+. База не нужна.

## Уроки

| # | Урок (теория и задания по шагам) | Где работаешь | Проверка |
|---|---|---|---|
| 1 | [Контракт API для фронтенда](theory/01-api-contract.md) | [`exercises/src/main/java/course/ch13/`](exercises/src/main/java/course/ch13/) | `./gradlew :ch13-react-integration:test` |
| 2 | [Клиент API на TypeScript](theory/02-frontend-client.md) | [`exercises/frontend/src/`](exercises/frontend/src/) | `npm test` в папке `frontend` |

```bash
./gradlew :ch13-react-integration:test
./gradlew :ch13-react-integration:test -Psolutions
./gradlew :ch13-react-integration:exportOpenApi       # контракт → frontend/openapi.json
```

```bash
cd chapters/13-react-integration/frontend
npm install
npm run gen:api            # типы из openapi.json
npm test                   # твой код
npm run test:solutions     # эталон
npm run dev                # приложение на http://localhost:5173 (бэкенд — bootRun на 8080)
```

Пользователи: `ann` / `ann-password` (USER), `admin` / `admin-password` (ADMIN).

После уроков: [шпаргалка](cheatsheet.md) и вопросы ниже.

## Вопросы для самопроверки

1. Почему поля ответа без `requiredMode = REQUIRED` неудобны фронтенду?
   <details><summary>Ответ</summary>Генератор делает их необязательными (<code>title?: string</code>), и TypeScript заставляет проверять <code>undefined</code> при каждом использовании, хотя сервер всегда их присылает.</details>
2. Почему `@RestControllerAdvice` не превращает 401 в ProblemDetail?
   <details><summary>Ответ</summary>401 и 403 возникают в фильтрах Spring Security, до контроллеров. Их ответы настраивают в цепочке фильтров: точка входа и обработчик отказа.</details>
3. Заголовок `Location` виден во вкладке Network, а `response.headers.get('Location')` возвращает `null`. Почему?
   <details><summary>Ответ</summary>При запросе к другому источнику скрипт видит только «простые» заголовки. Остальные сервер должен перечислить в <code>Access-Control-Expose-Headers</code>.</details>
4. Почему `fetch` нужно оборачивать, а не вызывать в компонентах?
   <details><summary>Ответ</summary>Иначе адрес, токен, разбор JSON и ошибок повторяются в каждом компоненте и расходятся. Одна обёртка — одно место для правил, включая реакцию на 401.</details>
5. Чем отличается реакция на 401 и на 403?
   <details><summary>Ответ</summary>401 на запрос с токеном — сессия закончилась: токен забыть, показать вход. 403 — пользователь вошёл, но прав нет: показать сообщение, токен оставить.</details>
6. Зачем отменять запрос в очистке `useEffect`?
   <details><summary>Ответ</summary>При быстрой смене параметров ответы приходят в любом порядке. Без отмены ответ на устаревший запрос может прийти последним и затереть правильные данные.</details>
