package course.ch10.data;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/** Готовый код урока 4. Тесты к нему пишешь ты. */
public interface BookJpaRepository extends JpaRepository<BookEntity, Long> {

    /**
     * Книги, которые можно выдать прямо сейчас (есть хотя бы один экземпляр), в названии которых
     * встречается {@code q} без учёта регистра. По названию.
     */
    @Query("""
            select b from BookEntity b
            where b.copies > 0 and lower(b.title) like lower(concat('%', :q, '%'))
            order by b.title
            """)
    List<BookEntity> searchAvailable(@Param("q") String q);

    /** Книги автора (точное совпадение имени), от старых к новым. */
    @Query("select b from BookEntity b where b.author = :author order by b.publishedYear desc")
    List<BookEntity> findByAuthorOrderByPublishedYearAsc(@Param("author") String author);
}
