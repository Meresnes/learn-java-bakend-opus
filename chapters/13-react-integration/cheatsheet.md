# Шпаргалка · Глава 13

## Контракт OpenAPI (springdoc)

```java
@Operation(operationId = "getBook", summary = "Книга по id")
@ApiResponse(responseCode = "404", content = @Content(mediaType = "application/problem+json",
        schema = @Schema(implementation = ProblemDetail.class)))

public record BookResponse(@Schema(requiredMode = REQUIRED) long id, ...) { }

@OpenAPIDefinition(info = @Info(title = "Library API", version = "1.0"),
        security = @SecurityRequirement(name = "bearerAuth"))
@SecurityScheme(name = "bearerAuth", type = SecuritySchemeType.HTTP, scheme = "bearer", bearerFormat = "JWT")

@SecurityRequirements          // на публичной операции: токен не нужен
```

## 401 и 403 как ProblemDetail

```java
http.oauth2ResourceServer(o -> o.jwt(...).authenticationEntryPoint(unauthorized()))
    .exceptionHandling(e -> e.authenticationEntryPoint(unauthorized()).accessDeniedHandler(forbidden()));

response.setStatus(401);
response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
objectMapper.writeValue(response.getOutputStream(), ProblemDetail.forStatusAndDetail(UNAUTHORIZED, "..."));
```

## CORS для SPA

```java
config.setAllowedOrigins(List.of("http://localhost:5173"));
config.setExposedHeaders(List.of("Location"));
config.setMaxAge(3600L);
```

## Типы из контракта

```bash
./gradlew :app:exportOpenApi
npx openapi-typescript openapi.json -o src/api/schema.d.ts
```

```ts
import type { components } from './schema';
export type BookResponse = components['schemas']['BookResponse'];
```

## Клиент API

```ts
export async function apiFetch<T>(path: string, { json, auth = true, headers, ...rest }: ApiRequest = {}): Promise<T> {
  const h = new Headers(headers);
  h.set('Accept', 'application/json');
  if (json !== undefined) h.set('Content-Type', 'application/json');
  const token = auth ? getToken() : null;
  if (token) h.set('Authorization', `Bearer ${token}`);
  const response = await fetch('/api' + path, { ...rest, headers: h, body: json === undefined ? undefined : JSON.stringify(json) });
  if (response.status === 401 && auth) { clearToken(); onUnauthorized?.(); }
  if (!response.ok) throw await toApiError(response);
  return response.status === 204 ? (undefined as T) : response.json();
}
```

## Загрузка данных в хуке

```ts
useEffect(() => {
  const controller = new AbortController();
  apiFetch<Page>(`/books?${new URLSearchParams({ page: '0' })}`, { signal: controller.signal })
    .then((data) => { if (!controller.signal.aborted) setData(data); });
  return () => controller.abort();
}, [page]);
```

## Vite: прокси вместо CORS в разработке

```ts
server: { proxy: { '/api': 'http://localhost:8080' } }
```

## Коды ошибок на фронтенде

| Код | Что сделать |
|---|---|
| 400 | подсветить поля из `errors` |
| 401 | забыть токен, показать вход |
| 403 | «недостаточно прав» |
| 404 | «не найдено» |
| 409 | «уже существует» / конфликт |
| 5xx | «что-то пошло не так», номер запроса — в поддержку |
