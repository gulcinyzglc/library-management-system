package com.library.exception;

public class BorrowingLimitException extends LibraryException {

    public BorrowingLimitException(String patronId) {
        super("Borrowing limit reached for patron: " + patronId);
    }
}