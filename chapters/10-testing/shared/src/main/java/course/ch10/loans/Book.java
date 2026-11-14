package course.ch10.loans;

/** Готовый код урока 2. Книга в каталоге: сколько экземпляров можно выдать прямо сейчас. */
public record Book(long id, String title, int availableCopies) {

    public Book withAvailableCopies(int copies) {
        return new Book(id, title, copies);
    }
}
