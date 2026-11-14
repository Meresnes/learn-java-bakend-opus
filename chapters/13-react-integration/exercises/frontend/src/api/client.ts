// Клиент API: один fetch для всего приложения.
//
// Теория и задания: chapters/13-react-integration/theory/02-frontend-client.md (шаги 2 и 3)
// Проверка:         cd chapters/13-react-integration/frontend && npm test
import { clearToken, getToken } from './token';

export const API_BASE = '/api';

/** Готовый код. Ошибка API в удобном для интерфейса виде: поля ProblemDetail плюс код ответа. */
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

/** Готовый код. Что делать, когда сервер ответил 401 на запрос с токеном (шаг 3). */
let unauthorizedHandler: (() => void) | null = null;

export function setUnauthorizedHandler(handler: (() => void) | null): void {
  unauthorizedHandler = handler;
}

// ════════════════════════════════════════════════════════════════
// УРОК 2, ШАГ 2. Запрос к API: адрес, токен, JSON, ошибки.
// УРОК 2, ШАГ 3. Ответ 401 на запрос с токеном.
// ════════════════════════════════════════════════════════════════
export async function apiFetch<T>(path: string, request: ApiRequest = {}): Promise<T> {
  // твой код здесь ↓ (в шаге 3 пригодятся getToken, clearToken и unauthorizedHandler)
  void path; void request; void getToken; void clearToken; void unauthorizedHandler;
  throw new Error('ШАГ 2 ещё не сделан');
}
