package project02;

import java.util.List;
import java.util.Optional;

/** Готовый код. Операции с таблицей publishers. Ошибки базы — {@link DataAccessException}. */
public interface PublisherDao {

    Optional<Publisher> findById(long id);

    /** Издательство по коду (бизнес-ключу). */
    Optional<Publisher> findByCode(String code);

    /** Все издательства, отсортированные по коду. */
    List<Publisher> findAll();

    /** Сохраняет новое издательство и возвращает его с идентификатором из базы. */
    Publisher save(Publisher publisher);

    /** Обновляет код, название и страну издательства с таким id. false — такого нет. */
    boolean update(Publisher publisher);

    /** Удаляет издательство. false — такого нет. */
    boolean deleteById(long id);
}
