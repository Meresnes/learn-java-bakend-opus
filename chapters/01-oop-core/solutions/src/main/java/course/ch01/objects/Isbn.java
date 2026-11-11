package course.ch01.objects;

import java.util.Objects;

public record Isbn(String value) {

    public Isbn {
        Objects.requireNonNull(value, "value");
        value = value.replaceAll("[-\\s]", "");
        if (!value.matches("\\d{13}")) {
            throw new IllegalArgumentException("Invalid ISBN-13: " + value);
        }
    }

    public String prefix() {
        return value.substring(0, 3);
    }
}
