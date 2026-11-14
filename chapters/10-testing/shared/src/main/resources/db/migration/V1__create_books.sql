-- Готовый код урока 4. Таблица книг. Данные для тестов добавляешь в самих тестах.
CREATE TABLE books (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    title          VARCHAR(200) NOT NULL,
    author         VARCHAR(200) NOT NULL,
    published_year INTEGER      NOT NULL,
    copies         INTEGER      NOT NULL CHECK (copies >= 0)
);
