package course.ch02.generics;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public record Page<T>(List<T> content, int page, int size, long totalElements) {

    public Page {
        if (page < 0 || size <= 0 || totalElements < 0) {
            throw new IllegalArgumentException(
                    "Invalid page: page=" + page + ", size=" + size + ", total=" + totalElements);
        }
        content = List.copyOf(content);
    }

    public int totalPages() {
        return (int) ((totalElements + size - 1) / size);
    }

    public boolean hasNext() {
        return page + 1 < totalPages();
    }

    public <R> Page<R> map(Function<? super T, ? extends R> mapper) {
        List<R> mapped = new ArrayList<>(content.size());
        for (T item : content) {
            mapped.add(mapper.apply(item));
        }
        return new Page<>(mapped, page, size, totalElements);
    }
}
