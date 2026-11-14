-- Готовая миграция V1: таблицы авторов и книг.
CREATE TABLE authors (
    id      BIGSERIAL PRIMARY KEY,
    name    TEXT NOT NULL,
    country TEXT
);

CREATE TABLE books (
    id          BIGSERIAL PRIMARY KEY,
    title       TEXT   NOT NULL,
    genre       TEXT   NOT NULL,
    year        INT    NOT NULL,
    price_cents BIGINT NOT NULL CHECK (price_cents >= 0),
    author_id   BIGINT NOT NULL REFERENCES authors (id)
);
