package course.ch04;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;
import java.math.BigDecimal;

/** ЭТАЛОН к уроку 5, шаг 3. */
public class MoneySerializer extends JsonSerializer<Long> {

    @Override
    public void serialize(Long cents, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        gen.writeString(BigDecimal.valueOf(cents, 2).toPlainString());
    }
}
