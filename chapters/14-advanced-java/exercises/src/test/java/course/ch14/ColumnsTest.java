package course.ch14;

import java.lang.annotation.*;
import java.lang.reflect.*;
import java.util.*;
import org.junit.jupiter.api.*;
import static org.assertj.core.api.Assertions.*;


@DisplayName("Урок 1 · Как связать заголовки файла с полями Java")
class ColumnsTest {
    private final Columns columns = new Columns();

    static class Partner {
        @Columns.Column("ID") public String key;
    }

    static class Broken {
        @Columns.Column("A") public String first;
        @Columns.Column("A") public String second;
    }

    @Test
    @DisplayName("Шаг 1 · Описание класса")
    void step01() throws Exception {
        assertThat(columns.typeOf(new Partner())).as("Тип параметра Object может отличаться от типа экземпляра.").isEqualTo(Partner.class);
        assertThat(columns.typeOf("A")).isEqualTo(String.class);
    }

    @Test
    @DisplayName("Шаг 2 · Поля экземпляра")
    void step02() throws Exception {
        class Child extends Partner {
            private String secret;
            public static final String FLAG = "X";
        }
        assertThat(columns.fields(Child.class)).as("Проверь происхождение поля и его модификаторы.").containsExactly("secret");
        assertThat(columns.fields(Columns.Product.class)).hasSize(3);
        assertThat(columns.fields(Object.class)).isEmpty();
    }

    @Test
    @DisplayName("Шаг 3 · Аннотация как контракт")
    void step03() throws Exception {
        assertThat(columns.header(Columns.Product.class.getField("name"))).as("Имя поля и значение аннотации могут различаться.").contains("Название");
        assertThat(columns.header(Columns.Product.class.getField("internal"))).isEmpty();
    }

    @Test
    @DisplayName("Шаг 4 · Индекс по внешнему имени")
    void step04() throws Exception {
        var index = columns.index(Columns.Product.class);
        assertThat(index).as("Не теряй первое соответствие при конфликте.").containsOnlyKeys("SKU", "Название");
        assertThat(index.get("SKU").getName()).isEqualTo("code");
        assertThatThrownBy(() -> columns.index(Broken.class))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("A");
    }

    @Test
    @DisplayName("Шаг 5 · Заполнение объекта")
    void step05() throws Exception {
        var p = columns.bind(Columns.Product.class, Map.of("SKU", "P7", "internal", "x"));
        assertThat(p.code).as("Используй переданный тип и заполняй только разрешённые поля.").isEqualTo("P7");
        assertThat(p.internal).isNull();
        assertThat(p.name).isNull();
        assertThat(columns.bind(Partner.class, Map.of("ID", "A")).key).isEqualTo("A");
    }
}
