package course.ch05;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Проверки урока 5, шаги 1–5. Этот файл менять не нужно. Нужна запущенная база: docker compose up -d */
@DisplayName("Урок 5 · DAO")
class JdbcMemberDaoTest {

    private final MemberDao dao = new JdbcMemberDao(Db.dataSource());

    @BeforeEach
    void resetDatabase() {
        TestDb.reset();
    }

    @Test
    @DisplayName("Шаг 1 · findById возвращает читателя или пустой Optional")
    void step01_findById() {
        assertThat(dao.findById(1)).contains(new Member(1L, "Ann", "ann@mail.com", "Moscow"));
        assertThat(dao.findById(4)).as("город не указан").contains(new Member(4L, "Dan", "dan@mail.com", null));
        assertThat(dao.findById(999)).isEmpty();
    }

    @Test
    @DisplayName("Шаг 2 · findAll возвращает всех читателей по возрастанию id")
    void step02_findAll() {
        assertThat(dao.findAll()).containsExactly(
                new Member(1L, "Ann", "ann@mail.com", "Moscow"),
                new Member(2L, "Bob", "bob@mail.com", "Kazan"),
                new Member(3L, "Kate", "kate@mail.com", "Moscow"),
                new Member(4L, "Dan", "dan@mail.com", null));
        TestDb.execute("DELETE FROM loans");
        TestDb.execute("DELETE FROM members");
        assertThat(dao.findAll()).as("таблица пуста — список пуст").isEmpty();
    }

    @Test
    @DisplayName("Шаг 3 · save добавляет читателя и возвращает его с идентификатором из базы")
    void step03_save() {
        Member saved = dao.save(Member.unsaved("Eve", "eve@mail.com", "Sochi"));
        assertThat(saved).isEqualTo(new Member(5L, "Eve", "eve@mail.com", "Sochi"));
        assertThat(TestDb.rows("SELECT id, name, email, city FROM members WHERE email = 'eve@mail.com'"))
                .containsExactly("5 | Eve | eve@mail.com | Sochi");

        Member noCity = dao.save(Member.unsaved("Sam", "sam@mail.com", null));
        assertThat(noCity.id()).isEqualTo(6L);
        assertThat(TestDb.single("SELECT city FROM members WHERE id = 6")).as("город не указан").isEqualTo("null");
    }

    @Test
    @DisplayName("Шаг 3 · save: повтор e-mail — DataAccessException с причиной SQLException")
    void step03_saveDuplicateEmail() {
        assertThatThrownBy(() -> dao.save(Member.unsaved("Another Ann", "ann@mail.com", null)))
                .isInstanceOf(DataAccessException.class)
                .hasCauseInstanceOf(SQLException.class);
        assertThat(TestDb.single("SELECT COUNT(*) FROM members")).as("новая строка не появилась").isEqualTo("4");
    }

    @Test
    @DisplayName("Шаг 4 · update меняет имя, e-mail и город")
    void step04_update() {
        assertThat(dao.update(new Member(2L, "Robert", "robert@mail.com", null))).isTrue();
        assertThat(TestDb.rows("SELECT id, name, email, city FROM members WHERE id = 2"))
                .containsExactly("2 | Robert | robert@mail.com | null");
        assertThat(TestDb.single("SELECT name FROM members WHERE id = 1")).as("другие читатели не тронуты").isEqualTo("Ann");
        assertThat(dao.update(new Member(999L, "Ghost", "ghost@mail.com", null))).as("читателя 999 нет").isFalse();
    }

    @Test
    @DisplayName("Шаг 5 · deleteById удаляет читателя и сообщает, был ли он")
    void step05_deleteById() {
        assertThat(dao.deleteById(4)).isTrue();
        assertThat(TestDb.single("SELECT COUNT(*) FROM members")).isEqualTo("3");
        assertThat(dao.deleteById(999)).as("читателя 999 нет").isFalse();
    }

    @Test
    @DisplayName("Шаг 5 · deleteById: у читателя есть выдачи — DataAccessException, читатель остаётся")
    void step05_deleteWithLoans() {
        assertThatThrownBy(() -> dao.deleteById(1))
                .as("на читателя ссылаются строки таблицы loans, база не даст его удалить")
                .isInstanceOf(DataAccessException.class)
                .hasCauseInstanceOf(SQLException.class);
        assertThat(TestDb.single("SELECT COUNT(*) FROM members WHERE id = 1")).isEqualTo("1");
    }
}
