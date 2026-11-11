package course.ch02.generics;

import java.util.List;
import java.util.function.Function;

/**
 * Урок 1. Страница результатов — упрощённый аналог {@code org.springframework.data.domain.Page}.
 *
 * @param content       элементы текущей страницы
 * @param page          номер страницы, с нуля
 * @param size          размер страницы (сколько элементов запрошено)
 * @param totalElements сколько элементов всего во всех страницах
 */
public record Page<T>(List<T> content, int page, int size, long totalElements) {

    // ════════════════════════════════════════════════════════════════
    // ШАГ 1. Page — проверка параметров страницы и защитная копия.
    // ════════════════════════════════════════════════════════════════
    public Page {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 1 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 1. totalPages — сколько всего страниц.
    // ════════════════════════════════════════════════════════════════
    public int totalPages() {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 1 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 1. hasNext — есть ли следующая страница.
    // ════════════════════════════════════════════════════════════════
    public boolean hasNext() {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 1 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. map — преобразовать элементы страницы, сохранив её параметры.
    // ════════════════════════════════════════════════════════════════
    public <R> Page<R> map(Function<? super T, ? extends R> mapper) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 2 ещё не сделан");
    }
}
