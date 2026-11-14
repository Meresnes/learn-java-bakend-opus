package course.ch04;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Проверки урока 1. Этот файл менять не нужно. */
@DisplayName("Урок 1")
class JsonBasicsTest {

    private static final Book CLEAN_CODE = new Book("b1", "Clean Code", "Robert Martin", 2008, 3500);
    private static final String CLEAN_CODE_JSON =
            "{\"id\":\"b1\",\"title\":\"Clean Code\",\"author\":\"Robert Martin\",\"year\":2008,\"priceCents\":3500}";

    @Test
    @DisplayName("Шаг 1 · toJson превращает книгу в JSON со всеми полями")
    void step01_toJson() throws Exception {
        JsonNode actual = Mappers.json().readTree(JsonBasics.toJson(CLEAN_CODE));
        assertThat(actual).as("сравнение по содержимому: порядок полей и пробелы не важны")
                .isEqualTo(Mappers.json().readTree(CLEAN_CODE_JSON));
    }

    @Test
    @DisplayName("Шаг 2 · fromJson превращает JSON в книгу")
    void step02_fromJson() throws Exception {
        assertThat(JsonBasics.fromJson(CLEAN_CODE_JSON)).isEqualTo(CLEAN_CODE);
        assertThat(JsonBasics.fromJson("{ \"title\": \"Dune\", \"year\": 1965 }"))
                .as("полей, которых нет в JSON, в объекте тоже нет: null и 0")
                .isEqualTo(new Book(null, "Dune", null, 1965, 0));
    }

    @Test
    @DisplayName("Шаг 3 · readBooks читает массив в список именно книг")
    void step03_readBooks() throws Exception {
        List<Book> books = JsonBasics.readBooks("[" + CLEAN_CODE_JSON + ",{\"id\":\"b3\",\"title\":\"Dune\"}]");
        assertThat(books).hasSize(2);
        assertThat(books.get(0))
                .as("элементы должны быть объектами Book, а не словарями")
                .isInstanceOf(Book.class)
                .isEqualTo(CLEAN_CODE);
        assertThat(JsonBasics.readBooks("[]")).isEmpty();
    }

    @Test
    @DisplayName("Шаг 4 · createMapper пишет и читает даты строкой ГГГГ-ММ-ДД")
    void step04_mapperDates() throws Exception {
        ObjectMapper mapper = JsonBasics.createMapper();
        LoanDto loan = new LoanDto("b1", "ann", LocalDate.of(2026, 1, 5));
        String json = mapper.writeValueAsString(loan);
        assertThat(mapper.readTree(json).path("borrowedOn").asText())
                .as("дата должна быть строкой, а не массивом [2026,1,5]")
                .isEqualTo("2026-01-05");
        assertThat(mapper.readValue(json, LoanDto.class)).isEqualTo(loan);
    }

    @Test
    @DisplayName("Шаг 4 · createMapper не падает на незнакомых полях")
    void step04_mapperUnknownFields() throws Exception {
        ObjectMapper mapper = JsonBasics.createMapper();
        Book book = mapper.readValue("{\"id\":\"b1\",\"title\":\"Clean Code\",\"isbn\":\"978-0132350884\"}", Book.class);
        assertThat(book.title()).as("поля isbn в классе Book нет, оно пропускается").isEqualTo("Clean Code");
    }

    @Test
    @DisplayName("Шаг 5 · parseBook читает книгу, а ошибки оборачивает в DataFormatException")
    void step05_parseBook() {
        assertThat(JsonBasics.parseBook(CLEAN_CODE_JSON)).isEqualTo(CLEAN_CODE);
        assertThatThrownBy(() -> JsonBasics.parseBook("{ это не JSON"))
                .isInstanceOf(DataFormatException.class)
                .as("исходная ошибка Jackson должна сохраниться как причина")
                .hasCauseInstanceOf(JsonProcessingException.class);
        assertThatThrownBy(() -> JsonBasics.parseBook("{\"year\":\"давно\"}"))
                .as("год должен быть числом")
                .isInstanceOf(DataFormatException.class);
    }
}
