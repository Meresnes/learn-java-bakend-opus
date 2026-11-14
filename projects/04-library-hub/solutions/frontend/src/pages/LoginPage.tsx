import { useState, type FormEvent } from 'react';
import { ApiError } from '../api/client';
import { useSession } from '../api/session';

export function LoginPage() {
  const { login, register, expired } = useSession();
  const [mode, setMode] = useState<'login' | 'register'>('login');
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState<string | null>(null);

  async function submit(event: FormEvent) {
    event.preventDefault();
    setError(null);
    try {
      if (mode === 'login') {
        await login(username, password);
      } else {
        await register(username, password);
      }
    } catch (e) {
      if (e instanceof ApiError && e.errors) {
        setError(Object.entries(e.errors).map(([field, message]) => `${field}: ${message}`).join('; '));
      } else {
        setError(e instanceof Error ? e.message : String(e));
      }
    }
  }

  return (
    <div className="page">
      <h1>Library Hub</h1>
      <form className="card" onSubmit={submit} style={{ maxWidth: 360 }}>
        <h2>{mode === 'login' ? 'Вход' : 'Регистрация'}</h2>
        {expired && <p className="muted">Сессия истекла, войдите снова.</p>}
        <div className="row"><input placeholder="имя" value={username} onChange={(e) => setUsername(e.target.value)} /></div>
        <div className="row"><input placeholder="пароль" type="password" value={password} onChange={(e) => setPassword(e.target.value)} /></div>
        <div className="row">
          <button type="submit">{mode === 'login' ? 'Войти' : 'Зарегистрироваться'}</button>
          <button type="button" onClick={() => setMode(mode === 'login' ? 'register' : 'login')}>
            {mode === 'login' ? 'Нет аккаунта?' : 'Уже есть аккаунт'}
          </button>
        </div>
        {error && <p className="error">{error}</p>}
      </form>
    </div>
  );
}
