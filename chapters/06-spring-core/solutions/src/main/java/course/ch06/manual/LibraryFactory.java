package course.ch06.manual;

import course.ch06.domain.InMemoryBookRepository;
import course.ch06.domain.Notifier;
import course.ch06.domain.SampleData;

/** ЭТАЛОН к уроку 1, шаг 3. Точка сборки: единственное место, где объекты создаются через new. */
public final class LibraryFactory {

    public static BorrowService borrowService(Notifier notifier) {
        return new BorrowService(new InMemoryBookRepository(SampleData.books()), notifier);
    }

    private LibraryFactory() {
    }
}
