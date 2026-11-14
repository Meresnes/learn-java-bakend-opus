package project03;

import org.hibernate.Hibernate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import project03.product.Product;
import project03.reference.Brand;
import project03.reference.Category;

import static org.assertj.core.api.Assertions.assertThat;

/** Приёмочные тесты этапа 2. Этот файл менять не нужно. */
@DisplayName("Этап 2 · Сущности и репозитории")
class Stage2EntitiesTest extends CatalogTestBase {

    @Test
    @DisplayName("2.1 · бренд ищется по названию, категория — по коду")
    void references() {
        Brand globex = brands().findByName("Globex").orElseThrow();
        assertThat(globex.getId()).isEqualTo(2L);
        assertThat(brands().findByName("globex")).as("название сравнивается точно").isEmpty();

        Category audio = categories().findByCode("AUDIO").orElseThrow();
        assertThat(audio.getId()).isEqualTo(3L);
        assertThat(audio.getName()).isEqualTo("Audio");
        assertThat(categories().findByCode("TV")).isEmpty();
    }

    @Test
    @DisplayName("2.2 · товар ищется по артикулу вместе со связями")
    void productBySku() {
        inTransaction(() -> {
            Product phone = products().findBySku("PH-2001").orElseThrow();
            assertThat(phone.getId()).isEqualTo(5L);
            assertThat(phone.getName()).isEqualTo("Globex One");
            assertThat(phone.getDescription()).isEqualTo("Flagship phone");
            assertThat(phone.getPriceCents()).isEqualTo(5_490_000L);
            assertThat(phone.getStock()).isEqualTo(7);
            assertThat(phone.getBrand().getName()).isEqualTo("Globex");
            assertThat(phone.getCategory().getCode()).isEqualTo("PHONES");

            assertThat(products().findBySku("LT-2001").orElseThrow().getDescription()).isNull();
            assertThat(products().findBySku("XX-0000")).isEmpty();
            return null;
        });
    }

    @Test
    @DisplayName("2.3 · бренд и категория товара загружаются лениво")
    void lazyReferences() {
        Product laptop = products().findBySku("LT-1001").orElseThrow();
        assertThat(Hibernate.isInitialized(laptop.getBrand()))
                .as("бренд не должен загружаться вместе с каждым товаром").isFalse();
        assertThat(Hibernate.isInitialized(laptop.getCategory()))
                .as("категория не должна загружаться вместе с каждым товаром").isFalse();
    }

    @Test
    @DisplayName("2.4 · новый товар сохраняется, id выдаёт база; проверка занятости артикула")
    void saveProduct() {
        Brand acme = brands().findByName("Acme").orElseThrow();
        Category audio = categories().findByCode("AUDIO").orElseThrow();

        Product saved = productCrud().save(new Product("AU-4001", "Acme Buds Pro", null, acme, audio, 1_490_000L, 10));

        assertThat(saved.getId()).isEqualTo(13L);
        assertThat(count("products")).isEqualTo(13);
        assertThat(jdbc.queryForObject("SELECT brand_id FROM products WHERE sku = 'AU-4001'", Long.class)).isEqualTo(1L);
        assertThat(products().existsBySku("AU-4001")).isTrue();
        assertThat(products().existsBySku("AU-4002")).isFalse();
    }
}
