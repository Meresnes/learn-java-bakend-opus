-- Готовые исходные данные справочника. Идентификаторы выдаются по порядку, начиная с 1.
SET search_path TO p02;

INSERT INTO publishers (code, name, country) VALUES
    ('PH',  'Prentice Hall',  'USA'),   -- id 1
    ('AW',  'Addison-Wesley', 'USA'),   -- id 2
    ('ACE', 'Ace Books',      NULL);    -- id 3, страна не указана

INSERT INTO books (isbn, title, publisher_id, year, price_cents) VALUES
    ('9780132350884', 'Clean Code',         1, 2008, 3500),   -- id 1
    ('9780134494166', 'Clean Architecture', 1, 2017, 3900),   -- id 2
    ('9780134685991', 'Effective Java',     2, 2018, 4200),   -- id 3
    ('9780441013593', 'Dune',               3, 1965, 1500),   -- id 4
    ('9780201633610', 'Design Patterns',    2, 1994, 4800);   -- id 5
