package course.ch05;

import java.util.List;
import java.util.Optional;

/**
 * Готовый код. DAO (Data Access Object) для читателей: все операции с таблицей members.
 *
 * <p>Интерфейс ничего не говорит о том, где и как хранятся данные. Код, который им пользуется,
 * не знает ни про SQL, ни про JDBC. Любую ошибку базы реализация сообщает
 * непроверяемым исключением {@link DataAccessException}.
 */
public interface MemberDao {

    /** Читатель по идентификатору. */
    Optional<Member> findById(long id);

    /** Все читатели в порядке возрастания идентификатора. */
    List<Member> findAll();

    /** Сохраняет нового читателя и возвращает его с идентификатором, который выдала база. */
    Member save(Member member);

    /** Обновляет имя, e-mail и город читателя с таким id. Возвращает false, если читателя нет. */
    boolean update(Member member);

    /** Удаляет читателя. Возвращает false, если читателя с таким id нет. */
    boolean deleteById(long id);
}
