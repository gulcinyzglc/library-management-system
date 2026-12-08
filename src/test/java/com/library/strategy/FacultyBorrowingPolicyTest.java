package com.library.strategy;

import com.library.exception.InvalidDataException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class FacultyBorrowingPolicyTest {

    private FacultyBorrowingPolicy policy;

    @BeforeEach
    void setUp() {
        policy = new FacultyBorrowingPolicy();
    }

    @Test
    void getBorrowingLimit_returnsFive() {

        assertEquals(5, policy.getBorrowingLimit());
    }

    @Test
    void getDailyFine_returnsTwo() {

        assertEquals(
                new BigDecimal("2.00"),
                policy.getDailyFine()
        );
    }

    @Test
    void calculateFine_threeOverdueDays_returnsSix() {

        assertEquals(
                new BigDecimal("6.00"),
                policy.calculateFine(3)
        );
    }

    @Test
    void calculateFine_zeroOverdueDays_returnsZero() {

        assertEquals(
                new BigDecimal("0.00"),
                policy.calculateFine(0)
        );
    }

    @Test
    void calculateFine_negativeDays_throwsInvalidDataException() {

        assertThrows(
                InvalidDataException.class,
                () -> policy.calculateFine(-1)
        );
    }
}