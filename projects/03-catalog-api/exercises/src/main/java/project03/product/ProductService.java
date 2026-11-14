package project03.product;

import org.springframework.data.domain.Pageable;
import project03.common.PageResponse;

/**
 * МИНИ-ПРОЕКТ 3, ЭТАП 3. Бизнес-логика товаров.
 *
 * Описание этапа: projects/03-catalog-api/README.md → «Этап 3»
 * Проверка:       ./gradlew :p03-catalog-api:test --tests "*Stage3*"
 *
 * Тесты получают сервис из контейнера Spring. Зависимости, конструктор, вспомогательные
 * методы и классы (например, маппер) добавляй сам. Сигнатуры публичных методов не меняй.
 */
public class ProductService {

    // ════════════════════════════════════════════════════════════════
    // ЭТАП 3. Товар по id.
    // ════════════════════════════════════════════════════════════════
    public ProductResponse get(long id) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ЭТАП 3 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ЭТАП 3. Страница товаров по фильтру.
    // ════════════════════════════════════════════════════════════════
    public PageResponse<ProductResponse> search(ProductFilter filter, Pageable pageable) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ЭТАП 3 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ЭТАП 3. Новый товар.
    // ════════════════════════════════════════════════════════════════
    public ProductResponse create(ProductRequest request) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ЭТАП 3 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ЭТАП 3. Изменение товара.
    // ════════════════════════════════════════════════════════════════
    public ProductResponse update(long id, ProductRequest request) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ЭТАП 3 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ЭТАП 3. Удаление товара.
    // ════════════════════════════════════════════════════════════════
    public void delete(long id) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ЭТАП 3 ещё не сделан");
    }
}
