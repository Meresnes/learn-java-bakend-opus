package course.ch02.collections;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.entry;

@DisplayName("Урок 2 · Коллекции")
class CollectionsTest {

    @Test
    @DisplayName("Шаг 1 · distinctPreserveOrder")
    void step01_distinct() {
        assertThat(CollectionTasks.distinctPreserveOrder(List.of("b", "a", "b", "c", "a")))
                .containsExactly("b", "a", "c");
        assertThat(CollectionTasks.distinctPreserveOrder(List.of())).isEmpty();
    }

    @Test
    @DisplayName("Шаг 2 · common — пересечение, сортировка, исходные не меняются")
    void step02_common() {
        List<Integer> a = new ArrayList<>(List.of(5, 1, 3, 3, 7));
        List<Integer> b = new ArrayList<>(List.of(3, 5, 9, 5));
        assertThat(CollectionTasks.common(a, b)).containsExactly(3, 5);
        assertThat(a).as("исходная коллекция a не должна измениться").containsExactly(5, 1, 3, 3, 7);
        assertThat(CollectionTasks.common(List.of(1), List.of(2))).isEmpty();
    }

    @Test
    @DisplayName("Шаг 3 · groupByLength — ключи по порядку, порядок внутри группы")
    void step03_groupByLength() {
        Map<Integer, List<String>> groups = CollectionTasks.groupByLength(List.of("java", "sql", "go", "rust", "c"));
        assertThat(groups).containsExactly(
                entry(1, List.of("c")),
                entry(2, List.of("go")),
                entry(3, List.of("sql")),
                entry(4, List.of("java", "rust")));
    }

    @Test
    @DisplayName("Шаг 4 · removeBlank — без ConcurrentModificationException (исправить)")
    void step04_removeBlank() {
        List<String> list = new ArrayList<>(List.of("a", " ", "b", "", "c", "\t"));
        CollectionTasks.removeBlank(list);
        assertThat(list).containsExactly("a", "b", "c");
    }

    @Test
    @DisplayName("Шаг 5 · invertIndex")
    void step05_invertIndex() {
        Map<String, List<String>> tagsByBook = new LinkedHashMap<>();
        tagsByBook.put("b2", List.of("java"));
        tagsByBook.put("b1", List.of("java", "spring"));
        tagsByBook.put("b3", List.of("sql"));
        Map<String, Set<String>> index = CollectionTasks.invertIndex(tagsByBook);
        assertThat(index.keySet()).as("теги отсортированы").containsExactly("java", "spring", "sql");
        assertThat(index.get("java")).as("книги внутри тега отсортированы").containsExactly("b1", "b2");
        assertThat(index.get("spring")).containsExactly("b1");
    }

    @Test
    @DisplayName("Шаг 6 ★ · LruCache вытесняет давно неиспользуемые записи")
    void step06_lruCache() {
        LruCache<String, Integer> cache = new LruCache<>(2);
        cache.put("a", 1);
        cache.put("b", 2);
        cache.get("a");          // "a" стал самым свежим
        cache.put("c", 3);       // вытесняется "b"
        assertThat(cache).containsOnlyKeys("a", "c");
        assertThatThrownBy(() -> new LruCache<String, String>(0)).isInstanceOf(IllegalArgumentException.class);
    }
}
