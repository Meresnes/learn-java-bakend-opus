package course.ch07.members;

/**
 * УРОК 3, ШАГ 1. То, что клиент видит о читателе.
 *
 * Теория и задания: chapters/07-spring-boot-rest/theory/03-dto-validation.md
 * Проверка шага:    ./gradlew :ch07-spring-boot-rest:test --tests "*MemberApiTest.step01*"
 */
public record MemberResponse() {

    // ════════════════════════════════════════════════════════════════
    // ШАГ 1. Компоненты record (в скобках выше) и метод from — читатель → ответ API.
    // ════════════════════════════════════════════════════════════════
    public static MemberResponse from(Member member) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 1 ещё не сделан");
    }
}
