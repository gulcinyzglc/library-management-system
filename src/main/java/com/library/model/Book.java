package com.library.model;

public final class Book extends LibraryItem {

    // Assumed loan period: 14 days.
    private static final int LOAN_PERIOD = 14;

    public Book(String id, String title) {
        super(id, title);
    }

    @Override
    public int getLoanPeriod() {
        return LOAN_PERIOD;
    }

    @Override
    public ItemType getType() {
        return ItemType.BOOK;
    }
}