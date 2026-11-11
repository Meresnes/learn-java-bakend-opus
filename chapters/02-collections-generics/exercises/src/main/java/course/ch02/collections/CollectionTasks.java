package course.ch02.collections;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Урок 2. Выбор коллекций. В этом уроке решай циклами и методами коллекций, без Stream API
 * (он будет в главе 03; там эти же задачи решатся в одну строку).
 */
public class CollectionTasks {

    // ════════════════════════════════════════════════════════════════
    // ШАГ 1. distinctPreserveOrder — убрать дубликаты, сохранив порядок.
    // ════════════════════════════════════════════════════════════════
    public static List<String> distinctPreserveOrder(List<String> items) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 1 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. common — общие элементы двух коллекций.
    // ════════════════════════════════════════════════════════════════
    public static List<Integer> common(Collection<Integer> a, Collection<Integer> b) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 2 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. groupByLength — сгруппировать слова по длине.
    // ════════════════════════════════════════════════════════════════
    public static Map<Integer, List<String>> groupByLength(List<String> words) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 3 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 4. removeBlank — ИСПРАВЬ БАГ: метод падает с ConcurrentModificationException.
    // ════════════════════════════════════════════════════════════════
    public static void removeBlank(List<String> list) {
        for (String s : list) {
            if (s.isBlank()) {
                list.remove(s);
            }
        }
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 5. invertIndex — индекс «тег → книги» из «книга → теги».
    // ════════════════════════════════════════════════════════════════
    public static Map<String, Set<String>> invertIndex(Map<String, List<String>> tagsByBook) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 5 ещё не сделан");
    }
}
