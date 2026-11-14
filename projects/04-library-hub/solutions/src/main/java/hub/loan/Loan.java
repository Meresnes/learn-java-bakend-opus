package hub.loan;

import hub.book.Book;
import hub.user.User;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;

/** Выдача — строка таблицы loans. Активна, пока returnedOn == null. */
@Entity
@Table(name = "loans")
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id")
    private Book book;

    private LocalDate borrowedOn;

    private LocalDate dueOn;

    private LocalDate returnedOn;

    protected Loan() {
    }

    public Loan(User user, Book book, LocalDate borrowedOn, LocalDate dueOn) {
        this.user = user;
        this.book = book;
        this.borrowedOn = borrowedOn;
        this.dueOn = dueOn;
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public Book getBook() { return book; }
    public LocalDate getBorrowedOn() { return borrowedOn; }
    public LocalDate getDueOn() { return dueOn; }
    public LocalDate getReturnedOn() { return returnedOn; }

    public boolean isActive() {
        return returnedOn == null;
    }

    public boolean isOverdue(LocalDate today) {
        return isActive() && dueOn.isBefore(today);
    }

    public void returnOn(LocalDate date) {
        this.returnedOn = date;
    }
}
