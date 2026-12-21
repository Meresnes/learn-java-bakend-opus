package course.ch15;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.junit.jupiter.api.*;
import static org.assertj.core.api.Assertions.*;


@DisplayName("Урок 1 · Модули и иерархия контекстов")
class ModulesTest {
    private final Modules modules = new Modules();

    @Test
    @DisplayName("Шаг 1 · Регистрация до запуска")
    void step01() throws Exception {
        try (var c = new AnnotationConfigApplicationContext()) {
            modules.register(c);
            assertThat(c.isActive()).as("Сборка описаний и создание объектов происходят в разное время.").isFalse();
            c.refresh();
            assertThat(c.getBean(Modules.Catalog.class)).isSameAs(c.getBean("catalog"));
        }
    }

    @Test
    @DisplayName("Шаг 2 · Сборка приложения из модулей")
    void step02() throws Exception {
        try (var c = modules.combined()) {
            assertThat(c.getBean(Modules.Card.class).show("7")).as("Проверь, откуда берётся каждая зависимость Card.").isEqualTo("Товар 7");
            assertThat(c.getBean(Modules.DataModule.class)).isNotNull();
            assertThat(c.getBean(Modules.WebModule.class)).isNotNull();
        }
    }

    @Test
    @DisplayName("Шаг 3 · Общий родитель")
    void step03() throws Exception {
        try (var root = modules.root()) {
            assertThat(root.getBean("label")).as("В родителе остаются зависимости, общие для всех интерфейсов.").isEqualTo("Основной");
            assertThat(root.getBean(Modules.Catalog.class)).isSameAs(root.getBean("catalog"));
            assertThat(root.getBeansOfType(Modules.Card.class)).isEmpty();
        }
    }

    @Test
    @DisplayName("Шаг 4 · Дочерний интерфейс")
    void step04() throws Exception {
        try (var root = modules.root()) {
            try (var child = modules.child(root)) {
                assertThat(child.getBean(Modules.Catalog.class)).as("Не создавай второй экземпляр общего сервиса.").isSameAs(root.getBean("catalog"));
                assertThat(child.getBean(Modules.Card.class).show("X")).isEqualTo("Товар X");
                assertThat(child.containsLocalBean("catalog")).isFalse();
                assertThat(root.getBeansOfType(Modules.Card.class)).isEmpty();
            }
            assertThat(root.isActive()).isTrue();
        }
    }

    @Test
    @DisplayName("Шаг 5 · Локальная настройка")
    void step05() throws Exception {
        try (var root = modules.root();
             var a = modules.partner(root, "A");
             var b = modules.partner(root, "B")) {
            assertThat(a.getBean("label")).as("Локальное имя не должно менять настройки родителя.").isEqualTo("A");
            assertThat(b.getBean("label")).isEqualTo("B");
            assertThat(root.getBean("label")).isEqualTo("Основной");
            assertThat(a.getBean(Modules.Card.class)).isNotSameAs(b.getBean(Modules.Card.class));
            assertThat(a.getBean("catalog")).isSameAs(b.getBean("catalog"));
        }
    }
}
