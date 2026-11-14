package course.ch04;

import java.util.List;

/**
 * Готовый код. Итог импорта справочника (урок 5).
 *
 * @param accepted записи, прошедшие проверку
 * @param errors   сообщения об отклонённых записях
 */
public record ImportResult(List<Country> accepted, List<String> errors) {
}
