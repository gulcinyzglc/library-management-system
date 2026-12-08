package com.library.strategy;

import com.library.exception.InvalidDataException;

import java.math.BigDecimal;

public final class StudentBorrowingPolicy implements BorrowingPolicy {

    // Domain assumptions: 3 items and 5.00 TRY per overdue day.
    private static final int BORROWING_LIMIT = 3;

    private static final BigDecimal DAILY_FINE =
            new BigDecimal("5.00");

    @Override
    public int getBorrowingLimit() {
        return BORROWING_LIMIT;
    }

    @Override
    public BigDecimal getDailyFine() {
        return DAILY_FINE;
    }

    @Override
    public BigDecimal calculateFine(long overdueDays) {

        if (overdueDays < 0) {
            throw new InvalidDataException(
                    "Overdue days cannot be negative."
            );
        }

        return DAILY_FINE.multiply(
                BigDecimal.valueOf(overdueDays)
        );
    }
}