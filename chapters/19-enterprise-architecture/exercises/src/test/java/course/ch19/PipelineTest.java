package course.ch19;

import java.util.*;
import java.util.function.*;
import org.junit.jupiter.api.*;
import static org.assertj.core.api.Assertions.*;


@DisplayName("Урок 1 · Путь карточки по цепочке обработки")
class PipelineTest {
    private final Pipeline flow = new Pipeline();
    private final Pipeline.Context ctx = new Pipeline.Context("A", 2);
    private final List<String> log = new ArrayList<>();

    @Test
    @DisplayName("Шаг 1 · Граница REST")
    void step01() throws Exception {
        var in = new Pipeline.RequestRO();
        in.code = " A ";
        in.stock = 4;
        var c = flow.context(in);
        assertThat(c.code).as("У контекста собственный срок жизни.").isEqualTo("A");
        assertThat(c.stock).isEqualTo(4);
        assertThat(in.code).isEqualTo(" A ");
        in.code = null;
        assertThat(flow.context(in).code).isEmpty();
    }

    @Test
    @DisplayName("Шаг 2 · Команда проверки")
    void step02() throws Exception {
        flow.validate().execute(ctx);
        assertThat(ctx.result).as("Проверка должна сработать при исполнении команды.").isNull();
        assertThatIllegalArgumentException().isThrownBy(() ->
                flow.validate().execute(new Pipeline.Context(" ", 2))).withMessage("code");
        assertThatIllegalArgumentException().isThrownBy(() ->
                flow.validate().execute(new Pipeline.Context("B", -1))).withMessage("stock");
    }

    @Test
    @DisplayName("Шаг 3 · Адаптация для DAO")
    void step03() throws Exception {
        var save = flow.persist(row -> {
            log.add(row.sku + row.quantity);
            return 17L;
        });
        assertThat(log).as("Данные хранилища и результат сервиса имеют разные контракты.").isEmpty();
        save.execute(ctx);
        assertThat(log).containsExactly("A2");
        assertThat(ctx.result.id).isEqualTo(17);
    }

    @Test
    @DisplayName("Шаг 4 · Составной этап")
    void step04() throws Exception {
        List<Pipeline.Executor> steps = new ArrayList<>();
        steps.add(c -> log.add("1"));
        steps.add(c -> { throw new IllegalArgumentException("stop"); });
        steps.add(c -> log.add("3"));
        var chain = flow.group(steps);
        steps.clear();
        assertThatThrownBy(() -> chain.execute(ctx)).as("Не храни изменяемый список вызывающей стороны.").hasMessage("stop");
        assertThat(log).containsExactly("1");
    }

    @Test
    @DisplayName("Шаг 5 · Наблюдатели и декоратор")
    void step05() throws Exception {
        var writer = flow.observed(flow.persist(r -> 9), List.of(
                dto -> log.add("mail" + dto.id), dto -> log.add("cache" + dto.id)));
        writer.execute(ctx);
        assertThat(log).as("Уведомление зависит от успеха вызова.").containsExactly("mail9", "cache9");
        var fail = flow.observed(c -> { throw new IllegalStateException(); }, List.of(d -> log.add("bad")));
        assertThatIllegalStateException().isThrownBy(() -> fail.execute(ctx));
        assertThat(log).hasSize(2);
    }

    @Test
    @DisplayName("Шаг 6 · Сборка сегментов")
    void step06() throws Exception {
        var in = new Pipeline.RequestRO();
        in.code = "K";
        in.stock = -1;
        Pipeline.Dao dao = row -> { log.add(row.sku); return 42; };
        assertThatIllegalArgumentException().isThrownBy(() -> flow.save(in, dao)).withMessage("stock");
        assertThat(log).as("Отсутствие записи проверяй счётчиком вызовов.").isEmpty();
        in.stock = 0;
        assertThat(flow.save(in, dao).key).isEqualTo("P-42");
        assertThat(log).containsExactly("K");
    }
}
