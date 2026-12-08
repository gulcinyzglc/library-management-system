package com.library.model;

import com.library.exception.InvalidDataException;
import com.library.strategy.BorrowingPolicy;
import com.library.strategy.FacultyBorrowingPolicy;
import com.library.strategy.StudentBorrowingPolicy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class PatronTest {

    @Test
    void constructor_validData_createsPatron() {

        Patron patron = new Patron(
                "P1",
                "Alice",
                new StudentBorrowingPolicy()
        );

        assertEquals("P1", patron.getId());
        assertEquals("Alice", patron.getName());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void constructor_invalidId_throwsInvalidDataException(
            String id
    ) {

        assertThrows(
                InvalidDataException.class,
                () -> new Patron(
                        id,
                        "Alice",
                        new StudentBorrowingPolicy()
                )
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void constructor_invalidName_throwsInvalidDataException(
            String name
    ) {

        assertThrows(
                InvalidDataException.class,
                () -> new Patron(
                        "P1",
                        name,
                        new StudentBorrowingPolicy()
                )
        );
    }

    @Test
    void constructor_nullPolicy_throwsInvalidDataException() {

        assertThrows(
                InvalidDataException.class,
                () -> new Patron("P1", "Alice", null)
        );
    }

    @Test
    void getBorrowingLimit_studentPolicy_returnsThree() {

        Patron patron = new Patron(
                "P1",
                "Alice",
                new StudentBorrowingPolicy()
        );

        assertEquals(3, patron.getBorrowingLimit());
    }

    @Test
    void getBorrowingLimit_facultyPolicy_returnsFive() {

        Patron patron = new Patron(
                "P2",
                "Bob",
                new FacultyBorrowingPolicy()
        );

        assertEquals(5, patron.getBorrowingLimit());
    }

    @Test
    void getDailyFine_studentPolicy_returnsFive() {

        Patron patron = new Patron(
                "P1",
                "Alice",
                new StudentBorrowingPolicy()
        );

        assertEquals(
                new BigDecimal("5.00"),
                patron.getDailyFine()
        );
    }

    @Test
    void getDailyFine_facultyPolicy_returnsTwo() {

        Patron patron = new Patron(
                "P2",
                "Bob",
                new FacultyBorrowingPolicy()
        );

        assertEquals(
                new BigDecimal("2.00"),
                patron.getDailyFine()
        );
    }

    @Test
    void calculateFine_studentPolicy_returnsCorrectFine() {

        Patron patron = new Patron(
                "P1",
                "Alice",
                new StudentBorrowingPolicy()
        );

        assertEquals(
                new BigDecimal("10.00"),
                patron.calculateFine(2)
        );
    }

    @Test
    void calculateFine_facultyPolicy_returnsCorrectFine() {

        Patron patron = new Patron(
                "P2",
                "Bob",
                new FacultyBorrowingPolicy()
        );

        assertEquals(
                new BigDecimal("4.00"),
                patron.calculateFine(2)
        );
    }

    @Test
    void calculateFine_negativeDays_throwsInvalidDataException() {

        Patron patron = new Patron(
                "P1",
                "Alice",
                new StudentBorrowingPolicy()
        );

        assertThrows(
                InvalidDataException.class,
                () -> patron.calculateFine(-1)
        );
    }

    @Test
    void calculateFine_customPolicy_usesInjectedStrategy() {

        BorrowingPolicy customPolicy = new BorrowingPolicy() {

            @Override
            public int getBorrowingLimit() {
                return 10;
            }

            @Override
            public BigDecimal getDailyFine() {
                return new BigDecimal("1.00");
            }

            @Override
            public BigDecimal calculateFine(long overdueDays) {

                if (overdueDays < 0) {
                    throw new InvalidDataException(
                            "Overdue days cannot be negative."
                    );
                }

                return getDailyFine().multiply(
                        BigDecimal.valueOf(overdueDays)
                );
            }
        };

        Patron patron = new Patron(
                "P3",
                "Charlie",
                customPolicy
        );

        assertEquals(
                new BigDecimal("3.00"),
                patron.calculateFine(3)
        );
    }
    @ParameterizedTest
    @org.junit.jupiter.params.provider.NullSource
    @ValueSource(strings = {"-1.00", "1.001"})
    void calculateFine_invalidPolicyAmount_throwsInvalidDataException(String amount) {
        Patron patron = new Patron("P1", "Alice", policy(3, amount));
        assertThrows(InvalidDataException.class, () -> patron.calculateFine(1));
    }

    @ParameterizedTest
    @org.junit.jupiter.params.provider.NullSource
    @ValueSource(strings = {"-1.00", "1.001"})
    void getDailyFine_invalidPolicyAmount_throwsInvalidDataException(String amount) {
        Patron patron = new Patron("P1", "Alice", policy(3, amount));
        assertThrows(InvalidDataException.class, patron::getDailyFine);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void getBorrowingLimit_invalidPolicyLimit_throwsInvalidDataException(int limit) {
        Patron patron = new Patron("P1", "Alice", policy(limit, "5.00"));
        assertThrows(InvalidDataException.class, patron::getBorrowingLimit);
    }

    private BorrowingPolicy policy(int limit, String amount) {
        return new BorrowingPolicy() {
            public int getBorrowingLimit() { return limit; }
            public BigDecimal getDailyFine() { return amount == null ? null : new BigDecimal(amount); }
            public BigDecimal calculateFine(long days) { return getDailyFine(); }
        };
    }
}
