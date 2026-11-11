package project01;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Приёмочные тесты этапа 2. Этот файл менять не нужно. */
@DisplayName("Этап 2 · LibraryLoader")
class Stage2LibraryLoaderTest {

    @Test
    @DisplayName("2.1 · toBook собирает книгу из пяти значений")
    void toBook() {
        assertThat(LibraryLoader.toBook(List.of("b3", "Dune", "Frank Herbert", "FICTION", "1965")))
                .isEqualTo(new Book("b3", "Dune", "Frank Herbert", Genre.FICTION, 1965));
    }

    @Test
    @DisplayName("2.2 · toBook отвергает неизвестный жанр и нечисловой год")
    void toBookInvalid() {
        assertThatThrownBy(() -> LibraryLoader.toBook(List.of("b9", "X", "Y", "COMICS", "2000")))
                .as("жанра COMICS нет").isInstanceOf(DataException.class);
        assertThatThrownBy(() -> LibraryLoader.toBook(List.of("b9", "X", "Y", "FICTION", "two thousand")))
                .as("год должен быть числом").isInstanceOf(DataException.class);
    }

    @Test
    @DisplayName("2.3 · toMember собирает читателя")
    void toMember() {
        assertThat(LibraryLoader.toMember(List.of("m1", "Ann", "Moscow")))
                .isEqualTo(new Member("m1", "Ann", "Moscow"));
    }

    @Test
    @DisplayName("2.4 · toLoan: с датой возврата и без неё")
    void toLoan() {
        assertThat(LibraryLoader.toLoan(List.of("b3", "m1", "2026-01-05", "2026-01-15")))
                .isEqualTo(new Loan("b3", "m1", LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 15)));
        assertThat(LibraryLoader.toLoan(List.of("b2", "m3", "2026-02-01", "")))
                .as("пустая дата возврата — книга на руках")
                .isEqualTo(new Loan("b2", "m3", LocalDate.of(2026, 2, 1), null));
    }

    @Test
    @DisplayName("2.5 · toLoan отвергает неправильную дату")
    void toLoanInvalid() {
        assertThatThrownBy(() -> LibraryLoader.toLoan(List.of("b3", "m1", "05.01.2026", "")))
                .isInstanceOf(DataException.class);
    }

    @Test
    @DisplayName("2.6 · load читает три файла из папки")
    void load(@TempDir Path dir) {
        TestData.writeFiles(dir);
        Library library = LibraryLoader.load(dir);
        assertThat(library.books()).containsExactlyElementsOf(TestData.BOOKS);
        assertThat(library.members()).containsExactlyElementsOf(TestData.MEMBERS);
        assertThat(library.loans()).containsExactlyElementsOf(TestData.LOANS);
    }

    @Test
    @DisplayName("2.7 · load: нет файла или в нём ошибка — DataException")
    void loadErrors(@TempDir Path dir) {
        assertThatThrownBy(() -> LibraryLoader.load(dir))
                .as("в папке нет файлов").isInstanceOf(DataException.class);

        TestData.writeFiles(dir);
        TestData.write(dir.resolve("members.csv"), "id;name;city\nm1;Ann\n");
        assertThatThrownBy(() -> LibraryLoader.load(dir))
                .as("в members.csv строка с двумя значениями вместо трёх")
                .isInstanceOf(DataException.class);
    }
}
