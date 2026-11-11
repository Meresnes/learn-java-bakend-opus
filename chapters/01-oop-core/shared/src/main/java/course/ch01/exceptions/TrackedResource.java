package course.ch01.exceptions;

import java.util.Iterator;
import java.util.List;

/**
 * Готовый код. Имитация ресурса (файл, соединение с БД), который обязательно нужно закрыть.
 * Запоминает, был ли вызван close(), чтобы тесты могли проверить утечку.
 */
public class TrackedResource implements AutoCloseable {

    private final Iterator<String> lines;
    private final boolean failOnRead;
    private boolean closed;

    public TrackedResource(List<String> lines, boolean failOnRead) {
        this.lines = lines.iterator();
        this.failOnRead = failOnRead;
    }

    /** Следующая строка или {@code null}, если строк больше нет. */
    public String readLine() {
        if (closed) {
            throw new IllegalStateException("Resource is closed");
        }
        if (failOnRead) {
            throw new IllegalStateException("Disk error");
        }
        return lines.hasNext() ? lines.next() : null;
    }

    @Override
    public void close() {
        closed = true;
    }

    public boolean isClosed() {
        return closed;
    }
}
