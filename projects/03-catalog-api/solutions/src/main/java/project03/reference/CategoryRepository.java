package project03.reference;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** Репозиторий категорий. */
public interface CategoryRepository extends JpaRepository<Category, Long> {

    /** Категория с точно таким кодом. */
    Optional<Category> findByCode(String code);
}
