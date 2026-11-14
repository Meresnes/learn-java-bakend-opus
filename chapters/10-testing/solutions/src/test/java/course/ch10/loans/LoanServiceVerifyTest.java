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
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/** Урок 2, шаг 2. Проверка вызовов: что сервис сделал с зависимостями. */
@ExtendWith(MockitoExtension.class)
class LoanServiceVerifyTest {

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
    void memberIsNotifiedAboutNewLoan() {
        when(catalog.findById(7)).thenReturn(Optional.of(new Book(7, "Dune", 2)));

        service.borrow(1, 7);

        verify(notifier).loanCreated(1, "Dune", LocalDate.of(2026, 3, 15));
    }

    @Test
    void nothingIsSavedWhenNoFreeCopies() {
        when(catalog.findById(7)).thenReturn(Optional.of(new Book(7, "Dune", 0)));

        assertThatThrownBy(() -> service.borrow(1, 7)).isInstanceOf(IllegalStateException.class);

        verify(catalog, never()).save(any());
        verify(loans, never()).save(any());
        verifyNoInteractions(notifier);
    }
}
