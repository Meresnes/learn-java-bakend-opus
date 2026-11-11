package course.ch02.collections;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

public class CollectionTasks {

    public static List<String> distinctPreserveOrder(List<String> items) {
        return new ArrayList<>(new LinkedHashSet<>(items));
    }

    public static List<Integer> common(Collection<Integer> a, Collection<Integer> b) {
        Set<Integer> result = new TreeSet<>(a);   // копия: исходную коллекцию не трогаем
        result.retainAll(b);
        return new ArrayList<>(result);
    }

    public static Map<Integer, List<String>> groupByLength(List<String> words) {
        Map<Integer, List<String>> result = new TreeMap<>();
        for (String word : words) {
            result.computeIfAbsent(word.length(), k -> new ArrayList<>()).add(word);
        }
        return result;
    }

    public static void removeBlank(List<String> list) {
        list.removeIf(String::isBlank);
    }

    public static Map<String, Set<String>> invertIndex(Map<String, List<String>> tagsByBook) {
        Map<String, Set<String>> result = new TreeMap<>();
        for (Map.Entry<String, List<String>> e : tagsByBook.entrySet()) {
            for (String tag : e.getValue()) {
                result.computeIfAbsent(tag, k -> new TreeSet<>()).add(e.getKey());
            }
        }
        return result;
    }
}
