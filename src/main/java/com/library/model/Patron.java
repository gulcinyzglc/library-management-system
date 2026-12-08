package com.library.model;

import com.library.exception.InvalidDataException;
import com.library.strategy.BorrowingPolicy;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Patron {

    private final String id;
    private final String name;
    private final BorrowingPolicy borrowingPolicy;

    public Patron(
            String id,
            String name,
            BorrowingPolicy borrowingPolicy
    ) {

        if (id == null || id.isBlank()) {
            throw new InvalidDataException(
                    "Patron ID cannot be empty."
            );
        }

        if (name == null || name.isBlank()) {
            throw new InvalidDataException(
                    "Patron name cannot be empty."
            );
        }

        if (borrowingPolicy == null) {
            throw new InvalidDataException(
                    "Borrowing policy cannot be null."
            );
        }

        this.id = id;
        this.name = name;
        this.borrowingPolicy = borrowingPolicy;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getBorrowingLimit() {
        int limit = borrowingPolicy.getBorrowingLimit();
        if (limit <= 0) {
            throw new InvalidDataException("Borrowing limit must be positive.");
        }
        return limit;
    }

    public BigDecimal getDailyFine() {
        return validateFine(borrowingPolicy.getDailyFine());
    }

    public BigDecimal calculateFine(long overdueDays) {
        if (overdueDays < 0) {
            throw new InvalidDataException("Overdue days cannot be negative.");
        }
        return validateFine(borrowingPolicy.calculateFine(overdueDays));
    }
    private BigDecimal validateFine(BigDecimal amount) {
        if (amount == null || amount.signum() < 0) {
            throw new InvalidDataException("Fine amount cannot be null or negative.");
        }
        try {
            return amount.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException exception) {
            throw new InvalidDataException("Fine amount cannot exceed two decimal places.");
        }
    }
}
