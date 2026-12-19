package course.ch02.collections;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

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
        return items.stream().distinct().toList();
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. common — общие элементы двух коллекций.
    // ════════════════════════════════════════════════════════════════
    public static List<Integer> common(Collection<Integer> a, Collection<Integer> b) {
        // твой код здесь ↓
        HashSet<Integer> res = new HashSet<>();

        for (Integer i : a) {
            if (b.contains(i)) {
                res.add(i);
            }
        }

        return res.stream().toList();
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. groupByLength — сгруппировать слова по длине.
    // ════════════════════════════════════════════════════════════════
    public static Map<Integer, List<String>> groupByLength(List<String> words) {
        HashMap<Integer, List<String>> res = new HashMap<>();

        for (String word : words) {
            res.computeIfAbsent(word.length(), key -> new ArrayList<>()).add(word);

        }

        return res;
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 4. removeBlank — ИСПРАВЬ БАГ: метод падает с ConcurrentModificationException.
    // ════════════════════════════════════════════════════════════════
    public static void removeBlank(List<String> list) {
        for (String s : List.copyOf(list)) {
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
        Map<String, Set<String>> res = new TreeMap<>();

        for (Map.Entry<String, List<String>> entry: tagsByBook.entrySet()) {
            //List<String> exValues =
            for (String value : entry.getValue()) {
                res.computeIfAbsent(value, key -> new TreeSet<>()).add(entry.getKey());
            }
        }

        return res;
    }
}
