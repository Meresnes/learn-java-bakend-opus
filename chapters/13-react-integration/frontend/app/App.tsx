// Готовый код. Маленькое приложение поверх твоего клиента API: вход, список книг с поиском и страницами.
// Оно заработает, когда будут готовы шаги урока 2. Запуск: npm run dev (бэкенд — bootRun на 8080).
import { useEffect, useState, type FormEvent } from 'react';
import { ApiError, setUnauthorizedHandler } from '@app/api/client';
import { isLoggedIn, login, logout } from '@app/api/auth';
import { useBooks } from '@app/hooks/useBooks';

const styles = {
  page: { fontFamily: 'system-ui, sans-serif', maxWidth: 760, margin: '32px auto', padding: '0 16px' },
  row: { display: 'flex', gap: 8, alignItems: 'center' },
  error: { color: '#b00020' },
  table: { width: '100%', borderCollapse: 'collapse' as const, marginTop: 16 },
  cell: { borderBottom: '1px solid #ddd', padding: '6px 8px', textAlign: 'left' as const },
};

export function App() {
  const [loggedIn, setLoggedIn] = useState(isLoggedIn());
  const [sessionExpired, setSessionExpired] = useState(false);

  useEffect(() => {
    setUnauthorizedHandler(() => {
      setLoggedIn(false);
      setSessionExpired(true);
    });
    return () => setUnauthorizedHandler(null);
  }, []);

  return (
    <main style={styles.page}>
      <h1>Library</h1>
      {loggedIn ? (
        <Books onLogout={() => { logout(); setLoggedIn(false); }} />
      ) : (
        <LoginForm sessionExpired={sessionExpired} onLogin={() => { setSessionExpired(false); setLoggedIn(true); }} />
      )}
    </main>
  );
}

function LoginForm({ sessionExpired, onLogin }: { sessionExpired: boolean; onLogin: () => void }) {
  const [username, setUsername] = useState('ann');
  const [password, setPassword] = useState('ann-password');
  const [error, setError] = useState<string | null>(null);

  async function submit(event: FormEvent) {
    event.preventDefault();
    setError(null);
    try {
      await login(username, password);
      onLogin();
    } catch (e) {
      setError(e instanceof ApiError ? e.message : String(e));
    }
  }

  return (
    <form onSubmit={submit} style={styles.row}>
      <input value={username} onChange={(e) => setUsername(e.target.value)} placeholder="username" />
      <input value={password} onChange={(e) => setPassword(e.target.value)} placeholder="password" type="password" />
      <button type="submit">Войти</button>
      {sessionExpired && <span>Сессия истекла, войдите снова.</span>}
      {error && <span style={styles.error}>{error}</span>}
    </form>
  );
}

function Books({ onLogout }: { onLogout: () => void }) {
  const [page, setPage] = useState(0);
  const [q, setQ] = useState('');
  const { data, loading, error } = useBooks({ page, size: 5, q });

  return (
    <section>
      <div style={styles.row}>
        <input value={q} onChange={(e) => { setQ(e.target.value); setPage(0); }} placeholder="поиск по названию или автору" />
        <button onClick={onLogout}>Выйти</button>
        {loading && <span>загрузка…</span>}
      </div>
      {error && <p style={styles.error}>Ошибка {error.status}: {error.message}</p>}
      {data && (
        <>
          <table style={styles.table}>
            <thead>
              <tr><th style={styles.cell}>Название</th><th style={styles.cell}>Автор</th><th style={styles.cell}>Год</th><th style={styles.cell}>Можно взять</th></tr>
            </thead>
            <tbody>
              {data.items.map((book) => (
                <tr key={book.id}>
                  <td style={styles.cell}>{book.title}</td>
                  <td style={styles.cell}>{book.author}</td>
                  <td style={styles.cell}>{book.year}</td>
                  <td style={styles.cell}>{book.available ? 'да' : 'нет'}</td>
                </tr>
              ))}
            </tbody>
          </table>
          <div style={{ ...styles.row, marginTop: 12 }}>
            <button disabled={page === 0} onClick={() => setPage(page - 1)}>←</button>
            <span>страница {data.page + 1} из {Math.max(data.totalPages, 1)} · всего {data.totalElements}</span>
            <button disabled={page + 1 >= data.totalPages} onClick={() => setPage(page + 1)}>→</button>
          </div>
        </>
      )}
    </section>
  );
}
