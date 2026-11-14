// Хук страницы книг для компонентов.
//
// Теория и задание: chapters/13-react-integration/theory/02-frontend-client.md (шаг 4)
// Проверка:         cd chapters/13-react-integration/frontend && npm test
import type { ApiError } from '../api/client';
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

// ════════════════════════════════════════════════════════════════
// УРОК 2, ШАГ 4. Страница книг по запросу.
// ════════════════════════════════════════════════════════════════
export function useBooks(query: BooksQuery): BooksState {
  // твой код здесь ↓
  void query;
  throw new Error('ШАГ 4 ещё не сделан');
}
