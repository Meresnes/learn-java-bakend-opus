package project02;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Приёмочные тесты этапа 2. Этот файл менять не нужно. */
@DisplayName("Этап 2 · PublisherDao")
class Stage2PublisherDaoTest {

    private static final Publisher PH = new Publisher(1L, "PH", "Prentice Hall", "USA");
    private static final Publisher AW = new Publisher(2L, "AW", "Addison-Wesley", "USA");
    private static final Publisher ACE = new Publisher(3L, "ACE", "Ace Books", null);

    private final PublisherDao dao = new JdbcPublisherDao(Db.dataSource());

    @BeforeEach
    void resetDatabase() {
        TestDb.reset();
    }

    @Test
    @DisplayName("2.1 · findById и findByCode")
    void find() {
        assertThat(dao.findById(1)).contains(PH);
        assertThat(dao.findById(3)).as("страна не указана").contains(ACE);
        assertThat(dao.findById(99)).isEmpty();
        assertThat(dao.findByCode("AW")).contains(AW);
        assertThat(dao.findByCode("NOPE")).isEmpty();
    }

    @Test
    @DisplayName("2.2 · findAll — по коду")
    void findAll() {
        assertThat(dao.findAll()).containsExactly(ACE, AW, PH);
    }

    @Test
    @DisplayName("2.3 · save возвращает издательство с id из базы")
    void save() {
        Publisher saved = dao.save(Publisher.unsaved("ORLY", "O'Reilly Media", "USA"));
        assertThat(saved).isEqualTo(new Publisher(4L, "ORLY", "O'Reilly Media", "USA"));
        assertThat(dao.findByCode("ORLY")).contains(saved);
    }

    @Test
    @DisplayName("2.4 · save: повтор кода — DataAccessException с причиной SQLException")
    void saveDuplicate() {
        assertThatThrownBy(() -> dao.save(Publisher.unsaved("PH", "Copy", null)))
                .isInstanceOf(DataAccessException.class)
                .hasCauseInstanceOf(SQLException.class);
    }

    @Test
    @DisplayName("2.5 · update и deleteById")
    void updateAndDelete() {
        assertThat(dao.update(new Publisher(1L, "PH", "Prentice Hall PTR", null))).isTrue();
        assertThat(dao.findById(1)).contains(new Publisher(1L, "PH", "Prentice Hall PTR", null));
        assertThat(dao.update(new Publisher(99L, "X", "Ghost", null))).as("нет такого").isFalse();

        Publisher fresh = dao.save(Publisher.unsaved("NEW", "Without Books", null));
        assertThat(dao.deleteById(fresh.id())).isTrue();
        assertThat(dao.deleteById(fresh.id())).as("уже удалено").isFalse();
    }

    @Test
    @DisplayName("2.6 · deleteById: у издательства есть книги — DataAccessException")
    void deleteWithBooks() {
        assertThatThrownBy(() -> dao.deleteById(1)).isInstanceOf(DataAccessException.class);
        assertThat(dao.findById(1)).isPresent();
    }
}
