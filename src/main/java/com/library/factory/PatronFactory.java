package com.library.factory;

import com.library.exception.InvalidDataException;
import com.library.model.Patron;
import com.library.model.PatronType;
import com.library.strategy.BorrowingPolicy;
import com.library.strategy.FacultyBorrowingPolicy;
import com.library.strategy.StudentBorrowingPolicy;

public final class PatronFactory {

    private PatronFactory() {
    }

    public static Patron createPatron(
            PatronType type,
            String id,
            String name
    ) {

        if (type == null) {
            throw new InvalidDataException(
                    "Patron type cannot be null."
            );
        }

        BorrowingPolicy policy = switch (type) {
            case STUDENT -> new StudentBorrowingPolicy();
            case FACULTY -> new FacultyBorrowingPolicy();
        };

        return new Patron(id, name, policy);
    }
}