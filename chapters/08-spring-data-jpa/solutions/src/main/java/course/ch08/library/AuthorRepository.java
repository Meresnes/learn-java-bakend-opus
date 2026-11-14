package course.ch08.library;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** ЭТАЛОН к уроку 1, шаги 2–3. */
public interface AuthorRepository extends JpaRepository<Author, Long> {

    List<Author> findByCountryOrderByNameAsc(String country);

    List<Author> findByNameContainingIgnoreCase(String namePart);

    boolean existsByNameIgnoreCase(String name);
}
