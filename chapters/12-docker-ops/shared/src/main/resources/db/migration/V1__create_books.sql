-- Готовый код. Таблица книг с демо-данными.
CREATE TABLE books (
    id    BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    title VARCHAR(200) NOT NULL
);

INSERT INTO books (title) VALUES ('Dune'), ('Clean Code'), ('Effective Java');
