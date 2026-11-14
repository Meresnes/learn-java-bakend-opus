package course.ch06.spring;

import course.ch06.domain.InMemoryBookRepository;
import course.ch06.domain.SampleData;

/**
 * Хранилище каталога с исходными книгами.
 *
 * УРОК 2, ШАГ 1. Сделай класс бином. Код класса менять не нужно.
 * Теория и задания: chapters/06-spring-core/theory/02-spring-container.md
 */
public class CatalogRepository extends InMemoryBookRepository {

    public CatalogRepository() {
        super(SampleData.books());
    }
}
