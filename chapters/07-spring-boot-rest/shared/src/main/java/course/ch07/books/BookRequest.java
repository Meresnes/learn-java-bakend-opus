package course.ch07.books;

/** Готовый код. Данные книги, которые присылает клиент при создании и изменении. id в них нет: его выдаёт сервер. */
public record BookRequest(String isbn, String title, String author, int year, long priceCents) {
}
