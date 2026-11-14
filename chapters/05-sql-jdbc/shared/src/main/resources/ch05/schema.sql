-- Схема учебной базы главы 05. Все таблицы лежат в отдельной схеме ch05.
DROP SCHEMA IF EXISTS ch05 CASCADE;
CREATE SCHEMA ch05;
SET search_path TO ch05;

CREATE TABLE authors (
    id      BIGSERIAL PRIMARY KEY,
    name    TEXT NOT NULL,
    country TEXT
);

CREATE TABLE books (
    id          BIGSERIAL PRIMARY KEY,
    title       TEXT   NOT NULL,
    author_id   BIGINT NOT NULL REFERENCES authors (id),
    genre       TEXT   NOT NULL,
    year        INT    NOT NULL,
    price_cents BIGINT NOT NULL CHECK (price_cents >= 0),
    copies      INT    NOT NULL DEFAULT 1 CHECK (copies >= 0)
);

CREATE TABLE members (
    id    BIGSERIAL PRIMARY KEY,
    name  TEXT NOT NULL,
    email TEXT NOT NULL UNIQUE,
    city  TEXT
);

CREATE TABLE loans (
    id          BIGSERIAL PRIMARY KEY,
    book_id     BIGINT NOT NULL REFERENCES books (id),
    member_id   BIGINT NOT NULL REFERENCES members (id),
    borrowed_on DATE   NOT NULL,
    returned_on DATE
);
