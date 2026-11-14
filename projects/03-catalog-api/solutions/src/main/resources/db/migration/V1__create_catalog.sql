-- МИНИ-ПРОЕКТ 3, ЭТАП 1. Таблицы каталога (эталон).

CREATE TABLE brands (
    id   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE categories (
    id   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code VARCHAR(30)  NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL
);

CREATE TABLE products (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    sku         VARCHAR(7)    NOT NULL UNIQUE CHECK (sku ~ '^[A-Z]{2}-[0-9]{4}$'),
    name        VARCHAR(200)  NOT NULL,
    description VARCHAR(2000),
    brand_id    BIGINT        NOT NULL REFERENCES brands (id),
    category_id BIGINT        NOT NULL REFERENCES categories (id),
    price_cents BIGINT        NOT NULL CHECK (price_cents >= 0),
    stock       INTEGER       NOT NULL CHECK (stock >= 0)
);

-- Товары часто ищут по категории: индекс по внешнему ключу (PostgreSQL сам его не создаёт).
CREATE INDEX products_category_idx ON products (category_id);
CREATE INDEX products_brand_idx ON products (brand_id);
