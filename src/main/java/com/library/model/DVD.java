package com.library.model;

public final class DVD extends LibraryItem {

    // Assumed loan period: 7 days.
    private static final int LOAN_PERIOD = 7;

    public DVD(String id, String title) {
        super(id, title);
    }

    @Override
    public int getLoanPeriod() {
        return LOAN_PERIOD;
    }

    @Override
    public ItemType getType() {
        return ItemType.DVD;
    }
}
