// Типы ответов API (SPEC.md). Их можно и генерировать из /v3/api-docs, как в главе 13.

export type Role = 'USER' | 'ADMIN';

export interface UserResponse { id: number; username: string; role: Role }
export interface TokenResponse { token: string; expiresIn: number; username: string; role: Role }
export interface Author { id: number; name: string }

export interface Book {
  id: number;
  isbn: string;
  title: string;
  publishedYear: number;
  totalCopies: number;
  availableCopies: number;
  authors: Author[];
}

export interface BookRequest {
  isbn: string;
  title: string;
  publishedYear: number;
  totalCopies: number;
  authorIds: number[];
}

export interface Page<T> { items: T[]; page: number; size: number; totalElements: number; totalPages: number }

export interface Loan {
  id: number;
  bookId: number;
  bookTitle: string;
  username: string;
  borrowedOn: string;
  dueOn: string;
  returnedOn: string | null;
  overdue: boolean;
}

export interface TopBook { bookId: number; title: string; loans: number }
export interface OverdueLoan { loanId: number; username: string; bookTitle: string; dueOn: string; daysOverdue: number }
export interface ImportResult { booksCreated: number; booksUpdated: number; authorsCreated: number }
