package com.library.factory;

import com.library.exception.InvalidDataException;
import com.library.model.Patron;
import com.library.model.PatronType;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class PatronFactoryTest {

    @Test
    void createPatron_studentType_assignsStudentLimit() {

        Patron patron = PatronFactory.createPatron(
                PatronType.STUDENT,
                "P1",
                "Alice"
        );

        assertEquals(3, patron.getBorrowingLimit());
    }

    @Test
    void createPatron_studentType_assignsStudentFine() {

        Patron patron = PatronFactory.createPatron(
                PatronType.STUDENT,
                "P1",
                "Alice"
        );

        assertEquals(
                new BigDecimal("5.00"),
                patron.getDailyFine()
        );
    }

    @Test
    void createPatron_facultyType_assignsFacultyLimit() {

        Patron patron = PatronFactory.createPatron(
                PatronType.FACULTY,
                "P2",
                "Bob"
        );

        assertEquals(5, patron.getBorrowingLimit());
    }

    @Test
    void createPatron_facultyType_assignsFacultyFine() {

        Patron patron = PatronFactory.createPatron(
                PatronType.FACULTY,
                "P2",
                "Bob"
        );

        assertEquals(
                new BigDecimal("2.00"),
                patron.getDailyFine()
        );
    }

    @Test
    void createPatron_nullType_throwsInvalidDataException() {

        assertThrows(
                InvalidDataException.class,
                () -> PatronFactory.createPatron(
                        null,
                        "P1",
                        "Alice"
                )
        );
    }

    @ParameterizedTest
    @EnumSource(PatronType.class)
    void createPatron_invalidId_throwsInvalidDataException(
            PatronType type
    ) {

        assertThrows(
                InvalidDataException.class,
                () -> PatronFactory.createPatron(
                        type,
                        "",
                        "Alice"
                )
        );
    }

    @ParameterizedTest
    @EnumSource(PatronType.class)
    void createPatron_invalidName_throwsInvalidDataException(
            PatronType type
    ) {

        assertThrows(
                InvalidDataException.class,
                () -> PatronFactory.createPatron(
                        type,
                        "P1",
                        ""
                )
        );
    }
}