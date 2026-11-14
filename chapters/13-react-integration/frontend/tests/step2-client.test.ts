// Проверки урока 2, шаг 2. Этот файл менять не нужно.
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { ApiError, apiFetch } from '@app/api/client';
import { json, mockFetch, problem, requestOf } from './helpers';

describe('Урок 2 · Шаг 2 · apiFetch: запросы и ошибки API', () => {
  beforeEach(() => localStorage.clear());
  afterEach(() => vi.unstubAllGlobals());

  it('GET: адрес с /api, ответ разобран из JSON, просим JSON', async () => {
    const fetchMock = mockFetch(json({ id: 1, title: 'Dune' }));

    const book = await apiFetch<{ id: number; title: string }>('/books/1');

    expect(book).toEqual({ id: 1, title: 'Dune' });
    const { url, headers } = requestOf(fetchMock);
    expect(url).toBe('/api/books/1');
    expect(headers.get('Accept')).toBe('application/json');
  });

  it('токен из хранилища уходит в Authorization; без токена или с auth: false — заголовка нет', async () => {
    const fetchMock = mockFetch(json({}));

    await apiFetch('/books');
    expect(requestOf(fetchMock, 0).headers.has('Authorization')).toBe(false);

    localStorage.setItem('library.token', 'abc.def.ghi');
    await apiFetch('/books');
    expect(requestOf(fetchMock, 1).headers.get('Authorization')).toBe('Bearer abc.def.ghi');

    await apiFetch('/public', { auth: false });
    expect(requestOf(fetchMock, 2).headers.has('Authorization')).toBe(false);
  });

  it('тело в json отправляется строкой JSON с Content-Type; метод и прочие параметры fetch сохраняются', async () => {
    const fetchMock = mockFetch(json({ id: 21 }, 201));

    const created = await apiFetch<{ id: number }>('/books', { method: 'POST', json: { title: 'New', year: 2026 } });

    expect(created.id).toBe(21);
    const { init, headers } = requestOf(fetchMock);
    expect(init.method).toBe('POST');
    expect(init.body).toBe('{"title":"New","year":2026}');
    expect(headers.get('Content-Type')).toBe('application/json');
  });

  it('204 без тела — undefined', async () => {
    mockFetch(new Response(null, { status: 204 }));
    await expect(apiFetch('/books/1', { method: 'DELETE' })).resolves.toBeUndefined();
  });

  it('ошибка в формате ProblemDetail — ApiError с кодом, title, detail и errors', async () => {
    mockFetch(problem(404, 'Not Found', 'Book 99 not found'));
    const notFound = await apiFetch('/books/99').catch((e: unknown) => e);
    expect(notFound).toBeInstanceOf(ApiError);
    expect(notFound).toMatchObject({ status: 404, title: 'Not Found', detail: 'Book 99 not found', message: 'Book 99 not found' });

    mockFetch(problem(400, 'Bad Request', 'Validation failed', { errors: { title: 'must not be blank' } }));
    const invalid = (await apiFetch('/books', { method: 'POST', json: {} }).catch((e: unknown) => e)) as ApiError;
    expect(invalid.status).toBe(400);
    expect(invalid.errors).toEqual({ title: 'must not be blank' });
  });

  it('ошибка не в JSON (например, страница прокси) — тоже ApiError с кодом', async () => {
    mockFetch(new Response('<html>Bad Gateway</html>', { status: 502, statusText: 'Bad Gateway', headers: { 'Content-Type': 'text/html' } }));
    const error = (await apiFetch('/books').catch((e: unknown) => e)) as ApiError;
    expect(error).toBeInstanceOf(ApiError);
    expect(error.status).toBe(502);
    expect(error.title).toBe('Bad Gateway');
  });
});
