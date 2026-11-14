package project02;

import com.fasterxml.jackson.core.JsonProcessingException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/** ЭТАЛОН, этап 5. */
public class CatalogImporter {

    private final PublisherDao publisherDao;
    private final BookDao bookDao;

    public CatalogImporter(PublisherDao publisherDao, BookDao bookDao) {
        this.publisherDao = publisherDao;
        this.bookDao = bookDao;
    }

    public ImportReport importXml(String xml) {
        CatalogXml catalog;
        try {
            catalog = Xml.mapper().readValue(xml, CatalogXml.class);
        } catch (JsonProcessingException e) {
            throw new DataFormatException("Cannot read catalog", e);
        }

        List<String> errors = new ArrayList<>();
        int publishersCreated = 0;
        int publishersUpdated = 0;
        int booksCreated = 0;
        int booksUpdated = 0;

        // Сначала издательства: книги файла могут ссылаться на новые издательства из того же файла.
        Set<String> seenCodes = new HashSet<>();
        for (PublisherXml item : catalog.getPublishers()) {
            String code = item.getCode();
            String problem = checkPublisher(item, seenCodes);
            if (problem != null) {
                errors.add("Publisher " + code + ": " + problem);
                continue;
            }
            Optional<Publisher> existing = publisherDao.findByCode(code);
            if (existing.isEmpty()) {
                publisherDao.save(Publisher.unsaved(code, item.getName(), item.getCountry()));
                publishersCreated++;
            } else {
                Publisher incoming = new Publisher(existing.get().id(), code, item.getName(), item.getCountry());
                if (!incoming.equals(existing.get())) {
                    publisherDao.update(incoming);
                    publishersUpdated++;
                }
            }
        }

        Set<String> seenIsbns = new HashSet<>();
        for (BookXml item : catalog.getBooks()) {
            String isbn = item.getIsbn();
            String problem = checkBook(item, seenIsbns);
            Optional<Publisher> publisher = problem == null
                    ? publisherDao.findByCode(item.getPublisher())
                    : Optional.empty();
            if (problem == null && publisher.isEmpty()) {
                problem = "unknown publisher " + item.getPublisher();
            }
            if (problem != null) {
                errors.add("Book " + isbn + ": " + problem);
                continue;
            }
            long priceCents = item.getPrice().movePointRight(2).longValueExact();
            Optional<Book> existing = bookDao.findByIsbn(isbn);
            if (existing.isEmpty()) {
                bookDao.save(Book.unsaved(isbn, item.getTitle(), publisher.get().id(), item.getYear(), priceCents));
                booksCreated++;
            } else {
                Book incoming = new Book(existing.get().id(), isbn, item.getTitle(),
                        publisher.get().id(), item.getYear(), priceCents);
                if (!incoming.equals(existing.get())) {
                    bookDao.update(incoming);
                    booksUpdated++;
                }
            }
        }

        return new ImportReport(publishersCreated, publishersUpdated, booksCreated, booksUpdated, errors);
    }

    /** null — запись в порядке, иначе текст проблемы. */
    private static String checkPublisher(PublisherXml item, Set<String> seenCodes) {
        if (item.getCode() == null || !item.getCode().matches("[A-Z0-9]{2,10}")) {
            return "invalid code";
        }
        if (isBlank(item.getName())) {
            return "name is required";
        }
        if (!seenCodes.add(item.getCode())) {
            return "duplicate code in file";
        }
        return null;
    }

    private static String checkBook(BookXml item, Set<String> seenIsbns) {
        if (item.getIsbn() == null || !item.getIsbn().matches("\\d{13}")) {
            return "invalid ISBN";
        }
        if (isBlank(item.getTitle())) {
            return "title is required";
        }
        if (item.getYear() == null) {
            return "year is required";
        }
        BigDecimal price = item.getPrice();
        if (price == null || price.signum() < 0 || price.stripTrailingZeros().scale() > 2) {
            return "invalid price";
        }
        if (!seenIsbns.add(item.getIsbn())) {
            return "duplicate ISBN in file";
        }
        return null;
    }

    private static boolean isBlank(String text) {
        return Objects.requireNonNullElse(text, "").isBlank();
    }
}
