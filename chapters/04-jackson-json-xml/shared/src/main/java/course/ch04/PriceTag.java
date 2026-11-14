package course.ch04;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;

/**
 * Готовый код. Ценник (урок 5): цена хранится в копейках, а в JSON и XML записывается
 * строкой в рублях ("35.00"). Преобразование делают твои классы MoneySerializer и MoneyDeserializer.
 */
public record PriceTag(
        String title,
        @JsonSerialize(using = MoneySerializer.class)
        @JsonDeserialize(using = MoneyDeserializer.class)
        Long priceCents) {
}
