package hub.book;

import hub.book.BookDtos.BookFilter;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Поиск книг по необязательным условиям: каждое условие добавляется, только если задано. */
final class BookSpecifications {

    static Specification<Book> matching(BookFilter filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (filter.q() != null && !filter.q().isBlank()) {
                String pattern = "%" + filter.q().strip().toLowerCase(Locale.ROOT)
                        .replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
                predicates.add(cb.like(cb.lower(root.get("title")), pattern, '\\'));
            }
            if (filter.authorId() != null) {
                predicates.add(cb.equal(root.join("authors").get("id"), filter.authorId()));
            }
            if (filter.available() != null) {
                Predicate hasFree = cb.greaterThan(root.get("totalCopies"), root.<Integer>get("activeLoans"));
                predicates.add(filter.available() ? hasFree : cb.not(hasFree));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    private BookSpecifications() {
    }
}
