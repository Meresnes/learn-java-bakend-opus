package course.ch04;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;

import java.io.IOException;

/**
 * УРОК 5, ШАГ 4. Свой способ чтения значения: строка в рублях → копейки.
 *
 * Теория и задания: chapters/04-jackson-json-xml/theory/05-data-exchange.md
 */
public class MoneyDeserializer extends JsonDeserializer<Long> {

    // ════════════════════════════════════════════════════════════════
    // ШАГ 4. deserialize — прочитать "35.00" как 3500 копеек.
    // ════════════════════════════════════════════════════════════════
    @Override
    public Long deserialize(JsonParser parser, DeserializationContext context) throws IOException {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 4 ещё не сделан");
    }
}
