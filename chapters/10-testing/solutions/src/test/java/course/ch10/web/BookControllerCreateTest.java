package course.ch10.web;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Урок 3, шаг 2. POST: код ответа, заголовок, проверка тела запроса. */
@WebMvcTest(BookController.class)
class BookControllerCreateTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private BookService service;

    @Test
    void createsBook() throws Exception {
        CreateBookRequest request = new CreateBookRequest("Dune", "Frank Herbert");
        when(service.create(request)).thenReturn(new BookDto(5, "Dune", "Frank Herbert"));

        mvc.perform(post("/api/books").contentType(MediaType.APPLICATION_JSON).content("""
                        {"title": "Dune", "author": "Frank Herbert"}
                        """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/books/5"))
                .andExpect(jsonPath("$.id").value(5));

        verify(service).create(request);
    }

    @Test
    void blankTitleIsRejectedWithoutCallingService() throws Exception {
        mvc.perform(post("/api/books").contentType(MediaType.APPLICATION_JSON).content("""
                        {"title": " ", "author": "Frank Herbert"}
                        """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }
}
