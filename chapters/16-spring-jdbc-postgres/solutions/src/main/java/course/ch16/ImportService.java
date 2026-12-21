package course.ch16;

import org.springframework.jdbc.core.JdbcTemplate;
import java.util.*;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.transaction.TransactionDefinition;

public class ImportService {
    private final JdbcTemplate jdbc;
    private final DataSourceTransactionManager manager;

    public ImportService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
        this.manager = new DataSourceTransactionManager(jdbc.getDataSource());
    }

    // ШАГ 1 · Всё или ничего ───────────────────────────
    /**
     * Вставь товары по одному как единую операцию. Ошибка ограничения stock должна дойти до вызывающего кода и отменить все вставки этого вызова.
     * Пример. D=4 и E=-1 ⇒ ни одной новой строки / D=4 ⇒ D сохранён.
     * Подсказка. Граница должна охватывать весь список.
     */
    public void load(List<Product> products) {
        new TransactionTemplate(manager).executeWithoutResult(status -> {
            for (Product p : products) {
                jdbc.update(Sql.get("insert"), p.code, p.name, p.stock);
            }
        });
    }

    // ШАГ 2 · Пробный запуск ───────────────────────────
    /**
     * Для вызова вне внешней транзакции проверь вставки на самой базе. При успехе верни число товаров и отмени изменения. При ошибке передай её вызывающему коду.
     * Пример. новый D ⇒ 1 без сохранения / существующий A ⇒ ошибка дубликата.
     * Подсказка. Вернуть размер списка без обращения к БД недостаточно.
     */
    public int preview(List<Product> products) {
        return new TransactionTemplate(manager).execute(status -> {
            load(products);
            status.setRollbackOnly();
            return products.size();
        });
    }

    // ШАГ 3 · Независимый журнал ───────────────────────────
    /**
     * Добавь message в audit_log.note так, чтобы запись пережила откат внешнего импорта. Изменения товара во внешней операции фиксировать нельзя.
     * Пример. внешний rollback ⇒ сообщение осталось / остаток A ⇒ 5.
     * Подсказка. У сообщения и импорта разные границы фиксации.
     */
    public void note(String message) {
        var tx = new TransactionTemplate(manager);
        tx.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        tx.executeWithoutResult(s -> jdbc.update("insert into audit_log(note) values (?)", message));
    }

    // ШАГ 4 · Согласованный снимок ───────────────────────────
    /**
     * Верни новый шаблон для отчёта только для чтения с уровнем REPEATABLE READ. При запуске вне другой транзакции повторное чтение должно видеть исходный снимок.
     * Пример. в отчёте A до и после чужого commit ⇒ 5 и 5 / после отчёта ⇒ 8.
     * Подсказка. Проверь настройки внутри реальной транзакции PostgreSQL.
     */
    public TransactionTemplate snapshot() {
        var tx = new TransactionTemplate(manager);
        tx.setIsolationLevel(TransactionDefinition.ISOLATION_REPEATABLE_READ);
        tx.setReadOnly(true);
        return tx;
    }

    // ШАГ 5 · Резервирование строки ───────────────────────────
    /**
     * Внутри уже начатой транзакции верни остаток товара и заблокируй выбранную строку для обновления до завершения транзакции. Если строка занята, немедленно передай ошибку СУБД. Остальные строки должны оставаться доступными.
     * Пример. A свободен ⇒ 5 / A занят другой транзакцией ⇒ SQLSTATE 55P03.
     * Подсказка. Блокировку должна удерживать транзакция вызывающего кода.
     */
    public int lock(String code) {
        return jdbc.queryForObject("select stock from product where code = ? for update nowait",
                Integer.class, code);
    }
}
