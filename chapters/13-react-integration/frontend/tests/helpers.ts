// Готовый код. Вспомогательные функции тестов: подделка fetch. Этот файл менять не нужно.
import { vi } from 'vitest';

export type FetchMock = ReturnType<typeof vi.fn<(input: RequestInfo | URL, init?: RequestInit) => Promise<Response>>>;

export function json(body: unknown, status = 200, contentType = 'application/json'): Response {
  return new Response(JSON.stringify(body), { status, headers: { 'Content-Type': contentType } });
}

export function problem(status: number, title: string, detail?: string, extra: object = {}): Response {
  return json({ type: 'about:blank', title, status, detail, ...extra }, status, 'application/problem+json');
}

/** Подменяет глобальный fetch: каждый вызов получает следующий ответ из списка (последний повторяется). */
export function mockFetch(...responses: Array<Response | (() => Response | Promise<Response>)>): FetchMock {
  let call = 0;
  const mock = vi.fn(async () => {
    const next = responses[Math.min(call++, responses.length - 1)];
    return typeof next === 'function' ? next() : next.clone();
  });
  vi.stubGlobal('fetch', mock);
  return mock as FetchMock;
}

export function requestOf(mock: FetchMock, index = 0): { url: string; init: RequestInit; headers: Headers } {
  const [input, init = {}] = mock.mock.calls[index] ?? [];
  if (input === undefined) {
    throw new Error(`fetch не вызывался ${index + 1}-й раз`);
  }
  return { url: String(input), init, headers: new Headers(init.headers) };
}
