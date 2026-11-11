package course.ch02.optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.NoSuchElementException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Урок 4 · Optional")
class OptionalTest {

    private static final User BOSS = new User(1, "boss@corp.com", "The Boss", null);
    private static final User ANN = new User(2, "Ann@Mail.com", "Ann", 1L);
    private static final User NONAME = new User(3, "x@mail.com", "  ", 99L);   // руководителя 99 нет
    private static final User NULLNAME = new User(4, "y@mail.com", null, null);

    private final UserDirectory dir = new UserDirectory(List.of(BOSS, ANN, NONAME, NULLNAME));

    @Test
    @DisplayName("Шаг 1 · findById")
    void step01_findById() {
        assertThat(dir.findById(2)).contains(ANN);
        assertThat(dir.findById(42)).isEmpty();
    }

    @Test
    @DisplayName("Шаг 2 · findByEmail — регистр, пробелы, null")
    void step02_findByEmail() {
        assertThat(dir.findByEmail(" ann@mail.com ")).contains(ANN);
        assertThat(dir.findByEmail("nobody@mail.com")).isEmpty();
        assertThat(dir.findByEmail(null)).isEmpty();
    }

    @Test
    @DisplayName("Шаг 3 · displayNameOf")
    void step03_displayName() {
        assertThat(dir.displayNameOf(2)).isEqualTo("Ann");
        assertThat(dir.displayNameOf(3)).as("пустое имя → email").isEqualTo("x@mail.com");
        assertThat(dir.displayNameOf(4)).as("null имя → email").isEqualTo("y@mail.com");
        assertThat(dir.displayNameOf(42)).isEqualTo("unknown");
    }

    @Test
    @DisplayName("Шаг 4 · managerOf — цепочка через flatMap")
    void step04_managerOf() {
        assertThat(dir.managerOf(2)).contains(BOSS);
        assertThat(dir.managerOf(1)).as("у босса нет руководителя").isEmpty();
        assertThat(dir.managerOf(3)).as("руководителя нет в справочнике").isEmpty();
        assertThat(dir.managerOf(42)).as("нет пользователя").isEmpty();
    }

    @Test
    @DisplayName("Шаг 5 · requireById")
    void step05_requireById() {
        assertThat(dir.requireById(1)).isEqualTo(BOSS);
        assertThatThrownBy(() -> dir.requireById(42))
                .isInstanceOf(NoSuchElementException.class)
                .hasMessage("User not found: 42");
    }

    @Test
    @DisplayName("Шаг 6 · emailDomainOf без get() (исправить)")
    void step06_emailDomain() {
        assertThat(dir.emailDomainOf(1)).contains("corp.com");
        assertThat(dir.emailDomainOf(42)).as("нет пользователя → empty, а не исключение").isEmpty();
    }
}
