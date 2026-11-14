package course.ch04;

/**
 * УРОК 2, ШАГ 5. Роль пользователя. У каждой роли есть код, которым она записывается в JSON.
 *
 * Теория и задания: chapters/04-jackson-json-xml/theory/02-json-annotations.md
 */
public enum Role {
    ADMIN("admin"),
    READER("reader");

    private final String code;

    Role(String code) {
        this.code = code;
    }

    public String code() {
        return code;
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 5. fromCode — роль по её коду. Ещё понадобятся аннотации в этом классе.
    // ════════════════════════════════════════════════════════════════
    public static Role fromCode(String code) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 5 ещё не сделан");
    }
}
