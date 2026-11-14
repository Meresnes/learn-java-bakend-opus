package course.ch13.books;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

/** Готовый код. Книги в памяти: 20 демо-книг, чтобы было что листать. */
@Component
public class BookStore {

    /** Часть списка: записи страницы и сколько записей всего. */
    public record Slice(List<Book> items, long total) {
    }

    private final List<Book> books = new CopyOnWriteArrayList<>();
    private final AtomicLong ids = new AtomicLong();

    public BookStore() {
        reset();
    }

    public void reset() {
        books.clear();
        ids.set(0);
        Object[][] demo = {
                {"Dune", "Frank Herbert", 1965}, {"Clean Code", "Robert Martin", 2008},
                {"Effective Java", "Joshua Bloch", 2018}, {"Refactoring", "Martin Fowler", 2018},
                {"Domain-Driven Design", "Eric Evans", 2003}, {"The Pragmatic Programmer", "Andrew Hunt", 2019},
                {"Design Patterns", "Erich Gamma", 1994}, {"Clean Architecture", "Robert Martin", 2017},
                {"Java Concurrency in Practice", "Brian Goetz", 2006}, {"Spring in Action", "Craig Walls", 2022},
                {"Patterns of Enterprise Application Architecture", "Martin Fowler", 2002},
                {"Working Effectively with Legacy Code", "Michael Feathers", 2004},
                {"Test Driven Development", "Kent Beck", 2002}, {"Release It!", "Michael Nygard", 2018},
                {"Designing Data-Intensive Applications", "Martin Kleppmann", 2017},
                {"The Mythical Man-Month", "Frederick Brooks", 1975}, {"Code Complete", "Steve McConnell", 2004},
                {"Building Microservices", "Sam Newman", 2021}, {"Head First Java", "Kathy Sierra", 2022},
                {"Children of Dune", "Frank Herbert", 1976},
        };
        for (int i = 0; i < demo.length; i++) {
            books.add(new Book(ids.incrementAndGet(), (String) demo[i][0], (String) demo[i][1], (int) demo[i][2], i % 4 != 3));
        }
    }

    /** Книги, в названии или авторе которых есть q (без учёта регистра), по названию, страница с нуля. */
    public Slice find(String q, int page, int size) {
        String needle = q == null ? "" : q.strip().toLowerCase(Locale.ROOT);
        List<Book> matching = books.stream()
                .filter(b -> needle.isEmpty()
                        || b.title().toLowerCase(Locale.ROOT).contains(needle)
                        || b.author().toLowerCase(Locale.ROOT).contains(needle))
                .sorted(Comparator.comparing(Book::title))
                .toList();
        int from = Math.min(page * size, matching.size());
        int to = Math.min(from + size, matching.size());
        return new Slice(new ArrayList<>(matching.subList(from, to)), matching.size());
    }

    public Optional<Book> findById(long id) {
        return books.stream().filter(b -> b.id() == id).findFirst();
    }

    public Book add(String title, String author, int year) {
        Book book = new Book(ids.incrementAndGet(), title, author, year, true);
        books.add(book);
        return book;
    }
}
