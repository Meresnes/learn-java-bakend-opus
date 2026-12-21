package course.ch14;

import java.io.*;
import java.nio.charset.*;
import java.nio.file.*;
import java.util.*;
import java.util.function.Consumer;
import org.junit.jupiter.api.*;
import static org.assertj.core.api.Assertions.*;


@DisplayName("Урок 2 · Построчный импорт товаров")
class ProductFileTest {
    @org.junit.jupiter.api.io.TempDir Path dir;
    private final ProductFile file = new ProductFile();

    @Test
    @DisplayName("Шаг 1 · Байты и символы")
    void step01() throws Exception {
        var cs = Charset.forName("windows-1251");
        assertThat(file.decode("Чай".getBytes(cs), cs)).as("Не полагайся на кодировку операционной системы.").isEqualTo("Чай");
        assertThat(file.decode("Ё".getBytes(StandardCharsets.UTF_8), StandardCharsets.UTF_8)).isEqualTo("Ё");
    }

    @Test
    @DisplayName("Шаг 2 · Путь к выгрузке")
    void step02() throws Exception {
        assertThat(file.source(dir, "a/../b.tsv")).as("Сравнивай компоненты пути после нормализации.").isEqualTo(dir.resolve("b.tsv"));
        for (String bad : List.of("../out", ".", dir.resolve("x").toString())) {
            assertThatIllegalArgumentException().isThrownBy(() -> file.source(dir, bad));
        }
    }

    @Test
    @DisplayName("Шаг 3 · Чтение заголовка")
    void step03() throws Exception {
        Path p = dir.resolve("x");
        Files.writeString(p, "SKU\tНазвание\r\n1\tЧай");
        assertThat(file.headers(p)).as("Пустой файл отличается от пустой первой строки.").containsExactly("SKU", "Название");
        Files.writeString(p, "");
        assertThat(file.headers(p)).isEmpty();
        for (String bad : List.of("A\tA", "A\t", " ")) {
            Files.writeString(p, bad);
            assertThatIllegalArgumentException().isThrownBy(() -> file.headers(p));
        }
    }

    @Test
    @DisplayName("Шаг 4 · Пустая последняя ячейка")
    void step04() throws Exception {
        var keys = List.of("A", "B");
        assertThat(file.cells(keys, "7\t")).as("Различай отсутствующую ячейку и ячейку без текста.").containsEntry("B", "").containsEntry("A", "7");
        assertThatIllegalArgumentException().isThrownBy(() -> file.cells(keys, "7"));
        assertThatIllegalArgumentException().isThrownBy(() -> file.cells(keys, "7\t8\t9"));
    }

    @Test
    @DisplayName("Шаг 5 · Импорт без накопления строк")
    void step05() throws Exception {
        Path p = dir.resolve("in.tsv");
        Files.writeString(p, "Название\tSKU\nЧай\t7\nКофе\t8");
        List<String> seen = new ArrayList<>();
        assertThat(file.read(p, x -> seen.add(x.code + x.name))).as("Получатель должен увидеть первую строку до ошибки во второй.").isEqualTo(2);
        assertThat(seen).containsExactly("7Чай", "8Кофе");
        Files.writeString(p, "SKU\n1\nx\ty\n3");
        assertThatIllegalArgumentException().isThrownBy(() -> file.read(p, x -> seen.add(x.code)));
        assertThat(seen).endsWith("1");
        Files.writeString(p, "");
        assertThat(file.read(p, x -> fail("Файл пуст"))).isZero();
    }
}
