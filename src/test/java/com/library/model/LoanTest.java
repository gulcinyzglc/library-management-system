package com.library.model;

import com.library.exception.InvalidDataException;
import com.library.exception.InvalidDateException;
import com.library.exception.InvalidReturnException;
import com.library.strategy.FacultyBorrowingPolicy;
import com.library.strategy.StudentBorrowingPolicy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class LoanTest {

    private static final LocalDate BORROW_DATE =
            LocalDate.of(2026, 12, 1);

    private Book book;
    private Patron student;
    private Loan loan;

    @BeforeEach
    void setUp() {

        book = new Book("B1", "Clean Code");

        student = new Patron(
                "P1",
                "Alice",
                new StudentBorrowingPolicy()
        );

        loan = new Loan(
                "L1",
                book,
                student,
                BORROW_DATE
        );
    }

    @Test
    void constructor_book_calculatesFourteenDayDueDate() {

        assertEquals(
                LocalDate.of(2026, 12, 15),
                loan.getDueDate()
        );
    }

    @Test
    void constructor_dvd_calculatesSevenDayDueDate() {

        Loan dvdLoan = new Loan(
                "L2",
                new DVD("D1", "Interstellar"),
                student,
                BORROW_DATE
        );

        assertEquals(
                LocalDate.of(2026, 12, 8),
                dvdLoan.getDueDate()
        );
    }

    @Test
    void constructor_magazine_calculatesThreeDayDueDate() {

        Loan magazineLoan = new Loan(
                "L3",
                new Magazine("M1", "Science"),
                student,
                BORROW_DATE
        );

        assertEquals(
                LocalDate.of(2026, 12, 4),
                magazineLoan.getDueDate()
        );
    }

    @Test
    void constructor_invalidId_throwsInvalidDataException() {

        assertThrows(
                InvalidDataException.class,
                () -> new Loan(
                        "",
                        book,
                        student,
                        BORROW_DATE
                )
        );
    }

    @Test
    void constructor_nullItem_throwsInvalidDataException() {

        assertThrows(
                InvalidDataException.class,
                () -> new Loan(
                        "L2",
                        null,
                        student,
                        BORROW_DATE
                )
        );
    }

    @Test
    void constructor_nullPatron_throwsInvalidDataException() {

        assertThrows(
                InvalidDataException.class,
                () -> new Loan(
                        "L2",
                        book,
                        null,
                        BORROW_DATE
                )
        );
    }

    @Test
    void constructor_nullBorrowDate_throwsInvalidDateException() {

        assertThrows(
                InvalidDateException.class,
                () -> new Loan(
                        "L2",
                        book,
                        student,
                        null
                )
        );
    }

    @Test
    void constructor_dueDateOverflow_throwsInvalidDateException() {

        assertThrows(
                InvalidDateException.class,
                () -> new Loan(
                        "L2",
                        book,
                        student,
                        LocalDate.MAX
                )
        );
    }

    @Test
    void isReturned_newLoan_returnsFalse() {

        assertFalse(loan.isReturned());
    }

    @Test
    void isReturned_completedLoan_returnsTrue() {

        loan.completeReturn(BORROW_DATE.plusDays(5));

        assertTrue(loan.isReturned());
    }

    @Test
    void getReturnDate_activeLoan_returnsEmptyOptional() {

        assertTrue(loan.getReturnDate().isEmpty());
    }

    @Test
    void getReturnDate_completedLoan_returnsReturnDate() {

        LocalDate returnDate = BORROW_DATE.plusDays(5);

        loan.completeReturn(returnDate);

        assertEquals(
                returnDate,
                loan.getReturnDate().orElseThrow()
        );
    }

    @Test
    void calculateOverdueDays_beforeDueDate_returnsZero() {

        assertEquals(
                0,
                loan.calculateOverdueDays(
                        BORROW_DATE.plusDays(5)
                )
        );
    }

    @Test
    void calculateOverdueDays_onDueDate_returnsZero() {

        assertEquals(
                0,
                loan.calculateOverdueDays(
                        loan.getDueDate()
                )
        );
    }

    @Test
    void calculateOverdueDays_afterDueDate_returnsThree() {

        assertEquals(
                3,
                loan.calculateOverdueDays(
                        loan.getDueDate().plusDays(3)
                )
        );
    }

    @Test
    void calculateOverdueDays_nullDate_throwsInvalidDateException() {

        assertThrows(
                InvalidDateException.class,
                () -> loan.calculateOverdueDays(null)
        );
    }

    @Test
    void calculateOverdueDays_beforeBorrowDate_throwsInvalidDateException() {

        assertThrows(
                InvalidDateException.class,
                () -> loan.calculateOverdueDays(
                        BORROW_DATE.minusDays(1)
                )
        );
    }

    @Test
    void calculateOverdueDays_returnedLoan_stopsAtReturnDate() {

        loan.completeReturn(
                loan.getDueDate().plusDays(2)
        );

        assertEquals(
                2,
                loan.calculateOverdueDays(
                        loan.getDueDate().plusDays(10)
                )
        );
    }

    @Test
    void calculateOverdueDays_historicalDate_usesRequestedDate() {

        loan.completeReturn(
                loan.getDueDate().plusDays(5)
        );

        assertEquals(
                2,
                loan.calculateOverdueDays(
                        loan.getDueDate().plusDays(2)
                )
        );
    }

    @Test
    void calculateFine_studentLateReturn_returnsFifteen() {

        assertEquals(
                new BigDecimal("15.00"),
                loan.calculateFine(
                        loan.getDueDate().plusDays(3)
                )
        );
    }

    @Test
    void calculateFine_facultyLateReturn_returnsSix() {

        Patron faculty = new Patron(
                "P2",
                "Bob",
                new FacultyBorrowingPolicy()
        );

        Loan facultyLoan = new Loan(
                "L2",
                book,
                faculty,
                BORROW_DATE
        );

        assertEquals(
                new BigDecimal("6.00"),
                facultyLoan.calculateFine(
                        facultyLoan.getDueDate().plusDays(3)
                )
        );
    }

    @Test
    void calculateFine_onDueDate_returnsZero() {

        assertEquals(
                new BigDecimal("0.00"),
                loan.calculateFine(loan.getDueDate())
        );
    }

    @Test
    void calculateFine_nullDate_throwsInvalidDateException() {

        assertThrows(
                InvalidDateException.class,
                () -> loan.calculateFine(null)
        );
    }

    @Test
    void calculateFine_beforeBorrowDate_throwsInvalidDateException() {

        assertThrows(
                InvalidDateException.class,
                () -> loan.calculateFine(
                        BORROW_DATE.minusDays(1)
                )
        );
    }

    @Test
    void completeReturn_onTime_returnsZeroFine() {

        BigDecimal fine = loan.completeReturn(
                loan.getDueDate()
        );

        assertEquals(new BigDecimal("0.00"), fine);
    }

    @Test
    void completeReturn_lateReturn_returnsCorrectFine() {

        BigDecimal fine = loan.completeReturn(
                loan.getDueDate().plusDays(2)
        );

        assertEquals(new BigDecimal("10.00"), fine);
    }

    @Test
    void completeReturn_alreadyReturned_throwsInvalidReturnException() {

        loan.completeReturn(loan.getDueDate());

        assertThrows(
                InvalidReturnException.class,
                () -> loan.completeReturn(
                        loan.getDueDate().plusDays(1)
                )
        );
    }

    @Test
    void completeReturn_beforeBorrowDate_throwsInvalidDateException() {

        assertThrows(
                InvalidDateException.class,
                () -> loan.completeReturn(
                        BORROW_DATE.minusDays(1)
                )
        );
    }

    @Test
    void completeReturn_nullDate_throwsInvalidDateException() {

        assertThrows(
                InvalidDateException.class,
                () -> loan.completeReturn(null)
        );
    }

    @Test
    void completeReturn_invalidDate_keepsLoanActive() {

        assertThrows(
                InvalidDateException.class,
                () -> loan.completeReturn(
                        BORROW_DATE.minusDays(1)
                )
        );

        assertFalse(loan.isReturned());
    }
}
