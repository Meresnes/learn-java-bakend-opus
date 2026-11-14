package course.ch06.domain;

/** Готовый код. Книга и число свободных экземпляров. */
public record Book(String isbn, String title, int availableCopies) {

    /** Та же книга с другим числом свободных экземпляров. */
    public Book withAvailableCopies(int copies) {
        return new Book(isbn, title, copies);
    }
}
