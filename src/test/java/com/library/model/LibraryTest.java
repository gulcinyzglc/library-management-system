package com.library.model;

import com.library.exception.BorrowingLimitException;
import com.library.exception.DuplicateItemException;
import com.library.exception.DuplicatePatronException;
import com.library.exception.InvalidDataException;
import com.library.exception.InvalidDateException;
import com.library.exception.InvalidPaymentException;
import com.library.exception.InvalidReturnException;
import com.library.exception.ItemNotFoundException;
import com.library.exception.ItemUnavailableException;
import com.library.exception.LoanNotFoundException;
import com.library.exception.PatronNotFoundException;

import com.library.factory.LibraryItemFactory;
import com.library.factory.PatronFactory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class LibraryTest {

    private static final LocalDate BORROW_DATE =
            LocalDate.of(2026, 12, 1);

    private Library library;
    private LibraryItem book;
    private Patron student;
    private Patron faculty;

    @BeforeEach
    void setUp() {

        library = new Library();

        book = LibraryItemFactory.createItem(
                ItemType.BOOK,
                "B1",
                "Clean Code"
        );

        student = PatronFactory.createPatron(
                PatronType.STUDENT,
                "P1",
                "Alice"
        );

        faculty = PatronFactory.createPatron(
                PatronType.FACULTY,
                "P2",
                "Bob"
        );

        library.addItem(book);
        library.registerPatron(student);
        library.registerPatron(faculty);
    }

    // ADD ITEM

    @Test
    void addItem_validItem_addsItemToLibrary() {

        LibraryItem dvd = new DVD(
                "D1",
                "Interstellar"
        );

        library.addItem(dvd);

        assertSame(dvd, library.findItem("D1"));
    }

    @Test
    void addItem_duplicateId_throwsDuplicateItemException() {

        LibraryItem duplicate = new Book(
                "B1",
                "Another Book"
        );

        assertThrows(
                DuplicateItemException.class,
                () -> library.addItem(duplicate)
        );
    }

    @Test
    void addItem_nullItem_throwsInvalidDataException() {

        assertThrows(
                InvalidDataException.class,
                () -> library.addItem(null)
        );
    }

    @Test
    void addItem_duplicateId_preservesOriginalItem() {

        assertThrows(
                DuplicateItemException.class,
                () -> library.addItem(
                        new Book("B1", "Another Book")
                )
        );

        assertSame(book, library.findItem("B1"));
    }

    // REGISTER PATRON

    @Test
    void registerPatron_validPatron_registersPatron() {

        Patron patron = PatronFactory.createPatron(
                PatronType.STUDENT,
                "P3",
                "Charlie"
        );

        library.registerPatron(patron);

        assertSame(patron, library.findPatron("P3"));
    }

    @Test
    void registerPatron_duplicateId_throwsDuplicatePatronException() {

        Patron duplicate = PatronFactory.createPatron(
                PatronType.FACULTY,
                "P1",
                "Charlie"
        );

        assertThrows(
                DuplicatePatronException.class,
                () -> library.registerPatron(duplicate)
        );
    }

    @Test
    void registerPatron_nullPatron_throwsInvalidDataException() {

        assertThrows(
                InvalidDataException.class,
                () -> library.registerPatron(null)
        );
    }

    @Test
    void registerPatron_duplicateId_preservesOriginalPatron() {

        Patron duplicate = PatronFactory.createPatron(
                PatronType.FACULTY,
                "P1",
                "Charlie"
        );

        assertThrows(
                DuplicatePatronException.class,
                () -> library.registerPatron(duplicate)
        );

        assertSame(student, library.findPatron("P1"));
    }

    // FIND ITEM

    @Test
    void findItem_existingId_returnsItem() {

        assertSame(book, library.findItem("B1"));
    }

    @Test
    void findItem_unknownId_throwsItemNotFoundException() {

        assertThrows(
                ItemNotFoundException.class,
                () -> library.findItem("UNKNOWN")
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void findItem_invalidId_throwsInvalidDataException(
            String id
    ) {

        assertThrows(
                InvalidDataException.class,
                () -> library.findItem(id)
        );
    }

    // FIND PATRON

    @Test
    void findPatron_existingId_returnsPatron() {

        assertSame(student, library.findPatron("P1"));
    }

    @Test
    void findPatron_unknownId_throwsPatronNotFoundException() {

        assertThrows(
                PatronNotFoundException.class,
                () -> library.findPatron("UNKNOWN")
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void findPatron_invalidId_throwsInvalidDataException(
            String id
    ) {

        assertThrows(
                InvalidDataException.class,
                () -> library.findPatron(id)
        );
    }

    // FIND LOAN

    @Test
    void findLoan_existingId_returnsLoan() {

        Loan loan = borrowBook();

        assertSame(
                loan,
                library.findLoan(loan.getId())
        );
    }

    @Test
    void findLoan_unknownId_throwsLoanNotFoundException() {

        assertThrows(
                LoanNotFoundException.class,
                () -> library.findLoan("UNKNOWN")
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void findLoan_invalidId_throwsInvalidDataException(
            String id
    ) {

        assertThrows(
                InvalidDataException.class,
                () -> library.findLoan(id)
        );
    }

    // ITEM AVAILABILITY

    @Test
    void isItemAvailable_newItem_returnsTrue() {

        assertTrue(library.isItemAvailable("B1"));
    }

    @Test
    void isItemAvailable_borrowedItem_returnsFalse() {

        borrowBook();

        assertFalse(library.isItemAvailable("B1"));
    }

    @Test
    void isItemAvailable_returnedItem_returnsTrue() {

        Loan loan = borrowBook();

        library.returnItem(
                "P1",
                loan.getId(),
                loan.getDueDate()
        );

        assertTrue(library.isItemAvailable("B1"));
    }

    @Test
    void isItemAvailable_unknownItem_throwsItemNotFoundException() {

        assertThrows(
                ItemNotFoundException.class,
                () -> library.isItemAvailable("UNKNOWN")
        );
    }

    @Test
    void isItemAvailable_nullId_throwsInvalidDataException() {

        assertThrows(
                InvalidDataException.class,
                () -> library.isItemAvailable(null)
        );
    }

    // ACTIVE LOANS

    @Test
    void getActiveLoans_newPatron_returnsEmptyList() {

        assertTrue(
                library.getActiveLoans("P1").isEmpty()
        );
    }

    @Test
    void getActiveLoans_borrowedItem_returnsActiveLoan() {

        Loan loan = borrowBook();

        assertTrue(
                library.getActiveLoans("P1").contains(loan)
        );
    }

    @Test
    void getActiveLoans_returnedItem_excludesReturnedLoan() {

        Loan loan = borrowBook();

        library.returnItem(
                "P1",
                loan.getId(),
                loan.getDueDate()
        );

        assertTrue(
                library.getActiveLoans("P1").isEmpty()
        );
    }

    @Test
    void getActiveLoans_otherPatron_excludesUnrelatedLoan() {

        borrowBook();

        assertTrue(
                library.getActiveLoans("P2").isEmpty()
        );
    }

    @Test
    void getActiveLoans_unknownPatron_throwsPatronNotFoundException() {

        assertThrows(
                PatronNotFoundException.class,
                () -> library.getActiveLoans("UNKNOWN")
        );
    }

    @Test
    void getActiveLoans_nullId_throwsInvalidDataException() {

        assertThrows(
                InvalidDataException.class,
                () -> library.getActiveLoans(null)
        );
    }

    // BORROW ITEM

    @Test
    void borrowItem_availableBook_createsLoan() {

        Loan loan = borrowBook();

        assertEquals(
                book,
                loan.getItem()
        );

        assertEquals(
                student,
                loan.getPatron()
        );
    }

    @Test
    void borrowItem_book_setsCorrectDueDate() {

        Loan loan = borrowBook();

        assertEquals(
                BORROW_DATE.plusDays(14),
                loan.getDueDate()
        );
    }

    @Test
    void borrowItem_dvd_setsCorrectDueDate() {

        library.addItem(
                new DVD("D1", "Interstellar")
        );

        Loan loan = library.borrowItem(
                "P1",
                "D1",
                BORROW_DATE
        );

        assertEquals(
                BORROW_DATE.plusDays(7),
                loan.getDueDate()
        );
    }

    @Test
    void borrowItem_magazine_setsCorrectDueDate() {

        library.addItem(
                new Magazine("M1", "Science")
        );

        Loan loan = library.borrowItem(
                "P1",
                "M1",
                BORROW_DATE
        );

        assertEquals(
                BORROW_DATE.plusDays(3),
                loan.getDueDate()
        );
    }

    @Test
    void borrowItem_unknownPatron_throwsPatronNotFoundException() {

        assertThrows(
                PatronNotFoundException.class,
                () -> library.borrowItem(
                        "UNKNOWN",
                        "B1",
                        BORROW_DATE
                )
        );
    }

    @Test
    void borrowItem_unknownItem_throwsItemNotFoundException() {

        assertThrows(
                ItemNotFoundException.class,
                () -> library.borrowItem(
                        "P1",
                        "UNKNOWN",
                        BORROW_DATE
                )
        );
    }

    @Test
    void borrowItem_nullDate_throwsInvalidDateException() {

        assertThrows(
                InvalidDateException.class,
                () -> library.borrowItem(
                        "P1",
                        "B1",
                        null
                )
        );
    }

    @Test
    void borrowItem_nullPatronId_throwsInvalidDataException() {

        assertThrows(
                InvalidDataException.class,
                () -> library.borrowItem(
                        null,
                        "B1",
                        BORROW_DATE
                )
        );
    }

    @Test
    void borrowItem_nullItemId_throwsInvalidDataException() {

        assertThrows(
                InvalidDataException.class,
                () -> library.borrowItem(
                        "P1",
                        null,
                        BORROW_DATE
                )
        );
    }

    @Test
    void borrowItem_unavailableItem_throwsItemUnavailableException() {

        borrowBook();

        assertThrows(
                ItemUnavailableException.class,
                () -> library.borrowItem(
                        "P2",
                        "B1",
                        BORROW_DATE
                )
        );
    }

    @Test
    void borrowItem_samePatronSameItem_throwsItemUnavailableException() {

        borrowBook();

        assertThrows(
                ItemUnavailableException.class,
                () -> library.borrowItem(
                        "P1",
                        "B1",
                        BORROW_DATE
                )
        );
    }

    @Test
    void borrowItem_studentAtLimit_throwsBorrowingLimitException() {

        borrowMultipleItems("P1", 3);

        library.addItem(
                new Book("EXTRA", "Extra Book")
        );

        assertThrows(
                BorrowingLimitException.class,
                () -> library.borrowItem(
                        "P1",
                        "EXTRA",
                        BORROW_DATE
                )
        );
    }

    @Test
    void borrowItem_studentWithinLimit_allowsThreeItems() {

        borrowMultipleItems("P1", 3);

        assertEquals(
                3,
                library.getActiveLoans("P1").size()
        );
    }

    @Test
    void borrowItem_facultyWithinLimit_allowsFiveItems() {

        borrowMultipleItems("P2", 5);

        assertEquals(
                5,
                library.getActiveLoans("P2").size()
        );
    }

    @Test
    void borrowItem_facultyAtLimit_throwsBorrowingLimitException() {

        borrowMultipleItems("P2", 5);

        library.addItem(
                new Book("EXTRA", "Extra Book")
        );

        assertThrows(
                BorrowingLimitException.class,
                () -> library.borrowItem(
                        "P2",
                        "EXTRA",
                        BORROW_DATE
                )
        );
    }

    @Test
    void borrowItem_returnedItem_canBeBorrowedAgain() {

        Loan firstLoan = borrowBook();

        LocalDate returnDate = firstLoan.getDueDate();

        library.returnItem(
                "P1",
                firstLoan.getId(),
                returnDate
        );

        Loan secondLoan = library.borrowItem(
                "P2",
                "B1",
                returnDate.plusDays(1)
        );

        assertEquals(
                faculty,
                secondLoan.getPatron()
        );
    }

    @Test
    void borrowItem_beforePreviousReturn_throwsInvalidDateException() {

        Loan firstLoan = borrowBook();

        LocalDate returnDate = firstLoan.getDueDate();

        library.returnItem(
                "P1",
                firstLoan.getId(),
                returnDate
        );

        assertThrows(
                InvalidDateException.class,
                () -> library.borrowItem(
                        "P2",
                        "B1",
                        returnDate.minusDays(1)
                )
        );
    }

    @Test
    void borrowItem_onPreviousReturnDate_createsNewLoan() {

        Loan firstLoan = borrowBook();

        LocalDate returnDate = firstLoan.getDueDate();

        library.returnItem(
                "P1",
                firstLoan.getId(),
                returnDate
        );

        Loan secondLoan = library.borrowItem(
                "P2",
                "B1",
                returnDate
        );

        assertEquals(
                returnDate,
                secondLoan.getBorrowDate()
        );
    }

    @Test
    void borrowItem_multipleLoans_assignsUniqueLoanIds() {

        library.addItem(
                new DVD("D1", "Interstellar")
        );

        Loan firstLoan = borrowBook();

        Loan secondLoan = library.borrowItem(
                "P1",
                "D1",
                BORROW_DATE
        );

        assertNotEquals(
                firstLoan.getId(),
                secondLoan.getId()
        );
    }

    @Test
    void borrowItem_failedBorrow_doesNotCreateAdditionalLoan() {

        borrowBook();

        assertThrows(
                ItemUnavailableException.class,
                () -> library.borrowItem(
                        "P2",
                        "B1",
                        BORROW_DATE
                )
        );

        assertEquals(1, library.getLoans().size());
    }

    @Test
    void borrowItem_failedLimitCheck_keepsItemAvailable() {

        borrowMultipleItems("P1", 3);

        library.addItem(
                new Book("EXTRA", "Extra Book")
        );

        assertThrows(
                BorrowingLimitException.class,
                () -> library.borrowItem(
                        "P1",
                        "EXTRA",
                        BORROW_DATE
                )
        );

        assertTrue(library.isItemAvailable("EXTRA"));
    }

    @Test
    void borrowItem_dueDateOverflow_throwsInvalidDateException() {

        assertThrows(
                InvalidDateException.class,
                () -> library.borrowItem(
                        "P1",
                        "B1",
                        LocalDate.MAX
                )
        );
    }

    @Test
    void borrowItem_returnFreesBorrowingSlot_allowsNewLoan() {

        borrowMultipleItems("P1", 3);

        Loan loan = library.getActiveLoans("P1").get(0);

        library.returnItem(
                "P1",
                loan.getId(),
                BORROW_DATE.plusDays(1)
        );

        library.addItem(
                new Book("EXTRA", "Extra Book")
        );

        library.borrowItem(
                "P1",
                "EXTRA",
                BORROW_DATE.plusDays(1)
        );

        assertEquals(
                3,
                library.getActiveLoans("P1").size()
        );
    }

    // RETURN ITEM

    @Test
    void returnItem_onTime_returnsZeroFine() {

        Loan loan = borrowBook();

        BigDecimal fine = library.returnItem(
                "P1",
                loan.getId(),
                loan.getDueDate()
        );

        assertEquals(
                new BigDecimal("0.00"),
                fine
        );
    }

    @Test
    void returnItem_earlyReturn_returnsZeroFine() {

        Loan loan = borrowBook();

        BigDecimal fine = library.returnItem(
                "P1",
                loan.getId(),
                BORROW_DATE.plusDays(5)
        );

        assertEquals(
                new BigDecimal("0.00"),
                fine
        );
    }

    @Test
    void returnItem_lateStudentReturn_returnsCorrectFine() {

        Loan loan = borrowBook();

        BigDecimal fine = library.returnItem(
                "P1",
                loan.getId(),
                loan.getDueDate().plusDays(3)
        );

        assertEquals(
                new BigDecimal("15.00"),
                fine
        );
    }

    @Test
    void returnItem_lateFacultyReturn_returnsCorrectFine() {

        Loan loan = library.borrowItem(
                "P2",
                "B1",
                BORROW_DATE
        );

        BigDecimal fine = library.returnItem(
                "P2",
                loan.getId(),
                loan.getDueDate().plusDays(3)
        );

        assertEquals(
                new BigDecimal("6.00"),
                fine
        );
    }

    @Test
    void returnItem_validReturn_marksLoanAsReturned() {

        Loan loan = borrowBook();

        library.returnItem(
                "P1",
                loan.getId(),
                loan.getDueDate()
        );

        assertTrue(loan.isReturned());
    }

    @Test
    void returnItem_validReturn_makesItemAvailable() {

        Loan loan = borrowBook();

        library.returnItem(
                "P1",
                loan.getId(),
                loan.getDueDate()
        );

        assertTrue(library.isItemAvailable("B1"));
    }

    @Test
    void returnItem_lateReturn_addsOutstandingFine() {

        Loan loan = borrowBook();

        library.returnItem(
                "P1",
                loan.getId(),
                loan.getDueDate().plusDays(2)
        );

        assertEquals(
                new BigDecimal("10.00"),
                library.getOutstandingFine("P1")
        );
    }

    @Test
    void returnItem_unknownPatron_throwsPatronNotFoundException() {

        Loan loan = borrowBook();

        assertThrows(
                PatronNotFoundException.class,
                () -> library.returnItem(
                        "UNKNOWN",
                        loan.getId(),
                        loan.getDueDate()
                )
        );
    }

    @Test
    void returnItem_unknownLoan_throwsLoanNotFoundException() {

        assertThrows(
                LoanNotFoundException.class,
                () -> library.returnItem(
                        "P1",
                        "UNKNOWN",
                        BORROW_DATE
                )
        );
    }

    @Test
    void returnItem_wrongPatron_throwsInvalidReturnException() {

        Loan loan = borrowBook();

        assertThrows(
                InvalidReturnException.class,
                () -> library.returnItem(
                        "P2",
                        loan.getId(),
                        loan.getDueDate()
                )
        );
    }

    @Test
    void returnItem_alreadyReturned_throwsInvalidReturnException() {

        Loan loan = borrowBook();

        library.returnItem(
                "P1",
                loan.getId(),
                loan.getDueDate()
        );

        assertThrows(
                InvalidReturnException.class,
                () -> library.returnItem(
                        "P1",
                        loan.getId(),
                        loan.getDueDate()
                )
        );
    }

    @Test
    void returnItem_beforeBorrowDate_throwsInvalidDateException() {

        Loan loan = borrowBook();

        assertThrows(
                InvalidDateException.class,
                () -> library.returnItem(
                        "P1",
                        loan.getId(),
                        BORROW_DATE.minusDays(1)
                )
        );
    }

    @Test
    void returnItem_nullDate_throwsInvalidDateException() {

        Loan loan = borrowBook();

        assertThrows(
                InvalidDateException.class,
                () -> library.returnItem(
                        "P1",
                        loan.getId(),
                        null
                )
        );
    }

    @Test
    void returnItem_nullPatronId_throwsInvalidDataException() {

        Loan loan = borrowBook();

        assertThrows(
                InvalidDataException.class,
                () -> library.returnItem(
                        null,
                        loan.getId(),
                        loan.getDueDate()
                )
        );
    }

    @Test
    void returnItem_nullLoanId_throwsInvalidDataException() {

        assertThrows(
                InvalidDataException.class,
                () -> library.returnItem(
                        "P1",
                        null,
                        BORROW_DATE
                )
        );
    }

    @Test
    void returnItem_invalidReturn_keepsItemUnavailable() {

        Loan loan = borrowBook();

        assertThrows(
                InvalidReturnException.class,
                () -> library.returnItem(
                        "P2",
                        loan.getId(),
                        loan.getDueDate()
                )
        );

        assertFalse(library.isItemAvailable("B1"));
    }

    @Test
    void returnItem_duplicateReturn_doesNotChargeFineTwice() {

        Loan loan = borrowBook();

        LocalDate lateDate =
                loan.getDueDate().plusDays(2);

        library.returnItem(
                "P1",
                loan.getId(),
                lateDate
        );

        assertThrows(
                InvalidReturnException.class,
                () -> library.returnItem(
                        "P1",
                        loan.getId(),
                        lateDate
                )
        );

        assertEquals(
                new BigDecimal("10.00"),
                library.getOutstandingFine("P1")
        );
    }

    // CALCULATE FINE

    @Test
    void calculateFine_activeOverdueLoan_returnsCorrectFine() {

        Loan loan = borrowBook();

        BigDecimal fine = library.calculateFine(
                loan.getId(),
                loan.getDueDate().plusDays(4)
        );

        assertEquals(
                new BigDecimal("20.00"),
                fine
        );
    }

    @Test
    void calculateFine_beforeDueDate_returnsZero() {

        Loan loan = borrowBook();

        BigDecimal fine = library.calculateFine(
                loan.getId(),
                BORROW_DATE.plusDays(1)
        );

        assertEquals(
                new BigDecimal("0.00"),
                fine
        );
    }

    @Test
    void calculateFine_returnedLoan_doesNotIncreaseAfterReturn() {

        Loan loan = borrowBook();

        library.returnItem(
                "P1",
                loan.getId(),
                loan.getDueDate().plusDays(2)
        );

        BigDecimal fine = library.calculateFine(
                loan.getId(),
                loan.getDueDate().plusDays(20)
        );

        assertEquals(
                new BigDecimal("10.00"),
                fine
        );
    }

    @Test
    void calculateFine_unknownLoan_throwsLoanNotFoundException() {

        assertThrows(
                LoanNotFoundException.class,
                () -> library.calculateFine(
                        "UNKNOWN",
                        BORROW_DATE
                )
        );
    }

    @Test
    void calculateFine_nullDate_throwsInvalidDateException() {

        Loan loan = borrowBook();

        assertThrows(
                InvalidDateException.class,
                () -> library.calculateFine(
                        loan.getId(),
                        null
                )
        );
    }

    @Test
    void calculateFine_beforeBorrowDate_throwsInvalidDateException() {

        Loan loan = borrowBook();

        assertThrows(
                InvalidDateException.class,
                () -> library.calculateFine(
                        loan.getId(),
                        BORROW_DATE.minusDays(1)
                )
        );
    }

    @Test
    void calculateFine_nullLoanId_throwsInvalidDataException() {

        assertThrows(
                InvalidDataException.class,
                () -> library.calculateFine(
                        null,
                        BORROW_DATE
                )
        );
    }

    @Test
    void calculateFine_activeLoan_doesNotModifyOutstandingBalance() {

        Loan loan = borrowBook();

        library.calculateFine(
                loan.getId(),
                loan.getDueDate().plusDays(3)
        );

        assertEquals(
                new BigDecimal("0.00"),
                library.getOutstandingFine("P1")
        );
    }

    // OUTSTANDING FINE

    @Test
    void getOutstandingFine_newPatron_returnsZero() {

        assertEquals(
                new BigDecimal("0.00"),
                library.getOutstandingFine("P1")
        );
    }

    @Test
    void getOutstandingFine_multipleLateReturns_accumulatesFines() {

        Loan firstLoan = borrowBook();

        library.addItem(
                new DVD("D1", "Interstellar")
        );

        Loan secondLoan = library.borrowItem(
                "P1",
                "D1",
                BORROW_DATE
        );

        library.returnItem(
                "P1",
                firstLoan.getId(),
                firstLoan.getDueDate().plusDays(2)
        );

        library.returnItem(
                "P1",
                secondLoan.getId(),
                secondLoan.getDueDate().plusDays(3)
        );

        assertEquals(
                new BigDecimal("25.00"),
                library.getOutstandingFine("P1")
        );
    }

    @Test
    void getOutstandingFine_unknownPatron_throwsPatronNotFoundException() {

        assertThrows(
                PatronNotFoundException.class,
                () -> library.getOutstandingFine("UNKNOWN")
        );
    }

    @Test
    void getOutstandingFine_nullPatronId_throwsInvalidDataException() {

        assertThrows(
                InvalidDataException.class,
                () -> library.getOutstandingFine(null)
        );
    }

    @Test
    void getOutstandingFine_otherPatron_doesNotIncludeUnrelatedFine() {

        createOutstandingFine();

        assertEquals(
                new BigDecimal("0.00"),
                library.getOutstandingFine("P2")
        );
    }

    // PAY FINE

    @Test
    void payFine_fullPayment_clearsOutstandingFine() {

        createOutstandingFine();

        library.payFine(
                "P1",
                new BigDecimal("15.00")
        );

        assertEquals(
                new BigDecimal("0.00"),
                library.getOutstandingFine("P1")
        );
    }

    @Test
    void payFine_partialPayment_reducesOutstandingFine() {

        createOutstandingFine();

        library.payFine(
                "P1",
                new BigDecimal("5.00")
        );

        assertEquals(
                new BigDecimal("10.00"),
                library.getOutstandingFine("P1")
        );
    }

    @Test
    void payFine_multiplePayments_clearsOutstandingFine() {

        createOutstandingFine();

        library.payFine(
                "P1",
                new BigDecimal("5.00")
        );

        library.payFine(
                "P1",
                new BigDecimal("10.00")
        );

        assertEquals(
                new BigDecimal("0.00"),
                library.getOutstandingFine("P1")
        );
    }

    @Test
    void payFine_negativeAmount_throwsInvalidPaymentException() {

        assertThrows(
                InvalidPaymentException.class,
                () -> library.payFine(
                        "P1",
                        new BigDecimal("-5.00")
                )
        );
    }

    @Test
    void payFine_zeroAmount_throwsInvalidPaymentException() {

        assertThrows(
                InvalidPaymentException.class,
                () -> library.payFine(
                        "P1",
                        BigDecimal.ZERO
                )
        );
    }

    @Test
    void payFine_nullAmount_throwsInvalidPaymentException() {

        assertThrows(
                InvalidPaymentException.class,
                () -> library.payFine("P1", null)
        );
    }

    @Test
    void payFine_excessAmount_throwsInvalidPaymentException() {

        createOutstandingFine();

        assertThrows(
                InvalidPaymentException.class,
                () -> library.payFine(
                        "P1",
                        new BigDecimal("20.00")
                )
        );
    }

    @Test
    void payFine_noOutstandingFine_throwsInvalidPaymentException() {

        assertThrows(
                InvalidPaymentException.class,
                () -> library.payFine(
                        "P1",
                        new BigDecimal("5.00")
                )
        );
    }

    @Test
    void payFine_unknownPatron_throwsPatronNotFoundException() {

        assertThrows(
                PatronNotFoundException.class,
                () -> library.payFine(
                        "UNKNOWN",
                        new BigDecimal("5.00")
                )
        );
    }

    @Test
    void payFine_nullPatronId_throwsInvalidDataException() {

        assertThrows(
                InvalidDataException.class,
                () -> library.payFine(
                        null,
                        new BigDecimal("5.00")
                )
        );
    }

    @Test
    void payFine_invalidPrecision_throwsInvalidPaymentException() {

        createOutstandingFine();

        assertThrows(
                InvalidPaymentException.class,
                () -> library.payFine(
                        "P1",
                        new BigDecimal("1.001")
                )
        );
    }

    @Test
    void payFine_failedPayment_preservesOutstandingFine() {

        createOutstandingFine();

        assertThrows(
                InvalidPaymentException.class,
                () -> library.payFine(
                        "P1",
                        new BigDecimal("20.00")
                )
        );

        assertEquals(
                new BigDecimal("15.00"),
                library.getOutstandingFine("P1")
        );
    }

    // COLLECTION ENCAPSULATION

    @Test
    void getItems_existingItems_returnsRegisteredItems() {

        assertTrue(library.getItems().contains(book));
    }

    @Test
    void getItems_emptyLibrary_returnsEmptyList() {

        assertTrue(new Library().getItems().isEmpty());
    }

    @Test
    void getItems_returnedList_cannotBeModified() {

        assertThrows(
                UnsupportedOperationException.class,
                () -> library.getItems().clear()
        );
    }

    @Test
    void getPatrons_existingPatrons_returnsRegisteredPatrons() {

        assertTrue(
                library.getPatrons().contains(student)
        );
    }

    @Test
    void getPatrons_emptyLibrary_returnsEmptyList() {

        assertTrue(new Library().getPatrons().isEmpty());
    }

    @Test
    void getPatrons_returnedList_cannotBeModified() {

        assertThrows(
                UnsupportedOperationException.class,
                () -> library.getPatrons().clear()
        );
    }

    @Test
    void getLoans_existingLoan_returnsLoanHistory() {

        Loan loan = borrowBook();

        assertTrue(
                library.getLoans().contains(loan)
        );
    }

    @Test
    void getLoans_noLoans_returnsEmptyList() {

        assertTrue(library.getLoans().isEmpty());
    }

    @Test
    void getLoans_returnedList_cannotBeModified() {

        borrowBook();

        assertThrows(
                UnsupportedOperationException.class,
                () -> library.getLoans().clear()
        );
    }

    @Test
    void getLoans_returnedLoan_preservesLoanHistory() {

        Loan loan = borrowBook();

        library.returnItem(
                "P1",
                loan.getId(),
                loan.getDueDate()
        );

        assertTrue(
                library.getLoans().contains(loan)
        );
    }

    @Test
    void getActiveLoans_returnedList_cannotBeModified() {

        borrowBook();

        assertThrows(
                UnsupportedOperationException.class,
                () -> library.getActiveLoans("P1").clear()
        );
    }

    // TEST HELPERS

    private Loan borrowBook() {

        return library.borrowItem(
                "P1",
                "B1",
                BORROW_DATE
        );
    }

    private void borrowMultipleItems(
            String patronId,
            int count
    ) {

        for (int i = 1; i <= count; i++) {

            String itemId = "ITEM-" + i;

            library.addItem(
                    new Book(
                            itemId,
                            "Book " + i
                    )
            );

            library.borrowItem(
                    patronId,
                    itemId,
                    BORROW_DATE
            );
        }
    }

    private void createOutstandingFine() {

        Loan loan = borrowBook();

        library.returnItem(
                "P1",
                loan.getId(),
                loan.getDueDate().plusDays(3)
        );
    }
    @Test
    void borrowItem_beforePatronPreviousReturn_rejectsRetroactiveBorrow() {
        Loan loan = borrowBook();
        library.returnItem("P1", loan.getId(), BORROW_DATE.plusDays(2));
        library.addItem(new Book("B2", "Another book"));
        assertThrows(InvalidDateException.class, () ->
                library.borrowItem("P1", "B2", BORROW_DATE.plusDays(1)));
    }

    @Test
    void borrowItem_beforePatronPreviousBorrow_rejectsRetroactiveBorrow() {
        borrowBook();
        library.addItem(new Book("B2", "Another book"));
        assertThrows(InvalidDateException.class, () ->
                library.borrowItem("P1", "B2", BORROW_DATE.minusDays(1)));
    }

    @Test
    void returnItem_invalidPolicyFine_keepsLoanActive() {
        Patron patron = new Patron("P3", "Charlie", new com.library.strategy.BorrowingPolicy() {
            public int getBorrowingLimit() { return 3; }
            public BigDecimal getDailyFine() { return new BigDecimal("5.00"); }
            public BigDecimal calculateFine(long days) { return new BigDecimal("-1.00"); }
        });
        library.registerPatron(patron);
        Loan loan = library.borrowItem("P3", "B1", BORROW_DATE);
        assertThrows(InvalidDataException.class, () ->
                library.returnItem("P3", loan.getId(), BORROW_DATE.plusDays(15)));
        assertFalse(loan.isReturned());
    }
}