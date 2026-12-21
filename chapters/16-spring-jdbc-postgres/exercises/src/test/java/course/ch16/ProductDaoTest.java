package course.ch16;

import org.springframework.jdbc.core.JdbcTemplate;
import java.util.*;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.junit.jupiter.api.*;
import static org.assertj.core.api.Assertions.*;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers
@DisplayName("Урок 1 · Spring JDBC и SQL в XML")
class ProductDaoTest extends PgTest {
    private ProductDao dao;

    @BeforeEach
    void prepare() {
        dao = new ProductDao(jdbc);
    }

    @Test
    @DisplayName("Шаг 1 · Регистрация миграции")
    void step01() throws Exception {
        Map<Integer, String> versions = new TreeMap<>();
        dao.register(versions);
        assertThat(versions).as("В реестре хранится текст запроса, а не ключ ресурса.").containsOnlyKeys(1);
        assertThat(versions.get(1)).isEqualTo(Sql.get("schema"));
        jdbc.execute("drop table product");
        jdbc.execute(versions.get(1));
        assertThat(jdbc.queryForObject("select count(*) from product", Integer.class)).isZero();
        versions.put(1, "old");
        assertThatIllegalStateException().isThrownBy(() -> dao.register(versions));
        assertThat(versions.get(1)).isEqualTo("old");
    }

    @Test
    @DisplayName("Шаг 2 · Скалярный запрос")
    void step02() throws Exception {
        assertThat(dao.countAtLeast(2)).as("Считай товары, а не сумму остатков.").isEqualTo(2);
        assertThat(dao.countAtLeast(0)).isEqualTo(3);
        assertThat(dao.countAtLeast(9)).isZero();
    }

    @Test
    @DisplayName("Шаг 3 · Преобразование строки")
    void step03() throws Exception {
        var rows = jdbc.query("select stock, name, code from product order by code", dao.mapper());
        assertThat(rows).as("Порядок столбцов не является частью контракта.").extracting(x -> x.code).containsExactly("A", "B", "C");
        assertThat(rows.get(1).name).isEqualTo("Кофе");
        assertThat(rows.get(1).stock).isEqualTo(2);
    }

    @Test
    @DisplayName("Шаг 4 · Именованные параметры")
    void step04() throws Exception {
        assertThat(dao.find(List.of("C", "A", "C", "missing"))).as("Пустой список кодов не должен порождать некорректный SQL.")
                .extracting(p -> p.code).containsExactly("A", "C");
        assertThat(dao.find(List.of())).isEmpty();
        assertThat(dao.find(List.of("O'Reilly"))).isEmpty();
    }

    @Test
    @DisplayName("Шаг 5 · Пакетная вставка")
    void step05() throws Exception {
        var result = dao.insert(List.of(new Product("E", "Лён", 4), new Product("D", "Рис", 1)));
        assertThat(result).as("Для каждого товара важен порядок параметров запроса.").containsExactly(1, 1);
        assertThat(dao.insert(List.of())).isEmpty();
        assertThat(jdbc.queryForObject("select name from product where code='D'", String.class)).isEqualTo("Рис");
        assertThatThrownBy(() -> dao.insert(List.of(new Product("A", "Чай", 2))))
                .isInstanceOf(org.springframework.dao.DuplicateKeyException.class);
    }
}
