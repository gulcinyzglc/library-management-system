package com.library.factory;

import com.library.exception.InvalidDataException;
import com.library.model.Book;
import com.library.model.DVD;
import com.library.model.ItemType;
import com.library.model.LibraryItem;
import com.library.model.Magazine;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.*;

class LibraryItemFactoryTest {

    @Test
    void createItem_bookType_returnsBook() {

        LibraryItem item = LibraryItemFactory.createItem(
                ItemType.BOOK,
                "B1",
                "Clean Code"
        );

        assertInstanceOf(Book.class, item);
    }

    @Test
    void createItem_dvdType_returnsDVD() {

        LibraryItem item = LibraryItemFactory.createItem(
                ItemType.DVD,
                "D1",
                "Interstellar"
        );

        assertInstanceOf(DVD.class, item);
    }

    @Test
    void createItem_magazineType_returnsMagazine() {

        LibraryItem item = LibraryItemFactory.createItem(
                ItemType.MAGAZINE,
                "M1",
                "Science"
        );

        assertInstanceOf(Magazine.class, item);
    }

    @Test
    void createItem_nullType_throwsInvalidDataException() {

        assertThrows(
                InvalidDataException.class,
                () -> LibraryItemFactory.createItem(
                        null,
                        "I1",
                        "Title"
                )
        );
    }

    @ParameterizedTest
    @EnumSource(ItemType.class)
    void createItem_invalidId_throwsInvalidDataException(
            ItemType type
    ) {

        assertThrows(
                InvalidDataException.class,
                () -> LibraryItemFactory.createItem(
                        type,
                        "",
                        "Title"
                )
        );
    }

    @ParameterizedTest
    @EnumSource(ItemType.class)
    void createItem_invalidTitle_throwsInvalidDataException(
            ItemType type
    ) {

        assertThrows(
                InvalidDataException.class,
                () -> LibraryItemFactory.createItem(
                        type,
                        "I1",
                        ""
                )
        );
    }
}
