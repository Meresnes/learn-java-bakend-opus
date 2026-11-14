package course.ch04;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;

/**
 * УРОК 5, ШАГ 3. Свой способ записи значения: копейки → строка в рублях.
 *
 * Теория и задания: chapters/04-jackson-json-xml/theory/05-data-exchange.md
 */
public class MoneySerializer extends JsonSerializer<Long> {

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. serialize — записать цену в копейках как "35.00".
    // ════════════════════════════════════════════════════════════════
    @Override
    public void serialize(Long cents, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        // твой код здесь ↓
        throw new UnsupportedOperationException("ШАГ 3 ещё не сделан");
    }
}
