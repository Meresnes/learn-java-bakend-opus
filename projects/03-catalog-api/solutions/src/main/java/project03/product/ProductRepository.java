package project03.product;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/** Репозиторий товаров. */
public interface ProductRepository extends JpaRepository<Product, Long> {

    /** Товар с таким артикулом. */
    Optional<Product> findBySku(String sku);

    /** Есть ли товар с таким артикулом. */
    boolean existsBySku(String sku);

    /** Товар по id сразу с брендом и категорией. */
    @EntityGraph(attributePaths = {"brand", "category"})
    Optional<Product> findWithRefsById(long id);

    /**
     * Поиск страницы товаров. Пустой фильтр задаётся так: pattern = "%", category = null.
     * Бренд и категория загружаются тем же запросом (без N+1).
     */
    @EntityGraph(attributePaths = {"brand", "category"})
    @Query("""
            select p from Product p
            where lower(p.name) like :pattern
              and (:category is null or p.category.code = :category)
            """)
    Page<Product> search(@Param("pattern") String pattern, @Param("category") String category, Pageable pageable);

    /** Все товары с брендом и категорией, по артикулу (выгрузка каталога). */
    @EntityGraph(attributePaths = {"brand", "category"})
    List<Product> findAllByOrderBySku();

    /** Товары с указанными артикулами (загрузка каталога). */
    List<Product> findBySkuIn(List<String> skus);
}
