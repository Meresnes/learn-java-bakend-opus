package project01;

import java.util.List;

/** Готовый код. Все данные библиотеки, загруженные из файлов. */
public record Library(List<Book> books, List<Member> members, List<Loan> loans) {

    public Library {
        books = List.copyOf(books);
        members = List.copyOf(members);
        loans = List.copyOf(loans);
    }
}
