package project02;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Приёмочные тесты этапа 3. Этот файл менять не нужно. */
@DisplayName("Этап 3 · BookDao")
class Stage3BookDaoTest {

    private static final Book CLEAN_CODE = new Book(1L, "9780132350884", "Clean Code", 1, 2008, 3500);
    private static final Book CLEAN_ARCH = new Book(2L, "9780134494166", "Clean Architecture", 1, 2017, 3900);
    private static final Book EFFECTIVE_JAVA = new Book(3L, "9780134685991", "Effective Java", 2, 2018, 4200);
    private static final Book DUNE = new Book(4L, "9780441013593", "Dune", 3, 1965, 1500);
    private static final Book PATTERNS = new Book(5L, "9780201633610", "Design Patterns", 2, 1994, 4800);

    private final BookDao dao = new JdbcBookDao(Db.dataSource());

    @BeforeEach
    void resetDatabase() {
        TestDb.reset();
    }

    @Test
    @DisplayName("3.1 · findByIsbn")
    void findByIsbn() {
        assertThat(dao.findByIsbn("9780441013593")).contains(DUNE);
        assertThat(dao.findByIsbn("0000000000000")).isEmpty();
    }

    @Test
    @DisplayName("3.2 · findAll — по названию")
    void findAll() {
        assertThat(dao.findAll()).containsExactly(CLEAN_ARCH, CLEAN_CODE, PATTERNS, DUNE, EFFECTIVE_JAVA);
    }

    @Test
    @DisplayName("3.3 · findByPublisher — книги одного издательства по названию")
    void findByPublisher() {
        assertThat(dao.findByPublisher(1)).containsExactly(CLEAN_ARCH, CLEAN_CODE);
        assertThat(dao.findByPublisher(2)).containsExactly(PATTERNS, EFFECTIVE_JAVA);
        assertThat(dao.findByPublisher(99)).isEmpty();
    }

    @Test
    @DisplayName("3.4 · save возвращает книгу с id из базы; неизвестное издательство — DataAccessException")
    void save() {
        Book saved = dao.save(Book.unsaved("9781492078005", "Learning SQL", 2, 2020, 4550));
        assertThat(saved).isEqualTo(new Book(6L, "9781492078005", "Learning SQL", 2, 2020, 4550));
        assertThat(dao.findByIsbn("9781492078005")).contains(saved);
        assertThatThrownBy(() -> dao.save(Book.unsaved("9780000000000", "Orphan", 99, 2020, 100)))
                .isInstanceOf(DataAccessException.class);
    }

    @Test
    @DisplayName("3.5 · update меняет все поля, кроме id")
    void update() {
        Book changed = new Book(4L, "9780441013593", "Dune (Deluxe)", 2, 2019, 2900);
        assertThat(dao.update(changed)).isTrue();
        assertThat(dao.findByIsbn("9780441013593")).contains(changed);
        assertThat(dao.update(new Book(99L, "9780000000000", "Ghost", 1, 2000, 0))).isFalse();
    }

    @Test
    @DisplayName("3.6 · deleteByIsbn")
    void deleteByIsbn() {
        assertThat(dao.deleteByIsbn("9780441013593")).isTrue();
        assertThat(dao.findByIsbn("9780441013593")).isEmpty();
        assertThat(dao.deleteByIsbn("9780441013593")).as("уже удалена").isFalse();
        assertThat(TestDb.single("SELECT COUNT(*) FROM books")).isEqualTo("4");
    }
}
