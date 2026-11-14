package course.ch08;

import course.ch08.library.Author;
import course.ch08.library.Book;
import course.ch08.library.Genre;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.NoSuchElementException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Проверки урока 3. Этот файл менять не нужно. Нужна запущенная база: docker compose up -d */
@DisplayName("Урок 3")
class TransactionsTest extends JpaTestBase {

    @Autowired
    private EntityManagerFactory emf;

    private int copiesOf(long bookId) {
        return jdbc.queryForObject("select copies from books where id = ?", Integer.class, bookId);
    }

    @Test
    @DisplayName("Шаг 1 · миграция V2 добавляет колонку copies, сущность её использует")
    void step01_migration() {
        Integer columns = jdbc.queryForObject("""
                select count(*) from information_schema.columns
                where table_schema = 'ch08' and table_name = 'books' and column_name = 'copies'
                  and is_nullable = 'NO' and data_type = 'integer'
                """, Integer.class);
        assertThat(columns).as("в таблице books должна быть обязательная целочисленная колонка copies").isEqualTo(1);
        assertThat(copiesOf(1)).as("у существующих книг по умолчанию 1 экземпляр").isEqualTo(1);

        Long id = inTransaction(() -> {
            Book book = new Book("Refactoring", Genre.PROGRAMMING, 2018, 4000, em.find(Author.class, 1L));
            book.setCopies(5);
            em.persist(book);
            return book.getId();
        });
        assertThat(copiesOf(id)).as("значение поля copies должно сохраниться в базе").isEqualTo(5);
        assertThat(jdbc.queryForObject("select count(*) from flyway_schema_history where version = '2'", Integer.class))
                .as("колонку добавляет миграция версии 2").isEqualTo(1);
    }

    @Test
    @DisplayName("Шаг 2 · borrow уменьшает число экземпляров")
    void step02_borrow() {
        jdbc.update("update books set copies = 2 where id = 3");
        service().borrow(3);
        assertThat(copiesOf(3)).isEqualTo(1);
        service().borrow(3);
        assertThat(copiesOf(3)).isZero();
        assertThatThrownBy(() -> service().borrow(3)).isInstanceOf(IllegalStateException.class);
        assertThat(copiesOf(3)).as("экземпляров не может стать меньше нуля").isZero();
        assertThatThrownBy(() -> service().borrow(99)).isInstanceOf(NoSuchElementException.class);
    }

    @Test
    @DisplayName("Шаг 3 · restock: всё или ничего")
    void step03_restock() {
        service().restock(List.of(1L, 2L), 3);
        assertThat(copiesOf(1)).isEqualTo(4);
        assertThat(copiesOf(2)).isEqualTo(4);

        assertThatThrownBy(() -> service().restock(List.of(1L, 99L), 10))
                .isInstanceOf(NoSuchElementException.class);
        assertThat(copiesOf(1))
                .as("книги 99 нет, значит изменение книги 1 тоже должно откатиться")
                .isEqualTo(4);
    }

    @Test
    @DisplayName("Шаг 4 · catalog: книги с авторами одним запросом к базе")
    void step04_noNPlusOne() {
        Statistics statistics = emf.unwrap(SessionFactory.class).getStatistics();
        statistics.clear();

        List<String> catalog = service().catalog();

        assertThat(catalog).containsExactly(
                "Children of Dune — Frank Herbert",
                "Clean Architecture — Robert Martin",
                "Clean Code — Robert Martin",
                "Dune — Frank Herbert",
                "Effective Java — Joshua Bloch",
                "Sapiens — Yuval Harari");
        assertThat(statistics.getPrepareStatementCount())
                .as("каталог должен строиться одним SQL-запросом, а не отдельным запросом за каждым автором")
                .isEqualTo(1);
    }
}
