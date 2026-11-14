// Проверки урока 2, шаг 4. Этот файл менять не нужно.
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { renderHook, waitFor } from '@testing-library/react';
import { ApiError } from '@app/api/client';
import { useBooks } from '@app/hooks/useBooks';
import { json, mockFetch, problem, requestOf } from './helpers';

function page(titles: string[], pageNumber = 0) {
  return {
    items: titles.map((title, i) => ({ id: i + 1, title, author: 'A', year: 2000, available: true })),
    page: pageNumber, size: 5, totalElements: 20, totalPages: 4,
  };
}

describe('Урок 2 · Шаг 4 · useBooks: страница книг для компонента', () => {
  beforeEach(() => localStorage.clear());
  afterEach(() => vi.unstubAllGlobals());

  it('сначала loading, потом данные; запрос с page и size', async () => {
    const fetchMock = mockFetch(json(page(['Dune', 'Emma'])));

    const { result } = renderHook(() => useBooks({ page: 0, size: 5 }));

    expect(result.current.loading).toBe(true);
    await waitFor(() => expect(result.current.loading).toBe(false));
    expect(result.current.data?.items.map((b) => b.title)).toEqual(['Dune', 'Emma']);
    expect(result.current.error).toBeNull();
    expect(requestOf(fetchMock).url).toBe('/api/books?page=0&size=5');
  });

  it('смена страницы — новый запрос; пока он идёт, на экране остаётся прежняя страница', async () => {
    let release: (value: Response) => void = () => {};
    const fetchMock = mockFetch(
      json(page(['Dune'])),
      () => new Promise<Response>((resolve) => { release = resolve; }),
    );
    const { result, rerender } = renderHook((query) => useBooks(query), { initialProps: { page: 0, size: 5 } });
    await waitFor(() => expect(result.current.loading).toBe(false));

    rerender({ page: 1, size: 5 });
    await waitFor(() => expect(result.current.loading).toBe(true));
    expect(result.current.data?.items[0].title).toBe('Dune');

    release(json(page(['Emma'], 1)));
    await waitFor(() => expect(result.current.loading).toBe(false));
    expect(result.current.data?.page).toBe(1);
    expect(result.current.data?.items[0].title).toBe('Emma');
    expect(requestOf(fetchMock, 1).url).toBe('/api/books?page=1&size=5');
  });

  it('поиск: q без пробелов по краям попадает в запрос; пустой q — нет', async () => {
    const fetchMock = mockFetch(json(page([])));
    const { result, rerender } = renderHook((query) => useBooks(query), { initialProps: { page: 0, size: 5, q: '  ' } });
    await waitFor(() => expect(result.current.loading).toBe(false));
    expect(requestOf(fetchMock, 0).url).toBe('/api/books?page=0&size=5');

    rerender({ page: 0, size: 5, q: ' dune ' });
    await waitFor(() => expect(fetchMock).toHaveBeenCalledTimes(2));
    expect(requestOf(fetchMock, 1).url).toBe('/api/books?page=0&size=5&q=dune');
  });

  it('ошибка API — в error, loading выключен', async () => {
    mockFetch(problem(500, 'Internal Server Error', 'Internal server error'));
    const { result } = renderHook(() => useBooks({ page: 0, size: 5 }));

    await waitFor(() => expect(result.current.loading).toBe(false));
    expect(result.current.error).toBeInstanceOf(ApiError);
    expect(result.current.error?.status).toBe(500);
  });

  it('ответ на устаревший запрос не затирает новый', async () => {
    let releaseSlow: (value: Response) => void = () => {};
    mockFetch(
      () => new Promise<Response>((resolve) => { releaseSlow = resolve; }),
      json(page(['Fresh'], 1)),
    );
    const { result, rerender } = renderHook((query) => useBooks(query), { initialProps: { page: 0, size: 5 } });

    rerender({ page: 1, size: 5 });
    await waitFor(() => expect(result.current.data?.items[0]?.title).toBe('Fresh'));

    releaseSlow(json(page(['Stale'], 0)));
    await new Promise((resolve) => setTimeout(resolve, 20));
    expect(result.current.data?.items[0].title).toBe('Fresh');
  });
});
