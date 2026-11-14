-- ЭТАЛОН к уроку 3, шаг 1. Число экземпляров книги.
ALTER TABLE books
    ADD COLUMN copies INT NOT NULL DEFAULT 1 CHECK (copies >= 0);
