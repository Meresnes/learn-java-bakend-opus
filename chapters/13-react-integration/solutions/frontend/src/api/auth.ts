// Вход и выход (эталон).
import { apiFetch } from './client';
import { clearToken, getToken, setToken } from './token';
import type { TokenResponse } from './types';

// Урок 2, шаг 3
export async function login(username: string, password: string): Promise<TokenResponse> {
  const result = await apiFetch<TokenResponse>('/auth/login', {
    method: 'POST',
    json: { username, password },
    auth: false,
  });
  setToken(result.token);
  return result;
}

export function logout(): void {
  clearToken();
}

export function isLoggedIn(): boolean {
  return getToken() !== null;
}
