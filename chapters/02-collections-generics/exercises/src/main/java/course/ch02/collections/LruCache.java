package course.ch02.collections;

import java.util.LinkedHashMap;
import java.util.Map;

// ════════════════════════════════════════════════════════════════
// ШАГ 6 ★. LruCache — кэш ограниченного размера, вытесняющий давно не использованные записи.
// ════════════════════════════════════════════════════════════════
public class LruCache<K, V> extends LinkedHashMap<K, V> {

    public LruCache(int capacity) {
        super(16, 0.75f, false); // часть шага: посмотри в уроке, что здесь нужно изменить
    }

    @Override
    protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
        return false; // твой код здесь: замени эту строку
    }
}
