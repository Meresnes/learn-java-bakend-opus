package course.ch23;

import java.util.*;
import java.util.function.*;
import org.junit.jupiter.api.*;
import static org.assertj.core.api.Assertions.*;


@DisplayName("Урок 1 · От точки останова до SQL")
class DebugLabTest {
    private final DebugLab lab = new DebugLab();
    private final DebugLab.State db = new DebugLab.State();

    @Test
    @DisplayName("Шаг 1 · Запрос на входе")
    void step01() throws Exception {
        assertThat(lab.key(" a ")).as("Проверяй значение до и после преобразования.").isEqualTo("A");
        assertThat(lab.key("b2")).isEqualTo("B2");
    }

    @Test
    @DisplayName("Шаг 2 · Навигация по стеку")
    void step02() throws Exception {
        var stack = List.of("execute","upsertRecord","executeUpsert");
        assertThat(lab.route(stack)).as("Верхний кадр — место текущей остановки.").containsExactly("executeUpsert","upsertRecord","execute");
        assertThat(stack.get(0)).isEqualTo("execute");
    }

    @Test
    @DisplayName("Шаг 3 · Подготовка индекса")
    void step03() throws Exception {
        var pending = lab.prepare(db,"A",8);
        assertThat(pending).as("Подготовка данных не означает публикацию.").containsEntry("A",8);
        assertThat(db.table).isEmpty();
        assertThat(db.search).isEmpty();
        assertThat(db.trace).containsExactly("prepare");
    }

    @Test
    @DisplayName("Шаг 4 · Ключ SQL")
    void step04() throws Exception {
        assertThat(lab.persist(db,"K",0)).as("Нулевой остаток не означает отсутствие товара.").startsWith("insert");
        assertThat(lab.persist(db,"K",4)).startsWith("update");
        assertThat(db.table).containsEntry("K",4);
        assertThat(db.trace).containsExactly("insertProduct","updateProduct");
    }

    @Test
    @DisplayName("Шаг 5 · Потерянное обновление")
    void step05() throws Exception {
        lab.save(db," a ",3);
        lab.save(db,"A",9);
        assertThat(db.search).as("Сравни первую и вторую остановку на одной строке.").isEqualTo(db.table).containsEntry("A",9);
        assertThat(db.trace).containsExactly("prepare","insertProduct","publish","prepare","updateProduct","publish");
        assertThatIllegalArgumentException().isThrownBy(() -> lab.save(db,"A",-1));
        assertThat(db.table).containsEntry("A",9);
        assertThat(db.trace).hasSize(6);
    }
}
