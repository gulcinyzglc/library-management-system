package com.library.strategy;

import com.library.exception.InvalidDataException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class StudentBorrowingPolicyTest {

    private StudentBorrowingPolicy policy;

    @BeforeEach
    void setUp() {
        policy = new StudentBorrowingPolicy();
    }

    @Test
    void getBorrowingLimit_returnsThree() {

        assertEquals(3, policy.getBorrowingLimit());
    }

    @Test
    void getDailyFine_returnsFive() {

        assertEquals(
                new BigDecimal("5.00"),
                policy.getDailyFine()
        );
    }

    @Test
    void calculateFine_threeOverdueDays_returnsFifteen() {

        assertEquals(
                new BigDecimal("15.00"),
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
