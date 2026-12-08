package com.library.model;

import com.library.exception.BorrowingLimitException;
import com.library.exception.DuplicateItemException;
import com.library.exception.DuplicatePatronException;
import com.library.exception.InvalidDataException;
import com.library.exception.InvalidDateException;
import com.library.exception.InvalidReturnException;
import com.library.exception.ItemNotFoundException;
import com.library.exception.ItemUnavailableException;
import com.library.exception.LoanNotFoundException;
import com.library.exception.PatronNotFoundException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class Library {

    private final Map<String, LibraryItem> items =
            new HashMap<>();

    private final Map<String, Patron> patrons =
            new HashMap<>();

    private final Map<String, Loan> loans =
            new HashMap<>();

    private final Map<String, FineAccount> fineAccounts =
            new HashMap<>();

    private long nextLoanId = 1;

    public void addItem(LibraryItem item) {

        if (item == null) {
            throw new InvalidDataException(
                    "Item cannot be null."
            );
        }

        if (items.containsKey(item.getId())) {
            throw new DuplicateItemException(item.getId());
        }

        items.put(item.getId(), item);
    }

    public void registerPatron(Patron patron) {

        if (patron == null) {
            throw new InvalidDataException(
                    "Patron cannot be null."
            );
        }

        if (patrons.containsKey(patron.getId())) {
            throw new DuplicatePatronException(
                    patron.getId()
            );
        }

        patrons.put(patron.getId(), patron);

        fineAccounts.put(
                patron.getId(),
                new FineAccount()
        );
    }

    public LibraryItem findItem(String itemId) {

        validateId(itemId, "Item");

        if (!items.containsKey(itemId)) {
            throw new ItemNotFoundException(itemId);
        }

        return items.get(itemId);
    }

    public Patron findPatron(String patronId) {

        validateId(patronId, "Patron");

        if (!patrons.containsKey(patronId)) {
            throw new PatronNotFoundException(patronId);
        }

        return patrons.get(patronId);
    }

    public Loan findLoan(String loanId) {

        validateId(loanId, "Loan");

        if (!loans.containsKey(loanId)) {
            throw new LoanNotFoundException(loanId);
        }

        return loans.get(loanId);
    }

    public boolean isItemAvailable(String itemId) {

        findItem(itemId);

        return loans.values()
                .stream()
                .noneMatch(loan ->
                        loan.getItem().getId().equals(itemId)
                                && !loan.isReturned()
                );
    }

    public List<Loan> getActiveLoans(String patronId) {

        findPatron(patronId);

        return loans.values()
                .stream()
                .filter(loan ->
                        loan.getPatron().getId().equals(patronId)
                )
                .filter(loan -> !loan.isReturned())
                .toList();
    }

    public Loan borrowItem(
            String patronId,
            String itemId,
            LocalDate borrowDate
    ) {

        validateDate(borrowDate);

        Patron patron = findPatron(patronId);

        LibraryItem item = findItem(itemId);

        if (!isItemAvailable(itemId)) {
            throw new ItemUnavailableException(itemId);
        }

        if (getActiveLoans(patronId).size()
                >= patron.getBorrowingLimit()) {

            throw new BorrowingLimitException(patronId);
        }

        boolean overlapsPreviousLoan = loans.values()
                .stream()
                .filter(loan ->
                        loan.getItem().getId().equals(itemId)
                )
                .flatMap(loan ->
                        loan.getReturnDate().stream()
                )
                .anyMatch(returnDate ->
                        borrowDate.isBefore(returnDate)
                );

        if (overlapsPreviousLoan) {
            throw new InvalidDateException(
                    "Borrow date cannot precede a previous return date."
            );
        }

        // A patron cannot borrow retroactively before an existing loan event.
        boolean precedesPatronHistory = loans.values().stream()
                .filter(loan -> loan.getPatron().getId().equals(patronId))
                .anyMatch(loan -> borrowDate.isBefore(loan.getBorrowDate())
                        || loan.getReturnDate().filter(borrowDate::isBefore).isPresent());

        if (precedesPatronHistory) {
            throw new InvalidDateException(
                    "Borrow date cannot precede the patron's previous loan events."
            );
        }

        String loanId = "LOAN-" + nextLoanId;

        Loan loan = new Loan(
                loanId,
                item,
                patron,
                borrowDate
        );

        loans.put(loanId, loan);

        nextLoanId++;

        return loan;
    }

    public BigDecimal returnItem(
            String patronId,
            String loanId,
            LocalDate returnDate
    ) {

        findPatron(patronId);

        Loan loan = findLoan(loanId);

        validateDate(returnDate);

        if (!loan.getPatron().getId().equals(patronId)) {
            throw new InvalidReturnException(
                    "Loan does not belong to patron: " + patronId
            );
        }

        BigDecimal fine = loan.completeReturn(returnDate);

        fineAccounts.get(patronId).charge(fine);

        return fine;
    }

    public BigDecimal calculateFine(
            String loanId,
            LocalDate date
    ) {

        Loan loan = findLoan(loanId);

        return loan.calculateFine(date);
    }

    public BigDecimal getOutstandingFine(String patronId) {

        findPatron(patronId);

        return fineAccounts.get(patronId).getBalance();
    }

    public void payFine(
            String patronId,
            BigDecimal amount
    ) {

        findPatron(patronId);

        fineAccounts.get(patronId).pay(amount);
    }

    public List<LibraryItem> getItems() {
        return List.copyOf(items.values());
    }

    public List<Patron> getPatrons() {
        return List.copyOf(patrons.values());
    }

    public List<Loan> getLoans() {
        return List.copyOf(loans.values());
    }

    private void validateId(String id, String entity) {

        if (id == null || id.isBlank()) {
            throw new InvalidDataException(
                    entity + " ID cannot be empty."
            );
        }
    }

    private void validateDate(LocalDate date) {

        if (date == null) {
            throw new InvalidDateException(
                    "Date cannot be null."
            );
        }
    }
}

