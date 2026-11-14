package course.ch06.spring;

import course.ch06.domain.InMemoryBookRepository;
import course.ch06.domain.SampleData;
import org.springframework.stereotype.Repository;

/**
 * Хранилище каталога с исходными книгами.
 */
@Repository
public class CatalogRepository extends InMemoryBookRepository {

    public CatalogRepository() {
        super(SampleData.books());
    }
}
