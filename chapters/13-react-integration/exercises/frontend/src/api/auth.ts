// Вход и выход.
//
// Теория и задание: chapters/13-react-integration/theory/02-frontend-client.md (шаг 3)
// Проверка:         cd chapters/13-react-integration/frontend && npm test
import type { TokenResponse } from './types';

// ════════════════════════════════════════════════════════════════
// УРОК 2, ШАГ 3. Вход: имя и пароль → токен.
// ════════════════════════════════════════════════════════════════
export async function login(username: string, password: string): Promise<TokenResponse> {
  // твой код здесь ↓
  void username; void password;
  throw new Error('ШАГ 3 ещё не сделан');
}

// ════════════════════════════════════════════════════════════════
// УРОК 2, ШАГ 3. Выход.
// ════════════════════════════════════════════════════════════════
export function logout(): void {
  // твой код здесь ↓
  throw new Error('ШАГ 3 ещё не сделан');
}

// ════════════════════════════════════════════════════════════════
// УРОК 2, ШАГ 3. Вошёл ли пользователь.
// ════════════════════════════════════════════════════════════════
export function isLoggedIn(): boolean {
  // твой код здесь ↓
  throw new Error('ШАГ 3 ещё не сделан');
}
