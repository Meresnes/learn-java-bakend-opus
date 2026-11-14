// Хук страницы книг (эталон).
import { useEffect, useState } from 'react';
import { ApiError, apiFetch } from '../api/client';
import type { BookPage } from '../api/types';

export interface BooksQuery {
  page: number;
  size: number;
  q?: string;
}

export interface BooksState {
  data: BookPage | null;
  loading: boolean;
  error: ApiError | null;
}

// Урок 2, шаг 4
export function useBooks({ page, size, q }: BooksQuery): BooksState {
  const [state, setState] = useState<BooksState>({ data: null, loading: true, error: null });

  useEffect(() => {
    const controller = new AbortController();
    setState((previous) => ({ ...previous, loading: true, error: null }));

    const params = new URLSearchParams({ page: String(page), size: String(size) });
    const search = q?.trim();
    if (search) {
      params.set('q', search);
    }

    apiFetch<BookPage>(`/books?${params}`, { signal: controller.signal })
      .then((data) => {
        if (!controller.signal.aborted) {
          setState({ data, loading: false, error: null });
        }
      })
      .catch((error: unknown) => {
        if (controller.signal.aborted) {
          return;                                   // ответ на устаревший запрос не нужен
        }
        const apiError = error instanceof ApiError ? error : new ApiError(0, String(error));
        setState((previous) => ({ data: previous.data, loading: false, error: apiError }));
      });

    return () => controller.abort();
  }, [page, size, q]);

  return state;
}
