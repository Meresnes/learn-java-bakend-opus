package project02;

/**
 * Готовый код. Издательство — строка таблицы publishers.
 *
 * @param id      идентификатор из базы; {@code null}, пока издательство не сохранено
 * @param code    бизнес-ключ: короткий уникальный код, например "PH"
 * @param country может быть {@code null}
 */
public record Publisher(Long id, String code, String name, String country) {

    /** Издательство, которого ещё нет в базе. */
    public static Publisher unsaved(String code, String name, String country) {
        return new Publisher(null, code, name, country);
    }
}
