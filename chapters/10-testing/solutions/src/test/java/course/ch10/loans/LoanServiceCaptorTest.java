package course.ch10.loans;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Урок 2, шаг 3. Что именно сервис передал в хранилища. */
@ExtendWith(MockitoExtension.class)
class LoanServiceCaptorTest {

    private static final Clock MARCH_1 = Clock.fixed(Instant.parse("2026-03-01T10:00:00Z"), ZoneOffset.UTC);

    @Mock
    private BookCatalog catalog;

    @Mock
    private LoanStore loans;

    @Mock
    private Notifier notifier;

    @Captor
    private ArgumentCaptor<Book> savedBook;

    @Captor
    private ArgumentCaptor<Loan> savedLoan;

    private LoanService service;

    @BeforeEach
    void setUp() {
        service = new LoanService(catalog, loans, notifier, MARCH_1);
    }

    @Test
    void oneCopyLessIsSavedToCatalog() {
        when(catalog.findById(7)).thenReturn(Optional.of(new Book(7, "Dune", 2)));

        service.borrow(1, 7);

        verify(catalog).save(savedBook.capture());
        assertThat(savedBook.getValue()).isEqualTo(new Book(7, "Dune", 1));
    }

    @Test
    void newLoanIsSavedWithBookMemberAndDueDate() {
        when(catalog.findById(7)).thenReturn(Optional.of(new Book(7, "Dune", 2)));

        service.borrow(1, 7);

        verify(loans).save(savedLoan.capture());
        assertThat(savedLoan.getValue())
                .isEqualTo(new Loan(null, 7, 1, LocalDate.of(2026, 3, 15), LoanStatus.ACTIVE));
    }
}
