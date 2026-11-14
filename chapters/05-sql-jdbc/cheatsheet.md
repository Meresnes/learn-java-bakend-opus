# Шпаргалка · Глава 05

## База и консоль

```bash
docker compose up -d                                          # запустить PostgreSQL
./gradlew :ch05-sql-jdbc:resetDb                              # вернуть исходные данные
docker exec -it course-postgres psql -U course -d course      # консоль базы
```

```sql
SET search_path TO ch05;      \dt      \d books      \q
```

## SELECT

```sql
SELECT b.title, a.name, COUNT(*) AS total
FROM books b
JOIN authors a ON a.id = b.author_id          -- LEFT JOIN сохраняет строки без пары
WHERE b.year > 2000 AND a.country = 'USA'     -- условие на строки
GROUP BY b.title, a.name
HAVING COUNT(*) > 1                           -- условие на группы
ORDER BY total DESC, b.title
LIMIT 10 OFFSET 20;
```

```sql
WHERE title ILIKE '%dune%'        -- поиск по части, без учёта регистра
WHERE city IS NULL                -- не "= NULL"
WHERE genre IN ('FICTION', 'SCIENCE')
WHERE year BETWEEN 2000 AND 2010
COUNT(*)  COUNT(колонка)  SUM  AVG  MIN  MAX
```

Строки без связанных записей:

```sql
SELECT b.title FROM books b LEFT JOIN loans l ON l.book_id = b.id WHERE l.id IS NULL;
SELECT b.title FROM books b WHERE NOT EXISTS (SELECT 1 FROM loans l WHERE l.book_id = b.id);
```

## Изменение данных

```sql
INSERT INTO members (name, email, city) VALUES ('Eve', 'eve@mail.com', 'Sochi');
UPDATE books SET price_cents = price_cents * 110 / 100 WHERE genre = 'PROGRAMMING';
DELETE FROM loans WHERE returned_on < DATE '2026-02-01';
```

`UPDATE` и `DELETE` без `WHERE` затрагивают всю таблицу.

## Создание таблицы

```sql
CREATE TABLE reviews (
    id        BIGSERIAL PRIMARY KEY,
    book_id   BIGINT NOT NULL REFERENCES books (id),
    rating    INT    NOT NULL CHECK (rating BETWEEN 1 AND 5),
    comment   TEXT,
    UNIQUE (book_id, member_id)
);
```

## JDBC

```java
// выборка
try (Connection connection = dataSource.getConnection();
     PreparedStatement statement = connection.prepareStatement("SELECT id, name FROM members WHERE city = ?")) {
    statement.setString(1, city);                         // нумерация с 1
    try (ResultSet rs = statement.executeQuery()) {
        while (rs.next()) {
            rs.getLong("id");  rs.getString("name");
        }
    }
} catch (SQLException e) {
    throw new DataAccessException("Cannot load members", e);
}

// изменение
int changed = statement.executeUpdate();                  // число затронутых строк

// идентификатор новой строки
connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
statement.executeUpdate();
try (ResultSet keys = statement.getGeneratedKeys()) { keys.next(); long id = keys.getLong(1); }

statement.setDate(3, java.sql.Date.valueOf(localDate));   // дата
```

## DAO

```java
public interface MemberDao {
    Optional<Member> findById(long id);
    List<Member> findAll();
    Member save(Member member);
    boolean update(Member member);
    boolean deleteById(long id);
}
```

## Транзакция

```java
try (Connection connection = dataSource.getConnection()) {
    connection.setAutoCommit(false);
    try {
        // несколько команд через это соединение
        connection.commit();
    } catch (SQLException | RuntimeException e) {
        connection.rollback();
        throw e;
    }
}
```

## Ловушки

| Ловушка | Правильно |
|---|---|
| порядок строк без `ORDER BY` | всегда указывать сортировку |
| `= NULL` | `IS NULL` |
| `COUNT(*)` после `LEFT JOIN` считает и строки без пары | `COUNT(правая.id)` |
| агрегат в `WHERE` | `HAVING` |
| склейка запроса со значением | параметр `?` |
| чтение из `ResultSet` без `next()` | сначала `rs.next()` |
| нумерация параметров и колонок с нуля | с единицы |
| незакрытые `Statement` и `ResultSet` | try-with-resources |
| проверка в коде перед записью | ограничение в базе и условие в самой команде |
| несколько связанных изменений без транзакции | `setAutoCommit(false)`, `commit`, `rollback` |
