package course.ch13.books;

import java.util.List;

/** Страница списка — УРОК 1, ШАГ 1: всё ли здесь обязательно, контракт должен говорить явно. */
public record PageResponse<T>(
        List<T> items,
        int page,
        int size,
        long totalElements,
        int totalPages) {
}
