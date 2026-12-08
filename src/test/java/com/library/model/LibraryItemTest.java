package com.library.model;

import com.library.exception.InvalidDataException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class LibraryItemTest {

    @Test
    void book_validData_createsBook() {

        Book book = new Book("B1", "Clean Code");

        assertEquals("B1", book.getId());
        assertEquals("Clean Code", book.getTitle());
    }

    @Test
    void book_getLoanPeriod_returnsFourteenDays() {

        Book book = new Book("B1", "Clean Code");

        assertEquals(14, book.getLoanPeriod());
    }

    @Test
    void book_getType_returnsBookType() {

        Book book = new Book("B1", "Clean Code");

        assertEquals(ItemType.BOOK, book.getType());
    }

    @Test
    void dvd_validData_createsDVD() {

        DVD dvd = new DVD("D1", "Interstellar");

        assertEquals("D1", dvd.getId());
        assertEquals("Interstellar", dvd.getTitle());
    }

    @Test
    void dvd_getLoanPeriod_returnsSevenDays() {

        DVD dvd = new DVD("D1", "Interstellar");

        assertEquals(7, dvd.getLoanPeriod());
    }

    @Test
    void dvd_getType_returnsDVDType() {

        DVD dvd = new DVD("D1", "Interstellar");

        assertEquals(ItemType.DVD, dvd.getType());
    }

    @Test
    void magazine_validData_createsMagazine() {

        Magazine magazine =
                new Magazine("M1", "Science");

        assertEquals("M1", magazine.getId());
        assertEquals("Science", magazine.getTitle());
    }

    @Test
    void magazine_getLoanPeriod_returnsThreeDays() {

        Magazine magazine =
                new Magazine("M1", "Science");

        assertEquals(3, magazine.getLoanPeriod());
    }

    @Test
    void magazine_getType_returnsMagazineType() {

        Magazine magazine =
                new Magazine("M1", "Science");

        assertEquals(ItemType.MAGAZINE, magazine.getType());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "   "})
    void book_invalidId_throwsInvalidDataException(
            String id
    ) {

        assertThrows(
                InvalidDataException.class,
                () -> new Book(id, "Clean Code")
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void book_invalidTitle_throwsInvalidDataException(
            String title
    ) {

        assertThrows(
                InvalidDataException.class,
                () -> new Book("B1", title)
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void dvd_invalidId_throwsInvalidDataException(
            String id
    ) {

        assertThrows(
                InvalidDataException.class,
                () -> new DVD(id, "Interstellar")
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void dvd_invalidTitle_throwsInvalidDataException(
            String title
    ) {

        assertThrows(
                InvalidDataException.class,
                () -> new DVD("D1", title)
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void magazine_invalidId_throwsInvalidDataException(
            String id
    ) {

        assertThrows(
                InvalidDataException.class,
                () -> new Magazine(id, "Science")
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void magazine_invalidTitle_throwsInvalidDataException(
            String title
    ) {

        assertThrows(
                InvalidDataException.class,
                () -> new Magazine("M1", title)
        );
    }
}
