package course.ch16;

import org.springframework.jdbc.core.JdbcTemplate;
import java.util.*;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

public class ProductDao {
    private final JdbcTemplate jdbc;

    public ProductDao(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // ШАГ 1 · Регистрация миграции ───────────────────────────
    /**
     * Добавь SQL из ресурса schema под версией 1 в учебный реестр. Не выполняй запрос. Если версия занята, оставь реестр прежним и выброси IllegalStateException.
     * Пример. пустой реестр ⇒ версия 1 с DDL / 1 уже занята ⇒ ошибка.
     * Подсказка. В реестре хранится текст запроса, а не ключ ресурса.
     */
    public void register(Map<Integer, String> migrations) {
        if (migrations.putIfAbsent(1, Sql.get("schema")) != null) {
            throw new IllegalStateException("Версия 1 занята");
        }
    }

    // ШАГ 2 · Скалярный запрос ───────────────────────────
    /**
     * Верни количество товаров с остатком не ниже min, включая границу. Посчитай на стороне базы.
     * Пример. min=2 ⇒ 2 / min=9 ⇒ 0.
     * Подсказка. Считай товары, а не сумму остатков.
     */
    public int countAtLeast(int min) {
        return jdbc.queryForObject("select count(*) from product where stock >= ?", Integer.class, min);
    }

    // ШАГ 3 · Преобразование строки ───────────────────────────
    /**
     * Верни преобразователь текущей строки в Product. Порядок трёх столбцов может меняться.
     * Пример. B, Кофе, 2 ⇒ Product с этими значениями / три строки ⇒ три объекта.
     * Подсказка. Порядок столбцов не является частью контракта.
     */
    public RowMapper<Product> mapper() {
        return (rs, rowNum) -> new Product(
                rs.getString("code"), rs.getString("name"), rs.getInt("stock"));
    }

    // ШАГ 4 · Именованные параметры ───────────────────────────
    /**
     * Верни найденные товары по списку кодов в порядке кода без повторов. Используй контракт запроса byCodes из XML. Пустой вход даёт пустой результат.
     * Пример. C,A,C ⇒ A,C / пустой список ⇒ пустой список.
     * Подсказка. Пустой список кодов не должен порождать некорректный SQL.
     */
    public List<Product> find(List<String> codes) {
        if (codes.isEmpty()) return List.of();
        var named = new NamedParameterJdbcTemplate(jdbc);
        return named.query(Sql.get("byCodes"), Map.of("codes", codes), mapper());
    }

    // ШАГ 5 · Пакетная вставка ───────────────────────────
    /**
     * Выполни пакетную вставку товаров по контракту insert из XML. Верни массив результатов драйвера в порядке входа. Пробрось ошибку дубликата, не заменяй существующий товар.
     * Пример. два новых товара ⇒ [1, 1] / нет товаров ⇒ [].
     * Подсказка. Для каждого товара важен порядок параметров запроса.
     */
    public int[] insert(List<Product> products) {
        List<Object[]> args = new ArrayList<>();
        for (Product p : products) {
            args.add(new Object[]{p.code, p.name, p.stock});
        }
        return jdbc.batchUpdate(Sql.get("insert"), args);
    }
}
