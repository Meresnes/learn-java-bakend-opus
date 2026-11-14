package project03;

import jakarta.persistence.EntityManagerFactory;
import org.flywaydb.core.Flyway;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.flyway.FlywayMigrationStrategy;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DataAccessException;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.support.TransactionTemplate;
import project03.product.Product;
import project03.product.ProductRepository;
import project03.product.ProductService;
import project03.reference.BrandRepository;
import project03.reference.CategoryRepository;

import javax.sql.DataSource;
import java.util.function.Supplier;

/**
 * Общая основа приёмочных тестов. Этот файл менять не нужно.
 *
 * Перед каждым тестом схема p03 пересоздаётся: Flyway удаляет её, применяет твои миграции,
 * затем загружаются демо-данные (shared/src/main/resources/db/demo/afterMigrate.sql).
 * Нужен запущенный PostgreSQL: docker compose up -d
 */
@SpringBootTest(
        classes = {CatalogApplication.class, CatalogTestBase.CleanMigrate.class},
        properties = {
                "spring.flyway.clean-disabled=false",
                "spring.flyway.locations=classpath:db/migration",
                "spring.jpa.properties.hibernate.generate_statistics=true"
        })
@AutoConfigureMockMvc
public abstract class CatalogTestBase {

    /** При старте тестов схема создаётся с нуля: правки в V1 не ломают запуск из-за старой истории миграций. */
    @TestConfiguration
    static class CleanMigrate {
        @Bean
        FlywayMigrationStrategy cleanMigrate() {
            return flyway -> {
                flyway.clean();
                flyway.migrate();
            };
        }
    }

    @Autowired
    protected Flyway flyway;

    @Autowired
    protected DataSource dataSource;

    @Autowired
    protected JdbcTemplate jdbc;

    @Autowired
    protected MockMvc mvc;

    @Autowired
    protected TransactionTemplate tx;

    @Autowired
    private EntityManagerFactory emf;

    // Бины, которые появляются только после того, как ты их сделаешь.
    @Autowired
    private ObjectProvider<BrandRepository> brandRepository;

    @Autowired
    private ObjectProvider<CategoryRepository> categoryRepository;

    @Autowired
    private ObjectProvider<ProductRepository> productRepository;

    @Autowired
    private ObjectProvider<ProductService> productService;

    @BeforeEach
    void recreateDatabase() {
        flyway.clean();
        flyway.migrate();
        try {
            new ResourceDatabasePopulator(new ClassPathResource("db/demo/afterMigrate.sql")).execute(dataSource);
        } catch (DataAccessException e) {
            throw new AssertionError("Демо-данные не загрузились в твою схему (этап 1). Причина: "
                    + e.getMostSpecificCause().getMessage(), e);
        }
    }

    protected BrandRepository brands() {
        return bean(brandRepository::getIfAvailable, "BrandRepository (этап 2)");
    }

    protected CategoryRepository categories() {
        return bean(categoryRepository::getIfAvailable, "CategoryRepository (этап 2)");
    }

    protected ProductRepository products() {
        return bean(productRepository::getIfAvailable, "ProductRepository (этап 2)");
    }

    @SuppressWarnings("unchecked")
    protected JpaRepository<Product, Long> productCrud() {
        Object repository = products();
        if (!(repository instanceof JpaRepository<?, ?>)) {
            throw new AssertionError("ProductRepository должен уметь стандартные операции CRUD (этап 2)");
        }
        return (JpaRepository<Product, Long>) repository;
    }

    protected ProductService service() {
        return bean(productService::getIfAvailable, "ProductService (этап 3)");
    }

    protected Statistics statistics() {
        return emf.unwrap(SessionFactory.class).getStatistics();
    }

    protected int count(String table) {
        Integer count = jdbc.queryForObject("SELECT count(*) FROM " + table, Integer.class);
        return count == null ? 0 : count;
    }

    /** Выполняет код в транзакции: внутри можно обращаться к ленивым связям. */
    protected <T> T inTransaction(Supplier<T> action) {
        return tx.execute(status -> action.get());
    }

    private static <T> T bean(Supplier<T> lookup, String description) {
        T bean = lookup.get();
        if (bean == null) {
            throw new AssertionError("В контейнере нет бина " + description);
        }
        return bean;
    }
}
