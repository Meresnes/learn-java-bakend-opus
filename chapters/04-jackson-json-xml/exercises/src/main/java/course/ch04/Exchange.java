package course.ch04;

/**
 * УРОК 5, ШАГИ 1, 2 и 5. Обмен данными между системами.
 *
 * Теория и задания: chapters/04-jackson-json-xml/theory/05-data-exchange.md
 * Проверка шага:    ./gradlew :ch04-jackson-json-xml:test --tests "*ExchangeTest.step01*"
 */
public class Exchange {

    // ════════════════════════════════════════════════════════════════
    // ШАГ 1. readVersion — версия формата из JSON произвольной структуры.
    // ════════════════════════════════════════════════════════════════
    public static String readVersion(String json) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 1 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 2. jsonToXml — страна из JSON → та же страна в XML.
    // ════════════════════════════════════════════════════════════════
    public static String jsonToXml(String json) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 2 ещё не сделан");
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 5 ★. importDictionary — импорт справочника с проверкой записей.
    // ════════════════════════════════════════════════════════════════
    public static ImportResult importDictionary(String xml) {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 5 ещё не сделан");
    }
}
