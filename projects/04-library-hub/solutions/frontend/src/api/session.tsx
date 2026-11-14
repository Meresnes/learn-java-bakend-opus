// Кто вошёл: токен в хранилище, пользователь — в контексте React.
import { createContext, useCallback, useContext, useEffect, useState, type ReactNode } from 'react';
import { apiFetch, setUnauthorizedHandler } from './client';
import { clearToken, getToken, setToken } from './token';
import type { TokenResponse, UserResponse } from './types';

interface Session {
  user: UserResponse | null;
  loading: boolean;
  expired: boolean;
  login(username: string, password: string): Promise<void>;
  register(username: string, password: string): Promise<void>;
  logout(): void;
}

const SessionContext = createContext<Session | null>(null);

export function SessionProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<UserResponse | null>(null);
  const [loading, setLoading] = useState(getToken() !== null);
  const [expired, setExpired] = useState(false);

  useEffect(() => {
    setUnauthorizedHandler(() => {
      setUser(null);
      setExpired(true);
    });
    if (getToken()) {
      apiFetch<UserResponse>('/auth/me')
        .then(setUser)
        .catch(() => setUser(null))
        .finally(() => setLoading(false));
    }
    return () => setUnauthorizedHandler(null);
  }, []);

  const login = useCallback(async (username: string, password: string) => {
    const result = await apiFetch<TokenResponse>('/auth/login', { method: 'POST', json: { username, password }, auth: false });
    setToken(result.token);
    setUser(await apiFetch<UserResponse>('/auth/me'));
    setExpired(false);
  }, []);

  const register = useCallback(async (username: string, password: string) => {
    await apiFetch<UserResponse>('/auth/register', { method: 'POST', json: { username, password }, auth: false });
    await login(username, password);
  }, [login]);

  const logout = useCallback(() => {
    clearToken();
    setUser(null);
  }, []);

  return (
    <SessionContext.Provider value={{ user, loading, expired, login, register, logout }}>
      {children}
    </SessionContext.Provider>
  );
}

export function useSession(): Session {
  const session = useContext(SessionContext);
  if (!session) throw new Error('useSession must be used inside SessionProvider');
  return session;
}
