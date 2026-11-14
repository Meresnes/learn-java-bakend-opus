package hub;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Приёмочные тесты этапа 6. Этот файл менять не нужно. */
@DisplayName("Этап 6 · Каталог в XML")
class Stage6CatalogXmlTest extends HubTestBase {

    private String admin;
    private long dune;

    @BeforeEach
    void data() throws Exception {
        long herbert = insertAuthor("Frank Herbert");
        long martin = insertAuthor("Robert Martin");
        long fowler = insertAuthor("Martin Fowler");
        dune = insertBook("9780441013593", "Dune", 1965, 2, herbert);
        insertBook("9780132350884", "Clean Code", 2008, 1, martin);
        insertBook("9780201633610", "Design Patterns", 1994, 1, martin, fowler);
        admin = admin();
    }

    private String export() throws Exception {
        return mvc.perform(as(admin, get("/api/catalog/export")).accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andReturn().getResponse().getContentAsString();
    }

    private ResultActions importXml(String xml) throws Exception {
        return mvc.perform(as(admin, post("/api/catalog/import")).contentType(MediaType.APPLICATION_XML).content(xml));
    }

    private static String oneLine(String xml) {
        return xml.replaceAll(">\\s+<", "><").strip();
    }

    @Test
    @DisplayName("6.1 · выгрузка: книги по ISBN, авторы по имени, без id из базы")
    void exportCatalog() throws Exception {
        String xml = oneLine(export());
        assertThat(xml).contains("<catalog>");
        assertThat(xml).contains("<book isbn=\"9780201633610\"><title>Design Patterns</title><publishedYear>1994</publishedYear>"
                + "<totalCopies>1</totalCopies><authors><author>Martin Fowler</author><author>Robert Martin</author></authors></book>");
        assertThat(xml.indexOf("9780132350884")).isLessThan(xml.indexOf("9780201633610"));
        assertThat(xml.indexOf("9780201633610")).isLessThan(xml.indexOf("9780441013593"));
        assertThat(xml).doesNotContain("<id>").doesNotContain("Id>");
    }

    @Test
    @DisplayName("6.2 · загрузка только что выгруженного каталога ничего не меняет")
    void roundTrip() throws Exception {
        importXml(export())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.booksCreated").value(0))
                .andExpect(jsonPath("$.booksUpdated").value(0))
                .andExpect(jsonPath("$.authorsCreated").value(0));
    }

    @Test
    @DisplayName("6.3 · загрузка: новые книги и авторы добавляются, изменённые книги обновляются по ISBN")
    void upsert() throws Exception {
        importXml("""
                <catalog>
                  <book isbn="9780441013593">
                    <title>Dune</title><publishedYear>1965</publishedYear><totalCopies>5</totalCopies>
                    <authors><author>Frank Herbert</author></authors>
                  </book>
                  <book isbn="9781449373320">
                    <title>Designing Data-Intensive Applications</title><publishedYear>2017</publishedYear><totalCopies>2</totalCopies>
                    <authors><author>Martin Kleppmann</author></authors>
                  </book>
                </catalog>
                """)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.booksCreated").value(1))
                .andExpect(jsonPath("$.booksUpdated").value(1))
                .andExpect(jsonPath("$.authorsCreated").value(1));
        assertThat(jdbc.queryForObject("SELECT total_copies FROM books WHERE id = ?", Integer.class, dune)).isEqualTo(5);
        assertThat(count("books")).isEqualTo(4);
        assertThat(jdbc.queryForObject("""
                SELECT a.name FROM books b JOIN book_authors ba ON ba.book_id = b.id JOIN authors a ON a.id = ba.author_id
                WHERE b.isbn = '9781449373320'""", String.class)).isEqualTo("Martin Kleppmann");
    }

    @Test
    @DisplayName("6.4 · ошибки в записях — 422 со списком, база не меняется; испорченный XML — 400; читатель — 403")
    void rejected() throws Exception {
        importXml("""
                <catalog>
                  <book isbn="9781449373320">
                    <title>Valid Book</title><publishedYear>2017</publishedYear><totalCopies>2</totalCopies>
                    <authors><author>Martin Kleppmann</author></authors>
                  </book>
                  <book isbn="12345">
                    <title>Bad ISBN</title><publishedYear>2000</publishedYear><totalCopies>1</totalCopies>
                    <authors><author>Someone</author></authors>
                  </book>
                  <book isbn="9780000000001">
                    <title>No authors</title><publishedYear>2000</publishedYear><totalCopies>1</totalCopies>
                  </book>
                  <book isbn="9780441013593">
                    <title>Dune</title><publishedYear>1965</publishedYear><totalCopies>-1</totalCopies>
                    <authors><author>Frank Herbert</author></authors>
                  </book>
                </catalog>
                """)
                .andExpect(status().isUnprocessableEntity())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors.length()").value(3))
                .andExpect(jsonPath("$.errors[0]").value(containsString("12345")))
                .andExpect(jsonPath("$.errors[1]").value(containsString("9780000000001")))
                .andExpect(jsonPath("$.errors[2]").value(containsString("9780441013593")));
        assertThat(count("books")).isEqualTo(3);
        assertThat(count("authors")).isEqualTo(3);

        importXml("<catalog><book isbn=\"9781449373320\"><title>Broken</catalog>")
                .andExpect(status().isBadRequest());
        mvc.perform(as(reader("ann"), get("/api/catalog/export")))
                .andExpect(status().isForbidden());
    }
}
