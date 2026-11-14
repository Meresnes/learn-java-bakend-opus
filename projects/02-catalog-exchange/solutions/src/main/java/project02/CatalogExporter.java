package project02;

import com.fasterxml.jackson.core.JsonProcessingException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** ЭТАЛОН, этап 4. */
public class CatalogExporter {

    private final PublisherDao publisherDao;
    private final BookDao bookDao;

    public CatalogExporter(PublisherDao publisherDao, BookDao bookDao) {
        this.publisherDao = publisherDao;
        this.bookDao = bookDao;
    }

    public String export(LocalDate exportedOn) {
        List<Publisher> publishers = publisherDao.findAll();
        // В файле книга ссылается на издательство кодом, а в базе — идентификатором.
        Map<Long, String> codeById = publishers.stream()
                .collect(Collectors.toMap(Publisher::id, Publisher::code));

        List<PublisherXml> publisherXml = publishers.stream()
                .map(p -> new PublisherXml(p.code(), p.name(), p.country()))
                .toList();
        List<BookXml> bookXml = bookDao.findAll().stream()
                .map(b -> new BookXml(b.isbn(), b.title(), codeById.get(b.publisherId()), b.year(),
                        BigDecimal.valueOf(b.priceCents(), 2)))
                .toList();

        try {
            return Xml.mapper().writeValueAsString(new CatalogXml(exportedOn, publisherXml, bookXml));
        } catch (JsonProcessingException e) {
            throw new DataFormatException("Cannot write catalog", e);
        }
    }
}
