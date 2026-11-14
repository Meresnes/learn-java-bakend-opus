import { Navigate, NavLink, Route, Routes } from 'react-router-dom';
import { useSession } from './api/session';
import { AdminPage } from './pages/AdminPage';
import { BookPage } from './pages/BookPage';
import { BooksPage } from './pages/BooksPage';
import { LoginPage } from './pages/LoginPage';
import { MyLoansPage } from './pages/MyLoansPage';

export function App() {
  const { user, loading, logout } = useSession();

  if (loading) {
    return <p className="page">Загрузка…</p>;
  }
  if (!user) {
    return <LoginPage />;
  }
  return (
    <div className="page">
      <header className="header">
        <strong>Library Hub</strong>
        <nav>
          <NavLink to="/books">Книги</NavLink>
          <NavLink to="/loans">Мои выдачи</NavLink>
          {user.role === 'ADMIN' && <NavLink to="/admin">Администрирование</NavLink>}
        </nav>
        <span className="muted">{user.username} · {user.role}</span>
        <button onClick={logout}>Выйти</button>
      </header>
      <Routes>
        <Route path="/books" element={<BooksPage />} />
        <Route path="/books/:id" element={<BookPage />} />
        <Route path="/loans" element={<MyLoansPage />} />
        {user.role === 'ADMIN' && <Route path="/admin" element={<AdminPage />} />}
        <Route path="*" element={<Navigate to="/books" replace />} />
      </Routes>
    </div>
  );
}
