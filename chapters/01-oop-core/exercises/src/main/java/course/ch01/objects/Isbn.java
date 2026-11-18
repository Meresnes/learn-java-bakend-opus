package course.ch01.objects;

import java.util.Objects;

// ════════════════════════════════════════════════════════════════
// ШАГ 3. Isbn — value-объект ISBN-13 с нормализацией и проверкой.
// ════════════════════════════════════════════════════════════════
public record Isbn(String value) {

    public Isbn {
        Objects.requireNonNull(value, "value");
        value = value.replaceAll("[-\\s]", "");

        if (value.length() != 13 || !value.matches("\\d{13}")) {
            throw new IllegalArgumentException("e");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Isbn isbn = (Isbn) o;
        return Objects.equals(value, isbn.value);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(value);
    }

    // ════════════════════════════════════════════════════════════════
    // ШАГ 3. prefix — первые три цифры ISBN.
    // ════════════════════════════════════════════════════════════════
    public String prefix() {
        return value().substring(0,3);
    }
}
