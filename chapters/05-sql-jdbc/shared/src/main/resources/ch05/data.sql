-- Исходные данные учебной базы. Идентификаторы выдаются по порядку, начиная с 1.
SET search_path TO ch05;

INSERT INTO authors (name, country) VALUES
    ('Robert Martin', 'USA'),      -- id 1
    ('Joshua Bloch',  'USA'),      -- id 2
    ('Frank Herbert', 'USA'),      -- id 3
    ('Yuval Harari',  'Israel'),   -- id 4
    ('Mary Beard',    'UK'),       -- id 5
    ('Leo Tolstoy',   'Russia');   -- id 6, книг в каталоге нет

INSERT INTO books (title, author_id, genre, year, price_cents, copies) VALUES
    ('Clean Code',         1, 'PROGRAMMING', 2008, 3500, 2),   -- id 1
    ('Effective Java',     2, 'PROGRAMMING', 2018, 4200, 1),   -- id 2
    ('Dune',               3, 'FICTION',     1965, 1500, 3),   -- id 3
    ('Sapiens',            4, 'SCIENCE',     2011, 2500, 1),   -- id 4
    ('Children of Dune',   3, 'FICTION',     1976, 1500, 1),   -- id 5
    ('SPQR',               5, 'HISTORY',     2015, 2800, 1),   -- id 6
    ('Clean Architecture', 1, 'PROGRAMMING', 2017, 3900, 1);   -- id 7

INSERT INTO members (name, email, city) VALUES
    ('Ann',  'ann@mail.com',  'Moscow'),   -- id 1
    ('Bob',  'bob@mail.com',  'Kazan'),    -- id 2
    ('Kate', 'kate@mail.com', 'Moscow'),   -- id 3
    ('Dan',  'dan@mail.com',  NULL);       -- id 4, город не указан, книг не брал

INSERT INTO loans (book_id, member_id, borrowed_on, returned_on) VALUES
    (3, 1, '2026-01-05', '2026-01-15'),   -- id 1: Ann, Dune
    (3, 2, '2026-01-20', '2026-02-02'),   -- id 2: Bob, Dune
    (1, 1, '2026-01-22', '2026-02-10'),   -- id 3: Ann, Clean Code
    (2, 3, '2026-02-01', NULL),           -- id 4: Kate, Effective Java (на руках)
    (3, 3, '2026-02-05', NULL),           -- id 5: Kate, Dune (на руках)
    (4, 1, '2026-02-10', '2026-02-20'),   -- id 6: Ann, Sapiens
    (1, 2, '2026-02-20', NULL),           -- id 7: Bob, Clean Code (на руках)
    (5, 2, '2026-02-25', NULL);           -- id 8: Bob, Children of Dune (на руках)
