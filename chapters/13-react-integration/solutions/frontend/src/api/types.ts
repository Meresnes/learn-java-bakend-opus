// Готовый код. Короткие имена для типов из сгенерированного schema.d.ts (урок 2, шаг 1).
import type { components } from './schema';

export type BookResponse = components['schemas']['BookResponse'];
export type BookPage = components['schemas']['PageResponseBookResponse'];
export type CreateBookRequest = components['schemas']['CreateBookRequest'];
export type TokenResponse = components['schemas']['TokenResponse'];
