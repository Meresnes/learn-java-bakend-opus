package project01;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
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
    void prepareData() {
        TestData.writeFiles(dir);
    }

    /** Запускает приложение с аргументами: папка с данными + переданные. */
    private int run(String... commandArgs) {
        String[] args = new String[commandArgs.length + 1];
        args[0] = dir.toString();
        System.arraycopy(commandArgs, 0, args, 1, commandArgs.length);
        return App.run(args,
                new PrintStream(outBytes, true, StandardCharsets.UTF_8),
                new PrintStream(errBytes, true, StandardCharsets.UTF_8));
    }

    private List<String> outLines() {
        return outBytes.toString(StandardCharsets.UTF_8).strip().lines().toList();
    }

    private String err() {
        return errBytes.toString(StandardCharsets.UTF_8);
    }

    @Test
    @DisplayName("6.1 · top-books с числом: печатает рейтинг, код 0")
    void topBooks() {
        assertThat(run("top-books", "2")).isZero();
        assertThat(outLines()).containsExactly("1. Dune - 3", "2. Clean Code - 2");
        assertThat(err()).as("при успехе в поток ошибок ничего не пишется").isEmpty();
    }

    @Test
    @DisplayName("6.2 · top-books и members без числа: первые 5")
    void defaultCount() {
        assertThat(run("top-books")).isZero();
        assertThat(outLines()).hasSize(5);
        outBytes.reset();
        assertThat(run("members")).isZero();
        assertThat(outLines()).containsExactly("1. Ann - 3", "2. Bob - 3", "3. Kate - 2");
    }

    @Test
    @DisplayName("6.3 · genres")
    void genres() {
        assertThat(run("genres")).isZero();
        assertThat(outLines()).containsExactly("PROGRAMMING: 3", "FICTION: 4", "SCIENCE: 1", "HISTORY: 0");
    }

    @Test
    @DisplayName("6.4 · overdue с датой: срок выдачи 14 дней")
    void overdue() {
        assertThat(run("overdue", "2026-03-01")).isZero();
        assertThat(outLines()).containsExactly(
                "Kate: Effective Java (14 days overdue)",
                "Kate: Dune (10 days overdue)");
    }

    @Test
    @DisplayName("6.5 · unread")
    void unread() {
        assertThat(run("unread")).isZero();
        assertThat(outLines()).containsExactly("- SPQR");
    }

    @Test
    @DisplayName("6.6 · ошибки в аргументах: код 1, сообщение в потоке ошибок, обычный вывод пуст")
    void usageErrors() {
        assertThat(App.run(new String[]{}, new PrintStream(outBytes), new PrintStream(errBytes)))
                .as("аргументов нет").isEqualTo(1);
        assertThat(err()).as("нужна подсказка, как запускать программу").isNotBlank();

        errBytes.reset();
        assertThat(run("dance")).as("неизвестная команда").isEqualTo(1);
        assertThat(err()).contains("dance");

        assertThat(run("top-books", "many")).as("количество не число").isEqualTo(1);
        assertThat(run("top-books", "0")).as("количество должно быть положительным").isEqualTo(1);
        assertThat(run("overdue", "01.03.2026")).as("дата не в формате ГГГГ-ММ-ДД").isEqualTo(1);
        assertThat(outBytes.size()).as("при ошибке отчёт не печатается").isZero();
    }

    @Test
    @DisplayName("6.7 · ошибки в данных: код 2 и сообщение, начинающееся с «Data error»")
    void dataErrors() {
        TestData.write(dir.resolve("loans.csv"), "bookId;memberId;borrowedOn;returnedOn\nb99;m1;2026-01-01;\n");
        assertThat(run("genres")).as("выдача несуществующей книги b99").isEqualTo(2);
        assertThat(err()).startsWith("Data error");
        assertThat(outBytes.size()).isZero();

        errBytes.reset();
        int code = App.run(new String[]{dir.resolve("no-such-folder").toString(), "genres"},
                new PrintStream(outBytes), new PrintStream(errBytes));
        assertThat(code).as("папки с данными нет").isEqualTo(2);
        assertThat(err()).startsWith("Data error");
    }
}
