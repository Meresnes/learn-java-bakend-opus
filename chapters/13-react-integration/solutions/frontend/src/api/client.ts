// Клиент API (эталон): один fetch для всего приложения.
import { clearToken, getToken } from './token';

export const API_BASE = '/api';

/** Ошибка API в удобном для интерфейса виде: поля ProblemDetail плюс код ответа. */
export class ApiError extends Error {
  readonly status: number;
  readonly title: string;
  readonly detail?: string;
  readonly errors?: Record<string, string>;

  constructor(status: number, title: string, detail?: string, errors?: Record<string, string>) {
    super(detail ?? title);
    this.name = 'ApiError';
    this.status = status;
    this.title = title;
    this.detail = detail;
    this.errors = errors;
  }
}

export interface ApiRequest extends Omit<RequestInit, 'body'> {
  /** Тело запроса: будет отправлено как JSON. */
  json?: unknown;
  /** false — не прикладывать токен (вход, публичные адреса). По умолчанию true. */
  auth?: boolean;
}

let unauthorizedHandler: (() => void) | null = null;

/** Что делать, когда сервер ответил 401 на запрос с токеном: обычно — показать форму входа. */
export function setUnauthorizedHandler(handler: (() => void) | null): void {
  unauthorizedHandler = handler;
}

// Урок 2, шаги 2 и 3
export async function apiFetch<T>(path: string, request: ApiRequest = {}): Promise<T> {
  const { json, auth = true, headers, ...rest } = request;
  const finalHeaders = new Headers(headers);
  finalHeaders.set('Accept', 'application/json');

  let body: string | undefined;
  if (json !== undefined) {
    finalHeaders.set('Content-Type', 'application/json');
    body = JSON.stringify(json);
  }
  const token = auth ? getToken() : null;
  if (token) {
    finalHeaders.set('Authorization', `Bearer ${token}`);
  }

  const response = await fetch(API_BASE + path, { ...rest, headers: finalHeaders, body });

  if (response.status === 401 && auth) {
    clearToken();                          // токен просрочен или испорчен: он больше не нужен
    unauthorizedHandler?.();
  }
  if (!response.ok) {
    throw await toApiError(response);
  }
  if (response.status === 204) {
    return undefined as T;
  }
  return (await response.json()) as T;
}

async function toApiError(response: Response): Promise<ApiError> {
  const type = response.headers.get('Content-Type') ?? '';
  if (type.includes('json')) {
    const problem = (await response.json()) as { title?: string; detail?: string; errors?: Record<string, string> };
    return new ApiError(response.status, problem.title ?? response.statusText, problem.detail, problem.errors);
  }
  return new ApiError(response.status, response.statusText || `HTTP ${response.status}`);
}
