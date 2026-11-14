package project03;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import jakarta.persistence.Entity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RestController;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.endsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Приёмочные тесты этапа 4. Этот файл менять не нужно. */
@DisplayName("Этап 4 · REST API")
class Stage4ControllerTest extends CatalogTestBase {

    private static final String BUDS_PRO = """
            {"sku": "AU-4001", "name": "Acme Buds Pro", "brandId": 1, "categoryId": 3,
             "priceCents": 1490000, "stock": 10}
            """;

    @Test
    @DisplayName("4.1 · GET /api/products/{id} — товар")
    void getOne() throws Exception {
        mvc.perform(get("/api/products/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.sku").value("PH-2001"))
                .andExpect(jsonPath("$.name").value("Globex One"))
                .andExpect(jsonPath("$.description").value("Flagship phone"))
                .andExpect(jsonPath("$.brandId").value(2))
                .andExpect(jsonPath("$.brandName").value("Globex"))
                .andExpect(jsonPath("$.categoryId").value(2))
                .andExpect(jsonPath("$.categoryCode").value("PHONES"))
                .andExpect(jsonPath("$.priceCents").value(5490000))
                .andExpect(jsonPath("$.stock").value(7));
    }

    @Test
    @DisplayName("4.2 · GET /api/products — страница; по умолчанию 20 записей по названию; page и size из запроса")
    void list() throws Exception {
        mvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items.length()").value(12))
                .andExpect(jsonPath("$.items[0].name").value("Acme Book 14"))
                .andExpect(jsonPath("$.items[11].name").value("Initech Work 15"))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.totalElements").value(12))
                .andExpect(jsonPath("$.totalPages").value(1));
        mvc.perform(get("/api/products").param("page", "1").param("size", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[*].name").value(contains(
                        "Globex One", "Globex One Mini", "Globex Sound Bar", "Initech Call", "Initech Headset")))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(5))
                .andExpect(jsonPath("$.totalPages").value(3));
    }

    @Test
    @DisplayName("4.3 · GET /api/products?q=&category=&sort= — фильтр и сортировка")
    void filterAndSort() throws Exception {
        mvc.perform(get("/api/products").param("q", "globex").param("category", "PHONES")
                        .param("sort", "priceCents,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[*].name").value(contains("Globex One", "Globex One Mini")))
                .andExpect(jsonPath("$.totalElements").value(2));
        mvc.perform(get("/api/products").param("category", "AUDIO").param("sort", "priceCents"))
                .andExpect(jsonPath("$.items[*].sku").value(contains("AU-3001", "AU-1001", "AU-3002", "AU-2001")));
    }

    @Test
    @DisplayName("4.4 · POST /api/products — 201, адрес нового товара в Location, товар в теле")
    void create() throws Exception {
        mvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content(BUDS_PRO))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/products/13")))
                .andExpect(jsonPath("$.id").value(13))
                .andExpect(jsonPath("$.brandName").value("Acme"))
                .andExpect(jsonPath("$.categoryCode").value("AUDIO"));
        assertThat(count("products")).isEqualTo(13);
    }

    @Test
    @DisplayName("4.5 · PUT /api/products/{id} — изменённый товар")
    void update() throws Exception {
        mvc.perform(put("/api/products/1").contentType(MediaType.APPLICATION_JSON).content("""
                        {"sku": "LT-1001", "name": "Acme Book 14 (2026)", "description": "Updated",
                         "brandId": 1, "categoryId": 1, "priceCents": 9490000, "stock": 3}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Acme Book 14 (2026)"))
                .andExpect(jsonPath("$.priceCents").value(9490000));
        assertThat(jdbc.queryForObject("SELECT stock FROM products WHERE id = 1", Integer.class)).isEqualTo(3);
    }

    @Test
    @DisplayName("4.6 · DELETE /api/products/{id} — 204 без тела")
    void deleteOne() throws Exception {
        mvc.perform(delete("/api/products/3"))
                .andExpect(status().isNoContent());
        assertThat(count("products")).isEqualTo(11);
    }

    @Test
    @DisplayName("4.7 · GET /api/brands и /api/categories — справочники по названию")
    void references() throws Exception {
        mvc.perform(get("/api/brands"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name").value(contains("Acme", "Globex", "Initech")))
                .andExpect(jsonPath("$[1].id").value(2));
        mvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name").value(contains("Audio", "Laptops", "Phones")))
                .andExpect(jsonPath("$[0].code").value("AUDIO"))
                .andExpect(jsonPath("$[0].id").value(3));
    }

    @Test
    @DisplayName("4.8 · контроллеры не обращаются к репозиториям и не работают с сущностями")
    void architecture() {
        JavaClasses classes = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("project03");

        assertThat(classes.stream().filter(c -> c.isAnnotatedWith(RestController.class)).count())
                .as("контроллеры товаров и справочников ещё не написаны").isGreaterThanOrEqualTo(2);

        noClasses().that().areAnnotatedWith(RestController.class)
                .should().dependOnClassesThat().haveSimpleNameEndingWith("Repository")
                .as("контроллеры не обращаются к репозиториям: работу с данными делает сервис")
                .check(classes);
        noClasses().that().areAnnotatedWith(RestController.class)
                .should().dependOnClassesThat().areAnnotatedWith(Entity.class)
                .as("контроллеры принимают и отдают DTO, а не сущности")
                .check(classes);
    }
}
