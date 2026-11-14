import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { ApiError, apiFetch } from '../api/client';
import { getToken } from '../api/token';
import type { Author, Book, ImportResult, OverdueLoan, Page, TopBook } from '../api/types';

function errorText(e: unknown): string {
  if (e instanceof ApiError) {
    const details = e.errors ? ' ' + Object.entries(e.errors).map(([f, m]) => `${f}: ${m}`).join('; ') : '';
    const list = (e as ApiError & { list?: string[] }).list;
    return e.message + details + (list ? ' — ' + list.join('; ') : '');
  }
  return String(e);
}

export function AdminPage() {
  const [authors, setAuthors] = useState<Author[]>([]);
  const [books, setBooks] = useState<Book[]>([]);
  const [top, setTop] = useState<TopBook[]>([]);
  const [overdue, setOverdue] = useState<OverdueLoan[]>([]);
  const [message, setMessage] = useState<string | null>(null);

  const reload = useCallback(() => {
    apiFetch<Author[]>('/authors').then(setAuthors);
    apiFetch<Page<Book>>('/books?size=100').then((p) => setBooks(p.items));
    apiFetch<TopBook[]>('/reports/top-books').then(setTop);
    apiFetch<OverdueLoan[]>('/reports/overdue').then(setOverdue);
  }, []);

  useEffect(reload, [reload]);

  async function run(action: () => Promise<unknown>, done: string) {
    try {
      await action();
      setMessage(done);
      reload();
    } catch (e) {
      setMessage(errorText(e));
    }
  }

  return (
    <>
      {message && <p className="muted">{message}</p>}
      <AuthorsSection authors={authors} run={run} />
      <BooksSection authors={authors} books={books} run={run} />
      <CatalogSection run={run} />
      <section>
        <h2>Отчёты</h2>
        <h3>Популярные книги</h3>
        <ol>{top.map((t) => <li key={t.bookId}>{t.title} — {t.loans}</li>)}</ol>
        <h3>Просрочки</h3>
        {overdue.length === 0 ? <p className="muted">Просрочек нет.</p> : (
          <table>
            <thead><tr><th>Читатель</th><th>Книга</th><th>Срок</th><th>Дней</th></tr></thead>
            <tbody>{overdue.map((o) => (
              <tr key={o.loanId}><td>{o.username}</td><td>{o.bookTitle}</td><td>{o.dueOn}</td><td>{o.daysOverdue}</td></tr>
            ))}</tbody>
          </table>
        )}
      </section>
    </>
  );
}

type Run = (action: () => Promise<unknown>, done: string) => Promise<void>;

function AuthorsSection({ authors, run }: { authors: Author[]; run: Run }) {
  const [name, setName] = useState('');
  return (
    <section>
      <h2>Авторы</h2>
      <form className="row" onSubmit={(e: FormEvent) => {
        e.preventDefault();
        run(() => apiFetch('/authors', { method: 'POST', json: { name } }), `Автор ${name} добавлен`).then(() => setName(''));
      }}>
        <input placeholder="имя автора" value={name} onChange={(e) => setName(e.target.value)} />
        <button type="submit">Добавить</button>
      </form>
      <ul>
        {authors.map((a) => (
          <li key={a.id}>
            {a.name}{' '}
            <button onClick={() => run(() => apiFetch(`/authors/${a.id}`, { method: 'DELETE' }), `Автор ${a.name} удалён`)}>×</button>
          </li>
        ))}
      </ul>
    </section>
  );
}

function BooksSection({ authors, books, run }: { authors: Author[]; books: Book[]; run: Run }) {
  const [form, setForm] = useState({ isbn: '', title: '', publishedYear: '2024', totalCopies: '1' });
  const [authorIds, setAuthorIds] = useState<number[]>([]);

  function submit(e: FormEvent) {
    e.preventDefault();
    const body = { ...form, publishedYear: Number(form.publishedYear), totalCopies: Number(form.totalCopies), authorIds };
    run(() => apiFetch('/books', { method: 'POST', json: body }), `Книга ${form.title} добавлена`);
  }

  return (
    <section>
      <h2>Книги</h2>
      <form className="row" onSubmit={submit}>
        <input placeholder="ISBN (13 цифр)" value={form.isbn} onChange={(e) => setForm({ ...form, isbn: e.target.value })} />
        <input placeholder="название" value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} />
        <input type="number" style={{ width: 90 }} value={form.publishedYear} onChange={(e) => setForm({ ...form, publishedYear: e.target.value })} />
        <input type="number" style={{ width: 70 }} value={form.totalCopies} onChange={(e) => setForm({ ...form, totalCopies: e.target.value })} />
        <select multiple value={authorIds.map(String)}
                onChange={(e) => setAuthorIds(Array.from(e.target.selectedOptions, (o) => Number(o.value)))}>
          {authors.map((a) => <option key={a.id} value={a.id}>{a.name}</option>)}
        </select>
        <button type="submit">Добавить книгу</button>
      </form>
      <table>
        <thead><tr><th>ISBN</th><th>Название</th><th>Экземпляров</th><th /></tr></thead>
        <tbody>{books.map((b) => (
          <tr key={b.id}>
            <td>{b.isbn}</td><td>{b.title}</td><td>{b.availableCopies} / {b.totalCopies}</td>
            <td><button onClick={() => run(() => apiFetch(`/books/${b.id}`, { method: 'DELETE' }), `Книга ${b.title} удалена`)}>×</button></td>
          </tr>
        ))}</tbody>
      </table>
    </section>
  );
}

function CatalogSection({ run }: { run: Run }) {
  async function download() {
    const response = await fetch('/api/catalog/export', { headers: { Authorization: `Bearer ${getToken()}` } });
    const url = URL.createObjectURL(await response.blob());
    const link = document.createElement('a');
    link.href = url;
    link.download = 'catalog.xml';
    link.click();
    URL.revokeObjectURL(url);
  }

  async function upload(file: File) {
    const response = await fetch('/api/catalog/import', {
      method: 'POST',
      headers: { Authorization: `Bearer ${getToken()}`, 'Content-Type': 'application/xml' },
      body: await file.text(),
    });
    const body = await response.json();
    if (!response.ok) {
      const error = new ApiError(response.status, body.title, body.detail) as ApiError & { list?: string[] };
      error.list = body.errors;
      throw error;
    }
    return body as ImportResult;
  }

  return (
    <section>
      <h2>Каталог в XML</h2>
      <div className="row">
        <button onClick={download}>Выгрузить catalog.xml</button>
        <input type="file" accept=".xml" onChange={(e) => {
          const file = e.target.files?.[0];
          if (file) run(() => upload(file), 'Каталог загружен');
        }} />
      </div>
    </section>
  );
}
