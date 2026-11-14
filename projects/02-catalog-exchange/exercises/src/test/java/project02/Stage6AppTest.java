package project02;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Приёмочные тесты этапа 6. Этот файл менять не нужно. */
@DisplayName("Этап 6 · App")
class Stage6AppTest {

    @TempDir
    Path dir;

    private final ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
    private final ByteArrayOutputStream errBytes = new ByteArrayOutputStream();

    @BeforeEach
    void resetDatabase() {
        TestDb.reset();
    }

    private int run(String... args) {
        outBytes.reset();
        errBytes.reset();
        return App.run(args,
                new PrintStream(outBytes, true, StandardCharsets.UTF_8),
                new PrintStream(errBytes, true, StandardCharsets.UTF_8));
    }

    private List<String> out() {
        return outBytes.toString(StandardCharsets.UTF_8).strip().lines().toList();
    }

    private String err() {
        return errBytes.toString(StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("6.1 · books: книги по названию в формате «isbn | название | код | год | цена»")
    void books() {
        assertThat(run("books")).isZero();
        assertThat(out()).containsExactly(
                "9780134494166 | Clean Architecture | PH | 2017 | 39.00",
                "9780132350884 | Clean Code | PH | 2008 | 35.00",
                "9780201633610 | Design Patterns | AW | 1994 | 48.00",
                "9780441013593 | Dune | ACE | 1965 | 15.00",
                "9780134685991 | Effective Java | AW | 2018 | 42.00");
        assertThat(err()).isEmpty();
    }

    @Test
    @DisplayName("6.2 · export: файл записан, сообщение с количеством записей")
    void export() throws Exception {
        Path file = dir.resolve("catalog.xml");
        assertThat(run("export", file.toString())).isZero();
        assertThat(out()).containsExactly("Exported 3 publishers and 5 books to " + file);
        assertThat(Files.readString(file, StandardCharsets.UTF_8))
                .startsWith("<?xml").contains("<book isbn=\"9780441013593\">");
    }

    @Test
    @DisplayName("6.3 · import: отчёт о загрузке и список ошибок")
    void importFile() throws Exception {
        Path file = dir.resolve("in.xml");
        Files.writeString(file, """
                <catalog exportedOn="2026-03-01">
                  <publishers><publisher code="ORLY"><name>O'Reilly Media</name></publisher></publishers>
                  <books>
                    <book isbn="9781492078005"><title>Learning SQL</title><publisher>ORLY</publisher><year>2020</year><price>45.50</price></book>
                    <book isbn="12345"><title>Broken</title><publisher>ORLY</publisher><year>2020</year><price>1.00</price></book>
                  </books>
                </catalog>
                """, StandardCharsets.UTF_8);
        assertThat(run("import", file.toString())).as("ошибки в отдельных записях — не повод завершаться с ошибкой").isZero();
        List<String> lines = out();
        assertThat(lines.subList(0, 3)).containsExactly(
                "Publishers: 1 created, 0 updated",
                "Books: 1 created, 0 updated",
                "Errors: 1");
        assertThat(lines.get(3)).startsWith("- ").contains("12345");
        assertThat(lines).hasSize(4);
    }

    @Test
    @DisplayName("6.4 · delete-book: удаляет книгу; нет такой — код 1")
    void deleteBook() {
        assertThat(run("delete-book", "9780441013593")).isZero();
        assertThat(out()).containsExactly("Deleted 9780441013593");
        assertThat(run("delete-book", "9780441013593")).isEqualTo(1);
        assertThat(err()).contains("9780441013593");
        assertThat(outBytes.size()).isZero();
    }

    @Test
    @DisplayName("6.5 · ошибки в аргументах: код 1, подсказка в потоке ошибок")
    void usageErrors() {
        assertThat(run()).as("без команды").isEqualTo(1);
        assertThat(err()).isNotBlank();
        assertThat(run("dance")).as("неизвестная команда").isEqualTo(1);
        assertThat(err()).contains("dance");
        assertThat(run("export")).as("нет имени файла").isEqualTo(1);
        assertThat(run("import")).as("нет имени файла").isEqualTo(1);
        assertThat(run("delete-book")).as("нет ISBN").isEqualTo(1);
        assertThat(outBytes.size()).isZero();
    }

    @Test
    @DisplayName("6.6 · ошибки данных: код 2 и сообщение «Data error»")
    void dataErrors() throws Exception {
        assertThat(run("import", dir.resolve("missing.xml").toString())).as("файла нет").isEqualTo(2);
        assertThat(err()).startsWith("Data error");

        Path broken = dir.resolve("broken.xml");
        Files.writeString(broken, "<catalog><books>", StandardCharsets.UTF_8);
        assertThat(run("import", broken.toString())).as("испорченный XML").isEqualTo(2);
        assertThat(err()).startsWith("Data error");
        assertThat(outBytes.size()).isZero();
    }
}
