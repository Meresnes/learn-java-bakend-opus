-- Готовые демо-данные. Этот файл менять не нужно.
--
-- Flyway выполняет afterMigrate.sql после каждого запуска миграций. Записи, которые уже есть
-- (совпадает уникальное значение), пропускаются, поэтому повторный запуск не создаёт дубликатов.
-- Идентификаторы не указаны: их выдаёт база. В пустой схеме бренды и категории получают id 1, 2, 3,
-- товары — с 1 по 12 в порядке столбца ord.

INSERT INTO brands (name)
VALUES ('Acme'), ('Globex'), ('Initech')
ON CONFLICT DO NOTHING;

INSERT INTO categories (code, name)
VALUES ('LAPTOPS', 'Laptops'), ('PHONES', 'Phones'), ('AUDIO', 'Audio')
ON CONFLICT DO NOTHING;

INSERT INTO products (sku, name, description, brand_id, category_id, price_cents, stock)
SELECT v.sku, v.name, v.description, b.id, c.id, v.price_cents, v.stock
FROM (VALUES
          (1,  'LT-1001', 'Acme Book 14',        '14-inch laptop',          'Acme',    'LAPTOPS',  8990000, 5),
          (2,  'LT-1002', 'Acme Book 16 Pro',    '16-inch laptop for work', 'Acme',    'LAPTOPS', 14990000, 2),
          (3,  'LT-2001', 'Globex Air 13',       NULL,                      'Globex',  'LAPTOPS',  7490000, 0),
          (4,  'PH-1001', 'Acme Phone S',        'Compact phone',           'Acme',    'PHONES',   3990000, 12),
          (5,  'PH-2001', 'Globex One',          'Flagship phone',          'Globex',  'PHONES',   5490000, 7),
          (6,  'PH-2002', 'Globex One Mini',     NULL,                      'Globex',  'PHONES',   4290000, 0),
          (7,  'PH-3001', 'Initech Call',        'Budget phone',            'Initech', 'PHONES',   1990000, 20),
          (8,  'AU-1001', 'Acme Buds',           'Wireless earbuds',        'Acme',    'AUDIO',     990000, 30),
          (9,  'AU-2001', 'Globex Sound Bar',    NULL,                      'Globex',  'AUDIO',    2490000, 4),
          (10, 'AU-3001', 'Initech Headset',     'Office headset',          'Initech', 'AUDIO',     590000, 15),
          (11, 'AU-3002', 'Initech Headset Pro', NULL,                      'Initech', 'AUDIO',    1290000, 3),
          (12, 'LT-3001', 'Initech Work 15',     '15-inch laptop',          'Initech', 'LAPTOPS',  6990000, 1)
     ) AS v(ord, sku, name, description, brand, category, price_cents, stock)
         JOIN brands b ON b.name = v.brand
         JOIN categories c ON c.code = v.category
ORDER BY v.ord
ON CONFLICT DO NOTHING;
