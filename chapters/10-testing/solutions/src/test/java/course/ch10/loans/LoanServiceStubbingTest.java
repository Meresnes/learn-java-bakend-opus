package course.ch10.loans;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/** Урок 2, шаг 1. Моки возвращают данные, тест проверяет результат. */
@ExtendWith(MockitoExtension.class)
class LoanServiceStubbingTest {

    private static final Clock MARCH_1 = Clock.fixed(Instant.parse("2026-03-01T10:00:00Z"), ZoneOffset.UTC);

    @Mock
    private BookCatalog catalog;

    @Mock
    private LoanStore loans;

    @Mock
    private Notifier notifier;

    private LoanService service;

    @BeforeEach
    void setUp() {
        service = new LoanService(catalog, loans, notifier, MARCH_1);
    }

    @Test
    void borrowReturnsSavedLoanDueInTwoWeeks() {
        when(catalog.findById(7)).thenReturn(Optional.of(new Book(7, "Dune", 2)));
        when(loans.save(any())).thenAnswer(call -> {
            Loan loan = call.getArgument(0);
            return new Loan(100L, loan.bookId(), loan.memberId(), loan.dueDate(), loan.status());
        });

        Loan loan = service.borrow(1, 7);

        assertThat(loan.id()).isEqualTo(100L);
        assertThat(loan.dueDate()).isEqualTo(LocalDate.of(2026, 3, 15));
        assertThat(loan.status()).isEqualTo(LoanStatus.ACTIVE);
    }

    @Test
    void unknownBookIsRejected() {
        when(catalog.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.borrow(1, 99)).isInstanceOf(NoSuchElementException.class);
    }

    @Test
    void bookWithoutFreeCopiesIsRejected() {
        when(catalog.findById(7)).thenReturn(Optional.of(new Book(7, "Dune", 0)));

        assertThatThrownBy(() -> service.borrow(1, 7)).isInstanceOf(IllegalStateException.class);
    }
}
