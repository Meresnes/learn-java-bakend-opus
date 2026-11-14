package project02;

import java.time.LocalDate;

/**
 * МИНИ-ПРОЕКТ 2, ЭТАП 4. Выгрузка справочника в XML.
 *
 * Описание этапа: projects/02-catalog-exchange/README.md → «Этап 4»
 * Проверка:       ./gradlew :p02-catalog-exchange:test --tests "*Stage4*"
 */
public class CatalogExporter {

    private final PublisherDao publisherDao;
    private final BookDao bookDao;

    public CatalogExporter(PublisherDao publisherDao, BookDao bookDao) {
        this.publisherDao = publisherDao;
        this.bookDao = bookDao;
    }

    // ════════════════════════════════════════════════════════════════
    // ЭТАП 4. export — весь справочник в виде текста XML-файла.
    // ════════════════════════════════════════════════════════════════
    public String export(LocalDate exportedOn) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ЭТАП 4 ещё не сделан");
    }
}
