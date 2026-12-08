package com.library.model;

import com.library.exception.InvalidDataException;
import com.library.exception.InvalidPaymentException;

import java.math.BigDecimal;
import java.math.RoundingMode;

// Package-private: internal accounting component.
final class FineAccount {

    private BigDecimal balance = new BigDecimal("0.00");

    BigDecimal getBalance() {
        return balance;
    }

    void charge(BigDecimal amount) {

        if (amount == null || amount.signum() < 0) {
            throw new InvalidDataException(
                    "Fine amount cannot be null or negative."
            );
        }

        BigDecimal normalizedAmount;

        try {
            normalizedAmount = amount.setScale(
                    2,
                    RoundingMode.UNNECESSARY
            );
        } catch (ArithmeticException exception) {
            throw new InvalidDataException(
                    "Fine amount cannot exceed two decimal places."
            );
        }

        balance = balance.add(normalizedAmount);
    }

    void pay(BigDecimal amount) {

        if (amount == null || amount.signum() <= 0) {
            throw new InvalidPaymentException(
                    "Payment amount must be positive."
            );
        }

        BigDecimal normalizedAmount;

        try {
            normalizedAmount = amount.setScale(
                    2,
                    RoundingMode.UNNECESSARY
            );
        } catch (ArithmeticException exception) {
            throw new InvalidPaymentException(
                    "Payment cannot exceed two decimal places."
            );
        }

        if (normalizedAmount.compareTo(balance) > 0) {
            throw new InvalidPaymentException(
                    "Payment exceeds the outstanding fine."
            );
        }

        balance = balance.subtract(normalizedAmount);
    }
}