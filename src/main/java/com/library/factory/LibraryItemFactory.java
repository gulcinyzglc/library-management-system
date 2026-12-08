package com.library.factory;

import com.library.exception.InvalidDataException;
import com.library.model.Book;
import com.library.model.DVD;
import com.library.model.ItemType;
import com.library.model.LibraryItem;
import com.library.model.Magazine;

public final class LibraryItemFactory {

    private LibraryItemFactory() {
    }

    public static LibraryItem createItem(
            ItemType type,
            String id,
            String title
    ) {

        if (type == null) {
            throw new InvalidDataException(
                    "Item type cannot be null."
            );
        }

        return switch (type) {
            case BOOK -> new Book(id, title);
            case DVD -> new DVD(id, title);
            case MAGAZINE -> new Magazine(id, title);
        };
    }
}
