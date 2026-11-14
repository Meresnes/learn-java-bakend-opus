import { useCallback, useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { ApiError, apiFetch } from '../api/client';
import type { Book, Loan } from '../api/types';

export function BookPage() {
  const { id } = useParams();
  const [book, setBook] = useState<Book | null>(null);
  const [message, setMessage] = useState<{ ok: boolean; text: string } | null>(null);

  const load = useCallback(() => {
    apiFetch<Book>(`/books/${id}`)
      .then(setBook)
      .catch((e: unknown) => setMessage({ ok: false, text: e instanceof Error ? e.message : String(e) }));
  }, [id]);

  useEffect(load, [load]);

  async function borrow() {
    try {
      const loan = await apiFetch<Loan>('/loans', { method: 'POST', json: { bookId: Number(id) } });
      setMessage({ ok: true, text: `Книга ваша до ${loan.dueOn}` });
      load();
    } catch (e) {
      setMessage({ ok: false, text: e instanceof ApiError ? e.message : String(e) });
    }
  }

  if (!book) {
    return message ? <p className="error">{message.text}</p> : <p>Загрузка…</p>;
  }
  return (
    <section className="card">
      <p><Link to="/books">← к списку</Link></p>
      <h2>{book.title}</h2>
      <p>{book.authors.map((a) => a.name).join(', ')} · {book.publishedYear}</p>
      <p className="muted">ISBN {book.isbn}</p>
      <p>Свободно {book.availableCopies} из {book.totalCopies}</p>
      <button disabled={book.availableCopies === 0} onClick={borrow}>Взять книгу</button>
      {message && <p className={message.ok ? 'ok' : 'error'}>{message.text}</p>}
    </section>
  );
}
