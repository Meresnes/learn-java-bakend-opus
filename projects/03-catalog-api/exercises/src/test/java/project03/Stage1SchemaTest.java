package project03;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Приёмочные тесты этапа 1. Этот файл менять не нужно. */
@DisplayName("Этап 1 · Схема базы")
class Stage1SchemaTest extends CatalogTestBase {

    private void insertProduct(String sku, String name, String description, Long brandId, Long categoryId,
                               long priceCents, int stock) {
        jdbc.update("""
                INSERT INTO products (sku, name, description, brand_id, category_id, price_cents, stock)
                VALUES (?, ?, ?, ?, ?, ?, ?)""", sku, name, description, brandId, categoryId, priceCents, stock);
    }

    private String columnType(String table, String column) {
        return jdbc.queryForObject("""
                SELECT data_type FROM information_schema.columns
                WHERE table_schema = 'p03' AND table_name = ? AND column_name = ?""", String.class, table, column);
    }

    @Test
    @DisplayName("1.1 · демо-данные загружаются, id выдаёт база с единицы, типы колонок как в задании")
    void demoData() {
        assertThat(count("brands")).as("брендов в демо-данных").isEqualTo(3);
        assertThat(count("categories")).as("категорий в демо-данных").isEqualTo(3);
        assertThat(count("products")).as("товаров в демо-данных").isEqualTo(12);
        assertThat(jdbc.queryForObject("SELECT id FROM products WHERE sku = 'LT-1001'", Long.class)).isEqualTo(1L);
        assertThat(jdbc.queryForObject("SELECT id FROM brands WHERE name = 'Initech'", Long.class)).isEqualTo(3L);

        assertThat(columnType("brands", "id")).isEqualTo("bigint");
        assertThat(columnType("categories", "id")).isEqualTo("bigint");
        assertThat(columnType("products", "id")).isEqualTo("bigint");
        assertThat(columnType("products", "brand_id")).isEqualTo("bigint");
        assertThat(columnType("products", "category_id")).isEqualTo("bigint");
        assertThat(columnType("products", "price_cents")).as("цена в копейках может быть большой").isEqualTo("bigint");
        assertThat(columnType("products", "stock")).isEqualTo("integer");
    }

    @Test
    @DisplayName("1.2 · название бренда и код категории обязательны и не повторяются")
    void brandsAndCategories() {
        assertThatThrownBy(() -> jdbc.update("INSERT INTO brands (name) VALUES ('Acme')"))
                .as("второй бренд Acme").isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> jdbc.update("INSERT INTO brands (name) VALUES (NULL)"))
                .as("бренд без названия").isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> jdbc.update("INSERT INTO categories (code, name) VALUES ('AUDIO', 'Sound')"))
                .as("вторая категория AUDIO").isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> jdbc.update("INSERT INTO categories (code, name) VALUES (NULL, 'Sound')"))
                .as("категория без кода").isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> jdbc.update("INSERT INTO categories (code, name) VALUES ('TV', NULL)"))
                .as("категория без названия").isInstanceOf(DataAccessException.class);

        jdbc.update("INSERT INTO categories (code, name) VALUES ('TV', 'Televisions')");
        assertThat(count("categories")).isEqualTo(4);
    }

    @Test
    @DisplayName("1.3 · артикул обязателен, не повторяется и выглядит как AB-1234")
    void sku() {
        assertThatThrownBy(() -> insertProduct("LT-1001", "Copy", null, 1L, 1L, 100, 1))
                .as("повтор артикула LT-1001").isInstanceOf(DataAccessException.class);
        for (String bad : new String[]{"lt-1001", "LT-100", "LT1001", "LTX-1001", "LT-10011", "L1-1001"}) {
            assertThatThrownBy(() -> insertProduct(bad, "Bad", null, 1L, 1L, 100, 1))
                    .as("артикул %s не подходит под формат AB-1234", bad).isInstanceOf(DataAccessException.class);
        }
        assertThatThrownBy(() -> insertProduct(null, "No SKU", null, 1L, 1L, 100, 1))
                .as("товар без артикула").isInstanceOf(DataAccessException.class);

        insertProduct("ZZ-0000", "Good", null, 1L, 1L, 100, 1);
        assertThat(count("products")).isEqualTo(13);
    }

    @Test
    @DisplayName("1.4 · товар ссылается на существующие бренд и категорию; их нельзя удалить, пока есть товары")
    void references() {
        assertThatThrownBy(() -> insertProduct("ZZ-0001", "No brand", null, 99L, 1L, 100, 1))
                .as("бренда 99 нет").isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> insertProduct("ZZ-0002", "No category", null, 1L, 99L, 100, 1))
                .as("категории 99 нет").isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> insertProduct("ZZ-0003", "Null brand", null, null, 1L, 100, 1))
                .as("бренд обязателен").isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> insertProduct("ZZ-0004", "Null category", null, 1L, null, 100, 1))
                .as("категория обязательна").isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> jdbc.update("DELETE FROM brands WHERE id = 1"))
                .as("у бренда Acme есть товары").isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> jdbc.update("DELETE FROM categories WHERE id = 3"))
                .as("в категории AUDIO есть товары").isInstanceOf(DataAccessException.class);
        assertThat(count("brands")).isEqualTo(3);
    }

    @Test
    @DisplayName("1.5 · название обязательно, описание нет; цена и остаток не отрицательны")
    void values() {
        assertThatThrownBy(() -> insertProduct("ZZ-0001", null, null, 1L, 1L, 100, 1))
                .as("товар без названия").isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> insertProduct("ZZ-0002", "Negative price", null, 1L, 1L, -1, 1))
                .as("цена -1").isInstanceOf(DataAccessException.class);
        assertThatThrownBy(() -> insertProduct("ZZ-0003", "Negative stock", null, 1L, 1L, 100, -1))
                .as("остаток -1").isInstanceOf(DataAccessException.class);

        insertProduct("ZZ-0004", "Free sample", null, 1L, 1L, 0, 0);
        assertThat(count("products")).as("бесплатный товар без описания и без остатка допустим").isEqualTo(13);
    }
}
