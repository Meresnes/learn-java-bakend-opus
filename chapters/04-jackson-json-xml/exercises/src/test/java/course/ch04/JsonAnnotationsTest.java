package course.ch04;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Проверки урока 2. Этот файл менять не нужно. */
@DisplayName("Урок 2")
class JsonAnnotationsTest {

    private static final UserDto ANN =
            new UserDto(1, "Ann Lee", "ann@mail.com", "secret", LocalDate.of(1990, 5, 7), null, Role.ADMIN);

    private static JsonNode write(UserDto user) throws JsonProcessingException {
        return Mappers.json().readTree(Mappers.json().writeValueAsString(user));
    }

    private static UserDto read(String json) throws JsonProcessingException {
        return Mappers.json().readValue(json, UserDto.class);
    }

    @Test
    @DisplayName("Шаг 1 · имя в JSON называется full_name")
    void step01_fullName() throws Exception {
        JsonNode json = write(ANN);
        assertThat(json.path("full_name").asText()).isEqualTo("Ann Lee");
        assertThat(json.has("fullName")).as("старого названия в JSON быть не должно").isFalse();
        assertThat(read("{\"id\":2,\"full_name\":\"Bob Stone\"}").fullName())
                .as("при чтении используется то же название").isEqualTo("Bob Stone");
    }

    @Test
    @DisplayName("Шаг 2 · пароль принимается на входе, но никогда не выдаётся наружу")
    void step02_password() throws Exception {
        assertThat(write(ANN).has("password")).as("пароля в исходящем JSON быть не должно").isFalse();
        assertThat(read("{\"id\":2,\"password\":\"qwerty\"}").password())
                .as("из входящего JSON пароль читается (регистрация, смена пароля)")
                .isEqualTo("qwerty");
    }

    @Test
    @DisplayName("Шаг 3 · незаполненные поля в JSON не попадают")
    void step03_nulls() throws Exception {
        assertThat(write(ANN).has("phone")).as("телефон не указан — ключа phone нет").isFalse();
        UserDto withPhone = new UserDto(1, "Ann Lee", "ann@mail.com", null, null, "+7 900 000-00-00", null);
        JsonNode json = write(withPhone);
        assertThat(json.path("phone").asText()).isEqualTo("+7 900 000-00-00");
        assertThat(json.has("birthDate")).as("правило действует для всех полей").isFalse();
    }

    @Test
    @DisplayName("Шаг 4 · дата рождения записывается как ДД.ММ.ГГГГ")
    void step04_dateFormat() throws Exception {
        assertThat(write(ANN).path("birthDate").asText()).isEqualTo("07.05.1990");
        assertThat(read("{\"id\":2,\"birthDate\":\"31.12.2001\"}").birthDate())
                .isEqualTo(LocalDate.of(2001, 12, 31));
    }

    @Test
    @DisplayName("Шаг 5 · роль записывается своим кодом")
    void step05_roleWrite() throws Exception {
        assertThat(write(ANN).path("role").asText()).as("код роли ADMIN").isEqualTo("admin");
    }

    @Test
    @DisplayName("Шаг 5 · роль читается по коду, неизвестный код — ошибка")
    void step05_roleRead() throws Exception {
        assertThat(read("{\"id\":2,\"role\":\"reader\"}").role()).isEqualTo(Role.READER);
        assertThat(read("{\"id\":2,\"role\":\"Admin\"}").role()).as("регистр кода не важен").isEqualTo(Role.ADMIN);
        assertThatThrownBy(() -> Role.fromCode("boss")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> read("{\"id\":2,\"role\":\"boss\"}"))
                .as("при чтении JSON с неизвестной ролью Jackson сообщает об ошибке")
                .isInstanceOf(JsonProcessingException.class);
    }
}
