// Готовый код. Где хранится токен: localStorage под ключом library.token (плюсы и минусы — в теории урока 2).
const KEY = 'library-hub.token';

export function getToken(): string | null {
  return localStorage.getItem(KEY);
}

export function setToken(token: string): void {
  localStorage.setItem(KEY, token);
}

export function clearToken(): void {
  localStorage.removeItem(KEY);
}
