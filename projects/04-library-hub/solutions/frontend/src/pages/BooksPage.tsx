import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { ApiError, apiFetch } from '../api/client';
import type { Author, Book, Page } from '../api/types';

export function BooksPage() {
  const [q, setQ] = useState('');
  const [authorId, setAuthorId] = useState('');
  const [onlyAvailable, setOnlyAvailable] = useState(false);
  const [page, setPage] = useState(0);
  const [authors, setAuthors] = useState<Author[]>([]);
  const [data, setData] = useState<Page<Book> | null>(null);
  const [error, setError] = useState<ApiError | null>(null);

  useEffect(() => {
    apiFetch<Author[]>('/authors').then(setAuthors).catch(() => setAuthors([]));
  }, []);

  useEffect(() => {
    const controller = new AbortController();
    const params = new URLSearchParams({ page: String(page), size: '10' });
    if (q.trim()) params.set('q', q.trim());
    if (authorId) params.set('authorId', authorId);
    if (onlyAvailable) params.set('available', 'true');
    apiFetch<Page<Book>>(`/books?${params}`, { signal: controller.signal })
      .then((result) => { setData(result); setError(null); })
      .catch((e: unknown) => { if (!controller.signal.aborted && e instanceof ApiError) setError(e); });
    return () => controller.abort();
  }, [q, authorId, onlyAvailable, page]);

  return (
    <section>
      <div className="row">
        <input placeholder="название" value={q} onChange={(e) => { setQ(e.target.value); setPage(0); }} />
        <select value={authorId} onChange={(e) => { setAuthorId(e.target.value); setPage(0); }}>
          <option value="">все авторы</option>
          {authors.map((a) => <option key={a.id} value={a.id}>{a.name}</option>)}
        </select>
        <label><input type="checkbox" checked={onlyAvailable} onChange={(e) => { setOnlyAvailable(e.target.checked); setPage(0); }} /> есть в наличии</label>
      </div>
      {error && <p className="error">{error.message}</p>}
      {data && (
        <>
          <table>
            <thead><tr><th>Название</th><th>Авторы</th><th>Год</th><th>Свободно</th></tr></thead>
            <tbody>
              {data.items.map((book) => (
                <tr key={book.id}>
                  <td><Link to={`/books/${book.id}`}>{book.title}</Link></td>
                  <td>{book.authors.map((a) => a.name).join(', ')}</td>
                  <td>{book.publishedYear}</td>
                  <td>{book.availableCopies} из {book.totalCopies}</td>
                </tr>
              ))}
            </tbody>
          </table>
          <div className="row">
            <button disabled={page === 0} onClick={() => setPage(page - 1)}>←</button>
            <span className="muted">страница {data.page + 1} из {Math.max(data.totalPages, 1)} · всего {data.totalElements}</span>
            <button disabled={page + 1 >= data.totalPages} onClick={() => setPage(page + 1)}>→</button>
          </div>
        </>
      )}
    </section>
  );
}
