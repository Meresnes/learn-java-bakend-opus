package course.ch04;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Проверки урока 5. Этот файл менять не нужно. */
@DisplayName("Урок 5")
class ExchangeTest {

    @Test
    @DisplayName("Шаг 1 · readVersion достаёт meta.version или возвращает unknown")
    void step01_readVersion() {
        assertThat(Exchange.readVersion("{\"meta\":{\"version\":\"2.1\",\"source\":\"mdm\"},\"items\":[1,2]}"))
                .isEqualTo("2.1");
        assertThat(Exchange.readVersion("{\"meta\":{\"version\":3}}")).as("версия числом тоже подходит").isEqualTo("3");
        assertThat(Exchange.readVersion("{\"items\":[]}")).as("блока meta нет").isEqualTo("unknown");
        assertThat(Exchange.readVersion("{\"meta\":{\"source\":\"mdm\"}}")).as("в meta нет version").isEqualTo("unknown");
        assertThat(Exchange.readVersion("{\"meta\":{\"version\":null}}")).as("version равен null").isEqualTo("unknown");
    }

    @Test
    @DisplayName("Шаг 1 · readVersion: текст не является JSON — DataFormatException")
    void step01_readVersionInvalid() {
        assertThatThrownBy(() -> Exchange.readVersion("<meta version='2.1'/>"))
                .isInstanceOf(DataFormatException.class);
    }

    @Test
    @DisplayName("Шаг 2 · jsonToXml переводит страну из JSON в XML")
    void step02_jsonToXml() {
        assertThat(Exchange.jsonToXml("{\"code\":\"RU\",\"name\":\"Russia\",\"validFrom\":\"1991-12-25\"}"))
                .isEqualTo("<country code=\"RU\"><name>Russia</name><validFrom>1991-12-25</validFrom></country>");
        assertThatThrownBy(() -> Exchange.jsonToXml("{\"code\":"))
                .isInstanceOf(DataFormatException.class);
    }

    @Test
    @DisplayName("Шаг 3 · MoneySerializer записывает копейки строкой в рублях (JSON и XML)")
    void step03_moneySerializer() throws Exception {
        JsonNode json = Mappers.json().readTree(Mappers.json().writeValueAsString(new PriceTag("Dune", 3500L)));
        assertThat(json.path("priceCents").isTextual()).as("значение должно быть строкой").isTrue();
        assertThat(json.path("priceCents").asText()).isEqualTo("35.00");
        assertThat(Mappers.json().writeValueAsString(new PriceTag("Pen", 5L))).contains("\"0.05\"");
        assertThat(Mappers.xml().writeValueAsString(new PriceTag("Dune", 3500L)))
                .as("тот же сериализатор работает и для XML")
                .contains("<priceCents>35.00</priceCents>");
    }

    @Test
    @DisplayName("Шаг 4 · MoneyDeserializer читает рубли строкой в копейки и отвергает неправильные суммы")
    void step04_moneyDeserializer() throws Exception {
        assertThat(Mappers.json().readValue("{\"title\":\"Dune\",\"priceCents\":\"35.00\"}", PriceTag.class))
                .isEqualTo(new PriceTag("Dune", 3500L));
        assertThat(Mappers.json().readValue("{\"priceCents\":\"0.05\"}", PriceTag.class).priceCents()).isEqualTo(5L);
        assertThat(Mappers.json().readValue("{\"priceCents\":\"12\"}", PriceTag.class).priceCents())
                .as("сумма без копеек").isEqualTo(1200L);
        assertThat(Mappers.xml().readValue("<PriceTag><priceCents>35.00</priceCents></PriceTag>", PriceTag.class).priceCents())
                .as("и из XML тоже").isEqualTo(3500L);

        assertThatThrownBy(() -> Mappers.json().readValue("{\"priceCents\":\"дорого\"}", PriceTag.class))
                .as("не число").isInstanceOf(JsonProcessingException.class);
        assertThatThrownBy(() -> Mappers.json().readValue("{\"priceCents\":\"1.999\"}", PriceTag.class))
                .as("долей копейки не бывает").isInstanceOf(JsonProcessingException.class);
    }

    private static final String DICTIONARY = """
            <dictionary name="countries">
              <items>
                <country code="RU"><name>Russia</name><validFrom>1991-12-25</validFrom></country>
                <country code="de"><name>Germany</name></country>
                <country code="FR"><name>  </name></country>
                <country code="RU"><name>Russian Federation</name></country>
                <country code="KZ"><name>Kazakhstan</name><validFrom>1991-12-16</validFrom></country>
              </items>
            </dictionary>
            """;

    @Test
    @DisplayName("Шаг 5 ★ · importDictionary принимает правильные записи")
    void step05_importAccepted() {
        ImportResult result = Exchange.importDictionary(DICTIONARY);
        assertThat(result.accepted()).containsExactly(
                new Country("RU", "Russia", LocalDate.of(1991, 12, 25)),
                new Country("KZ", "Kazakhstan", LocalDate.of(1991, 12, 16)));
    }

    @Test
    @DisplayName("Шаг 5 ★ · importDictionary сообщает о каждой отклонённой записи")
    void step05_importErrors() {
        ImportResult result = Exchange.importDictionary(DICTIONARY);
        assertThat(result.errors()).as("отклонены три записи: de, FR и повторная RU").hasSize(3);
        assertThat(result.errors().get(0)).as("код из двух заглавных букв").contains("de");
        assertThat(result.errors().get(1)).as("пустое название").contains("FR");
        assertThat(result.errors().get(2)).as("повтор кода").contains("RU");
    }

    @Test
    @DisplayName("Шаг 5 ★ · importDictionary: пустой справочник и испорченный файл")
    void step05_importEdgeCases() {
        ImportResult empty = Exchange.importDictionary("<dictionary name=\"countries\"><items/></dictionary>");
        assertThat(empty.accepted()).isEmpty();
        assertThat(empty.errors()).isEmpty();
        assertThatThrownBy(() -> Exchange.importDictionary("<dictionary><items><country></items>"))
                .isInstanceOf(DataFormatException.class);
    }
}
