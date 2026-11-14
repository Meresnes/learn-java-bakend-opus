package course.ch05;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

/**
 * УРОК 5, ШАГИ 1–5. DAO читателей на JDBC.
 *
 * Теория и задания: chapters/05-sql-jdbc/theory/05-dao-transactions.md
 * Проверка шага:    ./gradlew :ch05-sql-jdbc:test --tests "*JdbcMemberDaoTest.step01*"
 *
 * Что должен делать каждый метод, описано в интерфейсе MemberDao (папка shared).
 */
public class JdbcMemberDao implements MemberDao {

    private final DataSource dataSource;

    public JdbcMemberDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 1. findById — читатель по идентификатору.
    // ════════════════════════════════════════════════════════════════
    @Override
    public Optional<Member> findById(long id) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 1 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. findAll — все читатели.
    // ════════════════════════════════════════════════════════════════
    @Override
    public List<Member> findAll() {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 2 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. save — сохранить нового читателя.
    // ════════════════════════════════════════════════════════════════
    @Override
    public Member save(Member member) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 3 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 4. update — обновить данные читателя.
    // ════════════════════════════════════════════════════════════════
    @Override
    public boolean update(Member member) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 4 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 5. deleteById — удалить читателя.
    // ════════════════════════════════════════════════════════════════
    @Override
    public boolean deleteById(long id) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 5 ещё не сделан");
    }
}
