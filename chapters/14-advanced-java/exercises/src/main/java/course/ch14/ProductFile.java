package course.ch14;

import java.io.*;
import java.nio.charset.*;
import java.nio.file.*;
import java.util.*;
import java.util.function.Consumer;

public class ProductFile {

    // ШАГ 1 · Байты и символы ───────────────────────────
    /**
     * Восстанови строку в указанной кодировке. Считай входные байты корректными для неё.
     * Пример. UTF-8 для Ё ⇒ Ё / windows-1251 для Чай ⇒ Чай.
     * Подсказка. Не полагайся на кодировку операционной системы.
     */
    public String decode(byte[] bytes, Charset encoding) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 1 ещё не сделан");
    }

    // ШАГ 2 · Путь к выгрузке ───────────────────────────
    /**
     * Верни нормализованный абсолютный путь внутри каталога. Для абсолютного имени, выхода наружу или самого каталога выброси IllegalArgumentException. Файл может ещё не существовать.
     * Пример. a/../b.tsv ⇒ b.tsv внутри каталога / ../b.tsv ⇒ ошибка.
     * Подсказка. Сравнивай компоненты пути после нормализации.
     */
    public Path source(Path dir, String name) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 2 ещё не сделан");
    }

    // ШАГ 3 · Чтение заголовка ───────────────────────────
    /**
     * Прочитай только первую строку UTF-8. Верни заголовки по порядку. Для пустого файла верни пустой список, для повторяющихся или пустых и пробельных имён выброси IllegalArgumentException.
     * Пример. SKU⇥Название ⇒ [SKU, Название] / A⇥A ⇒ ошибка.
     * Подсказка. Пустой файл отличается от пустой первой строки.
     */
    public List<String> headers(Path path) throws IOException {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 3 ещё не сделан");
    }

    // ШАГ 4 · Пустая последняя ячейка ───────────────────────────
    /**
     * Исправь ошибку разбора строки. Для проверенных заголовков верни все пары без обрезки значений. Если число ячеек отличается от числа заголовков, выброси IllegalArgumentException.
     * Пример. A,B и 7⇥ ⇒ A=7, B=пустая строка / A,B и 7 ⇒ ошибка.
     * Подсказка. Различай отсутствующую ячейку и ячейку без текста.
     */
    public Map<String, String> cells(List<String> keys, String line) {
        // твой код здесь ↓
        String[] parts = line.strip().split("\\t");
        if (parts.length != keys.size()) throw new IllegalArgumentException(line);
        Map<String, String> row = new HashMap<>();
        for (int i = 0; i < parts.length; i++) row.put(keys.get(i), parts[i]);
        return row;
    }

    // ШАГ 5 · Импорт без накопления строк ───────────────────────────
    /**
     * Передавай товары получателю по одному в порядке файла UTF-8. Используй контракт Columns из урока 1. Верни количество товаров. При ошибке остановись, сохрани уже переданные результаты и пробрось исключение. Файл во время чтения неизменен.
     * Пример. заголовок и 2 строки ⇒ 2 вызова и результат 2 / пустой файл ⇒ 0.
     * Подсказка. Получатель должен увидеть первую строку до ошибки во второй.
     */
    public int read(Path path, Consumer<Columns.Product> sink) throws IOException, ReflectiveOperationException {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 5 ещё не сделан");
    }
}
