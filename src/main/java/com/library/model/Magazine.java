package com.library.model;

public final class Magazine extends LibraryItem {

    // Assumed loan period: 3 days.
    private static final int LOAN_PERIOD = 3;

    public Magazine(String id, String title) {
        super(id, title);
    }

    @Override
    public int getLoanPeriod() {
        return LOAN_PERIOD;
    }

    @Override
    public ItemType getType() {
        return ItemType.MAGAZINE;
    }
}