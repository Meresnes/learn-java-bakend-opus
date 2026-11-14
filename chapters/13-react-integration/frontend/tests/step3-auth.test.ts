// Проверки урока 2, шаг 3. Этот файл менять не нужно.
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { ApiError, apiFetch, setUnauthorizedHandler } from '@app/api/client';
import { isLoggedIn, login, logout } from '@app/api/auth';
import { json, mockFetch, problem, requestOf } from './helpers';

const TOKEN_RESPONSE = { token: 'new.jwt.token', expiresIn: 3600, username: 'ann', roles: ['USER'] };

describe('Урок 2 · Шаг 3 · вход, выход и ответ 401', () => {
  beforeEach(() => localStorage.clear());
  afterEach(() => {
    vi.unstubAllGlobals();
    setUnauthorizedHandler(null);
  });

  it('login: POST /api/auth/login с именем и паролем, без старого токена; новый токен сохраняется', async () => {
    localStorage.setItem('library.token', 'old.expired.token');
    const fetchMock = mockFetch(json(TOKEN_RESPONSE));

    const result = await login('ann', 'ann-password');

    expect(result).toEqual(TOKEN_RESPONSE);
    const { url, init, headers } = requestOf(fetchMock);
    expect(url).toBe('/api/auth/login');
    expect(init.method).toBe('POST');
    expect(JSON.parse(String(init.body))).toEqual({ username: 'ann', password: 'ann-password' });
    expect(headers.has('Authorization')).toBe(false);
    expect(localStorage.getItem('library.token')).toBe('new.jwt.token');
    expect(isLoggedIn()).toBe(true);
  });

  it('неверный пароль: ApiError 401, токен не сохранён, обработчик «сессия истекла» не вызывается', async () => {
    const onUnauthorized = vi.fn();
    setUnauthorizedHandler(onUnauthorized);
    mockFetch(problem(401, 'Unauthorized', 'Invalid username or password'));

    const error = (await login('ann', 'wrong').catch((e: unknown) => e)) as ApiError;

    expect(error).toBeInstanceOf(ApiError);
    expect(error.status).toBe(401);
    expect(isLoggedIn()).toBe(false);
    expect(onUnauthorized).not.toHaveBeenCalled();
  });

  it('401 на запрос с токеном: токен удаляется, обработчик вызывается один раз', async () => {
    localStorage.setItem('library.token', 'expired.jwt.token');
    const onUnauthorized = vi.fn();
    setUnauthorizedHandler(onUnauthorized);
    mockFetch(problem(401, 'Unauthorized', 'Authentication required'));

    await expect(apiFetch('/books')).rejects.toMatchObject({ status: 401 });

    expect(localStorage.getItem('library.token')).toBeNull();
    expect(onUnauthorized).toHaveBeenCalledTimes(1);
  });

  it('403: токен остаётся, обработчик не вызывается — это «нет прав», а не «не вошёл»', async () => {
    localStorage.setItem('library.token', 'valid.jwt.token');
    const onUnauthorized = vi.fn();
    setUnauthorizedHandler(onUnauthorized);
    mockFetch(problem(403, 'Forbidden', 'Not enough permissions'));

    await expect(apiFetch('/books', { method: 'POST', json: {} })).rejects.toMatchObject({ status: 403 });

    expect(localStorage.getItem('library.token')).toBe('valid.jwt.token');
    expect(onUnauthorized).not.toHaveBeenCalled();
  });

  it('logout удаляет токен', () => {
    localStorage.setItem('library.token', 'valid.jwt.token');
    logout();
    expect(isLoggedIn()).toBe(false);
  });
});
