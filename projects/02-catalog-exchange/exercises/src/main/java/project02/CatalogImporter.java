package project02;

/**
 * МИНИ-ПРОЕКТ 2, ЭТАП 5. Загрузка справочника из XML.
 *
 * Описание этапа: projects/02-catalog-exchange/README.md → «Этап 5»
 * Проверка:       ./gradlew :p02-catalog-exchange:test --tests "*Stage5*"
 *
 * Вспомогательные методы (например, проверки записей) добавляй сам.
 */
public class CatalogImporter {

    private final PublisherDao publisherDao;
    private final BookDao bookDao;

    public CatalogImporter(PublisherDao publisherDao, BookDao bookDao) {
        this.publisherDao = publisherDao;
        this.bookDao = bookDao;
    }

    // ════════════════════════════════════════════════════════════════
    // ЭТАП 5. importXml — загрузить справочник из XML и вернуть отчёт.
    // ════════════════════════════════════════════════════════════════
    public ImportReport importXml(String xml) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ЭТАП 5 ещё не сделан");
    }
}
