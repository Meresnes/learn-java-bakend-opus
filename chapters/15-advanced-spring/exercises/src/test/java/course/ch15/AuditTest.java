package course.ch15;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.aop.framework.ProxyFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.aopalliance.intercept.MethodInterceptor;
import java.util.*;
import org.junit.jupiter.api.*;
import static org.assertj.core.api.Assertions.*;


@DisplayName("Урок 2 · Прокси, внутренние вызовы и события")
class AuditTest {
    private final Audit audit = new Audit();
    private final List<String> log = new ArrayList<>();
    private final Audit.Writer store = new Audit.Store();

    @Test
    @DisplayName("Шаг 1 · Граница вызова")
    void step01() throws Exception {
        var proxy = audit.wrap(store, call -> {
            log.add(call.getMethod().getName());
            return call.proceed();
        });
        assertThat(proxy.save("A")).as("Клиент должен вызвать метод у обёртки.").isEqualTo("ok:A");
        assertThat(log).containsExactly("save");
        assertThat(proxy).isNotSameAs(store);
    }

    @Test
    @DisplayName("Шаг 2 · Журнал при исключении")
    void step02() throws Exception {
        var proxy = audit.wrap(store, audit.trace(log));
        assertThat(proxy.save("B")).as("Конец вызова и успех операции означают разные вещи.").isEqualTo("ok:B");
        assertThatIllegalArgumentException().isThrownBy(() -> proxy.save(""));
        assertThat(log).containsExactly("start:save", "end:save", "start:save", "end:save");
    }

    @Test
    @DisplayName("Шаг 3 · Вызов внутри объекта")
    void step03() throws Exception {
        var proxy = audit.wrap(store, audit.trace(log));
        proxy.saveAll(List.of("A", "B"));
        assertThat(log).containsExactly("start:saveAll", "end:saveAll");
        log.clear();
        audit.batch(proxy, List.of("A", "B"));
        assertThat(log).as("Проверь, какой объект стоит слева от точки.").containsExactly("start:save", "end:save", "start:save", "end:save");
        List<String> seen = new ArrayList<>();
        var observed = audit.wrap(store, call -> {
            seen.add((String) call.getArguments()[0]);
            return call.proceed();
        });
        audit.batch(observed, List.of());
        assertThatIllegalArgumentException().isThrownBy(() ->
                audit.batch(observed, List.of("X", "", "Y")));
        assertThat(seen).as("Не продолжай после первой ошибки").containsExactly("X", "");
    }

    @Test
    @DisplayName("Шаг 4 · Подписчик витрины")
    void step04() throws Exception {
        try (var c = new AnnotationConfigApplicationContext()) {
            audit.subscribe(c);
            c.refresh();
            c.publishEvent("unrelated");
            c.publishEvent(new Audit.Saved("X"));
            assertThat(c.getBean(Audit.Showcase.class).codes).as("Обработчик должен принадлежать контейнеру.").containsExactly("X");
        }
    }

    @Test
    @DisplayName("Шаг 5 · Уведомление об успехе")
    void step05() throws Exception {
        try (var c = new AnnotationConfigApplicationContext()) {
            audit.subscribe(c);
            c.refresh();
            var writer = audit.wrap(store, audit.trace(log));
            assertThat(audit.publish(writer, "Y", c)).as("Не передавай витрине служебный префикс ответа.").isEqualTo("ok:Y");
            assertThatIllegalArgumentException().isThrownBy(() -> audit.publish(writer, " ", c));
            assertThat(c.getBean(Audit.Showcase.class).codes).containsExactly("Y");
            assertThat(log).hasSize(4);
        }
    }
}
