package course.ch14;

import java.lang.annotation.*;
import java.lang.reflect.*;
import java.util.*;

public class Columns {
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    public @interface Column {
        String value();
    }

    public static class Product {
        @Column("SKU") public String code;
        @Column("Название") public String name;
        public String internal;
    }

    // ШАГ 1 · Описание класса ───────────────────────────
    /**
     * Верни фактический класс переданного непустого объекта. Поддержи произвольный тип.
     * Пример. new Product() ⇒ Product.class / строка ⇒ String.class.
     * Подсказка. Тип параметра Object может отличаться от типа экземпляра.
     */
    public Class<?> typeOf(Object value) {
        return value.getClass();
    }

    // ШАГ 2 · Поля экземпляра ───────────────────────────
    /**
     * Верни имена собственных полей экземпляра любой видимости. Исключи унаследованные, статические и сгенерированные компилятором поля.
     * Пример. Product.class ⇒ code, name, internal / класс без полей ⇒ пустое множество.
     * Подсказка. Проверь происхождение поля и его модификаторы.
     */
    public Set<String> fields(Class<?> type) {
        Set<String> names = new HashSet<>();
        for (Field field : type.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers()) && !field.isSynthetic()) {
                names.add(field.getName());
            }
        }
        return names;
    }

    // ШАГ 3 · Аннотация как контракт ───────────────────────────
    /**
     * Верни название внешней колонки для отмеченного поля. Для поля без Column верни пустой результат.
     * Пример. name ⇒ Название / internal ⇒ пустой Optional.
     * Подсказка. Имя поля и значение аннотации могут различаться.
     */
    public Optional<String> header(Field field) {
        return Optional.ofNullable(field.getAnnotation(Column.class)).map(Column::value);
    }

    // ШАГ 4 · Индекс по внешнему имени ───────────────────────────
    /**
     * Построй соответствие внешних заголовков отмеченным полям экземпляра из шага 2. При повторе заголовка выброси IllegalArgumentException с этим заголовком в сообщении.
     * Пример. Product.class ⇒ SKU ↦ code, Название ↦ name / Broken.class ⇒ ошибка с A.
     * Подсказка. Не теряй первое соответствие при конфликте.
     */
    public Map<String, Field> index(Class<?> type) {
        Map<String, Field> result = new HashMap<>();
        for (Field field : type.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) || field.isSynthetic()) continue;
            header(field).ifPresent(key -> {
                if (result.putIfAbsent(key, field) != null) {
                    throw new IllegalArgumentException(key);
                }
            });
        }
        return result;
    }

    // ШАГ 5 · Заполнение объекта ───────────────────────────
    /**
     * Создай новый объект с доступным конструктором без аргументов. Заполни отмеченные публичные изменяемые строковые поля по заголовкам. Неизвестные ключи игнорируй, отсутствующие значения оставляй исходными.
     * Пример. SKU=P7 ⇒ code=P7 / ID=A для Partner ⇒ key=A.
     * Подсказка. Используй переданный тип и заполняй только разрешённые поля.
     */
    public <T> T bind(Class<T> type, Map<String, String> row) throws ReflectiveOperationException {
        var mapping = index(type);
        T item = type.getDeclaredConstructor().newInstance();
        for (var cell : row.entrySet()) {
            Field field = mapping.get(cell.getKey());
            if (field != null) field.set(item, cell.getValue());
        }
        return item;
    }
}
