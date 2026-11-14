-- Library Hub: схема (эталон, этап 1).

CREATE TABLE users (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username      VARCHAR(30)  NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    role          VARCHAR(10)  NOT NULL CHECK (role IN ('USER', 'ADMIN')),
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE authors (
    id   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(200) NOT NULL UNIQUE
);

CREATE TABLE books (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    isbn           VARCHAR(13)  NOT NULL UNIQUE CHECK (isbn ~ '^[0-9]{13}$'),
    title          VARCHAR(300) NOT NULL,
    published_year INTEGER      NOT NULL,
    total_copies   INTEGER      NOT NULL CHECK (total_copies >= 0)
);

CREATE TABLE book_authors (
    book_id   BIGINT NOT NULL REFERENCES books (id) ON DELETE CASCADE,
    author_id BIGINT NOT NULL REFERENCES authors (id),
    PRIMARY KEY (book_id, author_id)
);
CREATE INDEX book_authors_author_idx ON book_authors (author_id);

CREATE TABLE loans (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id     BIGINT NOT NULL REFERENCES users (id),
    book_id     BIGINT NOT NULL REFERENCES books (id),
    borrowed_on DATE   NOT NULL,
    due_on      DATE   NOT NULL,
    returned_on DATE,
    CHECK (due_on >= borrowed_on),
    CHECK (returned_on IS NULL OR returned_on >= borrowed_on)
);
CREATE INDEX loans_user_idx ON loans (user_id);
CREATE INDEX loans_book_idx ON loans (book_id);
-- Один и тот же читатель не может держать два экземпляра одной книги одновременно.
CREATE UNIQUE INDEX loans_one_active_per_book_idx ON loans (user_id, book_id) WHERE returned_on IS NULL;
