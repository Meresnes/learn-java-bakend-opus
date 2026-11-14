// Проверки урока 2, шаг 1. Этот файл менять не нужно.
import { describe, expect, it } from 'vitest';
import { existsSync, readFileSync } from 'node:fs';
import { join } from 'node:path';

const schemaFile = join(process.env.COURSE_APP_ROOT ?? '', 'api', 'schema.d.ts');

function schema(): string {
  expect(existsSync(schemaFile), `нет файла ${schemaFile}: сгенерируй типы из контракта`).toBe(true);
  return readFileSync(schemaFile, 'utf8');
}

function block(source: string, name: string): string {
  const match = source.match(new RegExp(`${name}: \\{([^}]*)\\}`));
  expect(match, `в schema.d.ts нет схемы ${name}`).not.toBeNull();
  return match![1];
}

describe('Урок 2 · Шаг 1 · типы TypeScript сгенерированы из контракта API', () => {
  it('в schema.d.ts есть операции API с именами из урока 1', () => {
    const source = schema();
    for (const operation of ['listBooks', 'getBook', 'createBook', 'login']) {
      expect(source, `операция ${operation}`).toContain(`${operation}: {`);
    }
  });

  it('поля книги и страницы обязательные, а не «может быть undefined»', () => {
    const book = block(schema(), 'BookResponse');
    for (const field of ['id: number;', 'title: string;', 'author: string;', 'year: number;', 'available: boolean;']) {
      expect(book, `BookResponse.${field}`).toContain(field);
    }
    expect(book).not.toMatch(/\?:/);
    const page = block(schema(), 'PageResponseBookResponse');
    expect(page).toContain('items: components["schemas"]["BookResponse"][];');
    expect(page).toContain('totalPages: number;');
    expect(page).not.toMatch(/\?:/);
  });
});
