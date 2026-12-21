package course.ch20;

import java.util.*;
import com.fasterxml.jackson.databind.*;
import java.sql.Connection;

public class Search {
    private final SearchHttp http;
    private final String index;

    public Search(SearchHttp http, String index) {
        this.http = http;
        this.index = index;
    }

    // ШАГ 1 · Явный mapping ───────────────────────────
    /**
     * Создай индекс с полями code и category для точных совпадений, name для полнотекстового поиска и stock для целых чисел.
     * Пример — code, category ⇒ keyword / name ⇒ text / stock ⇒ integer.
     * Подсказка — Схема нужна до первой записи.
     */
    public void create() {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 1 ещё не сделан");
    }

    // ШАГ 2 · Пакетная запись ───────────────────────────
    /**
     * Передай товары одной пакетной командой. Повтор кода обновляет документ. На пустом списке ничего не делай. При частичной ошибке выброси IllegalStateException.
     * Пример — A,B,A ⇒ 2 документа / stock=oops ⇒ ошибка.
     * Подсказка — Проверь ошибки отдельных элементов даже при HTTP 200.
     */
    public void bulk(List<Map<String,Object>> docs) throws Exception {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 2 ещё не сделан");
    }

    // ШАГ 3 · Поиск и страницы ───────────────────────────
    /**
     * Верни коды со словом в названии и точной категорией. Сортируй по убыванию остатка, при равенстве по возрастанию кода. offset задаёт число пропускаемых строк.
     * Пример — TEA, hot, 0, 1 ⇒ B / tea, hot, 1, 2 ⇒ A.
     * Подсказка — Фильтр категории не должен менять регистр.
     */
    public List<String> find(String word, String category, int offset, int size) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 3 ещё не сделан");
    }

    // ШАГ 4 · Агрегации ───────────────────────────
    /**
     * Получить число товаров по каждой категории средствами OpenSearch. В справочнике до 100 категорий.
     * Пример — hot,hot,cold ⇒ hot=2, cold=1 / пустой индекс ⇒ пустая карта.
     * Подсказка — Число документов и число групп задаются отдельно.
     */
    public Map<String,Long> totals() {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 4 ещё не сделан");
    }

    // ШАГ 5 · Восстановление из PostgreSQL ───────────────────────────
    /**
     * Заново создай проекцию небольшой таблицы product(code,name,category,stock) в новом пустом индексе. Сохрани прежний индекс и оставь переданное соединение открытым.
     * Пример — устаревший поиск Tea ⇒ A / после восстановления Tea ⇒ B.
     * Подсказка — Сравни имя товара в БД с документом того же кода.
     */
    public void rebuild(Connection db) throws Exception {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 5 ещё не сделан");
    }
}
