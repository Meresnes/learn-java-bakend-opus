package course.ch05;

/**
 * Готовый код. Строка таблицы members в виде объекта.
 *
 * @param id   идентификатор из базы; {@code null}, пока читатель не сохранён
 * @param city может быть {@code null}
 */
public record Member(Long id, String name, String email, String city) {

    /** Читатель, которого ещё нет в базе. */
    public static Member unsaved(String name, String email, String city) {
        return new Member(null, name, email, city);
    }
}
