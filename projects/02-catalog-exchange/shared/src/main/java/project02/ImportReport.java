package project02;

import java.util.List;

/**
 * Готовый код. Итог импорта.
 *
 * @param publishersCreated сколько издательств добавлено
 * @param publishersUpdated сколько существующих издательств изменено
 * @param booksCreated      сколько книг добавлено
 * @param booksUpdated      сколько существующих книг изменено
 * @param errors            сообщения об отклонённых записях в порядке их следования в файле
 */
public record ImportReport(int publishersCreated, int publishersUpdated,
                           int booksCreated, int booksUpdated, List<String> errors) {

    public ImportReport {
        errors = List.copyOf(errors);
    }
}
