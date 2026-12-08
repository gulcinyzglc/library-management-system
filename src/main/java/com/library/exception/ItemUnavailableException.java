package com.library.exception;

public class ItemUnavailableException extends LibraryException {

    public ItemUnavailableException(String itemId) {
        super("Item is currently unavailable: " + itemId);
    }
}
