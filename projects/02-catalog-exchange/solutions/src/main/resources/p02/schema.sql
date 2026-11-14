-- ЭТАЛОН, этап 1. Схема справочника.
DROP SCHEMA IF EXISTS p02 CASCADE;
CREATE SCHEMA p02;
SET search_path TO p02;

CREATE TABLE publishers (
    id      BIGSERIAL PRIMARY KEY,
    code    TEXT NOT NULL UNIQUE,
    name    TEXT NOT NULL,
    country TEXT
);

CREATE TABLE books (
    id           BIGSERIAL PRIMARY KEY,
    isbn         TEXT   NOT NULL UNIQUE CHECK (isbn ~ '^[0-9]{13}$'),
    title        TEXT   NOT NULL,
    publisher_id BIGINT NOT NULL REFERENCES publishers (id),
    year         INT    NOT NULL,
    price_cents  BIGINT NOT NULL CHECK (price_cents >= 0)
);
