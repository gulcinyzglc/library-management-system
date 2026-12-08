package com.library.strategy;

import java.math.BigDecimal;

public interface BorrowingPolicy {

    int getBorrowingLimit();

    BigDecimal getDailyFine();

    BigDecimal calculateFine(long overdueDays);
}