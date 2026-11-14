package course.ch08;

import course.ch08.library.Author;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Проверки урока 1. Этот файл менять не нужно. Нужна запущенная база: docker compose up -d */
@DisplayName("Урок 1")
class EntitiesTest extends JpaTestBase {

    @Test
    @DisplayName("Шаг 1 · Author — сущность, связанная с таблицей authors")
    void step01_entity() {
        Author author = em.find(Author.class, 1L);
        assertThat(author.getName()).isEqualTo("Robert Martin");
        assertThat(author.getCountry()).isEqualTo("USA");
        List<Author> all = em.createQuery("select a from Author a order by a.id", Author.class).getResultList();
        assertThat(all).extracting(Author::getName)
                .containsExactly("Robert Martin", "Joshua Bloch", "Frank Herbert", "Yuval Harari", "Leo Tolstoy");
    }

    @Test
    @DisplayName("Шаг 2 · AuthorRepository: стандартные операции CRUD")
    void step02_crud() {
        assertThat(authorCrud().count()).isEqualTo(5);
        assertThat(authorCrud().findById(4L)).get().extracting(Author::getName).isEqualTo("Yuval Harari");
        assertThat(authorCrud().findById(99L)).isEmpty();

        Author saved = authorCrud().save(new Author("Kent Beck", "USA"));
        assertThat(saved.getId()).as("id выдала база").isEqualTo(6L);
        assertThat(jdbc.queryForObject("select name from authors where id = 6", String.class)).isEqualTo("Kent Beck");

        authorCrud().deleteById(5L);
        assertThat(authorCrud().count()).isEqualTo(5);
        assertThat(authorCrud().existsById(5L)).isFalse();
    }

    @Test
    @DisplayName("Шаг 3 · производные запросы по имени метода")
    void step03_derivedQueries() {
        assertThat(authors().findByCountryOrderByNameAsc("USA")).extracting(Author::getName)
                .containsExactly("Frank Herbert", "Joshua Bloch", "Robert Martin");
        assertThat(authors().findByCountryOrderByNameAsc("France")).isEmpty();
        assertThat(authors().findByNameContainingIgnoreCase("ER")).extracting(Author::getName)
                .containsExactlyInAnyOrder("Robert Martin", "Frank Herbert");
        assertThat(authors().existsByNameIgnoreCase("leo tolstoy")).isTrue();
        assertThat(authors().existsByNameIgnoreCase("Leo")).as("имя целиком, а не часть").isFalse();
    }
}
