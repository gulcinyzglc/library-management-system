package com.library.exception;

import com.library.model.Library;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LibraryExceptionTest {

    @Test
    void findItem_unknownItem_throwsLibraryExceptionSubtype() {

        Library library = new Library();

        LibraryException exception = assertThrows(
                LibraryException.class,
                () -> library.findItem("B99")
        );

        assertInstanceOf(
                ItemNotFoundException.class,
                exception
        );
    }

    @Test
    void findItem_unknownItem_exceptionContainsItemId() {

        Library library = new Library();

        ItemNotFoundException exception = assertThrows(
                ItemNotFoundException.class,
                () -> library.findItem("B99")
        );

        assertTrue(
                exception.getMessage().contains("B99")
        );
    }

    @Test
    void findPatron_unknownPatron_exceptionContainsPatronId() {

        Library library = new Library();

        PatronNotFoundException exception = assertThrows(
                PatronNotFoundException.class,
                () -> library.findPatron("P99")
        );

        assertTrue(
                exception.getMessage().contains("P99")
        );
    }

    @Test
    void findLoan_unknownLoan_exceptionContainsLoanId() {

        Library library = new Library();

        LoanNotFoundException exception = assertThrows(
                LoanNotFoundException.class,
                () -> library.findLoan("L99")
        );

        assertTrue(
                exception.getMessage().contains("L99")
        );
    }
}