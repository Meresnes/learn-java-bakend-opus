package project01;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * МИНИ-ПРОЕКТ 1, ЭТАПЫ 3 и 4. Отчёты по данным библиотеки.
 *
 * Описание этапов: projects/01-library-analyzer/README.md → «Этап 3», «Этап 4»
 * Проверка:        ./gradlew :p01-library-analyzer:test --tests "*Stage3*"
 *
 * Какие поля завести в классе, решаешь ты.
 */
public class Reports {

    // ════════════════════════════════════════════════════════════════
    // ЭТАП 3. Конструктор — принимает данные и проверяет их согласованность.
    // ════════════════════════════════════════════════════════════════
    public Reports(Library library) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ЭТАП 3 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ЭТАП 3. topBooks — самые популярные книги.
    // ════════════════════════════════════════════════════════════════
    public List<Stat> topBooks(int n) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ЭТАП 3 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ЭТАП 3. loansByGenre — число выдач по жанрам.
    // ════════════════════════════════════════════════════════════════
    public Map<Genre, Long> loansByGenre() {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ЭТАП 3 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ЭТАП 4. mostActiveMembers — самые активные читатели.
    // ════════════════════════════════════════════════════════════════
    public List<Stat> mostActiveMembers(int n) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ЭТАП 4 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ЭТАП 4. overdue — просроченные выдачи.
    // ════════════════════════════════════════════════════════════════
    public List<OverdueLoan> overdue(LocalDate today, int maxDays) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ЭТАП 4 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ЭТАП 4. neverBorrowed — книги, которые ни разу не брали.
    // ════════════════════════════════════════════════════════════════
    public List<String> neverBorrowed() {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ЭТАП 4 ещё не сделан");
    }
}
