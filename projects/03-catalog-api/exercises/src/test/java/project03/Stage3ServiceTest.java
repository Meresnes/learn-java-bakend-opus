package project03;

import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import project03.common.BadRequestException;
import project03.common.ConflictException;
import project03.common.NotFoundException;
import project03.common.PageResponse;
import project03.product.ProductFilter;
import project03.product.ProductRequest;
import project03.product.ProductResponse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Приёмочные тесты этапа 3. Этот файл менять не нужно. */
@DisplayName("Этап 3 · Сервис товаров")
class Stage3ServiceTest extends CatalogTestBase {

    private static final ProductResponse GLOBEX_ONE =
            new ProductResponse(5, "PH-2001", "Globex One", "Flagship phone", 2, "Globex", 2, "PHONES", 5_490_000, 7);

    private static ProductRequest budsPro(long brandId, long categoryId) {
        return new ProductRequest("AU-4001", "Acme Buds Pro", null, brandId, categoryId, 1_490_000L, 10);
    }

    private static PageRequest page(int number, int size) {
        return PageRequest.of(number, size);
    }

    private static java.util.List<String> names(PageResponse<ProductResponse> page) {
        return page.items().stream().map(ProductResponse::name).toList();
    }

    @Test
    @DisplayName("3.1 · товар по id; нет такого — NotFoundException")
    void get() {
        assertThat(service().get(5)).isEqualTo(GLOBEX_ONE);
        assertThat(service().get(3).description()).isNull();
        assertThatThrownBy(() -> service().get(99))
                .isInstanceOf(NotFoundException.class).hasMessageContaining("99");
    }

    @Test
    @DisplayName("3.2 · создание: id от базы; занятый артикул — ConflictException; неизвестный бренд или категория — BadRequestException")
    void create() {
        ProductResponse created = service().create(budsPro(1, 3));
        assertThat(created).isEqualTo(
                new ProductResponse(13, "AU-4001", "Acme Buds Pro", null, 1, "Acme", 3, "AUDIO", 1_490_000, 10));
        assertThat(count("products")).isEqualTo(13);

        assertThatThrownBy(() -> service().create(
                new ProductRequest("AU-1001", "Copy", null, 1L, 3L, 100L, 1)))
                .as("артикул AU-1001 уже занят").isInstanceOf(ConflictException.class).hasMessageContaining("AU-1001");
        assertThatThrownBy(() -> service().create(
                new ProductRequest("AU-4002", "X", null, 99L, 3L, 100L, 1)))
                .as("бренда 99 нет").isInstanceOf(BadRequestException.class).hasMessageContaining("99");
        assertThatThrownBy(() -> service().create(
                new ProductRequest("AU-4003", "X", null, 1L, 77L, 100L, 1)))
                .as("категории 77 нет").isInstanceOf(BadRequestException.class).hasMessageContaining("77");
        assertThat(count("products")).as("ошибочные товары не сохраняются").isEqualTo(13);
    }

    @Test
    @DisplayName("3.3 · изменение всех полей; артикул другого товара — ConflictException; свой артикул можно оставить")
    void update() {
        ProductResponse updated = service().update(5,
                new ProductRequest("PH-2009", "Globex One (2026)", null, 3L, 2L, 4_990_000L, 9));
        assertThat(updated).isEqualTo(
                new ProductResponse(5, "PH-2009", "Globex One (2026)", null, 3, "Initech", 2, "PHONES", 4_990_000, 9));
        assertThat(service().get(5)).as("изменения сохранены в базе").isEqualTo(updated);

        assertThatThrownBy(() -> service().update(5,
                new ProductRequest("PH-1001", "X", null, 1L, 2L, 100L, 1)))
                .as("PH-1001 принадлежит другому товару").isInstanceOf(ConflictException.class);
        assertThat(service().update(5,
                new ProductRequest("PH-2009", "Same SKU", null, 3L, 2L, 100L, 1)).name()).isEqualTo("Same SKU");
        assertThatThrownBy(() -> service().update(99,
                new ProductRequest("PH-9999", "X", null, 1L, 2L, 100L, 1)))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    @DisplayName("3.4 · удаление; нет такого — NotFoundException")
    void delete() {
        service().delete(3);
        assertThat(count("products")).isEqualTo(11);
        assertThatThrownBy(() -> service().get(3)).isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> service().delete(3)).isInstanceOf(NotFoundException.class);
    }

