package course.ch04;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDate;

/** ЭТАЛОН к уроку 2, шаги 1–4. */
@JsonInclude(JsonInclude.Include.NON_NULL)                                        // шаг 3
public record UserDto(
        long id,
        @JsonProperty("full_name") String fullName,                               // шаг 1
        String email,
        @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) String password,   // шаг 2
        @JsonFormat(pattern = "dd.MM.yyyy") LocalDate birthDate,                  // шаг 4
        String phone,
        Role role) {
}
