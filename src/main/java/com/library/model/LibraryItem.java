package com.library.model;

import com.library.exception.InvalidDataException;

public abstract class LibraryItem {

    private final String id;
    private final String title;

    protected LibraryItem(String id, String title) {

        if (id == null || id.isBlank()) {
            throw new InvalidDataException(
                    "Item ID cannot be empty."
            );
        }

        if (title == null || title.isBlank()) {
            throw new InvalidDataException(
                    "Item title cannot be empty."
            );
        }

        this.id = id;
        this.title = title;
    }

    public final String getId() {
        return id;
    }

    public final String getTitle() {
        return title;
    }

    public abstract int getLoanPeriod();

    public abstract ItemType getType();
}