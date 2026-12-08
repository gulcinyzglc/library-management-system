package com.library.model;

import com.library.exception.InvalidDataException;
import com.library.exception.InvalidDateException;
import com.library.exception.InvalidReturnException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

public final class Loan {

    private final String id;
    private final LibraryItem item;
    private final Patron patron;
    private final LocalDate borrowDate;
    private final LocalDate dueDate;

    private Optional<LocalDate> returnDate = Optional.empty();

    // Package-private: loan creation is controlled by Library.
    Loan(
            String id,
            LibraryItem item,
            Patron patron,
            LocalDate borrowDate
    ) {

        if (id == null || id.isBlank()) {
            throw new InvalidDataException(
                    "Loan ID cannot be empty."
            );
        }

        if (item == null) {
            throw new InvalidDataException(
                    "Loan item cannot be null."
            );
        }

        if (patron == null) {
            throw new InvalidDataException(
                    "Loan patron cannot be null."
            );
        }

        if (borrowDate == null) {
            throw new InvalidDateException(
                    "Borrow date cannot be null."
            );
        }

        this.id = id;
        this.item = item;
        this.patron = patron;
        this.borrowDate = borrowDate;

        try {
            this.dueDate = borrowDate.plusDays(
                    item.getLoanPeriod()
            );
        } catch (java.time.DateTimeException exception) {
            throw new InvalidDateException(
                    "The due date is outside the supported date range."
            );
        }
    }

    public String getId() {
        return id;
    }

    public LibraryItem getItem() {
        return item;
    }

    public Patron getPatron() {
        return patron;
    }

    public LocalDate getBorrowDate() {
        return borrowDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public Optional<LocalDate> getReturnDate() {
        return returnDate;
    }

    public boolean isReturned() {
        return returnDate.isPresent();
    }

    public long calculateOverdueDays(LocalDate date) {

        validateDate(date);

        LocalDate effectiveDate = returnDate
                .filter(returned -> returned.isBefore(date))
                .orElse(date);

        return Math.max(
                0,
                ChronoUnit.DAYS.between(dueDate, effectiveDate)
        );
    }

    public BigDecimal calculateFine(LocalDate date) {

        long overdueDays = calculateOverdueDays(date);

        return patron.calculateFine(overdueDays);
    }

    // Package-private: returning must go through Library.
    BigDecimal completeReturn(LocalDate date) {

        if (isReturned()) {
            throw new InvalidReturnException(
                    "Loan has already been returned: " + id
            );
        }

        validateDate(date);

        BigDecimal fine = calculateFine(date);

        returnDate = Optional.of(date);

        return fine;
    }

    private void validateDate(LocalDate date) {

        if (date == null) {
            throw new InvalidDateException(
                    "Date cannot be null."
            );
        }

        if (date.isBefore(borrowDate)) {
            throw new InvalidDateException(
                    "Date cannot be before the borrow date."
            );
        }
    }
}
