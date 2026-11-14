# Шпаргалка · Глава 08

## Зависимости и настройки

```kotlin
implementation("org.springframework.boot:spring-boot-starter-data-jpa")
implementation("org.flywaydb:flyway-core")
implementation("org.flywaydb:flyway-database-postgresql")
runtimeOnly("org.postgresql:postgresql")
```

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/course
    username: course
    password: course
  jpa:
    hibernate.ddl-auto: validate      # схемой управляет Flyway
    open-in-view: false
logging.level.org.hibernate.SQL: debug   # видеть SQL
```

## Сущность

```java
@Entity
@Table(name = "books")
public class Book {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;                          // колонка title
    private long priceCents;                       // колонка price_cents

    @Enumerated(EnumType.STRING)
    private Genre genre;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id")
    private Author author;

    @Transient private String temp;                // не хранится

    protected Book() { }
}

// обратная сторона
@OneToMany(mappedBy = "author")
private List<Book> books = new ArrayList<>();
```

## Репозиторий

```java
public interface BookRepository extends JpaRepository<Book, Long> {

    List<Book> findByGenreOrderByTitle(Genre genre);
    List<Book> findByAuthorNameOrderByTitle(String name);               // по связи
    List<Book> findByPriceCentsLessThanOrderByPriceCentsAscTitleAsc(long max);
    boolean existsByTitleIgnoreCase(String title);
    Page<Book> findByGenre(Genre genre, Pageable pageable);

    @Query("select b from Book b where b.author.country = :country order by b.title")
    List<Book> booksOfCountry(@Param("country") String country);

    @Query("select new com.example.GenreStats(b.genre, count(b), avg(b.priceCents)) from Book b group by b.genre")
    List<GenreStats> genreStats();

    @Query("select b from Book b join fetch b.author")                 // против N+1
    List<Book> findAllWithAuthor();
}

PageRequest.of(0, 20, Sort.by("title"))
```

## Сервис и транзакции

```java
@Service
public class LibraryService {

    @Transactional
    public void borrow(long id) {
        Book book = books.findById(id).orElseThrow();
        book.setCopies(book.getCopies() - 1);      // save() не нужен
    }

    @Transactional(readOnly = true)
    public List<String> catalog() { ... }
}
```

## Миграции Flyway

```
src/main/resources/db/migration/
  V1__create_authors_and_books.sql
  V2__add_book_copies.sql            ← два подчёркивания
```

```sql
ALTER TABLE books ADD COLUMN copies INT NOT NULL DEFAULT 1 CHECK (copies >= 0);
```

## Ловушки

| Ловушка | Правильно |
|---|---|
| enum без `@Enumerated(STRING)` | хранить по имени |
| `@OneToMany` без `mappedBy` | указывать сторону-владельца |
| `EAGER` на связях | `LAZY` + `join fetch` где нужно |
| N+1 в цикле по `findAll()` | `join fetch` / `@EntityGraph` |
| ленивая связь вне транзакции | `LazyInitializationException` |
| `ddl-auto: update` в боевой среде | Flyway + `validate` |
| правка применённой миграции | новая миграция |
| `@Transactional` + вызов через `this` | вызов через другой бин |
| откат при checked-исключении | `rollbackFor = Exception.class` |
