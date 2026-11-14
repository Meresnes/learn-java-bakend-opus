-- Тестовые данные. Flyway выполняет этот файл после каждой миграции (callback afterMigrate).
-- Подключается только в тестах: в настоящих миграциях тестовых данных не держат.
INSERT INTO authors (name, country) VALUES
    ('Robert Martin', 'USA'),      -- id 1
    ('Joshua Bloch',  'USA'),      -- id 2
    ('Frank Herbert', 'USA'),      -- id 3
    ('Yuval Harari',  'Israel'),   -- id 4
    ('Leo Tolstoy',   'Russia');   -- id 5, книг нет

INSERT INTO books (title, genre, year, price_cents, author_id) VALUES
    ('Clean Code',         'PROGRAMMING', 2008, 3500, 1),   -- id 1
    ('Effective Java',     'PROGRAMMING', 2018, 4200, 2),   -- id 2
    ('Dune',               'FICTION',     1965, 1500, 3),   -- id 3
    ('Children of Dune',   'FICTION',     1976, 1500, 3),   -- id 4
    ('Sapiens',            'SCIENCE',     2011, 2500, 4),   -- id 5
    ('Clean Architecture', 'PROGRAMMING', 2017, 3900, 1);   -- id 6
