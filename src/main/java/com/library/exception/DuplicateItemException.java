package com.library.exception;

public class DuplicateItemException extends LibraryException {

    public DuplicateItemException(String itemId) {
        super("Item already exists: " + itemId);
    }
}