    @Test
    @DisplayName("3.5 · постраничный список, без сортировки — по названию")
    void pages() {
        PageResponse<ProductResponse> first = service().search(ProductFilter.none(), page(0, 5));
        assertThat(names(first)).containsExactly(
                "Acme Book 14", "Acme Book 16 Pro", "Acme Buds", "Acme Phone S", "Globex Air 13");
        assertThat(first.page()).isZero();
        assertThat(first.size()).isEqualTo(5);
        assertThat(first.totalElements()).isEqualTo(12);
        assertThat(first.totalPages()).isEqualTo(3);

        PageResponse<ProductResponse> last = service().search(ProductFilter.none(), page(2, 5));
        assertThat(names(last)).containsExactly("Initech Headset Pro", "Initech Work 15");
        assertThat(last.page()).isEqualTo(2);
    }

    @Test
    @DisplayName("3.6 · фильтр: часть названия без учёта регистра и код категории; пустые условия не применяются")
    void filter() {
        assertThat(names(service().search(new ProductFilter("GLOBEX one", null), page(0, 20))))
                .containsExactly("Globex One", "Globex One Mini");
        assertThat(service().search(new ProductFilter(null, "AUDIO"), page(0, 20)).totalElements()).isEqualTo(4);
        assertThat(names(service().search(new ProductFilter("acme", "PHONES"), page(0, 20))))
                .containsExactly("Acme Phone S");
        PageResponse<ProductResponse> nothing = service().search(new ProductFilter("zzz", null), page(0, 20));
        assertThat(nothing.items()).isEmpty();
        assertThat(nothing.totalElements()).isZero();
        assertThat(service().search(new ProductFilter("", " "), page(0, 20)).totalElements())
                .as("пустые строки — то же, что отсутствие условия").isEqualTo(12);
    }

    @Test
    @DisplayName("3.7 · сортировка по разрешённым полям; по остальным — BadRequestException")
    void sorting() {
        assertThat(names(service().search(ProductFilter.none(), PageRequest.of(0, 3, Sort.by(Sort.Direction.DESC, "priceCents")))))
                .containsExactly("Acme Book 16 Pro", "Acme Book 14", "Globex Air 13");
        assertThat(names(service().search(new ProductFilter(null, "PHONES"), PageRequest.of(0, 2, Sort.by("sku")))))
                .containsExactly("Acme Phone S", "Globex One");

        assertThatThrownBy(() -> service().search(ProductFilter.none(), PageRequest.of(0, 5, Sort.by("password"))))
                .isInstanceOf(BadRequestException.class).hasMessageContaining("password");
        assertThatThrownBy(() -> service().search(ProductFilter.none(), PageRequest.of(0, 5, Sort.by("brand.id"))))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    @DisplayName("3.8 · страница списка загружается не более чем двумя SQL-запросами (нет N+1)")
    void noNPlusOne() {
        Statistics statistics = statistics();
        statistics.clear();

        PageResponse<ProductResponse> page = service().search(ProductFilter.none(), page(0, 8));

        assertThat(page.items()).extracting(ProductResponse::brandName).contains("Acme", "Globex");
        assertThat(statistics.getPrepareStatementCount())
                .as("страница товаров и подсчёт общего числа — два запроса; бренды и категории не должны "
                        + "загружаться отдельным запросом на каждый товар")
                .isLessThanOrEqualTo(2);
    }
}
