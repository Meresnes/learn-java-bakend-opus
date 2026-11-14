package project03;

import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import project03.exchange.CatalogXml;
import project03.exchange.ProductXml;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Приёмочные тесты этапа 6. Этот файл менять не нужно. */
@DisplayName("Этап 6 · Обмен каталогом в XML")
class Stage6ExchangeTest extends CatalogTestBase {

    private final XmlMapper xml = new XmlMapper();

    private String export() throws Exception {
        return mvc.perform(get("/api/catalog/export").accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andReturn().getResponse().getContentAsString();
    }

    private org.springframework.test.web.servlet.ResultActions importXml(String body) throws Exception {
        return mvc.perform(post("/api/catalog/import").contentType(MediaType.APPLICATION_XML).content(body));
    }

    private Long price(String sku) {
        return jdbc.queryForObject("SELECT price_cents FROM products WHERE sku = ?", Long.class, sku);
    }

    @Test
    @DisplayName("6.1 · GET /api/catalog/export — все товары по артикулу, ссылки бизнес-ключами, без id")
    void export_() throws Exception {
        String body = export();
        CatalogXml catalog = xml.readValue(body, CatalogXml.class);

        assertThat(catalog.getProducts()).hasSize(12);
        assertThat(catalog.getProducts()).extracting(ProductXml::getSku)
                .as("товары по артикулу").startsWith("AU-1001", "AU-2001", "AU-3001", "AU-3002", "LT-1001");
        assertThat(catalog.getProducts().get(0)).isEqualTo(
                new ProductXml("AU-1001", "Acme Buds", "Wireless earbuds", "Acme", "AUDIO", 990_000L, 30));
        assertThat(body).as("у AU-2001 нет описания — элемента description нет совсем")
                .doesNotContain("<description/>").doesNotContain("<description></description>");
        assertThat(body).as("в файле обмена нет идентификаторов базы").doesNotContain("<id>").doesNotContain("Id>");
    }

    @Test
    @DisplayName("6.2 · загрузка только что выгруженного файла ничего не меняет")
    void roundTrip() throws Exception {
        importXml(export())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.created").value(0))
                .andExpect(jsonPath("$.updated").value(0));
        assertThat(count("products")).isEqualTo(12);
    }

    @Test
    @DisplayName("6.3 · POST /api/catalog/import — новые товары добавляются, изменённые обновляются по артикулу")
    void upsert() throws Exception {
        importXml("""
                <catalog>
                  <product sku="AU-4001">
                    <name>Acme Buds Pro</name>
                    <brand>Acme</brand>
                    <category>AUDIO</category>
                    <priceCents>1490000</priceCents>
                    <stock>10</stock>
                  </product>
                  <product sku="PH-2001">
                    <name>Globex One</name>
                    <description>Flagship phone</description>
                    <brand>Globex</brand>
                    <category>PHONES</category>
                    <priceCents>4990000</priceCents>
                    <stock>7</stock>
                  </product>
                  <product sku="LT-1001">
                    <name>Acme Book 14</name>
                    <description>14-inch laptop</description>
                    <brand>Acme</brand>
                    <category>LAPTOPS</category>
                    <priceCents>8990000</priceCents>
                    <stock>5</stock>
                  </product>
                </catalog>
                """)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.created").value(1))
                .andExpect(jsonPath("$.updated").value(1));

        assertThat(count("products")).isEqualTo(13);
        assertThat(price("PH-2001")).as("цена PH-2001 изменена").isEqualTo(4_990_000L);
        assertThat(jdbc.queryForObject(
                "SELECT b.name FROM products p JOIN brands b ON b.id = p.brand_id WHERE p.sku = 'AU-4001'", String.class))
                .isEqualTo("Acme");
    }

    @Test
    @DisplayName("6.4 · есть ошибочные записи — 422 со списком ошибок, база не меняется совсем")
    void rejected() throws Exception {
        importXml("""
                <catalog>
                  <product sku="AU-4001">
                    <name>Acme Buds Pro</name><brand>Acme</brand><category>AUDIO</category>
                    <priceCents>1490000</priceCents><stock>10</stock>
                  </product>
                  <product sku="PH-2001">
                    <name>Globex One</name><brand>Globex</brand><category>PHONES</category>
                    <priceCents>1</priceCents><stock>7</stock>
                  </product>
                  <product sku="x1">
                    <name>Bad SKU</name><brand>Acme</brand><category>AUDIO</category>
                    <priceCents>100</priceCents><stock>1</stock>
                  </product>
                  <product sku="AU-4002">
                    <name>Unknown brand</name><brand>Nope</brand><category>AUDIO</category>
                    <priceCents>100</priceCents><stock>1</stock>
                  </product>
                  <product sku="AU-4001">
                    <name>Twice</name><brand>Acme</brand><category>AUDIO</category>
                    <priceCents>100</priceCents><stock>1</stock>
                  </product>
                  <product sku="AU-4003">
                    <name>No price</name><brand>Acme</brand><category>TV</category>
                    <stock>1</stock>
                  </product>
                </catalog>
                """)
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors.length()").value(4))
                .andExpect(jsonPath("$.errors[0]").value(containsString("x1")))
                .andExpect(jsonPath("$.errors[1]").value(containsString("AU-4002")))
                .andExpect(jsonPath("$.errors[2]").value(containsString("AU-4001")))
                .andExpect(jsonPath("$.errors[3]").value(containsString("AU-4003")));

        assertThat(count("products")).as("правильные записи файла тоже не загружены").isEqualTo(12);
        assertThat(price("PH-2001")).isEqualTo(5_490_000L);
    }

    @Test
    @DisplayName("6.5 · испорченный XML — 400, база не меняется")
    void brokenXml() throws Exception {
        importXml("<catalog><product sku=\"AU-4001\"><name>Broken</catalog>")
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
        assertThat(count("products")).isEqualTo(12);
    }
}
